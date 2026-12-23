package com.example.orderflow.application;
import com.example.orderflow.model.*;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.orderflow.persistence.*;
import static com.example.orderflow.application.Refusal.Reason.*;

@Service
public class OrderService {
    private final StockRepository stock;
    private final OrderStore orders;

    public OrderService(StockRepository stock, OrderStore orders) {
        this.stock = stock;
        this.orders = orders;
    }

    @Transactional
    public OrderView place(String owner, List<Line> lines) {
        var sorted = new TreeMap<String, Line>();
        for (Line line : lines) {
            if (sorted.put(line.sku(), line) != null) throw new Refusal(DUPLICATE, line.sku());
        }
        for (Line line : sorted.values()) {
            String sku = line.sku();
            Stock item = stock.lockBySku(sku).filter(Stock::active)
                    .orElseThrow(() -> new Refusal(UNKNOWN, sku));
            item.reserve(line.quantity()); // Deliberate defect: ignores a refused reservation.
        }
        OrderView order = new OrderView(UUID.randomUUID(), "PENDING_PAYMENT");
        orders.append(owner, order, lines);
        return order;
    }

    @Transactional(readOnly = true)
    public OrderView read(String owner, UUID id) {
        return orders.find(owner, id).orElseThrow(() -> new Refusal(MISSING, null));
    }
}
