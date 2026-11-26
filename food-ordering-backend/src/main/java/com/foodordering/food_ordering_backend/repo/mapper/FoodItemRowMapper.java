package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.FoodItem;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class FoodItemRowMapper implements RowMapper<FoodItem> {

    @Override
    public FoodItem mapRow(ResultSet rs, int rowNum) throws SQLException {

        FoodItem foodItem = new FoodItem();

        foodItem.setFoodItemId(rs.getLong("food_item_id"));

        foodItem.setFoodItemGuid(rs.getString("food_item_guid"));

        foodItem.setMenuCategoryId(rs.getLong("menu_category_id"));

        foodItem.setName(rs.getString("name"));

        foodItem.setDescription(rs.getString("description"));

        foodItem.setImageUrl(rs.getString("image_url"));

        foodItem.setPrice(rs.getBigDecimal("price"));

        foodItem.setIsActive(rs.getBoolean("is_active"));

        foodItem.setIsDeleted(rs.getBoolean("is_deleted"));

        if (rs.getTimestamp("created_on") != null) {
            foodItem.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());
        }

        long createdBy = rs.getLong("created_by");

        if (!rs.wasNull()) {
            foodItem.setCreatedBy(createdBy);
        }

        if (rs.getTimestamp("updated_on") != null) {
            foodItem.setUpdatedOn(rs.getTimestamp("updated_on").toLocalDateTime());
        }

        long updatedBy = rs.getLong("updated_by");

        if (!rs.wasNull()) {
            foodItem.setUpdatedBy(updatedBy);
        }

        return foodItem;
    }
}