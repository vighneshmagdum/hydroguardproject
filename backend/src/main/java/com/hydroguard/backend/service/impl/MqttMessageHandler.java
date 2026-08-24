package com.hydroguard.backend.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MqttMessageHandler {

    @ServiceActivator(inputChannel = "mqttInboundChannel")
    public void handleMessage(Message<?> message) {

        String topic =
                (String) message.getHeaders().get("mqtt_receivedTopic");

        Object payload = message.getPayload();

        log.info(
                "MQTT message received | topic={} | payload={}",
                topic,
                payload
        );
    }
}