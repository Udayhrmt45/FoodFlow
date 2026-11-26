package com.foodordering.food_ordering_backend.service;

import java.util.List;
import com.foodordering.food_ordering_backend.dtos.request.CheckoutRequest;
import com.foodordering.food_ordering_backend.dtos.response.OrderResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.dtos.request.UpdateOrderStatusRequest;

public interface OrderService {

    OrderResponse checkout(CheckoutRequest request, AuthenticatedUser authenticatedUser);

    OrderResponse getOrderByGuid(String orderGuid, AuthenticatedUser authenticatedUser);

    List<OrderResponse> getMyOrders(AuthenticatedUser authenticatedUser);

    List<OrderResponse> getRestaurantOrders(String status, AuthenticatedUser authenticatedUser);

    List<OrderResponse> getRestaurantOrders(AuthenticatedUser authenticatedUser);

    OrderResponse updateOrderStatus(String orderGuid, UpdateOrderStatusRequest request,
            AuthenticatedUser authenticatedUser);
}
