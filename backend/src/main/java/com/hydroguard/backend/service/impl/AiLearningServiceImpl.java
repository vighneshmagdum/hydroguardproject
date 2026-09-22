package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.dto.ai.AiLearningAnalysisResponse;
import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.entity.IrrigationSession;
import com.hydroguard.backend.enums.AiPlanStatus;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.repository.IrrigationSessionRepository;
import com.hydroguard.backend.service.AiLearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiLearningServiceImpl implements AiLearningService {

    private final AiIrrigationPlanRepository aiIrrigationPlanRepository;
    private final IrrigationSessionRepository irrigationSessionRepository;

    @Override
    public AiLearningAnalysisResponse analyzeFarmLearning(Long farmId) {

        List<AiIrrigationPlan> plans =
                aiIrrigationPlanRepository.findByFarmId(farmId);

        List<IrrigationSession> sessions =
                irrigationSessionRepository
                        .findByFarmIdOrderByStartedAtDesc(farmId);

        int totalAiPlans = plans.size();

        int executedPlans = (int) plans.stream()
                .filter(plan ->
                        plan.getExecutionStartedAt() != null)
                .count();

        int completedPlans = (int) plans.stream()
                .filter(plan ->
                        plan.getExecutionStartedAt() != null &&
                                plan.getStatus() == AiPlanStatus.COMPLETED)
                .count();

        int failedPlans = (int) plans.stream()
                .filter(plan ->
                        plan.getExecutionStartedAt() != null &&
                                plan.getStatus() == AiPlanStatus.FAILED)
                .count();

        double completionRate =
                executedPlans == 0
                        ? 0.0
                        : (completedPlans * 100.0) / executedPlans;

        double averageRecommendedDuration =
                plans.stream()
                        .filter(plan ->
                                plan.getExecutionStartedAt() != null &&
                                        plan.getRecommendedDurationMinutes() != null &&
                                        plan.getRecommendedDurationMinutes() > 0)
                        .mapToInt(
                                AiIrrigationPlan::getRecommendedDurationMinutes
                        )
                        .average()
                        .orElse(0.0);

        double averageActualDurationSeconds =
                sessions.stream()
                        .filter(session ->
                                Boolean.TRUE.equals(session.getCompleted()) &&
                                        session.getDurationSeconds() != null)
                        .mapToLong(IrrigationSession::getDurationSeconds)
                        .average()
                        .orElse(0.0);

        double averageAiConfidence =
                plans.stream()
                        .filter(plan ->
                                plan.getConfidence() != null)
                        .mapToDouble(AiIrrigationPlan::getConfidence)
                        .average()
                        .orElse(0.0);

        String outcomeTrend =
                calculateOutcomeTrend(
                        executedPlans,
                        completedPlans,
                        failedPlans
                );

        return AiLearningAnalysisResponse.builder()
                .farmId(farmId)
                .totalAiPlans(totalAiPlans)
                .executedPlans(executedPlans)
                .completedPlans(completedPlans)
                .failedPlans(failedPlans)
                .completionRate(round(completionRate))
                .averageRecommendedDurationMinutes(
                        round(averageRecommendedDuration)
                )
                .averageActualDurationSeconds(
                        round(averageActualDurationSeconds)
                )
                .averageAiConfidence(
                        round(averageAiConfidence)
                )
                .outcomeTrend(outcomeTrend)
                .build();
    }

    private String calculateOutcomeTrend(
            int executedPlans,
            int completedPlans,
            int failedPlans
    ) {

        if (executedPlans == 0) {
            return "NO_DATA";
        }

        double completionRate =
                (completedPlans * 100.0) / executedPlans;

        if (failedPlans > completedPlans) {
            return "DECLINING";
        }

        if (completionRate >= 80.0) {
            return "STABLE";
        }

        return "NEEDS_REVIEW";
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}