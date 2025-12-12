
package com.example.supervise.client.utils;

import oshi.SystemInfo;
import oshi.hardware.*;
import oshi.software.os.OSFileStore;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Random;


public class Utils {
    private static final SystemInfo SI = new SystemInfo();
    private static final DecimalFormat DF = new DecimalFormat("#.##");
    public static String genRandomName() {
        int maxNum = 255;
        int i;
        int count = 0;
        char[] str = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K',
                'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W',
                'X', 'Y', 'Z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
        StringBuilder pwd = new StringBuilder("");
        Random r = new Random();
        while (count < 8) {
            i = Math.abs(r.nextInt(maxNum));
            if (i >= 0 && i < str.length) {
                pwd.append(str[i]);
                count++;
            }
        }
        return pwd.toString();
    }

    public static int getCpuNum() {
        OperatingSystemMXBean osmxb = (OperatingSystemMXBean) ManagementFactory
                .getOperatingSystemMXBean();
        return osmxb.getAvailableProcessors();
    }


    public static String getOs() {
        OperatingSystemMXBean osmxb = (OperatingSystemMXBean) ManagementFactory
                .getOperatingSystemMXBean();
        return osmxb.getArch() + osmxb.getName() + osmxb.getVersion();
    }
    public static String getCpuUsage() {
        // 必须先“tick”一次，让 OSHI 计算时间差
        CentralProcessor proc = SI.getHardware().getProcessor();
        long[] prevTicks = proc.getSystemCpuLoadTicks();
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        double usage = proc.getSystemCpuLoadBetweenTicks(prevTicks) * 100;
        return DF.format(usage) + "%";
    }

    /* -------------------- 3. 内存信息 -------------------- */
    public static String getMemory() {
        GlobalMemory mem = SI.getHardware().getMemory();
        long total = mem.getTotal() / 1024 / 1024;   // MB
        long avail = mem.getAvailable() / 1024 / 1024;
        long used = total - avail;
        return "总物理内存: " + total + " MB, 已用: " + used + " MB, 可用: " + avail + " MB";
    }

    public static String getMemoryUsage() {
        GlobalMemory mem = SI.getHardware().getMemory();
        double usage = (double) (mem.getTotal() - mem.getAvailable()) / mem.getTotal();
        return DF.format(usage * 100) + "%";
    }

    /* -------------------- 4. 磁盘信息 -------------------- */
    public static String getDiskStores() {
        StringBuilder sb = new StringBuilder();
        for (HWDiskStore disk : SI.getHardware().getDiskStores()) {
            sb.append(disk.getName())
                    .append(" 型号: ").append(disk.getModel())
                    .append(" 大小: ").append(disk.getSize() / 1024 / 1024 / 1024).append(" GB\n");
        }
        // 各分区空间
        for (OSFileStore fs : SI.getOperatingSystem().getFileSystem().getFileStores()) {
            sb.append(fs.getMount())
                    .append(" 总: ").append(fs.getTotalSpace() / 1024 / 1024 / 1024).append(" GB, ")
                    .append("剩余: ").append(fs.getUsableSpace() / 1024 / 1024 / 1024).append(" GB\n");
        }
        return sb.toString();
    }



    public static double getAvgLoad() {
        OperatingSystemMXBean osmxb = ManagementFactory.getOperatingSystemMXBean();
        double load = osmxb.getSystemLoadAverage();

        if (load < 0) {
            return getWindowsLoadAlternative();
        }

        return load;
    }
    private static double getWindowsLoadAlternative() {
        try {
            // 方法1：使用WMI查询（仅Windows）
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                Process process = Runtime.getRuntime().exec(
                        "wmic cpu get loadpercentage");
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()));

                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.matches("\\d+")) {
                        return Double.parseDouble(line) / 100.0;
                    }
                }
            }
        } catch (Exception e) {
            // 失败返回0或特殊值
        }
        return 0.0;  // 或返回-1保持原逻辑
    }
}
