package com.hydroguard.backend.dto.mqtt;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceTelemetry {

    private String pumpState;

    private String solenoidValveState;

    private Integer wifiSignalStrength;

    private Integer redFromRGBLed;

    private Integer greenFromRGBLed;

    private Integer blueFromRGBLed;

    private Double soilMoisturePercentage;

    private String waterFlowInProgress;

    private Double memoryUsage;
}