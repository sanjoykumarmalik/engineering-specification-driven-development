# Story 2.2 · Atomic reservation

As a storefront customer I need every requested item to be available together so a failed order leaves my basket unreserved.

Traces to FR-3, NFR-2 and ADR-003. Preserve FR-2 diagnostics and the local FR-6 obligation.

| Criterion | Given and when | Then |
| :--- | :--- | :--- |
| AC1 | A has five and the request asks for three | 201, pending payment, two available and one matching creation record |
| AC2 | A has five and B has zero, both active, one of each requested | 409 identifying B, five A remain and no purchase, line or event survives |
| AC3 | Twenty independent requests each seek the last unit of A | One 201, nineteen 409 responses, zero remaining and one purchase with its line and event |
| AC4 | An injected failure prevents the creation event insert | The placement fails and leaves no committed change to stock, order, lines or outbox |

Use the supplied tests unchanged. The requested repair is confined to the placement decision in OrderService. No new dependencies, schema edits, authentication changes or later lifecycle features. Report the failing observation, changed path, verification outcomes and limitations to the reviewer.

## Tasks for the engineer

- [ ] Reproduce AC2 in OrderFlowTest and explain the returned status.
- [ ] Trace Stock.reserve through OrderService.place and OrderAdvice. Identify the transaction that holds A.
- [ ] Change only `src/main/java/com/example/orderflow/application/OrderService.java` so a refused reservation escapes the service as the existing shortage refusal.
- [ ] Run all nine checks. Inspect the database observations behind each criterion.
- [ ] Send the diff, report, remaining risks and reproduction instructions to a different reviewer.

## Developer notes

In the starter, a false return value is ignored. Preserve a single call for each line. Changing the response after the service returns would leave earlier deductions committed. Never make a second reservation to check the first one.

## Development record

Keep the initial packet fixed during the one-file exercise. In a separate working note record your base revision, reproduced failure, exact path changed, method results, unresolved questions and reviewer decision. After the diff review, attach that record to the ticket. The [reference review](review-2-2.md) shows the expected evidence.
