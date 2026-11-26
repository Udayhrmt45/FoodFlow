package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.FoodCategory;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.repo.FoodCategoryStore;
import com.foodordering.food_ordering_backend.repo.mapper.FoodCategoryRowMapper;
import com.foodordering.food_ordering_backend.repo.mapper.RestaurantRowMapper;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FoodCategoryStoreImpl implements FoodCategoryStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public FoodCategoryStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<FoodCategory> getAllFoodCategories() {

        String sql = """
                CALL sp_food_categories_get_all()
                """;

        return jdbcTemplate.query(sql, new FoodCategoryRowMapper());
    }

    @Override
    public FoodCategory getFoodCategoryByGuid(String categoryGuid) {

        String sql = """
                CALL sp_food_categories_get_by_guid(:categoryGuid)
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource().addValue("categoryGuid", categoryGuid);

        List<FoodCategory> categories = jdbcTemplate.query(sql, parameters, new FoodCategoryRowMapper());

        if (categories.isEmpty()) {
            return null;
        }

        return categories.get(0);
    }

    @Override
    public List<Restaurant> getRestaurantsByFoodCategory(String categoryGuid) {

        String sql = """
                CALL sp_food_categories_get_restaurants(
                    :p_category_guid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_category_guid", categoryGuid);

        // return jdbcTemplate.query(sql, parameters, new RestaurantRowMapper());

        try {
            return jdbcTemplate.query(
                    sql,
                    parameters,
                    new RestaurantRowMapper());
        } catch (org.springframework.dao.DataAccessException exception) {

            Throwable cause = exception;

            while (cause.getCause() != null) {
                cause = cause.getCause();
            }

            System.err.println(
                    "Root cause: " + cause.getMessage());

            throw exception;
        }
    }

    @Override
    public FoodCategory createFoodCategory(FoodCategory foodCategory) {

        String sql = """
                CALL sp_food_categories_create(
                    :p_category_guid,
                    :p_name,
                    :p_description,
                    :p_image_url,
                    :p_display_order,
                    :p_created_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_category_guid", foodCategory.getCategoryGuid());
        parameters.addValue("p_name", foodCategory.getName());
        parameters.addValue("p_description", foodCategory.getDescription());
        parameters.addValue("p_image_url", foodCategory.getImageUrl());
        parameters.addValue("p_display_order", foodCategory.getDisplayOrder());
        parameters.addValue("p_created_by", foodCategory.getCreatedBy());

        List<FoodCategory> categories = jdbcTemplate.query(sql, parameters, new FoodCategoryRowMapper());

        if (categories.isEmpty()) {
            return null;
        }

        return categories.get(0);
    }

    @Override
    public List<FoodCategory> getAllAdminFoodCategories() {

        String sql = """
                CALL sp_food_categories_get_all_admin()
                """;

        return jdbcTemplate.query(sql, new FoodCategoryRowMapper());
    }

    @Override
    public FoodCategory getAdminFoodCategoryByGuid(String categoryGuid) {

        String sql = """
                CALL sp_food_categories_get_by_guid_admin(:p_category_guid)
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_category_guid", categoryGuid);

        List<FoodCategory> categories = jdbcTemplate.query(sql, parameters, new FoodCategoryRowMapper());

        if (categories.isEmpty()) {
            return null;
        }

        return categories.get(0);
    }

    @Override
    public void updateFoodCategory(FoodCategory foodCategory) {

        String sql = """
                CALL sp_food_categories_update(
                    :p_category_guid,
                    :p_name,
                    :p_description,
                    :p_image_url,
                    :p_display_order,
                    :p_is_active,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_category_guid", foodCategory.getCategoryGuid());
        parameters.addValue("p_name", foodCategory.getName());
        parameters.addValue("p_description", foodCategory.getDescription());
        parameters.addValue("p_image_url", foodCategory.getImageUrl());
        parameters.addValue("p_display_order", foodCategory.getDisplayOrder());
        parameters.addValue("p_is_active", foodCategory.getIsActive());
        parameters.addValue("p_updated_by", foodCategory.getUpdatedBy());

        jdbcTemplate.update(sql, parameters);
    }

    @Override
    public void deleteFoodCategory(String categoryGuid, Long updatedBy) {

        String sql = """
                CALL sp_food_categories_delete(
                    :p_category_guid,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_category_guid", categoryGuid);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(sql, parameters);
    }

    @Override
    public boolean foodCategoryExistsByName(String name) {

        String sql = """
                CALL sp_food_categories_exists_by_name(
                    :p_name
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_name", name);

        Long count = jdbcTemplate.queryForObject(sql, parameters, Long.class);

        return count != null && count > 0;
    }
}