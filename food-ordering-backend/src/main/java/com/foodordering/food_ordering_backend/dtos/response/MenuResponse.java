package com.foodordering.food_ordering_backend.dtos.response;

public class MenuResponse {

    private String menuGuid;
    private String restaurantGuid;
    private String name;
    private String description;
    private Boolean isActive;

    public String getMenuGuid() {
        return menuGuid;
    }

    public void setMenuGuid(String menuGuid) {
        this.menuGuid = menuGuid;
    }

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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
