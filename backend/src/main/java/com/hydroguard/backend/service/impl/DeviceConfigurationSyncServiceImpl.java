package com.hydroguard.backend.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.entity.DeviceConfiguration;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.DeviceConfigurationRepository;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.service.DeviceConfigurationSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DeviceConfigurationSyncServiceImpl
        implements DeviceConfigurationSyncService {

    private final DeviceRepository deviceRepository;
    private final DeviceConfigurationRepository deviceConfigurationRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void synchronizeConfiguration(
            String deviceUniqueIdentifier,
            String payload) {

        try {
            Device device = deviceRepository
                    .findByDeviceUniqueIdentifier(deviceUniqueIdentifier)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Device not found with unique identifier: "
                                            + deviceUniqueIdentifier
                            )
                    );

            DeviceConfiguration configuration =
                    deviceConfigurationRepository
                            .findByDeviceId(device.getId())
                            .orElseGet(() ->
                                    DeviceConfiguration.builder()
                                            .device(device)
                                            .configuration("{}")
                                            .build()
                            );

            objectMapper.readTree(payload);

            configuration.setConfiguration(payload);

            deviceConfigurationRepository.save(configuration);

            log.info(
                    "Device configuration synchronized | deviceUniqueIdentifier={} | deviceId={}",
                    deviceUniqueIdentifier,
                    device.getId()
            );

        } catch (JsonProcessingException e) {

            log.error(
                    "Invalid device configuration JSON | deviceUniqueIdentifier={} | payload={}",
                    deviceUniqueIdentifier,
                    payload,
                    e
            );

        } catch (Exception e) {

            log.error(
                    "Failed to synchronize device configuration | deviceUniqueIdentifier={} | payload={}",
                    deviceUniqueIdentifier,
                    payload,
                    e
            );
        }
    }
}