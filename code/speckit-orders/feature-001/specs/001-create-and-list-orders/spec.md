# Feature specification · Create and list orders

Feature 001 · Agreed teaching example · 2026-12-23

A desk operator records a supply request. A second operator needs to compare the original slip with the recorded lines, including separate entries for the same product. Only synthetic customer references are allowed in this exercise.

## Clarifications

### Session 2026-12-23

- Q. What identifies a customer? A. A syntactically valid customer reference. No directory is consulted.
- Q. Do repeated product codes collapse? A. Keep every line in submitted order.
- Q. Does submitting the same request twice recover the first order? A. Each successful submission creates a distinct order. After a lost response, investigate before resubmitting.
- Q. What does listing mean? A. Return all exact matches as one collection in ascending order of canonical lowercase UUID text. Never infer recency from that order.

## User Scenarios & Testing

### User Story 1 · Record a slip (P1)

The operator needs a receipt with an order identifier. Test independently by submitting a slip and comparing the receipt with the original.

1. Given C1 and PEN × 2, PAD × 1, PEN × 3, when the operator submits the slip, then the receipt contains a new UUID, C1, PLACED and all three lines in the original sequence.
2. Given one valid line followed by a zero quantity, when submitted, then reject the entire request with a machine-readable problem and retain no new order.
3. Given two identical valid submissions, when both succeed, then their identifiers differ.

### User Story 2 · Reconcile a customer's slips (P2)

The operator wants all orders for one reference. Test with known orders for C1 and C10 plus an unused C2.

1. Given two C1 orders and one C10 order, when listing C1, then both C1 receipts appear exactly once in identifier order. No C10 receipt appears.
2. Given no C2 orders, when listing C2, then return an empty collection.
3. Given a missing or malformed customer reference, when listing, then report an input problem without returning a collection.

### Edge cases

Fifty valid lines are accepted even when all share one product code. Fifty-one are rejected. Quantity one and 999 are valid. Zero, 1000 and fractional quantities are invalid. Lowercase references and references containing spaces are invalid. No automatic trimming or case conversion is part of this contract.

## Requirements

- **FR-001** A successful submission MUST persist one new order, assign a UUID and return the customer reference, identifier, PLACED status and every line unchanged in order. Repeated codes are allowed.
- **FR-002** Customer references and product codes MUST contain 1 through 32 uppercase ASCII letters or digits. A slip MUST contain 1 through 50 non-null lines with an integer quantity from 1 through 999 each. Reject invalid input as a machine-readable problem without creating any order. The customer rule applies to listing too.
- **FR-003** A valid lookup MUST return every matching order once in ascending canonical UUID text order with the original sequence of lines, including an empty collection for no matches.
- **FR-004** The result MUST exclude every order belonging to another reference, including a longer reference sharing the requested prefix.

## Success Criteria

- **SC-001** Three lines on the example slip yield three matching receipt lines and three matching lines on reread. A rejected mixed slip leaves the order count unchanged for that customer.
- **SC-002** In the three-order fixture, a C1 lookup returns exactly the two expected identifiers in order and a C2 lookup returns zero.

## Scope

No catalog, prices, payment, inventory, delivery, cancellation, caller authentication, retry deduplication or pagination. The fixture is small and local. Customer selection grants no confidentiality.
