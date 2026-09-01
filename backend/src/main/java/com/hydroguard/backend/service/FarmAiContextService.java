package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.ai.FarmAiContext;

public interface FarmAiContextService {

    FarmAiContext buildContext(Long farmId);
}