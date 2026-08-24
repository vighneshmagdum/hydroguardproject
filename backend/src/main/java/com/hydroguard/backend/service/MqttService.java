package com.hydroguard.backend.service;

public interface MqttService {

    void connect();

    boolean isConnected();

    void publish(String topic, String payload);
}