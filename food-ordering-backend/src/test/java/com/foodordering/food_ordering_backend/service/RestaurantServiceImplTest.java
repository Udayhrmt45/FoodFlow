
package com.foodordering.food_ordering_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.time.LocalTime;
import java.util.List;

import com.foodordering.food_ordering_backend.dtos.request.CreateRestaurantRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateRestaurantRequest;
import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.repo.FoodCategoryStore;
import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.service.impl.RestaurantServiceImpl;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceImplTest {

    @Mock
    private RestaurantStore restaurantStore;

    @Mock
    private UserStore userStore;

    @Mock
    private FoodCategoryStore foodCategoryStore;

    @InjectMocks
    private RestaurantServiceImpl restaurantService;

    @Test
    void getAllRestaurants_shouldReturnRestaurants() {

        // Arrange
        Restaurant restaurant = new Restaurant();

        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setName("Food Paradise");
        restaurant.setCity("Bengaluru");
        restaurant.setIsActive(true);

        List<Restaurant> restaurants = List.of(restaurant);

        when(restaurantStore.getFilteredRestaurants(
                "Bengaluru", null, null))
                .thenReturn(restaurants);

        // Act
        List<RestaurantResponse> result = restaurantService.getAllRestaurants(
                "Bengaluru", null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        assertEquals(
                "Food Paradise",
                result.get(0).getName());

        assertEquals(
                "Bengaluru",
                result.get(0).getCity());

        verify(restaurantStore, times(1))
                .getFilteredRestaurants(
                        "Bengaluru", null, null);
    }

    @Test
    void getAllRestaurants_shouldTrimSearchParameters() {

        // Arrange
        when(restaurantStore.getFilteredRestaurants(
                "Bengaluru", null, "Pizza"))
                .thenReturn(List.of());

        // Act
        List<RestaurantResponse> result = restaurantService.getAllRestaurants(
                " Bengaluru ",
                null,
                " Pizza ");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(restaurantStore, times(1))
                .getFilteredRestaurants(
                        "Bengaluru", null, "Pizza");
    }

    @Test
    void getAllRestaurants_shouldThrowExceptionForInvalidCategory() {

        // Arrange
        String invalidCategoryGuid = "invalid-category";

        when(foodCategoryStore.getFoodCategoryByGuid(
                invalidCategoryGuid))
                .thenReturn(null);

        // Act and Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> restaurantService.getAllRestaurants(
                        null,
                        invalidCategoryGuid,
                        null));

        verify(foodCategoryStore, times(1))
                .getFoodCategoryByGuid(invalidCategoryGuid);

        verifyNoInteractions(restaurantStore);
    }

    @Test
    void getMyRestaurant_shouldReturnRestaurantForOwner() {

        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setOwnerUserId(100L);
        restaurant.setName("Food Paradise");
        restaurant.setCity("Bengaluru");
        restaurant.setIsActive(true);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER"))
                .thenReturn(2L);

        when(restaurantStore.getRestaurantByOwnerUserId(100L))
                .thenReturn(restaurant);

        // Act
        RestaurantResponse response = restaurantService.getMyRestaurant(authenticatedUser);

        // Assert
        assertNotNull(response);
        assertEquals("restaurant123", response.getRestaurantGuid());
        assertEquals("Food Paradise", response.getName());
        assertEquals("Bengaluru", response.getCity());

        verify(restaurantStore, times(1))
                .getRestaurantByOwnerUserId(100L);
    }

    @Test
    void getMyRestaurant_shouldThrowForbiddenExceptionForNonOwner() {

        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(3L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER"))
                .thenReturn(2L);

        // Act and Assert
        assertThrows(
                ForbiddenException.class,
                () -> restaurantService.getMyRestaurant(authenticatedUser));

        verify(restaurantStore, never())
                .getRestaurantByOwnerUserId(anyLong());
    }

    @Test
    void getMyRestaurant_shouldThrowExceptionWhenRestaurantDoesNotExist() {

        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER"))
                .thenReturn(2L);

        when(restaurantStore.getRestaurantByOwnerUserId(100L))
                .thenReturn(null);

        // Act and Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> restaurantService.getMyRestaurant(authenticatedUser));

        verify(restaurantStore, times(1))
                .getRestaurantByOwnerUserId(100L);
    }

    @Test
    void getRestaurantByGuid_shouldReturnActiveRestaurantForGuest() {

        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setOwnerUserId(100L);
        restaurant.setName("Food Paradise");
        restaurant.setCity("Bengaluru");
        restaurant.setIsActive(true);

        when(restaurantStore.getRestaurantByGuid("restaurant123"))
                .thenReturn(restaurant);

        // Act
        RestaurantResponse response = restaurantService.getRestaurantByGuid("restaurant123", null);

        // Assert
        assertNotNull(response);
        assertEquals("Food Paradise", response.getName());
        assertEquals(true, response.getIsActive());

        verify(restaurantStore).getRestaurantByGuid("restaurant123");
    }

    @Test
    void getRestaurantByGuid_shouldThrowExceptionForInactiveRestaurantGuest() {

        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setOwnerUserId(100L);
        restaurant.setName("Food Paradise");
        restaurant.setIsActive(false);

        when(restaurantStore.getRestaurantByGuid("restaurant123"))
                .thenReturn(restaurant);

        // Act and Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> restaurantService.getRestaurantByGuid("restaurant123", null));
    }

    @Test
    void getRestaurantByGuid_shouldThrowExceptionForInactiveRestaurantCustomer() {

        // Arrange
        AuthenticatedUser customer = new AuthenticatedUser();
        customer.setUserId(200L);
        customer.setRoleId(3L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setOwnerUserId(100L);
        restaurant.setName("Food Paradise");
        restaurant.setIsActive(false);

        when(restaurantStore.getRestaurantByGuid("restaurant123"))
                .thenReturn(restaurant);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER"))
                .thenReturn(2L);

        when(userStore.getUserRoleIdByName("ADMIN"))
                .thenReturn(1L);

        // Act and Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> restaurantService.getRestaurantByGuid("restaurant123", customer));
    }

    @Test
    void getRestaurantByGuid_shouldReturnInactiveRestaurantForAdmin() {

        // Arrange
        AuthenticatedUser admin = new AuthenticatedUser();
        admin.setUserId(300L);
        admin.setRoleId(1L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setOwnerUserId(100L);
        restaurant.setName("Food Paradise");
        restaurant.setIsActive(false);

        when(restaurantStore.getRestaurantByGuid("restaurant123"))
                .thenReturn(restaurant);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER"))
                .thenReturn(2L);

        when(userStore.getUserRoleIdByName("ADMIN"))
                .thenReturn(1L);

        // Act
        RestaurantResponse response = restaurantService.getRestaurantByGuid("restaurant123", admin);

        // Assert
        assertNotNull(response);
        assertEquals("Food Paradise", response.getName());
        assertEquals(false, response.getIsActive());
    }

    @Test
    void getRestaurantByGuid_shouldReturnInactiveRestaurantForOwner() {

        // Arrange
        AuthenticatedUser owner = new AuthenticatedUser();
        owner.setUserId(100L);
        owner.setRoleId(2L);

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setOwnerUserId(100L);
        restaurant.setName("Food Paradise");
        restaurant.setIsActive(false);

        when(restaurantStore.getRestaurantByGuid("restaurant123"))
                .thenReturn(restaurant);

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER"))
                .thenReturn(2L);

        when(userStore.getUserRoleIdByName("ADMIN"))
                .thenReturn(1L);

        // Act
        RestaurantResponse response = restaurantService.getRestaurantByGuid("restaurant123", owner);

        // Assert
        assertNotNull(response);
        assertEquals("Food Paradise", response.getName());
        assertEquals(false, response.getIsActive());
    }

    @Test
    void getRestaurantByGuid_shouldThrowExceptionWhenRestaurantDoesNotExist() {

        // Arrange
        when(restaurantStore.getRestaurantByGuid("invalidGuid"))
                .thenReturn(null);

        // Act and Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> restaurantService.getRestaurantByGuid("invalidGuid", null));
    }

    @Test
    void getRestaurantsByCity_shouldReturnRestaurantsForValidCity() {

        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setName("Food Paradise");
        restaurant.setCity("Bengaluru");
        restaurant.setIsActive(true);

        when(restaurantStore.getByCity("Bengaluru"))
                .thenReturn(List.of(restaurant));

        // Act
        List<RestaurantResponse> response = restaurantService.getRestaurantsByCity("Bengaluru");

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("Food Paradise", response.get(0).getName());
        assertEquals("Bengaluru", response.get(0).getCity());

        verify(restaurantStore, times(1))
                .getByCity("Bengaluru");
    }

    @Test
    void getRestaurantsByCity_shouldTrimCityName() {

        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setName("Food Paradise");
        restaurant.setCity("Bengaluru");
        restaurant.setIsActive(true);

        when(restaurantStore.getByCity("Bengaluru"))
                .thenReturn(List.of(restaurant));

        // Act
        List<RestaurantResponse> response = restaurantService.getRestaurantsByCity(" Bengaluru ");

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());

        verify(restaurantStore, times(1))
                .getByCity("Bengaluru");
    }

    @Test
    void getRestaurantsByCity_shouldThrowExceptionForMissingCity() {

        // Act and Assert: Null city
        assertThrows(
                BadRequestException.class,
                () -> restaurantService.getRestaurantsByCity(null));

        // Act and Assert: Blank city
        assertThrows(
                BadRequestException.class,
                () -> restaurantService.getRestaurantsByCity("   "));

        // Store should never be called
        verify(restaurantStore, never()).getByCity(anyString());
    }

    // ==================== createRestaurant() tests ====================

    @Test
    void createRestaurant_shouldCreateRestaurantForValidOwner() {
        // Arrange
        // This simulates a logged-in user who has the RESTAURANT_OWNER role.
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        // This is the incoming request payload from the controller.
        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setName("Food Paradise");
        request.setDescription("Tasty food");
        request.setImageUrl("http://img.test/food.jpg");
        request.setPhone("9876543210");
        request.setEmail("owner@food.com");
        request.setAddressLine1("123 Main Street");
        request.setAddressLine2("Near Park");
        request.setCity("Bengaluru");
        request.setState("Karnataka");
        request.setPinCode("560001");
        request.setOpeningTime(LocalTime.of(9, 0));
        request.setClosingTime(LocalTime.of(22, 0));

        // The service asks the user store for the role id of RESTAURANT_OWNER.
        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        // The service checks if this owner already has a restaurant.
        when(restaurantStore.restaurantExistsByOwnerUserId(100L)).thenReturn(false);
        // The service saves the restaurant and gets back a generated DB id.
        when(restaurantStore.createRestaurant(any(Restaurant.class))).thenReturn(10L);

        // After saving, the service tries to fetch the saved restaurant by the generated GUID.
        // We return a restaurant object to simulate a successful fetch from DB.
        Restaurant savedRestaurant = new Restaurant();
        savedRestaurant.setRestaurantId(10L);
        savedRestaurant.setRestaurantGuid("generated-guid");
        savedRestaurant.setOwnerUserId(100L);
        savedRestaurant.setName("Food Paradise");
        savedRestaurant.setDescription("Tasty food");
        savedRestaurant.setImageUrl("http://img.test/food.jpg");
        savedRestaurant.setPhone("9876543210");
        savedRestaurant.setEmail("owner@food.com");
        savedRestaurant.setAddressLine1("123 Main Street");
        savedRestaurant.setAddressLine2("Near Park");
        savedRestaurant.setCity("Bengaluru");
        savedRestaurant.setState("Karnataka");
        savedRestaurant.setPinCode("560001");
        savedRestaurant.setOpeningTime(LocalTime.of(9, 0));
        savedRestaurant.setClosingTime(LocalTime.of(22, 0));
        savedRestaurant.setApprovalStatus("PENDING");
        savedRestaurant.setIsActive(true);
        when(restaurantStore.getRestaurantByGuid(anyString())).thenReturn(savedRestaurant);

        // Act
        // We call the actual service method under test.
        RestaurantResponse response = restaurantService.createRestaurant(request, authenticatedUser);

        // Assert
        // We verify the response returned to the controller has the expected values.
        assertNotNull(response);
        assertEquals("generated-guid", response.getRestaurantGuid());
        assertEquals(100L, response.getOwnerUserId());
        assertEquals("Food Paradise", response.getName());
        assertEquals("Bengaluru", response.getCity());
        assertEquals("PENDING", response.getApprovalStatus());
        assertTrue(response.getIsActive());

        // Capture the Restaurant object passed to the store to verify important fields.
        ArgumentCaptor<Restaurant> restaurantCaptor = ArgumentCaptor.forClass(Restaurant.class);
        verify(restaurantStore).createRestaurant(restaurantCaptor.capture());
        Restaurant restaurantToSave = restaurantCaptor.getValue();

        // These assertions ensure the service maps request + authenticated user correctly.
        assertEquals(100L, restaurantToSave.getOwnerUserId());
        assertEquals("Food Paradise", restaurantToSave.getName());
        assertEquals("owner@food.com", restaurantToSave.getEmail());
        assertEquals(LocalTime.of(9, 0), restaurantToSave.getOpeningTime());
        assertEquals(LocalTime.of(22, 0), restaurantToSave.getClosingTime());
        assertTrue(restaurantToSave.getIsActive());
        assertFalse(restaurantToSave.getIsDeleted());
        assertEquals(100L, restaurantToSave.getCreatedBy());
        assertEquals(100L, restaurantToSave.getUpdatedBy());
        assertNotNull(restaurantToSave.getRestaurantGuid());
        assertFalse(restaurantToSave.getRestaurantGuid().contains("-"));

        // Mockito verifications: make sure the right collaborations happened.
        verify(userStore, times(1)).getUserRoleIdByName("RESTAURANT_OWNER");
        verify(restaurantStore, times(1)).restaurantExistsByOwnerUserId(100L);
        verify(restaurantStore, times(1)).createRestaurant(any(Restaurant.class));
        verify(restaurantStore, times(1)).getRestaurantByGuid(restaurantToSave.getRestaurantGuid());
    }

    @Test
    void createRestaurant_shouldReturnMappedRestaurantWhenFetchAfterCreateReturnsNull() {
        // Arrange
        // Logged-in restaurant owner.
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        // Minimal valid request (timings are valid because opening is before closing).
        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setName("Food Paradise");
        request.setDescription("Tasty food");
        request.setImageUrl("http://img.test/food.jpg");
        request.setPhone("9876543210");
        request.setEmail("owner@food.com");
        request.setAddressLine1("123 Main Street");
        request.setAddressLine2("Near Park");
        request.setCity("Bengaluru");
        request.setState("Karnataka");
        request.setPinCode("560001");
        request.setOpeningTime(LocalTime.of(9, 0));
        request.setClosingTime(LocalTime.of(22, 0));

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(restaurantStore.restaurantExistsByOwnerUserId(100L)).thenReturn(false);
        when(restaurantStore.createRestaurant(any(Restaurant.class))).thenReturn(55L);
        // This simulates the fallback branch: DB fetch by GUID returns null.
        when(restaurantStore.getRestaurantByGuid(anyString())).thenReturn(null);

        // Act
        RestaurantResponse response = restaurantService.createRestaurant(request, authenticatedUser);

        // Assert
        // Even when the follow-up fetch returns null, service should still return a response
        // using the restaurant object it built (with the generated id set).
        assertNotNull(response);
        assertEquals("Food Paradise", response.getName());
        assertEquals(100L, response.getOwnerUserId());
        assertEquals("Bengaluru", response.getCity());
        assertTrue(response.getIsActive());

        // Verify the service still saved the restaurant and attempted the follow-up fetch.
        verify(restaurantStore, times(1)).createRestaurant(any(Restaurant.class));
        verify(restaurantStore, times(1)).getRestaurantByGuid(anyString());
    }

    @Test
    void createRestaurant_shouldThrowBadRequestWhenOwnerRoleNotFound() {
        // Arrange
        // Authenticated user exists, but the system cannot find the RESTAURANT_OWNER role id.
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setOpeningTime(LocalTime.of(9, 0));
        request.setClosingTime(LocalTime.of(22, 0));

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(null);

        // Act & Assert
        // The service should stop with a BadRequestException as per actual implementation.
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> restaurantService.createRestaurant(request, authenticatedUser));

        assertEquals("Restaurant owner role not found", exception.getMessage());

        // Because role lookup failed first, no restaurant-store calls should happen.
        verify(userStore, times(1)).getUserRoleIdByName("RESTAURANT_OWNER");
        verify(restaurantStore, never()).restaurantExistsByOwnerUserId(anyLong());
        verify(restaurantStore, never()).createRestaurant(any(Restaurant.class));
        verify(restaurantStore, never()).getRestaurantByGuid(anyString());
    }

    @Test
    void createRestaurant_shouldThrowBadRequestForNonOwnerRole() {
        // Arrange
        // User is authenticated but has a different role id (not restaurant owner).
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L);
        authenticatedUser.setRoleId(3L); // e.g. customer

        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setOpeningTime(LocalTime.of(9, 0));
        request.setClosingTime(LocalTime.of(22, 0));

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> restaurantService.createRestaurant(request, authenticatedUser));

        assertEquals("Only restaurant owners can register a restaurant", exception.getMessage());

        // Role was checked, but no further store operations should happen for a non-owner.
        verify(userStore, times(1)).getUserRoleIdByName("RESTAURANT_OWNER");
        verify(restaurantStore, never()).restaurantExistsByOwnerUserId(anyLong());
        verify(restaurantStore, never()).createRestaurant(any(Restaurant.class));
    }

    @Test
    void createRestaurant_shouldThrowBadRequestWhenOwnerAlreadyHasRestaurant() {
        // Arrange
        // Valid restaurant owner who already owns a restaurant.
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setOpeningTime(LocalTime.of(9, 0));
        request.setClosingTime(LocalTime.of(22, 0));

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(restaurantStore.restaurantExistsByOwnerUserId(100L)).thenReturn(true);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> restaurantService.createRestaurant(request, authenticatedUser));

        assertEquals("You already have a restaurant registered", exception.getMessage());

        // Service should check existence and then stop before creating anything.
        verify(restaurantStore, times(1)).restaurantExistsByOwnerUserId(100L);
        verify(restaurantStore, never()).createRestaurant(any(Restaurant.class));
        verify(restaurantStore, never()).getRestaurantByGuid(anyString());
    }

    @Test
    void createRestaurant_shouldThrowBadRequestWhenOpeningTimeIsNotBeforeClosingTime() {
        // Arrange
        // Valid owner with no existing restaurant, but invalid timings (equal times).
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setName("Food Paradise");
        request.setPhone("9876543210");
        request.setEmail("owner@food.com");
        request.setAddressLine1("123 Main Street");
        request.setCity("Bengaluru");
        request.setState("Karnataka");
        request.setPinCode("560001");
        // Equal times are invalid because implementation requires openingTime.isBefore(closingTime).
        request.setOpeningTime(LocalTime.of(10, 0));
        request.setClosingTime(LocalTime.of(10, 0));

        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(restaurantStore.restaurantExistsByOwnerUserId(100L)).thenReturn(false);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> restaurantService.createRestaurant(request, authenticatedUser));

        assertEquals("Opening time must be before closing time", exception.getMessage());

        // Validation failed, so the store must not create a restaurant.
        verify(restaurantStore, never()).createRestaurant(any(Restaurant.class));
        verify(restaurantStore, never()).getRestaurantByGuid(anyString());
    }

    // ==================== updateRestaurant() tests ====================

    @Test
    void updateRestaurant_shouldUpdateRestaurantForOwner() {
        // Arrange
        // Authenticated owner who owns the restaurant being updated.
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        String restaurantGuid = "restaurant-guid-123";

        // Existing restaurant from DB - used for existence and ownership checks.
        Restaurant existingRestaurant = new Restaurant();
        existingRestaurant.setRestaurantGuid(restaurantGuid);
        existingRestaurant.setOwnerUserId(100L);
        existingRestaurant.setName("Old Name");
        existingRestaurant.setIsActive(true);

        // Request with the new values.
        UpdateRestaurantRequest request = new UpdateRestaurantRequest();
        request.setName("New Name");
        request.setDescription("Updated description");
        request.setImageUrl("http://img.test/new.jpg");
        request.setPhone("9999999999");
        request.setEmail("new@food.com");
        request.setAddressLine1("456 New Street");
        request.setAddressLine2("Suite 2");
        request.setCity("Mysuru");
        request.setState("Karnataka");
        request.setPinCode("570001");
        request.setOpeningTime(LocalTime.of(8, 0));
        request.setClosingTime(LocalTime.of(21, 0));

        // Restaurant returned after update (used by getRestaurantByGuid at the end).
        Restaurant updatedRestaurant = new Restaurant();
        updatedRestaurant.setRestaurantGuid(restaurantGuid);
        updatedRestaurant.setOwnerUserId(100L);
        updatedRestaurant.setName("New Name");
        updatedRestaurant.setDescription("Updated description");
        updatedRestaurant.setImageUrl("http://img.test/new.jpg");
        updatedRestaurant.setPhone("9999999999");
        updatedRestaurant.setEmail("new@food.com");
        updatedRestaurant.setAddressLine1("456 New Street");
        updatedRestaurant.setAddressLine2("Suite 2");
        updatedRestaurant.setCity("Mysuru");
        updatedRestaurant.setState("Karnataka");
        updatedRestaurant.setPinCode("570001");
        updatedRestaurant.setOpeningTime(LocalTime.of(8, 0));
        updatedRestaurant.setClosingTime(LocalTime.of(21, 0));
        updatedRestaurant.setIsActive(true);

        // First call: existence/ownership check. Second call: return value from getRestaurantByGuid().
        when(restaurantStore.getRestaurantByGuid(restaurantGuid))
                .thenReturn(existingRestaurant)
                .thenReturn(updatedRestaurant);
        // getRestaurantByGuid(...) looks up roles when authenticatedUser is not null.
        when(userStore.getUserRoleIdByName("RESTAURANT_OWNER")).thenReturn(2L);
        when(userStore.getUserRoleIdByName("ADMIN")).thenReturn(1L);

        // Act
        RestaurantResponse response = restaurantService.updateRestaurant(restaurantGuid, request, authenticatedUser);

        // Assert
        // Response should reflect the updated restaurant returned by the store.
        assertNotNull(response);
        assertEquals(restaurantGuid, response.getRestaurantGuid());
        assertEquals("New Name", response.getName());
        assertEquals("Mysuru", response.getCity());
        assertEquals("9999999999", response.getPhone());

        // Capture the Restaurant object sent to store.updateRestaurant(...) to verify mapping.
        ArgumentCaptor<Restaurant> restaurantCaptor = ArgumentCaptor.forClass(Restaurant.class);
        verify(restaurantStore).updateRestaurant(restaurantCaptor.capture());
        Restaurant restaurantToUpdate = restaurantCaptor.getValue();

        assertEquals(restaurantGuid, restaurantToUpdate.getRestaurantGuid());
        assertEquals("New Name", restaurantToUpdate.getName());
        assertEquals("Updated description", restaurantToUpdate.getDescription());
        assertEquals("http://img.test/new.jpg", restaurantToUpdate.getImageUrl());
        assertEquals("9999999999", restaurantToUpdate.getPhone());
        assertEquals("new@food.com", restaurantToUpdate.getEmail());
        assertEquals("456 New Street", restaurantToUpdate.getAddressLine1());
        assertEquals("Suite 2", restaurantToUpdate.getAddressLine2());
        assertEquals("Mysuru", restaurantToUpdate.getCity());
        assertEquals("Karnataka", restaurantToUpdate.getState());
        assertEquals("570001", restaurantToUpdate.getPinCode());
        assertEquals(LocalTime.of(8, 0), restaurantToUpdate.getOpeningTime());
        assertEquals(LocalTime.of(21, 0), restaurantToUpdate.getClosingTime());
        assertEquals(100L, restaurantToUpdate.getUpdatedBy());

        // Verify the expected store calls happened.
        verify(restaurantStore, times(2)).getRestaurantByGuid(restaurantGuid);
        verify(restaurantStore, times(1)).updateRestaurant(any(Restaurant.class));
    }

    @Test
    void updateRestaurant_shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        UpdateRestaurantRequest request = new UpdateRestaurantRequest();
        request.setOpeningTime(LocalTime.of(9, 0));
        request.setClosingTime(LocalTime.of(22, 0));

        when(restaurantStore.getRestaurantByGuid("missing-guid")).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> restaurantService.updateRestaurant("missing-guid", request, authenticatedUser));

        assertEquals("Restaurant not found", exception.getMessage());

        // Service should stop immediately when restaurant is missing.
        verify(restaurantStore, times(1)).getRestaurantByGuid("missing-guid");
        verify(restaurantStore, never()).updateRestaurant(any(Restaurant.class));
    }

    @Test
    void updateRestaurant_shouldThrowForbiddenWhenUserIsNotRestaurantOwner() {
        // Arrange
        // Authenticated user is different from the restaurant owner.
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(200L); // different user
        authenticatedUser.setRoleId(2L);

        Restaurant existingRestaurant = new Restaurant();
        existingRestaurant.setRestaurantGuid("restaurant-guid-123");
        existingRestaurant.setOwnerUserId(100L); // actual owner

        UpdateRestaurantRequest request = new UpdateRestaurantRequest();
        request.setOpeningTime(LocalTime.of(9, 0));
        request.setClosingTime(LocalTime.of(22, 0));

        when(restaurantStore.getRestaurantByGuid("restaurant-guid-123")).thenReturn(existingRestaurant);

        // Act & Assert
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> restaurantService.updateRestaurant("restaurant-guid-123", request, authenticatedUser));

        assertEquals("You can only update your own restaurant", exception.getMessage());

        // Ownership failed, so update must not be called.
        verify(restaurantStore, times(1)).getRestaurantByGuid("restaurant-guid-123");
        verify(restaurantStore, never()).updateRestaurant(any(Restaurant.class));
    }

    @Test
    void updateRestaurant_shouldThrowBadRequestWhenOpeningTimeIsAfterClosingTime() {
        // Arrange
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setUserId(100L);
        authenticatedUser.setRoleId(2L);

        Restaurant existingRestaurant = new Restaurant();
        existingRestaurant.setRestaurantGuid("restaurant-guid-123");
        existingRestaurant.setOwnerUserId(100L);

        UpdateRestaurantRequest request = new UpdateRestaurantRequest();
        request.setName("New Name");
        request.setPhone("9999999999");
        request.setEmail("new@food.com");
        request.setAddressLine1("456 New Street");
        request.setCity("Mysuru");
        request.setState("Karnataka");
        request.setPinCode("570001");
        // Invalid: opening is after closing (this is the condition checked by implementation).
        request.setOpeningTime(LocalTime.of(22, 0));
        request.setClosingTime(LocalTime.of(9, 0));

        when(restaurantStore.getRestaurantByGuid("restaurant-guid-123")).thenReturn(existingRestaurant);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> restaurantService.updateRestaurant("restaurant-guid-123", request, authenticatedUser));

        assertEquals("Opening time cannot be after closing time", exception.getMessage());

        // Validation failed, so store.updateRestaurant must not be called.
        verify(restaurantStore, times(1)).getRestaurantByGuid("restaurant-guid-123");
        verify(restaurantStore, never()).updateRestaurant(any(Restaurant.class));
    }
}
