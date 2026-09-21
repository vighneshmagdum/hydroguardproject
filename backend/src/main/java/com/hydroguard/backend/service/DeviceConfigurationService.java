package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.device.DeviceConfigurationRequest;
import com.hydroguard.backend.dto.device.DeviceConfigurationResponse;

public interface DeviceConfigurationService {

    DeviceConfigurationResponse getConfiguration(Long deviceId);

    DeviceConfigurationResponse updateConfiguration(
            Long deviceId,
            DeviceConfigurationRequest request
    );
}