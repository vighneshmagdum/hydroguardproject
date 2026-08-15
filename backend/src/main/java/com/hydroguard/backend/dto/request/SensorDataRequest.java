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
    private Double soilMoisture;

    @NotNull(message = "Temperature is required")
    private Double temperature;

    @NotNull(message = "Humidity is required")
    private Double humidity;
}