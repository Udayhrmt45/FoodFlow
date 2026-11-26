package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.Menu;
import com.foodordering.food_ordering_backend.repo.MenuStore;
import com.foodordering.food_ordering_backend.repo.mapper.MenuRowMapper;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MenuStoreImpl implements MenuStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public MenuStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createMenu(Menu menu) {

        String procedure = "CALL sp_menus_create(" +
                ":p_menu_guid, " +
                ":p_restaurant_id, " +
                ":p_name, " +
                ":p_description, " +
                ":p_created_by, " +
                ":p_updated_by)";

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_guid", menu.getMenuGuid());
        parameters.addValue("p_restaurant_id", menu.getRestaurantId());
        parameters.addValue("p_name", menu.getName());
        parameters.addValue("p_description", menu.getDescription());
        parameters.addValue("p_created_by", menu.getCreatedBy());
        parameters.addValue("p_updated_by", menu.getUpdatedBy());

        return jdbcTemplate.queryForObject(
                procedure, parameters,
                (rs, rowNum) -> rs.getLong("menu_id"));
    }

    @Override
    public Menu getMenuByMenuGuid(String menuGuid) {

        String procedure = "CALL sp_menus_get_by_guid(:p_menu_guid)";

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_guid", menuGuid);

        List<Menu> menus = jdbcTemplate.query(procedure, parameters, new MenuRowMapper());

        if (menus.isEmpty()) {
            return null;
        }

        return menus.get(0);
    }

    @Override
    public Menu getMenuByMenuId(Long menuId) {

        String procedure = """
                CALL sp_menus_get_by_id(
                    :p_menu_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_id",menuId);

        List<Menu> menus = jdbcTemplate.query(procedure,parameters,new MenuRowMapper());

        if (menus.isEmpty()) {
            return null;
        }

        return menus.get(0);
    }

    @Override
    public Menu getMenuByRestaurantId(Long restaurantId) {

        String procedure = """
                    CALL sp_menus_get_by_restaurant_id(:p_restaurant_id)
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_restaurant_id", restaurantId);

        List<Menu> menus = jdbcTemplate.query(procedure, parameters, new MenuRowMapper());

        if (menus.isEmpty()) {
            return null;
        }

        return menus.get(0);
    }

    @Override
    public List<Menu> getAllMenus() {

        String procedure = "CALL sp_menus_get_all()";

        return jdbcTemplate.query(procedure, new MapSqlParameterSource(), new MenuRowMapper());
    }

    @Override
    public boolean menuExistsByRestaurantId(
            Long restaurantId) {

        String procedure = """
                    CALL sp_menus_exists_by_restaurant_id(:p_restaurant_id)
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_restaurant_id", restaurantId);

        List<Long> menuIds = jdbcTemplate.query(procedure, parameters, (rs, rowNum) -> rs.getLong("menu_id"));

        return !menuIds.isEmpty();
    }

    @Override
    public void updateMenu(Menu menu) {

        String procedure = """
                    CALL sp_menus_update(:p_menu_guid, :p_name, :p_description, :p_updated_by)
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_guid", menu.getMenuGuid());
        parameters.addValue("p_name", menu.getName());
        parameters.addValue("p_description", menu.getDescription());
        parameters.addValue("p_updated_by", menu.getUpdatedBy());

        jdbcTemplate.update(procedure, parameters);
    }

    @Override
    public void updateMenuStatus(String menuGuid, Boolean isActive, Long updatedBy) {

        String procedure = """
                    CALL sp_menus_update_status(:p_menu_guid, :p_is_active, :p_updated_by)
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_menu_guid", menuGuid);
        parameters.addValue("p_is_active", isActive);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }
}
