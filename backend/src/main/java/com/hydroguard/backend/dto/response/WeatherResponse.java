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
public class WeatherResponse {

    private Long id;

    private Long farmId;

    private String farmLocation;

    private Double latitude;

    private Double longitude;

    private Double temperature;

    private Double humidity;

    private Double precipitationProbability;

    private Double rainfall;

    private Double windSpeed;

    private Double evapotranspiration;

    private LocalDateTime observedAt;
}