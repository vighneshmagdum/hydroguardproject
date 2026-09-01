package com.hydroguard.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SensorDataRequest {

    @NotNull(message = "Device ID is required")
    private Long deviceId;

    @NotNull(message = "Soil moisture is required")
    private Double soilMoisturePercentage;

    @NotNull(message = "Pump state is required")
    private Boolean pumpState;

    @NotNull(message = "Solenoid valve state is required")
    private Boolean solenoidValveState;

    @NotNull(message = "Water flow state is required")
    private Boolean waterFlowInProgress;

    private Integer wifiSignalStrength;

    private Double memoryUsage;
}