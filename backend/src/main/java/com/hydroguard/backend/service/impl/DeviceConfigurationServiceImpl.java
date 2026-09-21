package com.hydroguard.backend.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydroguard.backend.dto.device.DeviceConfigurationRequest;
import com.hydroguard.backend.dto.device.DeviceConfigurationResponse;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.entity.DeviceConfiguration;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.DeviceConfigurationRepository;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.service.DeviceConfigurationService;
import com.hydroguard.backend.service.MqttService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceConfigurationServiceImpl
        implements DeviceConfigurationService {

    private final DeviceRepository deviceRepository;
    private final DeviceConfigurationRepository deviceConfigurationRepository;
    private final MqttService mqttService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public DeviceConfigurationResponse getConfiguration(Long deviceId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + deviceId));

        validateOwnership(device, userDetails);

        DeviceConfiguration configuration =
                deviceConfigurationRepository.findByDeviceId(deviceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Configuration not found for device ID: "
                                                + deviceId));

        return mapToResponse(configuration);
    }

    @Override
    public DeviceConfigurationResponse updateConfiguration(
            Long deviceId,
            DeviceConfigurationRequest request) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + deviceId));

        validateOwnership(device, userDetails);

        Map<String, Object> requestedConfiguration =
                request.getConfiguration();

        if (requestedConfiguration == null
                || requestedConfiguration.isEmpty()) {
            throw new IllegalArgumentException(
                    "Configuration cannot be empty");
        }

        validateConfigurationKeys(requestedConfiguration);

        DeviceConfiguration configuration =
                deviceConfigurationRepository.findByDeviceId(deviceId)
                        .orElseGet(() ->
                                DeviceConfiguration.builder()
                                        .device(device)
                                        .configuration("{}")
                                        .build());

        Map<String, Object> existingConfiguration =
                readConfiguration(configuration.getConfiguration());

        /*
         * Partial update:
         * only values supplied by the app are changed.
         */
        existingConfiguration.putAll(requestedConfiguration);

        String configurationJson = writeConfiguration(existingConfiguration);

        configuration.setConfiguration(configurationJson);

        deviceConfigurationRepository.save(configuration);

        /*
         * Send exactly the configuration values requested by the app
         * to the ESP8266.
         */
        publishConfigurationToDevice(
                device,
                requestedConfiguration);

        return mapToResponse(configuration);
    }

    private void publishConfigurationToDevice(
            Device device,
            Map<String, Object> configuration) {

        String deviceUniqueIdentifier =
                device.getDeviceUniqueIdentifier();

        if (deviceUniqueIdentifier == null
                || deviceUniqueIdentifier.isBlank()) {

            throw new IllegalStateException(
                    "Device does not have a unique identifier");
        }

        String topic =
                "hydroguard/"
                        + deviceUniqueIdentifier
                        + "/server/set_device_configuration";

        String payload = writeConfiguration(configuration);

        mqttService.publish(topic, payload);
    }

    private Map<String, Object> readConfiguration(String json) {

        try {
            if (json == null || json.isBlank()) {
                return new LinkedHashMap<>();
            }

            return objectMapper.readValue(
                    json,
                    objectMapper.getTypeFactory()
                            .constructMapType(
                                    LinkedHashMap.class,
                                    String.class,
                                    Object.class));

        } catch (JsonProcessingException e) {

            throw new IllegalStateException(
                    "Failed to read device configuration JSON",
                    e);
        }
    }

    private String writeConfiguration(
            Map<String, Object> configuration) {

        try {
            return objectMapper.writeValueAsString(configuration);

        } catch (JsonProcessingException e) {

            throw new IllegalStateException(
                    "Failed to write device configuration JSON",
                    e);
        }
    }

    private DeviceConfigurationResponse mapToResponse(
            DeviceConfiguration configuration) {

        return DeviceConfigurationResponse.builder()
                .id(configuration.getId())
                .deviceId(configuration.getDevice().getId())
                .configuration(
                        readConfiguration(
                                configuration.getConfiguration()))
                .build();
    }

    private void validateConfigurationKeys(
            Map<String, Object> configuration) {

        for (String key : configuration.keySet()) {

            switch (key) {

                case "externalWiFiSSIDName":
                case "externalWiFiPassword":
                case "useSmartConfigForWifiConfiguration":
                case "maxNumberOfRetriesForWiFi":
                case "waitTimeForWaterDetectionInSeconds":
                case "restoreWateringWhenDeviceIsPoweredUp":
                case "autoRunWhenOffline":
                case "offlineWorkMode":
                case "offlineTimerRunEveryMins":
                case "offlineTimerRunDurationSeconds":
                case "autoRunWithSensorsWhenOnline":
                case "bypassWaterSensing":
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Unsupported device configuration key: "
                                    + key);
            }
        }
    }

    private CustomUserDetails getAuthenticatedUser() {

        return (CustomUserDetails)
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();
    }

    private void validateOwnership(
            Device device,
            CustomUserDetails userDetails) {

        if (!device.getCustomer().getId()
                .equals(userDetails.getId())) {

            throw new SecurityException(
                    "You do not have access to this device");
        }
    }
}