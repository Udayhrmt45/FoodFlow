package com.foodordering.food_ordering_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.model.RestaurantDashboardSummary;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.RestaurantDashboardService;

@RestController
@RequestMapping("/api/restaurants/dashboard")
public class RestaurantDashboardController {

    private final RestaurantDashboardService restaurantDashboardService;

    public RestaurantDashboardController(RestaurantDashboardService restaurantDashboardService) {
        this.restaurantDashboardService = restaurantDashboardService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<RestaurantDashboardSummary>> getDashboardSummary(
            @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

        RestaurantDashboardSummary summary = restaurantDashboardService.getDashboardSummary(authenticatedUser);

        ApiResponse<RestaurantDashboardSummary> response = new ApiResponse<>(
                true,
                "Dashboard retrieved successfully",
                summary
        );

        return ResponseEntity.ok(response);
    }
}
