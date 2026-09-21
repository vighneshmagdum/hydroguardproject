package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.enums.AiPlanStatus;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.service.AiPlanDecisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AiPlanDecisionServiceImpl
        implements AiPlanDecisionService {

    private final AiIrrigationPlanRepository aiIrrigationPlanRepository;

    @Override
    @Transactional
    public AiIrrigationPlan approvePlan(Long planId) {

        AiIrrigationPlan plan =
                aiIrrigationPlanRepository.findById(planId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "AI irrigation plan not found: " + planId
                                )
                        );

        validatePendingApproval(plan);

        plan.setStatus(AiPlanStatus.APPROVED);
        plan.setApprovedAt(LocalDateTime.now());

        return aiIrrigationPlanRepository.save(plan);
    }

    @Override
    @Transactional
    public AiIrrigationPlan rejectPlan(
            Long planId,
            String reason
    ) {

        AiIrrigationPlan plan =
                aiIrrigationPlanRepository.findById(planId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "AI irrigation plan not found: " + planId
                                )
                        );

        validatePendingApproval(plan);

        plan.setStatus(AiPlanStatus.REJECTED);
        plan.setRejectedAt(LocalDateTime.now());
        plan.setRejectionReason(reason);

        return aiIrrigationPlanRepository.save(plan);
    }

    private void validatePendingApproval(
            AiIrrigationPlan plan
    ) {

        if (plan.getStatus() != AiPlanStatus.PENDING_APPROVAL) {

            throw new IllegalStateException(
                    "AI irrigation plan is not awaiting approval. " +
                            "Current status: " +
                            plan.getStatus()
            );
        }
    }
}