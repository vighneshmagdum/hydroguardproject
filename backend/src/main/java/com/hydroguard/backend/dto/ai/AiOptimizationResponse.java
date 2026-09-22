package com.hydroguard.backend.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiOptimizationResponse {

    private Long farmId;

    private String optimizationStatus;

    private int analyzedExecutions;

    private double averageRecommendedDurationMinutes;

    private double averageActualDurationSeconds;

    private double averageDurationDifferenceSeconds;

    private double completionRate;

    private String optimizationSignal;

    private String explanation;
}