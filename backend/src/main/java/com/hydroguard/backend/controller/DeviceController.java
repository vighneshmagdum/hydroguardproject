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
import com.hydroguard.backend.dto.request.DeviceUniqueIdentifierRequest;
import com.hydroguard.backend.service.DeviceStatusCheckService;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final DeviceStatusCheckService deviceStatusCheckService;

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

    @PutMapping("/{id}/unique-identifier")
    public ResponseEntity<ApiResponse<DeviceResponse>> assignDeviceUniqueIdentifier(
            @PathVariable Long id,
            @Valid @RequestBody DeviceUniqueIdentifierRequest request) {

        DeviceResponse response =
                deviceService.assignDeviceUniqueIdentifier(id, request);

        return ResponseEntity.ok(
                ApiResponse.<DeviceResponse>builder()
                        .success(true)
                        .message("Device unique identifier assigned successfully")
                        .data(response)
                        .build()
        );
    }
    @PostMapping("/{id}/pump/on")
    public ResponseEntity<ApiResponse<Void>> turnPumpOn(
            @PathVariable Long id) {

        deviceService.turnPumpOn(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Pump ON command sent successfully")
                        .data(null)
                        .build()
        );
    }

    @PostMapping("/{id}/pump/off")
    public ResponseEntity<ApiResponse<Void>> turnPumpOff(
            @PathVariable Long id) {

        deviceService.turnPumpOff(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Pump OFF command sent successfully")
                        .data(null)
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
    @GetMapping("/{id}/status/check")
    public ResponseEntity<ApiResponse<Boolean>> checkDeviceOnline(
            @PathVariable Long id) {

        boolean response = deviceStatusCheckService.checkDeviceOnline(id);

        return ResponseEntity.ok(
                ApiResponse.<Boolean>builder()
                        .success(true)
                        .message("Device status check request sent successfully")
                        .data(response)
                        .build()
        );
    }
}