package com.foodordering.food_ordering_backend.repo.mapper;

import org.springframework.jdbc.core.RowMapper;

import com.foodordering.food_ordering_backend.model.UserSession;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserSessionRowMapper implements RowMapper<UserSession> {

    @Override
    public UserSession mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        UserSession userSession = new UserSession();

        userSession.setSessionId(
                rs.getLong("session_id")
        );

        userSession.setSessionGuid(
                rs.getString("session_guid")
        );

        userSession.setUserId(
                rs.getLong("user_id")
        );

        userSession.setTokenHash(
                rs.getString("token_hash")
        );

        if (rs.getTimestamp("expires_on") != null) {
            userSession.setExpiresOn(
                    rs.getTimestamp("expires_on")
                            .toLocalDateTime()
            );
        }

        userSession.setIsActive(
                rs.getBoolean("is_active")
        );

        userSession.setIsDeleted(
                rs.getBoolean("is_deleted")
        );

        userSession.setUserGuid(
                rs.getString("user_guid")
        );

        userSession.setRoleId(
                rs.getLong("role_id")
        );

        userSession.setName(
                rs.getString("name")
        );

        userSession.setEmail(
                rs.getString("email")
        );

        userSession.setPhone(
                rs.getString("phone")
        );

        return userSession;
    }
}
