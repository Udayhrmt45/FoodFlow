package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.dtos.request.CreateFoodItemRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateFoodItemRequest;
import com.foodordering.food_ordering_backend.dtos.response.FoodItemResponse;
import com.foodordering.food_ordering_backend.repo.FoodCategoryStore;
import com.foodordering.food_ordering_backend.repo.FoodItemCategoryMappingStore;
import com.foodordering.food_ordering_backend.repo.FoodItemStore;
import com.foodordering.food_ordering_backend.repo.MenuCategoryStore;
import com.foodordering.food_ordering_backend.repo.MenuStore;
import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.FoodItemService;
import com.foodordering.food_ordering_backend.model.FoodCategory;
import com.foodordering.food_ordering_backend.model.FoodItem;
import com.foodordering.food_ordering_backend.model.Menu;
import com.foodordering.food_ordering_backend.model.MenuCategory;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FoodItemServiceImpl implements FoodItemService {

    private final FoodItemStore foodItemStore;
    private final MenuCategoryStore menuCategoryStore;
    private final MenuStore menuStore;
    private final RestaurantStore restaurantStore;
    private final UserStore userStore;
    private final FoodItemCategoryMappingStore foodItemCategoryMappingStore;
    private final FoodCategoryStore foodCategoryStore;

    public FoodItemServiceImpl(FoodItemStore foodItemStore, MenuCategoryStore menuCategoryStore, MenuStore menuStore,
            RestaurantStore restaurantStore, UserStore userStore,
            FoodItemCategoryMappingStore foodItemCategoryMappingStore,
            FoodCategoryStore foodCategoryStore) {
        this.foodItemStore = foodItemStore;
        this.menuCategoryStore = menuCategoryStore;
        this.menuStore = menuStore;
        this.restaurantStore = restaurantStore;
        this.userStore = userStore;
        this.foodItemCategoryMappingStore = foodItemCategoryMappingStore;
        this.foodCategoryStore = foodCategoryStore;
    }

    @Override
    @Transactional
    public FoodItemResponse createFoodItem(CreateFoodItemRequest request, AuthenticatedUser authenticatedUser) {

        verifyRestaurantOwner(authenticatedUser);

        MenuCategory category = menuCategoryStore.getMenuCategoryByGuid(request.getMenuCategoryGuid());

        if (category == null) {
            throw new ResourceNotFoundException("Menu category not found", "MENU_CATEGORY_NOT_FOUND");
        }

        Menu menu = menuStore.getMenuByMenuId(category.getMenuId());

        if (menu == null) {
            throw new ResourceNotFoundException("Menu not found", "MENU_NOT_FOUND");
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        verifyRestaurantOwnership(restaurant, authenticatedUser);

        if (foodItemStore.foodItemExistsByName(category.getMenuCategoryId(), request.getName())) {

            throw new BadRequestException("Food item with this name already exists", "FOOD_ITEM_ALREADY_EXISTS");
        }

        // Validate and collect global food categories
        List<FoodCategory> foodCategories = new ArrayList<>();

        for (String foodCategoryGuid : request.getFoodCategoryGuids()) {

            FoodCategory foodCategory = foodCategoryStore.getFoodCategoryByGuid(foodCategoryGuid);

            if (foodCategory == null) {
                throw new ResourceNotFoundException("Food category not found", "FOOD_CATEGORY_NOT_FOUND");
            }

            if (!Boolean.TRUE.equals(foodCategory.getIsActive())) {

                throw new BadRequestException("Food category is inactive", "FOOD_CATEGORY_INACTIVE");
            }

            foodCategories.add(foodCategory);
        }

        // Create food item
        FoodItem foodItem = new FoodItem();

        foodItem.setFoodItemGuid(UUID.randomUUID().toString().replace("-", ""));
        foodItem.setMenuCategoryId(category.getMenuCategoryId());
        foodItem.setName(request.getName());
        foodItem.setDescription(request.getDescription());
        foodItem.setImageUrl(request.getImageUrl());
        foodItem.setPrice(request.getPrice());
        foodItem.setIsActive(true);
        foodItem.setIsDeleted(false);
        foodItem.setCreatedBy(authenticatedUser.getUserId());
        foodItem.setUpdatedBy(authenticatedUser.getUserId());

        Long foodItemId = foodItemStore.createFoodItem(foodItem);

        // Create global food category mappings
        for (FoodCategory foodCategory : foodCategories) {
            foodItemCategoryMappingStore.createMapping(foodItemId, foodCategory.getCategoryId(),
                    authenticatedUser.getUserId());
        }

        foodItem.setFoodItemId(foodItemId);

        return mapToResponse(foodItem, category);
    }

    @Override
    public FoodItemResponse getFoodItemByGuid(String foodItemGuid, AuthenticatedUser authenticatedUser) {

        verifyFoodItemViewAccess(authenticatedUser);

        FoodItem foodItem = foodItemStore.getFoodItemByGuid(foodItemGuid);

        if (foodItem == null) {
            throw new ResourceNotFoundException(
                    "Food item not found",
                    "FOOD_ITEM_NOT_FOUND");
        }

        MenuCategory category = menuCategoryStore.getMenuCategoryById(foodItem.getMenuCategoryId());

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

        if (!canViewFoodItem(foodItem, category, menu, restaurant, authenticatedUser)) {
            throw new ResourceNotFoundException(
                    "Food item not found",
                    "FOOD_ITEM_NOT_FOUND");
        }

        return mapToResponse(foodItem, category);
    }

    @Override
    public List<FoodItemResponse> getFoodItemsByCategoryGuid(String menuCategoryGuid,
            AuthenticatedUser authenticatedUser) {

        verifyFoodItemViewAccess(authenticatedUser);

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

        if (!canViewCategory(category, menu, restaurant, authenticatedUser)) {
            throw new ResourceNotFoundException(
                    "Menu category not found",
                    "MENU_CATEGORY_NOT_FOUND");
        }

        List<FoodItem> foodItems = foodItemStore.getFoodItemsByCategoryId(category.getMenuCategoryId());

        List<FoodItemResponse> responses = new ArrayList<>();

        for (FoodItem foodItem : foodItems) {
            if (canViewFoodItem(foodItem, category, menu, restaurant, authenticatedUser)) {
                responses.add(mapToResponse(foodItem, category));
            }
        }
        return responses;
    }

    @Override
    public List<FoodItemResponse> getAllFoodItems(AuthenticatedUser authenticatedUser) {

        verifyFoodItemViewAccess(authenticatedUser);

        List<FoodItem> foodItems = foodItemStore.getAllFoodItems();

        List<FoodItemResponse> responses = new ArrayList<>();

        for (FoodItem foodItem : foodItems) {
            MenuCategory category = menuCategoryStore.getMenuCategoryById(foodItem.getMenuCategoryId());

            if (category == null) {
                continue;
            }

            Menu menu = menuStore.getMenuByMenuId(category.getMenuId());

            if (menu == null) {
                continue;
            }

            Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

            if (restaurant == null) {
                continue;
            }

            if (canViewFoodItem(foodItem, category, menu, restaurant, authenticatedUser)) {
                responses.add(mapToResponse(foodItem, category));
            }
        }

        return responses;
    }

    @Override
    @Transactional
    public FoodItemResponse updateFoodItem(String foodItemGuid, UpdateFoodItemRequest request,
            AuthenticatedUser authenticatedUser) {

        verifyRestaurantOwner(authenticatedUser);

        FoodItem existingFoodItem = foodItemStore.getFoodItemByGuid(foodItemGuid);

        if (existingFoodItem == null) {
            throw new ResourceNotFoundException("Food item not found", "FOOD_ITEM_NOT_FOUND");
        }

        MenuCategory category = menuCategoryStore.getMenuCategoryById(existingFoodItem.getMenuCategoryId());

        if (category == null) {
            throw new ResourceNotFoundException("Menu category not found", "MENU_CATEGORY_NOT_FOUND");
        }

        Menu menu = menuStore.getMenuByMenuId(category.getMenuId());

        if (menu == null) {
            throw new ResourceNotFoundException("Menu not found", "MENU_NOT_FOUND");
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        verifyRestaurantOwnership(restaurant, authenticatedUser);

        if (!existingFoodItem.getName().equalsIgnoreCase(request.getName())) {
            if (foodItemStore.foodItemExistsByName(category.getMenuCategoryId(), request.getName())) {
                throw new BadRequestException("Food item with this name already exists", "FOOD_ITEM_ALREADY_EXISTS");
            }
        }

        List<FoodCategory> foodCategories = new ArrayList<>();

        for (String foodCategoryGuid : request.getFoodCategoryGuids()) {

            FoodCategory foodCategory = foodCategoryStore.getFoodCategoryByGuid(foodCategoryGuid);

            if (foodCategory == null) {
                throw new ResourceNotFoundException("Food category not found", "FOOD_CATEGORY_NOT_FOUND");
            }

            if (!Boolean.TRUE.equals(foodCategory.getIsActive())) {
                throw new BadRequestException("Food category is inactive", "FOOD_CATEGORY_INACTIVE");
            }

            foodCategories.add(foodCategory);
        }

        existingFoodItem.setName(request.getName());
        existingFoodItem.setDescription(request.getDescription());
        existingFoodItem.setImageUrl(request.getImageUrl());
        existingFoodItem.setPrice(request.getPrice());
        existingFoodItem.setUpdatedBy(authenticatedUser.getUserId());

        foodItemStore.updateFoodItem(existingFoodItem);

        foodItemCategoryMappingStore.deleteMappingsByFoodItemId(existingFoodItem.getFoodItemId(),
                authenticatedUser.getUserId());

        for (FoodCategory foodCategory : foodCategories) {
            foodItemCategoryMappingStore.createMapping(existingFoodItem.getFoodItemId(), foodCategory.getCategoryId(),
                    authenticatedUser.getUserId());
        }

        FoodItem updatedFoodItem = foodItemStore.getFoodItemByGuid(foodItemGuid);

        return mapToResponse(updatedFoodItem, category);
    }

    @Override
    public void updateFoodItemStatus(String foodItemGuid, Boolean isActive, AuthenticatedUser authenticatedUser) {

        verifyRestaurantOwner(authenticatedUser);

        FoodItem foodItem = foodItemStore.getFoodItemByGuid(foodItemGuid);

        if (foodItem == null) {
            throw new ResourceNotFoundException(
                    "Food item not found",
                    "FOOD_ITEM_NOT_FOUND");
        }

        MenuCategory category = menuCategoryStore.getMenuCategoryById(foodItem.getMenuCategoryId());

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

        verifyRestaurantOwnership(restaurant, authenticatedUser);

        foodItemStore.updateFoodItemStatus(foodItemGuid, isActive, authenticatedUser.getUserId());
    }

    private void verifyRestaurantOwner(AuthenticatedUser authenticatedUser) {

        Long restaurantOwnerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");

        if (restaurantOwnerRoleId == null || !restaurantOwnerRoleId.equals(authenticatedUser.getRoleId())) {
            throw new ForbiddenException(
                    "Only restaurant owners can manage food items",
                    "RESTAURANT_OWNER_REQUIRED");
        }
    }

    private void verifyRestaurantOwnership(Restaurant restaurant, AuthenticatedUser authenticatedUser) {

        if (!restaurant.getOwnerUserId().equals(authenticatedUser.getUserId())) {
            throw new ForbiddenException(
                    "You can only manage food items for your own restaurant",
                    "RESTAURANT_ACCESS_DENIED");
        }
    }

    private void verifyFoodItemViewAccess(
            AuthenticatedUser authenticatedUser) {
        // Public browsing: anyone can browse food items
    }

    private boolean canViewCategory(
            MenuCategory category,
            Menu menu,
            Restaurant restaurant,
            AuthenticatedUser authenticatedUser) {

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

        return restaurant.getIsActive()
                && menu.getIsActive()
                && category.getIsActive();
    }

    private boolean canViewFoodItem(
            FoodItem foodItem,
            MenuCategory category,
            Menu menu,
            Restaurant restaurant,
            AuthenticatedUser authenticatedUser) {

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

        return restaurant.getIsActive()
                && menu.getIsActive()
                && category.getIsActive()
                && foodItem.getIsActive();
    }

    private FoodItemResponse mapToResponse(
            FoodItem foodItem,
            MenuCategory category) {

        FoodItemResponse response = new FoodItemResponse();

        response.setFoodItemGuid(
                foodItem.getFoodItemGuid());

        response.setMenuCategoryGuid(
                category.getMenuCategoryGuid());

        response.setName(
                foodItem.getName());

        response.setDescription(
                foodItem.getDescription());

        response.setImageUrl(
                foodItem.getImageUrl());

        response.setPrice(
                foodItem.getPrice());

        response.setIsActive(
                foodItem.getIsActive());

        return response;
    }
}
