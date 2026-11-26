package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.MenuCategory;
import java.util.List;

public interface MenuCategoryStore {

    Long createMenuCategory(MenuCategory menuCategory);

    MenuCategory getMenuCategoryByGuid(String menuCategoryGuid);

    MenuCategory getMenuCategoryById(Long menuCategoryId);

    List<MenuCategory> getByMenuId(Long menuId);

    List<MenuCategory> getAllMenuCategories();

    boolean menuCategoryExistsByName(Long menuId, String name);

    void updateMenuCategory(MenuCategory menuCategory);

    void updateMenuCategoryStatus(String menuCategoryGuid,Boolean isActive,Long updatedBy);
}
