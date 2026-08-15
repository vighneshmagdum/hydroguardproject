package com.hydroguard.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorDataResponse {

    private Long id;

    private Double soilMoisture;

    private Double temperature;

    private Double humidity;

    private LocalDateTime timestamp;

    private DeviceResponse device;
}