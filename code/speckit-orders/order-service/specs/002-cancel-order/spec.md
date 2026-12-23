# 002 · Cancel an order

P1. A support representative cancels the extra purchase while preserving an accurate record. When a connection drops after the decision, repeating a valid request must leave the first receipt intact.

- CAN-01 A PLACED order becomes CANCELLED with its original amount, first reason and cancellation time.
- CAN-02 A valid repeat succeeds and preserves the original receipt even if the explanation changes.
- CAN-03 SHIPPED refuses cancellation and stays SHIPPED.
- CAN-04 Reject a missing, blank or overlong reason before changing state.
- CAN-05 A missing reference reports absence without creating a record.
- CAN-06 A stale writer must fail and leave the winning transition intact.

## Clarifications and acceptance

The reason limit is 500 UTF-16 code units. Exclude the zero character. Validate the request even on repeat. A conflicting concurrent write can report a conflict. Read again before retrying. Success means all six examples pass and the receipt survives a fresh lookup. Shipping is a fixture, with no public shipping action. Refunds and notifications are separate decisions.
