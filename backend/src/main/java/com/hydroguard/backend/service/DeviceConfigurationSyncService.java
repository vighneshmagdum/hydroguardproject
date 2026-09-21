package com.hydroguard.backend.service;

public interface DeviceConfigurationSyncService {

    void synchronizeConfiguration(
            String deviceUniqueIdentifier,
            String payload
    );
}