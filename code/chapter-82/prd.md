# OrderFlow placement requirements

## Scope of the exercise

FR-1. An authenticated customer can submit `POST /orders` with a lines array of one through fifty distinct items. Each item has a case-sensitive SKU matching `[A-Z0-9-]{1,32}` and a JSON integer quantity from 1 through 1000. Reject repeated SKUs, malformed data and invalid quantities with 400.

FR-2. Evaluate valid lines in ascending SKU order. At the first failing SKU return 422 for an absent or inactive item, or 409 for insufficient active stock. Identify the failing SKU in the problem response. An earlier shortage takes priority over a later missing item.

FR-3. Reserve every requested quantity together, creating an order and its lines. Return 201 with an identifier and status `PENDING_PAYMENT`. A refusal leaves no committed changes from the attempt. A lost reply can mean an unknown outcome.

FR-4 and FR-5. Later lifecycle transitions and release of unpaid orders after a proposed fifteen minutes require separate approval and implementation.

FR-6. Record one `OrderCreated` outbox row in the placement transaction. Broker delivery and further events are future obligations.

FR-7. `GET /orders/{id}` returns 200 with identifier and status for the owner. For another subject or an absent order return 404. Listing remains deferred.

## Quality register

| ID | Obligation | Evidence or follow-up |
| :--- | :--- | :--- |
| NFR-1 | Proposed p95 under 300 ms at 200 placement requests per second | Pending representative load experiment |
| NFR-2 | Prevent oversell | Story 2.2, contention and accounting checks |
| NFR-3 | Future at-least-once delivery with duplicate tolerance | Pending relay and consumer work |
| NFR-4 | Trusted issuer, audience orderflow, subject ownership | Controlled ownership tests plus separate real issuer verification |
| NFR-5 | Future exact money and currency rules | Deferred to pricing |
