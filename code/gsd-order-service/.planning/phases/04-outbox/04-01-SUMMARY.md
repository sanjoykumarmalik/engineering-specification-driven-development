---
phase: 04-outbox
plan: 01
requirements-completed: [EVT-01]
---

# Force the final write to fail

The assembled example exercises this outcome. A failed event leaves no order or replay record.

Inspect `src/main/resources/db/migration/V3__outbox.sql` and `src/test/java/com/example/orders/OrderApiTest.java`. Recheck with `mvn "-Dtest=OrderApiTest#rollback" test`. This is a retrospective reference record. The integrated build is the evidence available here. No separate Git commit or assistant execution is claimed.

## Limits

Forcing a final insert failure tests rollback better than merely counting the rows after a success.
