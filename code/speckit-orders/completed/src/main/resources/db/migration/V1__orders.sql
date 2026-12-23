create table orders (
    id uuid primary key,
    customer_id varchar(32) not null,
    status varchar(16) not null check (status in ('PLACED','SHIPPED','CANCELLED')),
    version bigint not null
);
create index orders_customer on orders(customer_id, id);

create table order_lines (
    order_id uuid references orders(id),
    position integer not null,
    sku varchar(32) not null,
    quantity integer not null check (quantity between 1 and 999),
    primary key (order_id, position)
);
