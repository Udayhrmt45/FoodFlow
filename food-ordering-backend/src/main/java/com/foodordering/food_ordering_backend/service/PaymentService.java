package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.dtos.request.PaymentRequest;
import com.foodordering.food_ordering_backend.dtos.response.PaymentResponse;

public interface PaymentService {

    PaymentResponse makePayment(PaymentRequest request, Long authenticatedUserId);

    PaymentResponse getPaymentByGuid(String paymentGuid, Long authenticatedUserId);
}