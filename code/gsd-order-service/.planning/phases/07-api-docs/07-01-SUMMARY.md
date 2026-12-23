---
phase: 07-api-docs
plan: 01
requirements-completed: []
---

# Compare documented operations

The static contract describes four operations. The default HTTP rehearsal exercised their principal outcomes. The generated Springdoc comparison remains open.

Inspect `docs/openapi.json` and `scripts/uat.ps1`. Check service behavior with `mvn "-Dtest=OrderApiTest" test`. This is a retrospective reference record. The integrated build is the evidence available here. No separate Git commit or assistant execution is claimed.

## Limits

Generated paths alone cannot establish error semantics or retention. Check the static document against independent HTTP results.
