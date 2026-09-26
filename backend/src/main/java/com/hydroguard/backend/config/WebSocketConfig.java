package com.hydroguard.backend.config;

import com.hydroguard.backend.controller.websocket.DirectTelemetryWebSocketHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final DirectTelemetryWebSocketHandler webSocketHandler;

    @Value("${hydroguard.websocket.allowed-origins:*}")
    private String allowedOrigins;

    public WebSocketConfig(
            DirectTelemetryWebSocketHandler webSocketHandler) {

        this.webSocketHandler = webSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(
            WebSocketHandlerRegistry registry) {

        registry.addHandler(
                        webSocketHandler,
                        "/ws"
                )
                .setAllowedOriginPatterns(
                        allowedOrigins.split(",")
                );
    }
}