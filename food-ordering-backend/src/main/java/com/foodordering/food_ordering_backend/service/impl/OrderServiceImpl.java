package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.model.Address;
import com.foodordering.food_ordering_backend.model.Cart;
import com.foodordering.food_ordering_backend.model.CartItem;
import com.foodordering.food_ordering_backend.model.FoodItem;
import com.foodordering.food_ordering_backend.model.Order;
import com.foodordering.food_ordering_backend.model.OrderItem;
import com.foodordering.food_ordering_backend.model.OrderStatus;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.dtos.request.CheckoutRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateOrderStatusRequest;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.dtos.response.OrderResponse;
import com.foodordering.food_ordering_backend.dtos.response.OrderItemResponse;
import com.foodordering.food_ordering_backend.repo.AddressStore;
import com.foodordering.food_ordering_backend.repo.CartItemStore;
import com.foodordering.food_ordering_backend.repo.CartStore;
import com.foodordering.food_ordering_backend.repo.FoodItemStore;
import com.foodordering.food_ordering_backend.repo.OrderStore;
import com.foodordering.food_ordering_backend.repo.OrderItemStore;
import com.foodordering.food_ordering_backend.repo.OrderStatusStore;
import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.service.OrderService;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

        private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

        private final OrderStore orderStore;
        private final OrderItemStore orderItemStore;
        private final OrderStatusStore orderStatusStore;
        private final CartStore cartStore;
        private final CartItemStore cartItemStore;
        private final AddressStore addressStore;
        private final RestaurantStore restaurantStore;
        private final FoodItemStore foodItemStore;

        public OrderServiceImpl(OrderStore orderStore, OrderItemStore orderItemStore, OrderStatusStore orderStatusStore,
                        CartStore cartStore,
                        CartItemStore cartItemStore, AddressStore addressStore, RestaurantStore restaurantStore,
                        FoodItemStore foodItemStore) {
                this.orderStore = orderStore;
                this.orderItemStore = orderItemStore;
                this.orderStatusStore = orderStatusStore;
                this.cartStore = cartStore;
                this.cartItemStore = cartItemStore;
                this.addressStore = addressStore;
                this.restaurantStore = restaurantStore;
                this.foodItemStore = foodItemStore;
        }

        @Override
        @Transactional
        public OrderResponse checkout(CheckoutRequest request, AuthenticatedUser authenticatedUser) {

                Long userId = authenticatedUser.getUserId();

                Cart cart = cartStore.getCartByUserId(userId);

                if (cart == null) {
                        throw new BadRequestException("Cart is empty", "CART_EMPTY");
                }

                List<CartItem> cartItems = cartItemStore.getCartItemsByCartId(cart.getCartId());

                if (cartItems.isEmpty()) {
                        throw new BadRequestException("Cart is empty", "CART_EMPTY");
                }

                Restaurant restaurant = restaurantStore.getRestaurantById(
                                cart.getRestaurantId());

                if (restaurant == null) {
                        throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
                }

                if (!Boolean.TRUE.equals(restaurant.getIsActive())) {
                        throw new BadRequestException("Restaurant is currently unavailable", "RESTAURANT_UNAVAILABLE");
                }

                Address address = addressStore.getAddressByGuid(request.getAddressGuid());

                if (address == null) {
                        throw new ResourceNotFoundException("Address not found", "ADDRESS_NOT_FOUND");
                }

                if (!address.getUserId().equals(userId)) {
                        throw new ForbiddenException("You are not allowed to use this address",
                                        "ADDRESS_ACCESS_DENIED");
                }

                if (!Boolean.TRUE.equals(address.getIsActive())) {
                        throw new BadRequestException("Address is inactive", "ADDRESS_INACTIVE");
                }

                BigDecimal subtotal = BigDecimal.ZERO;

                List<OrderItem> orderItems = new ArrayList<>();

                for (CartItem cartItem : cartItems) {

                        FoodItem foodItem = foodItemStore.getFoodItemById(cartItem.getFoodItemId());

                        if (foodItem == null) {
                                throw new BadRequestException("A food item in your cart is no longer available",
                                                "FOOD_ITEM_UNAVAILABLE");
                        }

                        if (!Boolean.TRUE.equals(foodItem.getIsActive())) {
                                throw new BadRequestException(
                                                "Food item '" + foodItem.getName() + "' is currently unavailable",
                                                "FOOD_ITEM_UNAVAILABLE");
                        }

                        BigDecimal itemTotal = foodItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));

                        subtotal = subtotal.add(itemTotal);

                        OrderItem orderItem = new OrderItem();

                        orderItem.setOrderItemGuid(generateGuid());
                        orderItem.setFoodItemId(foodItem.getFoodItemId());
                        orderItem.setFoodItemName(foodItem.getName());
                        orderItem.setUnitPrice(foodItem.getPrice());
                        orderItem.setQuantity(cartItem.getQuantity());
                        orderItem.setCreatedBy(userId);
                        orderItem.setUpdatedBy(userId);

                        orderItems.add(orderItem);
                }

                BigDecimal taxAmount = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);

                BigDecimal totalAmount = subtotal.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

                OrderStatus placedStatus = orderStatusStore.getOrderStatusByName("PLACED");

                if (placedStatus == null) {
                        throw new IllegalStateException("PLACED order status is not configured");
                }

                Order order = new Order();

                order.setOrderGuid(generateGuid());
                order.setUserId(userId);
                order.setRestaurantId(restaurant.getRestaurantId());
                order.setAddressId(address.getAddressId());
                order.setStatusId(placedStatus.getStatusId());
                order.setOrderNumber(generateOrderNumber());
                order.setDeliveryAddressLine1(address.getAddressLine1());
                order.setDeliveryAddressLine2(address.getAddressLine2());
                order.setDeliveryLandmark(address.getLandmark());
                order.setDeliveryCity(address.getCity());
                order.setDeliveryState(address.getState());
                order.setDeliveryPinCode(address.getPinCode());
                order.setSubtotal(subtotal);
                order.setTaxAmount(taxAmount);
                order.setTotalAmount(totalAmount);
                order.setCreatedBy(userId);
                order.setUpdatedBy(userId);

                Long orderId = orderStore.createOrder(order);

                if (orderId == null) {
                        throw new IllegalStateException("Failed to create order");
                }

                for (OrderItem orderItem : orderItems) {

                        orderItem.setOrderId(orderId);

                        Long orderItemId = orderItemStore.createOrderItem(orderItem);

                        if (orderItemId == null) {
                                throw new IllegalStateException("Failed to create order item");
                        }
                }

                cartItemStore.deleteCartItemsByCartId(cart.getCartId());

                Order createdOrder = orderStore.getOrderById(orderId);

                List<OrderItem> createdOrderItems = orderItemStore.getOrderItemsByOrderId(orderId);

                return buildOrderResponse(createdOrder, createdOrderItems, restaurant, placedStatus);
        }

        @Override
        public OrderResponse getOrderByGuid(String orderGuid, AuthenticatedUser authenticatedUser) {

                Order order = orderStore.getOrderByGuid(orderGuid);

                if (order == null) {
                        throw new ResourceNotFoundException("Order not found", "ORDER_NOT_FOUND");
                }

                Long userId = authenticatedUser.getUserId();

                if (order.getUserId().equals(userId)) {
                        return buildOrderResponse(order);
                }

                Restaurant restaurant = restaurantStore.getRestaurantById(order.getRestaurantId());

                if (restaurant != null && restaurant.getOwnerUserId().equals(userId)) {
                        return buildOrderResponse(order);
                }

                throw new ForbiddenException("You are not allowed to view this order", "ORDER_ACCESS_DENIED");

        }

        @Override
        public List<OrderResponse> getMyOrders(
                        AuthenticatedUser authenticatedUser) {

                Long userId = authenticatedUser.getUserId();

                List<Order> orders = orderStore.getOrdersByUserId(userId);

                List<OrderResponse> responses = new ArrayList<>();

                for (Order order : orders) {
                        responses.add(buildOrderResponse(order));
                }

                return responses;
        }

        @Override
        public List<OrderResponse> getRestaurantOrders(String status, AuthenticatedUser authenticatedUser) {

                Restaurant restaurant = restaurantStore.getRestaurantByOwnerUserId(authenticatedUser.getUserId());

                if (restaurant == null) {
                        throw new ForbiddenException("Only restaurant owners can view restaurant orders",
                                        "ORDER_ACCESS_DENIED");
                }

                String cleanStatus = null;
                if (status != null && !status.trim().isEmpty()) {
                        cleanStatus = status.trim().toUpperCase();
                        OrderStatus orderStatus = orderStatusStore.getOrderStatusByName(cleanStatus);
                        if (orderStatus == null) {
                                throw new BadRequestException("Invalid order status", "INVALID_ORDER_STATUS");
                        }
                }

                List<Order> orders = orderStore.getOrdersByRestaurantIdAndStatus(restaurant.getRestaurantId(),
                                cleanStatus);

                List<OrderResponse> responses = new ArrayList<>();

                for (Order order : orders) {
                        responses.add(buildOrderResponse(order));
                }

                return responses;
        }

        @Override
        public List<OrderResponse> getRestaurantOrders(AuthenticatedUser authenticatedUser) {
                return getRestaurantOrders(null, authenticatedUser);
        }

        @Override
        @Transactional
        public OrderResponse updateOrderStatus(String orderGuid, UpdateOrderStatusRequest request,
                        AuthenticatedUser authenticatedUser) {

                Order order = orderStore.getOrderByGuid(orderGuid);

                if (order == null) {
                        throw new ResourceNotFoundException("Order not found", "ORDER_NOT_FOUND");
                }

                OrderStatus currentStatus = orderStatusStore.getOrderStatusById(order.getStatusId());

                if (currentStatus == null) {
                        throw new IllegalStateException("Current order status is not configured");
                }

                String requestedStatus = request.getStatus().trim().toUpperCase();

                OrderStatus newStatus = orderStatusStore.getOrderStatusByName(requestedStatus);

                if (newStatus == null) {
                        throw new BadRequestException("Invalid order status", "INVALID_ORDER_STATUS");
                }

                validateStatusTransition(currentStatus.getStatusName(), newStatus.getStatusName());

                Long userId = authenticatedUser.getUserId();

                if ("CANCELLED".equals(newStatus.getStatusName())) {

                        if (order.getUserId().equals(userId)) {

                                if (!"PLACED".equals(currentStatus.getStatusName())) {
                                        throw new BadRequestException("Order can only be cancelled while it is placed",
                                                        "ORDER_CANNOT_BE_CANCELLED");
                                }

                        } else {
                                // restaurant owner cancellation
                                Restaurant restaurant = restaurantStore.getRestaurantById(order.getRestaurantId());

                                if (restaurant == null || !restaurant.getOwnerUserId().equals(userId)) {

                                        throw new ForbiddenException("You are not allowed to update this order",
                                                        "ORDER_ACCESS_DENIED");
                                }
                        }
                }

                if (!"CANCELLED".equals(newStatus.getStatusName())) {

                        Restaurant restaurant = restaurantStore.getRestaurantById(order.getRestaurantId());

                        if (restaurant == null) {
                                throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
                        }

                        if (!restaurant.getOwnerUserId().equals(userId)) {
                                throw new ForbiddenException("You are not allowed to update this order",
                                                "ORDER_ACCESS_DENIED");
                        }
                }

                orderStore.updateOrderStatus(
                                order.getOrderId(),
                                newStatus.getStatusId(),
                                userId);

                Order updatedOrder = orderStore.getOrderById(
                                order.getOrderId());

                return buildOrderResponse(
                                updatedOrder);
        }

        private void validateStatusTransition(String currentStatus, String newStatus) {

                if (currentStatus.equals(newStatus)) {
                        throw new BadRequestException("Order is already in this status", "ORDER_STATUS_UNCHANGED");
                }

                if ("PLACED".equals(currentStatus)) {

                        if ("ACCEPTED".equals(newStatus) || "REJECTED".equals(newStatus)
                                        || "CANCELLED".equals(newStatus)) {
                                return;
                        }
                }

                if ("ACCEPTED".equals(currentStatus)) {

                        if ("PREPARING".equals(newStatus) || "CANCELLED".equals(newStatus)) {
                                return;
                        }
                }

                if ("PREPARING".equals(currentStatus)) {

                        if ("READY".equals(newStatus) || "CANCELLED".equals(newStatus)) {
                                return;
                        }
                }

                if ("READY".equals(currentStatus)) {

                        if ("OUT_FOR_DELIVERY".equals(newStatus)) {
                                return;
                        }
                }

                if ("OUT_FOR_DELIVERY".equals(currentStatus)) {

                        if ("DELIVERED".equals(newStatus)) {
                                return;
                        }
                }

                throw new BadRequestException(
                                "Invalid order status transition from " + currentStatus + " to " + newStatus,
                                "INVALID_STATUS_TRANSITION");
        }

        private OrderResponse buildOrderResponse(
                        Order order) {

                Restaurant restaurant = restaurantStore.getRestaurantById(order.getRestaurantId());

                OrderStatus status = getOrderStatus(order.getStatusId());

                List<OrderItem> orderItems = orderItemStore.getOrderItemsByOrderId(order.getOrderId());

                return buildOrderResponse(order, orderItems, restaurant, status);
        }

        private OrderResponse buildOrderResponse(Order order, List<OrderItem> orderItems, Restaurant restaurant,
                        OrderStatus status) {

                OrderResponse response = new OrderResponse();

                response.setOrderGuid(order.getOrderGuid());

                response.setOrderNumber(order.getOrderNumber());

                if (restaurant != null) {
                        response.setRestaurantGuid(restaurant.getRestaurantGuid());
                        response.setRestaurantName(restaurant.getName());
                }

                if (status != null) {
                        response.setStatus(status.getStatusName());
                }

                response.setDeliveryAddressLine1(order.getDeliveryAddressLine1());
                response.setDeliveryAddressLine2(order.getDeliveryAddressLine2());
                response.setDeliveryLandmark(order.getDeliveryLandmark());
                response.setDeliveryCity(order.getDeliveryCity());
                response.setDeliveryState(order.getDeliveryState());
                response.setDeliveryPinCode(order.getDeliveryPinCode());
                response.setSubtotal(order.getSubtotal());
                response.setTaxAmount(order.getTaxAmount());
                response.setTotalAmount(order.getTotalAmount());
                response.setOrderedOn(order.getOrderedOn());

                List<OrderItemResponse> itemResponses = new ArrayList<>();

                for (OrderItem orderItem : orderItems) {

                        OrderItemResponse itemResponse = new OrderItemResponse();

                        itemResponse.setOrderItemGuid(orderItem.getOrderItemGuid());
                        itemResponse.setFoodItemName(orderItem.getFoodItemName());
                        itemResponse.setUnitPrice(orderItem.getUnitPrice());
                        itemResponse.setQuantity(orderItem.getQuantity());
                        itemResponse.setTotalPrice(orderItem.getTotalPrice());

                        itemResponses.add(itemResponse);
                }

                response.setItems(itemResponses);

                return response;
        }

        private OrderStatus getOrderStatus(Long statusId) {
                return orderStatusStore.getOrderStatusById(statusId);
        }

        private String generateGuid() {
                return UUID.randomUUID().toString().replace("-", "");
        }

        private String generateOrderNumber() {

                String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
                String randomPart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

                return "ORD-" + date + "-" + randomPart;
        }
}
