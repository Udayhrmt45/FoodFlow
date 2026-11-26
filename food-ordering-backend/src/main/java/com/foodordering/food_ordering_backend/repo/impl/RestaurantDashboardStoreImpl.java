package com.foodordering.food_ordering_backend.repo.impl;

import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.foodordering.food_ordering_backend.model.RestaurantDashboardSummary;
import com.foodordering.food_ordering_backend.repo.RestaurantDashboardStore;
import com.foodordering.food_ordering_backend.repo.mapper.RestaurantDashboardRowMapper;

@Repository
public class RestaurantDashboardStoreImpl implements RestaurantDashboardStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public RestaurantDashboardStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public RestaurantDashboardSummary getDashboardSummaryByRestaurantId(Long restaurantId) {
        String procedure = """
                CALL sp_restaurant_dashboard_get_summary(
                    :p_restaurant_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_restaurant_id", restaurantId);

        List<RestaurantDashboardSummary> results = jdbcTemplate.query(
                procedure,
                parameters,
                new RestaurantDashboardRowMapper()
        );

        if (results.isEmpty()) {
            return null;
        }

        return results.get(0);
    }
}
