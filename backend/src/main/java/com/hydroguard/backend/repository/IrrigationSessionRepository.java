package com.hydroguard.backend.repository;

import com.hydroguard.backend.entity.IrrigationSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IrrigationSessionRepository
        extends JpaRepository<IrrigationSession, Long> {

    List<IrrigationSession> findByFarmIdOrderByStartedAtDesc(Long farmId);

    List<IrrigationSession> findByDeviceIdOrderByStartedAtDesc(Long deviceId);

    Optional<IrrigationSession> findTopByFarmIdAndCompletedFalseOrderByStartedAtDesc(
            Long farmId
    );

    Optional<IrrigationSession> findTopByDeviceIdAndCompletedFalseOrderByStartedAtDesc(
            Long deviceId
    );

    Optional<IrrigationSession> findTopByAiIrrigationPlanIdOrderByStartedAtDesc(
            Long aiPlanId
    );
}