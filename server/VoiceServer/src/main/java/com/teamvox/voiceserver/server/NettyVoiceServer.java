package com.teamvox.voiceserver.server;

import com.teamvox.voiceserver.controller.VoiceServerHandler;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NettyVoiceServer {

    @Value("${voice-server.udp-port}")
    private int udpPort;

    private final VoiceServerHandler voiceServerHandler;

    public NettyVoiceServer(VoiceServerHandler voiceServerHandler) {
        this.voiceServerHandler = voiceServerHandler;
    }

    public void start() throws InterruptedException {
        EventLoopGroup group = new NioEventLoopGroup();
        try {
            Bootstrap b = new Bootstrap();
            b.group(group)
                    .channel(NioDatagramChannel.class)
                    .option(ChannelOption.SO_BROADCAST, true)
                    .handler(voiceServerHandler); // Наш обработчик логики

            System.out.println("UDP Voice Server started on port " + udpPort);
            b.bind(udpPort).sync().channel().closeFuture().await();
        } finally {
            group.shutdownGracefully();
        }
    }
}