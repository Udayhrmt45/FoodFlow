package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.MenuCategory;
import com.foodordering.food_ordering_backend.repo.MenuCategoryStore;
import com.foodordering.food_ordering_backend.repo.mapper.MenuCategoryRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MenuCategoryStoreImpl implements MenuCategoryStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public MenuCategoryStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createMenuCategory(MenuCategory menuCategory) {

        String procedure = """
                CALL sp_menu_categories_create(
                    :p_menu_category_guid,
                    :p_menu_id,
                    :p_name,
                    :p_description,
                    :p_display_order,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_category_guid", menuCategory.getMenuCategoryGuid());
        parameters.addValue("p_menu_id", menuCategory.getMenuId());
        parameters.addValue("p_name", menuCategory.getName());
        parameters.addValue("p_description", menuCategory.getDescription());
        parameters.addValue("p_display_order", menuCategory.getDisplayOrder());
        parameters.addValue("p_created_by", menuCategory.getCreatedBy());
        parameters.addValue("p_updated_by", menuCategory.getUpdatedBy());

        List<Long> ids = jdbcTemplate.query(
                procedure, parameters,
                (rs, rowNum) -> rs.getLong("menu_category_id"));

        return ids.get(0);
    }

    @Override
    public MenuCategory getMenuCategoryByGuid(String menuCategoryGuid) {

        String procedure = """
                CALL sp_menu_categories_get_by_guid(
                    :p_menu_category_guid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_category_guid", menuCategoryGuid);

        List<MenuCategory> categories = jdbcTemplate.query(procedure, parameters, new MenuCategoryRowMapper());

        if (categories.isEmpty()) {
            return null;
        }

        return categories.get(0);
    }

    @Override
    public List<MenuCategory> getByMenuId(Long menuId) {

        String procedure = """
                CALL sp_menu_categories_get_by_menu_id(
                    :p_menu_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_id", menuId);

        return jdbcTemplate.query(procedure, parameters, new MenuCategoryRowMapper());
    }

    @Override
    public List<MenuCategory> getAllMenuCategories() {

        String procedure = """
                CALL sp_menu_categories_get_all()
                """;

        return jdbcTemplate.query(procedure, new MapSqlParameterSource(), new MenuCategoryRowMapper());
    }

    @Override
    public boolean menuCategoryExistsByName(Long menuId, String name) {

        String procedure = """
                CALL sp_menu_categories_exists_by_name(
                    :p_menu_id,
                    :p_name
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_id", menuId);
        parameters.addValue("p_name", name);

        List<Long> ids = jdbcTemplate.query(
                procedure, parameters,
                (rs, rowNum) -> rs.getLong("menu_category_id"));

        return !ids.isEmpty();
    }

    @Override
    public MenuCategory getMenuCategoryById(Long menuCategoryId) {

        String procedure = """
                CALL sp_menu_categories_get_by_id(
                    :p_menu_category_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_category_id",menuCategoryId);

        List<MenuCategory> categories = jdbcTemplate.query(procedure,parameters,new MenuCategoryRowMapper());

        if (categories.isEmpty()) {
            return null;
        }

        return categories.get(0);
    }

    @Override
    public void updateMenuCategory(MenuCategory menuCategory) {

        String procedure = """
                CALL sp_menu_categories_update(
                    :p_menu_category_guid,
                    :p_name,
                    :p_description,
                    :p_display_order,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_category_guid", menuCategory.getMenuCategoryGuid());
        parameters.addValue("p_name", menuCategory.getName());
        parameters.addValue("p_description", menuCategory.getDescription());
        parameters.addValue("p_display_order", menuCategory.getDisplayOrder());
        parameters.addValue("p_updated_by", menuCategory.getUpdatedBy());

        jdbcTemplate.update(procedure, parameters);
    }

    @Override
    public void updateMenuCategoryStatus(String menuCategoryGuid, Boolean isActive, Long updatedBy) {

        String procedure = """
                CALL sp_menu_categories_update_status(
                    :p_menu_category_guid,
                    :p_is_active,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_category_guid", menuCategoryGuid);
        parameters.addValue("p_is_active", isActive);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }
}
