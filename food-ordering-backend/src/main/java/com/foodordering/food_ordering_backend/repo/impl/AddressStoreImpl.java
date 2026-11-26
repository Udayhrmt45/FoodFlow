package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.Address;
import com.foodordering.food_ordering_backend.repo.AddressStore;
import com.foodordering.food_ordering_backend.repo.mapper.AddressRowMapper;

import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AddressStoreImpl implements AddressStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public AddressStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createAddress(Address address) {
        String procedure = """
                CALL sp_addresses_create(
                    :p_address_guid,
                    :p_user_id,
                    :p_address_line_1,
                    :p_address_line_2,
                    :p_landmark,
                    :p_city,
                    :p_state,
                    :p_pin_code,
                    :p_address_type,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_address_guid", address.getAddressGuid());
        parameters.addValue("p_user_id", address.getUserId());
        parameters.addValue("p_address_line_1", address.getAddressLine1());
        parameters.addValue("p_address_line_2", address.getAddressLine2());
        parameters.addValue("p_landmark", address.getLandmark());
        parameters.addValue("p_city", address.getCity());
        parameters.addValue("p_state", address.getState());
        parameters.addValue("p_pin_code", address.getPinCode());
        parameters.addValue("p_address_type", address.getAddressType());
        parameters.addValue("p_created_by", address.getCreatedBy());
        parameters.addValue("p_updated_by", address.getUpdatedBy());

        return jdbcTemplate.queryForObject(
                procedure,
                parameters,
                (rs, rowNum) -> rs.getLong("address_id"));
    }

    @Override
    public Address getAddressByGuid(String addressGuid) {
        String procedure = """
                CALL sp_addresses_get_by_guid(
                    :p_address_guid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_address_guid", addressGuid);

        List<Address> addresses = jdbcTemplate.query(procedure, parameters, new AddressRowMapper());

        if (addresses.isEmpty()) {
            return null;
        }

        return addresses.get(0);
    }

    @Override
    public List<Address> getAddressesByUserId(Long userId) {
        String procedure = """
                CALL sp_addresses_get_by_user_id(
                    :p_user_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_user_id", userId);

        return jdbcTemplate.query(procedure, parameters, new AddressRowMapper());
    }

    @Override
    public void updateAddress(Address address) {
        String procedure = """
                CALL sp_addresses_update(
                    :p_address_guid,
                    :p_address_line_1,
                    :p_address_line_2,
                    :p_landmark,
                    :p_city,
                    :p_state,
                    :p_pin_code,
                    :p_address_type,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_address_guid", address.getAddressGuid());
        parameters.addValue("p_address_line_1", address.getAddressLine1());
        parameters.addValue("p_address_line_2", address.getAddressLine2());
        parameters.addValue("p_landmark", address.getLandmark());
        parameters.addValue("p_city", address.getCity());
        parameters.addValue("p_state", address.getState());
        parameters.addValue("p_pin_code", address.getPinCode());
        parameters.addValue("p_address_type", address.getAddressType());
        parameters.addValue("p_updated_by", address.getUpdatedBy());

        jdbcTemplate.update(procedure, parameters);
    }

    @Override
    public void updateAddressStatus(String addressGuid, Boolean isActive, Long updatedBy) {
        String procedure = """
                CALL sp_addresses_update_status(
                    :p_address_guid,
                    :p_is_active,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_address_guid", addressGuid);
        parameters.addValue("p_is_active", isActive);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }

    @Override
    public void deleteAddress(String addressGuid, Long updatedBy) {
        String procedure = """
                CALL sp_addresses_delete(
                    :p_address_guid,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_address_guid", addressGuid);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }
}
