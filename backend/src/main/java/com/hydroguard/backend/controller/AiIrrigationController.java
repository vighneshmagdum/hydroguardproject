package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.ai.AiIrrigationPlanResponse;
import com.hydroguard.backend.service.AiIrrigationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiIrrigationController {

    private final AiIrrigationService aiIrrigationService;

    @PostMapping("/irrigation-plan/{farmId}")
    public ResponseEntity<AiIrrigationPlanResponse> generateIrrigationPlan(
            @PathVariable Long farmId
    ) {
        AiIrrigationPlanResponse result =
                aiIrrigationService.generateIrrigationPlan(farmId);

        return ResponseEntity.ok(result);
    }
}