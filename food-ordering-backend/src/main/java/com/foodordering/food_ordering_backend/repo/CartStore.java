package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.Cart;

public interface CartStore {

    Long createCart(Cart cart);

    Cart getCartByUserId(Long userId);

    Cart getCartById(Long cartId);

    void updateCartRestaurant(Long cartId, Long restaurantId, Long updatedBy);
}