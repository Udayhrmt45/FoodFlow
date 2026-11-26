package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.request.CreateMenuCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateMenuCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.response.MenuCategoryResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.MenuCategoryService;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-categories")
public class MenuCategoryController {

    private final MenuCategoryService menuCategoryService;

    public MenuCategoryController(MenuCategoryService menuCategoryService) {
        this.menuCategoryService = menuCategoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MenuCategoryResponse> create(@Valid @RequestBody CreateMenuCategoryRequest request,@RequestAttribute("authenticatedUser")AuthenticatedUser authenticatedUser) {

        MenuCategoryResponse response = menuCategoryService.createMenuCategory(request,authenticatedUser);

        return new ApiResponse<>(
                true,
                "Menu category created successfully",
                response
        );
    }

    @io.swagger.v3.oas.annotations.Operation(security = {})
    @GetMapping("/{menuCategoryGuid}")
    public ApiResponse<MenuCategoryResponse> getByMenuCategoryGuid(
            @PathVariable String menuCategoryGuid,
            @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

        MenuCategoryResponse response = menuCategoryService.getByMenuCategoryGuid(menuCategoryGuid, authenticatedUser);

        return new ApiResponse<>(
                true,
                "Menu category retrieved successfully",
                response
        );
    }

    @io.swagger.v3.oas.annotations.Operation(security = {})
    @GetMapping("/menu/{menuGuid}")
    public ApiResponse<List<MenuCategoryResponse>> getByMenuGuid(
            @PathVariable String menuGuid,
            @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

        List<MenuCategoryResponse> response = menuCategoryService.getMenuCategoriesByMenuGuid(menuGuid, authenticatedUser);

        return new ApiResponse<>(
                true,
                "Menu categories retrieved successfully",
                response
        );
    }

    @io.swagger.v3.oas.annotations.Operation(security = {})
    @GetMapping
    public ApiResponse<List<MenuCategoryResponse>> getAll(
            @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

        List<MenuCategoryResponse> response = menuCategoryService.getAllMenuCategories(authenticatedUser);

        return new ApiResponse<>(
                true,
                "Menu categories retrieved successfully",
                response
        );
    }

    @PutMapping("/{menuCategoryGuid}")
    public ApiResponse<MenuCategoryResponse> update(@PathVariable String menuCategoryGuid,@Valid @RequestBody UpdateMenuCategoryRequest request,@RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        MenuCategoryResponse response = menuCategoryService.updateMenuCategory(menuCategoryGuid,request,authenticatedUser);

        return new ApiResponse<>(
                true,
                "Menu category updated successfully",
                response
        );
    }

    @PatchMapping("/{menuCategoryGuid}/status")
    public ApiResponse<Void> updateStatus(@PathVariable String menuCategoryGuid,@RequestParam Boolean isActive,@RequestAttribute("authenticatedUser")AuthenticatedUser authenticatedUser) {

        menuCategoryService.updateMenuCategoryStatus(menuCategoryGuid,isActive,authenticatedUser);

        return new ApiResponse<>(
                true,
                "Menu category status updated successfully",
                null
        );
    }
}
