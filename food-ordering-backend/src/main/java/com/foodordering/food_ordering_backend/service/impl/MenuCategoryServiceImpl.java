package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.dtos.request.CreateMenuCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateMenuCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.response.MenuCategoryResponse;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.Menu;
import com.foodordering.food_ordering_backend.model.MenuCategory;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.repo.MenuCategoryStore;
import com.foodordering.food_ordering_backend.repo.MenuStore;
import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.MenuCategoryService;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MenuCategoryServiceImpl implements MenuCategoryService {

    private final MenuCategoryStore menuCategoryStore;
    private final MenuStore menuStore;
    private final RestaurantStore restaurantStore;
    private final UserStore userStore;

    public MenuCategoryServiceImpl(MenuCategoryStore menuCategoryStore, MenuStore menuStore,RestaurantStore restaurantStore, UserStore userStore) {
        this.menuCategoryStore = menuCategoryStore;
        this.menuStore = menuStore;
        this.restaurantStore = restaurantStore;
        this.userStore = userStore;
    }

    @Override
    public MenuCategoryResponse createMenuCategory(CreateMenuCategoryRequest request, AuthenticatedUser authenticatedUser) {

        verifyRestaurantOwner(authenticatedUser);

        Menu menu = menuStore.getMenuByMenuGuid(request.getMenuGuid());

        if (menu == null) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND");
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND");
        }

        verifyRestaurantOwnership(restaurant, authenticatedUser);

        if (menuCategoryStore.menuCategoryExistsByName(menu.getMenuId(), request.getName())) {
            throw new BadRequestException(
                    "Category with this name already exists",
                    "MENU_CATEGORY_ALREADY_EXISTS");
        }

        MenuCategory category = new MenuCategory();

        category.setMenuCategoryGuid(UUID.randomUUID().toString().replace("-", ""));
        category.setMenuId(menu.getMenuId());
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setDisplayOrder(request.getDisplayOrder());
        category.setCreatedBy(authenticatedUser.getUserId());
        category.setUpdatedBy(authenticatedUser.getUserId());

        Long categoryId = menuCategoryStore.createMenuCategory(category);

        category.setMenuCategoryId(categoryId);
        category.setIsActive(true);

        return mapToResponse(category, menu);
    }

    @Override
    public MenuCategoryResponse getByMenuCategoryGuid(String menuCategoryGuid,AuthenticatedUser authenticatedUser) {

        verifyMenuCategoryViewAccess(authenticatedUser);

        MenuCategory category = menuCategoryStore.getMenuCategoryByGuid(menuCategoryGuid);

        if (category == null) {
            throw new ResourceNotFoundException(
                    "Menu category not found",
                    "MENU_CATEGORY_NOT_FOUND");
        }

        Menu menu = menuStore.getMenuByMenuId(category.getMenuId());

        if (menu == null) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND");
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND");
        }

        if (!canViewCategory(category,menu,restaurant,authenticatedUser)) {
            throw new ResourceNotFoundException(
                    "Menu category not found",
                    "MENU_CATEGORY_NOT_FOUND");
        }

        return mapToResponse(category, menu);
    }

    @Override
    public List<MenuCategoryResponse> getMenuCategoriesByMenuGuid(String menuGuid,AuthenticatedUser authenticatedUser) {

        verifyMenuCategoryViewAccess(authenticatedUser);

        Menu menu = menuStore.getMenuByMenuGuid(menuGuid);

        if (menu == null) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND");
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND");
        }

        if (!canViewMenu(menu,restaurant,authenticatedUser)) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND");
        }

        List<MenuCategory> categories = menuCategoryStore.getByMenuId(menu.getMenuId());

        List<MenuCategoryResponse> responses = new ArrayList<>();

        for (MenuCategory category : categories) {
            if (canViewCategory(category,menu,restaurant,authenticatedUser)) {
                responses.add(mapToResponse(category, menu));
            }
        }

        return responses;
    }

    @Override
    public List<MenuCategoryResponse> getAllMenuCategories(AuthenticatedUser authenticatedUser) {

        verifyMenuCategoryViewAccess(authenticatedUser);

        List<MenuCategory> categories = menuCategoryStore.getAllMenuCategories();

        List<MenuCategoryResponse> responses = new ArrayList<>();

        for (MenuCategory category : categories) {
            Menu menu = menuStore.getMenuByMenuId(category.getMenuId());

            if (menu == null) {
                continue;
            }

            Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

            if (restaurant == null) {
                continue;
            }

            if (canViewCategory(category,menu,restaurant,authenticatedUser)) {
                responses.add(mapToResponse(category, menu));
            }
        }
        return responses;
    }

    @Override
    public MenuCategoryResponse updateMenuCategory(String menuCategoryGuid,UpdateMenuCategoryRequest request,AuthenticatedUser authenticatedUser) {

        verifyRestaurantOwner(authenticatedUser);

        MenuCategory existingCategory = menuCategoryStore.getMenuCategoryByGuid(menuCategoryGuid);

        if (existingCategory == null) {
            throw new ResourceNotFoundException(
                    "Menu category not found",
                    "MENU_CATEGORY_NOT_FOUND");
        }

        Menu menu = menuStore.getMenuByMenuId(existingCategory.getMenuId());

        if (menu == null) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND");
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND");
        }

        verifyRestaurantOwnership(restaurant,authenticatedUser);

        if (!existingCategory.getName().equalsIgnoreCase(request.getName())) {
            if (menuCategoryStore.menuCategoryExistsByName(menu.getMenuId(), request.getName())) {
                throw new BadRequestException(
                        "Category with this name already exists",
                        "MENU_CATEGORY_ALREADY_EXISTS");
            }
        }

        existingCategory.setName(request.getName());
        existingCategory.setDescription(request.getDescription());
        existingCategory.setDisplayOrder(request.getDisplayOrder());
        existingCategory.setUpdatedBy(authenticatedUser.getUserId());

        menuCategoryStore.updateMenuCategory(existingCategory);

        MenuCategory updatedCategory = menuCategoryStore.getMenuCategoryByGuid(menuCategoryGuid);

        return mapToResponse(updatedCategory,menu);
    }

    @Override
    public void updateMenuCategoryStatus(String menuCategoryGuid,Boolean isActive,AuthenticatedUser authenticatedUser) {

        verifyRestaurantOwner(authenticatedUser);

        MenuCategory category = menuCategoryStore.getMenuCategoryByGuid(menuCategoryGuid);

        if (category == null) {
            throw new ResourceNotFoundException(
                    "Menu category not found",
                    "MENU_CATEGORY_NOT_FOUND");
        }

        Menu menu = menuStore.getMenuByMenuId(category.getMenuId());

        if (menu == null) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND");
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND");
        }

        verifyRestaurantOwnership(restaurant,authenticatedUser);

        menuCategoryStore.updateMenuCategoryStatus(menuCategoryGuid,isActive,authenticatedUser.getUserId());
    }

    private void verifyRestaurantOwner(AuthenticatedUser authenticatedUser) {

        Long restaurantOwnerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");

        if (restaurantOwnerRoleId == null || !restaurantOwnerRoleId.equals(authenticatedUser.getRoleId())) {
            throw new ForbiddenException(
                    "Only restaurant owners can manage menu categories",
                    "RESTAURANT_OWNER_REQUIRED");
        }
    }

    private void verifyRestaurantOwnership(Restaurant restaurant,AuthenticatedUser authenticatedUser) {

        if (!restaurant.getOwnerUserId().equals(authenticatedUser.getUserId())) {
            throw new ForbiddenException(
                    "You can only manage categories for your own restaurant",
                    "RESTAURANT_ACCESS_DENIED");
        }
    }

    private void verifyMenuCategoryViewAccess(AuthenticatedUser authenticatedUser) {
        // Public browsing: anyone can browse menu categories
    }

    private boolean canViewCategory(MenuCategory category, Menu menu, Restaurant restaurant, AuthenticatedUser authenticatedUser) {

        if (authenticatedUser != null) {
            Long restaurantOwnerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");
            Long adminRoleId = userStore.getUserRoleIdByName("ADMIN");

            boolean isAdmin = adminRoleId != null && adminRoleId.equals(authenticatedUser.getRoleId());
            if (isAdmin) {
                return true;
            }

            boolean isRestaurantOwner = restaurantOwnerRoleId != null
                    && restaurantOwnerRoleId.equals(authenticatedUser.getRoleId());

            if (isRestaurantOwner && restaurant.getOwnerUserId().equals(authenticatedUser.getUserId())) {
                return true;
            }
        }

        return restaurant.getIsActive() && menu.getIsActive() && category.getIsActive();
    }

    private boolean canViewMenu(Menu menu, Restaurant restaurant, AuthenticatedUser authenticatedUser) {

        if (authenticatedUser != null) {
            Long restaurantOwnerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");
            Long adminRoleId = userStore.getUserRoleIdByName("ADMIN");

            boolean isAdmin = adminRoleId != null && adminRoleId.equals(authenticatedUser.getRoleId());
            if (isAdmin) {
                return true;
            }

            boolean isRestaurantOwner = restaurantOwnerRoleId != null
                    && restaurantOwnerRoleId.equals(authenticatedUser.getRoleId());

            if (isRestaurantOwner && restaurant.getOwnerUserId().equals(authenticatedUser.getUserId())) {
                return true;
            }
        }

        return restaurant.getIsActive() && menu.getIsActive();
    }

    private MenuCategoryResponse mapToResponse(MenuCategory category,Menu menu) {

        MenuCategoryResponse response = new MenuCategoryResponse();

        response.setMenuCategoryGuid(category.getMenuCategoryGuid());
        response.setMenuGuid(menu.getMenuGuid());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setDisplayOrder(category.getDisplayOrder());
        response.setIsActive(category.getIsActive());

        return response;
    }

}
