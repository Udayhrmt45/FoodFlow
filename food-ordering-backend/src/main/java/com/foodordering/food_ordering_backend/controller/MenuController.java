package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.request.CreateMenuRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateMenuRequest;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.dtos.response.MenuResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.MenuService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menus")
public class MenuController {

        private final MenuService menuService;

        public MenuController(MenuService menuService) {
                this.menuService = menuService;
        }

        @PostMapping
        public ResponseEntity<ApiResponse<MenuResponse>> create(
                        @Valid @RequestBody CreateMenuRequest request,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                MenuResponse menuResponse = menuService.createMenu(
                                request,
                                authenticatedUser);

                ApiResponse<MenuResponse> response = new ApiResponse<>(
                                true,
                                "Menu created successfully",
                                menuResponse);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @GetMapping("/{menuGuid}")
        public ResponseEntity<ApiResponse<MenuResponse>> getMenuByMenuGuid(
                        @PathVariable String menuGuid,
                        @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

                MenuResponse menuResponse = menuService.getMenuByGuid(
                                menuGuid,
                                authenticatedUser);

                ApiResponse<MenuResponse> response = new ApiResponse<>(
                                true,
                                "Menu retrieved successfully",
                                menuResponse);

                return ResponseEntity.ok(response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @GetMapping("/restaurant/{restaurantGuid}")
        public ResponseEntity<ApiResponse<MenuResponse>> getByRestaurantGuid(
                        @PathVariable String restaurantGuid,
                        @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

                MenuResponse menuResponse = menuService.getByRestaurantGuid(
                                restaurantGuid,
                                authenticatedUser);

                ApiResponse<MenuResponse> response = new ApiResponse<>(
                                true,
                                "Menu retrieved successfully",
                                menuResponse);

                return ResponseEntity.ok(response);
        }

        @io.swagger.v3.oas.annotations.Operation(security = {})
        @GetMapping
        public ResponseEntity<ApiResponse<List<MenuResponse>>> getAll(
                        @RequestAttribute(value = "authenticatedUser", required = false) AuthenticatedUser authenticatedUser) {

                List<MenuResponse> menus = menuService.getAllMenus(
                                authenticatedUser);

                ApiResponse<List<MenuResponse>> response = new ApiResponse<>(
                                true,
                                "Menus retrieved successfully",
                                menus);

                return ResponseEntity.ok(response);
        }

        @PutMapping("/{menuGuid}")
        public ResponseEntity<ApiResponse<MenuResponse>> update(
                        @PathVariable String menuGuid,
                        @Valid @RequestBody UpdateMenuRequest request,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                MenuResponse menuResponse = menuService.updateMenu(
                                menuGuid,
                                request,
                                authenticatedUser);

                ApiResponse<MenuResponse> response = new ApiResponse<>(
                                true,
                                "Menu updated successfully",
                                menuResponse);

                return ResponseEntity.ok(response);
        }

        @PatchMapping("/{menuGuid}/status")
        public ResponseEntity<ApiResponse<Void>> updateStatus(
                        @PathVariable String menuGuid,
                        @RequestParam Boolean isActive,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                menuService.updateStatus(
                                menuGuid,
                                isActive,
                                authenticatedUser);

                ApiResponse<Void> response = new ApiResponse<>(
                                true,
                                "Menu status updated successfully",
                                null);

                return ResponseEntity.ok(response);
        }
}
