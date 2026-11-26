package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.request.LoginRequest;
import com.foodordering.food_ordering_backend.dtos.response.LoginResponse;
import com.foodordering.food_ordering_backend.service.AuthenticationService;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.exception.UnauthorizedException;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(
            AuthenticationService authenticationService) {

        this.authenticationService = authenticationService;
    }

    @io.swagger.v3.oas.annotations.Operation(security = {})
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse loginResponse = authenticationService.login(request);

        ApiResponse<LoginResponse> response = new ApiResponse<>(
                true,
                "Login successful",
                loginResponse);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        if (authorizationHeader == null) {
            throw new UnauthorizedException(
                    "Authorization header is required",
                    "AUTHENTICATION_REQUIRED");
        }

        if (!authorizationHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException(
                    "Invalid authentication type",
                    "INVALID_AUTHENTICATION_TYPE");
        }

        String token = authorizationHeader.substring(7);

        if (token.isBlank()) {
            throw new UnauthorizedException(
                    "Authentication token is required",
                    "TOKEN_REQUIRED");
        }

        authenticationService.logout(token);

        ApiResponse<Void> response = new ApiResponse<>(
                true,
                "Logout successful",
                null);

        return ResponseEntity.ok(response);
    }
}