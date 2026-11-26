package com.foodordering.food_ordering_backend.dtos.response;

public class MenuCategoryResponse {

    private String menuCategoryGuid;
    private String menuGuid;
    private String name;
    private String description;
    private Integer displayOrder;
    private Boolean isActive;

    public String getMenuCategoryGuid() {
        return menuCategoryGuid;
    }

    public void setMenuCategoryGuid(String menuCategoryGuid) {
        this.menuCategoryGuid = menuCategoryGuid;
    }

    public String getMenuGuid() {
        return menuGuid;
    }

    public void setMenuGuid(String menuGuid) {
        this.menuGuid = menuGuid;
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

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }
}
