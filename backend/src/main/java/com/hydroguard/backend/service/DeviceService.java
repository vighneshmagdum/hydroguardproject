package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.request.DeviceRequest;
import com.hydroguard.backend.dto.response.DeviceResponse;

import java.util.List;

public interface DeviceService {

    DeviceResponse createDevice(DeviceRequest request);

    List<DeviceResponse> getMyDevices();

    DeviceResponse getDeviceById(Long id);

    DeviceResponse updateDevice(Long id, DeviceRequest request);

    void deleteDevice(Long id);
}