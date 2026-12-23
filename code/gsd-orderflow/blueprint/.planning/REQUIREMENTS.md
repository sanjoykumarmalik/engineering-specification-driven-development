# Requirements

## v1 Requirements

- [ ] **FOUND-01**: Apply V1 once on an empty database and verify that applying again requires no new migration.
- [ ] **ORDER-01**: Validate 1 to 50 distinct lines. Return the first failure in SKU order for a valid cart.
- [ ] **ORDER-02**: Return 201, an order identifier and PENDING_PAYMENT after a successful purchase.
- [ ] **ORDER-03**: Commit all decrements together. Reject insufficient stock with 409 and preserve balances. One unit admits one of twenty callers.
- [ ] **ACCESS-01**: Require authentication. Return a known order to its owner and 404 for a different buyer or unknown order.
- [ ] **EVENT-01**: Write one OrderCreated row in the same transaction. Abort the purchase if that insert fails.
- [ ] **VERIFY-01**: Rehearse checkout over HTTP, expose duplicate purchase behavior and record a public traffic hold.

## Traceability

| Requirement | Phase | Status |
| :--- | :--- | :--- |
| FOUND-01 | Phase 1 | Pending |
| ORDER-01 | Phase 2 | Pending |
| ORDER-02 | Phase 2 | Pending |
| ORDER-03 | Phase 2 | Pending |
| ACCESS-01 | Phase 2 | Pending |
| EVENT-01 | Phase 2 | Pending |
| VERIFY-01 | Phase 3 | Pending |
