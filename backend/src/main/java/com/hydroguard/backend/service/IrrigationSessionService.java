package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.response.IrrigationSessionResponse;

import java.util.List;

public interface IrrigationSessionService {

    IrrigationSessionResponse startSession(Long farmId, Long deviceId);

    IrrigationSessionResponse completeSession(
            Long sessionId,
            Double waterUsedMillilitres
    );

    void startSessionFromDevice(String deviceUniqueIdentifier);

    void completeSessionFromDevice(String deviceUniqueIdentifier);

    IrrigationSessionResponse getSessionById(Long sessionId);

    List<IrrigationSessionResponse> getFarmSessions(Long farmId);

    List<IrrigationSessionResponse> getDeviceSessions(Long deviceId);
}