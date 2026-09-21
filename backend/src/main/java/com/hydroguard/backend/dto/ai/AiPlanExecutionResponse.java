package com.hydroguard.backend.dto.ai;

import com.hydroguard.backend.enums.AiPlanStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiPlanExecutionResponse {

    private Long planId;

    private Long farmId;

    private Long deviceId;

    private AiPlanStatus status;

    private Boolean shouldIrrigate;

    private Integer recommendedDurationMinutes;

    private LocalDateTime executionStartedAt;

    private LocalDateTime executionCompletedAt;
}