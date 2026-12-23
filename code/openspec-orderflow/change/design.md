## Context

One issuer supplies a buyer subject. One database owns stock, purchases, lines and the local creation record. The storefront can present lines in any order.

## Goals / Non-Goals

Preserve inventory, report the first failing SKU consistently and show the buyer a pending purchase. No claim is made about settlement, broker delivery or repeated intent.

## Decisions

1. Validate at the HTTP boundary, including line and quantity bounds. Reject duplicate SKUs before locking.
2. Sort distinct SKU keys in ascending ASCII order and acquire pessimistic write locks in that order. This reduces an obvious cycle between baskets submitted in reverse order. Other writers must follow a compatible convention.
3. Use a Spring service transaction over one data source. A shortage raises an unchecked refusal. HTTP advice maps the exception outside the service. Write order, lines and one outbox record inside the transaction.
4. Use the authenticated subject for lookup. Restrict the query by both subject and identifier. A known foreign order and a missing one both return 404.
5. Use Java 21, Maven, Spring Boot 3.5.7, JPA for stock, JDBC for order records and Flyway V1. Keep persistence dependencies out of the API package.

## Risks / Trade-offs

Lock waits can increase latency on popular SKUs. A contention test is only a controlled sample. Losing an HTTP reply can lead to a second purchase. The identity decoder in the tests cannot establish production issuer behavior.

## Migration Plan

Start in an isolated empty database. Validate the migration and run the approved fixtures. Hold real traffic. Discard training data through the environment owner. Never undo a real reservation by deleting a migration.

## Open Questions

Who investigates an ambiguous purchase? What releases unpaid stock? What will consume creation events? Resolve these before any public rollout.
