create table orders (
    id uuid primary key,
    customer_id uuid not null,
    created_at timestamptz not null,
    status varchar(16) not null check (status in ('PLACED','CONFIRMED','SHIPPED','CANCELLED')),
    total numeric(18,2) not null check (total >= 0),
    currency varchar(3) not null,
    version bigint not null
);
create table order_lines (
    order_id uuid references orders(id),
    position integer not null,
    sku varchar(32) not null,
    quantity integer not null check (quantity between 1 and 1000),
    unit_price numeric(12,2) not null check (unit_price >= 0),
    currency varchar(3) not null,
    primary key (order_id,position)
);
