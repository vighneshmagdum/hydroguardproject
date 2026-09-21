package com.hydroguard.backend.service;

public interface DeviceStatusCheckService {

    boolean checkDeviceOnline(Long deviceId);
}