package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.Invoice;
import com.foodordering.food_ordering_backend.repo.InvoiceStore;
import com.foodordering.food_ordering_backend.repo.mapper.InvoiceRowMapper;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class InvoiceStoreImpl implements InvoiceStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public InvoiceStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createInvoice(Invoice invoice) {

        String sql = """
                CALL sp_invoices_create(
                    :invoiceGuid,
                    :orderId,
                    :paymentId,
                    :invoiceNumber,
                    :invoiceDate,
                    :subtotal,
                    :taxAmount,
                    :totalAmount,
                    :createdBy,
                    :updatedBy
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("invoiceGuid", invoice.getInvoiceGuid());
        parameters.addValue("orderId", invoice.getOrderId());
        parameters.addValue("paymentId", invoice.getPaymentId());
        parameters.addValue("invoiceNumber", invoice.getInvoiceNumber());
        parameters.addValue("invoiceDate", invoice.getInvoiceDate());
        parameters.addValue("subtotal", invoice.getSubtotal());
        parameters.addValue("taxAmount", invoice.getTaxAmount());
        parameters.addValue("totalAmount", invoice.getTotalAmount());
        parameters.addValue("createdBy", invoice.getCreatedBy());
        parameters.addValue("updatedBy", invoice.getUpdatedBy());

        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, parameters);

        if (result.isEmpty()) {
            return null;
        }

        Object invoiceId = result.get(0).get("invoice_id");

        if (invoiceId == null) {
            return null;
        }

        return ((Number) invoiceId).longValue();
    }

    @Override
    public Invoice getInvoiceByGuid(String invoiceGuid) {

        String sql = """
                CALL sp_invoices_get_by_guid(
                    :invoiceGuid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("invoiceGuid", invoiceGuid);

        List<Invoice> invoices = jdbcTemplate.query(sql, parameters, new InvoiceRowMapper());

        if (invoices.isEmpty()) {
            return null;
        }

        return invoices.get(0);
    }

    @Override
    public Invoice getInvoiceByOrderId(Long orderId) {

        String sql = """
                CALL sp_invoices_get_by_order_id(
                    :orderId
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("orderId", orderId);

        List<Invoice> invoices = jdbcTemplate.query(sql, parameters, new InvoiceRowMapper());

        if (invoices.isEmpty()) {
            return null;
        }

        return invoices.get(0);
    }

    @Override
    public Invoice getInvoiceByOrderGuid(String orderGuid) {

        String sql = """
                CALL sp_invoices_get_by_order_guid(
                    :orderGuid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("orderGuid", orderGuid);

        List<Invoice> invoices = jdbcTemplate.query(sql, parameters, new InvoiceRowMapper());

        if (invoices.isEmpty()) {
            return null;
        }

        return invoices.get(0);
    }
}
