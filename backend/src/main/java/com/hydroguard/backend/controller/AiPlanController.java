package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.ai.AiPlanDecisionRequest;
import com.hydroguard.backend.dto.ai.AiPlanExecutionResponse;
import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.service.AiPlanDecisionService;
import com.hydroguard.backend.service.AiPlanExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/plans")
@RequiredArgsConstructor
public class AiPlanController {

    private final AiPlanDecisionService aiPlanDecisionService;
    private final AiPlanExecutionService aiPlanExecutionService;

    @PostMapping("/{planId}/approve")
    public ResponseEntity<AiIrrigationPlan> approvePlan(
            @PathVariable Long planId
    ) {
        AiIrrigationPlan plan =
                aiPlanDecisionService.approvePlan(planId);

        return ResponseEntity.ok(plan);
    }

    @PostMapping("/{planId}/reject")
    public ResponseEntity<AiIrrigationPlan> rejectPlan(
            @PathVariable Long planId,
            @Valid @RequestBody AiPlanDecisionRequest request
    ) {
        AiIrrigationPlan plan =
                aiPlanDecisionService.rejectPlan(
                        planId,
                        request.getReason()
                );

        return ResponseEntity.ok(plan);
    }

    @PostMapping("/{planId}/execute")
    public ResponseEntity<AiPlanExecutionResponse> executePlan(
            @PathVariable Long planId
    ) {
        AiPlanExecutionResponse response =
                aiPlanExecutionService.executePlan(planId);

        return ResponseEntity.ok(response);
    }
}