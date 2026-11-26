package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.request.CreateFoodItemRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateFoodItemRequest;
import com.foodordering.food_ordering_backend.dtos.response.FoodItemResponse;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.FoodItemService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/food-items")
public class FoodItemController {

        private final FoodItemService foodItemService;

        public FoodItemController(FoodItemService foodItemService) {
                this.foodItemService = foodItemService;
        }

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public ApiResponse<FoodItemResponse> createFoodItem(@Valid @RequestBody CreateFoodItemRequest request,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                FoodItemResponse response = foodItemService.createFoodItem(request, authenticatedUser);

                return new ApiResponse<>(
                                true,
                                "Food item created successfully",
                                response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @GetMapping("/{foodItemGuid}")
        public ApiResponse<FoodItemResponse> getFoodItemByGuid(
                        @PathVariable String foodItemGuid,
                        @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

                FoodItemResponse response = foodItemService.getFoodItemByGuid(foodItemGuid, authenticatedUser);

                return new ApiResponse<>(
                                true,
                                "Food item retrieved successfully",
                                response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @GetMapping("/category/{menuCategoryGuid}")
        public ApiResponse<List<FoodItemResponse>> getFoodItemsByCategoryGuid(
                        @PathVariable String menuCategoryGuid,
                        @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

                List<FoodItemResponse> response = foodItemService.getFoodItemsByCategoryGuid(menuCategoryGuid,
                                authenticatedUser);

                return new ApiResponse<>(
                                true,
                                "Food items retrieved successfully",
                                response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @GetMapping
        public ApiResponse<List<FoodItemResponse>> getAllFoodItems(
                        @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

                List<FoodItemResponse> response = foodItemService.getAllFoodItems(authenticatedUser);

                return new ApiResponse<>(
                                true,
                                "Food items retrieved successfully",
                                response);
        }

        @PutMapping("/{foodItemGuid}")
        public ApiResponse<FoodItemResponse> updateFoodItem(@PathVariable String foodItemGuid,
                        @Valid @RequestBody UpdateFoodItemRequest request,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                FoodItemResponse response = foodItemService.updateFoodItem(foodItemGuid, request, authenticatedUser);

                return new ApiResponse<>(
                                true,
                                "Food item updated successfully",
                                response);
        }

        @PatchMapping("/{foodItemGuid}/status")
        public ApiResponse<Void> updateFoodItemStatus(@PathVariable String foodItemGuid, @RequestParam Boolean isActive,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                foodItemService.updateFoodItemStatus(foodItemGuid, isActive, authenticatedUser);

                return new ApiResponse<>(
                                true,
                                "Food item status updated successfully",
                                null);
        }
}
