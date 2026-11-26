package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.RestaurantDashboardSummary;

public interface RestaurantDashboardStore {

    RestaurantDashboardSummary getDashboardSummaryByRestaurantId(Long restaurantId);
}
