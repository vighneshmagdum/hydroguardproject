package com.hydroguard.backend.service;

import com.hydroguard.backend.dto.request.AdminLoginRequest;
import com.hydroguard.backend.dto.request.CustomerLoginRequest;
import com.hydroguard.backend.dto.request.CustomerRegisterRequest;
import com.hydroguard.backend.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse registerCustomer(CustomerRegisterRequest request);

    AuthResponse loginCustomer(CustomerLoginRequest request);

    AuthResponse loginAdmin(AdminLoginRequest request);
}