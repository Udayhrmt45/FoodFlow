package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.response.FoodCategoryResponse;
import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;

import java.util.List;

public interface FoodCategoryService {

    List<FoodCategoryResponse> getAllFoodCategories();

    List<RestaurantResponse> getRestaurantsByFoodCategory(String categoryGuid);
}