package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.request.FarmRequest;
import com.hydroguard.backend.dto.response.ApiResponse;
import com.hydroguard.backend.dto.response.FarmResponse;
import com.hydroguard.backend.service.FarmService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/farms")
@RequiredArgsConstructor
public class FarmController {

    private final FarmService farmService;

    @PostMapping
    public ResponseEntity<ApiResponse<FarmResponse>> createFarm(
            @Valid @RequestBody FarmRequest request) {

        FarmResponse response = farmService.createFarm(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.<FarmResponse>builder()
                        .success(true)
                        .message("Farm created successfully")
                        .data(response)
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FarmResponse>>> getMyFarms() {

        List<FarmResponse> farms = farmService.getMyFarms();

        return ResponseEntity.ok(
                ApiResponse.<List<FarmResponse>>builder()
                        .success(true)
                        .message("Farms retrieved successfully")
                        .data(farms)
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FarmResponse>> getFarmById(
            @PathVariable Long id) {

        FarmResponse response = farmService.getFarmById(id);

        return ResponseEntity.ok(
                ApiResponse.<FarmResponse>builder()
                        .success(true)
                        .message("Farm retrieved successfully")
                        .data(response)
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FarmResponse>> updateFarm(
            @PathVariable Long id,
            @Valid @RequestBody FarmRequest request) {

        FarmResponse response = farmService.updateFarm(id, request);

        return ResponseEntity.ok(
                ApiResponse.<FarmResponse>builder()
                        .success(true)
                        .message("Farm updated successfully")
                        .data(response)
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFarm(
            @PathVariable Long id) {

        farmService.deleteFarm(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Farm deleted successfully")
                        .data(null)
                        .build()
        );
    }

    @PostMapping("/{farmId}/device/{deviceId}")
    public ResponseEntity<ApiResponse<FarmResponse>> assignDevice(
            @PathVariable Long farmId,
            @PathVariable Long deviceId) {

        FarmResponse response =
                farmService.assignDevice(farmId, deviceId);

        return ResponseEntity.ok(
                ApiResponse.<FarmResponse>builder()
                        .success(true)
                        .message("Device assigned to farm successfully")
                        .data(response)
                        .build()
        );
    }

    @DeleteMapping("/{farmId}/device")
    public ResponseEntity<ApiResponse<Void>> unassignDevice(
            @PathVariable Long farmId) {

        farmService.unassignDevice(farmId);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Device unassigned from farm successfully")
                        .data(null)
                        .build()
        );
    }
}