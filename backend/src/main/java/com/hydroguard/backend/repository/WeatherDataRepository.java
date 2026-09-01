package com.hydroguard.backend.repository;

import com.hydroguard.backend.entity.WeatherData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WeatherDataRepository extends JpaRepository<WeatherData, Long> {

    List<WeatherData> findByFarmIdOrderByObservedAtDesc(Long farmId);

    Optional<WeatherData> findTopByFarmIdOrderByObservedAtDesc(Long farmId);
}