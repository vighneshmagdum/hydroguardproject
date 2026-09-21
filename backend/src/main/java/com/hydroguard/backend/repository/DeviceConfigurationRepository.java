package com.hydroguard.backend.repository;

import com.hydroguard.backend.entity.DeviceConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeviceConfigurationRepository extends JpaRepository<DeviceConfiguration, Long> {

    Optional<DeviceConfiguration> findByDeviceId(Long deviceId);

    boolean existsByDeviceId(Long deviceId);
}