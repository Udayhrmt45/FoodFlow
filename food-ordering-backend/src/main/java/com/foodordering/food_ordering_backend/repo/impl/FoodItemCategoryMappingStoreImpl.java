package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.repo.FoodItemCategoryMappingStore;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class FoodItemCategoryMappingStoreImpl implements FoodItemCategoryMappingStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public FoodItemCategoryMappingStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void createMapping(Long foodItemId, Long foodCategoryId, Long createdBy) {

        String sql = """
                CALL sp_food_item_category_mapping_create(
                    :p_food_item_id,
                    :p_food_category_id,
                    :p_created_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_food_item_id", foodItemId);
        parameters.addValue("p_food_category_id", foodCategoryId);
        parameters.addValue("p_created_by", createdBy);

        jdbcTemplate.update(sql, parameters);
    }

    @Override
    public void deleteMappingsByFoodItemId(Long foodItemId, Long updatedBy) {

        String sql = """
                CALL sp_food_item_category_mapping_delete_by_food_item_id(
                    :p_food_item_id,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_food_item_id", foodItemId);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(sql, parameters);
    }
}