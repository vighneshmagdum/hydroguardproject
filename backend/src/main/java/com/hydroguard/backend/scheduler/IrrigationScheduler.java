package com.hydroguard.backend.scheduler;

import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.entity.IrrigationSchedule;
import com.hydroguard.backend.enums.ScheduleType;
import com.hydroguard.backend.repository.IrrigationScheduleRepository;
import com.hydroguard.backend.service.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class IrrigationScheduler {

    private final IrrigationScheduleRepository irrigationScheduleRepository;
    private final MqttService mqttService;

    @Transactional
    @Scheduled(fixedRate = 5000)
    public void processSchedules() {

        log.info("Irrigation scheduler check running...");

        List<IrrigationSchedule> schedules =
                irrigationScheduleRepository.findByEnabledTrue();

        log.info(
                "Enabled irrigation schedules found: {}",
                schedules.size()
        );

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        LocalDateTime currentDateTime = LocalDateTime.now();

        for (IrrigationSchedule schedule : schedules) {

            log.info(
                    "Schedule check | id={} | farmId={} | type={} | startTime={} | duration={} min",
                    schedule.getId(),
                    schedule.getFarm().getId(),
                    schedule.getScheduleType(),
                    schedule.getStartTime(),
                    schedule.getDurationMinutes()
            );

            // -------------------------------------------------
            // 1. STOP currently running irrigation
            // -------------------------------------------------

            if (schedule.getCurrentlyRunning()) {

                if (shouldStopSchedule(schedule, currentDateTime)) {

                    stopSchedule(schedule);
                }

                continue;
            }

            // -------------------------------------------------
            // 2. START irrigation when schedule is due
            // -------------------------------------------------

            if (!isScheduleDue(schedule, today, now)) {
                continue;
            }

            executeSchedule(
                    schedule,
                    today,
                    currentDateTime
            );
        }
    }

    private void executeSchedule(
            IrrigationSchedule schedule,
            LocalDate today,
            LocalDateTime currentDateTime) {

        Device device = schedule.getFarm().getDevice();

        if (device == null) {

            log.error(
                    "Cannot execute irrigation schedule {}: farm {} has no device",
                    schedule.getId(),
                    schedule.getFarm().getId()
            );

            return;
        }

        String deviceUniqueIdentifier =
                device.getDeviceUniqueIdentifier();

        if (deviceUniqueIdentifier == null
                || deviceUniqueIdentifier.isBlank()) {

            log.error(
                    "Cannot execute irrigation schedule {}: device {} has no unique identifier",
                    schedule.getId(),
                    device.getId()
            );

            return;
        }

        String topic =
                "hydroguard/"
                        + deviceUniqueIdentifier
                        + "/server/watering_mode";

        String payload = "{\"watering\":\"on\"}";

        log.info(
                "Executing irrigation schedule | scheduleId={} | deviceId={} | topic={}",
                schedule.getId(),
                device.getId(),
                topic
        );

        try {

            mqttService.publish(topic, payload);

            schedule.setCurrentlyRunning(true);
            schedule.setLastExecutedDate(today);
            schedule.setExecutionStartedAt(currentDateTime);

            irrigationScheduleRepository.save(schedule);

            log.info(
                    "Irrigation schedule started successfully | scheduleId={} | duration={} minutes",
                    schedule.getId(),
                    schedule.getDurationMinutes()
            );

        } catch (Exception e) {

            log.error(
                    "Failed to start irrigation schedule | scheduleId={}",
                    schedule.getId(),
                    e
            );
        }
    }

    private boolean shouldStopSchedule(
            IrrigationSchedule schedule,
            LocalDateTime currentDateTime) {

        if (schedule.getExecutionStartedAt() == null) {
            return false;
        }

        LocalDateTime stopTime =
                schedule.getExecutionStartedAt()
                        .plusMinutes(schedule.getDurationMinutes());

        return !currentDateTime.isBefore(stopTime);
    }

    private void stopSchedule(
            IrrigationSchedule schedule) {

        Device device = schedule.getFarm().getDevice();

        if (device == null) {

            log.error(
                    "Cannot stop irrigation schedule {}: farm {} has no device",
                    schedule.getId(),
                    schedule.getFarm().getId()
            );

            return;
        }

        String deviceUniqueIdentifier =
                device.getDeviceUniqueIdentifier();

        if (deviceUniqueIdentifier == null
                || deviceUniqueIdentifier.isBlank()) {

            log.error(
                    "Cannot stop irrigation schedule {}: device {} has no unique identifier",
                    schedule.getId(),
                    device.getId()
            );

            return;
        }

        String topic =
                "hydroguard/"
                        + deviceUniqueIdentifier
                        + "/server/watering_mode";

        String payload = "{\"watering\":\"off\"}";

        log.info(
                "Stopping irrigation schedule | scheduleId={} | deviceId={} | topic={}",
                schedule.getId(),
                device.getId(),
                topic
        );

        try {

            mqttService.publish(topic, payload);

            schedule.setCurrentlyRunning(false);
            schedule.setExecutionStartedAt(null);

            // ONCE schedules should not run again.
            if (schedule.getScheduleType() == ScheduleType.ONCE) {
                schedule.setEnabled(false);
            }

            irrigationScheduleRepository.save(schedule);

            log.info(
                    "Irrigation schedule stopped successfully | scheduleId={}",
                    schedule.getId()
            );

        } catch (Exception e) {

            log.error(
                    "Failed to stop irrigation schedule | scheduleId={}",
                    schedule.getId(),
                    e
            );
        }
    }

    private boolean isScheduleDue(
            IrrigationSchedule schedule,
            LocalDate today,
            LocalTime now) {

        if (schedule.getCurrentlyRunning()) {
            return false;
        }

        if (schedule.getLastExecutedDate() != null
                && schedule.getLastExecutedDate().equals(today)) {
            return false;
        }

        if (schedule.getStartTime() == null) {
            return false;
        }

        LocalTime scheduleTime = schedule.getStartTime();

        if (now.isBefore(scheduleTime)
                || now.isAfter(scheduleTime.plusSeconds(30))) {
            return false;
        }

        ScheduleType type = schedule.getScheduleType();

        if (type == ScheduleType.ONCE) {

            return schedule.getScheduledDate() != null
                    && schedule.getScheduledDate().equals(today);
        }

        if (type == ScheduleType.DAILY) {
            return true;
        }

        if (type == ScheduleType.WEEKLY) {

            return isTodaySelected(
                    schedule.getDaysOfWeek(),
                    today.getDayOfWeek()
            );
        }

        return false;
    }

    private boolean isTodaySelected(
            String daysOfWeek,
            DayOfWeek today) {

        if (daysOfWeek == null || daysOfWeek.isBlank()) {
            return false;
        }

        String[] days = daysOfWeek
                .toUpperCase()
                .split(",");

        for (String day : days) {

            if (day.trim().equals(today.name())) {
                return true;
            }
        }

        return false;
    }
}