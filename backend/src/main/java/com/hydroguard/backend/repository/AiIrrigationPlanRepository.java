package com.hydroguard.backend.repository;

import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.enums.AiPlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiIrrigationPlanRepository
        extends JpaRepository<AiIrrigationPlan, Long> {

    List<AiIrrigationPlan> findByFarmId(Long farmId);

    List<AiIrrigationPlan> findByFarmIdAndStatus(
            Long farmId,
            AiPlanStatus status
    );

    List<AiIrrigationPlan> findByStatusAndExecutionStartedAtIsNotNull(
            AiPlanStatus status
    );
    List<AiIrrigationPlan> findByStatusInAndExecutionStartedAtIsNotNull(
            List<AiPlanStatus> statuses
    );
}