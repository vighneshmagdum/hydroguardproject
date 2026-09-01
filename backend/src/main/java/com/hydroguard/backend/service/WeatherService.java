package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.response.WeatherResponse;

public interface WeatherService {

    WeatherResponse getLatestWeatherForFarm(Long farmId);

    WeatherResponse fetchAndSaveWeatherForFarm(Long farmId);
}