package com.foodordering.food_ordering_backend.service;

import com.foodordering.food_ordering_backend.model.Invoice;

public interface InvoiceService {

    Invoice createInvoice(Long orderId, Long paymentId, Long authenticatedUserId);

    Invoice getInvoiceByGuid(String invoiceGuid, Long authenticatedUserId);

    Invoice getInvoiceByOrderGuid(String orderGuid, Long authenticatedUserId);
}
