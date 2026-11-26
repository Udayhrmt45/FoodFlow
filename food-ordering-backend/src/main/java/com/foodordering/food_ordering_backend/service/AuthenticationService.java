package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.LoginRequest;
import com.foodordering.food_ordering_backend.dtos.response.LoginResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
public interface AuthenticationService {

    LoginResponse login(LoginRequest request);

    AuthenticatedUser authenticateToken(String token);

    void logout(String token);
}
