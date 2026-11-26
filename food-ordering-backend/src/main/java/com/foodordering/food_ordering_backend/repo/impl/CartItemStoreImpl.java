package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.CartItem;
import com.foodordering.food_ordering_backend.repo.CartItemStore;
import com.foodordering.food_ordering_backend.repo.mapper.CartItemRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CartItemStoreImpl implements CartItemStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CartItemStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createCartItem(CartItem cartItem) {

        String procedure = """
                CALL sp_cart_items_create(
                    :p_cart_item_guid,
                    :p_cart_id,
                    :p_food_item_id,
                    :p_quantity,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_cart_item_guid", cartItem.getCartItemGuid());
        parameters.addValue("p_cart_id", cartItem.getCartId());
        parameters.addValue("p_food_item_id", cartItem.getFoodItemId());
        parameters.addValue("p_quantity", cartItem.getQuantity());
        parameters.addValue("p_created_by", cartItem.getCreatedBy());
        parameters.addValue("p_updated_by", cartItem.getUpdatedBy());

        List<Long> cartItemIds = jdbcTemplate.query(
                procedure,
                parameters,
                (rs, rowNum) -> rs.getLong("cart_item_id"));

        return cartItemIds.get(0);
    }

    @Override
    public List<CartItem> getCartItemsByCartId(Long cartId) {

        String procedure = """
                CALL sp_cart_items_get_by_cart_id(
                    :p_cart_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_cart_id", cartId);

        return jdbcTemplate.query(procedure, parameters, new CartItemRowMapper());
    }

    @Override
    public CartItem getCartItemByGuid(String cartItemGuid) {

        String procedure = """
                CALL sp_cart_items_get_by_guid(
                    :p_cart_item_guid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_cart_item_guid", cartItemGuid);

        List<CartItem> cartItems = jdbcTemplate.query(
                procedure,
                parameters,
                new CartItemRowMapper());

        if (cartItems.isEmpty()) {
            return null;
        }

        return cartItems.get(0);
    }

    @Override
    public void updateCartItemQuantity(String cartItemGuid, Integer quantity, Long updatedBy) {

        String procedure = """
                CALL sp_cart_items_update_quantity(
                    :p_cart_item_guid,
                    :p_quantity,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_cart_item_guid", cartItemGuid);
        parameters.addValue("p_quantity", quantity);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }

    @Override
    public void deleteCartItem(String cartItemGuid) {

        String procedure = """
                CALL sp_cart_items_delete(
                    :p_cart_item_guid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_cart_item_guid", cartItemGuid);

        jdbcTemplate.update(procedure, parameters);
    }

    @Override
    public void deleteCartItemsByCartId(Long cartId) {

        String procedure = """
                CALL sp_cart_items_delete_by_cart_id(
                    :p_cart_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_cart_id", cartId);

        jdbcTemplate.update(procedure, parameters);
    }
}
