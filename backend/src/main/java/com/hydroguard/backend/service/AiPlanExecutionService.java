package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.ai.AiPlanExecutionResponse;

public interface AiPlanExecutionService {

    AiPlanExecutionResponse executePlan(Long planId);
}