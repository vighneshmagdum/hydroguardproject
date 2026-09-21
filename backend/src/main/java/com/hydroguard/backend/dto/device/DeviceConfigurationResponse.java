package com.hydroguard.backend.dto.device;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceConfigurationResponse {

    private Long id;

    private Long deviceId;

    private Map<String, Object> configuration;
}