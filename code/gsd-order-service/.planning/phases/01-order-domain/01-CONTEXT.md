# Phase 1 · Order domain and persistence

## Locked decisions

Lock UUID identity, two-decimal HALF_EVEN unit rounding, ordered embedded lines, optimistic version and Flyway-only changes. Defer HTTP until the aggregate round trip works.

## Scope

Review ORD-01, ORD-03, NFR-02. Reopen these decisions if the counterexample in research changes the expected outcome.

## Decision log

| ID | Choice | Counterexample or check |
| :--- | :--- | :--- |
| D1 | Assign a UUID in Order.create and truncate the instant to microseconds | Compare the first receipt with the PostgreSQL reload |
| D2 | Use BigDecimal and Currency with half-even unit rounding | Reject mixed currency and test both ties |
| D3 | Cancel PLACED or CONFIRMED, ignore repeat cancellation and refuse SHIPPED | Check the version after a repeat |
| D4 | Use an ordered JPA element collection of embedded OrderLine values | Clear the persistence context before reading |
| D5 | Protect writes with a version column | A losing update must not overwrite a newer state |
| D6 | Use Flyway and validate the resulting schema | A missing column should fail startup |
| D7 | Run the JPA slice on PostgreSQL without database substitution | Choose native or the containers profile explicitly |

Reject automatic soft deletion, stock reservation or callback logic in this phase. The first milestone needs no external event publisher.
