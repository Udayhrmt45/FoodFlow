package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.OrderStatus;

public interface OrderStatusStore {

    OrderStatus getOrderStatusByName(String statusName);

    OrderStatus getOrderStatusById(Long statusId);
}
