package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.request.FarmRequest;
import com.hydroguard.backend.dto.response.FarmResponse;

import java.util.List;

public interface FarmService {

    FarmResponse createFarm(FarmRequest request);

    List<FarmResponse> getMyFarms();

    FarmResponse getFarmById(Long farmId);

    FarmResponse updateFarm(Long farmId, FarmRequest request);

    void deleteFarm(Long farmId);

    FarmResponse assignDevice(Long farmId, Long deviceId);

    void unassignDevice(Long farmId);
}