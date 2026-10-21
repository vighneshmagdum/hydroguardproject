package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.ai.AiPlanDecisionRequest;
import com.hydroguard.backend.dto.ai.AiPlanExecutionResponse;
import com.hydroguard.backend.dto.ai.AiIrrigationPlanSummaryResponse;
import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.service.AiPlanAuthorizationService;
import com.hydroguard.backend.service.AiPlanResponseMapper;
import com.hydroguard.backend.service.AiPlanDecisionService;
import com.hydroguard.backend.service.AiPlanExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai/plans")
@RequiredArgsConstructor
public class AiPlanController {

    private final AiPlanDecisionService aiPlanDecisionService;
    private final AiPlanExecutionService aiPlanExecutionService;
    private final AiPlanAuthorizationService aiPlanAuthorizationService;
    private final AiPlanResponseMapper aiPlanResponseMapper;

    @GetMapping("/farm/{farmId}")
    public ResponseEntity<List<AiIrrigationPlanSummaryResponse>> getPlans(
            @PathVariable Long farmId
    ) {
        return ResponseEntity.ok(
                aiPlanAuthorizationService.getOwnedPlans(farmId)
                        .stream()
                        .map(aiPlanResponseMapper::toResponse)
                        .toList()
        );
    }

    @PostMapping("/{planId}/approve")
    public ResponseEntity<AiIrrigationPlanSummaryResponse> approvePlan(
            @PathVariable Long planId
    ) {
        AiIrrigationPlan plan =
                aiPlanDecisionService.approvePlan(planId);

        return ResponseEntity.ok(aiPlanResponseMapper.toResponse(plan));
    }

    @PostMapping("/{planId}/reject")
    public ResponseEntity<AiIrrigationPlanSummaryResponse> rejectPlan(
            @PathVariable Long planId,
            @Valid @RequestBody AiPlanDecisionRequest request
    ) {
        AiIrrigationPlan plan =
                aiPlanDecisionService.rejectPlan(
                        planId,
                        request.getReason()
                );

        return ResponseEntity.ok(aiPlanResponseMapper.toResponse(plan));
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