package com.foodordering.food_ordering_backend.controller;

import com.foodordering.food_ordering_backend.model.Invoice;
import com.foodordering.food_ordering_backend.dtos.response.ApiResponse;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.service.InvoiceService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/{invoiceGuid}")
    public ResponseEntity<ApiResponse<Invoice>> getInvoice(@PathVariable String invoiceGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        Invoice invoice = invoiceService.getInvoiceByGuid(invoiceGuid, authenticatedUser.getUserId());

        return ResponseEntity.ok(new ApiResponse<>(true,
                "Invoice retrieved successfully",
                invoice));
    }

    @GetMapping("/order/{orderGuid}")
    public ResponseEntity<ApiResponse<Invoice>> getInvoiceByOrderGuid(@PathVariable String orderGuid,
            @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        Invoice invoice = invoiceService.getInvoiceByOrderGuid(orderGuid, authenticatedUser.getUserId());

        return ResponseEntity.ok(new ApiResponse<>(true,
                "Invoice retrieved successfully",
                invoice));
    }
}
