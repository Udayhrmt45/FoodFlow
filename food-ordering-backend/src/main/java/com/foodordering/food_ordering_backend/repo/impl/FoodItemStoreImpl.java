package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.FoodItem;
import com.foodordering.food_ordering_backend.repo.FoodItemStore;
import com.foodordering.food_ordering_backend.repo.mapper.FoodItemRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FoodItemStoreImpl implements FoodItemStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public FoodItemStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createFoodItem(FoodItem foodItem) {

        String procedure = """
                CALL sp_food_items_create(
                    :p_food_item_guid,
                    :p_menu_category_id,
                    :p_name,
                    :p_description,
                    :p_image_url,
                    :p_price,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_food_item_guid", foodItem.getFoodItemGuid());
        parameters.addValue("p_menu_category_id", foodItem.getMenuCategoryId());
        parameters.addValue("p_name", foodItem.getName());
        parameters.addValue("p_description", foodItem.getDescription());
        parameters.addValue("p_image_url", foodItem.getImageUrl());
        parameters.addValue("p_price", foodItem.getPrice());
        parameters.addValue("p_created_by", foodItem.getCreatedBy());
        parameters.addValue("p_updated_by", foodItem.getUpdatedBy());

        return jdbcTemplate.queryForObject(
                procedure,
                parameters,
                (rs, rowNum) -> rs.getLong("food_item_id"));
    }

    @Override
    public FoodItem getFoodItemByGuid(String foodItemGuid) {

        String procedure = """
                CALL sp_food_items_get_by_guid(
                    :p_food_item_guid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_food_item_guid", foodItemGuid);

        List<FoodItem> foodItems = jdbcTemplate.query(procedure, parameters, new FoodItemRowMapper());

        if (foodItems.isEmpty()) {
            return null;
        }

        return foodItems.get(0);
    }

    @Override
    public FoodItem getFoodItemById(Long foodItemId) {

        String procedure = """
                CALL sp_food_items_get_by_id(
                    :p_food_item_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_food_item_id", foodItemId);

        List<FoodItem> foodItems = jdbcTemplate.query(procedure, parameters, new FoodItemRowMapper());

        if (foodItems.isEmpty()) {
            return null;
        }

        return foodItems.get(0);
    }

    @Override
    public List<FoodItem> getFoodItemsByCategoryId(Long menuCategoryId) {

        String procedure = """
                CALL sp_food_items_get_by_category_id(
                    :p_menu_category_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_category_id", menuCategoryId);

        return jdbcTemplate.query(procedure, parameters, new FoodItemRowMapper());
    }

    @Override
    public List<FoodItem> getAllFoodItems() {

        String procedure = """
                CALL sp_food_items_get_all()
                """;

        return jdbcTemplate.query(procedure, new MapSqlParameterSource(), new FoodItemRowMapper());
    }

    @Override
    public boolean foodItemExistsByName(Long menuCategoryId, String name) {

        String procedure = """
                CALL sp_food_items_exists_by_name(
                    :p_menu_category_id,
                    :p_name
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_category_id", menuCategoryId);

        parameters.addValue("p_name", name);

        List<Long> ids = jdbcTemplate.query(
                procedure,
                parameters,
                (rs, rowNum) -> rs.getLong("food_item_id"));

        return !ids.isEmpty();
    }

    @Override
    public void updateFoodItem(FoodItem foodItem) {

        String procedure = """
                CALL sp_food_items_update(
                    :p_food_item_guid,
                    :p_name,
                    :p_description,
                    :p_image_url,
                    :p_price,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_food_item_guid", foodItem.getFoodItemGuid());
        parameters.addValue("p_name", foodItem.getName());
        parameters.addValue("p_description", foodItem.getDescription());
        parameters.addValue("p_image_url", foodItem.getImageUrl());
        parameters.addValue("p_price", foodItem.getPrice());
        parameters.addValue("p_updated_by", foodItem.getUpdatedBy());

        jdbcTemplate.update(procedure, parameters);
    }

    @Override
    public void updateFoodItemStatus(String foodItemGuid, Boolean isActive, Long updatedBy) {

        String procedure = """
                CALL sp_food_items_update_status(
                    :p_food_item_guid,
                    :p_is_active,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_food_item_guid", foodItemGuid);
        parameters.addValue("p_is_active", isActive);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }
}
