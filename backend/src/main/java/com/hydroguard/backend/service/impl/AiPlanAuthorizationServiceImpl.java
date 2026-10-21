package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.entity.Farm;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.repository.FarmRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.service.AiPlanAuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiPlanAuthorizationServiceImpl
        implements AiPlanAuthorizationService {

    private final FarmRepository farmRepository;
    private final AiIrrigationPlanRepository aiIrrigationPlanRepository;

    @Override
    public Farm getOwnedFarm(Long farmId) {
        CustomUserDetails user = getAuthenticatedUser();

        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() -> notFound());

        if (farm.getCustomer() == null
                || !farm.getCustomer().getId().equals(user.getId())) {
            throw notFound();
        }

        return farm;
    }

    @Override
    public AiIrrigationPlan getOwnedPlan(Long planId) {
        AiIrrigationPlan plan = aiIrrigationPlanRepository.findById(planId)
                .orElseThrow(() -> notFound());

        if (plan.getFarm() == null) {
            throw notFound();
        }

        getOwnedFarm(plan.getFarm().getId());
        return plan;
    }

    @Override
    public List<AiIrrigationPlan> getOwnedPlans(Long farmId) {
        getOwnedFarm(farmId);
        return aiIrrigationPlanRepository.findByFarmId(farmId);
    }

    private CustomUserDetails getAuthenticatedUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal()
                instanceof CustomUserDetails userDetails)) {
            throw new ResourceNotFoundException("Authenticated farm not found");
        }

        return userDetails;
    }

    private ResourceNotFoundException notFound() {
        return new ResourceNotFoundException(
                "AI irrigation plan or farm was not found"
        );
    }
}
