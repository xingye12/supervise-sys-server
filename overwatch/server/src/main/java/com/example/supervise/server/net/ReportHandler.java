package com.example.supervise.server.net;
import com.alibaba.fastjson.JSON;
import com.example.supervise.common.data.Client;
import com.example.supervise.common.data.Command;
import com.example.supervise.common.data.CommandType;
import com.example.supervise.common.data.Report;
import com.example.supervise.server.data.Common;
import com.example.supervise.server.data.Record;
import org.jboss.netty.channel.*;
import org.jboss.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReportHandler extends SimpleChannelHandler {

    private Logger logger = LoggerFactory.getLogger(ReportHandler.class.getName());

    public void messageReceived(ChannelHandlerContext ctx, MessageEvent e) {
        Command command = JSON.parseObject(e.getMessage().toString(), Command.class);
        System.out.println(command);
        switch (command.getType()) {
            case CommandType.CLIENT_ONLINE: {
                // 1. 解析客户端基础信息
                Client client = JSON.parseObject(command.getContents().get("client"), Client.class);

                // 2. 从通道中获取客户端的真实IP（关键：补充IP信息）
                String clientIp = getClientIp(ctx);
                client.setIp(clientIp); // 给Client对象赋值IP
                client.setOnline(true); // 标记为在线

                // 3. 绑定客户端到通道上下文
                ctx.setAttachment(client);

                // 4. 日志记录上线
                logger.info(client.getName() + " online! IP: " + clientIp);

                // 5. 加入全局客户端集合
                Common.clients.getClients().put(client.getName(), client);

                // 6. 核心：通过WebSocket向前端推送客户端上线消息
                pushClientOnlineToFront(client);

                break;
            }
            case CommandType.CLIENT_REPORT: {
                Client client = (Client) ctx.getAttachment();
                if (client == null) {
                    // 非优雅注释，建议替换为日志
                    logger.warn("未注册的客户端上报数据，关闭连接");
                    e.getChannel().close();
                    return; // 终止后续逻辑
                }

                Report report = JSON.parseObject(command.getContents().get("report"), Report.class);

                Record record = new Record();
                record.setAvgload(report.getLoad());
                record.setCpunum(report.getCpus());
                record.setName(report.getName());
                record.setTimestamp(System.currentTimeMillis());
                record.setOs(report.getOS());
                record.setMemoryUsage(report.getMemoryUsage());
                record.setCpuUsage(report.getCpuUsage());
                record.setDiskStorage(report.getDiskStorage());
                record.setMemory(report.getMemory());
                Common.recordRepository.save(record);
                System.out.println(JSON.toJSON(Common.recordRepository.findAll()));
                break;
            }
        }
    }

    /**
     * 从通道上下文获取客户端的真实IP
     */
    private String getClientIp(ChannelHandlerContext ctx) {
        // 获取通道的远程地址（格式：/192.168.1.100:56789）
        String remoteAddress = ctx.getChannel().getRemoteAddress().toString();
        // 截取IP部分（去掉前缀/和端口）
        if (remoteAddress.contains("/")) {
            remoteAddress = remoteAddress.substring(remoteAddress.indexOf("/") + 1);
        }
        if (remoteAddress.contains(":")) {
            remoteAddress = remoteAddress.substring(0, remoteAddress.indexOf(":"));
        }
        return remoteAddress;
    }

    /**
     * 向前端推送客户端上线消息
     */
    // 推送客户端上线消息
    private void pushClientOnlineToFront(Client client) {
        // 1. 封装推送消息
        ClientPushDTO pushDTO = new ClientPushDTO();
        pushDTO.setType("CLIENT_ONLINE");
        pushDTO.setIp(client.getIp());
        pushDTO.setName(client.getName());

        // 2. 转为JSON字符串，直接传入broadcast（内部自动转TextWebSocketFrame）
        String pushMsg = JSON.toJSONString(pushDTO);
        try {
            WebSocketClientManager.broadcast(pushMsg); // 直接传String
            logger.info("已向前端推送客户端上线消息：{}", pushMsg);
        } catch (Exception ex) {
            logger.error("推送客户端上线消息失败", ex);
        }
    }
    // 内部类：封装向前端推送的客户端信息（按需定义）
    private static class ClientPushDTO {
        private String type; // 消息类型：CLIENT_ONLINE/CLIENT_OFFLINE
        private String ip;
        private String name;

        // Getter & Setter
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getIp() {
            return ip;
        }

        public void setIp(String ip) {
            this.ip = ip;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Override
    public void channelClosed(ChannelHandlerContext ctx, ChannelStateEvent e) throws Exception {
        Client client = (Client) ctx.getAttachment();
        if (client != null) {
            logger.info(client.getName() + " offline! IP: " + client.getIp());
            // 更新客户端在线状态
            Common.clients.getClients().get(client.getName()).setOnline(false);

            // 可选：推送客户端下线消息到前端
            pushClientOfflineToFront(client);
        }
        super.channelClosed(ctx, e);
    }

    /**
     * （可选）向前端推送客户端下线消息
     */
    private void pushClientOfflineToFront(Client client) {
        ClientPushDTO pushDTO = new ClientPushDTO();
        pushDTO.setType("CLIENT_OFFLINE");
        pushDTO.setIp(client.getIp());
        pushDTO.setName(client.getName());

        String pushMsg = JSON.toJSONString(pushDTO);
        try {
            WebSocketClientManager.broadcast(new TextWebSocketFrame(pushMsg));
            logger.info("已向前端推送客户端下线消息：{}", pushMsg);
        } catch (Exception ex) {
            logger.error("推送客户端下线消息失败", ex);
        }
    }

    @Override
    public void writeRequested(ChannelHandlerContext ctx, MessageEvent e) throws Exception {
        super.writeRequested(ctx, e);
    }

    @Override
    public void handleUpstream(ChannelHandlerContext ctx, ChannelEvent e) throws Exception {
        super.handleUpstream(ctx, e);
    }

    @Override
    public void handleDownstream(ChannelHandlerContext ctx, ChannelEvent e) throws Exception {
        super.handleDownstream(ctx, e);
    }

    @Override
    public void channelConnected(ChannelHandlerContext ctx, ChannelStateEvent e) throws Exception {
        super.channelConnected(ctx, e);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, ExceptionEvent e) throws Exception {
        logger.error("通道处理异常", e.getCause()); // 替换为日志打印，更规范
        // 关闭异常通道
        ctx.getChannel().close();
    }

}