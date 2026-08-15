package com.hydroguard.backend.repository;

import com.hydroguard.backend.entity.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    List<SensorData> findByDeviceIdOrderByTimestampDesc(Long deviceId);
}