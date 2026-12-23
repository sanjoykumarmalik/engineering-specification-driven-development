---
id: 2
type: story
title: Reserve every line atomically
parent: epic-placement
covers: ["REQ-01", "REQ-02", "REQ-03"]
context: ["_bmad-output/planning-artifacts/architecture.md", "_bmad-output/implementation-artifacts/2-2-atomic-stock-reservation.md"]
after: []
refined: true
hitl: false
risk: high
---
# Reserve every line atomically

## Requirements

- **REQ-01:** WHEN an active requested SKU is short, the service shall return 409 naming that SKU and leave no committed purchase, line, event or deduction.
- **REQ-02:** WHEN twenty eligible requests each seek the only unit, the service shall commit one purchase and reject nineteen.
- **REQ-03:** WHEN event insertion fails, the service shall roll back the entire placement transaction.

## Verification

Use the [approved examples](../../implementation-artifacts/2-2-atomic-stock-reservation.md). AC1 and AC4 exercise REQ-03 in success and failure. AC2 tests REQ-01. AC3 tests REQ-02. The refined flag represents the classroom starting decision. Confirm scope again before using a live workflow.
