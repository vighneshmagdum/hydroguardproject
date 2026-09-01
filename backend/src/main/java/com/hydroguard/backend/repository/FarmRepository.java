package com.hydroguard.backend.repository;

import com.hydroguard.backend.entity.Farm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FarmRepository extends JpaRepository<Farm, Long> {

    List<Farm> findByCustomerId(Long customerId);

    Optional<Farm> findByDeviceId(Long deviceId);

    boolean existsByDeviceId(Long deviceId);
}