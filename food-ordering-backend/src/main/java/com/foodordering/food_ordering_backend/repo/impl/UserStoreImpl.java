package com.foodordering.food_ordering_backend.repo.impl;

import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.model.User;
import com.foodordering.food_ordering_backend.repo.mapper.UserRowMapper;

@Repository
public class UserStoreImpl implements UserStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public UserStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long getUserRoleIdByName(String roleName) {

        String procedure = "CALL sp_roles_get_by_name(:p_role_name)";

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_role_name", roleName);

        List<Long> roleIds = jdbcTemplate.query(
                procedure,
                parameters,
                (rs, rowNum) -> rs.getLong("role_id"));

        if (roleIds.isEmpty()) {
            return null;
        }

        return roleIds.get(0);
    }

    @Override
    public User getUserByEmail(String email) {

        String procedure = "CALL sp_users_get_by_email(:p_email)";

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_email", email);

        List<User> users = jdbcTemplate.query(procedure, parameters, new UserRowMapper());

        if (users.isEmpty()) {
            return null;
        }

        return users.get(0);
    }

    @Override
    public User getUserByGuid(String userGuid) {

        String procedure = "CALL sp_users_get_by_guid(:p_user_guid)";

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_user_guid", userGuid);

        List<User> users = jdbcTemplate.query(procedure, parameters, new UserRowMapper());

        if (users.isEmpty()) {
            return null;
        }

        return users.get(0);
    }

    @Override
    public boolean userExistsByEmail(String email) {

        String procedure = "CALL sp_users_exists_by_email(:p_email)";

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_email", email);

        Integer count = jdbcTemplate.queryForObject(procedure, parameters, Integer.class);

        if (count == null) {
            return false;
        }

        return count > 0;
    }

    @Override
    public Long createUser(User user) {

        String procedure = """
                CALL sp_users_create(
                    :p_role_id,
                    :p_user_guid,
                    :p_name,
                    :p_email,
                    :p_password_hash,
                    :p_phone,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_role_id", user.getRoleId());
        parameters.addValue("p_user_guid", user.getUserGuid());
        parameters.addValue("p_name", user.getName());
        parameters.addValue("p_email", user.getEmail());
        parameters.addValue("p_password_hash", user.getPasswordHash());
        parameters.addValue("p_phone", user.getPhone());
        parameters.addValue("p_created_by", user.getCreatedBy());
        parameters.addValue("p_updated_by", user.getUpdatedBy());

        return jdbcTemplate.queryForObject(procedure, parameters, Long.class);
    }

    @Override
    public void updateUserProfile(String userGuid, String name, String phone, String email, Long updatedBy) {

        String procedure = """
                CALL sp_users_update_profile(
                    :p_user_guid,
                    :p_name,
                    :p_phone,
                    :p_email,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_user_guid", userGuid);
        parameters.addValue("p_name", name);
        parameters.addValue("p_phone", phone);
        parameters.addValue("p_email", email);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }
}