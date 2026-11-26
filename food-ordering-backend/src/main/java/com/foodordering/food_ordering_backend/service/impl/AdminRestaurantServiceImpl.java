package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.AdminRestaurantService;
import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminRestaurantServiceImpl implements AdminRestaurantService {

    private final RestaurantStore restaurantStore;
    private final UserStore userStore;

    public AdminRestaurantServiceImpl(RestaurantStore restaurantStore, UserStore userStore) {
        this.restaurantStore = restaurantStore;
        this.userStore = userStore;
    }

    @Override
    public List<RestaurantResponse> getAllRestaurants(AuthenticatedUser authenticatedUser) {

        validateAdmin(authenticatedUser);

        List<Restaurant> restaurants = restaurantStore.getAllRestaurantsForAdmin();

        List<RestaurantResponse> responses = new ArrayList<>();

        for (Restaurant restaurant : restaurants) {
            responses.add(buildRestaurantResponse(restaurant));
        }

        return responses;
    }

    @Override
    public RestaurantResponse approveRestaurant(String restaurantGuid, AuthenticatedUser authenticatedUser) {

        validateAdmin(authenticatedUser);

        Restaurant restaurant = getRestaurant(restaurantGuid);

        if (!"PENDING".equalsIgnoreCase(restaurant.getApprovalStatus())) {
            throw new BadRequestException("Only pending restaurants can be approved",
                    "RESTAURANT_APPROVAL_NOT_ALLOWED");
        }

        restaurantStore.approveRestaurant(restaurant.getRestaurantId(), authenticatedUser.getUserId());

        Restaurant updatedRestaurant = restaurantStore.getRestaurantByGuid(restaurantGuid);

        if (updatedRestaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        return buildRestaurantResponse(updatedRestaurant);
    }

    @Override
    public RestaurantResponse activateRestaurant(String restaurantGuid, AuthenticatedUser authenticatedUser) {

        validateAdmin(authenticatedUser);

        Restaurant restaurant = getRestaurant(restaurantGuid);

        if (!"APPROVED".equalsIgnoreCase(restaurant.getApprovalStatus())) {
            throw new BadRequestException("Only approved restaurants can be activated",
                    "RESTAURANT_ACTIVATION_NOT_ALLOWED");
        }

        if (Boolean.TRUE.equals(restaurant.getIsActive())) {
            throw new BadRequestException("Restaurant is already active", "RESTAURANT_ALREADY_ACTIVE");
        }

        restaurantStore.updateRestaurantStatus(restaurant.getRestaurantGuid(), true, authenticatedUser.getUserId());

        Restaurant updatedRestaurant = restaurantStore.getRestaurantByGuid(restaurantGuid);

        if (updatedRestaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        return buildRestaurantResponse(updatedRestaurant);
    }

    @Override
    public RestaurantResponse deactivateRestaurant(String restaurantGuid, AuthenticatedUser authenticatedUser) {

        validateAdmin(authenticatedUser);

        Restaurant restaurant = getRestaurant(restaurantGuid);

        if (!"APPROVED".equalsIgnoreCase(restaurant.getApprovalStatus())) {
            throw new BadRequestException("Only approved restaurants can be deactivated",
                    "RESTAURANT_DEACTIVATION_NOT_ALLOWED");
        }

        if (!Boolean.TRUE.equals(restaurant.getIsActive())) {
            throw new BadRequestException("Restaurant is already inactive", "RESTAURANT_ALREADY_INACTIVE");
        }

        restaurantStore.updateRestaurantStatus(restaurant.getRestaurantGuid(), false, authenticatedUser.getUserId());

        Restaurant updatedRestaurant = restaurantStore.getRestaurantByGuid(restaurantGuid);

        if (updatedRestaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        return buildRestaurantResponse(updatedRestaurant);
    }

    private void validateAdmin(AuthenticatedUser authenticatedUser) {

        Long adminRoleId = userStore.getUserRoleIdByName("ADMIN");

        if (adminRoleId == null) {
            throw new BadRequestException("Admin role not found", "ADMIN_ROLE_NOT_FOUND");
        }

        if (!adminRoleId.equals(authenticatedUser.getRoleId())) {
            throw new ForbiddenException("Admin access is required", "ADMIN_ACCESS_DENIED");
        }
    }

    private Restaurant getRestaurant(String restaurantGuid) {

        Restaurant restaurant = restaurantStore.getRestaurantByGuid(restaurantGuid);

        if (restaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        return restaurant;
    }

    private RestaurantResponse buildRestaurantResponse(Restaurant restaurant) {

        RestaurantResponse response = new RestaurantResponse();

        response.setRestaurantGuid(restaurant.getRestaurantGuid());

        response.setName(restaurant.getName());

        response.setDescription(restaurant.getDescription());

        response.setPhone(restaurant.getPhone());

        response.setEmail(restaurant.getEmail());

        response.setAddressLine1(restaurant.getAddressLine1());

        response.setAddressLine2(restaurant.getAddressLine2());

        response.setCity(restaurant.getCity());

        response.setState(restaurant.getState());

        response.setPinCode(restaurant.getPinCode());

        response.setOpeningTime(restaurant.getOpeningTime());

        response.setClosingTime(restaurant.getClosingTime());

        response.setApprovalStatus(restaurant.getApprovalStatus());

        response.setIsActive(restaurant.getIsActive());

        return response;
    }
}