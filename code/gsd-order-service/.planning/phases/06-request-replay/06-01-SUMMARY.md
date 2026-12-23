---
phase: 06-request-replay
plan: 01
requirements-completed: [KEY-01]
---

# Race two submissions

The assembled example exercises this outcome. The same key returns the first receipt after cancellation and produces one order under contention.

Inspect `src/main/java/com/example/orders/application/OrderService.java` and `src/test/java/com/example/orders/OrderApiTest.java`. Recheck with `mvn "-Dtest=OrderApiTest#replay+race" test`. This is a retrospective reference record. The integrated build is the evidence available here. No separate Git commit or assistant execution is claimed.

## Limits

A transaction-scoped advisory lock serializes each pair under PostgreSQL READ COMMITTED. An expired record is deleted lazily on reuse.
