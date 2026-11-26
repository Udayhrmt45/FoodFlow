package com.foodordering.food_ordering_backend.repo;

public interface FoodItemCategoryMappingStore {

    void createMapping(Long foodItemId, Long foodCategoryId, Long createdBy);

    void deleteMappingsByFoodItemId(Long foodItemId, Long updatedBy);
}