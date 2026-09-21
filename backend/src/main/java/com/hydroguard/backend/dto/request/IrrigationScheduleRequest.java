package com.hydroguard.backend.dto.request;

import com.hydroguard.backend.enums.ScheduleType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

        import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IrrigationScheduleRequest {

    @NotNull(message = "Farm ID is required")
    private Long farmId;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be greater than zero")
    private Integer durationMinutes;

    @NotNull(message = "Schedule type is required")
    private ScheduleType scheduleType;

    private LocalDate scheduledDate;

    private String daysOfWeek;

    private Boolean enabled;
}