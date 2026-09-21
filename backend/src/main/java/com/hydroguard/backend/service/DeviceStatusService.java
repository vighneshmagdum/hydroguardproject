package com.hydroguard.backend.service;

public interface DeviceStatusService {

    void markDeviceOnline(String deviceUniqueIdentifier);

    void markDeviceOffline(String deviceUniqueIdentifier);
}