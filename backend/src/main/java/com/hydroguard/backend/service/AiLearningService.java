package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.ai.AiLearningAnalysisResponse;

public interface AiLearningService {

    AiLearningAnalysisResponse analyzeFarmLearning(Long farmId);
}