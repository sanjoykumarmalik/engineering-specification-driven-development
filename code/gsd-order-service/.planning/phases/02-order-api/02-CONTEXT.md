# Phase 2 · HTTP contract

## Locked decisions

Use /api/orders and immutable DTOs. Return a relative Location, 204 for repeat cancellation and 409 when shipped. Reject lowercase codes.

## Scope

Review ORD-01, ORD-02, ORD-03, NFR-01. Reopen these decisions if the counterexample in research changes the expected outcome.
