package com.hydroguard.backend.service.impl;

import com.hydroguard.backend.dto.request.AdminLoginRequest;
import com.hydroguard.backend.dto.request.CustomerLoginRequest;
import com.hydroguard.backend.dto.request.CustomerRegisterRequest;
import com.hydroguard.backend.dto.response.AuthResponse;
import com.hydroguard.backend.entity.Customer;
import com.hydroguard.backend.enums.Role;
import com.hydroguard.backend.repository.CustomerRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.security.JwtService;
import com.hydroguard.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse registerCustomer(CustomerRegisterRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        if (customerRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException(
                    "Customer already exists with phone number: " + request.getPhone()
            );
        }

        if (request.getEmail() != null
                && !request.getEmail().isBlank()
                && customerRepository.existsByEmail(request.getEmail())) {

            throw new IllegalArgumentException(
                    "Customer already exists with email: " + request.getEmail()
            );
        }

        Customer customer = Customer.builder()
                .fullName(request.getName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .enabled(true)
                .build();

        Customer savedCustomer = customerRepository.save(customer);

        CustomUserDetails userDetails = new CustomUserDetails(savedCustomer);

        String token = jwtService.generateToken(userDetails);

        return buildAuthResponse(savedCustomer, token);
    }

    @Override
    public AuthResponse loginCustomer(CustomerLoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getPhone(),
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Customer customer = userDetails.getCustomer();

        if (customer.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException(
                    "This account is not a customer account"
            );
        }

        String token = jwtService.generateToken(userDetails);

        return buildAuthResponse(customer, token);
    }

    @Override
    public AuthResponse loginAdmin(AdminLoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof CustomUserDetails customUserDetails)) {
            throw new IllegalStateException("Invalid authenticated user");
        }

        Customer customer = customUserDetails.getCustomer();

        if (customer.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException(
                    "This account is not an admin account"
            );
        }

        String token = jwtService.generateToken(customUserDetails);

        return buildAuthResponse(customer, token);
    }

    private AuthResponse buildAuthResponse(
            Customer customer,
            String token
    ) {

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .customerId(customer.getId())
                .name(customer.getFullName())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .role(customer.getRole().name())
                .build();
    }
}

