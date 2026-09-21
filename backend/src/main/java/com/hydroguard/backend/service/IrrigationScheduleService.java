package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.request.IrrigationScheduleRequest;
import com.hydroguard.backend.dto.response.IrrigationScheduleResponse;


import java.util.List;

public interface IrrigationScheduleService {

    IrrigationScheduleResponse createSchedule(
            IrrigationScheduleRequest request
    );

    IrrigationScheduleResponse getSchedule(Long scheduleId);

    List<IrrigationScheduleResponse> getSchedulesByFarm(Long farmId);

    IrrigationScheduleResponse updateSchedule(
            Long scheduleId,
            IrrigationScheduleRequest request
    );

    void deleteSchedule(Long scheduleId);

    IrrigationScheduleResponse enableSchedule(Long scheduleId);

    IrrigationScheduleResponse disableSchedule(Long scheduleId);
}