package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.Payment;
import java.time.LocalDateTime;

public interface PaymentStore {

    Long createPayment(Payment payment);

    Payment getPaymentByGuid(String paymentGuid);

    Payment getPaymentByOrderId(Long orderId);

    void updatePaymentStatus(Long paymentId, String paymentStatus,
            LocalDateTime paymentDate, String failureReason, Long updatedBy);
}
