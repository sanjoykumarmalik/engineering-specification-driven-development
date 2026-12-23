# Implementation plan · 002

Use the original Maven build and Java 21, Spring MVC, Hibernate and PostgreSQL. Keep versioned writes in one service transaction. Resolve UUID and validate input before lookup. Flush through the repository so Spring can translate optimistic locking failures. Convert entities to response records before leaving the transaction. Use UTC microseconds for the first receipt. Preserve original creation JSON by omitting null receipt fields.

## Constitution review

The interface and rejection examples live under contracts. The service owns one transaction. V2 extends V1 and Hibernate validates the result. Run the six tests on feature 001 before the migration and repeat with all ten tests after implementation. Review the work log and unresolved race coverage. Use local synthetic data. No shipping route, access control, event publication or identity service is added.

## Compatibility

The version 001 contract represents the earlier release. Consumers of GET must support SHIPPED and CANCELLED before this change. Inspect existing rows before applying V2, particularly any previous CANCELLED records. A database with historical cancellations and no trustworthy receipt requires a separate migration decision. Stop rollout if any are found. Test mixed-version writers separately before considering deployment.

## Named tests

In CAN-01 through CAN-06 order use cancelOnce, retryKeepsReceipt, rejectShipped, invalidReason, unknownOrder and staleWriter. Reserve T001 for compatibility analysis. Use T002 through T007 for these tests. The final case proves the persistence portion only.
