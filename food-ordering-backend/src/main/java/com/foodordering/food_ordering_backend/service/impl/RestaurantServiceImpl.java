package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.service.RestaurantService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.dtos.request.CreateRestaurantRequest;
import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.model.FoodCategory;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.dtos.request.UpdateRestaurantRequest;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.repo.FoodCategoryStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

@Service
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantStore restaurantStore;
    private final UserStore userStore;
    private final FoodCategoryStore foodCategoryStore;

    public RestaurantServiceImpl(RestaurantStore restaurantStore, UserStore userStore,
            FoodCategoryStore foodCategoryStore) {
        this.restaurantStore = restaurantStore;
        this.userStore = userStore;
        this.foodCategoryStore = foodCategoryStore;
    }

    @Override
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request, AuthenticatedUser authenticatedUser) {

        Long restaurantOwnerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");

        if (restaurantOwnerRoleId == null) {
            throw new BadRequestException(
                    "Restaurant owner role not found",
                    "RESTAURANT_OWNER_ROLE_NOT_FOUND");
        }

        if (!restaurantOwnerRoleId.equals(authenticatedUser.getRoleId())) {
            throw new BadRequestException(
                    "Only restaurant owners can register a restaurant",
                    "RESTAURANT_OWNER_REQUIRED");
        }

        if (restaurantStore.restaurantExistsByOwnerUserId(authenticatedUser.getUserId())) {

            throw new BadRequestException(
                    "You already have a restaurant registered",
                    "RESTAURANT_ALREADY_EXISTS");
        }

        if (!request.getOpeningTime().isBefore(request.getClosingTime())) {

            throw new BadRequestException(
                    "Opening time must be before closing time",
                    "INVALID_RESTAURANT_TIMINGS");
        }

        String restaurantGuid = UUID.randomUUID().toString().replace("-", "");

        Restaurant restaurant = new Restaurant();

        restaurant.setOwnerUserId(authenticatedUser.getUserId());
        restaurant.setRestaurantGuid(restaurantGuid);
        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setImageUrl(request.getImageUrl());
        restaurant.setPhone(request.getPhone());
        restaurant.setEmail(request.getEmail());
        restaurant.setAddressLine1(request.getAddressLine1());
        restaurant.setAddressLine2(request.getAddressLine2());
        restaurant.setCity(request.getCity());
        restaurant.setState(request.getState());
        restaurant.setPinCode(request.getPinCode());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        restaurant.setIsActive(true);
        restaurant.setIsDeleted(false);
        restaurant.setCreatedBy(authenticatedUser.getUserId());
        restaurant.setUpdatedBy(authenticatedUser.getUserId());

        Long restaurantId = restaurantStore.createRestaurant(restaurant);
        Restaurant createdRestaurant = restaurantStore.getRestaurantByGuid(restaurantGuid);
        if (createdRestaurant != null) {
            return convertToResponse(createdRestaurant);
        }
        restaurant.setRestaurantId(restaurantId);
        return convertToResponse(restaurant);
    }

    @Override
    public RestaurantResponse getMyRestaurant(AuthenticatedUser authenticatedUser) {

        if (authenticatedUser == null) {
            throw new com.foodordering.food_ordering_backend.exception.UnauthorizedException(
                    "Authentication is required", "AUTHENTICATION_REQUIRED");
        }

        Long restaurantOwnerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");
        if (restaurantOwnerRoleId == null || !restaurantOwnerRoleId.equals(authenticatedUser.getRoleId())) {
            throw new ForbiddenException(
                    "Only restaurant owners can view their restaurant", "RESTAURANT_OWNER_REQUIRED");
        }

        Restaurant restaurant = restaurantStore.getRestaurantByOwnerUserId(authenticatedUser.getUserId());
        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        return convertToResponse(restaurant);
    }

    @Override
    public RestaurantResponse getRestaurantByGuid(String restaurantGuid, AuthenticatedUser authenticatedUser) {

        Restaurant restaurant = restaurantStore.getRestaurantByGuid(restaurantGuid);
        if (restaurant == null) {
            throw new ResourceNotFoundException(
                    "Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        boolean isRestaurantOwner = false;
        boolean isAdmin = false;

        if (authenticatedUser != null) {
            Long restaurantOwnerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");
            Long adminRoleId = userStore.getUserRoleIdByName("ADMIN");

            isRestaurantOwner = restaurantOwnerRoleId != null
                    && restaurantOwnerRoleId.equals(authenticatedUser.getRoleId());

            isAdmin = adminRoleId != null
                    && adminRoleId.equals(authenticatedUser.getRoleId());
        }

        if (!restaurant.getIsActive() && !isAdmin && !isRestaurantOwner) {
            throw new ResourceNotFoundException(
                    "Restaurant not found", "RESTAURANT_NOT_FOUND");
        }
        return convertToResponse(restaurant);
    }

    @Override
    public List<RestaurantResponse> getAllRestaurants(String city, String foodCategoryGuid, String search) {
        String cleanCity = (city != null && !city.trim().isEmpty()) ? city.trim() : null;
        String cleanCategoryGuid = (foodCategoryGuid != null && !foodCategoryGuid.trim().isEmpty())
                ? foodCategoryGuid.trim()
                : null;
        String cleanSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        if (cleanCategoryGuid != null) {
            FoodCategory category = foodCategoryStore.getFoodCategoryByGuid(cleanCategoryGuid);
            if (category == null) {
                throw new ResourceNotFoundException("Food category not found", "FOOD_CATEGORY_NOT_FOUND");
            }
        }

        List<Restaurant> restaurants = restaurantStore.getFilteredRestaurants(cleanCity, cleanCategoryGuid,
                cleanSearch);
        List<RestaurantResponse> responses = new ArrayList<>();
        for (Restaurant restaurant : restaurants) {
            responses.add(convertToResponse(restaurant));
        }
        return responses;
    }

    @Override
    public List<RestaurantResponse> getAllRestaurants(AuthenticatedUser authenticatedUser) {
        return getAllRestaurants(null, null, null);
    }

    @Override
    public List<RestaurantResponse> getRestaurantsByCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new BadRequestException("City parameter is required", "CITY_REQUIRED");
        }

        List<Restaurant> restaurants = restaurantStore.getByCity(city.trim());
        List<RestaurantResponse> responses = new ArrayList<>();
        for (Restaurant restaurant : restaurants) {
            responses.add(convertToResponse(restaurant));
        }
        return responses;
    }

    @Override
    public RestaurantResponse updateRestaurant(String restaurantGuid, UpdateRestaurantRequest request,
            AuthenticatedUser authenticatedUser) {

        Restaurant existingRestaurant = restaurantStore.getRestaurantByGuid(restaurantGuid);

        if (existingRestaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        if (!existingRestaurant.getOwnerUserId().equals(authenticatedUser.getUserId())) {
            throw new ForbiddenException("You can only update your own restaurant", "RESTAURANT_ACCESS_DENIED");
        }

        if (request.getOpeningTime().isAfter(request.getClosingTime())) {
            throw new BadRequestException("Opening time cannot be after closing time", "INVALID_RESTAURANT_TIMING");
        }

        Restaurant restaurant = new Restaurant();

        restaurant.setRestaurantGuid(restaurantGuid);
        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setImageUrl(request.getImageUrl());
        restaurant.setPhone(request.getPhone());
        restaurant.setEmail(request.getEmail());
        restaurant.setAddressLine1(request.getAddressLine1());
        restaurant.setAddressLine2(request.getAddressLine2());
        restaurant.setCity(request.getCity());
        restaurant.setState(request.getState());
        restaurant.setPinCode(request.getPinCode());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        restaurant.setUpdatedBy(authenticatedUser.getUserId());

        restaurantStore.updateRestaurant(restaurant);
        return getRestaurantByGuid(restaurantGuid, authenticatedUser);
    }

    @Override
    public void updateRestaurantStatus(String restaurantGuid, Boolean isActive, AuthenticatedUser authenticatedUser) {

        Restaurant existingRestaurant = restaurantStore.getRestaurantByGuid(restaurantGuid);

        if (existingRestaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        if (!existingRestaurant.getOwnerUserId().equals(authenticatedUser.getUserId())) {
            throw new ForbiddenException("You can only change the status of your own restaurant",
                    "RESTAURANT_ACCESS_DENIED");
        }

        restaurantStore.updateRestaurantStatus(restaurantGuid, isActive, authenticatedUser.getUserId());
    }

    private RestaurantResponse convertToResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setRestaurantGuid(restaurant.getRestaurantGuid());
        response.setOwnerUserId(restaurant.getOwnerUserId());
        response.setName(restaurant.getName());
        response.setDescription(restaurant.getDescription());
        response.setImageUrl(restaurant.getImageUrl());
        response.setPhone(restaurant.getPhone());
        response.setEmail(restaurant.getEmail());
        response.setAddressLine1(restaurant.getAddressLine1());
        response.setAddressLine2(restaurant.getAddressLine2());
        response.setCity(restaurant.getCity());
        response.setState(restaurant.getState());
        response.setPinCode(restaurant.getPinCode());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());
        response.setApprovalStatus(restaurant.getApprovalStatus());
        response.setIsActive(restaurant.getIsActive());
        return response;
    }

}
