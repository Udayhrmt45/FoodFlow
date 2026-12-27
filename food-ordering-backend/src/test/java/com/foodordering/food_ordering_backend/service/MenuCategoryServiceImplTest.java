package com.foodordering.food_ordering_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.List;

import com.foodordering.food_ordering_backend.dtos.request.CreateMenuCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateMenuCategoryRequest;
import com.foodordering.food_ordering_backend.dtos.response.MenuCategoryResponse;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.Menu;
import com.foodordering.food_ordering_backend.model.MenuCategory;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.repo.MenuCategoryStore;
import com.foodordering.food_ordering_backend.repo.MenuStore;
import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.impl.MenuCategoryServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MenuCategoryServiceImplTest {

    @Mock
    private MenuCategoryStore menuCategoryStore;

    @Mock
    private MenuStore menuStore;

    @Mock
    private RestaurantStore restaurantStore;

    @Mock
    private UserStore userStore;

    @InjectMocks
    private MenuCategoryServiceImpl menuCategoryService;

    // ==================== createMenuCategory() tests ====================

    @Test
    void createMenuCategory_shouldCreateCategoryForValidRestaurantOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuCategoryRequest request = new CreateMenuCategoryRequest();
        request.setMenuGuid("menu-guid-1");
        request.setName("Starters");
        request.setDescription("Small plates");
        request.setDisplayOrder(1);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");
        menu.setIsActive(true);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);
        when(menuCategoryStore.menuCategoryExistsByName(50L, "Starters")).thenReturn(false);
        when(menuCategoryStore.createMenuCategory(any(MenuCategory.class))).thenReturn(77L);

        // Act
        MenuCategoryResponse response = menuCategoryService.createMenuCategory(request, authenticatedUser);

        // Assert
        assertNotNull(response);
        assertEquals("Starters", response.getName());
        assertEquals("Small plates", response.getDescription());
        assertEquals(1, response.getDisplayOrder());
        assertEquals("menu-guid-1", response.getMenuGuid());
        assertTrue(response.getIsActive());
        assertNotNull(response.getMenuCategoryGuid());
        assertFalse(response.getMenuCategoryGuid().contains("-"));

        // Capture the category sent to the store to verify field mapping and audit values.
        ArgumentCaptor<MenuCategory> categoryCaptor = ArgumentCaptor.forClass(MenuCategory.class);
        verify(menuCategoryStore).createMenuCategory(categoryCaptor.capture());
        MenuCategory categoryToSave = categoryCaptor.getValue();

        assertEquals(50L, categoryToSave.getMenuId());
        assertEquals("Starters", categoryToSave.getName());
        assertEquals("Small plates", categoryToSave.getDescription());
        assertEquals(1, categoryToSave.getDisplayOrder());
        assertEquals(100L, categoryToSave.getCreatedBy());
        assertEquals(100L, categoryToSave.getUpdatedBy());
        assertNotNull(categoryToSave.getMenuCategoryGuid());
        assertFalse(categoryToSave.getMenuCategoryGuid().contains("-"));

        verify(userStore, times(1)).getUserRoleIdByName("RESTAURANT_OWNER");
        verify(menuStore, times(1)).getMenuByMenuGuid("menu-guid-1");
        verify(restaurantStore, times(1)).getRestaurantById(10L);
        verify(menuCategoryStore, times(1)).menuCategoryExistsByName(50L, "Starters");
        verify(menuCategoryStore, times(1)).createMenuCategory(any(MenuCategory.class));
    }

    @Test
    void createMenuCategory_shouldThrowForbiddenWhenUserIsNotRestaurantOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(3L);

        CreateMenuCategoryRequest request = new CreateMenuCategoryRequest();
        request.setMenuGuid("menu-guid-1");
        request.setName("Starters");
        request.setDisplayOrder(1);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuCategoryService.createMenuCategory(request, authenticatedUser));

        assertEquals("Only restaurant owners can manage menu categories", exception.getMessage());

        verify(userStore, times(1)).getUserRoleIdByName("RESTAURANT_OWNER");
        verify(menuStore, never()).getMenuByMenuGuid(anyString());
        verify(menuCategoryStore, never()).createMenuCategory(any(MenuCategory.class));
    }

    @Test
    void createMenuCategory_shouldThrowForbiddenWhenOwnerRoleNotConfigured() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuCategoryRequest request = new CreateMenuCategoryRequest();
        request.setMenuGuid("menu-guid-1");
        request.setName("Starters");
        request.setDisplayOrder(1);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(null);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuCategoryService.createMenuCategory(request, authenticatedUser));

        assertEquals("Only restaurant owners can manage menu categories", exception.getMessage());

        verify(menuStore, never()).getMenuByMenuGuid(anyString());
        verify(menuCategoryStore, never()).createMenuCategory(any(MenuCategory.class));
    }

    @Test
    void createMenuCategory_shouldThrowResourceNotFoundWhenMenuDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuCategoryRequest request = new CreateMenuCategoryRequest();
        request.setMenuGuid("missing-menu");
        request.setName("Starters");
        request.setDisplayOrder(1);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("missing-menu")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.createMenuCategory(request, authenticatedUser));

        assertEquals("Menu not found", exception.getMessage());

        verify(menuStore, times(1)).getMenuByMenuGuid("missing-menu");
        verify(restaurantStore, never()).getRestaurantById(anyLong());
        verify(menuCategoryStore, never()).createMenuCategory(any(MenuCategory.class));
    }

    @Test
    void createMenuCategory_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuCategoryRequest request = new CreateMenuCategoryRequest();
        request.setMenuGuid("menu-guid-1");
        request.setName("Starters");
        request.setDisplayOrder(1);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.createMenuCategory(request, authenticatedUser));

        assertEquals("Restaurant not found", exception.getMessage());

        verify(menuCategoryStore, never()).menuCategoryExistsByName(anyLong(), anyString());
        verify(menuCategoryStore, never()).createMenuCategory(any(MenuCategory.class));
    }

    @Test
    void createMenuCategory_shouldThrowForbiddenWhenOwnerCreatesCategoryForAnotherRestaurant() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuCategoryRequest request = new CreateMenuCategoryRequest();
        request.setMenuGuid("menu-guid-1");
        request.setName("Starters");
        request.setDisplayOrder(1);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(999L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuCategoryService.createMenuCategory(request, authenticatedUser));

        assertEquals("You can only manage categories for your own restaurant", exception.getMessage());

        verify(menuCategoryStore, never()).menuCategoryExistsByName(anyLong(), anyString());
        verify(menuCategoryStore, never()).createMenuCategory(any(MenuCategory.class));
    }

    @Test
    void createMenuCategory_shouldThrowBadRequestWhenCategoryNameAlreadyExists() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuCategoryRequest request = new CreateMenuCategoryRequest();
        request.setMenuGuid("menu-guid-1");
        request.setName("Starters");
        request.setDisplayOrder(1);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);
        when(menuCategoryStore.menuCategoryExistsByName(50L, "Starters")).thenReturn(true);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> menuCategoryService.createMenuCategory(request, authenticatedUser));

        assertEquals("Category with this name already exists", exception.getMessage());

        verify(menuCategoryStore, times(1)).menuCategoryExistsByName(50L, "Starters");
        verify(menuCategoryStore, never()).createMenuCategory(any(MenuCategory.class));
    }

    // ==================== getByMenuCategoryGuid() tests ====================

    @Test
    void getByMenuCategoryGuid_shouldReturnActiveCategoryForPublicUser() {
        // Arrange
        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);
        category.setName("Starters");
        category.setDescription("Small plates");
        category.setDisplayOrder(1);
        category.setIsActive(true);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");
        menu.setIsActive(true);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act
        MenuCategoryResponse response = menuCategoryService.getByMenuCategoryGuid("category-guid-1", null);

        // Assert
        assertNotNull(response);
        assertEquals("category-guid-1", response.getMenuCategoryGuid());
        assertEquals("menu-guid-1", response.getMenuGuid());
        assertEquals("Starters", response.getName());
        assertEquals("Small plates", response.getDescription());
        assertEquals(1, response.getDisplayOrder());
        assertTrue(response.getIsActive());

        verify(menuCategoryStore, times(1)).getMenuCategoryByGuid("category-guid-1");
        verify(menuStore, times(1)).getMenuByMenuId(50L);
        verify(restaurantStore, times(1)).getRestaurantById(10L);
        verifyNoInteractions(userStore);
    }

    @Test
    void getByMenuCategoryGuid_shouldThrowResourceNotFoundWhenCategoryDoesNotExist() {
        // Arrange
        when(menuCategoryStore.getMenuCategoryByGuid("missing-category")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.getByMenuCategoryGuid("missing-category", null));

        assertEquals("Menu category not found", exception.getMessage());

        verify(menuCategoryStore, times(1)).getMenuCategoryByGuid("missing-category");
        verify(menuStore, never()).getMenuByMenuId(anyLong());
        verify(restaurantStore, never()).getRestaurantById(anyLong());
    }

    @Test
    void getByMenuCategoryGuid_shouldThrowResourceNotFoundWhenMenuDoesNotExist() {
        // Arrange
        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);
        category.setIsActive(true);

        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.getByMenuCategoryGuid("category-guid-1", null));

        assertEquals("Menu not found", exception.getMessage());

        verify(menuStore, times(1)).getMenuByMenuId(50L);
        verify(restaurantStore, never()).getRestaurantById(anyLong());
    }

    @Test
    void getByMenuCategoryGuid_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);
        category.setIsActive(true);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setIsActive(true);

        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.getByMenuCategoryGuid("category-guid-1", null));

        assertEquals("Restaurant not found", exception.getMessage());

        verify(restaurantStore, times(1)).getRestaurantById(10L);
    }

    @Test
    void getByMenuCategoryGuid_shouldHideInactiveCategoryFromPublicUser() {
        // Arrange
        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);
        category.setName("Starters");
        category.setIsActive(false);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setIsActive(true);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.getByMenuCategoryGuid("category-guid-1", null));

        assertEquals("Menu category not found", exception.getMessage());
        verifyNoInteractions(userStore);
    }

    @Test
    void getByMenuCategoryGuid_shouldReturnInactiveCategoryForOwner() {
        // Arrange
        AuthenticatedUser owner = new AuthenticatedUser();
        owner.setUserId(100L);
        owner.setRoleId(2L);

        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);
        category.setName("Starters");
        category.setIsActive(false);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");
        menu.setIsActive(true);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);
        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(userStore.getUserRoleIdByName("ADMIN")).thenReturn(1L);

        // Act
        MenuCategoryResponse response = menuCategoryService.getByMenuCategoryGuid("category-guid-1", owner);

        // Assert
        assertNotNull(response);
        assertEquals("category-guid-1", response.getMenuCategoryGuid());
        assertEquals("Starters", response.getName());
        assertFalse(response.getIsActive());

        verify(userStore, times(1)).getUserRoleIdByName("RESTAURANT_OWNER");
        verify(userStore, times(1)).getUserRoleIdByName("ADMIN");
    }

    @Test
    void getByMenuCategoryGuid_shouldReturnInactiveCategoryForAdmin() {
        // Arrange
        AuthenticatedUser admin = new AuthenticatedUser();
        admin.setUserId(999L);
        admin.setRoleId(1L);

        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);
        category.setName("Starters");
        category.setIsActive(false);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");
        menu.setIsActive(false);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(false);

        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);
        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(userStore.getUserRoleIdByName("ADMIN")).thenReturn(1L);

        // Act
        MenuCategoryResponse response = menuCategoryService.getByMenuCategoryGuid("category-guid-1", admin);

        // Assert
        assertNotNull(response);
        assertEquals("category-guid-1", response.getMenuCategoryGuid());
        assertEquals("Starters", response.getName());
        assertFalse(response.getIsActive());
    }

    // ==================== getMenuCategoriesByMenuGuid() tests ====================

    @Test
    void getMenuCategoriesByMenuGuid_shouldReturnOnlyVisibleCategoriesForPublicUser() {
        // Arrange
        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");
        menu.setIsActive(true);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        MenuCategory visibleCategory = new MenuCategory();
        visibleCategory.setMenuCategoryGuid("category-guid-visible");
        visibleCategory.setMenuId(50L);
        visibleCategory.setName("Starters");
        visibleCategory.setDescription("Small plates");
        visibleCategory.setDisplayOrder(1);
        visibleCategory.setIsActive(true);

        MenuCategory hiddenCategory = new MenuCategory();
        hiddenCategory.setMenuCategoryGuid("category-guid-hidden");
        hiddenCategory.setMenuId(50L);
        hiddenCategory.setName("Desserts");
        hiddenCategory.setIsActive(false);

        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);
        when(menuCategoryStore.getByMenuId(50L)).thenReturn(List.of(visibleCategory, hiddenCategory));

        // Act
        List<MenuCategoryResponse> responses = menuCategoryService.getMenuCategoriesByMenuGuid("menu-guid-1", null);

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("category-guid-visible", responses.get(0).getMenuCategoryGuid());
        assertEquals("menu-guid-1", responses.get(0).getMenuGuid());
        assertEquals("Starters", responses.get(0).getName());
        assertEquals("Small plates", responses.get(0).getDescription());
        assertEquals(1, responses.get(0).getDisplayOrder());
        assertTrue(responses.get(0).getIsActive());

        verify(menuStore, times(1)).getMenuByMenuGuid("menu-guid-1");
        verify(restaurantStore, times(1)).getRestaurantById(10L);
        verify(menuCategoryStore, times(1)).getByMenuId(50L);
    }

    @Test
    void getMenuCategoriesByMenuGuid_shouldThrowResourceNotFoundWhenMenuDoesNotExist() {
        // Arrange
        when(menuStore.getMenuByMenuGuid("missing-menu")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.getMenuCategoriesByMenuGuid("missing-menu", null));

        assertEquals("Menu not found", exception.getMessage());

        verify(menuStore, times(1)).getMenuByMenuGuid("missing-menu");
        verify(restaurantStore, never()).getRestaurantById(anyLong());
        verify(menuCategoryStore, never()).getByMenuId(anyLong());
    }

    @Test
    void getMenuCategoriesByMenuGuid_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setIsActive(true);

        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.getMenuCategoriesByMenuGuid("menu-guid-1", null));

        assertEquals("Restaurant not found", exception.getMessage());

        verify(menuCategoryStore, never()).getByMenuId(anyLong());
    }

    @Test
    void getMenuCategoriesByMenuGuid_shouldHideCategoriesWhenMenuIsInactiveForPublicUser() {
        // Arrange
        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setIsActive(false);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.getMenuCategoriesByMenuGuid("menu-guid-1", null));

        assertEquals("Menu not found", exception.getMessage());

        verify(menuCategoryStore, never()).getByMenuId(anyLong());
    }

    @Test
    void getMenuCategoriesByMenuGuid_shouldReturnInactiveCategoriesForOwner() {
        // Arrange
        AuthenticatedUser owner = new AuthenticatedUser();
        owner.setUserId(100L);
        owner.setRoleId(2L);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");
        menu.setIsActive(false);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        MenuCategory activeCategory = new MenuCategory();
        activeCategory.setMenuCategoryGuid("category-guid-1");
        activeCategory.setMenuId(50L);
        activeCategory.setName("Starters");
        activeCategory.setIsActive(true);

        MenuCategory inactiveCategory = new MenuCategory();
        inactiveCategory.setMenuCategoryGuid("category-guid-2");
        inactiveCategory.setMenuId(50L);
        inactiveCategory.setName("Desserts");
        inactiveCategory.setIsActive(false);

        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);
        when(menuCategoryStore.getByMenuId(50L)).thenReturn(List.of(activeCategory, inactiveCategory));
        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(userStore.getUserRoleIdByName("ADMIN")).thenReturn(1L);

        // Act
        List<MenuCategoryResponse> responses = menuCategoryService.getMenuCategoriesByMenuGuid("menu-guid-1", owner);

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("category-guid-1", responses.get(0).getMenuCategoryGuid());
        assertEquals("category-guid-2", responses.get(1).getMenuCategoryGuid());
        assertFalse(responses.get(1).getIsActive());

        verify(menuCategoryStore, times(1)).getByMenuId(50L);
    }

    // ==================== getAllMenuCategories() tests ====================

    @Test
    void getAllMenuCategories_shouldReturnOnlyVisibleCategoriesForPublicUser() {
        // Arrange
        Menu activeMenu = new Menu();
        activeMenu.setMenuId(50L);
        activeMenu.setRestaurantId(10L);
        activeMenu.setMenuGuid("menu-guid-1");
        activeMenu.setIsActive(true);

        MenuCategory visibleCategory = new MenuCategory();
        visibleCategory.setMenuCategoryGuid("category-guid-visible");
        visibleCategory.setMenuId(50L);
        visibleCategory.setName("Starters");
        visibleCategory.setDescription("Small plates");
        visibleCategory.setDisplayOrder(1);
        visibleCategory.setIsActive(true);

        MenuCategory inactiveCategory = new MenuCategory();
        inactiveCategory.setMenuCategoryGuid("category-guid-hidden");
        inactiveCategory.setMenuId(51L);
        inactiveCategory.setName("Desserts");
        inactiveCategory.setIsActive(false);

        Menu inactiveMenu = new Menu();
        inactiveMenu.setMenuId(51L);
        inactiveMenu.setRestaurantId(11L);
        inactiveMenu.setMenuGuid("menu-guid-2");
        inactiveMenu.setIsActive(true);

        Restaurant activeRestaurant = new Restaurant();
        activeRestaurant.setRestaurantId(10L);
        activeRestaurant.setOwnerUserId(100L);
        activeRestaurant.setIsActive(true);

        Restaurant otherRestaurant = new Restaurant();
        otherRestaurant.setRestaurantId(11L);
        otherRestaurant.setOwnerUserId(101L);
        otherRestaurant.setIsActive(true);

        when(menuCategoryStore.getAllMenuCategories()).thenReturn(List.of(visibleCategory, inactiveCategory));
        when(menuStore.getMenuByMenuId(50L)).thenReturn(activeMenu);
        when(menuStore.getMenuByMenuId(51L)).thenReturn(inactiveMenu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(activeRestaurant);
        when(restaurantStore.getRestaurantById(11L)).thenReturn(otherRestaurant);

        // Act
        List<MenuCategoryResponse> responses = menuCategoryService.getAllMenuCategories(null);

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("category-guid-visible", responses.get(0).getMenuCategoryGuid());
        assertEquals("menu-guid-1", responses.get(0).getMenuGuid());
        assertEquals("Starters", responses.get(0).getName());

        verify(menuCategoryStore, times(1)).getAllMenuCategories();
        verify(menuStore, times(1)).getMenuByMenuId(50L);
        verify(menuStore, times(1)).getMenuByMenuId(51L);
        verify(restaurantStore, times(1)).getRestaurantById(10L);
        verify(restaurantStore, times(1)).getRestaurantById(11L);
    }

    @Test
    void getAllMenuCategories_shouldSkipCategoryWhenMenuIsMissing() {
        // Arrange
        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);
        category.setName("Starters");
        category.setIsActive(true);

        when(menuCategoryStore.getAllMenuCategories()).thenReturn(List.of(category));
        when(menuStore.getMenuByMenuId(50L)).thenReturn(null);

        // Act
        List<MenuCategoryResponse> responses = menuCategoryService.getAllMenuCategories(null);

        // Assert
        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(menuCategoryStore, times(1)).getAllMenuCategories();
        verify(menuStore, times(1)).getMenuByMenuId(50L);
        verify(restaurantStore, never()).getRestaurantById(anyLong());
    }

    @Test
    void getAllMenuCategories_shouldSkipCategoryWhenRestaurantIsMissing() {
        // Arrange
        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);
        category.setName("Starters");
        category.setIsActive(true);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setIsActive(true);

        when(menuCategoryStore.getAllMenuCategories()).thenReturn(List.of(category));
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act
        List<MenuCategoryResponse> responses = menuCategoryService.getAllMenuCategories(null);

        // Assert
        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(restaurantStore, times(1)).getRestaurantById(10L);
    }

    // ==================== updateMenuCategory() tests ====================

    @Test
    void updateMenuCategory_shouldUpdateCategoryForOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        String categoryGuid = "category-guid-1";

        MenuCategory existingCategory = new MenuCategory();
        existingCategory.setMenuCategoryGuid(categoryGuid);
        existingCategory.setMenuId(50L);
        existingCategory.setName("Starters");
        existingCategory.setDescription("Old description");
        existingCategory.setDisplayOrder(1);
        existingCategory.setIsActive(true);

        MenuCategory updatedCategory = new MenuCategory();
        updatedCategory.setMenuCategoryGuid(categoryGuid);
        updatedCategory.setMenuId(50L);
        updatedCategory.setName("Appetizers");
        updatedCategory.setDescription("New description");
        updatedCategory.setDisplayOrder(2);
        updatedCategory.setIsActive(true);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");
        menu.setIsActive(true);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        UpdateMenuCategoryRequest request = new UpdateMenuCategoryRequest();
        request.setName("Appetizers");
        request.setDescription("New description");
        request.setDisplayOrder(2);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        // First call loads the existing category for validation, second call returns the updated category.
        when(menuCategoryStore.getMenuCategoryByGuid(categoryGuid))
                .thenReturn(existingCategory)
                .thenReturn(updatedCategory);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act
        MenuCategoryResponse response = menuCategoryService.updateMenuCategory(categoryGuid, request, authenticatedUser);

        // Assert
        assertNotNull(response);
        assertEquals(categoryGuid, response.getMenuCategoryGuid());
        assertEquals("menu-guid-1", response.getMenuGuid());
        assertEquals("Appetizers", response.getName());
        assertEquals("New description", response.getDescription());
        assertEquals(2, response.getDisplayOrder());
        assertTrue(response.getIsActive());

        // Capture the category passed to the store to verify updated fields and audit user.
        ArgumentCaptor<MenuCategory> categoryCaptor = ArgumentCaptor.forClass(MenuCategory.class);
        verify(menuCategoryStore).updateMenuCategory(categoryCaptor.capture());
        MenuCategory categoryToUpdate = categoryCaptor.getValue();

        assertEquals("Appetizers", categoryToUpdate.getName());
        assertEquals("New description", categoryToUpdate.getDescription());
        assertEquals(2, categoryToUpdate.getDisplayOrder());
        assertEquals(100L, categoryToUpdate.getUpdatedBy());

        verify(menuCategoryStore, times(2)).getMenuCategoryByGuid(categoryGuid);
        verify(menuCategoryStore, times(1)).updateMenuCategory(any(MenuCategory.class));
    }

    @Test
    void updateMenuCategory_shouldNotCheckDuplicateWhenNameIsUnchangedIgnoringCase() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        MenuCategory existingCategory = new MenuCategory();
        existingCategory.setMenuCategoryGuid("category-guid-1");
        existingCategory.setMenuId(50L);
        existingCategory.setName("Starters");
        existingCategory.setIsActive(true);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);
        menu.setMenuGuid("menu-guid-1");

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);

        UpdateMenuCategoryRequest request = new UpdateMenuCategoryRequest();
        request.setName("starters");
        request.setDescription("Updated description");
        request.setDisplayOrder(3);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(existingCategory);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act
        MenuCategoryResponse response = menuCategoryService.updateMenuCategory("category-guid-1", request, authenticatedUser);

        // Assert
        assertNotNull(response);
        assertEquals("category-guid-1", response.getMenuCategoryGuid());
        assertEquals("starters", response.getName());
        assertEquals("Updated description", response.getDescription());
        assertEquals(3, response.getDisplayOrder());

        // The duplicate check is skipped because the name is the same ignoring case.
        verify(menuCategoryStore, never()).menuCategoryExistsByName(anyLong(), anyString());
        verify(menuCategoryStore, times(1)).updateMenuCategory(any(MenuCategory.class));
    }

    @Test
    void updateMenuCategory_shouldThrowForbiddenWhenUserIsNotRestaurantOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(3L);

        UpdateMenuCategoryRequest request = new UpdateMenuCategoryRequest();
        request.setName("Appetizers");
        request.setDisplayOrder(1);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuCategoryService.updateMenuCategory("category-guid-1", request, authenticatedUser));

        assertEquals("Only restaurant owners can manage menu categories", exception.getMessage());

        verify(menuCategoryStore, never()).getMenuCategoryByGuid(anyString());
        verify(menuCategoryStore, never()).updateMenuCategory(any(MenuCategory.class));
    }

    @Test
    void updateMenuCategory_shouldThrowResourceNotFoundWhenCategoryDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        UpdateMenuCategoryRequest request = new UpdateMenuCategoryRequest();
        request.setName("Appetizers");
        request.setDisplayOrder(1);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("missing-category")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.updateMenuCategory("missing-category", request, authenticatedUser));

        assertEquals("Menu category not found", exception.getMessage());

        verify(menuCategoryStore, times(1)).getMenuCategoryByGuid("missing-category");
        verify(menuCategoryStore, never()).updateMenuCategory(any(MenuCategory.class));
    }

    @Test
    void updateMenuCategory_shouldThrowResourceNotFoundWhenMenuDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        MenuCategory existingCategory = new MenuCategory();
        existingCategory.setMenuCategoryGuid("category-guid-1");
        existingCategory.setMenuId(50L);
        existingCategory.setName("Starters");

        UpdateMenuCategoryRequest request = new UpdateMenuCategoryRequest();
        request.setName("Appetizers");
        request.setDisplayOrder(1);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(existingCategory);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.updateMenuCategory("category-guid-1", request, authenticatedUser));

        assertEquals("Menu not found", exception.getMessage());

        verify(restaurantStore, never()).getRestaurantById(anyLong());
        verify(menuCategoryStore, never()).updateMenuCategory(any(MenuCategory.class));
    }

    @Test
    void updateMenuCategory_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        MenuCategory existingCategory = new MenuCategory();
        existingCategory.setMenuCategoryGuid("category-guid-1");
        existingCategory.setMenuId(50L);
        existingCategory.setName("Starters");

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);

        UpdateMenuCategoryRequest request = new UpdateMenuCategoryRequest();
        request.setName("Appetizers");
        request.setDisplayOrder(1);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(existingCategory);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.updateMenuCategory("category-guid-1", request, authenticatedUser));

        assertEquals("Restaurant not found", exception.getMessage());

        verify(menuCategoryStore, never()).updateMenuCategory(any(MenuCategory.class));
    }

    @Test
    void updateMenuCategory_shouldThrowForbiddenWhenOwnerUpdatesAnotherRestaurantCategory() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(2L);

        MenuCategory existingCategory = new MenuCategory();
        existingCategory.setMenuCategoryGuid("category-guid-1");
        existingCategory.setMenuId(50L);
        existingCategory.setName("Starters");

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);

        UpdateMenuCategoryRequest request = new UpdateMenuCategoryRequest();
        request.setName("Appetizers");
        request.setDisplayOrder(1);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(existingCategory);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuCategoryService.updateMenuCategory("category-guid-1", request, authenticatedUser));

        assertEquals("You can only manage categories for your own restaurant", exception.getMessage());

        verify(menuCategoryStore, never()).updateMenuCategory(any(MenuCategory.class));
    }

    @Test
    void updateMenuCategory_shouldThrowBadRequestWhenNewNameAlreadyExists() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        MenuCategory existingCategory = new MenuCategory();
        existingCategory.setMenuCategoryGuid("category-guid-1");
        existingCategory.setMenuId(50L);
        existingCategory.setName("Starters");

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);

        UpdateMenuCategoryRequest request = new UpdateMenuCategoryRequest();
        request.setName("Mains");
        request.setDisplayOrder(1);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(existingCategory);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);
        when(menuCategoryStore.menuCategoryExistsByName(50L, "Mains")).thenReturn(true);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> menuCategoryService.updateMenuCategory("category-guid-1", request, authenticatedUser));

        assertEquals("Category with this name already exists", exception.getMessage());

        verify(menuCategoryStore, times(1)).menuCategoryExistsByName(50L, "Mains");
        verify(menuCategoryStore, never()).updateMenuCategory(any(MenuCategory.class));
    }

    // ==================== updateMenuCategoryStatus() tests ====================

    @Test
    void updateMenuCategoryStatus_shouldUpdateStatusForOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);
        category.setName("Starters");
        category.setIsActive(true);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act
        menuCategoryService.updateMenuCategoryStatus("category-guid-1", false, authenticatedUser);

        // Assert / Verify
        // Confirm exact GUID, status and authenticated user ID are passed to the store.
        verify(menuCategoryStore, times(1)).updateMenuCategoryStatus("category-guid-1", false, 100L);
        verify(menuCategoryStore, times(1)).getMenuCategoryByGuid("category-guid-1");
        verify(menuStore, times(1)).getMenuByMenuId(50L);
        verify(restaurantStore, times(1)).getRestaurantById(10L);
    }

    @Test
    void updateMenuCategoryStatus_shouldThrowForbiddenWhenUserIsNotRestaurantOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(3L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuCategoryService.updateMenuCategoryStatus("category-guid-1", false, authenticatedUser));

        assertEquals("Only restaurant owners can manage menu categories", exception.getMessage());

        verify(menuCategoryStore, never()).getMenuCategoryByGuid(anyString());
        verify(menuCategoryStore, never()).updateMenuCategoryStatus(anyString(), any(Boolean.class), anyLong());
    }

    @Test
    void updateMenuCategoryStatus_shouldThrowResourceNotFoundWhenCategoryDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("missing-category")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.updateMenuCategoryStatus("missing-category", true, authenticatedUser));

        assertEquals("Menu category not found", exception.getMessage());

        verify(menuStore, never()).getMenuByMenuId(anyLong());
        verify(menuCategoryStore, never()).updateMenuCategoryStatus(anyString(), any(Boolean.class), anyLong());
    }

    @Test
    void updateMenuCategoryStatus_shouldThrowResourceNotFoundWhenMenuDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.updateMenuCategoryStatus("category-guid-1", true, authenticatedUser));

        assertEquals("Menu not found", exception.getMessage());

        verify(restaurantStore, never()).getRestaurantById(anyLong());
        verify(menuCategoryStore, never()).updateMenuCategoryStatus(anyString(), any(Boolean.class), anyLong());
    }

    @Test
    void updateMenuCategoryStatus_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuCategoryService.updateMenuCategoryStatus("category-guid-1", true, authenticatedUser));

        assertEquals("Restaurant not found", exception.getMessage());

        verify(menuCategoryStore, never()).updateMenuCategoryStatus(anyString(), any(Boolean.class), anyLong());
    }

    @Test
    void updateMenuCategoryStatus_shouldThrowForbiddenWhenOwnerUpdatesAnotherRestaurantStatus() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(2L);

        MenuCategory category = new MenuCategory();
        category.setMenuCategoryGuid("category-guid-1");
        category.setMenuId(50L);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setRestaurantId(10L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setOwnerUserId(100L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuCategoryStore.getMenuCategoryByGuid("category-guid-1")).thenReturn(category);
        when(menuStore.getMenuByMenuId(50L)).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuCategoryService.updateMenuCategoryStatus("category-guid-1", true, authenticatedUser));

        assertEquals("You can only manage categories for your own restaurant", exception.getMessage());

        verify(menuCategoryStore, never()).updateMenuCategoryStatus(anyString(), any(Boolean.class), anyLong());
    }
}
