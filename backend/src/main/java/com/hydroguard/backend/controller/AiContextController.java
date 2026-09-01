package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.ai.FarmAiContext;
import com.hydroguard.backend.service.FarmAiContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiContextController {

    private final FarmAiContextService farmAiContextService;

    @GetMapping("/context/{farmId}")
    public ResponseEntity<FarmAiContext> getFarmAiContext(
            @PathVariable Long farmId) {

        FarmAiContext context =
                farmAiContextService.buildContext(farmId);

        return ResponseEntity.ok(context);
    }
}