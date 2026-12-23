package com.example.orders.order.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Entity(name="Purchase")
@Table(name="orders")
public class Order {
    @Id private UUID id;
    @Version private Long version;
    private String customerId;
    @Enumerated(EnumType.STRING) private OrderStatus status;
    private Instant createdAt;
    private Instant cancelledAt;
    private String cancelReason;
    private BigDecimal total;

    @ElementCollection
    @CollectionTable(name="order_line", joinColumns=@JoinColumn(name="order_id"))
    @OrderColumn(name="position")
    private List<OrderLine> items = new ArrayList<>();

    protected Order() {}

    public Order(String customerId, List<OrderLine> lines, Instant now) {
        this.id = UUID.randomUUID();
        this.customerId = customerId;
        this.createdAt = now.truncatedTo(ChronoUnit.MICROS);
        this.status = OrderStatus.PLACED;
        this.items.addAll(lines);
        this.total = lines.stream().map(OrderLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean cancel(String reason, Instant at) {
        if (status == OrderStatus.SHIPPED) return false;
        if (status == OrderStatus.PLACED) {
            status = OrderStatus.CANCELLED;
            cancelReason = reason;
            cancelledAt = at.truncatedTo(ChronoUnit.MICROS);
        }
        return true;
    }

    public UUID id() { return id; }
    public String customerId() { return customerId; }
    public String status() { return status.name(); }
    public BigDecimal total() { return total; }
    public Instant createdAt() { return createdAt; }
    public Instant cancelledAt() { return cancelledAt; }
    public String cancelReason() { return cancelReason; }
    public List<OrderLine> items() { return List.copyOf(items); }
}
