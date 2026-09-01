package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.response.ApiResponse;
import com.hydroguard.backend.dto.response.WeatherResponse;
import com.hydroguard.backend.service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;

    @GetMapping("/farm/{farmId}")
    public ResponseEntity<ApiResponse<WeatherResponse>> getLatestWeather(
            @PathVariable Long farmId) {

        WeatherResponse response =
                weatherService.getLatestWeatherForFarm(farmId);

        return ResponseEntity.ok(
                ApiResponse.<WeatherResponse>builder()
                        .success(true)
                        .message("Latest weather retrieved successfully")
                        .data(response)
                        .build()
        );
    }

    @PostMapping("/farm/{farmId}/fetch")
    public ResponseEntity<ApiResponse<WeatherResponse>> fetchWeather(
            @PathVariable Long farmId) {

        WeatherResponse response =
                weatherService.fetchAndSaveWeatherForFarm(farmId);

        return ResponseEntity.ok(
                ApiResponse.<WeatherResponse>builder()
                        .success(true)
                        .message("Weather fetched and saved successfully")
                        .data(response)
                        .build()
        );
    }
}