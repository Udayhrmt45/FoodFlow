package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.OrderStatus;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderStatusRowMapper implements RowMapper<OrderStatus> {

    @Override
    public OrderStatus mapRow(
            ResultSet rs,
            int rowNum) throws SQLException {

        OrderStatus status = new OrderStatus();

        status.setStatusId(
                rs.getLong("status_id"));

        status.setStatusGuid(
                rs.getString("status_guid"));

        status.setStatusName(
                rs.getString("status_name"));

        status.setDescription(
                rs.getString("description"));

        status.setIsActive(
                rs.getBoolean("is_active"));

        status.setIsDeleted(
                rs.getBoolean("is_deleted"));

        if (rs.getTimestamp("created_on") != null) {
            status.setCreatedOn(
                    rs.getTimestamp("created_on").toLocalDateTime());
        }

        status.setCreatedBy(
                rs.getObject("created_by", Long.class));

        if (rs.getTimestamp("updated_on") != null) {
            status.setUpdatedOn(
                    rs.getTimestamp("updated_on").toLocalDateTime());
        }

        status.setUpdatedBy(
                rs.getObject("updated_by", Long.class));

        return status;
    }
}
