package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.OrderItem;
import com.foodordering.food_ordering_backend.repo.OrderItemStore;
import com.foodordering.food_ordering_backend.repo.mapper.OrderItemRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderItemStoreImpl implements OrderItemStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public OrderItemStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createOrderItem(OrderItem orderItem) {

        String procedure = """
                CALL sp_order_items_create(
                    :p_order_item_guid,
                    :p_order_id,
                    :p_food_item_id,
                    :p_food_item_name,
                    :p_unit_price,
                    :p_quantity,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_order_item_guid", orderItem.getOrderItemGuid());

        parameters.addValue(
                "p_order_id",
                orderItem.getOrderId());

        parameters.addValue(
                "p_food_item_id",
                orderItem.getFoodItemId());

        parameters.addValue(
                "p_food_item_name",
                orderItem.getFoodItemName());

        parameters.addValue(
                "p_unit_price",
                orderItem.getUnitPrice());

        parameters.addValue(
                "p_quantity",
                orderItem.getQuantity());

        parameters.addValue(
                "p_created_by",
                orderItem.getCreatedBy());

        parameters.addValue(
                "p_updated_by",
                orderItem.getUpdatedBy());

        List<Long> orderItemIds = jdbcTemplate.query(
                procedure,
                parameters,
                (rs, rowNum) -> rs.getLong("order_item_id"));

        if (orderItemIds.isEmpty()) {
            return null;
        }

        return orderItemIds.get(0);
    }

    @Override
    public List<OrderItem> getOrderItemsByOrderId(
            Long orderId) {

        String procedure = """
                CALL sp_order_items_get_by_order_id(
                    :p_order_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue(
                "p_order_id",
                orderId);

        return jdbcTemplate.query(
                procedure,
                parameters,
                new OrderItemRowMapper());
    }

}
