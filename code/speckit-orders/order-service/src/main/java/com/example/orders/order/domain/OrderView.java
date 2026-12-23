package com.example.orders.order.domain;

import com.example.orders.order.persistence.Order;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public record OrderView(UUID id, String customerId, String status, BigDecimal total, Instant createdAt,
                        List<Line> items, Instant cancelledAt, String cancelReason) {
    public record Line(String sku, int quantity, BigDecimal unitPrice) {}

    static OrderView from(Order order) {
        var lines = order.items().stream()
                .map(i -> new Line(i.sku(),i.quantity(),i.unitPrice())).toList();
        return new OrderView(order.id(),order.customerId(),order.status(),order.total(),
                order.createdAt(),lines,order.cancelledAt(),order.cancelReason());
    }
}
