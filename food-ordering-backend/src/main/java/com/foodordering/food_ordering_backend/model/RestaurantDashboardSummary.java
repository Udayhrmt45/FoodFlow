package com.foodordering.food_ordering_backend.model;

import java.math.BigDecimal;

public class RestaurantDashboardSummary {

    private Long activeOrders;
    private Long totalLifetimeOrders;
    private BigDecimal totalRevenue;

    public RestaurantDashboardSummary() {
    }

    public RestaurantDashboardSummary(Long activeOrders, Long totalLifetimeOrders, BigDecimal totalRevenue) {
        this.activeOrders = activeOrders;
        this.totalLifetimeOrders = totalLifetimeOrders;
        this.totalRevenue = totalRevenue;
    }

    public Long getActiveOrders() {
        return activeOrders;
    }

    public void setActiveOrders(Long activeOrders) {
        this.activeOrders = activeOrders;
    }

    public Long getTotalLifetimeOrders() {
        return totalLifetimeOrders;
    }

    public void setTotalLifetimeOrders(Long totalLifetimeOrders) {
        this.totalLifetimeOrders = totalLifetimeOrders;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
