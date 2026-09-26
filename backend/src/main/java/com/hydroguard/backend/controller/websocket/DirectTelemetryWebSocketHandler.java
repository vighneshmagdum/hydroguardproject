package com.hydroguard.backend.controller.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.service.MqttService;
import com.hydroguard.backend.websocket.DirectWebSocketSessionRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Slf4j
@Component
@RequiredArgsConstructor
public class DirectTelemetryWebSocketHandler
        extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final DirectWebSocketSessionRegistry sessionRegistry;
    private final MqttService mqttService;
    private final DeviceRepository deviceRepository;

    @Override
    public void afterConnectionEstablished(
            WebSocketSession session) {

        log.info(
                "Plain WebSocket connection established | sessionId={}",
                session.getId()
        );
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message) {

        try {

            log.info(
                    "Plain WebSocket message received | sessionId={} | payload={}",
                    session.getId(),
                    message.getPayload()
            );

            JsonNode json =
                    objectMapper.readTree(message.getPayload());

            if (!json.has("type")) {
                log.warn(
                        "WebSocket message missing type | sessionId={}",
                        session.getId()
                );
                return;
            }

            String type =
                    json.get("type").asText();

            if ("register".equals(type)) {

                handleRegister(
                        session,
                        json
                );

                return;
            }

            if ("telemetry_request".equals(type)) {

                handleTelemetryRequest(
                        session,
                        json
                );

                return;
            }

            log.warn(
                    "Unknown WebSocket message type | type={} | sessionId={}",
                    type,
                    session.getId()
            );

        } catch (Exception e) {

            log.error(
                    "Failed to process WebSocket message | sessionId={}",
                    session.getId(),
                    e
            );
        }
    }

    private void handleRegister(
            WebSocketSession session,
            JsonNode json) {

        if (!json.has("deviceId")) {

            log.warn(
                    "Register message missing deviceId | sessionId={}",
                    session.getId()
            );

            return;
        }

        Long deviceId =
                json.get("deviceId").asLong();

        sessionRegistry.register(
                deviceId,
                session
        );

        log.info(
                "WebSocket session registered | deviceId={} | sessionId={}",
                deviceId,
                session.getId()
        );
    }

    private void handleTelemetryRequest(
            WebSocketSession session,
            JsonNode json) {

        if (!json.has("deviceId")) {

            log.warn(
                    "Telemetry request missing deviceId | sessionId={}",
                    session.getId()
            );

            return;
        }

        Long deviceId =
                json.get("deviceId").asLong();

        log.info(
                "Telemetry request received from mobile | deviceId={} | sessionId={}",
                deviceId,
                session.getId()
        );

        Device device =
                deviceRepository.findById(deviceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Device not found with id: "
                                                + deviceId
                                )
                        );

        String deviceUniqueIdentifier =
                device.getDeviceUniqueIdentifier();

        String topic =
                "hydroguard/"
                        + deviceUniqueIdentifier
                        + "/mobile/get_operating_parameters";

        mqttService.publish(
                topic,
                ""
        );

        log.info(
                "Operating parameters request published | deviceId={} | topic={}",
                deviceId,
                topic
        );
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            org.springframework.web.socket.CloseStatus status) {

        Long deviceId =
                sessionRegistry.findDeviceId(session);

        sessionRegistry.remove(
                deviceId,
                session
        );

        log.info(
                "Plain WebSocket connection closed | sessionId={} | deviceId={} | status={}",
                session.getId(),
                deviceId,
                status
        );
    }
}