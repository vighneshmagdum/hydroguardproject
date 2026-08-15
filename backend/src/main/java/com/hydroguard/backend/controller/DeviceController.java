package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.request.DeviceRequest;
import com.hydroguard.backend.dto.response.ApiResponse;
import com.hydroguard.backend.dto.response.DeviceResponse;
import com.hydroguard.backend.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping
    public ResponseEntity<ApiResponse<DeviceResponse>> createDevice(
            @Valid @RequestBody DeviceRequest request) {

        DeviceResponse response = deviceService.createDevice(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.<DeviceResponse>builder()
                        .success(true)
                        .message("Device created successfully")
                        .data(response)
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DeviceResponse>>> getMyDevices() {

        List<DeviceResponse> devices = deviceService.getMyDevices();

        return ResponseEntity.ok(
                ApiResponse.<List<DeviceResponse>>builder()
                        .success(true)
                        .message("Devices retrieved successfully")
                        .data(devices)
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DeviceResponse>> getDeviceById(
            @PathVariable Long id) {

        DeviceResponse response = deviceService.getDeviceById(id);

        return ResponseEntity.ok(
                ApiResponse.<DeviceResponse>builder()
                        .success(true)
                        .message("Device retrieved successfully")
                        .data(response)
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DeviceResponse>> updateDevice(
            @PathVariable Long id,
            @Valid @RequestBody DeviceRequest request) {

        DeviceResponse response = deviceService.updateDevice(id, request);

        return ResponseEntity.ok(
                ApiResponse.<DeviceResponse>builder()
                        .success(true)
                        .message("Device updated successfully")
                        .data(response)
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDevice(
            @PathVariable Long id) {

        deviceService.deleteDevice(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Device deleted successfully")
                        .data(null)
                        .build()
        );
    }
}