package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.request.DeviceRequest;
import com.hydroguard.backend.dto.response.DeviceResponse;
import com.hydroguard.backend.dto.request.DeviceUniqueIdentifierRequest;

import java.util.List;

public interface DeviceService {

    DeviceResponse createDevice(DeviceRequest request);

    List<DeviceResponse> getMyDevices();

    DeviceResponse getDeviceById(Long id);

    DeviceResponse updateDevice(Long id, DeviceRequest request);

    DeviceResponse assignDeviceUniqueIdentifier(
            Long id,
            DeviceUniqueIdentifierRequest request
    );

    void turnPumpOn(Long deviceId);

    void turnPumpOff(Long deviceId);

    void deleteDevice(Long id);
}