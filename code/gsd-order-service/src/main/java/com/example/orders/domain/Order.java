package com.example.orders.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Entity(name = "Purchase")
@Table(name = "orders")
public class Order {
    @Id private UUID id;
    @Version private Long version;
    private UUID customerId;
    private Instant createdAt;
    @Enumerated(EnumType.STRING) private OrderStatus status;
    private BigDecimal total;
    private String currency;

    @ElementCollection
    @CollectionTable(name = "order_lines", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "position")
    private List<OrderLine> lines = new ArrayList<>();

    protected Order() {}

    public static Order create(UUID customer, List<OrderLine> items, Instant now) {
        if (items == null || items.isEmpty() || items.size() > 50) {
            throw new IllegalArgumentException("Expected 1 to 50 lines");
        }
        var order = new Order();
        order.id = UUID.randomUUID();
        order.customerId = Objects.requireNonNull(customer);
        order.createdAt = now.truncatedTo(ChronoUnit.MICROS);
        order.status = OrderStatus.PLACED;
        order.lines.addAll(List.copyOf(items));
        var sum = Money.zero(items.getFirst().price().currency());
        for (var line : items) sum = sum.plus(line.total());
        order.total = sum.amount();
        order.currency = sum.currency().getCurrencyCode();
        return order;
    }

    public void cancel() {
        if (status == OrderStatus.SHIPPED) throw new OrderNotCancellableException();
        if (status != OrderStatus.CANCELLED) status = OrderStatus.CANCELLED;
    }

    public UUID id() { return id; }
    public UUID customerId() { return customerId; }
    public Instant createdAt() { return createdAt; }
    public OrderStatus status() { return status; }
    public List<OrderLine> lines() { return List.copyOf(lines); }
    public Money total() { return new Money(total, Currency.getInstance(currency)); }
}
