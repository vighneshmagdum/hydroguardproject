package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.request.IrrigationScheduleRequest;
import com.hydroguard.backend.dto.response.IrrigationScheduleResponse;
import com.hydroguard.backend.service.IrrigationScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/irrigation-schedules")
@RequiredArgsConstructor
public class IrrigationScheduleController {

    private final IrrigationScheduleService irrigationScheduleService;

    @PostMapping
    public ResponseEntity<IrrigationScheduleResponse> createSchedule(
            @Valid @RequestBody IrrigationScheduleRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(irrigationScheduleService.createSchedule(request));
    }

    @GetMapping("/{scheduleId}")
    public ResponseEntity<IrrigationScheduleResponse> getSchedule(
            @PathVariable Long scheduleId) {

        return ResponseEntity.ok(
                irrigationScheduleService.getSchedule(scheduleId)
        );
    }

    @GetMapping("/farm/{farmId}")
    public ResponseEntity<List<IrrigationScheduleResponse>> getSchedulesByFarm(
            @PathVariable Long farmId) {

        return ResponseEntity.ok(
                irrigationScheduleService.getSchedulesByFarm(farmId)
        );
    }

    @PutMapping("/{scheduleId}")
    public ResponseEntity<IrrigationScheduleResponse> updateSchedule(
            @PathVariable Long scheduleId,
            @Valid @RequestBody IrrigationScheduleRequest request) {

        return ResponseEntity.ok(
                irrigationScheduleService.updateSchedule(
                        scheduleId,
                        request
                )
        );
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(
            @PathVariable Long scheduleId) {

        irrigationScheduleService.deleteSchedule(scheduleId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{scheduleId}/enable")
    public ResponseEntity<IrrigationScheduleResponse> enableSchedule(
            @PathVariable Long scheduleId) {

        return ResponseEntity.ok(
                irrigationScheduleService.enableSchedule(scheduleId)
        );
    }

    @PatchMapping("/{scheduleId}/disable")
    public ResponseEntity<IrrigationScheduleResponse> disableSchedule(
            @PathVariable Long scheduleId) {

        return ResponseEntity.ok(
                irrigationScheduleService.disableSchedule(scheduleId)
        );
    }
}