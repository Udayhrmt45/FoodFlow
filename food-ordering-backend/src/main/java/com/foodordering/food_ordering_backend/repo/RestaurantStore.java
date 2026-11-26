package com.foodordering.food_ordering_backend.repo;

import java.util.List;

import com.foodordering.food_ordering_backend.model.Restaurant;

public interface RestaurantStore {
    Long createRestaurant(Restaurant restaurant);

    Restaurant getRestaurantByGuid(String restaurantGuid);

    Restaurant getRestaurantByOwnerUserId(Long ownerUserId);

    List<Restaurant> getAllRestaurants();

    List<Restaurant> getFilteredRestaurants(String city, String foodCategoryGuid, String search);

    List<Restaurant> getByCity(String city);

    void updateRestaurant(Restaurant restaurant);

    void updateRestaurantStatus(String restaurantGuid, Boolean isActive, Long updatedBy);

    boolean restaurantExistsByOwnerUserId(Long ownerUserId);

    Restaurant getRestaurantById(Long restaurantId);

    List<Restaurant> getAllRestaurantsForAdmin();

    void approveRestaurant(Long restaurantId, Long updatedBy);
}
