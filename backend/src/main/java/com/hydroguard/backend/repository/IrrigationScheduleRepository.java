package com.hydroguard.backend.repository;

import com.hydroguard.backend.entity.IrrigationSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IrrigationScheduleRepository
        extends JpaRepository<IrrigationSchedule, Long> {

    List<IrrigationSchedule> findByFarmId(Long farmId);

    List<IrrigationSchedule> findByFarmIdAndEnabledTrue(Long farmId);

    List<IrrigationSchedule> findByEnabledTrue();
}