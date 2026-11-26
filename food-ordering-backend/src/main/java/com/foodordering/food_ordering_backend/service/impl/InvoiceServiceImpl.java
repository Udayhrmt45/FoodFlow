package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.Invoice;
import com.foodordering.food_ordering_backend.model.Order;
import com.foodordering.food_ordering_backend.model.Payment;
import com.foodordering.food_ordering_backend.repo.InvoiceStore;
import com.foodordering.food_ordering_backend.repo.OrderStore;
import com.foodordering.food_ordering_backend.repo.PaymentStore;
import com.foodordering.food_ordering_backend.service.InvoiceService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceStore invoiceStore;
    private final OrderStore orderStore;
    private final PaymentStore paymentStore;

    public InvoiceServiceImpl(InvoiceStore invoiceStore, OrderStore orderStore, PaymentStore paymentStore) {
        this.invoiceStore = invoiceStore;
        this.orderStore = orderStore;
        this.paymentStore = paymentStore;
    }

    @Override
    @Transactional
    public Invoice createInvoice(
            Long orderId,
            Long paymentId,
            Long authenticatedUserId) {

        Order order = orderStore.getOrderById(orderId);

        if (order == null) {
            throw new ResourceNotFoundException("Order not found", "ORDER_NOT_FOUND");
        }

        if (!order.getUserId().equals(authenticatedUserId)) {
            throw new ForbiddenException("You are not allowed to create an invoice for this order",
                    "ORDER_ACCESS_DENIED");
        }

        Payment payment = paymentStore.getPaymentByOrderId(orderId);

        if (payment == null) {
            throw new ResourceNotFoundException("Payment not found", "PAYMENT_NOT_FOUND");
        }

        if (!payment.getPaymentId().equals(paymentId)) {
            throw new BadRequestException("Payment does not belong to the order", "INVALID_PAYMENT");
        }

        if (!"SUCCESS".equalsIgnoreCase(payment.getPaymentStatus())) {
            throw new BadRequestException("Invoice can only be generated for a successful payment",
                    "INVOICE_NOT_ALLOWED");
        }

        Invoice existingInvoice = invoiceStore.getInvoiceByOrderId(orderId);

        if (existingInvoice != null) {
            return existingInvoice;
        }

        String invoiceGuid = UUID.randomUUID().toString().replace("-", "");

        String invoiceNumber = generateInvoiceNumber();

        Invoice invoice = new Invoice();

        invoice.setInvoiceGuid(invoiceGuid);
        invoice.setOrderId(orderId);
        invoice.setPaymentId(paymentId);
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setInvoiceDate(LocalDateTime.now());

        invoice.setSubtotal(order.getSubtotal());

        invoice.setTaxAmount(order.getTaxAmount());

        invoice.setTotalAmount(order.getTotalAmount());

        invoice.setIsActive(true);
        invoice.setIsDeleted(false);

        invoice.setCreatedOn(LocalDateTime.now());
        invoice.setCreatedBy(authenticatedUserId);

        invoice.setUpdatedOn(LocalDateTime.now());
        invoice.setUpdatedBy(authenticatedUserId);

        invoiceStore.createInvoice(invoice);

        Invoice savedInvoice = invoiceStore.getInvoiceByGuid(invoiceGuid);

        if (savedInvoice == null) {
            throw new BadRequestException("Invoice could not be created", "INVOICE_CREATION_FAILED");
        }

        return savedInvoice;
    }

    @Override
    public Invoice getInvoiceByGuid(String invoiceGuid, Long authenticatedUserId) {

        Invoice invoice = invoiceStore.getInvoiceByGuid(invoiceGuid);

        if (invoice == null) {
            throw new ResourceNotFoundException("Invoice not found", "INVOICE_NOT_FOUND");
        }

        Order order = orderStore.getOrderById(invoice.getOrderId());

        if (order == null) {
            throw new ResourceNotFoundException("Order not found", "ORDER_NOT_FOUND");
        }

        if (!order.getUserId().equals(authenticatedUserId)) {
            throw new ForbiddenException("You are not allowed to view this invoice", "INVOICE_ACCESS_DENIED");
        }

        return invoice;
    }

    @Override
    public Invoice getInvoiceByOrderGuid(String orderGuid, Long authenticatedUserId) {

        Order order = orderStore.getOrderByGuid(orderGuid);

        if (order == null) {
            throw new ResourceNotFoundException("Order not found", "ORDER_NOT_FOUND");
        }

        if (!order.getUserId().equals(authenticatedUserId)) {
            throw new ForbiddenException("You are not allowed to view this invoice", "INVOICE_ACCESS_DENIED");
        }

        Invoice invoice = invoiceStore.getInvoiceByOrderGuid(orderGuid);

        if (invoice == null) {
            throw new ResourceNotFoundException("Invoice not found", "INVOICE_NOT_FOUND");
        }

        return invoice;
    }

    private String generateInvoiceNumber() {

        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        return "INV-" + date + "-" + randomPart;
    }
}
