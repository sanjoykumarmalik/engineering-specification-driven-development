# Return unpaid stock

## User story 1

As a shopper, I want an on-time accepted payment to protect the promised goods.

## User story 2

As a stock controller, I want overdue unpaid reservations released once even when jobs repeat.

## Requirements

- EX1. A new pending order carries a verified deadline fifteen minutes after its recorded placement instant. Missing deadlines require manual review.
- EX2. A recorded payment may win only while pending and strictly before the deadline at authoritative evaluation. Refer new late payment attempts for reconciliation without applying them.
- EX3. At or after the deadline, a successful scan of a pending order cancels it, restores every reserved unit once and appends one cancellation event.
- EX4. Failure before commit leaves the prior state and all effects unchanged. Repeated scans of paid or cancelled orders do nothing.

## Clarifications

Provider timestamps alone confer no priority. The owner of the payment exception queue reconciles late receipts. Repeated delivery of an already accepted payment requires separate payment identity handling.

## Reservation conservation review

With two units held and three available, one release yields five available and one new cancellation event. A second release is forbidden. An aborted release leaves three available and no cancellation event. Reconcile a late receipt with payment operations.
