---
phase: 05-relay
plan: 01
requirements-completed: []
---

# Replay the acknowledgement gap

The assembled example exercises this outcome. One simulated lost acknowledgement gives two identical payloads and no third send.

Inspect `src/main/java/com/example/orders/application/OutboxRelay.java` and `pom.xml`. Recheck with `mvn "-Dtest=OrderApiTest#redelivery" test`. This is a retrospective reference record. The integrated build is the evidence available here. No separate Git commit or assistant execution is claimed.

## Limits

A crash after send and before database commit can produce a second delivery. Deduplicate at the consumer in the same transaction as its effect.
