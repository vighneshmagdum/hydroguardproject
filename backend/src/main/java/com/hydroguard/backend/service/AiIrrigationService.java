package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.ai.AiIrrigationPlanResponse;

public interface AiIrrigationService {

    AiIrrigationPlanResponse generateIrrigationPlan(Long farmId);
}