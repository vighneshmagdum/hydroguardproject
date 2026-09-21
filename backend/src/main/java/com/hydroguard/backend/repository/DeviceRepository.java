package com.hydroguard.backend.repository;

import com.hydroguard.backend.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    Optional<Device> findByDeviceId(String deviceId);

    Optional<Device> findByDeviceUniqueIdentifier(String deviceUniqueIdentifier);

    List<Device> findByCustomerId(Long customerId);

    boolean existsByDeviceId(String deviceId);

    boolean existsByDeviceUniqueIdentifier(String deviceUniqueIdentifier);
}