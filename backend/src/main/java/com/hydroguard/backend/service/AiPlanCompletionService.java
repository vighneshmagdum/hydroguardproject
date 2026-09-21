package com.hydroguard.backend.service;

public interface AiPlanCompletionService {

    void completeExecutingPlanForDevice(String deviceUniqueIdentifier);
}