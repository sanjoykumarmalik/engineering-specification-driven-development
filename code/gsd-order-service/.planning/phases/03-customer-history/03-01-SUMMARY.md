---
phase: 03-customer-history
plan: 01
requirements-completed: [ORD-04]
---

# Protect the history query

The assembled example exercises this outcome. Capped pages exclude the other customer and ties are stable.

Inspect `src/main/java/com/example/orders/persistence/OrderRepository.java` and `src/test/java/com/example/orders/OrderApiTest.java`. Recheck with `mvn "-Dtest=OrderApiTest#paging" test`. This is a retrospective reference record. The integrated build is the evidence available here. No separate Git commit or assistant execution is claimed.

## Limits

PostgreSQL UUID ordering makes a deterministic tie breaker. New inserts can still move offset pages.
