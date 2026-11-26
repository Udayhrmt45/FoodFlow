package com.foodordering.food_ordering_backend.service.impl;

import org.springframework.stereotype.Service;

import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.exception.UnauthorizedException;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.model.RestaurantDashboardSummary;
import com.foodordering.food_ordering_backend.repo.RestaurantDashboardStore;
import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.RestaurantDashboardService;

@Service
public class RestaurantDashboardServiceImpl implements RestaurantDashboardService {

    private final RestaurantDashboardStore restaurantDashboardStore;
    private final RestaurantStore restaurantStore;
    private final UserStore userStore;

    public RestaurantDashboardServiceImpl(
            RestaurantDashboardStore restaurantDashboardStore,
            RestaurantStore restaurantStore,
            UserStore userStore) {
        this.restaurantDashboardStore = restaurantDashboardStore;
        this.restaurantStore = restaurantStore;
        this.userStore = userStore;
    }

    @Override
    public RestaurantDashboardSummary getDashboardSummary(AuthenticatedUser authenticatedUser) {

        if (authenticatedUser == null) {
            throw new UnauthorizedException(
                    "Authentication is required",
                    "AUTHENTICATION_REQUIRED");
        }

        Long restaurantOwnerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");
        if (restaurantOwnerRoleId == null || !restaurantOwnerRoleId.equals(authenticatedUser.getRoleId())) {
            throw new ForbiddenException(
                    "Only restaurant owners can access the restaurant dashboard",
                    "RESTAURANT_OWNER_REQUIRED");
        }

        Restaurant restaurant = restaurantStore.getRestaurantByOwnerUserId(authenticatedUser.getUserId());
        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND");
        }

        RestaurantDashboardSummary summary = restaurantDashboardStore
                .getDashboardSummaryByRestaurantId(restaurant.getRestaurantId());

        if (summary == null) {
            throw new ResourceNotFoundException(
                    "Dashboard summary not found",
                    "DASHBOARD_NOT_FOUND");
        }

        return summary;
    }
}
