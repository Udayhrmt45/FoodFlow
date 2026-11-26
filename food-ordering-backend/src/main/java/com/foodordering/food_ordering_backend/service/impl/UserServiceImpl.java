package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.exception.BadRequestException;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.foodordering.food_ordering_backend.service.UserService;
import com.foodordering.food_ordering_backend.dtos.request.RegisterUserRequest;
import com.foodordering.food_ordering_backend.dtos.response.UserResponse;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.User;
import com.foodordering.food_ordering_backend.repo.UserStore;

import com.foodordering.food_ordering_backend.dtos.request.UserProfileUpdateRequest;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.UnauthorizedException;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserStore userStore;

    public UserServiceImpl(UserStore userStore) {
        this.userStore = userStore;
    }

    @Override
    public UserResponse getUserByGuid(String userGuid) {

        User user = userStore.getUserByGuid(userGuid);

        if (user == null) {
            throw new ResourceNotFoundException(
                    "User not found",
                    "USER_NOT_FOUND");
        }

        return convertToResponse(user);
    }

    @Override
    public UserResponse updateUserProfile(String userGuid, UserProfileUpdateRequest request,
            AuthenticatedUser authenticatedUser) {

        if (authenticatedUser == null) {
            throw new UnauthorizedException("Authentication is required", "AUTHENTICATION_REQUIRED");
        }

        if (!authenticatedUser.getUserGuid().equals(userGuid)) {
            throw new ForbiddenException("You can only update your own profile", "USER_ACCESS_DENIED");
        }

        User existingUser = userStore.getUserByGuid(userGuid);

        if (existingUser == null) {
            throw new ResourceNotFoundException("User not found", "USER_NOT_FOUND");
        }

        userStore.updateUserProfile(userGuid, request.getName(), request.getPhone(), request.getEmail(),
                authenticatedUser.getUserId());

        User updatedUser = userStore.getUserByGuid(userGuid);

        return convertToResponse(updatedUser);
    }

    private UserResponse registerUser(RegisterUserRequest request, String roleName) {

        if (userStore.userExistsByEmail(request.getEmail())) {

            throw new BadRequestException(
                    "Email already registered",
                    "EMAIL_ALREADY_EXISTS");
        }

        Long roleId = userStore.getUserRoleIdByName(roleName);

        if (roleId == null) {

            throw new BadRequestException(
                    "Role not found",
                    "ROLE_NOT_FOUND");
        }

        String userGuid = UUID.randomUUID().toString().replace("-", "");

        String passwordHash = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());

        User user = new User();

        user.setRoleId(roleId);
        user.setUserGuid(userGuid);
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordHash);
        user.setPhone(request.getPhone());

        user.setIsActive(true);
        user.setIsDeleted(false);

        user.setCreatedBy(null);
        user.setUpdatedBy(null);

        Long userId = userStore.createUser(user);

        user.setUserId(userId);

        return convertToResponse(user);
    }

    @Override
    public UserResponse register(
            RegisterUserRequest request) {

        return registerUser(request, "CUSTOMER");
    }

    @Override
    public UserResponse registerRestaurantOwner(
            RegisterUserRequest request) {

        return registerUser(request, "RESTAURANT_OWNER");
    }

    private UserResponse convertToResponse(User user) {

        UserResponse response = new UserResponse();

        response.setUserGuid(user.getUserGuid());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRoleId(user.getRoleId());
        response.setRole(getRoleNameByRoleId(user.getRoleId()));

        return response;
    }

    private String getRoleNameByRoleId(Long roleId) {
        if (roleId == null) {
            return null;
        }

        Long adminRoleId = userStore.getUserRoleIdByName("ADMIN");
        if (roleId.equals(adminRoleId)) {
            return "ADMIN";
        }

        Long ownerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");
        if (roleId.equals(ownerRoleId)) {
            return "RESTAURANT_OWNER";
        }

        Long customerRoleId = userStore.getUserRoleIdByName("CUSTOMER");
        if (roleId.equals(customerRoleId)) {
            return "CUSTOMER";
        }

        return null;
    }
}