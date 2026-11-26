package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.request.CreateRestaurantRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateRestaurantRequest;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.RestaurantService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
        private final RestaurantService restaurantService;

        public RestaurantController(RestaurantService restaurantService) {
                this.restaurantService = restaurantService;
        }

        @PostMapping
        public ResponseEntity<ApiResponse<RestaurantResponse>> create(
                        @Valid @RequestBody CreateRestaurantRequest request,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                RestaurantResponse restaurantResponse = restaurantService.createRestaurant(
                                request,
                                authenticatedUser);

                ApiResponse<RestaurantResponse> response = new ApiResponse<>(
                                true,
                                "Restaurant registered successfully",
                                restaurantResponse);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(response);
        }

        @GetMapping("/me")
        public ResponseEntity<ApiResponse<RestaurantResponse>> getMyRestaurant(
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                RestaurantResponse restaurantResponse = restaurantService.getMyRestaurant(authenticatedUser);

                ApiResponse<RestaurantResponse> response = new ApiResponse<>(
                                true,
                                "Restaurant retrieved successfully",
                                restaurantResponse);

                return ResponseEntity.ok(response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @GetMapping("/{restaurantGuid}")
        public ResponseEntity<ApiResponse<RestaurantResponse>> getRestaurantByGuid(
                        @PathVariable String restaurantGuid,
                        @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

                RestaurantResponse restaurantResponse = restaurantService.getRestaurantByGuid(
                                restaurantGuid, authenticatedUser);

                ApiResponse<RestaurantResponse> response = new ApiResponse<>(
                                true,
                                "Restaurant fetched successfully",
                                restaurantResponse);

                return ResponseEntity.ok(response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @GetMapping
        public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getAll(
                        @RequestParam(required = false) String city,
                        @RequestParam(required = false) String foodCategoryGuid,
                        @RequestParam(required = false) String search) {

                List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants(city, foodCategoryGuid,
                                search);

                ApiResponse<List<RestaurantResponse>> response = new ApiResponse<>(
                                true,
                                "Restaurants fetched successfully",
                                restaurants);

                return ResponseEntity.ok(response);
        }

        @PutMapping("/{restaurantGuid}")
        public ResponseEntity<ApiResponse<RestaurantResponse>> update(
                        @PathVariable String restaurantGuid,
                        @Valid @RequestBody UpdateRestaurantRequest request,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                RestaurantResponse restaurantResponse = restaurantService.updateRestaurant(
                                restaurantGuid,
                                request,
                                authenticatedUser);

                ApiResponse<RestaurantResponse> response = new ApiResponse<>(
                                true,
                                "Restaurant updated successfully",
                                restaurantResponse);

                return ResponseEntity.ok(response);
        }

        @PatchMapping("/{restaurantGuid}/status")
        public ResponseEntity<ApiResponse<Void>> updateStatus(
                        @PathVariable String restaurantGuid,
                        @RequestParam Boolean isActive,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                restaurantService.updateRestaurantStatus(restaurantGuid, isActive, authenticatedUser);

                ApiResponse<Void> response = new ApiResponse<>(true,
                                "Restaurant status updated successfully",
                                null);

                return ResponseEntity.ok(response);
        }
}
