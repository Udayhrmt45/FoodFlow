package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.dtos.request.CreateFoodCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateFoodCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.response.FoodCategoryResponse;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.exception.UnauthorizedException;
import com.foodordering.food_ordering_backend.model.FoodCategory;
import com.foodordering.food_ordering_backend.repo.FoodCategoryStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.AdminFoodCategoryService;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AdminFoodCategoryServiceImpl implements AdminFoodCategoryService {

    private final FoodCategoryStore foodCategoryStore;
    private final UserStore userStore;

    public AdminFoodCategoryServiceImpl(
            FoodCategoryStore foodCategoryStore,
            UserStore userStore) {
        this.foodCategoryStore = foodCategoryStore;
        this.userStore = userStore;
    }

    @Override
    public FoodCategoryResponse createFoodCategory(
            CreateFoodCategoryRequest request,
            AuthenticatedUser authenticatedUser) {

        validateAdmin(authenticatedUser);

        String categoryGuid = UUID.randomUUID().toString().replace("-", "");

        FoodCategory foodCategory = new FoodCategory();
        foodCategory.setCategoryGuid(categoryGuid);
        foodCategory.setName(request.getName().trim());
        foodCategory.setDescription(request.getDescription());
        foodCategory.setImageUrl(request.getImageUrl());
        foodCategory.setDisplayOrder(request.getDisplayOrder());
        foodCategory.setCreatedBy(authenticatedUser.getUserId());

        if (foodCategoryStore.foodCategoryExistsByName(foodCategory.getName())) {
            throw new BadRequestException(
                    "Food category with this name already exists",
                    "FOOD_CATEGORY_ALREADY_EXISTS"
            );
        }

        FoodCategory createdCategory = foodCategoryStore.createFoodCategory(foodCategory);

        if (createdCategory == null) {
            createdCategory = foodCategoryStore.getAdminFoodCategoryByGuid(categoryGuid);
        }

        if (createdCategory == null) {
            throw new BadRequestException(
                    "Food category could not be created",
                    "FOOD_CATEGORY_CREATION_FAILED"
            );
        }

        return mapToResponse(createdCategory);
    }

    @Override
    public List<FoodCategoryResponse> getAllFoodCategories(
            AuthenticatedUser authenticatedUser) {

        validateAdmin(authenticatedUser);

        List<FoodCategory> categories = foodCategoryStore.getAllAdminFoodCategories();
        List<FoodCategoryResponse> responses = new ArrayList<>();

        for (FoodCategory category : categories) {
            responses.add(mapToResponse(category));
        }

        return responses;
    }

    @Override
    public FoodCategoryResponse getFoodCategoryByGuid(
            String categoryGuid,
            AuthenticatedUser authenticatedUser) {

        validateAdmin(authenticatedUser);

        FoodCategory category = foodCategoryStore.getAdminFoodCategoryByGuid(categoryGuid);

        if (category == null) {
            throw new ResourceNotFoundException(
                    "Food category not found",
                    "FOOD_CATEGORY_NOT_FOUND"
            );
        }

        return mapToResponse(category);
    }

    @Override
    public FoodCategoryResponse updateFoodCategory(
            String categoryGuid,
            UpdateFoodCategoryRequest request,
            AuthenticatedUser authenticatedUser) {

        validateAdmin(authenticatedUser);

        FoodCategory existingCategory = foodCategoryStore.getAdminFoodCategoryByGuid(categoryGuid);

        if (existingCategory == null) {
            throw new ResourceNotFoundException(
                    "Food category not found",
                    "FOOD_CATEGORY_NOT_FOUND"
            );
        }

        FoodCategory foodCategory = new FoodCategory();
        foodCategory.setCategoryGuid(categoryGuid);
        foodCategory.setName(request.getName().trim());
        foodCategory.setDescription(request.getDescription());
        foodCategory.setImageUrl(request.getImageUrl());
        foodCategory.setDisplayOrder(request.getDisplayOrder());
        foodCategory.setIsActive(request.getIsActive());
        foodCategory.setUpdatedBy(authenticatedUser.getUserId());

        if (!existingCategory.getName().equalsIgnoreCase(request.getName().trim())) {
            if (foodCategoryStore.foodCategoryExistsByName(request.getName().trim())) {
                throw new BadRequestException(
                        "Food category with this name already exists",
                        "FOOD_CATEGORY_ALREADY_EXISTS"
                );
            }
        }

        foodCategoryStore.updateFoodCategory(foodCategory);

        FoodCategory updatedCategory = foodCategoryStore.getAdminFoodCategoryByGuid(categoryGuid);

        if (updatedCategory == null) {
            throw new ResourceNotFoundException(
                    "Food category not found",
                    "FOOD_CATEGORY_NOT_FOUND"
            );
        }

        return mapToResponse(updatedCategory);
    }

    @Override
    public void deleteFoodCategory(
            String categoryGuid,
            AuthenticatedUser authenticatedUser) {

        validateAdmin(authenticatedUser);

        FoodCategory existingCategory = foodCategoryStore.getAdminFoodCategoryByGuid(categoryGuid);

        if (existingCategory == null) {
            throw new ResourceNotFoundException(
                    "Food category not found",
                    "FOOD_CATEGORY_NOT_FOUND"
            );
        }

        foodCategoryStore.deleteFoodCategory(categoryGuid, authenticatedUser.getUserId());
    }

    private void validateAdmin(AuthenticatedUser authenticatedUser) {

        if (authenticatedUser == null) {
            throw new UnauthorizedException(
                    "Authentication is required",
                    "AUTHENTICATION_REQUIRED"
            );
        }

        Long adminRoleId = userStore.getUserRoleIdByName("ADMIN");

        if (adminRoleId == null) {
            throw new BadRequestException(
                    "Admin role not found",
                    "ADMIN_ROLE_NOT_FOUND"
            );
        }

        if (!adminRoleId.equals(authenticatedUser.getRoleId())) {
            throw new ForbiddenException(
                    "Admin access is required",
                    "ADMIN_ACCESS_DENIED"
            );
        }
    }

    private FoodCategoryResponse mapToResponse(FoodCategory category) {

        FoodCategoryResponse response = new FoodCategoryResponse();
        response.setCategoryGuid(category.getCategoryGuid());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setImageUrl(category.getImageUrl());
        response.setDisplayOrder(category.getDisplayOrder());
        response.setIsActive(category.getIsActive());

        return response;
    }
}
