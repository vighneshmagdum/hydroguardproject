package com.hydroguard.backend.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import com.hydroguard.backend.enums.ScheduleType;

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
    private List<ScheduleContext> irrigationSchedules;
    private LearningContext learning;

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
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScheduleContext {
        private LocalTime startTime;
        private Integer durationMinutes;
        private ScheduleType scheduleType;
        private LocalDate scheduledDate;
        private String daysOfWeek;
        private Boolean enabled;
        private Boolean currentlyRunning;
    }
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LearningContext {

        private Integer totalAiPlans;

        private Integer executedPlans;

        private Integer completedPlans;

        private Integer failedPlans;

        private Double completionRate;

        private Double averageRecommendedDurationMinutes;

        private Double averageActualDurationSeconds;

        private Double averageAiConfidence;

        private String outcomeTrend;
    }

}