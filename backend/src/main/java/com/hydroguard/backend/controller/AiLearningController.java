package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.ai.AiLearningAnalysisResponse;
import com.hydroguard.backend.service.AiLearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/learning")
@RequiredArgsConstructor
public class AiLearningController {

    private final AiLearningService aiLearningService;

    @GetMapping("/farm/{farmId}")
    public ResponseEntity<AiLearningAnalysisResponse> analyzeFarmLearning(
            @PathVariable Long farmId
    ) {
        AiLearningAnalysisResponse response =
                aiLearningService.analyzeFarmLearning(farmId);

        return ResponseEntity.ok(response);
    }
}