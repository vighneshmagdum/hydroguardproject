package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.service.MqttService;
import lombok.RequiredArgsConstructor;
import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class MqttServiceImpl implements MqttService {

    @Value("${mqtt.broker.url}")
    private String brokerUrl;

    @Value("${mqtt.client.id}")
    private String clientId;

    private final MqttConnectOptions mqttConnectOptions;

    private IMqttClient mqttClient;

    @Override
    public void connect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                return;
            }

            mqttClient = new MqttClient(brokerUrl, clientId);

            mqttClient.connect(mqttConnectOptions);

            System.out.println(
                    "HydroGuard MQTT connected to EMQX: " + brokerUrl
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to connect to MQTT broker: " + brokerUrl,
                    e
            );
        }
    }

    @Override
    public boolean isConnected() {
        return mqttClient != null && mqttClient.isConnected();
    }

    @Override
    public void publish(String topic, String payload) {
        try {
            if (!isConnected()) {
                connect();
            }

            MqttMessage message =
                    new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));

            message.setQos(1);
            message.setRetained(false);

            mqttClient.publish(topic, message);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to publish MQTT message to topic: " + topic,
                    e
            );
        }
    }
}