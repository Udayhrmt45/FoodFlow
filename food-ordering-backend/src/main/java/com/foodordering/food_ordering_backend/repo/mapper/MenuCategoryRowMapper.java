package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.MenuCategory;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MenuCategoryRowMapper implements RowMapper<MenuCategory> {

    @Override
    public MenuCategory mapRow(ResultSet rs, int rowNum) throws SQLException {

        MenuCategory category = new MenuCategory();

        category.setMenuCategoryId(
                rs.getLong("menu_category_id")
        );

        category.setMenuCategoryGuid(
                rs.getString("menu_category_guid")
        );

        category.setMenuId(
                rs.getLong("menu_id")
        );

        category.setName(
                rs.getString("name")
        );

        category.setDescription(
                rs.getString("description")
        );

        category.setDisplayOrder(
                rs.getInt("display_order")
        );

        category.setIsActive(
                rs.getBoolean("is_active")
        );

        category.setIsDeleted(
                rs.getBoolean("is_deleted")
        );

        if (rs.getTimestamp("created_on") != null) {
            category.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());
        }

        long createdBy = rs.getLong("created_by");

        if (!rs.wasNull()) {
            category.setCreatedBy(createdBy);
        }

        if (rs.getTimestamp("updated_on") != null) {
            category.setUpdatedOn(rs.getTimestamp("updated_on").toLocalDateTime());
        }

        long updatedBy = rs.getLong("updated_by");

        if (!rs.wasNull()) {
            category.setUpdatedBy(updatedBy);
        }

        return category;
    }
}
