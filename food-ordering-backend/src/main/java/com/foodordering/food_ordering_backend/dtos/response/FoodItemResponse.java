package com.foodordering.food_ordering_backend.dtos.response;

import java.math.BigDecimal;

public class FoodItemResponse {

    private String foodItemGuid;
    private String menuCategoryGuid;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private Boolean isActive;

    public String getFoodItemGuid() {
        return foodItemGuid;
    }

    public void setFoodItemGuid(String foodItemGuid) {
        this.foodItemGuid = foodItemGuid;
    }

    public String getMenuCategoryGuid() {
        return menuCategoryGuid;
    }

    public void setMenuCategoryGuid(String menuCategoryGuid) {
        this.menuCategoryGuid = menuCategoryGuid;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }
}
