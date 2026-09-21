package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.dto.ai.AiPlanExecutionResponse;
import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.enums.AiPlanStatus;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.service.AiPlanExecutionService;
import com.hydroguard.backend.service.MqttService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AiPlanExecutionServiceImpl
        implements AiPlanExecutionService {

    private final AiIrrigationPlanRepository aiIrrigationPlanRepository;
    private final MqttService mqttService;

    @Override
    @Transactional
    public AiPlanExecutionResponse executePlan(Long planId) {

        AiIrrigationPlan plan =
                aiIrrigationPlanRepository.findById(planId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "AI irrigation plan not found: " + planId
                                )
                        );

        if (plan.getStatus() != AiPlanStatus.APPROVED) {
            throw new IllegalStateException(
                    "AI irrigation plan must be APPROVED before execution. " +
                            "Current status: " + plan.getStatus()
            );
        }

        if (!Boolean.TRUE.equals(plan.getShouldIrrigate())) {

            plan.setStatus(AiPlanStatus.COMPLETED);
            plan.setExecutionCompletedAt(LocalDateTime.now());

            aiIrrigationPlanRepository.save(plan);

            return toResponse(plan);
        }

        if (plan.getRecommendedDurationMinutes() == null ||
                plan.getRecommendedDurationMinutes() <= 0) {

            throw new IllegalStateException(
                    "Approved irrigation plan has an invalid duration."
            );
        }

        Device device = plan.getDevice();

        if (device == null) {
            throw new IllegalStateException(
                    "AI irrigation plan has no associated device."
            );
        }

        String deviceUuid = device.getDeviceUniqueIdentifier();

        if (deviceUuid == null || deviceUuid.isBlank()) {
            throw new IllegalStateException(
                    "Device has no MQTT unique identifier."
            );
        }

        plan.setStatus(AiPlanStatus.EXECUTING);
        plan.setExecutionStartedAt(LocalDateTime.now());

        aiIrrigationPlanRepository.save(plan);

        try {

            String topic =
                    "hydroguard/" +
                            deviceUuid +
                            "/server/watering_mode";

            String payload =
                    "{\"watering\":\"on\"}";

            mqttService.publish(topic, payload);

            return toResponse(plan);

        } catch (Exception e) {

            plan.setStatus(AiPlanStatus.FAILED);

            aiIrrigationPlanRepository.save(plan);

            throw new RuntimeException(
                    "Failed to execute approved AI irrigation plan",
                    e
            );
        }
    }

    private AiPlanExecutionResponse toResponse(
            AiIrrigationPlan plan
    ) {

        return AiPlanExecutionResponse.builder()
                .planId(plan.getId())
                .farmId(
                        plan.getFarm() != null
                                ? plan.getFarm().getId()
                                : null
                )
                .deviceId(
                        plan.getDevice() != null
                                ? plan.getDevice().getId()
                                : null
                )
                .status(plan.getStatus())
                .shouldIrrigate(plan.getShouldIrrigate())
                .recommendedDurationMinutes(
                        plan.getRecommendedDurationMinutes()
                )
                .executionStartedAt(plan.getExecutionStartedAt())
                .executionCompletedAt(
                        plan.getExecutionCompletedAt()
                )
                .build();
    }
}