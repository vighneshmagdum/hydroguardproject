package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.dto.ai.AiOptimizationResponse;
import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.entity.IrrigationSession;
import com.hydroguard.backend.enums.AiPlanStatus;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.repository.IrrigationSessionRepository;
import com.hydroguard.backend.service.AiOptimizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiOptimizationServiceImpl
        implements AiOptimizationService {

    private final AiIrrigationPlanRepository aiIrrigationPlanRepository;
    private final IrrigationSessionRepository irrigationSessionRepository;

    @Override
    public AiOptimizationResponse analyzeFarmOptimization(
            Long farmId
    ) {

        List<AiIrrigationPlan> executedPlans =
                aiIrrigationPlanRepository
                        .findByFarmId(farmId)
                        .stream()
                        .filter(plan ->
                                plan.getExecutionStartedAt() != null)
                        .filter(plan ->
                                plan.getRecommendedDurationMinutes() != null)
                        .filter(plan ->
                                plan.getRecommendedDurationMinutes() > 0)
                        .toList();

        List<IrrigationSession> matchedSessions =
                new ArrayList<>();

        List<AiIrrigationPlan> matchedPlans =
                new ArrayList<>();

        for (AiIrrigationPlan plan : executedPlans) {

            IrrigationSession session =
                    irrigationSessionRepository
                            .findTopByAiIrrigationPlanIdOrderByStartedAtDesc(
                                    plan.getId()
                            )
                            .orElse(null);

            if (session == null) {
                continue;
            }

            if (!Boolean.TRUE.equals(session.getCompleted())) {
                continue;
            }

            if (session.getDurationSeconds() == null) {
                continue;
            }

            matchedPlans.add(plan);
            matchedSessions.add(session);
        }

        int analyzedExecutions =
                matchedPlans.size();

        if (analyzedExecutions < 3) {

            return AiOptimizationResponse.builder()
                    .farmId(farmId)
                    .optimizationStatus("INSUFFICIENT_DATA")
                    .analyzedExecutions(analyzedExecutions)
                    .averageRecommendedDurationMinutes(
                            calculateAverageRecommendedDuration(
                                    matchedPlans
                            )
                    )
                    .averageActualDurationSeconds(
                            calculateAverageActualDuration(
                                    matchedSessions
                            )
                    )
                    .averageDurationDifferenceSeconds(0.0)
                    .completionRate(
                            calculateCompletionRate(
                                    executedPlans
                            )
                    )
                    .optimizationSignal("NO_CHANGE")
                    .explanation(
                            "At least 3 completed AI execution outcomes " +
                                    "with an exact AI-plan-to-irrigation-session " +
                                    "match are required before identifying a " +
                                    "duration optimization pattern."
                    )
                    .build();
        }

        double averageRecommendedDurationMinutes =
                calculateAverageRecommendedDuration(
                        matchedPlans
                );

        double averageActualDurationSeconds =
                calculateAverageActualDuration(
                        matchedSessions
                );

        double averageRecommendedDurationSeconds =
                averageRecommendedDurationMinutes * 60.0;

        double averageDurationDifferenceSeconds =
                averageActualDurationSeconds
                        - averageRecommendedDurationSeconds;

        double completionRate =
                calculateCompletionRate(matchedPlans);

        String optimizationSignal =
                determineOptimizationSignal(
                        averageDurationDifferenceSeconds,
                        completionRate
                );

        return AiOptimizationResponse.builder()
                .farmId(farmId)
                .optimizationStatus("ANALYZED")
                .analyzedExecutions(analyzedExecutions)
                .averageRecommendedDurationMinutes(
                        round(averageRecommendedDurationMinutes)
                )
                .averageActualDurationSeconds(
                        round(averageActualDurationSeconds)
                )
                .averageDurationDifferenceSeconds(
                        round(averageDurationDifferenceSeconds)
                )
                .completionRate(
                        round(completionRate)
                )
                .optimizationSignal(optimizationSignal)
                .explanation(
                        buildExplanation(
                                optimizationSignal,
                                averageDurationDifferenceSeconds,
                                completionRate
                        )
                )
                .build();
    }

    private double calculateAverageRecommendedDuration(
            List<AiIrrigationPlan> plans
    ) {

        return plans.stream()
                .mapToInt(
                        AiIrrigationPlan::getRecommendedDurationMinutes
                )
                .average()
                .orElse(0.0);
    }

    private double calculateAverageActualDuration(
            List<IrrigationSession> sessions
    ) {

        return sessions.stream()
                .mapToLong(IrrigationSession::getDurationSeconds)
                .average()
                .orElse(0.0);
    }

    private double calculateCompletionRate(
            List<AiIrrigationPlan> plans
    ) {

        if (plans.isEmpty()) {
            return 0.0;
        }

        long completed =
                plans.stream()
                        .filter(plan ->
                                plan.getStatus() == AiPlanStatus.COMPLETED)
                        .count();

        return (completed * 100.0) / plans.size();
    }

    private String determineOptimizationSignal(
            double durationDifferenceSeconds,
            double completionRate
    ) {

        if (completionRate < 70.0) {
            return "REVIEW_EXECUTION";
        }

        if (durationDifferenceSeconds > 60.0) {
            return "POSSIBLE_LONGER_EXECUTION";
        }

        if (durationDifferenceSeconds < -60.0) {
            return "POSSIBLE_SHORTER_EXECUTION";
        }

        return "STABLE";
    }

    private String buildExplanation(
            String optimizationSignal,
            double durationDifferenceSeconds,
            double completionRate
    ) {

        return switch (optimizationSignal) {

            case "REVIEW_EXECUTION" ->
                    "Historical AI executions have a completion rate " +
                            "below 70%, so execution conditions should be reviewed " +
                            "before changing irrigation duration.";

            case "POSSIBLE_LONGER_EXECUTION" ->
                    "Historical completed sessions lasted more than " +
                            "60 seconds longer on average than the recommended " +
                            "duration. This is an optimization signal, not an " +
                            "automatic duration adjustment.";

            case "POSSIBLE_SHORTER_EXECUTION" ->
                    "Historical completed sessions lasted more than " +
                            "60 seconds less on average than the recommended " +
                            "duration. This is an optimization signal, not an " +
                            "automatic duration adjustment.";

            default ->
                    "Historical execution outcomes do not currently show " +
                            "a strong duration optimization signal.";
        };
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}