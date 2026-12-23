## MODIFIED Requirements

### Requirement: Evaluate a line

OrderFlow SHALL evaluate distinct SKU lines in ascending ASCII order. For each line it SHALL refuse missing or inactive stock with 422 before considering suspension. While the evaluation instant after acquiring the line lock is strictly before its nonnull suspension deadline, OrderFlow SHALL refuse the active SKU with 409 and code STOCK_SUSPENDED. Otherwise it SHALL refuse insufficient stock with 409. It SHALL identify the first failing SKU and stop.

#### Scenario: Inactive and insufficient

- **WHEN** inactive A has zero available and one is requested
- **THEN** the outcome is 422 with SKU A

#### Scenario: Earlier shortage

- **WHEN** B is unknown and A has too little even though B appears first in the request
- **THEN** the outcome is 409 for insufficient A

#### Scenario: One microsecond remaining

- **WHEN** active A has no stock and suspension ends one microsecond after evaluation
- **THEN** the outcome is 409 with SKU A and code STOCK_SUSPENDED

#### Scenario: Deadline equality

- **WHEN** active A has one available and one is requested exactly at its suspension deadline
- **THEN** A qualifies for reservation

#### Scenario: Late suspension

- **WHEN** A qualifies and active B remains suspended
- **THEN** the outcome is 409 with SKU B and code STOCK_SUSPENDED and no reservation survives
