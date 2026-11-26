package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.CreateCartItemRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateCartItemQuantityRequest;
import com.foodordering.food_ordering_backend.dtos.response.CartResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

public interface CartService {

    CartResponse getCart(AuthenticatedUser authenticatedUser);

    CartResponse addCartItem(CreateCartItemRequest request, AuthenticatedUser authenticatedUser);

    CartResponse updateCartItemQuantity(String cartItemGuid, UpdateCartItemQuantityRequest request,
            AuthenticatedUser authenticatedUser);

    void removeCartItem(String cartItemGuid, AuthenticatedUser authenticatedUser);

    void clearCart(AuthenticatedUser authenticatedUser);
}