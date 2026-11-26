package com.foodordering.food_ordering_backend.repo.impl;

import com.foodordering.food_ordering_backend.model.Order;
import com.foodordering.food_ordering_backend.repo.OrderStore;
import com.foodordering.food_ordering_backend.repo.mapper.OrderRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderStoreImpl implements OrderStore {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public OrderStoreImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createOrder(Order order) {

        String procedure = """
                CALL sp_orders_create(
                    :p_order_guid,
                    :p_user_id,
                    :p_restaurant_id,
                    :p_address_id,
                    :p_status_id,
                    :p_order_number,
                    :p_delivery_address_line_1,
                    :p_delivery_address_line_2,
                    :p_delivery_landmark,
                    :p_delivery_city,
                    :p_delivery_state,
                    :p_delivery_pin_code,
                    :p_subtotal,
                    :p_tax_amount,
                    :p_total_amount,
                    :p_created_by,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_order_guid", order.getOrderGuid());
        parameters.addValue("p_user_id", order.getUserId());
        parameters.addValue("p_restaurant_id", order.getRestaurantId());
        parameters.addValue("p_address_id", order.getAddressId());
        parameters.addValue("p_status_id", order.getStatusId());
        parameters.addValue("p_order_number", order.getOrderNumber());
        parameters.addValue("p_delivery_address_line_1", order.getDeliveryAddressLine1());
        parameters.addValue("p_delivery_address_line_2", order.getDeliveryAddressLine2());
        parameters.addValue("p_delivery_landmark", order.getDeliveryLandmark());
        parameters.addValue("p_delivery_city", order.getDeliveryCity());
        parameters.addValue("p_delivery_state", order.getDeliveryState());
        parameters.addValue("p_delivery_pin_code", order.getDeliveryPinCode());
        parameters.addValue("p_subtotal", order.getSubtotal());
        parameters.addValue("p_tax_amount", order.getTaxAmount());
        parameters.addValue("p_total_amount", order.getTotalAmount());
        parameters.addValue("p_created_by", order.getCreatedBy());
        parameters.addValue("p_updated_by", order.getUpdatedBy());

        List<Long> orderIds = jdbcTemplate.query(
                procedure,
                parameters,
                (rs, rowNum) -> rs.getLong("order_id"));

        if (orderIds.isEmpty()) {
            return null;
        }

        return orderIds.get(0);
    }

    @Override
    public Order getOrderByGuid(String orderGuid) {

        String procedure = """
                CALL sp_orders_get_by_guid(
                    :p_order_guid
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_order_guid", orderGuid);

        List<Order> orders = jdbcTemplate.query(
                procedure,
                parameters,
                new OrderRowMapper());

        if (orders.isEmpty()) {
            return null;
        }

        return orders.get(0);
    }

    @Override
    public Order getOrderById(Long orderId) {

        String procedure = """
                CALL sp_orders_get_by_id(
                    :p_order_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_order_id", orderId);

        List<Order> orders = jdbcTemplate.query(
                procedure,
                parameters,
                new OrderRowMapper());

        if (orders.isEmpty()) {
            return null;
        }

        return orders.get(0);
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {

        String procedure = """
                CALL sp_orders_get_by_user_id(
                    :p_user_id
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_user_id", userId);

        return jdbcTemplate.query(
                procedure,
                parameters,
                new OrderRowMapper());
    }

    @Override
    public List<Order> getOrdersByRestaurantId(Long restaurantId) {
        return getOrdersByRestaurantIdAndStatus(restaurantId, null);
    }

    @Override
    public List<Order> getOrdersByRestaurantIdAndStatus(Long restaurantId, String status) {
        String procedure = """
                CALL sp_orders_get_by_restaurant_id_filtered(
                    :p_restaurant_id,
                    :p_status_name
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("p_restaurant_id", restaurantId);
        parameters.addValue("p_status_name", status);

        return jdbcTemplate.query(
                procedure,
                parameters,
                new OrderRowMapper());
    }

    @Override
    public void updateOrderStatus(Long orderId, Long statusId, Long updatedBy) {

        String procedure = """
                CALL sp_orders_update_status(
                    :p_order_id,
                    :p_status_id,
                    :p_updated_by
                )
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        parameters.addValue("p_order_id", orderId);
        parameters.addValue("p_status_id", statusId);
        parameters.addValue("p_updated_by", updatedBy);

        jdbcTemplate.update(procedure, parameters);
    }
}
