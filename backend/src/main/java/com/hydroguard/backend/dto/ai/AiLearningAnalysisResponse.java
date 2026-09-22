package com.hydroguard.backend.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiLearningAnalysisResponse {

    private Long farmId;

    private int totalAiPlans;

    private int executedPlans;

    private int completedPlans;

    private int failedPlans;

    private double completionRate;

    private double averageRecommendedDurationMinutes;

    private double averageActualDurationSeconds;

    private double averageAiConfidence;

    private String outcomeTrend;
}