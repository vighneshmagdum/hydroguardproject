package com.hydroguard.backend.service.impl;


import com.hydroguard.backend.dto.request.IrrigationScheduleRequest;
import com.hydroguard.backend.dto.response.IrrigationScheduleResponse;import com.hydroguard.backend.entity.Customer;
import com.hydroguard.backend.entity.Farm;
import com.hydroguard.backend.entity.IrrigationSchedule;
import com.hydroguard.backend.enums.ScheduleType;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.CustomerRepository;
import com.hydroguard.backend.repository.FarmRepository;
import com.hydroguard.backend.repository.IrrigationScheduleRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.service.IrrigationScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class IrrigationScheduleServiceImpl
        implements IrrigationScheduleService {

    private final IrrigationScheduleRepository irrigationScheduleRepository;
    private final FarmRepository farmRepository;
    private final CustomerRepository customerRepository;

    @Override
    public IrrigationScheduleResponse createSchedule(
            IrrigationScheduleRequest request) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getFarm(request.getFarmId());

        validateOwnership(farm, userDetails);

        validateScheduleRequest(request);

        IrrigationSchedule schedule = IrrigationSchedule.builder()
                .farm(farm)
                .startTime(request.getStartTime())
                .durationMinutes(request.getDurationMinutes())
                .scheduleType(request.getScheduleType())
                .scheduledDate(request.getScheduledDate())
                .daysOfWeek(request.getDaysOfWeek())
                .enabled(
                        request.getEnabled() == null
                                || request.getEnabled()
                )
                .currentlyRunning(false)
                .build();

        return mapToResponse(
                irrigationScheduleRepository.save(schedule)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public IrrigationScheduleResponse getSchedule(Long scheduleId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        IrrigationSchedule schedule = getScheduleEntity(scheduleId);

        validateOwnership(schedule.getFarm(), userDetails);

        return mapToResponse(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IrrigationScheduleResponse> getSchedulesByFarm(
            Long farmId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getFarm(farmId);

        validateOwnership(farm, userDetails);

        return irrigationScheduleRepository
                .findByFarmId(farmId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public IrrigationScheduleResponse updateSchedule(
            Long scheduleId,
            IrrigationScheduleRequest request) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        IrrigationSchedule schedule =
                getScheduleEntity(scheduleId);

        validateOwnership(schedule.getFarm(), userDetails);

        validateScheduleRequest(request);

        if (!schedule.getFarm().getId().equals(request.getFarmId())) {
            Farm newFarm = getFarm(request.getFarmId());
            validateOwnership(newFarm, userDetails);
            schedule.setFarm(newFarm);
        }

        schedule.setStartTime(request.getStartTime());
        schedule.setDurationMinutes(request.getDurationMinutes());
        schedule.setScheduleType(request.getScheduleType());
        schedule.setScheduledDate(request.getScheduledDate());
        schedule.setDaysOfWeek(request.getDaysOfWeek());

        if (request.getEnabled() != null) {
            schedule.setEnabled(request.getEnabled());
        }

        return mapToResponse(
                irrigationScheduleRepository.save(schedule)
        );
    }

    @Override
    public void deleteSchedule(Long scheduleId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        IrrigationSchedule schedule =
                getScheduleEntity(scheduleId);

        validateOwnership(schedule.getFarm(), userDetails);

        irrigationScheduleRepository.delete(schedule);
    }

    @Override
    public IrrigationScheduleResponse enableSchedule(Long scheduleId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        IrrigationSchedule schedule =
                getScheduleEntity(scheduleId);

        validateOwnership(schedule.getFarm(), userDetails);

        schedule.setEnabled(true);

        return mapToResponse(
                irrigationScheduleRepository.save(schedule)
        );
    }

    @Override
    public IrrigationScheduleResponse disableSchedule(Long scheduleId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        IrrigationSchedule schedule =
                getScheduleEntity(scheduleId);

        validateOwnership(schedule.getFarm(), userDetails);

        schedule.setEnabled(false);

        return mapToResponse(
                irrigationScheduleRepository.save(schedule)
        );
    }

    private Farm getFarm(Long farmId) {

        return farmRepository.findById(farmId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Farm not found with ID: " + farmId
                        )
                );
    }

    private IrrigationSchedule getScheduleEntity(Long scheduleId) {

        return irrigationScheduleRepository.findById(scheduleId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Irrigation schedule not found with ID: "
                                        + scheduleId
                        )
                );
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

    private void validateOwnership(
            Farm farm,
            CustomUserDetails userDetails) {

        if (farm.getCustomer() == null
                || !farm.getCustomer()
                .getId()
                .equals(userDetails.getId())) {

            throw new ResourceNotFoundException(
                    "Farm not found with ID: " + farm.getId()
            );
        }
    }

    private void validateScheduleRequest(
            IrrigationScheduleRequest request) {

        ScheduleType type = request.getScheduleType();

        if (type == ScheduleType.ONCE
                && request.getScheduledDate() == null) {

            throw new IllegalArgumentException(
                    "Scheduled date is required for a one-time schedule"
            );
        }

        if (type == ScheduleType.WEEKLY
                && (request.getDaysOfWeek() == null
                || request.getDaysOfWeek().isBlank())) {

            throw new IllegalArgumentException(
                    "Days of week are required for a weekly schedule"
            );
        }

        if (type != ScheduleType.ONCE
                && request.getScheduledDate() != null) {

            throw new IllegalArgumentException(
                    "Scheduled date is only valid for a one-time schedule"
            );
        }

        if (type != ScheduleType.WEEKLY
                && request.getDaysOfWeek() != null
                && !request.getDaysOfWeek().isBlank()) {

            throw new IllegalArgumentException(
                    "Days of week are only valid for a weekly schedule"
            );
        }
    }

    private IrrigationScheduleResponse mapToResponse(
            IrrigationSchedule schedule) {

        return IrrigationScheduleResponse.builder()
                .id(schedule.getId())
                .farmId(schedule.getFarm().getId())
                .startTime(schedule.getStartTime())
                .durationMinutes(schedule.getDurationMinutes())
                .scheduleType(schedule.getScheduleType())
                .scheduledDate(schedule.getScheduledDate())
                .daysOfWeek(schedule.getDaysOfWeek())
                .enabled(schedule.getEnabled())
                .currentlyRunning(schedule.getCurrentlyRunning())
                .lastExecutedDate(schedule.getLastExecutedDate())
                .createdAt(schedule.getCreatedAt())
                .updatedAt(schedule.getUpdatedAt())
                .build();
    }
}