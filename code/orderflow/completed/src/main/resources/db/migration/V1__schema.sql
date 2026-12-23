CREATE TABLE stock (
    sku varchar(32) PRIMARY KEY,
    available integer NOT NULL CHECK (available >= 0),
    active boolean NOT NULL
);
CREATE TABLE purchase_order (
    id uuid PRIMARY KEY,
    owner_id text NOT NULL,
    status text NOT NULL CHECK (status = 'PENDING_PAYMENT')
);
CREATE TABLE order_line (
    order_id uuid REFERENCES purchase_order(id),
    sku varchar(32) REFERENCES stock(sku),
    quantity integer NOT NULL CHECK (quantity BETWEEN 1 AND 1000),
    PRIMARY KEY (order_id, sku)
);
CREATE TABLE outbox (
    event_id uuid PRIMARY KEY,
    order_id uuid NOT NULL REFERENCES purchase_order(id),
    event_type text NOT NULL CHECK (event_type = 'OrderCreated'),
    UNIQUE (order_id, event_type)
);
