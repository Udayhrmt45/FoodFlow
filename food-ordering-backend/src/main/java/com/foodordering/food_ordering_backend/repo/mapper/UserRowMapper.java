package com.foodordering.food_ordering_backend.repo.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.foodordering.food_ordering_backend.model.User;

public class UserRowMapper implements RowMapper<User> {

    @Override
    public User mapRow(ResultSet rs, int rowNum) throws SQLException {

        User user = new User();

        user.setUserId(rs.getLong("user_id"));
        user.setRoleId(rs.getLong("role_id"));
        user.setUserGuid(rs.getString("user_guid"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setPhone(rs.getString("phone"));
        user.setIsActive(rs.getBoolean("is_active"));
        user.setIsDeleted(rs.getBoolean("is_deleted"));

        if (rs.getTimestamp("created_on") != null) {
            user.setCreatedOn(
                    rs.getTimestamp("created_on").toLocalDateTime()
            );
        }

        if (rs.getObject("created_by") != null) {
            user.setCreatedBy(rs.getLong("created_by"));
        }

        if (rs.getTimestamp("updated_on") != null) {
            user.setUpdatedOn(
                    rs.getTimestamp("updated_on").toLocalDateTime()
            );
        }

        if (rs.getObject("updated_by") != null) {
            user.setUpdatedBy(rs.getLong("updated_by"));
        }

        return user;
    }
}