# 001 · Storage

| Relation | Keys and ownership | Invariant |
| :--- | :--- | :--- |
| customer | id varchar(20) | The referenced customer must exist |
| orders | UUID id, customer_id FK | PLACED initially, exact numeric(19,2) total and timestamptz created_at |
| order_line | order_id FK and position form the key | Unique SKU per order, positive quantity and price |

V1 indexes customer_id, created_at descending and id descending. Deleting a parent cascades to its lines. A database constraint cannot enforce the sum across rows here. Recompute from the returned items in an independent test.
