package com.teamvox.voiceserver.controller;

import com.teamvox.voiceserver.DTO.UserVoiceDTO;
import com.teamvox.voiceserver.service.VoiceRegistry;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.socket.DatagramPacket;
import io.netty.util.CharsetUtil;
import org.springframework.stereotype.Component;
import io.netty.channel.ChannelHandler;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.UUID;

@Component
@ChannelHandler.Sharable
public class VoiceServerHandler extends SimpleChannelInboundHandler<DatagramPacket> {

    private final VoiceRegistry registry;

    public VoiceServerHandler(VoiceRegistry registry) {
        this.registry = registry;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, DatagramPacket packet) {
        InetSocketAddress sender = packet.sender();
        UserVoiceDTO session = registry.getSessionByAddress(sender);

        if (session == null) {
            String secretKey = packet.content().toString(CharsetUtil.UTF_8);
            UserVoiceDTO activated = registry.activateSession(secretKey, sender);

            if (activated != null) {
                System.out.println("User " + activated.getUserId() + " authorized via UDP from " + sender);
            }
        } else {

            broadcastAudio(ctx, packet, session);
        }
    }

    private void broadcastAudio(ChannelHandlerContext ctx, DatagramPacket packet, UserVoiceDTO senderSession) {
        UUID channelId = senderSession.getServerId();
        InetSocketAddress senderAddress = packet.sender();


        Map<InetSocketAddress, UserVoiceDTO> neighbors = registry.getChannelNeighbors(channelId);

        neighbors.forEach((targetAddress, targetSession) -> {
            if (!targetAddress.equals(senderAddress)) {

                ByteBuf dataWithId = ctx.alloc().buffer(16 + packet.content().readableBytes());


                dataWithId.writeLong(senderSession.getUserId().getMostSignificantBits());
                dataWithId.writeLong(senderSession.getUserId().getLeastSignificantBits());

                dataWithId.writeBytes(packet.content().slice());

                ctx.writeAndFlush(new DatagramPacket(dataWithId, targetAddress));
            }
        });
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        System.err.println("Netty Error: " + cause.getMessage());
    }
}