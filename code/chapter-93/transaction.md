# ADR-003 · One placement, one stock decision

**Decision for the OrderFlow rehearsal.** The service validates the basket before touching stock, rejects duplicate SKUs and requests active inventory in ascending natural SKU order. Lock each requested stock row for write before deciding eligibility and quantity. Report the first failure in that order. Keep all stock effects, one purchase, its lines and one local creation record within one PostgreSQL transaction. An unchecked refusal escapes the transactional service method. Translate it into a response at the web boundary.

## Why

The warehouse needs every line or none. Different caller order must preserve diagnostics. A count of nonnegative stock cannot detect a second accepted order with no matching decrement. Review the AC3 purchase count and quantity together.

## Rejected for this experiment

Conditional updates could encode the quantity test in the write. They would require a clear classification for missing, inactive and insufficient rows. Optimistic conflict handling would require a decision on reloading and retrying the whole placement. Neither is excluded from a later measured redesign.

## Limits

Keep external publishing, payment and automatic resubmission outside this transaction. A known order can be read only by its owner. Lost replies do not imply rollback. A second request currently represents a new purchase. Changing SKU identity, introducing another writer, adding another store or observing unacceptable lock waits reopens this record.

## Examples for review

1. Submit B then A. A has five and B has zero. Expect B in the 409 response and A still at five.
2. Submit Z then B. Z is missing and B is active but short. Expect 409 naming B. With B available, expect 422 naming Z and no committed B debit.
3. Refuse the outbox insert after purchase writes. Expect no effects from this attempt.
4. Race twenty requests for the final unit. Expect one accepted purchase, nineteen conflicts, one creation record and zero units left.
