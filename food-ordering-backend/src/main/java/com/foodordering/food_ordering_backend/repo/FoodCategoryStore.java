package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.FoodCategory;
import com.foodordering.food_ordering_backend.model.Restaurant;

import java.util.List;

public interface FoodCategoryStore {

    List<FoodCategory> getAllFoodCategories();

    FoodCategory getFoodCategoryByGuid(String categoryGuid);

    List<Restaurant> getRestaurantsByFoodCategory(String categoryGuid);

    FoodCategory createFoodCategory(FoodCategory foodCategory);

    List<FoodCategory> getAllAdminFoodCategories();

    FoodCategory getAdminFoodCategoryByGuid(String categoryGuid);

    void updateFoodCategory(FoodCategory foodCategory);

    void deleteFoodCategory(String categoryGuid, Long updatedBy);

    boolean foodCategoryExistsByName(String name);
}
