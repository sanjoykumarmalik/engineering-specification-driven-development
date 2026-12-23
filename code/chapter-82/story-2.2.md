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
