package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.UserSession;
import com.foodordering.food_ordering_backend.repo.UserSessionStore;
import com.foodordering.food_ordering_backend.repo.mapper.UserSessionRowMapper;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserSessionStoreImpl implements UserSessionStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public UserSessionStoreImpl(
            NamedParameterJdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long create(UserSession userSession) {

        String procedure = """
                CALL sp_user_sessions_create(
                    :p_session_guid,
                    :p_user_id,
                    :p_token_hash,
                    :p_expires_on,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters =
                new MapSqlParameterSource();

        parameters.addValue(
                "p_session_guid",
                userSession.getSessionGuid()
        );

        parameters.addValue(
                "p_user_id",
                userSession.getUserId()
        );

        parameters.addValue(
                "p_token_hash",
                userSession.getTokenHash()
        );

        parameters.addValue(
                "p_expires_on",
                userSession.getExpiresOn()
        );

        parameters.addValue(
                "p_created_by",
                userSession.getCreatedBy()
        );

        parameters.addValue(
                "p_updated_by",
                userSession.getUpdatedBy()
        );

        return jdbcTemplate.queryForObject(
                procedure,
                parameters,
                Long.class
        );
    }

    @Override
    public UserSession getByTokenHash(String tokenHash) {

        String procedure =
                "CALL sp_user_sessions_get_by_token_hash(:p_token_hash)";

        MapSqlParameterSource parameters =
                new MapSqlParameterSource();

        parameters.addValue(
                "p_token_hash",
                tokenHash
        );

        List<UserSession> sessions =
                jdbcTemplate.query(
                        procedure,
                        parameters,
                        new UserSessionRowMapper()
                );

        if (sessions.isEmpty()) {
            return null;
        }

        return sessions.get(0);
    }

    @Override
    public void deactivate(
            String tokenHash,
            Long updatedBy) {

        String procedure =
                "CALL sp_user_sessions_deactivate(" +
                ":p_token_hash, :p_updated_by)";

        MapSqlParameterSource parameters =
                new MapSqlParameterSource();

        parameters.addValue(
                "p_token_hash",
                tokenHash
        );

        parameters.addValue(
                "p_updated_by",
                updatedBy
        );

        jdbcTemplate.update(
                procedure,
                parameters
        );
    }

    @Override
    public void deactivateAll(
            Long userId,
            Long updatedBy) {

        String procedure =
                "CALL sp_user_sessions_deactivate_all(" +
                ":p_user_id, :p_updated_by)";

        MapSqlParameterSource parameters =
                new MapSqlParameterSource();

        parameters.addValue(
                "p_user_id",
                userId
        );

        parameters.addValue(
                "p_updated_by",
                updatedBy
        );

        jdbcTemplate.update(
                procedure,
                parameters
        );
    }
}
