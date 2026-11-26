package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.CreateFoodCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateFoodCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.response.FoodCategoryResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

import java.util.List;

public interface AdminFoodCategoryService {

    FoodCategoryResponse createFoodCategory(CreateFoodCategoryRequest request, AuthenticatedUser authenticatedUser);

    List<FoodCategoryResponse> getAllFoodCategories(AuthenticatedUser authenticatedUser);

    FoodCategoryResponse getFoodCategoryByGuid(String categoryGuid, AuthenticatedUser authenticatedUser);

    FoodCategoryResponse updateFoodCategory(String categoryGuid, UpdateFoodCategoryRequest request, AuthenticatedUser authenticatedUser);

    void deleteFoodCategory(String categoryGuid, AuthenticatedUser authenticatedUser);
}
