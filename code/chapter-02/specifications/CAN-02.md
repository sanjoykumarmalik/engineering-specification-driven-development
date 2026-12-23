# CAN-02 · Commit a single winning transition

Teaching case · Revision 1.0 · Accepted for the in-memory model by the fictional Order Operations team

## Decision

Both packing and cancellation require a placed order. Whichever valid transition commits first wins. Customer click time and worker scan time cannot establish the winner. A failed attempt must leave the entire prior snapshot unchanged, including all pending work.

## Boundary

One prepaid order, one shipment, one store instance. The authenticated caller has already passed an action-specific permission check. Build the key with the trusted tenant and requested order number. Supply a previously observed version and a non-null action. The store starts with no pending work. Pending entries express intent only.

Check the key first. A mismatch returns NOT_FOUND. A cancelled order returns ALREADY_CANCELLED. Packing or dispatched returns TOO_LATE. A placed order with a mismatched version returns STALE. Only a matching placed order may advance. The version must have room for one increment. An overflow aborts the call without changing the snapshot.

## Acceptance examples

Start each row with North order 407 at PLACED, version 7. Each action presents version 7 unless stated. C means CANCEL and P means PACK. The cancellation bundle contains CONFIRM_CANCELLATION followed by REQUEST_REFUND. The packing bundle contains START_PACKING. The order of entries is for inspection, without a delivery guarantee.

| Check | Attempts | Results in call order | Final stage and version | Entire pending list |
| :--- | :--- | :--- | :--- | :--- |
| R01 | C | APPLIED | CANCELLED 8 | Cancellation bundle |
| R02 | P | APPLIED | PACKING 8 | Packing bundle |
| R03 | P then C | APPLIED, TOO_LATE | PACKING 8 | Packing bundle |
| R04 | C then P | APPLIED, ALREADY_CANCELLED | CANCELLED 8 | Cancellation bundle |
| R05 | C then C | APPLIED, ALREADY_CANCELLED | CANCELLED 8 | Cancellation bundle |
| R06 | P then P | APPLIED, TOO_LATE | PACKING 8 | Packing bundle |
| R07 | C at version 6 | STALE | PLACED 7 | Empty |
| R08 | C for South 407 | NOT_FOUND | PLACED 7 | Empty |
| R09 | C for North 408 | NOT_FOUND | PLACED 7 | Empty |
| R10 | C and P submitted independently | One of the R03 or R04 histories | Winner at 8 | Winner's bundle only |

The Java checks use these identifiers. R10 reports results in C, P order regardless of execution order. R03 and R04 independently exercise both serial histories. CAN-01 continues to govern eligibility. A database transaction, recovery across restarts, message delivery, payment settlement and response replay remain outside this model.
