package com.example.orders;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class OrderService {
    private final OrderRepository orders;

    OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    public OrderView place(CreateOrder request) {
        return orders.save(new PurchaseOrder(request)).view();
    }

    @Transactional
    public OrderView cancel(UUID id, String reason) {
        var order = orders.findById(id).orElseThrow(MissingOrder::new);
        order.cancel(reason);
        orders.flush();
        return order.view();
    }

    @Transactional(readOnly = true)
    public List<OrderView> list(String customerId) {
        return orders.findByCustomerIdOrderByIdAsc(customerId)
                .stream().map(PurchaseOrder::view).toList();
    }
}
