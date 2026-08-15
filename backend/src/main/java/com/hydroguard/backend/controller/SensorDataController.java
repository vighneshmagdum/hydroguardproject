package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.request.SensorDataRequest;
import com.hydroguard.backend.dto.response.ApiResponse;
import com.hydroguard.backend.dto.response.SensorDataResponse;
import com.hydroguard.backend.service.SensorDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sensor-data")
@RequiredArgsConstructor
public class SensorDataController {

    private final SensorDataService sensorDataService;

    @PostMapping
    public ResponseEntity<ApiResponse<SensorDataResponse>> createSensorData(
            @Valid @RequestBody SensorDataRequest request) {

        SensorDataResponse response =
                sensorDataService.createSensorData(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.<SensorDataResponse>builder()
                        .success(true)
                        .message("Sensor data recorded successfully")
                        .data(response)
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SensorDataResponse>>> getMySensorData() {

        List<SensorDataResponse> sensorData =
                sensorDataService.getMySensorData();

        return ResponseEntity.ok(
                ApiResponse.<List<SensorDataResponse>>builder()
                        .success(true)
                        .message("Sensor data retrieved successfully")
                        .data(sensorData)
                        .build()
        );
    }

    @GetMapping("/device/{deviceId}")
    public ResponseEntity<ApiResponse<List<SensorDataResponse>>> getSensorDataByDeviceId(
            @PathVariable Long deviceId) {

        List<SensorDataResponse> sensorData =
                sensorDataService.getSensorDataByDeviceId(deviceId);

        return ResponseEntity.ok(
                ApiResponse.<List<SensorDataResponse>>builder()
                        .success(true)
                        .message("Device sensor data retrieved successfully")
                        .data(sensorData)
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SensorDataResponse>> getSensorDataById(
            @PathVariable Long id) {

        SensorDataResponse response =
                sensorDataService.getSensorDataById(id);

        return ResponseEntity.ok(
                ApiResponse.<SensorDataResponse>builder()
                        .success(true)
                        .message("Sensor data retrieved successfully")
                        .data(response)
                        .build()
        );
    }
}