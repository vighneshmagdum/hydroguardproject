package com.hydroguard.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydroguard.backend.dto.mqtt.DeviceTelemetry;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.entity.SensorData;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.repository.SensorDataRepository;
import com.hydroguard.backend.service.DeviceTelemetryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DeviceTelemetryServiceImpl
        implements DeviceTelemetryService {

    private final ObjectMapper objectMapper;
    private final DeviceRepository deviceRepository;
    private final SensorDataRepository sensorDataRepository;

    @Override
    public void processTelemetry(
            String topic,
            String payload) {

        try {

            DeviceTelemetry telemetry =
                    objectMapper.readValue(
                            payload,
                            DeviceTelemetry.class
                    );

            String deviceId =
                    extractDeviceId(topic);

            Device device =
                    deviceRepository.findByDeviceId(deviceId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Device not found with device ID: "
                                                    + deviceId
                                    )
                            );

            SensorData sensorData =
                    SensorData.builder()
                            .soilMoisturePercentage(
                                    telemetry
                                            .getSoilMoisturePercentage()
                            )
                            .pumpState(
                                    parseBooleanState(
                                            telemetry.getPumpState()
                                    )
                            )
                            .solenoidValveState(
                                    parseBooleanState(
                                            telemetry
                                                    .getSolenoidValveState()
                                    )
                            )
                            .waterFlowInProgress(
                                    parseBooleanState(
                                            telemetry
                                                    .getWaterFlowInProgress()
                                    )
                            )
                            .wifiSignalStrength(
                                    telemetry
                                            .getWifiSignalStrength()
                            )
                            .memoryUsage(
                                    telemetry.getMemoryUsage()
                            )
                            .timestamp(
                                    LocalDateTime.now()
                            )
                            .device(device)
                            .build();

            sensorDataRepository.save(sensorData);

            device.setLastSeen(LocalDateTime.now());

            log.info(
                    "Device telemetry processed | deviceId={} | topic={}",
                    deviceId,
                    topic
            );

        } catch (Exception e) {

            log.error(
                    "Failed to process device telemetry | topic={} | payload={}",
                    topic,
                    payload,
                    e
            );
        }
    }

    private String extractDeviceId(String topic) {

        String[] parts = topic.split("/");

        /*
         * Expected:
         *
         * hydroguard/{deviceId}/device/operating_parameters
         *
         * index 0 = hydroguard
         * index 1 = device ID
         * index 2 = device
         * index 3 = operating_parameters
         */

        if (parts.length < 4
                || !"hydroguard".equals(parts[0])
                || !"device".equals(parts[2])) {

            throw new IllegalArgumentException(
                    "Invalid HydroGuard MQTT topic: " + topic
            );
        }

        return parts[1];
    }

    private Boolean parseBooleanState(String value) {

        if (value == null) {
            return null;
        }

        if ("ON".equalsIgnoreCase(value)
                || "TRUE".equalsIgnoreCase(value)) {

            return true;
        }

        if ("OFF".equalsIgnoreCase(value)
                || "FALSE".equalsIgnoreCase(value)) {

            return false;
        }

        throw new IllegalArgumentException(
                "Invalid device state value: " + value
        );
    }
}