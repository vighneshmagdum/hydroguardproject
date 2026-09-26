package com.hydroguard.backend.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class DirectWebSocketSessionRegistry {

    private final ConcurrentMap<Long, WebSocketSession> sessions =
            new ConcurrentHashMap<>();

    public void register(
            Long deviceId,
            WebSocketSession session) {

        sessions.put(deviceId, session);
    }

    public void remove(
            Long deviceId,
            WebSocketSession session) {

        if (deviceId != null) {
            sessions.remove(deviceId, session);
        }
    }

    public WebSocketSession getSession(
            Long deviceId) {

        return sessions.get(deviceId);
    }

    public Long findDeviceId(
            WebSocketSession session) {

        for (Map.Entry<Long, WebSocketSession> entry :
                sessions.entrySet()) {

            if (entry.getValue().getId()
                    .equals(session.getId())) {

                return entry.getKey();
            }
        }

        return null;
    }
}