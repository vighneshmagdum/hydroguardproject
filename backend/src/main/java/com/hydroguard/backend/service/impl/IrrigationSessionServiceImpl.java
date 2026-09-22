package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.dto.response.IrrigationSessionResponse;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.entity.Farm;
import com.hydroguard.backend.entity.IrrigationSession;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.enums.AiPlanStatus;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.repository.FarmRepository;
import com.hydroguard.backend.repository.IrrigationSessionRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.service.IrrigationSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class IrrigationSessionServiceImpl
        implements IrrigationSessionService {

    private final IrrigationSessionRepository irrigationSessionRepository;
    private final FarmRepository farmRepository;
    private final DeviceRepository deviceRepository;
    private final AiIrrigationPlanRepository aiIrrigationPlanRepository;

    @Override
    public IrrigationSessionResponse startSession(
            Long farmId,
            Long deviceId
    ) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getOwnedFarm(farmId, userDetails);

        Device device = getOwnedDevice(deviceId, userDetails);

        /*
         * The device must belong to the farm on which
         * the irrigation session is being recorded.
         */
        if (device.getFarm() == null
                || !device.getFarm().getId().equals(farm.getId())) {

            throw new IllegalArgumentException(
                    "Device is not assigned to the specified farm"
            );
        }

        /*
         * Prevent multiple active irrigation sessions
         * for the same device.
         */
        if (irrigationSessionRepository
                .findTopByDeviceIdAndCompletedFalseOrderByStartedAtDesc(
                        deviceId
                )
                .isPresent()) {

            throw new IllegalStateException(
                    "An active irrigation session already exists for this device"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        IrrigationSession session =
                IrrigationSession.builder()
                        .farm(farm)
                        .device(device)
                        .startedAt(now)
                        .completed(false)
                        .waterUsedMillilitres(0.0)
                        .build();

        IrrigationSession savedSession =
                irrigationSessionRepository.save(session);

        return mapToResponse(savedSession);
    }

    @Override
    public void startSessionFromDevice(
            String deviceUniqueIdentifier
    ) {

        Device device =
                deviceRepository.findByDeviceUniqueIdentifier(
                                deviceUniqueIdentifier
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Device not found with unique identifier: "
                                                + deviceUniqueIdentifier
                                )
                        );

        if (device.getFarm() == null) {
            throw new IllegalStateException(
                    "Device is not assigned to a farm"
            );
        }

        /*
         * Prevent duplicate sessions if the device
         * publishes the start event more than once.
         */
        if (irrigationSessionRepository
                .findTopByDeviceIdAndCompletedFalseOrderByStartedAtDesc(
                        device.getId()
                )
                .isPresent()) {

            return;
        }

        AiIrrigationPlan aiPlan =
                aiIrrigationPlanRepository
                        .findByStatusInAndExecutionStartedAtIsNotNull(
                                List.of(
                                        AiPlanStatus.EXECUTING,
                                        AiPlanStatus.STOPPING
                                )
                        )
                        .stream()
                        .filter(plan ->
                                plan.getDevice() != null &&
                                        plan.getDevice().getId().equals(device.getId())
                        )
                        .findFirst()
                        .orElse(null);

        IrrigationSession session =
                IrrigationSession.builder()
                        .farm(device.getFarm())
                        .device(device)
                        .aiIrrigationPlan(aiPlan)
                        .startedAt(LocalDateTime.now())
                        .completed(false)
                        .waterUsedMillilitres(0.0)
                        .build();

        irrigationSessionRepository.save(session);
    }

    @Override
    public IrrigationSessionResponse completeSession(
            Long sessionId,
            Double waterUsedMillilitres
    ) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        IrrigationSession session =
                irrigationSessionRepository.findById(sessionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Irrigation session not found with ID: "
                                                + sessionId
                                )
                        );

        validateOwnership(session, userDetails);

        if (Boolean.TRUE.equals(session.getCompleted())) {

            throw new IllegalStateException(
                    "Irrigation session is already completed"
            );
        }

        if (waterUsedMillilitres != null
                && waterUsedMillilitres < 0) {

            throw new IllegalArgumentException(
                    "Water usage cannot be negative"
            );
        }

        LocalDateTime endedAt = LocalDateTime.now();

        session.setEndedAt(endedAt);

        session.setDurationSeconds(
                Duration.between(
                        session.getStartedAt(),
                        endedAt
                ).getSeconds()
        );

        session.setWaterUsedMillilitres(
                waterUsedMillilitres != null
                        ? waterUsedMillilitres
                        : 0.0
        );

        session.setCompleted(true);

        IrrigationSession updatedSession =
                irrigationSessionRepository.save(session);

        return mapToResponse(updatedSession);
    }

    @Override
    public void completeSessionFromDevice(
            String deviceUniqueIdentifier
    ) {

        Device device =
                deviceRepository.findByDeviceUniqueIdentifier(
                                deviceUniqueIdentifier
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Device not found with unique identifier: "
                                                + deviceUniqueIdentifier
                                )
                        );

        IrrigationSession session =
                irrigationSessionRepository
                        .findTopByDeviceIdAndCompletedFalseOrderByStartedAtDesc(
                                device.getId()
                        )
                        .orElse(null);

        /*
         * No active session means there is nothing to complete.
         */
        if (session == null) {
            return;
        }

        LocalDateTime endedAt = LocalDateTime.now();

        session.setEndedAt(endedAt);

        session.setDurationSeconds(
                Duration.between(
                        session.getStartedAt(),
                        endedAt
                ).getSeconds()
        );

        /*
         * The current device event does not provide
         * actual water volume.
         */
        session.setWaterUsedMillilitres(0.0);

        session.setCompleted(true);

        irrigationSessionRepository.save(session);
    }

    @Override
    @Transactional(readOnly = true)
    public IrrigationSessionResponse getSessionById(
            Long sessionId
    ) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        IrrigationSession session =
                irrigationSessionRepository.findById(sessionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Irrigation session not found with ID: "
                                                + sessionId
                                )
                        );

        validateOwnership(session, userDetails);

        return mapToResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IrrigationSessionResponse> getFarmSessions(
            Long farmId
    ) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getOwnedFarm(farmId, userDetails);

        return irrigationSessionRepository
                .findByFarmIdOrderByStartedAtDesc(farm.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<IrrigationSessionResponse> getDeviceSessions(
            Long deviceId
    ) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Device device = getOwnedDevice(deviceId, userDetails);

        return irrigationSessionRepository
                .findByDeviceIdOrderByStartedAtDesc(device.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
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

    private Device getOwnedDevice(
            Long deviceId,
            CustomUserDetails userDetails
    ) {

        Device device =
                deviceRepository.findById(deviceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Device not found with ID: " + deviceId
                                )
                        );

        if (device.getCustomer() == null
                || !device.getCustomer()
                .getId()
                .equals(userDetails.getId())) {

            throw new ResourceNotFoundException(
                    "Device not found with ID: " + deviceId
            );
        }

        return device;
    }

    private void validateOwnership(
            IrrigationSession session,
            CustomUserDetails userDetails
    ) {

        if (session.getFarm() == null
                || session.getFarm().getCustomer() == null
                || !session.getFarm()
                .getCustomer()
                .getId()
                .equals(userDetails.getId())) {

            throw new ResourceNotFoundException(
                    "Irrigation session not found with ID: "
                            + session.getId()
            );
        }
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

    private IrrigationSessionResponse mapToResponse(
            IrrigationSession session
    ) {

        Long farmId =
                session.getFarm() != null
                        ? session.getFarm().getId()
                        : null;

        Long deviceId =
                session.getDevice() != null
                        ? session.getDevice().getId()
                        : null;

        return IrrigationSessionResponse.builder()
                .id(session.getId())
                .farmId(farmId)
                .deviceId(deviceId)
                .startedAt(session.getStartedAt())
                .endedAt(session.getEndedAt())
                .durationSeconds(session.getDurationSeconds())
                .waterUsedMillilitres(
                        session.getWaterUsedMillilitres()
                )
                .completed(session.getCompleted())
                .build();
    }
}