package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.ai.AiOptimizationResponse;
import com.hydroguard.backend.service.AiOptimizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/optimization")
@RequiredArgsConstructor
public class AiOptimizationController {

    private final AiOptimizationService aiOptimizationService;

    @GetMapping("/farm/{farmId}")
    public ResponseEntity<AiOptimizationResponse> analyzeFarmOptimization(
            @PathVariable Long farmId
    ) {

        AiOptimizationResponse response =
                aiOptimizationService.analyzeFarmOptimization(farmId);

        return ResponseEntity.ok(response);
    }
}