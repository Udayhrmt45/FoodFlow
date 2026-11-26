package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.CreateMenuCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateMenuCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.response.MenuCategoryResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

import java.util.List;

public interface MenuCategoryService {

    MenuCategoryResponse createMenuCategory(CreateMenuCategoryRequest request,AuthenticatedUser authenticatedUser);

    MenuCategoryResponse getByMenuCategoryGuid(String menuCategoryGuid,AuthenticatedUser authenticatedUser);

    List<MenuCategoryResponse> getMenuCategoriesByMenuGuid(String menuGuid,AuthenticatedUser authenticatedUser);

    List<MenuCategoryResponse> getAllMenuCategories(AuthenticatedUser authenticatedUser);

    MenuCategoryResponse updateMenuCategory(String menuCategoryGuid,UpdateMenuCategoryRequest request,AuthenticatedUser authenticatedUser);

    void updateMenuCategoryStatus(String menuCategoryGuid,Boolean isActive,AuthenticatedUser authenticatedUser);
}
