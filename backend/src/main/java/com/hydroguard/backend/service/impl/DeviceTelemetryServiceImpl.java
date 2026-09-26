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
import com.hydroguard.backend.entity.Pump;
import com.hydroguard.backend.enums.PumpStatus;
import com.hydroguard.backend.repository.PumpRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydroguard.backend.websocket.DirectWebSocketSessionRegistry;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.TextMessage;
import com.hydroguard.backend.dto.websocket.SensorDataWebSocketResponse;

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
    private final PumpRepository pumpRepository;
    private final DirectWebSocketSessionRegistry sessionRegistry;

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
                    deviceRepository.findByDeviceUniqueIdentifier(deviceId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Device not found with device unique identifier: "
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

            Pump pump = device.getPump();

            if (pump != null) {
                pump.setStatus(
                        Boolean.TRUE.equals(sensorData.getPumpState())
                                ? PumpStatus.ON
                                : PumpStatus.OFF
                );
                pump.setLastUpdated(LocalDateTime.now());

                pumpRepository.save(pump);
            }

            device.setLastSeen(LocalDateTime.now());

            SensorDataWebSocketResponse webSocketResponse =
                    SensorDataWebSocketResponse.builder()
                            .deviceId(device.getId())
                            .soilMoisturePercentage(
                                    sensorData.getSoilMoisturePercentage()
                            )
                            .pumpState(
                                    sensorData.getPumpState()
                            )
                            .solenoidValveState(
                                    sensorData.getSolenoidValveState()
                            )
                            .waterFlowInProgress(
                                    sensorData.getWaterFlowInProgress()
                            )
                            .wifiSignalStrength(
                                    sensorData.getWifiSignalStrength()
                            )
                            .memoryUsage(
                                    sensorData.getMemoryUsage()
                            )
                            .timestamp(
                                    sensorData.getTimestamp()
                            )
                            .build();



            WebSocketSession session =
                    sessionRegistry.getSession(device.getId());

            if (session != null && session.isOpen()) {

                String responseJson =
                        objectMapper.writeValueAsString(
                                webSocketResponse
                        );

                session.sendMessage(
                        new TextMessage(responseJson)
                );

                log.info(
                        "Telemetry sent to mobile via WebSocket | deviceId={} | sessionId={}",
                        device.getId(),
                        session.getId()
                );
            } else {

                log.info(
                        "No active mobile WebSocket session | deviceId={}",
                        device.getId()
                );
            }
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
         * hydroguard/{deviceUniqueIdentifier}/device/operating_parameters
         *
         * index 0 = hydroguard
         * index 1 = device unique identifier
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