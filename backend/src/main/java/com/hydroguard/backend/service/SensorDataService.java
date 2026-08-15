package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.request.SensorDataRequest;
import com.hydroguard.backend.dto.response.SensorDataResponse;

import java.util.List;

public interface SensorDataService {

    SensorDataResponse createSensorData(SensorDataRequest request);

    List<SensorDataResponse> getMySensorData();

    List<SensorDataResponse> getSensorDataByDeviceId(Long deviceId);

    SensorDataResponse getSensorDataById(Long id);
}