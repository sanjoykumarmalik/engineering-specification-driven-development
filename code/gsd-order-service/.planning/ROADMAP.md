# Roadmap

## Milestone v1.0

### Phase 1: Order domain and persistence

**Goal**: Lock UUID identity, two-decimal HALF_EVEN unit rounding, ordered embedded lines, optimistic version and Flyway-only changes. Defer HTTP until the aggregate round trip works.
**Requirements**: ORD-01, ORD-03, NFR-02
**Depends on**: Project baseline
**Plans**: 2 plans

- [x] 01-01-PLAN.md — Protect monetary arithmetic
- [x] 01-02-PLAN.md — Persist the aggregate

### Phase 2: HTTP contract

**Goal**: Use /api/orders and immutable DTOs. Return a relative Location, 204 for repeat cancellation and 409 when shipped. Reject lowercase codes.
**Requirements**: ORD-01, ORD-02, ORD-03, NFR-01
**Depends on**: Phase 1
**Plans**: 2 plans

- [x] 02-01-PLAN.md — Create, fetch and cancel
- [x] 02-02-PLAN.md — Repair the validation response

### Phase 3: Customer history

**Goal**: Use zero-based pages of 1 to 100 records ordered by creation time and UUID descending. Defer cursor paging.
**Requirements**: ORD-04
**Depends on**: Phase 2
**Plans**: 1 plans

- [x] 03-01-PLAN.md — Protect the history query

## Milestone v1.1

### Phase 4: Atomic creation event

**Goal**: Insert one OrderPlaced row in the same database transaction after the order flush. No external publish on the request path.
**Requirements**: EVT-01
**Depends on**: Phase 3
**Plans**: 1 plans

- [x] 04-01-PLAN.md — Force the final write to fail

### Phase 5: Kafka relay

**Goal**: Keep the relay disabled by default. Mark delivery only after acknowledgement. Carry the same event ID on a retry.
**Requirements**: EVT-02
**Depends on**: Phase 4
**Plans**: 1 plans

- [ ] 05-01-PLAN.md — Replay the acknowledgement gap

### Phase 6: Idempotent create

**Goal**: Use a customer and UUID key with a 24-hour validity interval. Compare the serialized request record, including line order and decimal scale.
**Requirements**: KEY-01
**Depends on**: Phase 5
**Plans**: 1 plans

- [x] 06-01-PLAN.md — Race two submissions

### Phase 7: API contract

**Goal**: Keep the reviewed static contract and an optional springdoc profile. List the differences before shipping.
**Requirements**: DOC-01
**Depends on**: Phase 6
**Plans**: 1 plans

- [ ] 07-01-PLAN.md — Compare documented operations
