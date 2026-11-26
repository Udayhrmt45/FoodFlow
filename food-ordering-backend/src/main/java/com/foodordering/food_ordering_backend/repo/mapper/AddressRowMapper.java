package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.Address;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class AddressRowMapper implements RowMapper<Address> {

    @Override
    public Address mapRow(ResultSet rs, int rowNum) throws SQLException {
        Address address = new Address();

        address.setAddressId(rs.getLong("address_id"));
        address.setAddressGuid(rs.getString("address_guid"));
        address.setUserId(rs.getLong("user_id"));
        address.setAddressLine1(rs.getString("address_line_1"));
        address.setAddressLine2(rs.getString("address_line_2"));
        address.setLandmark(rs.getString("landmark"));
        address.setCity(rs.getString("city"));
        address.setState(rs.getString("state"));
        address.setPinCode(rs.getString("pin_code"));
        address.setAddressType(rs.getString("address_type"));
        address.setIsActive(rs.getBoolean("is_active"));
        address.setIsDeleted(rs.getBoolean("is_deleted"));

        if (rs.getTimestamp("created_on") != null) {
            address.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());
        }

        if (rs.getObject("created_by") != null) {
            address.setCreatedBy(rs.getLong("created_by"));
        }

        if (rs.getTimestamp("updated_on") != null) {
            address.setUpdatedOn(rs.getTimestamp("updated_on").toLocalDateTime());
        }

        if (rs.getObject("updated_by") != null) {
            address.setUpdatedBy(rs.getLong("updated_by"));
        }

        return address;
    }
}
