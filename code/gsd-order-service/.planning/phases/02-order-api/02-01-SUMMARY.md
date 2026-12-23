---
phase: 02-order-api
plan: 01
requirements-completed: [ORD-01, ORD-02, ORD-03]
---

# Create, fetch and cancel

The assembled example exercises this outcome. The missing-order detail distinguishes the route from a missing handler.

Inspect `src/main/java/com/example/orders/api/OrderController.java` and `src/test/java/com/example/orders/OrderApiTest.java`. Recheck with `mvn "-Dtest=OrderApiTest#fetch+transitions" test`. This is a retrospective reference record. The integrated build is the evidence available here. No separate Git commit or assistant execution is claimed.

## Limits

Simulate both confirmed and shipped states with database fixtures. There is no public transition to those states.
