package com.hydroguard.backend.dto.ai;

import com.hydroguard.backend.enums.AiPlanStatus;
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
public class AiIrrigationPlanSummaryResponse {

    private Long planId;
    private Long farmId;
    private Long deviceId;
    private Boolean shouldIrrigate;
    private Integer recommendedDurationMinutes;
    private String reason;
    private Double confidence;
    private List<String> considerations;
    private AiPlanStatus status;
    private LocalDateTime generatedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    private LocalDateTime executionStartedAt;
    private LocalDateTime executionCompletedAt;
    private String rejectionReason;
}
