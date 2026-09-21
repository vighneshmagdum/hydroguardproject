package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.enums.AiPlanStatus;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.service.AiPlanCompletionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AiPlanCompletionServiceImpl
        implements AiPlanCompletionService {

    private final AiIrrigationPlanRepository aiIrrigationPlanRepository;
    private final DeviceRepository deviceRepository;

    @Override
    @Transactional
    public void completeExecutingPlanForDevice(
            String deviceUniqueIdentifier
    ) {

        Device device =
                deviceRepository
                        .findByDeviceUniqueIdentifier(
                                deviceUniqueIdentifier
                        )
                        .orElse(null);

        if (device == null) {
            System.err.println(
                    "Cannot complete AI plan. Device not found | " +
                            "deviceUniqueIdentifier=" +
                            deviceUniqueIdentifier
            );
            return;
        }

        List<AiIrrigationPlan> plans =
                aiIrrigationPlanRepository
                        .findByStatusInAndExecutionStartedAtIsNotNull(
                                List.of(
                                        AiPlanStatus.EXECUTING,
                                        AiPlanStatus.STOPPING
                                )
                        );

        LocalDateTime now = LocalDateTime.now();

        for (AiIrrigationPlan plan : plans) {

            if (plan.getDevice() == null) {
                continue;
            }

            if (!device.getId().equals(
                    plan.getDevice().getId()
            )) {
                continue;
            }

            plan.setStatus(AiPlanStatus.COMPLETED);
            plan.setExecutionCompletedAt(now);

            aiIrrigationPlanRepository.save(plan);

            System.out.println(
                    "AI irrigation plan completed | " +
                            "planId=" + plan.getId() +
                            " | deviceId=" + device.getId()
            );

            return;
        }
    }
}