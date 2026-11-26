package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.dtos.request.PaymentRequest;
import com.foodordering.food_ordering_backend.dtos.response.PaymentResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.PaymentService;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> makePayment(@Valid @RequestBody PaymentRequest request,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        PaymentResponse response = paymentService.makePayment(request, authenticatedUser.getUserId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Payment processed successfully", response));
    }

    @GetMapping("/{paymentGuid}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(@PathVariable String paymentGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        PaymentResponse response = paymentService.getPaymentByGuid(paymentGuid, authenticatedUser.getUserId());

        return ResponseEntity.ok(new ApiResponse<>(true, "Payment retrieved successfully", response));
    }
}
