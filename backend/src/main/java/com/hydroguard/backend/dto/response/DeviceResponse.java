package com.hydroguard.backend.dto.response;

import com.hydroguard.backend.enums.DeviceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceResponse {

    private Long id;

    private String deviceId;

    private String deviceUniqueIdentifier;

    private String deviceName;

    private String location;

    private DeviceStatus status;

    private LocalDateTime lastSeen;

    private CustomerResponse customer;

    private FarmResponse farm;
}