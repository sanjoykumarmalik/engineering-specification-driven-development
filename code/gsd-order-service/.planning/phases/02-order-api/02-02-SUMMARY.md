---
phase: 02-order-api
plan: 02
requirements-completed: [NFR-01]
---

# Repair the validation response

The assembled example exercises this outcome. The first error identifies lines. Invalid currencies return 400.

Inspect `src/main/java/com/example/orders/api/ApiExceptionHandler.java` and `src/test/java/com/example/orders/OrderApiTest.java`. Recheck with `mvn "-Dtest=OrderApiTest#problems" test`. This is a retrospective reference record. The integrated build is the evidence available here. No separate Git commit or assistant execution is claimed.

## Limits

Simulate both confirmed and shipped states with database fixtures. There is no public transition to those states.
