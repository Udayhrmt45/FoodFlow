package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.FoodCategory;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class FoodCategoryRowMapper
        implements RowMapper<FoodCategory> {

    @Override
    public FoodCategory mapRow(ResultSet rs,int rowNum) throws SQLException {

        FoodCategory category = new FoodCategory();

        category.setCategoryId(
                rs.getLong("category_id"));

        category.setCategoryGuid(
                rs.getString("category_guid"));

        category.setName(
                rs.getString("name"));

        category.setDescription(
                rs.getString("description"));

        category.setImageUrl(
                rs.getString("image_url"));

        category.setDisplayOrder(
                rs.getInt("display_order"));

        category.setIsActive(
                rs.getBoolean("is_active"));

        category.setIsDeleted(
                rs.getBoolean("is_deleted"));

        Timestamp createdOn = rs.getTimestamp("created_on");

        if (createdOn != null) {
            category.setCreatedOn(
                    createdOn.toLocalDateTime());
        }

        category.setCreatedBy(
                rs.getObject(
                        "created_by",
                        Long.class));

        Timestamp updatedOn = rs.getTimestamp("updated_on");

        if (updatedOn != null) {
            category.setUpdatedOn(
                    updatedOn.toLocalDateTime());
        }

        category.setUpdatedBy(
                rs.getObject(
                        "updated_by",
                        Long.class));

        return category;
    }
}