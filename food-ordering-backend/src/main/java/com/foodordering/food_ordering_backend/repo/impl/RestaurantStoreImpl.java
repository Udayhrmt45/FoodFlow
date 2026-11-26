package com.foodordering.food_ordering_backend.repo.impl;

import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.repo.mapper.RestaurantRowMapper;

@Repository
public class RestaurantStoreImpl implements RestaurantStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public RestaurantStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createRestaurant(Restaurant restaurant) {
        String procedure = """
                CALL sp_restaurants_create(
                    :p_owner_user_id,
                    :p_restaurant_guid,
                    :p_name,
                    :p_description,
                    :p_image_url,
                    :p_phone,
                    :p_email,
                    :p_address_line_1,
                    :p_address_line_2,
                    :p_city,
                    :p_state,
                    :p_pin_code,
                    :p_opening_time,
                    :p_closing_time,
                    :p_is_active,
                    :p_is_deleted,
                    :p_created_by,
                    :p_updated_by
                    )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_owner_user_id", restaurant.getOwnerUserId());
        parameters.addValue("p_restaurant_guid", restaurant.getRestaurantGuid());
        parameters.addValue("p_name", restaurant.getName());
        parameters.addValue("p_description", restaurant.getDescription());
        parameters.addValue("p_image_url", restaurant.getImageUrl());
        parameters.addValue("p_phone", restaurant.getPhone());
        parameters.addValue("p_email", restaurant.getEmail());
        parameters.addValue("p_address_line_1", restaurant.getAddressLine1());
        parameters.addValue("p_address_line_2", restaurant.getAddressLine2());
        parameters.addValue("p_city", restaurant.getCity());
        parameters.addValue("p_state", restaurant.getState());
        parameters.addValue("p_pin_code", restaurant.getPinCode());
        parameters.addValue("p_opening_time", restaurant.getOpeningTime());
        parameters.addValue("p_closing_time", restaurant.getClosingTime());
        parameters.addValue("p_is_active", restaurant.getIsActive());
        parameters.addValue("p_is_deleted", restaurant.getIsDeleted());
        parameters.addValue("p_created_by", restaurant.getCreatedBy());
        parameters.addValue("p_updated_by", restaurant.getUpdatedBy());

        return jdbcTemplate.queryForObject(procedure, parameters, Long.class);
    }

    @Override
    public Restaurant getRestaurantByGuid(String restaurantGuid) {
        String procedure = """
                CALL sp_restaurants_get_by_guid(
                    :p_restaurant_guid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_restaurant_guid", restaurantGuid);

        List<Restaurant> restaurants = jdbcTemplate.query(procedure, parameters, new RestaurantRowMapper());

        if (restaurants.isEmpty()) {
            return null;
        }

        return restaurants.get(0);
    }

    @Override
    public Restaurant getRestaurantByOwnerUserId(Long ownerUserId) {

        String procedure = """
                CALL sp_restaurants_get_by_owner_user_id(
                    :p_owner_user_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_owner_user_id", ownerUserId);

        List<Restaurant> restaurants = jdbcTemplate.query(procedure, parameters, new RestaurantRowMapper());

        if (restaurants.isEmpty()) {
            return null;
        }

        return restaurants.get(0);
    }

    @Override
    public List<Restaurant> getAllRestaurants() {
        String procedure = """
                CALL sp_restaurants_get_all()
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        List<Restaurant> restaurants = jdbcTemplate.query(procedure, parameters, new RestaurantRowMapper());
        return restaurants;
    }

    @Override
    public List<Restaurant> getFilteredRestaurants(String city, String foodCategoryGuid, String search) {
        String procedure = """
                CALL sp_restaurants_get_filtered(
                    :p_city,
                    :p_food_category_guid,
                    :p_search
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_city", city);
        parameters.addValue("p_food_category_guid", foodCategoryGuid);
        parameters.addValue("p_search", search);

        return jdbcTemplate.query(procedure, parameters, new RestaurantRowMapper());
    }

    @Override
    public List<Restaurant> getByCity(String city) {
        String procedure = """
                CALL sp_restaurants_get_by_city(
                    :p_city
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_city", city);

        return jdbcTemplate.query(procedure, parameters, new RestaurantRowMapper());
    }

    @Override
    public void updateRestaurant(Restaurant restaurant) {
        String procedure = """
                CALL sp_restaurants_update(
                    :p_restaurant_guid,
                    :p_name,
                    :p_description,
                    :p_image_url,
                    :p_phone,
                    :p_email,
                    :p_address_line_1,
                    :p_address_line_2,
                    :p_city,
                    :p_state,
                    :p_pin_code,
                    :p_opening_time,
                    :p_closing_time,
                    :p_updated_by
                    )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_restaurant_guid", restaurant.getRestaurantGuid());
        parameters.addValue("p_name", restaurant.getName());
        parameters.addValue("p_description", restaurant.getDescription());
        parameters.addValue("p_image_url", restaurant.getImageUrl());
        parameters.addValue("p_phone", restaurant.getPhone());
        parameters.addValue("p_email", restaurant.getEmail());
        parameters.addValue("p_address_line_1", restaurant.getAddressLine1());
        parameters.addValue("p_address_line_2", restaurant.getAddressLine2());
        parameters.addValue("p_city", restaurant.getCity());
        parameters.addValue("p_state", restaurant.getState());
        parameters.addValue("p_pin_code", restaurant.getPinCode());
        parameters.addValue("p_opening_time", restaurant.getOpeningTime());
        parameters.addValue("p_closing_time", restaurant.getClosingTime());
        parameters.addValue("p_updated_by", restaurant.getUpdatedBy());

        jdbcTemplate.update(procedure, parameters);
    }

    @Override
    public void updateRestaurantStatus(String restaurantGuid, Boolean isActive, Long updatedBy) {
        String procedure = """
                CALL sp_restaurants_update_status(
                    :p_restaurant_guid,
                    :p_is_active,
                    :p_updated_by
                    )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_restaurant_guid", restaurantGuid);
        parameters.addValue("p_is_active", isActive);
        parameters.addValue("p_updated_by", updatedBy);
        jdbcTemplate.update(procedure, parameters);
    }

    @Override
    public boolean restaurantExistsByOwnerUserId(Long ownerUserId) {

        String procedure = """
                    CALL sp_restaurants_exists_by_owner_user_id(:p_owner_user_id)
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_owner_user_id", ownerUserId);

        List<Long> restaurantIds = jdbcTemplate.query(
                procedure, parameters,
                (rs, rowNum) -> rs.getLong("restaurant_id"));

        return !restaurantIds.isEmpty();
    }

    @Override
    public Restaurant getRestaurantById(Long restaurantId) {

        String procedure = "CALL sp_restaurants_get_by_id(:p_restaurant_id)";

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_restaurant_id", restaurantId);

        List<Restaurant> restaurants = jdbcTemplate.query(procedure, parameters, new RestaurantRowMapper());

        if (restaurants.isEmpty()) {
            return null;
        }

        return restaurants.get(0);
    }

    @Override
    public List<Restaurant> getAllRestaurantsForAdmin() {

        String sql = """
                CALL sp_restaurants_get_all_admin()
                """;

        return jdbcTemplate.query(sql, new RestaurantRowMapper());
    }

    @Override
    public void approveRestaurant(Long restaurantId, Long updatedBy) {

        String sql = """
                CALL sp_restaurants_approve(
                    :p_restaurant_id,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_restaurant_id", restaurantId);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(sql, parameters);
    }
}
