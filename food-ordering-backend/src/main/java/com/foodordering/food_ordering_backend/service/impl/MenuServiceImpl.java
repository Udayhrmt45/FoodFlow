package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.dtos.request.CreateMenuRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateMenuRequest;
import com.foodordering.food_ordering_backend.dtos.response.MenuResponse;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.Menu;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.repo.MenuStore;
import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.MenuService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MenuServiceImpl implements MenuService {

    private final MenuStore menuStore;
    private final RestaurantStore restaurantStore;
    private final UserStore userStore;

    public MenuServiceImpl(MenuStore menuStore,RestaurantStore restaurantStore,UserStore userStore) {
        this.menuStore = menuStore;
        this.restaurantStore = restaurantStore;
        this.userStore = userStore;
    }

    @Override
    public MenuResponse createMenu(CreateMenuRequest request,AuthenticatedUser authenticatedUser) {

        verifyRestaurantOwner(authenticatedUser);

        Restaurant restaurant = restaurantStore.getRestaurantByGuid(request.getRestaurantGuid());

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND"
            );
        }

        verifyRestaurantOwnership(restaurant,authenticatedUser);

        if (menuStore.menuExistsByRestaurantId(restaurant.getRestaurantId())) {
            throw new BadRequestException(
                    "Restaurant already has a menu",
                    "MENU_ALREADY_EXISTS"
            );
        }

        String menuGuid =
                UUID.randomUUID()
                        .toString()
                        .replace("-", "");

        Menu menu = new Menu();

        menu.setMenuGuid(menuGuid);
        menu.setRestaurantId(restaurant.getRestaurantId());
        menu.setName(request.getName());
        menu.setDescription(request.getDescription());
        menu.setIsActive(true);
        menu.setIsDeleted(false);
        menu.setCreatedBy(authenticatedUser.getUserId());
        menu.setUpdatedBy(authenticatedUser.getUserId());

        Long menuId = menuStore.createMenu(menu);
        menu.setMenuId(menuId);
        return convertToResponse(menu,restaurant.getRestaurantGuid());
    }

    @Override
    public MenuResponse getMenuByGuid(String menuGuid,AuthenticatedUser authenticatedUser) {

        verifyMenuViewAccess(authenticatedUser);

        Menu menu = menuStore.getMenuByMenuGuid(menuGuid);

        if (menu == null) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND"
            );
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND"
            );
        }

        if (!canViewMenu(menu,restaurant,authenticatedUser)) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND"
            );
        }

        return convertToResponse(menu,restaurant.getRestaurantGuid());
    }

    @Override
    public MenuResponse getByRestaurantGuid(String restaurantGuid,AuthenticatedUser authenticatedUser) {

        verifyMenuViewAccess(authenticatedUser);

        Restaurant restaurant = restaurantStore.getRestaurantByGuid(restaurantGuid);

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND"
            );
        }

        Menu menu = menuStore.getMenuByRestaurantId(restaurant.getRestaurantId());

        if (menu == null) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND"
            );
        }

        if (!canViewMenu(menu,restaurant, authenticatedUser)) {

            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND"
            );
        }

        return convertToResponse(menu,restaurantGuid);
    }

    @Override
    public List<MenuResponse> getAllMenus(AuthenticatedUser authenticatedUser) {

        verifyMenuViewAccess(authenticatedUser);

        List<Menu> menus = menuStore.getAllMenus();

        List<MenuResponse> responses = new ArrayList<>();

        for (Menu menu : menus) {

            Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

            if (restaurant == null) {
                continue;
            }

            if (canViewMenu(menu,restaurant,authenticatedUser)) {
                responses.add(convertToResponse(menu,restaurant.getRestaurantGuid()));
            }
        }

        return responses;
    }

    @Override
    public MenuResponse updateMenu(String menuGuid,UpdateMenuRequest request,AuthenticatedUser authenticatedUser) {

        verifyRestaurantOwner(authenticatedUser);

        Menu existingMenu = menuStore.getMenuByMenuGuid(menuGuid);

        if (existingMenu == null) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND"
            );
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(existingMenu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND"
            );
        }

        verifyRestaurantOwnership(restaurant,authenticatedUser);

        Menu menu = new Menu();

        menu.setMenuGuid(menuGuid);
        menu.setName(request.getName());
        menu.setDescription(request.getDescription());
        menu.setUpdatedBy(authenticatedUser.getUserId());

        menuStore.updateMenu(menu);

        return getMenuByGuid(menuGuid,authenticatedUser
        );
    }

    @Override
    public void updateStatus(String menuGuid,Boolean isActive,AuthenticatedUser authenticatedUser) {

        verifyRestaurantOwner(authenticatedUser);

        Menu menu =
                menuStore.getMenuByMenuGuid(menuGuid);

        if (menu == null) {
            throw new ResourceNotFoundException(
                    "Menu not found",
                    "MENU_NOT_FOUND"
            );
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found",
                    "RESTAURANT_NOT_FOUND"
            );
        }

        verifyRestaurantOwnership(restaurant,authenticatedUser);

        menuStore.updateMenuStatus(menuGuid,isActive,authenticatedUser.getUserId());
    }

    private void verifyRestaurantOwner(
            AuthenticatedUser authenticatedUser) {

        Long restaurantOwnerRoleId =
                        userStore.getUserRoleIdByName(
                        "RESTAURANT_OWNER"
                );

        if (restaurantOwnerRoleId == null || !restaurantOwnerRoleId.equals(authenticatedUser.getRoleId())) {
            throw new ForbiddenException(
                    "Only restaurant owners can manage menus",
                    "RESTAURANT_OWNER_REQUIRED"
            );
        }
    }

    private void verifyRestaurantOwnership( Restaurant restaurant, AuthenticatedUser authenticatedUser) {

        if (!restaurant.getOwnerUserId()
                .equals(authenticatedUser.getUserId())) {

            throw new ForbiddenException(
                    "You can only manage your own restaurant menu",
                    "RESTAURANT_ACCESS_DENIED"
            );
        }
    }

    private void verifyMenuViewAccess(
            AuthenticatedUser authenticatedUser) {
        // Public browsing: anyone can browse menus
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

    private MenuResponse convertToResponse(Menu menu,String restaurantGuid) {

        MenuResponse response = new MenuResponse();

        response.setMenuGuid(menu.getMenuGuid());
        response.setRestaurantGuid(restaurantGuid);
        response.setName(menu.getName());
        response.setDescription(menu.getDescription());
        response.setIsActive(menu.getIsActive());

        return response;
    }
}
