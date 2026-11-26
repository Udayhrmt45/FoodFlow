package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.RegisterUserRequest;
import com.foodordering.food_ordering_backend.dtos.response.UserResponse;
import com.foodordering.food_ordering_backend.dtos.request.UserProfileUpdateRequest;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

public interface UserService {
    UserResponse register(RegisterUserRequest request);

    UserResponse registerRestaurantOwner(RegisterUserRequest request);

    UserResponse getUserByGuid(String userGuid);

    UserResponse updateUserProfile(String userGuid, UserProfileUpdateRequest request,
            AuthenticatedUser authenticatedUser);
}
