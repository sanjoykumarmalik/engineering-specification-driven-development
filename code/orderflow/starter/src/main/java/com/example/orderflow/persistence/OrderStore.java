package com.example.orderflow.persistence;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.example.orderflow.model.Line;
import com.example.orderflow.model.OrderView;

@Repository
public class OrderStore {
    private final JdbcTemplate db;

    public OrderStore(JdbcTemplate db) { this.db = db; }

    public void append(String owner, OrderView order, List<Line> lines) {
        db.update("insert into purchase_order(id, owner_id, status) values (?,?,?)",
                order.id(), owner, order.status());
        for (Line line : lines) {
            db.update("insert into order_line(order_id, sku, quantity) values (?,?,?)",
                    order.id(), line.sku(), line.quantity());
        }
        db.update("insert into outbox(event_id, order_id, event_type) values (?,?,?)",
                UUID.randomUUID(), order.id(), "OrderCreated");
    }

    public Optional<OrderView> find(String owner, UUID id) {
        return db.query("select status from purchase_order where id = ? and owner_id = ?",
                (rs, row) -> new OrderView(id, rs.getString("status")), id, owner)
            .stream().findFirst();
    }
}
