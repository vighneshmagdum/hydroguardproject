package com.hydroguard.backend.dto.device;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceConfigurationRequest {

    @NotNull(message = "Configuration is required")
    private Map<String, Object> configuration;
}