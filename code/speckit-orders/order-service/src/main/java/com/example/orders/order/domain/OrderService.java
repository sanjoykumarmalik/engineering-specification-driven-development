package com.example.orders.order.domain;

import com.example.orders.order.persistence.*;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.example.orders.order.domain.OrderFailure.Cause.*;

@Service
public class OrderService {
    public record NewLine(String sku, int quantity, BigDecimal unitPrice) {}
    public record History(List<OrderView> content, int page, int size, long totalElements) {}
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final Clock clock;

    public OrderService(CustomerRepository customers, OrderRepository orders, Clock clock) {
        this.customers = customers;
        this.orders = orders;
        this.clock = clock;
    }

    private void requireCustomer(String id) {
        if (!customers.existsById(id)) throw new OrderFailure(UNKNOWN_CUSTOMER);
    }

    @Transactional
    public OrderView place(String customerId, List<NewLine> items) {
        requireCustomer(customerId);
        var seen = new HashSet<String>();
        var lines = new ArrayList<OrderLine>();
        for (var item : items) {
            if (!seen.add(item.sku())) throw new OrderFailure(DUPLICATE_SKU);
            lines.add(new OrderLine(item.sku(), item.quantity(), item.unitPrice()));
        }
        var order = new Order(customerId, lines, clock.instant());
        if (order.total().precision() > 19) throw new OrderFailure(TOTAL_OVERFLOW);
        return OrderView.from(orders.save(order));
    }

    private Order load(UUID id) {
        return orders.findById(id).orElseThrow(() -> new OrderFailure(MISSING_ORDER));
    }

    @Transactional(readOnly=true)
    public OrderView get(UUID id) {
        return OrderView.from(load(id));
    }

    @Transactional(readOnly=true)
    public History list(String customerId, int page, int size) {
        requireCustomer(customerId);
        var result = orders.findByCustomerIdOrderByCreatedAtDescIdDesc(customerId, PageRequest.of(page,size));
        return new History(result.stream().map(OrderView::from).toList(), page, size, result.getTotalElements());
    }

    @Transactional
    public OrderView cancel(UUID id, String reason) {
        var order = load(id);
        if (!order.cancel(reason, clock.instant())) throw new OrderFailure(SHIPPED);
        orders.flush();
        return OrderView.from(order);
    }
}
