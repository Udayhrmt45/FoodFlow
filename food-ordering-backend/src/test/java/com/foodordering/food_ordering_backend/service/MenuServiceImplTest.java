package com.foodordering.food_ordering_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.List;

import com.foodordering.food_ordering_backend.dtos.request.CreateMenuRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateMenuRequest;
import com.foodordering.food_ordering_backend.dtos.response.MenuResponse;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.Menu;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.repo.MenuStore;
import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.impl.MenuServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MenuServiceImplTest {

    @Mock
    private MenuStore menuStore;

    @Mock
    private RestaurantStore restaurantStore;

    @Mock
    private UserStore userStore;

    @InjectMocks
    private MenuServiceImpl menuService;

    // ==================== createMenu() tests ====================

    @Test
    void createMenu_shouldCreateMenuForValidRestaurantOwner() {
        // Arrange
        // This is the logged-in restaurant owner.
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        // This is the request coming from the controller.
        CreateMenuRequest request = new CreateMenuRequest();
        request.setRestaurantGuid("restaurant-guid-1");
        request.setName("Breakfast Menu");
        request.setDescription("Morning items");

        // This is the restaurant that belongs to the logged-in owner.
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);

        // Service checks that the caller is a restaurant owner.
        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        // Service loads the restaurant by GUID from the request.
        when(restaurantStore.getRestaurantByGuid("restaurant-guid-1")).thenReturn(restaurant);
        // Service checks that this restaurant does not already have a menu.
        when(menuStore.menuExistsByRestaurantId(10L)).thenReturn(false);
        // Service saves the menu and gets back the generated menu id.
        when(menuStore.createMenu(any(Menu.class))).thenReturn(55L);

        // Act
        // Call the real service method we want to test.
        MenuResponse response = menuService.createMenu(request, authenticatedUser);

        // Assert
        // Check the response returned to the controller.
        assertNotNull(response);
        assertEquals("Breakfast Menu", response.getName());
        assertEquals("Morning items", response.getDescription());
        assertEquals("restaurant-guid-1", response.getRestaurantGuid());
        assertTrue(response.getIsActive());
        assertNotNull(response.getMenuGuid());
        assertFalse(response.getMenuGuid().contains("-"));

        // Capture the Menu object passed to the store to verify mapped fields.
        ArgumentCaptor<Menu> menuCaptor = ArgumentCaptor.forClass(Menu.class);
        verify(menuStore).createMenu(menuCaptor.capture());
        Menu menuToSave = menuCaptor.getValue();

        // These checks confirm the service mapped request and audit fields correctly.
        assertEquals("Breakfast Menu", menuToSave.getName());
        assertEquals("Morning items", menuToSave.getDescription());
        assertEquals(10L, menuToSave.getRestaurantId());
        assertTrue(menuToSave.getIsActive());
        assertFalse(menuToSave.getIsDeleted());
        assertEquals(100L, menuToSave.getCreatedBy());
        assertEquals(100L, menuToSave.getUpdatedBy());
        assertNotNull(menuToSave.getMenuGuid());
        assertFalse(menuToSave.getMenuGuid().contains("-"));

        // Verify the expected collaborations happened.
        verify(userStore, times(1)).getUserRoleIdByName("RESTAURANT_OWNER");
        verify(restaurantStore, times(1)).getRestaurantByGuid("restaurant-guid-1");
        verify(menuStore, times(1)).menuExistsByRestaurantId(10L);
        verify(menuStore, times(1)).createMenu(any(Menu.class));
    }

    @Test
    void createMenu_shouldThrowForbiddenWhenUserIsNotRestaurantOwner() {
        // Arrange
        // This user has a different role id (not restaurant owner).
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(3L);

        CreateMenuRequest request = new CreateMenuRequest();
        request.setRestaurantGuid("restaurant-guid-1");
        request.setName("Breakfast Menu");

        // Role lookup returns the actual owner role id (2), so 3 does not match.
        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);

        // Act & Assert
        // Service should block non-owners before touching restaurant/menu stores.
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuService.createMenu(request, authenticatedUser));

        assertEquals("Only restaurant owners can manage menus", exception.getMessage());

        // Verify role was checked and nothing else happened.
        verify(userStore, times(1)).getUserRoleIdByName("RESTAURANT_OWNER");
        verify(restaurantStore, never()).getRestaurantByGuid(anyString());
        verify(menuStore, never()).menuExistsByRestaurantId(anyLong());
        verify(menuStore, never()).createMenu(any(Menu.class));
    }

    @Test
    void createMenu_shouldThrowForbiddenWhenOwnerRoleNotConfigured() {
        // Arrange
        // Logged-in user exists, but the system cannot find the RESTAURANT_OWNER role id.
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuRequest request = new CreateMenuRequest();
        request.setRestaurantGuid("restaurant-guid-1");
        request.setName("Breakfast Menu");

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(null);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuService.createMenu(request, authenticatedUser));

        assertEquals("Only restaurant owners can manage menus", exception.getMessage());

        // No store operations should happen when the role check fails.
        verify(restaurantStore, never()).getRestaurantByGuid(anyString());
        verify(menuStore, never()).createMenu(any(Menu.class));
    }

    @Test
    void createMenu_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuRequest request = new CreateMenuRequest();
        request.setRestaurantGuid("missing-restaurant-guid");
        request.setName("Breakfast Menu");

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        // Restaurant lookup returns null to simulate missing restaurant.
        when(restaurantStore.getRestaurantByGuid("missing-restaurant-guid")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.createMenu(request, authenticatedUser));

        assertEquals("Restaurant not found", exception.getMessage());

        // Verify we looked up the restaurant but never tried to create a menu.
        verify(restaurantStore, times(1)).getRestaurantByGuid("missing-restaurant-guid");
        verify(menuStore, never()).menuExistsByRestaurantId(anyLong());
        verify(menuStore, never()).createMenu(any(Menu.class));
    }

    @Test
    void createMenu_shouldThrowForbiddenWhenOwnerCreatesMenuForAnotherRestaurant() {
        // Arrange
        // Logged-in owner is user 100, but restaurant belongs to user 999.
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuRequest request = new CreateMenuRequest();
        request.setRestaurantGuid("restaurant-guid-1");
        request.setName("Breakfast Menu");

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(999L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(restaurantStore.getRestaurantByGuid("restaurant-guid-1")).thenReturn(restaurant);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuService.createMenu(request, authenticatedUser));

        assertEquals("You can only manage your own restaurant menu", exception.getMessage());

        // Ownership failed, so no duplicate check or create should happen.
        verify(menuStore, never()).menuExistsByRestaurantId(anyLong());
        verify(menuStore, never()).createMenu(any(Menu.class));
    }

    @Test
    void createMenu_shouldThrowBadRequestWhenMenuAlreadyExistsForRestaurant() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateMenuRequest request = new CreateMenuRequest();
        request.setRestaurantGuid("restaurant-guid-1");
        request.setName("Breakfast Menu");

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(restaurantStore.getRestaurantByGuid("restaurant-guid-1")).thenReturn(restaurant);
        // Simulate that a menu already exists for this restaurant.
        when(menuStore.menuExistsByRestaurantId(10L)).thenReturn(true);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> menuService.createMenu(request, authenticatedUser));

        assertEquals("Restaurant already has a menu", exception.getMessage());

        // The service should check for duplicates and then stop before creating.
        verify(menuStore, times(1)).menuExistsByRestaurantId(10L);
        verify(menuStore, never()).createMenu(any(Menu.class));
    }

    // ==================== getMenuByGuid() tests ====================

    @Test
    void getMenuByGuid_shouldReturnActiveMenuForPublicUser() {
        // Arrange
        // No authenticated user (public browse).
        AuthenticatedUser authenticatedUser = null;

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);
        menu.setName("Breakfast Menu");
        menu.setDescription("Morning items");
        menu.setIsActive(true);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act
        MenuResponse response = menuService.getMenuByGuid("menu-guid-1", authenticatedUser);

        // Assert
        // Public user should receive the menu when both menu and restaurant are active.
        assertNotNull(response);
        assertEquals("menu-guid-1", response.getMenuGuid());
        assertEquals("restaurant-guid-1", response.getRestaurantGuid());
        assertEquals("Breakfast Menu", response.getName());
        assertEquals("Morning items", response.getDescription());
        assertTrue(response.getIsActive());

        verify(menuStore, times(1)).getMenuByMenuGuid("menu-guid-1");
        verify(restaurantStore, times(1)).getRestaurantById(10L);
        // No role lookups are needed for a public (null) user.
        verifyNoInteractions(userStore);
    }

    @Test
    void getMenuByGuid_shouldThrowResourceNotFoundWhenMenuDoesNotExist() {
        // Arrange
        when(menuStore.getMenuByMenuGuid("missing-menu")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.getMenuByGuid("missing-menu", null));

        assertEquals("Menu not found", exception.getMessage());

        verify(menuStore, times(1)).getMenuByMenuGuid("missing-menu");
        verify(restaurantStore, never()).getRestaurantById(anyLong());
    }

    @Test
    void getMenuByGuid_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);
        menu.setIsActive(true);

        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.getMenuByGuid("menu-guid-1", null));

        assertEquals("Restaurant not found", exception.getMessage());

        verify(restaurantStore, times(1)).getRestaurantById(10L);
    }

    @Test
    void getMenuByGuid_shouldHideInactiveMenuFromPublicUser() {
        // Arrange
        // Menu exists but is inactive; public users should not see it.
        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);
        menu.setIsActive(false);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act & Assert
        // Implementation hides inaccessible menus as "Menu not found".
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.getMenuByGuid("menu-guid-1", null));

        assertEquals("Menu not found", exception.getMessage());
    }

    @Test
    void getMenuByGuid_shouldReturnInactiveMenuForOwner() {
        // Arrange
        // Owner is logged in and owns the restaurant, so they can view inactive menu.
        AuthenticatedUser owner = new AuthenticatedUser();
        owner.setUserId(100L);
        owner.setRoleId(2L);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);
        menu.setName("Breakfast Menu");
        menu.setDescription("Morning items");
        menu.setIsActive(false);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);
        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(userStore.getUserRoleIdByName("ADMIN")).thenReturn(1L);

        // Act
        MenuResponse response = menuService.getMenuByGuid("menu-guid-1", owner);

        // Assert
        assertNotNull(response);
        assertEquals("menu-guid-1", response.getMenuGuid());
        assertFalse(response.getIsActive());

        verify(userStore, times(1)).getUserRoleIdByName("RESTAURANT_OWNER");
        verify(userStore, times(1)).getUserRoleIdByName("ADMIN");
    }

    @Test
    void getMenuByGuid_shouldReturnInactiveMenuForAdmin() {
        // Arrange
        // Admin can view menus regardless of active flags.
        AuthenticatedUser admin = new AuthenticatedUser();
        admin.setUserId(999L);
        admin.setRoleId(1L);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);
        menu.setName("Breakfast Menu");
        menu.setDescription("Morning items");
        menu.setIsActive(false);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(false);

        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);
        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(userStore.getUserRoleIdByName("ADMIN")).thenReturn(1L);

        // Act
        MenuResponse response = menuService.getMenuByGuid("menu-guid-1", admin);

        // Assert
        assertNotNull(response);
        assertEquals("menu-guid-1", response.getMenuGuid());
        assertEquals("Breakfast Menu", response.getName());
    }

    // ==================== getByRestaurantGuid() tests ====================

    @Test
    void getByRestaurantGuid_shouldReturnMenuForValidRestaurant() {
        // Arrange
        AuthenticatedUser authenticatedUser = null;

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);
        menu.setName("Breakfast Menu");
        menu.setDescription("Morning items");
        menu.setIsActive(true);

        when(restaurantStore.getRestaurantByGuid("restaurant-guid-1")).thenReturn(restaurant);
        when(menuStore.getMenuByRestaurantId(10L)).thenReturn(menu);

        // Act
        MenuResponse response = menuService.getByRestaurantGuid("restaurant-guid-1", authenticatedUser);

        // Assert
        assertNotNull(response);
        assertEquals("menu-guid-1", response.getMenuGuid());
        assertEquals("restaurant-guid-1", response.getRestaurantGuid());
        assertEquals("Breakfast Menu", response.getName());

        // Verify correct store methods and arguments were used.
        verify(restaurantStore, times(1)).getRestaurantByGuid("restaurant-guid-1");
        verify(menuStore, times(1)).getMenuByRestaurantId(10L);
    }

    @Test
    void getByRestaurantGuid_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        when(restaurantStore.getRestaurantByGuid("missing-restaurant")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.getByRestaurantGuid("missing-restaurant", null));

        assertEquals("Restaurant not found", exception.getMessage());

        verify(restaurantStore, times(1)).getRestaurantByGuid("missing-restaurant");
        verify(menuStore, never()).getMenuByRestaurantId(anyLong());
    }

    @Test
    void getByRestaurantGuid_shouldThrowResourceNotFoundWhenMenuDoesNotExist() {
        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        when(restaurantStore.getRestaurantByGuid("restaurant-guid-1")).thenReturn(restaurant);
        when(menuStore.getMenuByRestaurantId(10L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.getByRestaurantGuid("restaurant-guid-1", null));

        assertEquals("Menu not found", exception.getMessage());

        verify(menuStore, times(1)).getMenuByRestaurantId(10L);
    }

    @Test
    void getByRestaurantGuid_shouldHideInactiveMenuFromPublicUser() {
        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);
        menu.setIsActive(false);

        when(restaurantStore.getRestaurantByGuid("restaurant-guid-1")).thenReturn(restaurant);
        when(menuStore.getMenuByRestaurantId(10L)).thenReturn(menu);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.getByRestaurantGuid("restaurant-guid-1", null));

        assertEquals("Menu not found", exception.getMessage());
    }

    // ==================== getAllMenus() tests ====================

    @Test
    void getAllMenus_shouldReturnOnlyVisibleMenusForPublicUser() {
        // Arrange
        // Two menus: one visible (active restaurant+menu), one hidden (inactive menu).
        Menu visibleMenu = new Menu();
        visibleMenu.setMenuId(50L);
        visibleMenu.setMenuGuid("menu-guid-visible");
        visibleMenu.setRestaurantId(10L);
        visibleMenu.setName("Visible Menu");
        visibleMenu.setDescription("Shown");
        visibleMenu.setIsActive(true);

        Menu hiddenMenu = new Menu();
        hiddenMenu.setMenuId(51L);
        hiddenMenu.setMenuGuid("menu-guid-hidden");
        hiddenMenu.setRestaurantId(11L);
        hiddenMenu.setName("Hidden Menu");
        hiddenMenu.setDescription("Not shown");
        hiddenMenu.setIsActive(false);

        Restaurant visibleRestaurant = new Restaurant();
        visibleRestaurant.setRestaurantId(10L);
        visibleRestaurant.setRestaurantGuid("restaurant-guid-1");
        visibleRestaurant.setOwnerUserId(100L);
        visibleRestaurant.setIsActive(true);

        Restaurant hiddenRestaurant = new Restaurant();
        hiddenRestaurant.setRestaurantId(11L);
        hiddenRestaurant.setRestaurantGuid("restaurant-guid-2");
        hiddenRestaurant.setOwnerUserId(101L);
        hiddenRestaurant.setIsActive(true);

        when(menuStore.getAllMenus()).thenReturn(List.of(visibleMenu, hiddenMenu));
        when(restaurantStore.getRestaurantById(10L)).thenReturn(visibleRestaurant);
        when(restaurantStore.getRestaurantById(11L)).thenReturn(hiddenRestaurant);

        // Act
        List<MenuResponse> responses = menuService.getAllMenus(null);

        // Assert
        // Only the active menu from an active restaurant should be returned.
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("menu-guid-visible", responses.get(0).getMenuGuid());
        assertEquals("restaurant-guid-1", responses.get(0).getRestaurantGuid());
        assertEquals("Visible Menu", responses.get(0).getName());

        verify(menuStore, times(1)).getAllMenus();
        verify(restaurantStore, times(1)).getRestaurantById(10L);
        verify(restaurantStore, times(1)).getRestaurantById(11L);
    }

    @Test
    void getAllMenus_shouldSkipMenuWhenRestaurantIsMissing() {
        // Arrange
        // Menu points to a restaurant that no longer exists; service should skip it.
        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);
        menu.setName("Orphan Menu");
        menu.setIsActive(true);

        when(menuStore.getAllMenus()).thenReturn(List.of(menu));
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act
        List<MenuResponse> responses = menuService.getAllMenus(null);

        // Assert
        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(menuStore, times(1)).getAllMenus();
        verify(restaurantStore, times(1)).getRestaurantById(10L);
    }

    // ==================== updateMenu() tests ====================

    @Test
    void updateMenu_shouldUpdateMenuForOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        String menuGuid = "menu-guid-1";

        Menu existingMenu = new Menu();
        existingMenu.setMenuId(50L);
        existingMenu.setMenuGuid(menuGuid);
        existingMenu.setRestaurantId(10L);
        existingMenu.setName("Old Name");
        existingMenu.setIsActive(true);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);
        restaurant.setIsActive(true);

        UpdateMenuRequest request = new UpdateMenuRequest();
        request.setName("New Name");
        request.setDescription("New Description");

        // Menu returned when updateMenu() calls getMenuByGuid() at the end.
        Menu updatedMenu = new Menu();
        updatedMenu.setMenuId(50L);
        updatedMenu.setMenuGuid(menuGuid);
        updatedMenu.setRestaurantId(10L);
        updatedMenu.setName("New Name");
        updatedMenu.setDescription("New Description");
        updatedMenu.setIsActive(true);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(userStore.getUserRoleIdByName("ADMIN")).thenReturn(1L);
        // First call: ownership check in updateMenu. Second call: getMenuByGuid() after update.
        when(menuStore.getMenuByMenuGuid(menuGuid)).thenReturn(existingMenu).thenReturn(updatedMenu);
        // First call: ownership check in updateMenu. Second call: getMenuByGuid() after update.
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant).thenReturn(restaurant);

        // Act
        MenuResponse response = menuService.updateMenu(menuGuid, request, authenticatedUser);

        // Assert
        assertNotNull(response);
        assertEquals(menuGuid, response.getMenuGuid());
        assertEquals("restaurant-guid-1", response.getRestaurantGuid());
        assertEquals("New Name", response.getName());
        assertEquals("New Description", response.getDescription());

        // Capture the menu sent to the store to verify mapping and audit field.
        ArgumentCaptor<Menu> menuCaptor = ArgumentCaptor.forClass(Menu.class);
        verify(menuStore).updateMenu(menuCaptor.capture());
        Menu menuToUpdate = menuCaptor.getValue();

        assertEquals(menuGuid, menuToUpdate.getMenuGuid());
        assertEquals("New Name", menuToUpdate.getName());
        assertEquals("New Description", menuToUpdate.getDescription());
        assertEquals(100L, menuToUpdate.getUpdatedBy());

        // Verify expected collaborations.
        verify(menuStore, times(2)).getMenuByMenuGuid(menuGuid);
        verify(restaurantStore, times(2)).getRestaurantById(10L);
        verify(menuStore, times(1)).updateMenu(any(Menu.class));
    }

    @Test
    void updateMenu_shouldThrowForbiddenWhenUserIsNotRestaurantOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(3L);

        UpdateMenuRequest request = new UpdateMenuRequest();
        request.setName("New Name");

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuService.updateMenu("menu-guid-1", request, authenticatedUser));

        assertEquals("Only restaurant owners can manage menus", exception.getMessage());

        verify(menuStore, never()).getMenuByMenuGuid(anyString());
        verify(menuStore, never()).updateMenu(any(Menu.class));
    }

    @Test
    void updateMenu_shouldThrowResourceNotFoundWhenMenuDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        UpdateMenuRequest request = new UpdateMenuRequest();
        request.setName("New Name");

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("missing-menu")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.updateMenu("missing-menu", request, authenticatedUser));

        assertEquals("Menu not found", exception.getMessage());

        verify(menuStore, times(1)).getMenuByMenuGuid("missing-menu");
        verify(menuStore, never()).updateMenu(any(Menu.class));
    }

    @Test
    void updateMenu_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        Menu existingMenu = new Menu();
        existingMenu.setMenuId(50L);
        existingMenu.setMenuGuid("menu-guid-1");
        existingMenu.setRestaurantId(10L);

        UpdateMenuRequest request = new UpdateMenuRequest();
        request.setName("New Name");

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(existingMenu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.updateMenu("menu-guid-1", request, authenticatedUser));

        assertEquals("Restaurant not found", exception.getMessage());

        verify(menuStore, never()).updateMenu(any(Menu.class));
    }

    @Test
    void updateMenu_shouldThrowForbiddenWhenOwnerUpdatesAnotherRestaurantMenu() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(2L);

        Menu existingMenu = new Menu();
        existingMenu.setMenuId(50L);
        existingMenu.setMenuGuid("menu-guid-1");
        existingMenu.setRestaurantId(10L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L); // different owner

        UpdateMenuRequest request = new UpdateMenuRequest();
        request.setName("New Name");

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(existingMenu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuService.updateMenu("menu-guid-1", request, authenticatedUser));

        assertEquals("You can only manage your own restaurant menu", exception.getMessage());

        verify(menuStore, never()).updateMenu(any(Menu.class));
    }

    // ==================== updateStatus() tests ====================

    @Test
    void updateStatus_shouldUpdateStatusForOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act
        menuService.updateStatus("menu-guid-1", false, authenticatedUser);

        // Assert / Verify
        // Verify the store was called with the exact GUID, status and user id.
        verify(menuStore, times(1)).updateMenuStatus("menu-guid-1", false, 100L);
        verify(menuStore, times(1)).getMenuByMenuGuid("menu-guid-1");
        verify(restaurantStore, times(1)).getRestaurantById(10L);
    }

    @Test
    void updateStatus_shouldThrowForbiddenWhenUserIsNotRestaurantOwner() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(3L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuService.updateStatus("menu-guid-1", false, authenticatedUser));

        assertEquals("Only restaurant owners can manage menus", exception.getMessage());

        verify(menuStore, never()).getMenuByMenuGuid(anyString());
        verify(menuStore, never()).updateMenuStatus(anyString(), any(Boolean.class), anyLong());
    }

    @Test
    void updateStatus_shouldThrowResourceNotFoundWhenMenuDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("missing-menu")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.updateStatus("missing-menu", true, authenticatedUser));

        assertEquals("Menu not found", exception.getMessage());

        verify(menuStore, never()).updateMenuStatus(anyString(), any(Boolean.class), anyLong());
    }

    @Test
    void updateStatus_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> menuService.updateStatus("menu-guid-1", true, authenticatedUser));

        assertEquals("Restaurant not found", exception.getMessage());

        verify(menuStore, never()).updateMenuStatus(anyString(), any(Boolean.class), anyLong());
    }

    @Test
    void updateStatus_shouldThrowForbiddenWhenOwnerUpdatesAnotherRestaurantMenu() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(2L);

        Menu menu = new Menu();
        menu.setMenuId(50L);
        menu.setMenuGuid("menu-guid-1");
        menu.setRestaurantId(10L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(10L);
        restaurant.setRestaurantGuid("restaurant-guid-1");
        restaurant.setOwnerUserId(100L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(menuStore.getMenuByMenuGuid("menu-guid-1")).thenReturn(menu);
        when(restaurantStore.getRestaurantById(10L)).thenReturn(restaurant);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> menuService.updateStatus("menu-guid-1", true, authenticatedUser));

        assertEquals("You can only manage your own restaurant menu", exception.getMessage());

        verify(menuStore, never()).updateMenuStatus(anyString(), any(Boolean.class), anyLong());
    }
}
