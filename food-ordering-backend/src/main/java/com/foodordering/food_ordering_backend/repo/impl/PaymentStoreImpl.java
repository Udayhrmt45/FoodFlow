package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.Payment;
import com.foodordering.food_ordering_backend.repo.PaymentStore;
import com.foodordering.food_ordering_backend.repo.mapper.PaymentRowMapper;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class PaymentStoreImpl implements PaymentStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public PaymentStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createPayment(Payment payment) {

        String procedure = """
                CALL sp_payments_create(
                    :p_payment_guid,
                    :p_order_id,
                    :p_amount,
                    :p_payment_method,
                    :p_payment_status,
                    :p_payment_date,
                    :p_failure_reason,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_payment_guid", payment.getPaymentGuid());
        parameters.addValue("p_order_id", payment.getOrderId());
        parameters.addValue("p_amount", payment.getAmount());
        parameters.addValue("p_payment_method", payment.getPaymentMethod());
        parameters.addValue("p_payment_status", payment.getPaymentStatus());
        parameters.addValue("p_payment_date", payment.getPaymentDate());
        parameters.addValue("p_failure_reason", payment.getFailureReason());
        parameters.addValue("p_created_by", payment.getCreatedBy());
        parameters.addValue("p_updated_by", payment.getUpdatedBy());

        List<Long> paymentIds = jdbcTemplate.query(procedure, parameters, (rs, rowNum) -> rs.getLong("payment_id"));

        if (paymentIds.isEmpty()) {
            return null;
        }

        return paymentIds.get(0);
    }

    @Override
    public Payment getPaymentByGuid(String paymentGuid) {

        String procedure = """
                CALL sp_payments_get_by_guid(
                    :p_payment_guid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_payment_guid", paymentGuid);

        List<Payment> payments = jdbcTemplate.query(procedure, parameters, new PaymentRowMapper());

        if (payments.isEmpty()) {
            return null;
        }

        return payments.get(0);
    }

    @Override
    public Payment getPaymentByOrderId(Long orderId) {

        String procedure = """
                CALL sp_payments_get_by_order_id(
                    :p_order_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_order_id", orderId);

        List<Payment> payments = jdbcTemplate.query(procedure, parameters, new PaymentRowMapper());

        if (payments.isEmpty()) {
            return null;
        }

        return payments.get(0);
    }

    @Override
    public void updatePaymentStatus(Long paymentId, String paymentStatus, LocalDateTime paymentDate,
            String failureReason, Long updatedBy) {

        String procedure = """
                CALL sp_payments_update_status(
                    :p_payment_id,
                    :p_payment_status,
                    :p_payment_date,
                    :p_failure_reason,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_payment_id", paymentId);
        parameters.addValue("p_payment_status", paymentStatus);
        parameters.addValue("p_payment_date", paymentDate);
        parameters.addValue("p_failure_reason", failureReason);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }
}