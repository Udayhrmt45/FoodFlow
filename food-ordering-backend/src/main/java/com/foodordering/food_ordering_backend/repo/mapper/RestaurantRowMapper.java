package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.Restaurant;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class RestaurantRowMapper implements RowMapper<Restaurant> {

    @Override
    public Restaurant mapRow(ResultSet rs, int rowNum) throws SQLException {

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(rs.getLong("restaurant_id"));
        restaurant.setOwnerUserId(rs.getLong("owner_user_id"));
        restaurant.setRestaurantGuid(rs.getString("restaurant_guid"));
        restaurant.setName(rs.getString("name"));
        restaurant.setDescription(rs.getString("description"));
        restaurant.setImageUrl(rs.getString("image_url"));
        restaurant.setPhone(rs.getString("phone"));
        restaurant.setEmail(rs.getString("email"));
        restaurant.setAddressLine1(rs.getString("address_line_1"));
        restaurant.setAddressLine2(rs.getString("address_line_2"));
        restaurant.setCity(rs.getString("city"));
        restaurant.setState(rs.getString("state"));
        restaurant.setPinCode(rs.getString("pin_code"));
        if (rs.getTime("opening_time") != null) {
            restaurant.setOpeningTime(rs.getTime("opening_time").toLocalTime());
        }
        if (rs.getTime("closing_time") != null) {
            restaurant.setClosingTime(rs.getTime("closing_time").toLocalTime());
        }
        restaurant.setApprovalStatus(rs.getString("approval_status"));
        restaurant.setIsActive(rs.getBoolean("is_active"));
        restaurant.setIsDeleted(rs.getBoolean("is_deleted"));
        if (rs.getTimestamp("created_on") != null) {
            restaurant.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());
        }
        if (rs.getObject("created_by") != null) {
            restaurant.setCreatedBy(rs.getLong("created_by"));
        }
        if (rs.getTimestamp("updated_on") != null) {
            restaurant.setUpdatedOn(rs.getTimestamp("updated_on").toLocalDateTime());
        }
        if (rs.getObject("updated_by") != null) {
            restaurant.setUpdatedBy(rs.getLong("updated_by"));
        }
        return restaurant;
    }
}
