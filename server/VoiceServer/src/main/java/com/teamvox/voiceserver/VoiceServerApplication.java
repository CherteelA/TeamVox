package com.teamvox.voiceserver;

import com.teamvox.voiceserver.server.NettyVoiceServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class VoiceServerApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(VoiceServerApplication.class, args);

        // Получаем бин сервера и запускаем его
        NettyVoiceServer voiceServer = context.getBean(NettyVoiceServer.class);

        new Thread(() -> {
            try {
                voiceServer.start();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

}
