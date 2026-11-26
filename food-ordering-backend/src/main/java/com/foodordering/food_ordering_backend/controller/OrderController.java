package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.OrderService;
import com.foodordering.food_ordering_backend.dtos.request.CheckoutRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateOrderStatusRequest;
import com.foodordering.food_ordering_backend.dtos.response.OrderResponse;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

        private final OrderService orderService;

        public OrderController(OrderService orderService) {
                this.orderService = orderService;
        }

        /*
         * Checkout / Place Order
         */
        @PostMapping("/checkout")
        public ResponseEntity<ApiResponse<OrderResponse>> checkout(
                        @Valid @RequestBody CheckoutRequest request,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {
                OrderResponse response = orderService.checkout(request, authenticatedUser);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(new ApiResponse<>(true, "Order placed successfully", response));
        }

        /*
         * Get logged-in user's orders
         */
        @GetMapping
        public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders(
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                List<OrderResponse> orders = orderService.getMyOrders(authenticatedUser);

                return ResponseEntity.ok(
                                new ApiResponse<>(
                                                true,
                                                "Orders retrieved successfully",
                                                orders));
        }

        /*
         * Get a specific order
         */
        @GetMapping("/{orderGuid}")
        public ResponseEntity<ApiResponse<OrderResponse>> getOrderByGuid(
                        @PathVariable String orderGuid,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                OrderResponse response = orderService.getOrderByGuid(orderGuid, authenticatedUser);

                return ResponseEntity.ok(
                                new ApiResponse<>(
                                                true,
                                                "Order retrieved successfully",
                                                response));
        }

        /*
         * Get orders for restaurant owner
         */
        @GetMapping("/restaurant")
        public ResponseEntity<ApiResponse<List<OrderResponse>>> getRestaurantOrders(
                        @RequestParam(required = false) String status,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                List<OrderResponse> orders = orderService.getRestaurantOrders(status, authenticatedUser);

                return ResponseEntity.ok(
                                new ApiResponse<>(
                                                true,
                                                "Restaurant orders retrieved successfully",
                                                orders));
        }

        @PatchMapping("/{orderGuid}/status")
        public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
                        @PathVariable String orderGuid,
                        @Valid @RequestBody UpdateOrderStatusRequest request,
                        @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

                OrderResponse response = orderService.updateOrderStatus(
                                orderGuid,
                                request,
                                authenticatedUser);

                return ResponseEntity.ok(
                                new ApiResponse<>(
                                                true,
                                                "Order status updated successfully",
                                                response));
        }
}
