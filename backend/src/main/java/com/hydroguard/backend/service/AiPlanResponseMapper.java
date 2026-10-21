package com.hydroguard.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydroguard.backend.dto.ai.AiIrrigationPlanSummaryResponse;
import com.hydroguard.backend.entity.AiIrrigationPlan;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AiPlanResponseMapper {

    private final ObjectMapper objectMapper;

    public AiIrrigationPlanSummaryResponse toResponse(
            AiIrrigationPlan plan
    ) {
        return AiIrrigationPlanSummaryResponse.builder()
                .planId(plan.getId())
                .farmId(plan.getFarm() != null ? plan.getFarm().getId() : null)
                .deviceId(plan.getDevice() != null ? plan.getDevice().getId() : null)
                .shouldIrrigate(plan.getShouldIrrigate())
                .recommendedDurationMinutes(
                        plan.getRecommendedDurationMinutes()
                )
                .reason(plan.getReason())
                .confidence(plan.getConfidence())
                .considerations(parseConsiderations(plan.getConsiderations()))
                .status(plan.getStatus())
                .generatedAt(plan.getGeneratedAt())
                .approvedAt(plan.getApprovedAt())
                .rejectedAt(plan.getRejectedAt())
                .executionStartedAt(plan.getExecutionStartedAt())
                .executionCompletedAt(plan.getExecutionCompletedAt())
                .rejectionReason(plan.getRejectionReason())
                .build();
    }

    private List<String> parseConsiderations(String value) {
        if (value == null || value.isBlank()) {
            return Collections.emptyList();
        }

        try {
            return objectMapper.readValue(
                    value,
                    objectMapper.getTypeFactory()
                            .constructCollectionType(List.class, String.class)
            );
        } catch (JsonProcessingException exception) {
            return Collections.emptyList();
        }
    }
}
