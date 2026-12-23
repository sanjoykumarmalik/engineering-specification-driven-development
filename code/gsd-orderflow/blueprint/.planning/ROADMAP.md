# Roadmap · OrderFlow

## Phases

- [ ] **Phase 1: Foundation**
- [ ] **Phase 2: Reservation**
- [ ] **Phase 3: Release**

## Phase Details

### Phase 1: Foundation

**Goal**: One migration followed by zero changes on the second pass.

**Requirements**: FOUND-01

**Plans**: 1 plan

- [ ] 01-01-PLAN.md — Start a disposable data store

### Phase 2: Reservation

**Goal**: All nine checks pass. One unit admits one request. Refusal and failed outbox insertion leave no partial purchase.

**Requirements**: ORDER-01, ORDER-02, ORDER-03, ACCESS-01, EVENT-01

**Plans**: 2 plans

- [ ] 02-01-PLAN.md — Establish a failing reservation example
- [ ] 02-02-PLAN.md — Enforce atomic reservation

### Phase 3: Release

**Goal**: Twelve successful checks and an explicit account of the remaining integration work.

**Requirements**: VERIFY-01

**Plans**: 1 plan

- [ ] 03-01-PLAN.md — Rehearse release
