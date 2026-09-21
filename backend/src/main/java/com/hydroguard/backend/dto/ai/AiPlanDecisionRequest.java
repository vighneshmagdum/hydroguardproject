package com.hydroguard.backend.dto.ai;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiPlanDecisionRequest {

    @Size(max = 1000, message = "Reason cannot exceed 1000 characters")
    private String reason;
}