package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.CreateMenuRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateMenuRequest;
import com.foodordering.food_ordering_backend.dtos.response.MenuResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

import java.util.List;

public interface MenuService {

    MenuResponse createMenu(CreateMenuRequest request,AuthenticatedUser authenticatedUser);

    MenuResponse getMenuByGuid(String menuGuid,AuthenticatedUser authenticatedUser);

    MenuResponse getByRestaurantGuid(String restaurantGuid,AuthenticatedUser authenticatedUser);

    List<MenuResponse> getAllMenus(AuthenticatedUser authenticatedUser);

    MenuResponse updateMenu(String menuGuid,UpdateMenuRequest request,AuthenticatedUser authenticatedUser);

    void updateStatus(String menuGuid,Boolean isActive,AuthenticatedUser authenticatedUser);
}
