
package com.foodordering.food_ordering_backend.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import com.foodordering.food_ordering_backend.dtos.response.RestaurantResponse;
import com.foodordering.food_ordering_backend.service.RestaurantService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class RestaurantControllerTest {

    @Mock
    private RestaurantService restaurantService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        RestaurantController restaurantController =
                new RestaurantController(restaurantService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(restaurantController)
                .build();
    }

    @Test
    void getAllRestaurants_shouldReturn200() throws Exception {

        // Arrange: Prepare mock restaurant response
        RestaurantResponse restaurant = new RestaurantResponse();

        restaurant.setRestaurantGuid("restaurant123");
        restaurant.setName("Food Paradise");
        restaurant.setCity("Bengaluru");
        restaurant.setIsActive(true);

        when(restaurantService.getAllRestaurants(
                "Bengaluru", null, null))
                .thenReturn(List.of(restaurant));

        // Act and Assert
        mockMvc.perform(
                get("/api/restaurants")
                        .param("city", "Bengaluru")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Restaurants fetched successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name")
                        .value("Food Paradise"))
                .andExpect(jsonPath("$.data[0].city")
                        .value("Bengaluru"));

        // Verify service interaction
        verify(restaurantService, times(1))
                .getAllRestaurants("Bengaluru", null, null);
    }

    @Test
    void getAllRestaurants_shouldReturnEmptyList() throws Exception {

        // Arrange
        when(restaurantService.getAllRestaurants(
                null, null, null))
                .thenReturn(List.of());

        // Act and Assert
        mockMvc.perform(get("/api/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0));

        verify(restaurantService, times(1))
                .getAllRestaurants(null, null, null);
    }

    @Test
    void getAllRestaurants_shouldPassAllFilters() throws Exception {

        // Arrange
        when(restaurantService.getAllRestaurants(
                "Bengaluru", "category123", "Pizza"))
                .thenReturn(List.of());

        // Act and Assert
        mockMvc.perform(
                get("/api/restaurants")
                        .param("city", "Bengaluru")
                        .param("foodCategoryGuid", "category123")
                        .param("search", "Pizza")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());

        verify(restaurantService, times(1))
                .getAllRestaurants(
                        "Bengaluru", "category123", "Pizza");
    }
}
