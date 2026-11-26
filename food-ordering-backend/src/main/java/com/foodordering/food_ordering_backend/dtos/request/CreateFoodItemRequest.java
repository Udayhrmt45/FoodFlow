package com.foodordering.food_ordering_backend.dtos.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class CreateFoodItemRequest {

    @NotBlank(message = "Menu category GUID is required")
    private String menuCategoryGuid;

    @NotBlank(message = "Food item name is required")
    private String name;

    private String description;

    private String imageUrl;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    @NotEmpty(message = "At least one food category is required")
    private List<String> foodCategoryGuids;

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

    public List<String> getFoodCategoryGuids() {
        return foodCategoryGuids;
    }

    public void setFoodCategoryGuids(List<String> foodCategoryGuids) {
        this.foodCategoryGuids = foodCategoryGuids;
    }
}