package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.model.RestaurantDashboardSummary;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

public interface RestaurantDashboardService {

    RestaurantDashboardSummary getDashboardSummary(AuthenticatedUser authenticatedUser);
}
