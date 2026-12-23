package com.example.orders.api.dto;

import com.example.orders.domain.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public record Receipt(UUID id, UUID customerId, Instant createdAt, OrderStatus status,
                      List<Line> lines, BigDecimal total, String currency) {
    public record Line(String sku, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}

    public static Receipt from(Order order) {
        var items = order.lines().stream().map(line -> new Line(line.sku(), line.quantity(),
                line.price().amount(), line.total().amount())).toList();
        return new Receipt(order.id(), order.customerId(), order.createdAt(), order.status(),
                items, order.total().amount(), order.total().currency().getCurrencyCode());
    }
}
