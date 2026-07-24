package com.hydroguard.backend.repository;

import com.hydroguard.backend.entity.Pump;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PumpRepository extends JpaRepository<Pump, Long> {
}