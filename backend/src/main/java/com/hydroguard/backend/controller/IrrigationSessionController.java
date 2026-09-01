package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.response.ApiResponse;
import com.hydroguard.backend.dto.response.IrrigationSessionResponse;
import com.hydroguard.backend.service.IrrigationSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/irrigation")
@RequiredArgsConstructor
public class IrrigationSessionController {

    private final IrrigationSessionService irrigationSessionService;

    @PostMapping("/farm/{farmId}/device/{deviceId}/start")
    public ResponseEntity<ApiResponse<IrrigationSessionResponse>> startSession(
            @PathVariable Long farmId,
            @PathVariable Long deviceId) {

        IrrigationSessionResponse response =
                irrigationSessionService.startSession(farmId, deviceId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ApiResponse.<IrrigationSessionResponse>builder()
                                .success(true)
                                .message("Irrigation session started successfully")
                                .data(response)
                                .build()
                );
    }

    @PutMapping("/{sessionId}/complete")
    public ResponseEntity<ApiResponse<IrrigationSessionResponse>> completeSession(
            @PathVariable Long sessionId,
            @RequestParam(required = false) Double waterUsedMillilitres) {

        IrrigationSessionResponse response =
                irrigationSessionService.completeSession(
                        sessionId,
                        waterUsedMillilitres
                );

        return ResponseEntity.ok(
                ApiResponse.<IrrigationSessionResponse>builder()
                        .success(true)
                        .message("Irrigation session completed successfully")
                        .data(response)
                        .build()
        );
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<IrrigationSessionResponse>> getSessionById(
            @PathVariable Long sessionId) {

        IrrigationSessionResponse response =
                irrigationSessionService.getSessionById(sessionId);

        return ResponseEntity.ok(
                ApiResponse.<IrrigationSessionResponse>builder()
                        .success(true)
                        .message("Irrigation session retrieved successfully")
                        .data(response)
                        .build()
        );
    }

    @GetMapping("/farm/{farmId}")
    public ResponseEntity<ApiResponse<List<IrrigationSessionResponse>>> getFarmSessions(
            @PathVariable Long farmId) {

        List<IrrigationSessionResponse> sessions =
                irrigationSessionService.getFarmSessions(farmId);

        return ResponseEntity.ok(
                ApiResponse.<List<IrrigationSessionResponse>>builder()
                        .success(true)
                        .message("Farm irrigation history retrieved successfully")
                        .data(sessions)
                        .build()
        );
    }

    @GetMapping("/device/{deviceId}")
    public ResponseEntity<ApiResponse<List<IrrigationSessionResponse>>> getDeviceSessions(
            @PathVariable Long deviceId) {

        List<IrrigationSessionResponse> sessions =
                irrigationSessionService.getDeviceSessions(deviceId);

        return ResponseEntity.ok(
                ApiResponse.<List<IrrigationSessionResponse>>builder()
                        .success(true)
                        .message("Device irrigation history retrieved successfully")
                        .data(sessions)
                        .build()
        );
    }
}