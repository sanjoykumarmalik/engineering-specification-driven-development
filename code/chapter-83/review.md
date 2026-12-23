# Reservation repair review

Record the revision, JDK, Maven version and PostgreSQL profile. Assign a reviewer before changing the starter.

| Question | Observation to record |
| :--- | :--- |
| What fails before the edit? | Name the three failed tests and distinguish incorrect responses from setup errors. |
| Which decision is ignored? | Locate the return from reserve and its caller. |
| What can change? | Limit the repair to OrderService.java. Preserve the tests, build and migrations. |
| Who owns rollback? | Trace the runtime exception through the transactional boundary to the HTTP advice. |
| What changed after verification? | Record the full suite count and the two independent stock observations. |
| What remains outside scope? | List identity verification, event transport and recovery after a lost reply. |

Give the reviewer the diff and test reports. Record a separate decision for the proposed new test.
