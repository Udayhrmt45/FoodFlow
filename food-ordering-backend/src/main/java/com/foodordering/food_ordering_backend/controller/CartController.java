package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.request.CreateCartItemRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateCartItemQuantityRequest;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.dtos.response.CartResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ApiResponse<CartResponse> getCart(
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        CartResponse response = cartService.getCart(authenticatedUser);

        return new ApiResponse<>(
                true,
                "Cart retrieved successfully",
                response);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CartResponse> addCartItem(@Valid @RequestBody CreateCartItemRequest request,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        CartResponse response = cartService.addCartItem(request, authenticatedUser);

        return new ApiResponse<>(true, "Item added to cart successfully", response);
    }

    @PutMapping("/items/{cartItemGuid}")
    public ApiResponse<CartResponse> updateCartItemQuantity(@PathVariable String cartItemGuid,
            @Valid @RequestBody UpdateCartItemQuantityRequest request,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        CartResponse response = cartService.updateCartItemQuantity(cartItemGuid, request, authenticatedUser);

        return new ApiResponse<>(true, "Cart item quantity updated successfully", response);
    }

    @DeleteMapping("/items/{cartItemGuid}")
    public ApiResponse<Void> removeCartItem(@PathVariable String cartItemGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        cartService.removeCartItem(cartItemGuid, authenticatedUser);

        return new ApiResponse<>(true, "Cart item removed successfully", null);
    }

    @DeleteMapping
    public ApiResponse<Void> clearCart(@RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        cartService.clearCart(authenticatedUser);

        return new ApiResponse<>(true, "Cart cleared successfully", null);
    }
}
