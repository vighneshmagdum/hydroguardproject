package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.service.DeviceStatusService;
import com.hydroguard.backend.service.DeviceTelemetryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import com.hydroguard.backend.service.DeviceStatusResponseTracker;
import com.hydroguard.backend.service.IrrigationSessionService;
import com.hydroguard.backend.service.DeviceConfigurationSyncService;
import com.hydroguard.backend.service.AiPlanCompletionService;


@Component
@RequiredArgsConstructor
@Slf4j
public class MqttMessageHandler {

    private final DeviceTelemetryService deviceTelemetryService;
    private final DeviceStatusService deviceStatusService;
    private final DeviceStatusResponseTracker deviceStatusResponseTracker;
    private final IrrigationSessionService irrigationSessionService;
    private final DeviceConfigurationSyncService deviceConfigurationSyncService;
    private final AiPlanCompletionService aiPlanCompletionService;

    @ServiceActivator(inputChannel = "mqttInboundChannel")
    public void handleMessage(Message<?> message) {

        String topic =
                (String) message.getHeaders()
                        .get("mqtt_receivedTopic");

        String payload =
                message.getPayload() != null
                        ? message.getPayload().toString()
                        : null;

        log.info(
                "MQTT message received | topic={} | payload={}",
                topic,
                payload
        );

        if (topic == null) {
            log.warn("MQTT message received without topic");
            return;
        }

        String deviceUniqueIdentifier = extractDeviceUniqueIdentifier(topic);

        if (topic.endsWith("/device/operating_parameters")) {

            if (payload == null || payload.isBlank()) {
                log.warn(
                        "Ignoring empty telemetry payload | topic={}",
                        topic
                );
                return;
            }

            deviceTelemetryService.processTelemetry(
                    topic,
                    payload
            );

            return;
        }

        if (topic.endsWith("/device/device_is_online")) {

            deviceStatusService.markDeviceOnline(
                    deviceUniqueIdentifier
            );

            deviceStatusResponseTracker.completeRequest(
                    deviceUniqueIdentifier,
                    true
            );

            return;
        }

        if (topic.endsWith("/device/device_is_back_online")) {

            deviceStatusService.markDeviceOnline(
                    deviceUniqueIdentifier
            );

            return;
        }

        if (topic.endsWith("/device/device_restart_reason")) {

            log.info(
                    "Device restart reason received | deviceUniqueIdentifier={} | payload={}",
                    deviceUniqueIdentifier,
                    payload
            );

            return;
        }
        if (topic.endsWith("/device/device_configuration")) {
            if (payload == null || payload.isBlank()) {
                log.warn("Ignoring empty device configuration payload | topic={}", topic);
                return;
            }

            log.info(
                    "Device configuration received | deviceUniqueIdentifier={} | payload={}",
                    deviceUniqueIdentifier,
                    payload
            );

            deviceConfigurationSyncService.synchronizeConfiguration(
                    deviceUniqueIdentifier,
                    payload
            );

            return;
        }
        if (topic.endsWith("/device/on_watering_started")) {

            log.info(
                    "Watering started event received | deviceUniqueIdentifier={}",
                    deviceUniqueIdentifier
            );

            irrigationSessionService.startSessionFromDevice(
                    deviceUniqueIdentifier
            );

            return;
        }
        if (topic.endsWith("/device/on_watering_stopped")) {

            log.info(
                    "Watering stopped event received | deviceUniqueIdentifier={}",
                    deviceUniqueIdentifier
            );

            irrigationSessionService.completeSessionFromDevice(
                    deviceUniqueIdentifier
            );

            aiPlanCompletionService.completeExecutingPlanForDevice(
                    deviceUniqueIdentifier
            );

            return;
        }

        if (topic.endsWith("/device/error_encountered")) {

            log.warn(
                    "Device watering error received | deviceUniqueIdentifier={} | payload={}",
                    deviceUniqueIdentifier,
                    payload
            );

            return;
        }

        log.debug(
                "Unhandled MQTT device topic | topic={}",
                topic
        );
    }

    private String extractDeviceUniqueIdentifier(String topic) {

        String[] parts = topic.split("/");

        /*
         * Expected:
         * hydroguard/{deviceUniqueIdentifier}/device/{event}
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
}