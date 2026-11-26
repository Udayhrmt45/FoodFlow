package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.Menu;
import java.util.List;

public interface MenuStore {
    Long createMenu(Menu menu);

    Menu getMenuByMenuGuid(String menuGuid);

    Menu getMenuByMenuId(Long menuId);

    Menu getMenuByRestaurantId(Long restaurantId);

    List<Menu> getAllMenus();

    boolean menuExistsByRestaurantId(Long restaurantId);

    void updateMenu(Menu menu);

    void updateMenuStatus(String menuGuid,Boolean isActive,Long updatedBy);
}
