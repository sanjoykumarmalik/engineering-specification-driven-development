## ADDED Requirements

### Requirement: Accept a complete basket

The service SHALL accept an authenticated POST /orders containing 1 to 50 distinct lines with a case-sensitive SKU matching `[A-Z0-9-]{1,32}` and an integer quantity from 1 through 1000. On success it SHALL return 201 with an order identifier and status PENDING_PAYMENT. Invalid lines and duplicate SKUs SHALL return 400 without creating an order.

#### Scenario: Three of five

- **WHEN** Maya orders three units of active A with five available
- **THEN** the response is 201 with a new identifier and PENDING_PAYMENT, A has two available and the stored line records three

#### Scenario: Repeated SKU

- **WHEN** a buyer submits two lines for A
- **THEN** the service returns 400 without reserving A

### Requirement: Refuse unavailable lines in order

The service SHALL inspect valid lines in ascending ASCII SKU order and identify the first failing SKU in a problem response. Missing or inactive stock SHALL return 422. Insufficient active stock SHALL return 409. A refusal SHALL preserve the previous balances and create no order, line or event.

#### Scenario: Later shortage

- **WHEN** A has five available and B has zero and the buyer requests one of each active item
- **THEN** the response is 409 with sku B, A still has five and no new purchase, line or event exists

#### Scenario: Earlier shortage before missing item

- **WHEN** a buyer lists missing Z before active B with no available stock
- **THEN** the response is 409 with sku B

#### Scenario: Inactive product

- **WHEN** the buyer requests one unit of inactive C
- **THEN** the response is 422 with sku C

### Requirement: Commit one purchase with its creation record

The service SHALL reserve stock, store the order and lines, and record one OrderCreated outbox row together. Competing orders SHALL never reserve more than the available quantity.

#### Scenario: Last unit

- **WHEN** twenty independent authenticated requests each seek one unit of A and only one is available
- **THEN** one receives 201 and nineteen receive 409, A has zero left and one purchase with one line and one creation record exists

#### Scenario: Creation record refused

- **WHEN** the database rejects the creation record after the order and line inserts
- **THEN** no new purchase, line, stock decrement or creation record commits

### Requirement: Protect the purchase

The service SHALL require authentication for both operations and restrict GET /orders/{id} to the authenticated owner. A different buyer and an unknown identifier SHALL produce the same 404 outcome.

#### Scenario: Owner reads a known purchase

- **WHEN** Maya reads her own known order
- **THEN** the service returns 200 with its identifier and status

#### Scenario: Another buyer

- **WHEN** Ravi requests Maya's order by identifier
- **THEN** the service returns 404

#### Scenario: No credentials

- **WHEN** a caller requests a purchase or submits a basket without authentication
- **THEN** the service returns 401
