package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.enums.DeviceStatus;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.service.DeviceStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DeviceStatusServiceImpl implements DeviceStatusService {

    private final DeviceRepository deviceRepository;

    @Override
    public void markDeviceOnline(String deviceUniqueIdentifier) {

        Device device = getDevice(deviceUniqueIdentifier);

        device.setStatus(DeviceStatus.ONLINE);
        device.setLastSeen(LocalDateTime.now());

        deviceRepository.save(device);

        log.info(
                "Device marked ONLINE | deviceUniqueIdentifier={}",
                deviceUniqueIdentifier
        );
    }

    @Override
    public void markDeviceOffline(String deviceUniqueIdentifier) {

        Device device = getDevice(deviceUniqueIdentifier);

        device.setStatus(DeviceStatus.OFFLINE);

        deviceRepository.save(device);

        log.info(
                "Device marked OFFLINE | deviceUniqueIdentifier={}",
                deviceUniqueIdentifier
        );
    }

    private Device getDevice(String deviceUniqueIdentifier) {

        return deviceRepository
                .findByDeviceUniqueIdentifier(deviceUniqueIdentifier)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with unique identifier: "
                                        + deviceUniqueIdentifier
                        )
                );
    }
}