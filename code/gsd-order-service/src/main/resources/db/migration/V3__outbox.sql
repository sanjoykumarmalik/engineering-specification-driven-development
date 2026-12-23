create table outbox (
    event_id uuid primary key,
    order_id uuid not null unique references orders(id),
    payload text not null,
    sent_at timestamptz
);
create index pending_events on outbox(event_id) where sent_at is null;
