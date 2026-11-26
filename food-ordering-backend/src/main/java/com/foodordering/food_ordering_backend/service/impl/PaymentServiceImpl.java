package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.repo.OrderStore;
import com.foodordering.food_ordering_backend.repo.PaymentStore;
import com.foodordering.food_ordering_backend.repo.OrderStatusStore;
import com.foodordering.food_ordering_backend.service.InvoiceService;
import com.foodordering.food_ordering_backend.service.PaymentService;
import com.foodordering.food_ordering_backend.dtos.request.PaymentRequest;
import com.foodordering.food_ordering_backend.dtos.response.PaymentResponse;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.Order;
import com.foodordering.food_ordering_backend.model.OrderStatus;
import com.foodordering.food_ordering_backend.model.Payment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.foodordering.food_ordering_backend.repo.InvoiceStore;
import com.foodordering.food_ordering_backend.model.Invoice;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentStore paymentStore;
    private final OrderStore orderStore;
    private final OrderStatusStore orderStatusStore;
    private final InvoiceService invoiceService;
    private final InvoiceStore invoiceStore;

    public PaymentServiceImpl(PaymentStore paymentStore, OrderStore orderStore, OrderStatusStore orderStatusStore,
            InvoiceService invoiceService, InvoiceStore invoiceStore) {
        this.paymentStore = paymentStore;
        this.orderStore = orderStore;
        this.orderStatusStore = orderStatusStore;
        this.invoiceService = invoiceService;
        this.invoiceStore = invoiceStore;
    }

    @Override
    @Transactional
    public PaymentResponse makePayment(PaymentRequest request, Long authenticatedUserId) {

        String paymentMethod = request.getPaymentMethod().trim().toUpperCase();

        if (!paymentMethod.equals("UPI") && !paymentMethod.equals("CARD") && !paymentMethod.equals("COD")) {
            throw new BadRequestException("Invalid payment method", "INVALID_PAYMENT_METHOD");
        }

        Order order = orderStore.getOrderByGuid(request.getOrderGuid());

        if (order == null) {
            throw new ResourceNotFoundException("Order not found", "ORDER_NOT_FOUND");
        }

        if (!order.getUserId().equals(authenticatedUserId)) {
            throw new ForbiddenException("You are not allowed to make payment for this order", "ORDER_ACCESS_DENIED");
        }

        OrderStatus orderStatus = orderStatusStore.getOrderStatusById(order.getStatusId());

        if (orderStatus == null) {
            throw new BadRequestException("Order status is invalid", "INVALID_ORDER_STATUS");
        }

        if (!"PLACED".equalsIgnoreCase(orderStatus.getStatusName())) {
            throw new BadRequestException("Payment can only be made for a placed order", "PAYMENT_NOT_ALLOWED");
        }

        Payment existingPayment = paymentStore.getPaymentByOrderId(order.getOrderId());

        if (existingPayment != null) {

            if ("SUCCESS".equalsIgnoreCase(existingPayment.getPaymentStatus())) {
                throw new BadRequestException("Payment has already been completed for this order",
                        "PAYMENT_ALREADY_COMPLETED");
            }

            if ("PENDING".equalsIgnoreCase(existingPayment.getPaymentStatus())) {

                throw new BadRequestException("Payment is already pending for this order", "PAYMENT_ALREADY_PENDING");
            }
        }

        BigDecimal amount = order.getTotalAmount();

        String paymentGuid = UUID.randomUUID().toString().replace("-", "");

        String paymentStatus;
        LocalDateTime paymentDate = null;
        String failureReason = null;

        if ("COD".equals(paymentMethod)) {
            paymentStatus = "PENDING";

        } else {
            paymentStatus = "SUCCESS";
            paymentDate = LocalDateTime.now();
        }

        Payment payment = new Payment();

        payment.setPaymentGuid(paymentGuid);
        payment.setOrderId(order.getOrderId());
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus(paymentStatus);
        payment.setPaymentDate(paymentDate);
        payment.setFailureReason(failureReason);
        payment.setIsActive(true);
        payment.setIsDeleted(false);
        payment.setCreatedOn(LocalDateTime.now());
        payment.setCreatedBy(authenticatedUserId);
        payment.setUpdatedOn(LocalDateTime.now());
        payment.setUpdatedBy(authenticatedUserId);

        paymentStore.createPayment(payment);

        Payment savedPayment = paymentStore.getPaymentByGuid(paymentGuid);

        if (savedPayment == null) {
            throw new BadRequestException("Payment could not be created", "PAYMENT_CREATION_FAILED");
        }

        String invoiceGuid = null;
        if ("SUCCESS".equalsIgnoreCase(savedPayment.getPaymentStatus())) {
            Invoice invoice = invoiceService.createInvoice(order.getOrderId(), savedPayment.getPaymentId(),
                    authenticatedUserId);
            if (invoice != null) {
                invoiceGuid = invoice.getInvoiceGuid();
            }
        }

        return buildPaymentResponse(savedPayment, order, invoiceGuid);
    }

    @Override
    public PaymentResponse getPaymentByGuid(String paymentGuid, Long authenticatedUserId) {

        Payment payment = paymentStore.getPaymentByGuid(paymentGuid);

        if (payment == null) {
            throw new ResourceNotFoundException("Payment not found", "PAYMENT_NOT_FOUND");
        }

        Order order = orderStore.getOrderById(payment.getOrderId());

        if (order == null) {
            throw new ResourceNotFoundException("Order not found", "ORDER_NOT_FOUND");
        }

        if (!order.getUserId().equals(authenticatedUserId)) {
            throw new ForbiddenException("You are not allowed to view this payment", "PAYMENT_ACCESS_DENIED");
        }

        String invoiceGuid = null;
        if ("SUCCESS".equalsIgnoreCase(payment.getPaymentStatus())) {
            Invoice invoice = invoiceStore.getInvoiceByOrderId(payment.getOrderId());
            if (invoice != null) {
                invoiceGuid = invoice.getInvoiceGuid();
            }
        }

        return buildPaymentResponse(payment, order, invoiceGuid);
    }

    private PaymentResponse buildPaymentResponse(Payment payment, Order order, String invoiceGuid) {

        PaymentResponse response = new PaymentResponse();

        response.setPaymentGuid(payment.getPaymentGuid());
        response.setOrderGuid(order.getOrderGuid());
        response.setInvoiceGuid(invoiceGuid);
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setPaymentDate(payment.getPaymentDate());
        response.setFailureReason(payment.getFailureReason());

        return response;
    }
}
