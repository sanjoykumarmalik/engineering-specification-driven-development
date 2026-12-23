## Context

A nullable UTC instant per SKU lets a hold end without a scheduler. One line has one evaluation instant. A writer must serialize changes on the same row.

## Decisions

For a future implementation, add suspend_until as a PostgreSQL timestamp with time zone. Use microsecond precision. Read database clock time separately after acquiring each row lock. A null deadline means no suspension. Keep sorted processing and rollback.

## Open questions

Who may set and shorten deadlines? How is the operator action audited? These remain release blockers.
