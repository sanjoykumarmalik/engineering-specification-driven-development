alter table orders add column version bigint not null default 0;
alter table orders add column cancelled_at timestamptz;
alter table orders add column cancel_reason varchar(500);
alter table orders add constraint valid_receipt check (
    (status = 'CANCELLED' and cancelled_at is not null and cancel_reason is not null)
    or (status <> 'CANCELLED' and cancelled_at is null and cancel_reason is null)
);
