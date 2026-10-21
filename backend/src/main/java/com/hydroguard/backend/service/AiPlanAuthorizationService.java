package com.hydroguard.backend.service;

import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.entity.Farm;

import java.util.List;

public interface AiPlanAuthorizationService {

    Farm getOwnedFarm(Long farmId);

    AiIrrigationPlan getOwnedPlan(Long planId);

    List<AiIrrigationPlan> getOwnedPlans(Long farmId);
}
