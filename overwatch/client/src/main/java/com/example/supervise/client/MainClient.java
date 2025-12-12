

package com.example.supervise.client;

import com.alibaba.fastjson.JSON;
import com.example.supervise.client.utils.Utils;
import com.example.supervise.common.data.*;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;
import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;


@SpringBootApplication
@Component
//@EnableAutoConfiguration
public class MainClient implements CommandLineRunner {
    @Value("${overwatch.register.port:9090}")
    int    port;
    @Value("${overwatch.register.ip:127.0.0.1}")
    String ip;
    @Value("${overwatch.server.port:10666}")
    int    serverPort;
    
    private Client client = new Client();
    
    @Override
    public void run(String... args) throws Exception {
        Logger logger = LoggerFactory.getLogger(MainClient.class.getName());
        String localIp = InetAddress.getLocalHost().getHostAddress();
    
        client.setName(Utils.genRandomName());
        client.setIp(localIp);
        client.setOnline(true);
    
        logger.info("Register to :" + ip + ":" + port);
        Socket socket = new Socket(ip, port);
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
    
        Command registCmd = new Command();
        registCmd.setType(CommandType.CLIENT_REGIST);
        HashMap<String, String> registCmdContents = new HashMap<String, String>();
    
        registCmdContents.put("client", client.toString());
        registCmd.setContents(registCmdContents);
    
        writer.write(registCmd.toString());
        writer.flush();
        
        String response = reader.readLine();
        Server server = JSON.parseObject(response, Server.class);
        
        logger.info("Connect to :" + server + ":" + serverPort);
        server.setIp("127.0.0.1");
        Socket ReportSocket = new Socket(server.getIp(), serverPort);
        final BufferedWriter reporter = new BufferedWriter(new OutputStreamWriter(ReportSocket.getOutputStream()));
    
        Command onlineCmd = new Command();
        onlineCmd.setType(CommandType.CLIENT_ONLINE);
        HashMap<String, String> onlineCmdContents = new HashMap<String, String>();
        onlineCmdContents.put("client", client.toString());
        onlineCmd.setContents(onlineCmdContents);
    
        reporter.write(onlineCmd.toString());
        reporter.flush();
        
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                Report report = new Report();
                report.setName(client.getName());
                report.setCpus(Utils.getCpuNum());
                report.setLoad(Utils.getAvgLoad());
                report.setOS(Utils.getOs());
                report.setDiskStorage(Utils.getDiskStores());
                report.setMemory(Utils.getMemory());
                report.setMemoryUsage(Utils.getMemoryUsage());
                report.setCpuUsage(Utils.getCpuUsage());
                Command reportCmd = new Command();
                reportCmd.setType(CommandType.CLIENT_REPORT);
                HashMap<String, String> reportCmdContents = new HashMap<String, String>();
                reportCmdContents.put("report", report.toString());
                reportCmd.setContents(reportCmdContents);
                
                try {
                    reporter.write(reportCmd.toString());
                    reporter.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        };
        Timer timer = new Timer();
        timer.schedule(timerTask, 0, 1000);
    }
    
    public static void main(String[] args) {
        SpringApplication.run(MainClient.class);
    }
}
