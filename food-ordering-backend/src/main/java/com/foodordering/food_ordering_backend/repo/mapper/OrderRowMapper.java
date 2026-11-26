package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.Order;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderRowMapper implements RowMapper<Order> {

    @Override
    public Order mapRow(ResultSet rs, int rowNum) throws SQLException {

        Order order = new Order();

        order.setOrderId(rs.getLong("order_id"));
        order.setOrderGuid(rs.getString("order_guid"));
        order.setUserId(rs.getLong("user_id"));
        order.setRestaurantId(rs.getLong("restaurant_id"));
        order.setAddressId(rs.getLong("address_id"));
        order.setStatusId(rs.getLong("status_id"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setDeliveryAddressLine1(rs.getString("delivery_address_line_1"));
        order.setDeliveryAddressLine2(rs.getString("delivery_address_line_2"));
        order.setDeliveryLandmark(rs.getString("delivery_landmark"));
        order.setDeliveryCity(rs.getString("delivery_city"));
        order.setDeliveryState(rs.getString("delivery_state"));
        order.setDeliveryPinCode(rs.getString("delivery_pin_code"));
        order.setSubtotal(rs.getBigDecimal("subtotal"));
        order.setTaxAmount(rs.getBigDecimal("tax_amount"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setOrderedOn(rs.getTimestamp("ordered_on").toLocalDateTime());
        order.setIsActive(rs.getBoolean("is_active"));
        order.setIsDeleted(rs.getBoolean("is_deleted"));

        if (rs.getTimestamp("created_on") != null) {
            order.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());
        }

        order.setCreatedBy(rs.getObject("created_by", Long.class));

        if (rs.getTimestamp("updated_on") != null) {
            order.setUpdatedOn(rs.getTimestamp("updated_on").toLocalDateTime());
        }

        order.setUpdatedBy(rs.getObject("updated_by", Long.class));

        return order;
    }
}
