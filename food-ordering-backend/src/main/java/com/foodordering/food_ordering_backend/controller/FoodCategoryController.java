package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.dtos.response.FoodCategoryResponse;
import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.service.FoodCategoryService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/food-categories")
public class FoodCategoryController {

    private final FoodCategoryService foodCategoryService;

    public FoodCategoryController(FoodCategoryService foodCategoryService) {

        this.foodCategoryService = foodCategoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FoodCategoryResponse>>> getAllFoodCategories() {

        List<FoodCategoryResponse> categories = foodCategoryService.getAllFoodCategories();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Food categories retrieved successfully",
                        categories));
    }

    @GetMapping("/{categoryGuid}/restaurants")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getRestaurantsByFoodCategory(
            @PathVariable String categoryGuid) {

        List<RestaurantResponse> restaurants = foodCategoryService.getRestaurantsByFoodCategory(categoryGuid);

        return ResponseEntity.ok(new ApiResponse<>(true, "Restaurants retrieved successfully", restaurants));
    }
}