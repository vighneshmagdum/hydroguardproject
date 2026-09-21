package com.hydroguard.backend.service;

import com.hydroguard.backend.entity.AiIrrigationPlan;

public interface AiPlanDecisionService {

    AiIrrigationPlan approvePlan(Long planId);

    AiIrrigationPlan rejectPlan(Long planId, String reason);
}