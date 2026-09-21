package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.dto.request.DeviceRequest;
import com.hydroguard.backend.dto.response.CustomerResponse;
import com.hydroguard.backend.dto.response.DeviceResponse;
import com.hydroguard.backend.entity.Customer;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.enums.DeviceStatus;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.CustomerRepository;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hydroguard.backend.dto.response.FarmResponse;
import com.hydroguard.backend.entity.Farm;
import com.hydroguard.backend.dto.request.DeviceUniqueIdentifierRequest;
import com.hydroguard.backend.service.MqttService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final CustomerRepository customerRepository;
    private final MqttService mqttService;

    @Override
    public DeviceResponse createDevice(DeviceRequest request) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        if (deviceRepository.existsByDeviceId(request.getDeviceId())) {
            throw new IllegalArgumentException(
                    "Device already exists with device ID: " + request.getDeviceId()
            );
        }

        Customer customer = customerRepository.findById(userDetails.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found with ID: " + userDetails.getId()
                        )
                );

        Device device = Device.builder()
                .deviceId(request.getDeviceId())
                .deviceName(request.getDeviceName())
                .location(request.getLocation())
                .status(DeviceStatus.OFFLINE)
                .lastSeen(LocalDateTime.now())
                .customer(customer)
                .build();

        Device savedDevice = deviceRepository.save(device);

        return mapToResponse(savedDevice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeviceResponse> getMyDevices() {

        CustomUserDetails userDetails = getAuthenticatedUser();

        return deviceRepository.findByCustomerId(userDetails.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeviceResponse getDeviceById(Long id) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Device device = deviceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + id
                        )
                );

        validateOwnership(device, userDetails);

        return mapToResponse(device);
    }

    @Override
    public DeviceResponse updateDevice(Long id, DeviceRequest request) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Device device = deviceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + id
                        )
                );

        validateOwnership(device, userDetails);

        if (!device.getDeviceId().equals(request.getDeviceId())
                && deviceRepository.existsByDeviceId(request.getDeviceId())) {

            throw new IllegalArgumentException(
                    "Device already exists with device ID: " + request.getDeviceId()
            );
        }

        device.setDeviceId(request.getDeviceId());
        device.setDeviceName(request.getDeviceName());
        device.setLocation(request.getLocation());

        Device updatedDevice = deviceRepository.save(device);

        return mapToResponse(updatedDevice);
    }

    @Override
    public DeviceResponse assignDeviceUniqueIdentifier(
            Long id,
            DeviceUniqueIdentifierRequest request
    ) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Device device = deviceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + id
                        )
                );

        validateOwnership(device, userDetails);

        if (deviceRepository.existsByDeviceUniqueIdentifier(
                request.getDeviceUniqueIdentifier())) {

            throw new IllegalArgumentException(
                    "Device unique identifier is already assigned"
            );
        }

        device.setDeviceUniqueIdentifier(
                request.getDeviceUniqueIdentifier()
        );

        Device updatedDevice = deviceRepository.save(device);

        return mapToResponse(updatedDevice);
    }
    @Override
    public void turnPumpOn(Long deviceId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + deviceId
                        )
                );

        validateOwnership(device, userDetails);

        String deviceUniqueIdentifier = device.getDeviceUniqueIdentifier();

        if (deviceUniqueIdentifier == null
                || deviceUniqueIdentifier.isBlank()) {
            throw new IllegalStateException(
                    "Device does not have a unique identifier"
            );
        }

        String topic =
                "hydroguard/"
                        + deviceUniqueIdentifier
                        + "/server/watering_mode";

        String payload = "{\"watering\":\"on\"}";

        mqttService.publish(topic, payload);
    }

    @Override
    public void turnPumpOff(Long deviceId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + deviceId
                        )
                );

        validateOwnership(device, userDetails);

        String deviceUniqueIdentifier = device.getDeviceUniqueIdentifier();

        if (deviceUniqueIdentifier == null
                || deviceUniqueIdentifier.isBlank()) {
            throw new IllegalStateException(
                    "Device does not have a unique identifier"
            );
        }

        String topic =
                "hydroguard/"
                        + deviceUniqueIdentifier
                        + "/server/watering_mode";

        String payload = "{\"watering\":\"off\"}";

        mqttService.publish(topic, payload);
    }



    @Override
    public void deleteDevice(Long id) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Device device = deviceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + id
                        )
                );

        validateOwnership(device, userDetails);

        deviceRepository.delete(device);
    }

    private CustomUserDetails getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {

            throw new IllegalStateException("Authenticated customer not found");
        }

        return userDetails;
    }

    private void validateOwnership(
            Device device,
            CustomUserDetails userDetails
    ) {

        if (device.getCustomer() == null
                || !device.getCustomer().getId().equals(userDetails.getId())) {

            throw new ResourceNotFoundException(
                    "Device not found with ID: " + device.getId()
            );
        }
    }

    private DeviceResponse mapToResponse(Device device) {

        Customer customer = device.getCustomer();

        CustomerResponse customerResponse = CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getFullName())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .role(customer.getRole().name())
                .build();

        FarmResponse farmResponse = null;

        if (device.getFarm() != null) {
            Farm farm = device.getFarm();

            farmResponse = FarmResponse.builder()
                    .id(farm.getId())
                    .name(farm.getName())
                    .location(farm.getLocation())
                    .cropType(farm.getCropType())
                    .soilType(farm.getSoilType())
                    .area(farm.getArea())
                    .deviceId(device.getId())
                    .build();
        }

        return DeviceResponse.builder()
                .id(device.getId())
                .deviceId(device.getDeviceId())
                .deviceUniqueIdentifier(device.getDeviceUniqueIdentifier())
                .deviceName(device.getDeviceName())
                .location(device.getLocation())
                .status(device.getStatus())
                .lastSeen(device.getLastSeen())
                .customer(customerResponse)
                .farm(farmResponse)
                .build();
    }
}