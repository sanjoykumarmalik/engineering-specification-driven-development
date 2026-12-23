---
phase: 01-order-domain
plan: 02
requirements-completed: [NFR-02]
---

# Persist the aggregate

The assembled example exercises this outcome. The aggregate reloads with A before B and 0 or 51 lines fail.

Inspect `src/main/java/com/example/orders/domain/Order.java` and `src/test/java/com/example/orders/TestDatabase.java`. Recheck with `mvn "-Dtest=OrderRepositoryTest,MoneyTest" test`. This is a retrospective reference record. The integrated build is the evidence available here. No separate Git commit or assistant execution is claimed.

## Limits

Rounding the final total once gives 20.03 for two units at 10.015. Unit rounding yields 20.04. Confirm which number the receipt promises.
