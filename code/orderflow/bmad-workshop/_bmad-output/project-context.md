# OrderFlow team context

Use Java 21 and the supplied Spring Boot 3.5.7 Maven build. Run `mvn clean verify` as an ordinary user with the embedded PostgreSQL 16 test environment or use `mvn -Pcontainers clean verify` on an approved Docker workstation. Record the profile used.

The starter intentionally violates the all-or-nothing rule. An unavailable line must cause a conflict and leave no purchase, line, outbox row or stock decrement from that attempt. Preserve the approved examples. Ask the product owner about conflicts between evidence and the story.

Keep order decisions inside the application service transaction. Use sorted stock locks. Keep persistence out of the HTTP layer. Never edit an applied migration, suppress a failing check, weaken authorization or copy secrets into prompts. Do not add payment, retry, broker delivery or expiry behavior to the reservation repair.

In a repair session, read the reviewed story and tests first. Report the failing observation and proposed paths before editing. Change only the approved scope. The reviewer runs independent checks and owns the decision to merge.

## Working agreements

Build with Maven 3.9.11 and JDK 21. Keep packages under `com.example.orderflow`. Use constructor injection. Keep HTTP records separate from persistent entities. The controller obtains the owner from the JWT subject. Never trust a client-supplied owner. Return a ProblemDetail for a business refusal.

Use the existing JPA stock repository and JDBC order writer on the same data source. Pass identifiers and values across the web boundary. Keep the API independent of persistence. Schema changes require a new versioned Flyway migration and a review of existing records. Money and expiry are outside this exercise. Resolve decimal scale, currency, time source and retry semantics before adding them.

Read the PRD for customer outcomes, architecture.md for boundaries and ADR-003 for the lock decision. Reconcile any conflict before editing. A successful local outbox insert is evidence of a local record only. Keep test fixtures synthetic. Redact credentials, bearer tokens and customer data from evidence.
