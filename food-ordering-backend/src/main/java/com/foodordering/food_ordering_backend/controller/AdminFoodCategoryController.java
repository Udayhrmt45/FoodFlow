package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.request.CreateFoodCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateFoodCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.dtos.response.FoodCategoryResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.AdminFoodCategoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/food-categories")
public class AdminFoodCategoryController {

    private final AdminFoodCategoryService adminFoodCategoryService;

    public AdminFoodCategoryController(AdminFoodCategoryService adminFoodCategoryService) {
        this.adminFoodCategoryService = adminFoodCategoryService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FoodCategoryResponse>> createFoodCategory(
            @Valid @RequestBody CreateFoodCategoryRequest request,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        FoodCategoryResponse response = adminFoodCategoryService.createFoodCategory(request, authenticatedUser);

        ApiResponse<FoodCategoryResponse> apiResponse = new ApiResponse<>(
                true,
                "Food category created successfully",
                response
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponse);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FoodCategoryResponse>>> getAllFoodCategories(
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        List<FoodCategoryResponse> categories = adminFoodCategoryService.getAllFoodCategories(authenticatedUser);

        ApiResponse<List<FoodCategoryResponse>> apiResponse = new ApiResponse<>(
                true,
                "Food categories retrieved successfully",
                categories
        );

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/{categoryGuid}")
    public ResponseEntity<ApiResponse<FoodCategoryResponse>> getFoodCategoryByGuid(
            @PathVariable String categoryGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        FoodCategoryResponse response = adminFoodCategoryService.getFoodCategoryByGuid(categoryGuid, authenticatedUser);

        ApiResponse<FoodCategoryResponse> apiResponse = new ApiResponse<>(
                true,
                "Food category retrieved successfully",
                response
        );

        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{categoryGuid}")
    public ResponseEntity<ApiResponse<FoodCategoryResponse>> updateFoodCategory(
            @PathVariable String categoryGuid,
            @Valid @RequestBody UpdateFoodCategoryRequest request,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        FoodCategoryResponse response = adminFoodCategoryService.updateFoodCategory(categoryGuid, request, authenticatedUser);

        ApiResponse<FoodCategoryResponse> apiResponse = new ApiResponse<>(
                true,
                "Food category updated successfully",
                response
        );

        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{categoryGuid}")
    public ResponseEntity<ApiResponse<Void>> deleteFoodCategory(
            @PathVariable String categoryGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        adminFoodCategoryService.deleteFoodCategory(categoryGuid, authenticatedUser);

        ApiResponse<Void> apiResponse = new ApiResponse<>(
                true,
                "Food category deleted successfully",
                null
        );

        return ResponseEntity.ok(apiResponse);
    }
}
