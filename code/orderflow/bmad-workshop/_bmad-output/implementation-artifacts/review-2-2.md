# Story 2.2 · Reference review

The starter returned 201 where ac2RollsBack expected 409. The contention test counted twenty creations instead of one. The unavailableCatalog case expected 409 but got 422 because the ignored shortage allowed a later key to control the diagnostic.

The reference change checks the return value of Stock.reserve once inside OrderService.place. An unchecked shortage refusal reaches the transaction interceptor before the HTTP advice translates it. No tests, migrations, build or security configuration change.

| Claim | Evidence to inspect | Reference result |
| :--- | :--- | :--- |
| AC1 | ac1Reserves | Success, order and local event recorded |
| AC2 | ac2RollsBack | 409 for B, no earlier deduction or partial purchase |
| AC3 | ac3LastUnit | One winner and nineteen refusals |
| AC4 | ac4OutboxFailure | Injected final write failure leaves no committed purchase |
| Regression | unavailableCatalog, ownership, validation, unauthenticated, noPersistenceFromApi | All five pass |

The candidate passed nine methods. Accept the narrow classroom repair after independent reproduction. Leave production approval open. Run the same checks with real issuer integration, realistic lock contention and a representative workload before making operational claims. A green test result never moves a live ticket by itself.
