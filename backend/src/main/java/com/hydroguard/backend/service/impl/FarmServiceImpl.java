package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.dto.request.FarmRequest;
import com.hydroguard.backend.dto.response.FarmResponse;
import com.hydroguard.backend.entity.Customer;
import com.hydroguard.backend.entity.Device;
import com.hydroguard.backend.entity.Farm;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.CustomerRepository;
import com.hydroguard.backend.repository.DeviceRepository;
import com.hydroguard.backend.repository.FarmRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.service.FarmService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FarmServiceImpl implements FarmService {

    private final FarmRepository farmRepository;
    private final DeviceRepository deviceRepository;
    private final CustomerRepository customerRepository;

    @Override
    public FarmResponse createFarm(FarmRequest request) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Customer customer = customerRepository.findById(userDetails.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found with ID: " + userDetails.getId()
                        )
                );

        Farm farm = Farm.builder()
                .name(request.getName())
                .location(request.getLocation())
                .cropType(request.getCropType())
                .soilType(request.getSoilType())
                .area(request.getArea())
                .customer(customer)
                .build();

        Farm savedFarm = farmRepository.save(farm);

        return mapToResponse(savedFarm);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FarmResponse> getMyFarms() {

        CustomUserDetails userDetails = getAuthenticatedUser();

        return farmRepository.findByCustomerId(userDetails.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FarmResponse getFarmById(Long farmId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getFarm(farmId);

        validateOwnership(farm, userDetails);

        return mapToResponse(farm);
    }

    @Override
    public FarmResponse updateFarm(
            Long farmId,
            FarmRequest request
    ) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getFarm(farmId);

        validateOwnership(farm, userDetails);

        farm.setName(request.getName());
        farm.setLocation(request.getLocation());
        farm.setCropType(request.getCropType());
        farm.setSoilType(request.getSoilType());
        farm.setArea(request.getArea());

        Farm updatedFarm = farmRepository.save(farm);

        return mapToResponse(updatedFarm);
    }

    @Override
    public void deleteFarm(Long farmId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getFarm(farmId);

        validateOwnership(farm, userDetails);

        /*
         * If a device is currently assigned to this farm,
         * remove the association before deleting the farm.
         */
        Device device = farm.getDevice();

        if (device != null) {
            device.setFarm(null);
            farm.setDevice(null);
            deviceRepository.save(device);
        }

        farmRepository.delete(farm);
    }

    @Override
    public FarmResponse assignDevice(
            Long farmId,
            Long deviceId
    ) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getFarm(farmId);

        validateOwnership(farm, userDetails);

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + deviceId
                        )
                );

        validateDeviceOwnership(device, userDetails);

        /*
         * A farm can have only one device.
         */
        if (farm.getDevice() != null
                && !farm.getDevice().getId().equals(device.getId())) {

            throw new IllegalArgumentException(
                    "A device is already assigned to this farm"
            );
        }

        /*
         * A device can have only one farm.
         */
        if (device.getFarm() != null
                && !device.getFarm().getId().equals(farm.getId())) {

            throw new IllegalArgumentException(
                    "Device is already assigned to another farm"
            );
        }

        /*
         * Maintain both sides of the bidirectional relationship.
         */
        device.setFarm(farm);
        farm.setDevice(device);

        deviceRepository.save(device);

        return mapToResponse(farm);
    }

    @Override
    public void unassignDevice(Long farmId) {

        CustomUserDetails userDetails = getAuthenticatedUser();

        Farm farm = getFarm(farmId);

        validateOwnership(farm, userDetails);

        Device device = farm.getDevice();

        if (device == null) {
            throw new IllegalArgumentException(
                    "No device is assigned to this farm"
            );
        }

        device.setFarm(null);
        farm.setDevice(null);

        deviceRepository.save(device);
    }

    private Farm getFarm(Long farmId) {

        return farmRepository.findById(farmId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Farm not found with ID: " + farmId
                        )
                );
    }

    private CustomUserDetails getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal()
                instanceof CustomUserDetails userDetails)) {

            throw new IllegalStateException(
                    "Authenticated customer not found"
            );
        }

        return userDetails;
    }

    private void validateOwnership(
            Farm farm,
            CustomUserDetails userDetails
    ) {

        if (farm.getCustomer() == null
                || !farm.getCustomer()
                .getId()
                .equals(userDetails.getId())) {

            throw new ResourceNotFoundException(
                    "Farm not found with ID: " + farm.getId()
            );
        }
    }

    private void validateDeviceOwnership(
            Device device,
            CustomUserDetails userDetails
    ) {

        if (device.getCustomer() == null
                || !device.getCustomer()
                .getId()
                .equals(userDetails.getId())) {

            throw new ResourceNotFoundException(
                    "Device not found with ID: " + device.getId()
            );
        }
    }

    private Device getDeviceById(Long deviceId) {

        return deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Device not found with ID: " + deviceId
                        )
                );
    }

    private FarmResponse mapToResponse(Farm farm) {

        Long deviceId = farm.getDevice() != null
                ? farm.getDevice().getId()
                : null;

        return FarmResponse.builder()
                .id(farm.getId())
                .name(farm.getName())
                .location(farm.getLocation())
                .cropType(farm.getCropType())
                .soilType(farm.getSoilType())
                .area(farm.getArea())
                .deviceId(deviceId)
                .build();
    }
}