# OrderFlow · Architecture for placement

A customer can submit a basket or retrieve a single purchase they own. The approved placement result is a complete reservation with a pending purchase or a refusal with no durable changes. This describes the target. The starter deliberately violates the shortage decision. See the [PRD](prd.md) and [locking decision](ADR-003.md).

## Project and package map

Open the directory containing [pom.xml](../../pom.xml). The Maven parent fixes Spring Boot 3.5.7. Java 21, ArchUnit 1.4.1, embedded PostgreSQL support 2.1.0 and the PostgreSQL 16.12 binaries are specified there. Spring Boot dependency management supplies the remaining managed versions. For dependency review inspect the effective POM in the build environment.

| Location under src/main/java/com/example/orderflow | Responsibility | Boundary to review |
| :--- | :--- | :--- |
| [OrderFlowApplication.java](../../src/main/java/com/example/orderflow/OrderFlowApplication.java) | Start the application | Component scanning begins above the feature packages |
| [api](../../src/main/java/com/example/orderflow/api/) | OrderController validates requests, OrderAdvice translates refusals | No repository access or SQL |
| [application](../../src/main/java/com/example/orderflow/application/) | OrderService orchestrates placement and owner lookup, Refusal carries business failures | Own the transaction and let refusals escape |
| [model](../../src/main/java/com/example/orderflow/model/) | Line and OrderView carry validated values | No managed entity in an HTTP response |
| [persistence](../../src/main/java/com/example/orderflow/persistence/) | StockRepository locks, Stock evaluates availability, OrderStore writes purchases and events | One data source for JPA and JDBC |
| [config](../../src/main/java/com/example/orderflow/config/) | SecurityConfig establishes stateless bearer authentication | Check the issuer and audience independently of mocked principals |

The larger design would put order, inventory, outbox and shared concerns in separate feature packages. In this slice the order API and application code handle placement, inventory lives in Stock and StockRepository, and OrderStore owns the outbox insert. Keep these operations in one database transaction even if packages move. A relay, state machine and payment adapter require new stories. Never add a second source tree to make the illustration compile.

## Write path and transaction

1. Spring Security authenticates the request. OrderController checks for a usable subject and passes the subject and validated lines to the service.
2. OrderService.place opens the default REQUIRED transaction when called through the Spring proxy without an existing transaction. Reject duplicate SKUs before performing any writes.
3. Sort the distinct keys and acquire a pessimistic write lock for each stock row in that order. A missing or inactive item and a quantity shortfall are different decisions. Stop at the first failing key. An unchecked Refusal must cross the service boundary to trigger rollback.
4. Generate the UUID and write purchase_order, order_line and outbox through the transaction-bound JDBC connection. JPA tracks stock changes. Preserve the single transaction manager and shared data source. Independent commits would invalidate AC4.
5. Return the pending identifier and status after a successful service commit. A connection failure after commit leaves the client unsure. A blind retry can create another order.

## HTTP and storage contracts

| Request or condition | Outcome | Independent check |
| :--- | :--- | :--- |
| POST /orders with a valid basket | 201 and PENDING_PAYMENT | ac1Reserves |
| Invalid lines or duplicate SKU | 400 | validation |
| Absent or inactive SKU | 422 and failing SKU | unavailableCatalog |
| Short active SKU | 409 and failing SKU | ac2RollsBack |
| Missing bearer credentials | 401 | unauthenticated |
| Authenticated principal with blank subject | 403 in controller | Inspect separately with an appropriate fixture |
| GET /orders/{id} | 200 for owner, 404 for another owner or an absent ID | ownership |

OrderAdvice builds ProblemDetail for Refusal. Authentication and framework binding errors can follow different handlers. Do not infer the same body for every status. Use [application.properties](../../src/main/resources/application.properties) for environment variable names. Keep actual values out of Git. Validate signing keys, issuer, audience and expiry with a controlled issuer before deployment.

Flyway owns [V1__schema.sql](../../src/main/resources/db/migration/V1__schema.sql). Hibernate validates it. The purchase key is a UUID. The line key includes purchase and SKU. The event has its own UUID with a unique order and event type pair. Today the status constraint permits only PENDING_PAYMENT. New statuses need a migration before application code can store them.

## Operations and testing

The local OrderCreated record contains identifiers and event type. Before adding a relay, agree on a versioned payload, ordering key, retry policy and duplicate handling. A future expiry worker must compete with payment through one conditional transition, release stock at most once and withstand two instances scanning the same order. No scheduler or message broker is installed.

[OrderFlowTest](../../src/test/java/com/example/orderflow/OrderFlowTest.java) combines MockMvc and real PostgreSQL. The optional containers profile uses postgres:16.12. [ArchitectureTest](../../src/test/java/com/example/orderflow/ArchitectureTest.java) examines compiled API dependencies. It cannot detect an ignored boolean. Inspect stock, purchase, lines and outbox after a refusal. Exercise a real issuer and HTTP transport separately.

Before an operational trial propose structured logs with a correlation ID, status and refusal category. Exclude tokens and customer payloads. Measure request latency, lock waits, pool saturation and outbox age. Trace an individual placement from ingress through commit using low-cardinality labels for metrics. These observations and the p95 target remain planned. A concurrency test on one SKU provides no latency benchmark.
