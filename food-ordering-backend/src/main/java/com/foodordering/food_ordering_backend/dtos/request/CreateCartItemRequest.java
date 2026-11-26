package com.foodordering.food_ordering_backend.dtos.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateCartItemRequest {

    @NotBlank(message = "Food item GUID is required")
    private String foodItemGuid;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 99, message = "Quantity cannot exceed 99")
    private Integer quantity;

    public String getFoodItemGuid() {
        return foodItemGuid;
    }

    public void setFoodItemGuid(String foodItemGuid) {
        this.foodItemGuid = foodItemGuid;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
