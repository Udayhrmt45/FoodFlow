package com.foodordering.food_ordering_backend.dtos.response;

import java.math.BigDecimal;

public class CartItemResponse {

    private String cartItemGuid;
    private String foodItemGuid;
    private String foodItemName;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal itemTotal;

    public String getCartItemGuid() {
        return cartItemGuid;
    }

    public void setCartItemGuid(String cartItemGuid) {
        this.cartItemGuid = cartItemGuid;
    }

    public String getFoodItemGuid() {
        return foodItemGuid;
    }

    public void setFoodItemGuid(String foodItemGuid) {
        this.foodItemGuid = foodItemGuid;
    }

    public String getFoodItemName() {
        return foodItemName;
    }

    public void setFoodItemName(String foodItemName) {
        this.foodItemName = foodItemName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getItemTotal() {
        return itemTotal;
    }

    public void setItemTotal(BigDecimal itemTotal) {
        this.itemTotal = itemTotal;
    }
}
