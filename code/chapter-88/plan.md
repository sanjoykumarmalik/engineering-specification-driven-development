# Time and reservation plan

The isolated model serializes decisions after a conceptual order lock. For an eventual Spring implementation, record a verified deadline, lock the order before deciding, evaluate authoritative time, lock its stock in ascending SKU order and write all effects in one transaction. A late payment referral is a separate operational concern.

## Constitution check

- I. Enumerate all modeled schedules and compare stock and event totals.
- II. Test before, equality and absent deadline explicitly.
- III. Force payment competition, injected failure and worker repetition. Real database tests and payment reconciliation remain release blockers.
