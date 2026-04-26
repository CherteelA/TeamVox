package com.teamvox.statusserver.controller;

import com.teamvox.statusserver.service.StatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.UUID;

@Component
@Slf4j
public class WebSocketEventListener {

    private final StatusService statusService;

    public WebSocketEventListener(StatusService statusService) {
        this.statusService = statusService;
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        UUID userId = (UUID) headerAccessor.getSessionAttributes().get("userId");
        if (userId != null) {
            log.info("Критическое событие: Пользователь {} потерял соединение", userId);
            statusService.disconnect(userId);
        }
        else{
            log.warn("[WS DISCONNECT] Соединение закрыто, но userId не найден в сессии.");
        }
    }
}