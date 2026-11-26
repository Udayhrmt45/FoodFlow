package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.Cart;
import com.foodordering.food_ordering_backend.repo.CartStore;
import com.foodordering.food_ordering_backend.repo.mapper.CartRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CartStoreImpl implements CartStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CartStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createCart(Cart cart) {

        String procedure = """
                CALL sp_carts_create(
                    :p_cart_guid,
                    :p_user_id,
                    :p_restaurant_id,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_cart_guid", cart.getCartGuid());
        parameters.addValue("p_user_id", cart.getUserId());
        parameters.addValue("p_restaurant_id", cart.getRestaurantId());
        parameters.addValue("p_created_by", cart.getCreatedBy());
        parameters.addValue("p_updated_by", cart.getUpdatedBy());

        List<Long> cartIds = jdbcTemplate.query(
                procedure,
                parameters,
                (rs, rowNum) -> rs.getLong("cart_id"));

        return cartIds.get(0);
    }

    @Override
    public Cart getCartByUserId(Long userId) {

        String procedure = """
                CALL sp_carts_get_by_user_id(
                    :p_user_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_user_id", userId);

        List<Cart> carts = jdbcTemplate.query(
                procedure,
                parameters,
                new CartRowMapper());

        if (carts.isEmpty()) {
            return null;
        }

        return carts.get(0);
    }

    @Override
    public Cart getCartById(Long cartId) {

        String procedure = """
                CALL sp_carts_get_by_id(
                    :p_cart_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_cart_id", cartId);

        List<Cart> carts = jdbcTemplate.query(procedure, parameters, new CartRowMapper());

        if (carts.isEmpty()) {
            return null;
        }

        return carts.get(0);
    }

    @Override
    public void updateCartRestaurant(Long cartId, Long restaurantId, Long updatedBy) {

        String procedure = """
                CALL sp_carts_update_restaurant(
                    :p_cart_id,
                    :p_restaurant_id,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_cart_id", cartId);
        parameters.addValue("p_restaurant_id", restaurantId);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }
}
