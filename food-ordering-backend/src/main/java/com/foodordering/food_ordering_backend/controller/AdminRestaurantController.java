package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.AdminRestaurantService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/restaurants")
public class AdminRestaurantController {

    private final AdminRestaurantService adminRestaurantService;

    public AdminRestaurantController(AdminRestaurantService adminRestaurantService) {
        this.adminRestaurantService = adminRestaurantService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getAllRestaurants(
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        List<RestaurantResponse> restaurants = adminRestaurantService.getAllRestaurants(authenticatedUser);

        return ResponseEntity.ok(new ApiResponse<>(true, "Restaurants retrieved successfully", restaurants));
    }

    @PatchMapping("/{restaurantGuid}/approve")
    public ResponseEntity<ApiResponse<RestaurantResponse>> approveRestaurant(@PathVariable String restaurantGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        RestaurantResponse response = adminRestaurantService.approveRestaurant(restaurantGuid, authenticatedUser);

        return ResponseEntity.ok(new ApiResponse<>(true, "Restaurant approved successfully", response));
    }

    @PatchMapping("/{restaurantGuid}/activate")
    public ResponseEntity<ApiResponse<RestaurantResponse>> activateRestaurant(@PathVariable String restaurantGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        RestaurantResponse response = adminRestaurantService.activateRestaurant(restaurantGuid, authenticatedUser);

        return ResponseEntity.ok(new ApiResponse<>(true, "Restaurant activated successfully", response));
    }

    @PatchMapping("/{restaurantGuid}/deactivate")
    public ResponseEntity<ApiResponse<RestaurantResponse>> deactivateRestaurant(@PathVariable String restaurantGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        RestaurantResponse response = adminRestaurantService.deactivateRestaurant(restaurantGuid, authenticatedUser);

        return ResponseEntity.ok(new ApiResponse<>(true, "Restaurant deactivated successfully", response));
    }
}
