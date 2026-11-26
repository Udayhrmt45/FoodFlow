package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.OrderItem;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderItemRowMapper implements RowMapper<OrderItem> {

    @Override
    public OrderItem mapRow(ResultSet rs, int rowNum) throws SQLException {

        OrderItem orderItem = new OrderItem();

        orderItem.setOrderItemId(rs.getLong("order_item_id"));

        orderItem.setOrderItemGuid(rs.getString("order_item_guid"));

        orderItem.setOrderId(rs.getLong("order_id"));

        orderItem.setFoodItemId(rs.getLong("food_item_id"));

        orderItem.setFoodItemName(rs.getString("food_item_name"));

        orderItem.setUnitPrice(rs.getBigDecimal("unit_price"));

        orderItem.setQuantity(rs.getInt("quantity"));

        orderItem.setTotalPrice(rs.getBigDecimal("total_price"));

        orderItem.setIsActive(rs.getBoolean("is_active"));

        orderItem.setIsDeleted(rs.getBoolean("is_deleted"));

        if (rs.getTimestamp("created_on") != null) {
            orderItem.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());
        }

        orderItem.setCreatedBy(rs.getObject("created_by", Long.class));

        if (rs.getTimestamp("updated_on") != null) {
            orderItem.setUpdatedOn(rs.getTimestamp("updated_on").toLocalDateTime());
        }

        orderItem.setUpdatedBy(rs.getObject("updated_by", Long.class));

        return orderItem;
    }
}
