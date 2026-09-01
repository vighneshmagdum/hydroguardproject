package com.hydroguard.backend.service;

public interface DeviceTelemetryService {

    void processTelemetry(String topic, String payload);
}