package com.example.orders.application;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxRelay {
    public interface Publisher { void send(String orderId, String payload) throws Exception; }
    private final JdbcTemplate db;

    public OutboxRelay(JdbcTemplate db) { this.db = db; }

    @Transactional(rollbackFor = Exception.class)
    public boolean publishOne(Publisher publisher) throws Exception {
        var rows = db.queryForList("select * from outbox where sent_at is null order by event_id limit 1 for update skip locked");
        if (rows.isEmpty()) return false;
        var row = rows.getFirst();
        publisher.send(row.get("order_id").toString(), (String) row.get("payload"));
        db.update("update outbox set sent_at=clock_timestamp() where event_id=?", row.get("event_id"));
        return true;
    }
}
