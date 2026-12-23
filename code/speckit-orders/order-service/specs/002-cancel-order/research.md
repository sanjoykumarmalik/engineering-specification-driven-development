# 002 · Why a version

A read followed by an unconditional update can cancel an order that just shipped. A version predicate makes the second update fail if the first transaction committed. Pessimistic locks would hold a database lock for the duration of each decision. Keep the optimistic approach while contention is rare.

Shipping writers must also advance the version. Raw SQL that bypasses the version check invalidates this guarantee. The shipped fixture prepares data before cancellation and does not model a live writer.
