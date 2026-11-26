package com.foodordering.food_ordering_backend.repo.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.foodordering.food_ordering_backend.model.Payment;

public class PaymentRowMapper implements RowMapper<Payment> {
    @Override
    public Payment mapRow(ResultSet rs, int rowNum) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getLong("payment_id"));
        payment.setPaymentGuid(rs.getString("payment_guid"));
        payment.setOrderId(rs.getLong("order_id"));
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setPaymentStatus(rs.getString("payment_status"));

        if (rs.getTimestamp("payment_date") != null) {
            payment.setPaymentDate(rs.getTimestamp("payment_date").toLocalDateTime());
        }

        payment.setFailureReason(rs.getString("failure_reason"));
        payment.setIsActive(rs.getBoolean("is_active"));
        payment.setIsDeleted(rs.getBoolean("is_deleted"));

        if (rs.getTimestamp("created_on") != null) {
            payment.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());
        }

        payment.setCreatedBy(rs.getObject("created_by", Long.class));

        if (rs.getTimestamp("updated_on") != null) {
            payment.setUpdatedOn(rs.getTimestamp("updated_on").toLocalDateTime());
        }

        payment.setUpdatedBy(rs.getObject("updated_by", Long.class));

        return payment;
    }
}
