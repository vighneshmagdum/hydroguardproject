package com.hydroguard.backend.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydroguard.backend.dto.response.WeatherResponse;
import com.hydroguard.backend.entity.Farm;
import com.hydroguard.backend.entity.WeatherData;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.FarmRepository;
import com.hydroguard.backend.repository.WeatherDataRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class WeatherServiceImpl implements WeatherService {

    private final FarmRepository farmRepository;
    private final WeatherDataRepository weatherDataRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(java.time.Duration.ofSeconds(10))
                    .build();

    private static final String GEOCODING_URL =
            "https://geocoding-api.open-meteo.com/v1/search";

    private static final String WEATHER_URL =
            "https://api.open-meteo.com/v1/forecast";

    @Override
    @Transactional(readOnly = true)
    public WeatherResponse getLatestWeatherForFarm(Long farmId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getOwnedFarm(farmId, userDetails);

        WeatherData weatherData =
                weatherDataRepository
                        .findTopByFarmIdOrderByObservedAtDesc(farm.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "No weather data found for farm ID: " + farmId
                                )
                        );

        return mapToResponse(weatherData);
    }

    @Override
    public WeatherResponse fetchAndSaveWeatherForFarm(Long farmId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getOwnedFarm(farmId, userDetails);

        if (farm.getLocation() == null
                || farm.getLocation().isBlank()) {

            throw new IllegalArgumentException(
                    "Farm location is required to fetch weather data"
            );
        }

        try {

            /*
             * Step 1:
             * Convert the customer's farm location into
             * latitude and longitude.
             */
            JsonNode locationData =
                    geocodeLocation(farm.getLocation());

            JsonNode results = locationData.get("results");

            if (results == null || !results.isArray() || results.isEmpty()) {

                throw new IllegalArgumentException(
                        "Could not find coordinates for farm location: "
                                + farm.getLocation()
                );
            }

            JsonNode firstResult = results.get(0);

            double latitude =
                    firstResult.get("latitude").asDouble();

            double longitude =
                    firstResult.get("longitude").asDouble();

            /*
             * Step 2:
             * Retrieve weather for the coordinates.
             */
            JsonNode weatherData =
                    fetchWeather(latitude, longitude);

            /*
             * Step 3:
             * Extract the current weather values.
             */
            JsonNode current =
                    weatherData.get("current");

            if (current == null) {
                throw new IllegalStateException(
                        "Weather provider returned no current weather data"
                );
            }

            Double temperature =
                    getNullableDouble(current, "temperature_2m");

            Double humidity =
                    getNullableDouble(current, "relative_humidity_2m");

            Double rainfall =
                    getNullableDouble(current, "rain");

            Double windSpeed =
                    getNullableDouble(current, "wind_speed_10m");

            /*
             * Current precipitation probability is obtained
             * from the hourly forecast.
             */
            Double precipitationProbability =
                    extractCurrentPrecipitationProbability(
                            weatherData
                    );

            /*
             * ET0 is an hourly agricultural water-demand
             * indicator. We use the current hour when available.
             */
            Double evapotranspiration =
                    extractCurrentEvapotranspiration(
                            weatherData
                    );

            /*
             * Step 4:
             * Store normalized HydroGuard weather data.
             */
            WeatherData savedWeather =
                    weatherDataRepository.save(
                            WeatherData.builder()
                                    .farm(farm)
                                    .latitude(latitude)
                                    .longitude(longitude)
                                    .temperature(temperature)
                                    .humidity(humidity)
                                    .precipitationProbability(
                                            precipitationProbability
                                    )
                                    .rainfall(rainfall)
                                    .windSpeed(windSpeed)
                                    .evapotranspiration(
                                            evapotranspiration
                                    )
                                    .observedAt(LocalDateTime.now())
                                    .build()
                    );

            return mapToResponse(savedWeather);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Weather request was interrupted",
                    e
            );

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Failed to communicate with weather provider",
                    e
            );
        }
    }

    private JsonNode geocodeLocation(String location)
            throws IOException, InterruptedException {

        String encodedLocation =
                URLEncoder.encode(
                        location,
                        StandardCharsets.UTF_8
                );

        String url =
                GEOCODING_URL
                        + "?name="
                        + encodedLocation
                        + "&count=1"
                        + "&language=en"
                        + "&format=json";

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        validateHttpResponse(response, "geocoding");

        return objectMapper.readTree(response.body());
    }

    private JsonNode fetchWeather(
            double latitude,
            double longitude
    ) throws IOException, InterruptedException {

        String url =
                WEATHER_URL
                        + "?latitude=" + latitude
                        + "&longitude=" + longitude
                        + "&current="
                        + "temperature_2m,"
                        + "relative_humidity_2m,"
                        + "rain,"
                        + "wind_speed_10m"
                        + "&hourly="
                        + "precipitation_probability,"
                        + "et0_fao_evapotranspiration"
                        + "&forecast_days=1"
                        + "&timezone=auto";

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        validateHttpResponse(response, "weather");

        return objectMapper.readTree(response.body());
    }

    private Double extractCurrentPrecipitationProbability(
            JsonNode weatherData
    ) {

        JsonNode hourly =
                weatherData.get("hourly");

        if (hourly == null) {
            return null;
        }

        JsonNode values =
                hourly.get("precipitation_probability");

        if (values == null
                || !values.isArray()
                || values.isEmpty()) {

            return null;
        }

        return values.get(0).isNull()
                ? null
                : values.get(0).asDouble();
    }

    private Double extractCurrentEvapotranspiration(
            JsonNode weatherData
    ) {

        JsonNode hourly =
                weatherData.get("hourly");

        if (hourly == null) {
            return null;
        }

        JsonNode values =
                hourly.get("et0_fao_evapotranspiration");

        if (values == null
                || !values.isArray()
                || values.isEmpty()) {

            return null;
        }

        return values.get(0).isNull()
                ? null
                : values.get(0).asDouble();
    }

    private Double getNullableDouble(
            JsonNode node,
            String field
    ) {

        JsonNode value = node.get(field);

        if (value == null || value.isNull()) {
            return null;
        }

        return value.asDouble();
    }

    private void validateHttpResponse(
            HttpResponse<String> response,
            String operation
    ) {

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new IllegalStateException(
                    "Weather provider " + operation
                            + " request failed with HTTP status "
                            + response.statusCode()
            );
        }
    }

    private Farm getOwnedFarm(
            Long farmId,
            CustomUserDetails userDetails
    ) {

        Farm farm =
                farmRepository.findById(farmId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Farm not found with ID: " + farmId
                                )
                        );

        if (farm.getCustomer() == null
                || !farm.getCustomer()
                .getId()
                .equals(userDetails.getId())) {

            throw new ResourceNotFoundException(
                    "Farm not found with ID: " + farmId
            );
        }

        return farm;
    }

    private CustomUserDetails getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal()
                instanceof CustomUserDetails userDetails)) {

            throw new IllegalStateException(
                    "Authenticated customer not found"
            );
        }

        return userDetails;
    }

    private WeatherResponse mapToResponse(
            WeatherData weatherData
    ) {

        Farm farm = weatherData.getFarm();

        return WeatherResponse.builder()
                .id(weatherData.getId())
                .farmId(farm.getId())
                .farmLocation(farm.getLocation())
                .latitude(weatherData.getLatitude())
                .longitude(weatherData.getLongitude())
                .temperature(weatherData.getTemperature())
                .humidity(weatherData.getHumidity())
                .precipitationProbability(
                        weatherData.getPrecipitationProbability()
                )
                .rainfall(weatherData.getRainfall())
                .windSpeed(weatherData.getWindSpeed())
                .evapotranspiration(
                        weatherData.getEvapotranspiration()
                )
                .observedAt(weatherData.getObservedAt())
                .build();
    }
}