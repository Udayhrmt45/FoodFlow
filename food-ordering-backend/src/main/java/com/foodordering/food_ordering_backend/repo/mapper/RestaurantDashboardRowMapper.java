package com.foodordering.food_ordering_backend.repo.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.foodordering.food_ordering_backend.model.RestaurantDashboardSummary;

public class RestaurantDashboardRowMapper implements RowMapper<RestaurantDashboardSummary> {

    @Override
    public RestaurantDashboardSummary mapRow(ResultSet rs, int rowNum) throws SQLException {
        RestaurantDashboardSummary summary = new RestaurantDashboardSummary();
        summary.setActiveOrders(rs.getLong("active_orders"));
        summary.setTotalLifetimeOrders(rs.getLong("total_lifetime_orders"));
        summary.setTotalRevenue(rs.getBigDecimal("total_revenue"));
        return summary;
    }
}
