package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.response.ApiResponse;
import com.hydroguard.backend.dto.device.DeviceConfigurationRequest;
import com.hydroguard.backend.dto.device.DeviceConfigurationResponse;
import com.hydroguard.backend.service.DeviceConfigurationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceConfigurationController {

    private final DeviceConfigurationService deviceConfigurationService;

    @GetMapping("/{deviceId}/configuration")
    public ResponseEntity<ApiResponse<DeviceConfigurationResponse>> getConfiguration(
            @PathVariable Long deviceId) {

        DeviceConfigurationResponse configuration =
                deviceConfigurationService.getConfiguration(deviceId);

        return ResponseEntity.ok(
                ApiResponse.<DeviceConfigurationResponse>builder()
                        .success(true)
                        .message("Device configuration retrieved successfully")
                        .data(configuration)
                        .build()
        );
    }

    @PutMapping("/{deviceId}/configuration")
    public ResponseEntity<ApiResponse<DeviceConfigurationResponse>> updateConfiguration(
            @PathVariable Long deviceId,
            @Valid @RequestBody DeviceConfigurationRequest request) {

        DeviceConfigurationResponse configuration =
                deviceConfigurationService.updateConfiguration(
                        deviceId,
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.<DeviceConfigurationResponse>builder()
                        .success(true)
                        .message("Device configuration updated and sent to device successfully")
                        .data(configuration)
                        .build()
        );
    }
}