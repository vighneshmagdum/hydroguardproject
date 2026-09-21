package com.hydroguard.backend.scheduler;

import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.enums.AiPlanStatus;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.service.MqttService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AiPlanExecutionScheduler {

    private final AiIrrigationPlanRepository aiIrrigationPlanRepository;
    private final MqttService mqttService;
    @Scheduled(fixedRate = 5000)
    @Transactional
    public void checkExecutingAiPlans() {

        List<AiIrrigationPlan> executingPlans =
                aiIrrigationPlanRepository
                        .findByStatusAndExecutionStartedAtIsNotNull(
                                AiPlanStatus.EXECUTING
                        );

        if (executingPlans.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        for (AiIrrigationPlan plan : executingPlans) {

            if (plan.getRecommendedDurationMinutes() == null ||
                    plan.getRecommendedDurationMinutes() <= 0) {

                continue;
            }

            if (plan.getExecutionStartedAt() == null) {
                continue;
            }

            LocalDateTime expectedEndTime =
                    plan.getExecutionStartedAt()
                            .plusMinutes(
                                    plan.getRecommendedDurationMinutes()
                            );

            if (now.isBefore(expectedEndTime)) {
                continue;
            }

            stopAiIrrigation(plan);
        }
    }

    private void stopAiIrrigation(AiIrrigationPlan plan) {

        Device device = plan.getDevice();

        if (device == null) {
            markExecutionFailed(
                    plan,
                    "AI irrigation plan has no associated device."
            );
            return;
        }

        String deviceUuid =
                device.getDeviceUniqueIdentifier();

        if (deviceUuid == null || deviceUuid.isBlank()) {
            markExecutionFailed(
                    plan,
                    "Device has no MQTT unique identifier."
            );
            return;
        }

        String topic =
                "hydroguard/" +
                        deviceUuid +
                        "/server/watering_mode";

        String payload =
                "{\"watering\":\"off\"}";

        try {
            mqttService.publish(topic, payload);

            plan.setStatus(AiPlanStatus.STOPPING);
            aiIrrigationPlanRepository.save(plan);

            System.out.println(
                    "AI irrigation duration completed | " +
                            "planId=" + plan.getId() +
                            " | sending MQTT OFF | status=STOPPING"
            );
        } catch (Exception e) {

            markExecutionFailed(
                    plan,
                    "Failed to send MQTT OFF command: " +
                            e.getMessage()
            );
        }
    }

    private void markExecutionFailed(
            AiIrrigationPlan plan,
            String reason
    ) {

        plan.setStatus(AiPlanStatus.FAILED);
        plan.setRejectionReason(reason);

        aiIrrigationPlanRepository.save(plan);

        System.err.println(
                "AI irrigation execution failed | " +
                        "planId=" + plan.getId() +
                        " | reason=" + reason
        );
    }
}