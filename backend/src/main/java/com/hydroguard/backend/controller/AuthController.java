package com.hydroguard.backend.controller;

import com.hydroguard.backend.dto.request.AdminLoginRequest;
import com.hydroguard.backend.dto.request.CustomerLoginRequest;
import com.hydroguard.backend.dto.request.CustomerRegisterRequest;
import com.hydroguard.backend.dto.response.AuthResponse;
import com.hydroguard.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registerCustomer(
            @Valid @RequestBody CustomerRegisterRequest request) {

        AuthResponse response = authService.registerCustomer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginCustomer(
            @Valid @RequestBody CustomerLoginRequest request) {

        AuthResponse response = authService.loginCustomer(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/login")
    public ResponseEntity<AuthResponse> loginAdmin(
            @Valid @RequestBody AdminLoginRequest request) {

        AuthResponse response = authService.loginAdmin(request);

        return ResponseEntity.ok(response);
    }
}