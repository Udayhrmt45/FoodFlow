package com.foodordering.food_ordering_backend.repo.mapper;

import com.foodordering.food_ordering_backend.model.Invoice;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class InvoiceRowMapper implements RowMapper<Invoice> {

    @Override
    public Invoice mapRow(ResultSet rs, int rowNum) throws SQLException {

        Invoice invoice = new Invoice();

        invoice.setInvoiceId(rs.getLong("invoice_id"));

        invoice.setInvoiceGuid(rs.getString("invoice_guid"));

        invoice.setOrderId(rs.getLong("order_id"));

        invoice.setPaymentId(rs.getLong("payment_id"));

        invoice.setInvoiceNumber(rs.getString("invoice_number"));

        invoice.setInvoiceDate(rs.getTimestamp("invoice_date").toLocalDateTime());

        invoice.setSubtotal(rs.getBigDecimal("subtotal"));

        invoice.setTaxAmount(rs.getBigDecimal("tax_amount"));

        invoice.setTotalAmount(rs.getBigDecimal("total_amount"));

        invoice.setIsActive(rs.getBoolean("is_active"));

        invoice.setIsDeleted(rs.getBoolean("is_deleted"));

        invoice.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());

        invoice.setCreatedBy(rs.getObject("created_by", Long.class));

        invoice.setUpdatedOn(
                rs.getTimestamp("updated_on") != null ? rs.getTimestamp("updated_on").toLocalDateTime() : null);

        invoice.setUpdatedBy(rs.getObject("updated_by", Long.class));

        return invoice;
    }
}