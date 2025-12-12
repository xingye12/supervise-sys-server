package com.example.supervise.server.net;

import org.jboss.netty.channel.ChannelPipeline;
import org.jboss.netty.channel.ChannelPipelineFactory;
import org.jboss.netty.channel.Channels;
import org.jboss.netty.handler.codec.http.HttpChunkAggregator;
import org.jboss.netty.handler.codec.http.HttpRequestDecoder;
import org.jboss.netty.handler.codec.http.HttpResponseEncoder;
import org.jboss.netty.handler.stream.ChunkedWriteHandler;

/**
 * WebSocket流水线工厂：配置HTTP解码、WebSocket处理
 */
public class WebSocketPipelineFactory implements ChannelPipelineFactory {
    @Override
    public ChannelPipeline getPipeline() {
        ChannelPipeline pipeline = Channels.pipeline();

        // HTTP编解码器（WebSocket基于HTTP握手）
        pipeline.addLast("decoder", new HttpRequestDecoder());
        pipeline.addLast("aggregator", new HttpChunkAggregator(65536)); // 聚合HTTP请求体
        pipeline.addLast("encoder", new HttpResponseEncoder());
        pipeline.addLast("chunkedWriter", new ChunkedWriteHandler()); // 支持大文件传输（可选）

        // WebSocket业务处理器
        pipeline.addLast("handler", new WebSocketServerHandler());

        return pipeline;
    }
}