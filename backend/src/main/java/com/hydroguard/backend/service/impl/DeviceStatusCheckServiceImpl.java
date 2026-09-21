package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.service.DeviceStatusCheckService;
import com.hydroguard.backend.service.DeviceStatusResponseTracker;
import com.hydroguard.backend.service.MqttService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceStatusCheckServiceImpl implements DeviceStatusCheckService {

    private final DeviceRepository deviceRepository;
    private final MqttService mqttService;
    private final DeviceStatusResponseTracker deviceStatusResponseTracker;

    @Override
    public boolean checkDeviceOnline(Long deviceId) {

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + deviceId
                        )
                );

        String deviceUniqueIdentifier =
                device.getDeviceUniqueIdentifier();

        if (deviceUniqueIdentifier == null
                || deviceUniqueIdentifier.isBlank()) {

            throw new IllegalStateException(
                    "Device does not have a unique identifier"
            );
        }

        CompletableFuture<Boolean> responseFuture =
                deviceStatusResponseTracker.createRequest(
                        deviceUniqueIdentifier
                );

        String topic =
                "hydroguard/"
                        + deviceUniqueIdentifier
                        + "/mobile/is_device_online";

        try {

            mqttService.publish(topic, "{}");

            return responseFuture.get(5, TimeUnit.SECONDS);

        } catch (TimeoutException e) {

            deviceStatusResponseTracker.removeRequest(
                    deviceUniqueIdentifier
            );

            return false;

        } catch (Exception e) {

            deviceStatusResponseTracker.removeRequest(
                    deviceUniqueIdentifier
            );

            throw new IllegalStateException(
                    "Failed to check device online status",
                    e
            );
        }
    }
}