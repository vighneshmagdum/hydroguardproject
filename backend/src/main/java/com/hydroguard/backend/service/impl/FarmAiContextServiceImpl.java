package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.dto.ai.AiLearningAnalysisResponse;
import com.hydroguard.backend.dto.ai.FarmAiContext;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.entity.Farm;
import com.hydroguard.backend.entity.IrrigationSession;
import com.hydroguard.backend.entity.SensorData;
import com.hydroguard.backend.entity.WeatherData;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.FarmRepository;
import com.hydroguard.backend.repository.IrrigationSessionRepository;
import com.hydroguard.backend.repository.SensorDataRepository;
import com.hydroguard.backend.repository.WeatherDataRepository;
import com.hydroguard.backend.service.AiLearningService;
import com.hydroguard.backend.service.FarmAiContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hydroguard.backend.entity.IrrigationSchedule;
import com.hydroguard.backend.repository.IrrigationScheduleRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FarmAiContextServiceImpl implements FarmAiContextService {

    private final FarmRepository farmRepository;
    private final SensorDataRepository sensorDataRepository;
    private final WeatherDataRepository weatherDataRepository;
    private final IrrigationSessionRepository irrigationSessionRepository;
    private final IrrigationScheduleRepository irrigationScheduleRepository;
    private final AiLearningService aiLearningService;

    @Override
    public FarmAiContext buildContext(Long farmId) {

        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Farm not found with ID: " + farmId
                        )
                );

        Device device = farm.getDevice();

        SensorData latestTelemetry = null;
        if (device != null) {
            List<SensorData> telemetry =
                    sensorDataRepository
                            .findByDeviceIdOrderByTimestampDesc(device.getId());

            if (!telemetry.isEmpty()) {
                latestTelemetry = telemetry.get(0);
            }
        }

        WeatherData latestWeather =
                weatherDataRepository
                        .findTopByFarmIdOrderByObservedAtDesc(farmId)
                        .orElse(null);

        List<IrrigationSession> irrigationSessions =
                irrigationSessionRepository
                        .findByFarmIdOrderByStartedAtDesc(farmId)
                        .stream()
                        .limit(10)
                        .toList();
        List<IrrigationSchedule> irrigationSchedules =
                irrigationScheduleRepository
                        .findByFarmIdAndEnabledTrue(farmId);
        AiLearningAnalysisResponse learningAnalysis =
                aiLearningService.analyzeFarmLearning(farmId);

        return FarmAiContext.builder()
                .farmId(farm.getId())
                .farmName(farm.getName())
                .farmLocation(farm.getLocation())
                .cropType(farm.getCropType())
                .soilType(farm.getSoilType())
                .area(farm.getArea())
                .device(buildDeviceContext(device))
                .weather(buildWeatherContext(latestWeather))
                .telemetry(buildTelemetryContext(latestTelemetry))
                .recentIrrigationSessions(
                        irrigationSessions.stream()
                                .map(this::buildIrrigationContext)
                                .toList()
                )
                .irrigationSchedules(
                        irrigationSchedules.stream()
                                .map(this::buildScheduleContext)
                                .toList()
                )
                .learning(
                        FarmAiContext.LearningContext.builder()
                                .totalAiPlans(
                                        learningAnalysis.getTotalAiPlans()
                                )
                                .executedPlans(
                                        learningAnalysis.getExecutedPlans()
                                )
                                .completedPlans(
                                        learningAnalysis.getCompletedPlans()
                                )
                                .failedPlans(
                                        learningAnalysis.getFailedPlans()
                                )
                                .completionRate(
                                        learningAnalysis.getCompletionRate()
                                )
                                .averageRecommendedDurationMinutes(
                                        learningAnalysis
                                                .getAverageRecommendedDurationMinutes()
                                )
                                .averageActualDurationSeconds(
                                        learningAnalysis
                                                .getAverageActualDurationSeconds()
                                )
                                .averageAiConfidence(
                                        learningAnalysis.getAverageAiConfidence()
                                )
                                .outcomeTrend(
                                        learningAnalysis.getOutcomeTrend()
                                )
                                .build()
                )
                .build();
    }

    private FarmAiContext.DeviceContext buildDeviceContext(
            Device device
    ) {

        if (device == null) {
            return null;
        }

        return FarmAiContext.DeviceContext.builder()
                .deviceId(device.getId())
                .deviceCode(device.getDeviceId())
                .status(device.getStatus() != null
                        ? device.getStatus().name()
                        : null)
                .lastSeen(device.getLastSeen())
                .build();
    }

    private FarmAiContext.WeatherContext buildWeatherContext(
            WeatherData weather
    ) {

        if (weather == null) {
            return null;
        }

        return FarmAiContext.WeatherContext.builder()
                .temperature(weather.getTemperature())
                .humidity(weather.getHumidity())
                .precipitationProbability(
                        weather.getPrecipitationProbability()
                )
                .rainfall(weather.getRainfall())
                .windSpeed(weather.getWindSpeed())
                .evapotranspiration(weather.getEvapotranspiration())
                .observedAt(weather.getObservedAt())
                .build();
    }

    private FarmAiContext.TelemetryContext buildTelemetryContext(
            SensorData telemetry
    ) {

        if (telemetry == null) {
            return null;
        }

        return FarmAiContext.TelemetryContext.builder()
                .soilMoisturePercentage(
                        telemetry.getSoilMoisturePercentage()
                )
                .pumpState(telemetry.getPumpState())
                .solenoidValveState(
                        telemetry.getSolenoidValveState()
                )
                .waterFlowInProgress(
                        telemetry.getWaterFlowInProgress()
                )
                .timestamp(telemetry.getTimestamp())
                .build();
    }

    private FarmAiContext.IrrigationContext buildIrrigationContext(
            IrrigationSession session
    ) {

        return FarmAiContext.IrrigationContext.builder()
                .startedAt(session.getStartedAt())
                .endedAt(session.getEndedAt())
                .durationSeconds(session.getDurationSeconds())
                .waterUsedMillilitres(
                        session.getWaterUsedMillilitres()
                )
                .completed(session.getCompleted())
                .build();
    }
    private FarmAiContext.ScheduleContext buildScheduleContext(
            IrrigationSchedule schedule
    ) {

        return FarmAiContext.ScheduleContext.builder()
                .startTime(schedule.getStartTime())
                .durationMinutes(schedule.getDurationMinutes())
                .scheduleType(schedule.getScheduleType())
                .scheduledDate(schedule.getScheduledDate())
                .daysOfWeek(schedule.getDaysOfWeek())
                .enabled(schedule.getEnabled())
                .currentlyRunning(schedule.getCurrentlyRunning())
                .build();
    }
}