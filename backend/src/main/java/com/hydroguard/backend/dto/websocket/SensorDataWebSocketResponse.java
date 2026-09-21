package com.hydroguard.backend.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorDataWebSocketResponse {
    private Long deviceId;

    private Double soilMoisturePercentage;

    private Boolean pumpState;

    private Boolean solenoidValveState;

    private Boolean waterFlowInProgress;

    private Integer wifiSignalStrength;

    private Double memoryUsage;

    private LocalDateTime timestamp;
}
