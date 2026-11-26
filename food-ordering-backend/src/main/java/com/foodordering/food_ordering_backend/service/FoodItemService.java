package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.CreateFoodItemRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateFoodItemRequest;
import com.foodordering.food_ordering_backend.dtos.response.FoodItemResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import java.util.List;

public interface FoodItemService {

    FoodItemResponse createFoodItem(CreateFoodItemRequest request, AuthenticatedUser authenticatedUser);

    FoodItemResponse getFoodItemByGuid(String foodItemGuid, AuthenticatedUser authenticatedUser);

    List<FoodItemResponse> getFoodItemsByCategoryGuid(String menuCategoryGuid, AuthenticatedUser authenticatedUser);

    List<FoodItemResponse> getAllFoodItems(AuthenticatedUser authenticatedUser);

    FoodItemResponse updateFoodItem(String foodItemGuid, UpdateFoodItemRequest request,
            AuthenticatedUser authenticatedUser);

    void updateFoodItemStatus(String foodItemGuid, Boolean isActive, AuthenticatedUser authenticatedUser);
}
