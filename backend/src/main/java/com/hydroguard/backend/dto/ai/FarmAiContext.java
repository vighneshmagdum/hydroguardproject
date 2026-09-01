package com.hydroguard.backend.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmAiContext {

    private Long farmId;
    private String farmName;
    private String farmLocation;
    private String cropType;
    private String soilType;
    private Double area;

    private DeviceContext device;
    private WeatherContext weather;
    private TelemetryContext telemetry;
    private List<IrrigationContext> recentIrrigationSessions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceContext {
        private Long deviceId;
        private String deviceCode;
        private String status;
        private LocalDateTime lastSeen;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeatherContext {
        private Double temperature;
        private Double humidity;
        private Double precipitationProbability;
        private Double rainfall;
        private Double windSpeed;
        private Double evapotranspiration;
        private LocalDateTime observedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TelemetryContext {
        private Double soilMoisturePercentage;
        private Boolean pumpState;
        private Boolean solenoidValveState;
        private Boolean waterFlowInProgress;
        private LocalDateTime timestamp;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IrrigationContext {
        private LocalDateTime startedAt;
        private LocalDateTime endedAt;
        private Long durationSeconds;
        private Double waterUsedMillilitres;
        private Boolean completed;
    }
}