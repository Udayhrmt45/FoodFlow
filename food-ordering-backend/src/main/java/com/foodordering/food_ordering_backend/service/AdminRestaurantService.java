package com.foodordering.food_ordering_backend.service;

import java.util.List;

import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

public interface AdminRestaurantService {
    List<RestaurantResponse> getAllRestaurants(AuthenticatedUser authenticatedUser);

    RestaurantResponse approveRestaurant(String restaurantGuid, AuthenticatedUser authenticatedUser);

    RestaurantResponse activateRestaurant(String restaurantGuid, AuthenticatedUser authenticatedUser);

    RestaurantResponse deactivateRestaurant(String restaurantGuid, AuthenticatedUser authenticatedUser);
}
