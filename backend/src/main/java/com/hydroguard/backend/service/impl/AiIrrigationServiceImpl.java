package com.hydroguard.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydroguard.backend.dto.ai.AiIrrigationPlanResponse;
import com.hydroguard.backend.dto.ai.FarmAiContext;
import com.hydroguard.backend.service.AiIrrigationService;
import com.hydroguard.backend.service.FarmAiContextService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.entity.Farm;
import com.hydroguard.backend.enums.AiPlanStatus;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.repository.FarmRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiIrrigationServiceImpl implements AiIrrigationService {

    private final ObjectMapper objectMapper;
    private final FarmAiContextService farmAiContextService;

    private final AiIrrigationPlanRepository aiIrrigationPlanRepository;
    private final FarmRepository farmRepository;

    @Value("${hydroguard.ai-service.url:http://127.0.0.1:8000}")
    private String aiServiceUrl;

    @Override
    public AiIrrigationPlanResponse generateIrrigationPlan(Long farmId) {

        FarmAiContext context =
                farmAiContextService.buildContext(farmId);

        try {

            String urlString =
                    aiServiceUrl + "/api/irrigation/plan";

            String requestBody =
                    objectMapper.writeValueAsString(context);

            byte[] requestBytes =
                    requestBody.getBytes(StandardCharsets.UTF_8);

            log.debug(
                    "Sending AI irrigation plan request | farmId={} | url={} | requestBytes={}",
                    farmId,
                    urlString,
                    requestBytes.length
            );

            URL url = new URL(urlString);

            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setDoOutput(true);

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            connection.setFixedLengthStreamingMode(
                    requestBytes.length
            );

            try (OutputStream outputStream =
                         connection.getOutputStream()) {

                outputStream.write(requestBytes);
                outputStream.flush();
            }

            int statusCode =
                    connection.getResponseCode();

            InputStream responseStream =
                    statusCode >= 400
                            ? connection.getErrorStream()
                            : connection.getInputStream();

            String responseBody =
                    new String(
                            responseStream.readAllBytes(),
                            StandardCharsets.UTF_8
                    );

            log.debug(
                    "AI irrigation plan response received | farmId={} | status={}",
                    farmId,
                    statusCode
            );

            if (statusCode < 200 || statusCode >= 300) {
                log.error(
                        "AI service returned an unsuccessful HTTP status | farmId={} | status={}",
                        farmId,
                        statusCode
                );

                throw new RuntimeException(
                        "AI service returned HTTP " +
                                statusCode
                );
            }

            AiIrrigationPlanResponse response =
                    objectMapper.readValue(
                            responseBody,
                            AiIrrigationPlanResponse.class
                    );

            Farm farm = farmRepository.findById(farmId)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Farm not found: " + farmId
                            )
                    );

            Device device = farm.getDevice();

            AiIrrigationPlan plan = AiIrrigationPlan.builder()
                    .farm(farm)
                    .device(device)
                    .shouldIrrigate(
                            response.getRecommendation().isShouldIrrigate()
                    )
                    .recommendedDurationMinutes(
                            response.getRecommendation()
                                    .getRecommendedDurationMinutes()
                    )
                    .reason(
                            response.getRecommendation()
                                    .getReason()
                    )
                    .confidence(
                            response.getRecommendation()
                                    .getConfidence()
                    )
                    .considerations(
                            objectMapper.writeValueAsString(
                                    response.getConsiderations()
                            )
                    )
                    .status(AiPlanStatus.PENDING_APPROVAL)
                    .generatedAt(LocalDateTime.now())
                    .build();

            aiIrrigationPlanRepository.save(plan);

            response.setPlanId(plan.getId());
            return response;

        } catch (Exception e) {

            log.error(
                    "Failed to communicate with AI irrigation service | farmId={}",
                    farmId,
                    e
            );

            throw new RuntimeException(
                    "Failed to communicate with AI irrigation service",
                    e
            );
        }
    }
}