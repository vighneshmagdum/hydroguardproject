package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.service.DeviceTelemetryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MqttMessageHandler {

    private final DeviceTelemetryService deviceTelemetryService;

    @ServiceActivator(inputChannel = "mqttInboundChannel")
    public void handleMessage(Message<?> message) {

        String topic =
                (String) message.getHeaders()
                        .get("mqtt_receivedTopic");

        String payload =
                message.getPayload().toString();

        log.info(
                "MQTT message received | topic={} | payload={}",
                topic,
                payload
        );

        deviceTelemetryService.processTelemetry(
                topic,
                payload
        );
    }
}