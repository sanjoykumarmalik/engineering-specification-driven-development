create table customer (
    id varchar(20) primary key,
    name varchar(200) not null
);
insert into customer(id,name) values ('C-100','North Retail'),('C-200','Beacon Stores');
create table orders (
    id uuid primary key,
    customer_id varchar(20) not null references customer(id),
    status varchar(20) not null check(status in ('PLACED','SHIPPED','CANCELLED')),
    total numeric(19,2) not null check(total >= 0),
    created_at timestamptz not null
);
create index customer_history on orders(customer_id,created_at desc,id desc);
create table order_line (
    order_id uuid references orders(id) on delete cascade,
    position integer not null,
    sku varchar(40) not null,
    quantity integer not null check(quantity > 0),
    unit_price numeric(19,2) not null check(unit_price > 0),
    primary key(order_id,position),
    unique(order_id,sku)
);
