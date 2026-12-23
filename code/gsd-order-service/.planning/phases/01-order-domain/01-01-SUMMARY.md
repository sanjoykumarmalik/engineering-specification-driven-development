---
phase: 01-order-domain
plan: 01
requirements-completed: []
---

# Protect monetary arithmetic

The assembled example exercises this outcome. Half-even ties differ and adding USD to EUR fails.

Inspect `src/main/java/com/example/orders/domain/Money.java` and `src/test/java/com/example/orders/MoneyTest.java`. Recheck with `mvn "-Dtest=MoneyTest#rounding" test`. This is a retrospective reference record. The integrated build is the evidence available here. No separate Git commit or assistant execution is claimed.

## Limits

Rounding the final total once gives 20.03 for two units at 10.015. Unit rounding yields 20.04. Confirm which number the receipt promises.
