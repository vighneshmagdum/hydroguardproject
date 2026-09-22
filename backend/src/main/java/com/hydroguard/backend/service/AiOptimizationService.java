package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.ai.AiOptimizationResponse;

public interface AiOptimizationService {

    AiOptimizationResponse analyzeFarmOptimization(Long farmId);
}