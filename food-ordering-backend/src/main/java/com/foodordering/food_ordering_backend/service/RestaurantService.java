package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.CreateRestaurantRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateRestaurantRequest;
import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

import java.util.List;

public interface RestaurantService {

    RestaurantResponse createRestaurant(CreateRestaurantRequest request, AuthenticatedUser authenticatedUser);

    RestaurantResponse getMyRestaurant(AuthenticatedUser authenticatedUser);

    RestaurantResponse getRestaurantByGuid(String restaurantGuid, AuthenticatedUser authenticatedUser);

    List<RestaurantResponse> getAllRestaurants(String city, String foodCategoryGuid, String search);

    List<RestaurantResponse> getAllRestaurants(AuthenticatedUser authenticatedUser);

    List<RestaurantResponse> getRestaurantsByCity(String city);

    RestaurantResponse updateRestaurant(String restaurantGuid, UpdateRestaurantRequest request,
            AuthenticatedUser authenticatedUser);

    void updateRestaurantStatus(String restaurantGuid, Boolean isActive, AuthenticatedUser authenticatedUser);
}
