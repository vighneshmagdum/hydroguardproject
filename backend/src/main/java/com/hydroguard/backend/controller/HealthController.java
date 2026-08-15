package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.response.ApiResponse;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/test-error")
    public void testError() {
        throw new ResourceNotFoundException("This is a test exception.");
    }
    @GetMapping("/api/health")
    public ApiResponse<Map<String, Object>> health() {

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("status", "UP");
        data.put("application", "HydroGuard Backend");
        data.put("version", "1.0.0");
        data.put("timestamp", LocalDateTime.now());

        return new ApiResponse<>(
                true,
                "Backend is running successfully",
                data
        );
    }
}