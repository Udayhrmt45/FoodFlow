package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.CartItem;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class CartItemRowMapper implements RowMapper<CartItem> {

    @Override
    public CartItem mapRow(ResultSet rs, int rowNum) throws SQLException {

        CartItem cartItem = new CartItem();

        cartItem.setCartItemId(rs.getLong("cart_item_id"));
        cartItem.setCartItemGuid(rs.getString("cart_item_guid"));
        cartItem.setCartId(rs.getLong("cart_id"));
        cartItem.setFoodItemId(rs.getLong("food_item_id"));
        cartItem.setQuantity(rs.getInt("quantity"));
        cartItem.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());

        long createdBy = rs.getLong("created_by");
        if (rs.wasNull()) {
            cartItem.setCreatedBy(null);
        } else {
            cartItem.setCreatedBy(createdBy);
        }

        Timestamp updatedTimestamp = rs.getTimestamp("updated_on");

        if (updatedTimestamp != null) {
            cartItem.setUpdatedOn(updatedTimestamp.toLocalDateTime());
        }

        long updatedBy = rs.getLong("updated_by");
        if (rs.wasNull()) {
            cartItem.setUpdatedBy(null);
        } else {
            cartItem.setUpdatedBy(updatedBy);
        }

        return cartItem;
    }
}