# ADR-24 · Record a claim against the current case revision

Proposed for the North exception desk. Supports REQ-2 and INV-1 in the [product requirements](../../chapter-23/specifications/product-requirements.md).

## Forces and alternatives

A queue read may be stale by the time a supervisor clicks. Choosing the last writer silently removes responsibility from the first lead. A client-only button lock protects one browser. A transactional conditional change at the authoritative store can decide across clients.

## Decision

Resolve tenant, site and actor through trusted application context. Check authority before revealing state. For an authorized claim, reject a closed case first, then an unexpected revision and then an existing owner. Record the winning assignment, new revision, decision and required outgoing work in one transaction. A failed conditional update requires a scoped reread before explaining the current disposition. The original decision on a lost response needs its own operation record.

| Scenario | Winner | Losing response | Required observation |
| :--- | :--- | :--- | :--- |
| Meera and Ravi read revision 1 | Meera commits | STALE for Ravi | One owner at revision 2 |
| Ravi refreshes after Meera commits | Existing owner remains | TAKEN for Ravi | No takeover or increment |
| Resolution commits before the claim | Closure | CLOSED | No fresh assignment |

## Consequences

A caller can receive a conservative rejection when the view is stale. The service must expose a refresh path. Put claim latency, rejection reasons and unresolved age in the operating review. Keep raw personal details out of routine logs. A rollback must preserve claims and outstanding offers.

## Evidence required before rollout

Race two independent clients against shared storage. Interrupt the reply after commit. Present an unauthorized site and a stale revision. Inspect durable state and outgoing records. The chapter model verifies only the selected serial histories. Review reassignment separately from first claim.
