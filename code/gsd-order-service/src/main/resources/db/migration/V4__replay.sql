create table replay (
    customer_id uuid not null,
    request_key uuid not null,
    request_body text not null,
    response_body text not null,
    expires_at timestamptz not null,
    primary key(customer_id,request_key)
);
