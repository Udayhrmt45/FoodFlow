package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.Invoice;

public interface InvoiceStore {

    Long createInvoice(Invoice invoice);

    Invoice getInvoiceByGuid(String invoiceGuid);

    Invoice getInvoiceByOrderId(Long orderId);

    Invoice getInvoiceByOrderGuid(String orderGuid);
}