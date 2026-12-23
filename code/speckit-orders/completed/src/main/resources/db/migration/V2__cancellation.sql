alter table orders add column reason varchar(500);
alter table orders add column cancelled_at timestamp(6) with time zone;
alter table orders add constraint cancellation_receipt check (
    (status = 'CANCELLED' and reason is not null and cancelled_at is not null)
    or (status <> 'CANCELLED' and reason is null and cancelled_at is null)
);
