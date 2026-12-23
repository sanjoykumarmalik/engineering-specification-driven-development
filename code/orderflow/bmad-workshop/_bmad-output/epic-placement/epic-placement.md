---
type: epic
title: Customers can place a complete order and find it again
refined: true
risk: high
after: []
sources: ["_bmad-output/planning-artifacts/prd.md"]
companions: ["_bmad-output/planning-artifacts/architecture.md"]
---
# E2 · Order placement

The validation endpoint from 2.1 already exists in the exercise baseline. This local backlog models the remaining work. The owner lookup is present, while listing needs a separate design.

## Requirements

- **REQ-01:** WHEN a basket contains a shortage, the service shall refuse the entire purchase without durable changes.
- **REQ-02:** WHEN concurrent requests compete for one unit, the service shall accept exactly one eligible buyer in the controlled twenty-request exercise.
- **REQ-03:** WHEN a purchase is accepted, its lines, stock change and creation record shall commit together.
- **REQ-04:** WHEN a buyer requests order history, the service shall return only that buyer's orders in a stable, newest-first sequence.

## Story Coverage Matrix

| Story | Requirements | Boundary |
| :--- | :--- | :--- |
| 2.2 | REQ-01, REQ-02, REQ-03 | Existing POST operation |
| 2.3 | REQ-04 | Owner history after the ordering and paging decision |
