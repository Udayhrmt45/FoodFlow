package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.OrderStatus;
import com.foodordering.food_ordering_backend.repo.OrderStatusStore;
import com.foodordering.food_ordering_backend.repo.mapper.OrderStatusRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderStatusStoreImpl implements OrderStatusStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public OrderStatusStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public OrderStatus getOrderStatusByName(String statusName) {

        String procedure = """
                CALL sp_order_statuses_get_by_name(
                    :p_status_name
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_status_name", statusName);

        List<OrderStatus> statuses = jdbcTemplate.query(
                procedure,
                parameters,
                new OrderStatusRowMapper());

        if (statuses.isEmpty()) {
            return null;
        }

        return statuses.get(0);
    }

    @Override
    public OrderStatus getOrderStatusById(Long statusId) {

        String procedure = """
                CALL sp_order_statuses_get_by_id(
                    :p_status_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_status_id", statusId);

        List<OrderStatus> statuses = jdbcTemplate.query(procedure, parameters, new OrderStatusRowMapper());

        if (statuses.isEmpty()) {
            return null;
        }

        return statuses.get(0);
    }
}
