package com.foodordering.food_ordering_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodordering.food_ordering_backend.dtos.request.RegisterUserRequest;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.service.UserService;
import com.foodordering.food_ordering_backend.dtos.response.UserResponse;

import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import com.foodordering.food_ordering_backend.dtos.request.UserProfileUpdateRequest;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

@RestController
@RequestMapping("/api/users")
public class UserController {
        private final UserService userService;

        public UserController(UserService userService) {
                this.userService = userService;
        }

        @GetMapping("/me")
        public ResponseEntity<ApiResponse<UserResponse>> getMyProfile(
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                UserResponse userResponse = userService.getUserByGuid(authenticatedUser.getUserGuid());

                ApiResponse<UserResponse> response = new ApiResponse<>(
                                true,
                                "User fetched successfully",
                                userResponse);

                return ResponseEntity.ok(response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @PostMapping("/register")
        public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterUserRequest request) {

                UserResponse userResponse = userService.register(request);

                ApiResponse<UserResponse> response = new ApiResponse<>(
                                true,
                                "User registered successfully",
                                userResponse);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @PostMapping("/register/restaurant-owner")
        public ResponseEntity<ApiResponse<UserResponse>> registerRestaurantOwner(
                        @Valid @RequestBody RegisterUserRequest request) {

                UserResponse userResponse = userService.registerRestaurantOwner(
                                request);

                ApiResponse<UserResponse> response = new ApiResponse<>(
                                true,
                                "Restaurant owner registered successfully",
                                userResponse);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(response);
        }

        @PutMapping("/{userGuid}")
        public ResponseEntity<ApiResponse<UserResponse>> updateUserProfile(
                        @PathVariable String userGuid,
                        @Valid @RequestBody UserProfileUpdateRequest request,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                UserResponse userResponse = userService.updateUserProfile(
                                userGuid,
                                request,
                                authenticatedUser);

                ApiResponse<UserResponse> response = new ApiResponse<>(
                                true,
                                "User updated successfully",
                                userResponse);

                return ResponseEntity.ok(response);
        }
}
