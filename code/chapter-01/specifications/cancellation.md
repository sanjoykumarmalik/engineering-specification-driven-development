# CAN-01 · Self-service cancellation eligibility

Version 1.0 · Teaching case · Decision owner in this scenario: Order Operations

An authenticated caller with the cancellation permission asks whether one order can be cancelled. The application supplies a trusted, nonblank tenant identifier. Tenant identifiers are canonical and case-sensitive. An absent order is represented by null. An existing order has a non-null tenant and a known stage. This exercise models one order with a single shipment.

Only a placed order remains eligible. Packing starts when the order store records PACKING. A printed label, a clock time and a carrier scan have no independent effect on eligibility. An earlier cancellation has its own outcome.

| Case | Order visibility | Stage | Expected decision |
| :--- | :--- | :--- | :--- |
| C01 | Missing | — | NOT_FOUND |
| C02 | Another tenant | Any | NOT_FOUND |
| C03 | Same tenant | PLACED | ALLOW |
| C04 | Same tenant | PACKING | TOO_LATE |
| C05 | Same tenant | DISPATCHED | TOO_LATE |
| C06 | Same tenant | CANCELLED | ALREADY_CANCELLED |

Visibility takes precedence over stage. All calls are side-effect free. ALLOW means that the caller may attempt a conditional transition. It carries no guarantee that the write will succeed.

The order store, concurrent updates, refunds, permission checks and transport responses are outside this decision. A new stage requires a policy decision before release.
