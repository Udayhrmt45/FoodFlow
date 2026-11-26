package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.CartItem;

import java.util.List;

public interface CartItemStore {

    Long createCartItem(CartItem cartItem);

    List<CartItem> getCartItemsByCartId(Long cartId);

    CartItem getCartItemByGuid(String cartItemGuid);

    void updateCartItemQuantity(String cartItemGuid, Integer quantity, Long updatedBy);

    void deleteCartItem(String cartItemGuid);

    void deleteCartItemsByCartId(Long cartId);
}