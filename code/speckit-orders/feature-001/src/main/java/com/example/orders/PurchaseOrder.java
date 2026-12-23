package com.example.orders;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "orders")
class PurchaseOrder {
    @Id UUID id;
    @Version Long version;
    String customerId;
    String status;

    @ElementCollection
    @CollectionTable(name = "order_lines", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "position")
    List<Line> lines = new ArrayList<>();

    protected PurchaseOrder() {}

    PurchaseOrder(CreateOrder request) {
        id = UUID.randomUUID();
        status = "PLACED";
        customerId = request.customerId();
        request.lines().forEach(item -> lines.add(new Line(item)));
    }

    OrderView view() {
        var items = lines.stream().map(line -> new Item(line.sku, line.quantity)).toList();
        return new OrderView(id, customerId, status, items);
    }
}

@Embeddable
class Line {
    String sku;
    int quantity;

    protected Line() {}

    Line(Item item) {
        sku = item.sku();
        quantity = item.quantity();
    }
}
