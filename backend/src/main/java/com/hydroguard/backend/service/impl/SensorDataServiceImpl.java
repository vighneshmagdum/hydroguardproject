package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.dto.request.SensorDataRequest;
import com.hydroguard.backend.dto.response.CustomerResponse;
import com.hydroguard.backend.dto.response.DeviceResponse;
import com.hydroguard.backend.dto.response.FarmResponse;
import com.hydroguard.backend.dto.response.SensorDataResponse;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.entity.SensorData;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.repository.SensorDataRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.service.SensorDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SensorDataServiceImpl implements SensorDataService {

    private final SensorDataRepository sensorDataRepository;
    private final DeviceRepository deviceRepository;

    @Override
    public SensorDataResponse createSensorData(
            SensorDataRequest request) {

        CustomUserDetails userDetails =
                getAuthenticatedUser();

        Device device =
                getOwnedDevice(
                        request.getDeviceId(),
                        userDetails
                );

        SensorData sensorData =
                SensorData.builder()
                        .soilMoisturePercentage(
                                request.getSoilMoisturePercentage()
                        )
                        .pumpState(request.getPumpState())
                        .solenoidValveState(
                                request.getSolenoidValveState()
                        )
                        .waterFlowInProgress(
                                request.getWaterFlowInProgress()
                        )
                        .wifiSignalStrength(
                                request.getWifiSignalStrength()
                        )
                        .memoryUsage(
                                request.getMemoryUsage()
                        )
                        .timestamp(LocalDateTime.now())
                        .device(device)
                        .build();

        SensorData savedSensorData =
                sensorDataRepository.save(sensorData);

        /*
         * Receiving valid telemetry means the device is alive.
         */
        device.setLastSeen(LocalDateTime.now());

        return mapToResponse(savedSensorData);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SensorDataResponse> getMySensorData() {

        CustomUserDetails userDetails =
                getAuthenticatedUser();

        return deviceRepository
                .findByCustomerId(userDetails.getId())
                .stream()
                .flatMap(device ->
                        sensorDataRepository
                                .findByDeviceIdOrderByTimestampDesc(
                                        device.getId()
                                )
                                .stream()
                )
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SensorDataResponse> getSensorDataByDeviceId(
            Long deviceId) {

        CustomUserDetails userDetails =
                getAuthenticatedUser();

        Device device =
                getOwnedDevice(deviceId, userDetails);

        return sensorDataRepository
                .findByDeviceIdOrderByTimestampDesc(
                        device.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SensorDataResponse getSensorDataById(Long id) {

        CustomUserDetails userDetails =
                getAuthenticatedUser();

        SensorData sensorData =
                sensorDataRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Sensor data not found with ID: "
                                                + id
                                )
                        );

        if (sensorData.getDevice() == null
                || sensorData.getDevice().getCustomer() == null
                || !sensorData.getDevice()
                .getCustomer()
                .getId()
                .equals(userDetails.getId())) {

            throw new ResourceNotFoundException(
                    "Sensor data not found with ID: " + id
            );
        }

        return mapToResponse(sensorData);
    }

    private Device getOwnedDevice(
            Long deviceId,
            CustomUserDetails userDetails) {

        Device device =
                deviceRepository.findById(deviceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Device not found with ID: "
                                                + deviceId
                                )
                        );

        if (device.getCustomer() == null
                || !device.getCustomer()
                .getId()
                .equals(userDetails.getId())) {

            throw new ResourceNotFoundException(
                    "Device not found with ID: " + deviceId
            );
        }

        return device;
    }

    private CustomUserDetails getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal()
                instanceof CustomUserDetails userDetails)) {

            throw new IllegalStateException(
                    "Authenticated customer not found"
            );
        }

        return userDetails;
    }

    private SensorDataResponse mapToResponse(
            SensorData sensorData) {

        Device device =
                sensorData.getDevice();

        CustomerResponse customerResponse =
                CustomerResponse.builder()
                        .id(device.getCustomer().getId())
                        .name(
                                device.getCustomer()
                                        .getFullName()
                        )
                        .phone(
                                device.getCustomer()
                                        .getPhone()
                        )
                        .email(
                                device.getCustomer()
                                        .getEmail()
                        )
                        .role(
                                device.getCustomer()
                                        .getRole()
                                        .name()
                        )
                        .build();

        DeviceResponse deviceResponse =
                DeviceResponse.builder()
                        .id(device.getId())
                        .deviceId(device.getDeviceId())
                        .deviceUniqueIdentifier(device.getDeviceUniqueIdentifier())
                        .deviceName(device.getDeviceName())
                        .location(device.getLocation())
                        .status(device.getStatus())
                        .lastSeen(device.getLastSeen())
                        .customer(customerResponse)
                        .farm(
                                device.getFarm() != null
                                        ? FarmResponse.builder()
                                        .id(device.getFarm().getId())
                                        .name(device.getFarm().getName())
                                        .location(device.getFarm().getLocation())
                                        .cropType(device.getFarm().getCropType())
                                        .soilType(device.getFarm().getSoilType())
                                        .area(device.getFarm().getArea())
                                        .deviceId(device.getId())
                                        .build()
                                        : null
                        )
                        .build();

        return SensorDataResponse.builder()
                .id(sensorData.getId())
                .soilMoisturePercentage(
                        sensorData.getSoilMoisturePercentage()
                )
                .pumpState(sensorData.getPumpState())
                .solenoidValveState(
                        sensorData.getSolenoidValveState()
                )
                .waterFlowInProgress(
                        sensorData.getWaterFlowInProgress()
                )
                .wifiSignalStrength(
                        sensorData.getWifiSignalStrength()
                )
                .memoryUsage(
                        sensorData.getMemoryUsage()
                )
                .timestamp(sensorData.getTimestamp())
                .device(deviceResponse)
                .build();
    }
}