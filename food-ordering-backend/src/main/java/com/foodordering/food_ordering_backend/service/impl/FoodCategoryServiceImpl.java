package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.dtos.response.FoodCategoryResponse;
import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.FoodCategory;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.service.FoodCategoryService;
import com.foodordering.food_ordering_backend.repo.FoodCategoryStore;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FoodCategoryServiceImpl implements FoodCategoryService {

    private final FoodCategoryStore foodCategoryStore;

    public FoodCategoryServiceImpl(FoodCategoryStore foodCategoryStore) {
        this.foodCategoryStore = foodCategoryStore;
    }

    @Override
    public List<FoodCategoryResponse> getAllFoodCategories() {

        List<FoodCategory> categories = foodCategoryStore.getAllFoodCategories();

        List<FoodCategoryResponse> responses = new ArrayList<>();

        for (FoodCategory category : categories) {

            FoodCategoryResponse response = new FoodCategoryResponse();

            response.setCategoryGuid(category.getCategoryGuid());
            response.setName(category.getName());
            response.setDescription(category.getDescription());
            response.setImageUrl(category.getImageUrl());
            response.setDisplayOrder(category.getDisplayOrder());
            response.setIsActive(category.getIsActive());

            responses.add(response);
        }

        return responses;
    }

    @Override
    public List<RestaurantResponse> getRestaurantsByFoodCategory(String categoryGuid) {

        FoodCategory category = foodCategoryStore.getFoodCategoryByGuid(categoryGuid);

        if (category == null) {
            throw new ResourceNotFoundException("Food category not found", "FOOD_CATEGORY_NOT_FOUND");
        }

        List<Restaurant> restaurants = foodCategoryStore.getRestaurantsByFoodCategory(categoryGuid);

        List<RestaurantResponse> responses = new ArrayList<>();

        for (Restaurant restaurant : restaurants) {

            RestaurantResponse response = new RestaurantResponse();

            response.setRestaurantGuid(restaurant.getRestaurantGuid());
            response.setName(restaurant.getName());
            response.setDescription(restaurant.getDescription());
            response.setPhone(restaurant.getPhone());
            response.setEmail(restaurant.getEmail());
            response.setAddressLine1(restaurant.getAddressLine1());
            response.setAddressLine2(restaurant.getAddressLine2());
            response.setCity(restaurant.getCity());
            response.setState(restaurant.getState());
            response.setPinCode(restaurant.getPinCode());
            response.setOpeningTime(restaurant.getOpeningTime());
            response.setClosingTime(restaurant.getClosingTime());

            responses.add(response);
        }

        return responses;
    }
}