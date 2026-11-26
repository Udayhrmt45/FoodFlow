package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.Cart;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class CartRowMapper implements RowMapper<Cart> {

    @Override
    public Cart mapRow(ResultSet rs, int rowNum) throws SQLException {

        Cart cart = new Cart();

        cart.setCartId(rs.getLong("cart_id"));
        cart.setCartGuid(rs.getString("cart_guid"));
        cart.setUserId(rs.getLong("user_id"));
        cart.setRestaurantId(rs.getLong("restaurant_id"));
        cart.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());

        long createdBy = rs.getLong("created_by");
        if (rs.wasNull()) {
            cart.setCreatedBy(null);
        } else {
            cart.setCreatedBy(createdBy);
        }

        cart.setUpdatedOn(rs.getTimestamp("updated_on").toLocalDateTime());

        long updatedBy = rs.getLong("updated_by");
        if (rs.wasNull()) {
            cart.setUpdatedBy(null);
        } else {
            cart.setUpdatedBy(updatedBy);
        }

        return cart;
    }
}
