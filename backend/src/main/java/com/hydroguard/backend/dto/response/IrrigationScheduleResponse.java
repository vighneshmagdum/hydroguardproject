package com.hydroguard.backend.dto.response;

import com.hydroguard.backend.enums.ScheduleType;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IrrigationScheduleResponse {

    private Long id;

    private Long farmId;

    private LocalTime startTime;

    private Integer durationMinutes;

    private ScheduleType scheduleType;

    private LocalDate scheduledDate;

    private String daysOfWeek;

    private Boolean enabled;

    private Boolean currentlyRunning;

    private LocalDate lastExecutedDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}