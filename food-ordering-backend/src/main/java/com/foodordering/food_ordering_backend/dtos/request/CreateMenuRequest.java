package com.foodordering.food_ordering_backend.dtos.request;

import jakarta.validation.constraints.NotBlank;

public class CreateMenuRequest {

    @NotBlank
    private String restaurantGuid;

    @NotBlank
    private String name;

    private String description;

    public String getRestaurantGuid() {
        return restaurantGuid;
    }

    public void setRestaurantGuid(String restaurantGuid) {
        this.restaurantGuid = restaurantGuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}