package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.FoodItem;
import java.util.List;

public interface FoodItemStore {

    Long createFoodItem(FoodItem foodItem);

    FoodItem getFoodItemByGuid(String foodItemGuid);

    FoodItem getFoodItemById(Long foodItemId);

    List<FoodItem> getFoodItemsByCategoryId(Long menuCategoryId);

    List<FoodItem> getAllFoodItems();

    boolean foodItemExistsByName(Long menuCategoryId, String name);

    void updateFoodItem(FoodItem foodItem);

    void updateFoodItemStatus(String foodItemGuid, Boolean isActive, Long updatedBy);
}
