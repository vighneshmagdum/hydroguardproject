package com.hydroguard.backend.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiIrrigationPlanResponse {

    private Long planId;
    private Long farmId;

    private Recommendation recommendation;

    private List<String> considerations;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Recommendation {

        private boolean shouldIrrigate;

        private int recommendedDurationMinutes;

        private String reason;

        private double confidence;
    }
}