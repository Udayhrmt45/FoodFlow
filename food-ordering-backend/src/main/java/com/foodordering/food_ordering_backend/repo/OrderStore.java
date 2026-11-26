package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.Order;
import java.util.List;

public interface OrderStore {

    Long createOrder(Order order);

    Order getOrderByGuid(String orderGuid);

    Order getOrderById(Long orderId);

    List<Order> getOrdersByUserId(Long userId);

    List<Order> getOrdersByRestaurantId(Long restaurantId);

    List<Order> getOrdersByRestaurantIdAndStatus(Long restaurantId, String status);

    void updateOrderStatus(Long orderId, Long statusId, Long updatedBy);
}
