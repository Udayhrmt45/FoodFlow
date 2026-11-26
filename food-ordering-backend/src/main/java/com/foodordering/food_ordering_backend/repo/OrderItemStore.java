package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.OrderItem;

import java.util.List;

public interface OrderItemStore {

    Long createOrderItem(OrderItem orderItem);

    List<OrderItem> getOrderItemsByOrderId(Long orderId);
}
