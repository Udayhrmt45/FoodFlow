package com.foodordering.food_ordering_backend.dtos.response;

import java.math.BigDecimal;
import java.util.List;

public class CartResponse {

    private String cartGuid;
    private String restaurantGuid;
    private String restaurantName;
    private List<CartItemResponse> items;
    private BigDecimal totalAmount;

    public String getCartGuid() {
        return cartGuid;
    }

    public void setCartGuid(String cartGuid) {
        this.cartGuid = cartGuid;
    }

    public String getRestaurantGuid() {
        return restaurantGuid;
    }

    public void setRestaurantGuid(String restaurantGuid) {
        this.restaurantGuid = restaurantGuid;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public List<CartItemResponse> getItems() {
        return items;
    }

    public void setItems(List<CartItemResponse> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
