package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.Menu;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MenuRowMapper implements RowMapper<Menu> {

    @Override
    public Menu mapRow(ResultSet rs,int rowNum) throws SQLException {

        Menu menu = new Menu();

        menu.setMenuId(rs.getLong("menu_id"));

        menu.setMenuGuid(rs.getString("menu_guid"));

        menu.setRestaurantId(rs.getLong("restaurant_id"));

        menu.setName(rs.getString("name"));

        menu.setDescription(rs.getString("description"));

        menu.setIsActive(rs.getBoolean("is_active"));

        menu.setIsDeleted(rs.getBoolean("is_deleted"));

        if (rs.getTimestamp("created_on") != null) {
            menu.setCreatedOn(
                rs.getTimestamp("created_on").toLocalDateTime()
            );
        }

        if (rs.getObject("created_by") != null) {
            menu.setCreatedBy(
                rs.getLong("created_by")
            );
        }

        if (rs.getTimestamp("updated_on") != null) {
            menu.setUpdatedOn(
                rs.getTimestamp("updated_on").toLocalDateTime()
            );
        }

        if (rs.getObject("updated_by") != null) {
            menu.setUpdatedBy(
                rs.getLong("updated_by")
            );
        }

        return menu;
    }
}
