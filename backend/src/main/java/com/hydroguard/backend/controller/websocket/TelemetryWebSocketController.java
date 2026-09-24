package com.hydroguard.backend.controller.websocket;

import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.service.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@Slf4j
public class TelemetryWebSocketController {

    private final MqttService mqttService;
    private final DeviceRepository deviceRepository;

    @MessageMapping("/devices/{deviceId}/telemetry/request")
    public void requestTelemetry(
            @DestinationVariable Long deviceId) {

        log.info(
                "Telemetry request received from mobile | deviceId={}",
                deviceId
        );

        Device device =
                deviceRepository.findById(deviceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Device not found with id: "
                                                + deviceId
                                )
                        );

        String deviceUniqueIdentifier =
                device.getDeviceUniqueIdentifier();

        String topic =
                "hydroguard/"
                        + deviceUniqueIdentifier
                        + "/mobile/get_operating_parameters";

        /*
         * The ESP firmware triggers the operating-parameter request
         * from the MQTT topic itself. The payload is therefore empty.
         */
        String payload = "";

        mqttService.publish(topic, payload);

        log.info(
                "Operating parameters request published | deviceId={} | topic={}",
                deviceId,
                topic
        );
    }
}