package com.example.orders.application;

import com.example.orders.api.dto.*;
import com.example.orders.domain.Order;
import com.example.orders.persistence.OrderRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    public static final class KeyReuse extends RuntimeException {}
    public record Results(List<Receipt> items, int page, int size, long totalElements) {}
    private final OrderRepository orders;
    private final JdbcTemplate db;
    private final Clock clock;
    private final ObjectMapper json;

    public OrderService(OrderRepository orders, JdbcTemplate db, Clock clock, ObjectMapper json) {
        this.orders = orders;
        this.db = db;
        this.clock = clock;
        this.json = json;
    }

    @Transactional
    public Receipt place(CreateOrder request, UUID key) {
        try {
            UUID customer = request.customerId();
            String body = json.writeValueAsString(request);
            if (key != null) {
                // Wait for this customer/key pair before checking its committed receipt.
                db.queryForObject("select pg_advisory_xact_lock(hashtextextended(?, 0))",
                        (rs, n) -> true, customer + "/" + key);
                db.update("delete from replay where customer_id=? and request_key=? and expires_at <= clock_timestamp()",
                        customer, key);
                var previous = db.queryForList("select request_body,response_body from replay where customer_id=? and request_key=?",
                        customer, key);
                if (!previous.isEmpty()) {
                    var entry = previous.getFirst();
                    if (!body.equals(entry.get("request_body"))) throw new KeyReuse();
                    return json.readValue((String) entry.get("response_body"), Receipt.class);
                }
            }
            var lines = request.lines().stream().map(CreateOrder.Item::domain).toList();
            var order = orders.saveAndFlush(Order.create(customer, lines, clock.instant()));
            var receipt = Receipt.from(order);
            var event = UUID.randomUUID();
            String payload = json.writeValueAsString(Map.of("eventId", event, "type", "OrderPlaced",
                    "orderId", order.id(), "occurredAt", order.createdAt(), "schemaVersion", 1));
            db.update("insert into outbox(event_id,order_id,payload) values (?,?,?)", event, order.id(), payload);
            if (key != null) {
                db.update("insert into replay values (?,?,?,?,clock_timestamp()+interval '24 hours')",
                        customer, key, body, json.writeValueAsString(receipt));
            }
            return receipt;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot store or recover receipt", e);
        }
    }

    @Transactional(readOnly = true)
    public Receipt get(UUID id) {
        return Receipt.from(orders.findById(id).orElseThrow());
    }

    @Transactional
    public void cancel(UUID id) {
        orders.findById(id).orElseThrow().cancel();
        orders.flush();
    }

    @Transactional(readOnly = true)
    public Results list(UUID customer, int page, int size) {
        var found = orders.findByCustomerIdOrderByCreatedAtDescIdDesc(customer, PageRequest.of(page, size));
        return new Results(found.stream().map(Receipt::from).toList(), page, size, found.getTotalElements());
    }
}
