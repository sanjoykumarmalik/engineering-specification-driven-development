# OrderFlow backlog · Four epics and thirteen stories

Read each row as an outcome that needs evidence. “Baseline” means code is supplied for study. A production acceptance decision requires independent review. The local ticket tree deliberately contains only the two remaining E2 entries.

| Epic and story | Acceptance example | Trace and implementation evidence | Position |
| :--- | :--- | :--- | :--- |
| E1 · 1.1 Service structure | An API class imports a repository and the architecture test rejects it | ArchitectureTest and Chapter 85 probe | Baseline |
| E1 · 1.2 Flyway schema | A clean database receives all four tables and Hibernate starts | V1__schema.sql and OrderFlowTest | Baseline |
| E1 · 1.3 JWT resource server | Anonymous requests fail and a second owner cannot read the first order | NFR-4, SecurityConfig, unauthenticated and ownership | Local baseline, issuer trial open |
| E1 · 1.4 Business failures | Duplicate lines fail with 400 and an inactive SKU with 422 | FR-1 and FR-2, OrderAdvice, validation and unavailableCatalog | Baseline, regression depends on 2.2 |
| E2 · 2.1 Validate placement | Reject a malformed line before persisting a purchase | FR-1 and FR-2, OrderController, validation | Baseline |
| E2 · 2.2 Reserve atomically | Short B after valid A restores A and creates nothing | FR-3, NFR-2, ADR-003, AC1–AC4 | Ready for repair |
| E2 · 2.3 Read and list | A buyer sees only their own orders across two pages | FR-7, OrderService.read, ownership | Lookup exists, paging deferred |
| E3 · 3.1 State transitions | Reject a move directly from pending to shipped | FR-4, schema must first permit new states | Backlog |
| E3 · 3.2 Payment notification | A repeated verified payment produces one transition | FR-4, decide trusted event ID and amount checks | Backlog |
| E3 · 3.3 Release expired stock | Two workers racing payment cannot release paid stock | FR-5, define the fifteen-minute boundary and clock | Backlog |
| E4 · 4.1 Local event | Failed event insert also rolls back the purchase | FR-6, OrderStore.append and ac4OutboxFailure | Placement baseline only |
| E4 · 4.2 Relay | A crash after send permits redelivery without a second consumer effect | NFR-3, requires an agreed event contract | Backlog |
| E4 · 4.3 Event contracts | A compatible new producer still passes the old reader fixture | FR-6, define schema and compatibility rules before 4.2 | Backlog |

## Sequence the work

Start with the supplied foundation and validation. Use the local event insert from 4.1 to make the last write fail during 2.2. This dependency explains why numerical order alone is insufficient. Keep listing out of the repair. V1 has no creation timestamp for newest-first paging. A later team must choose a stable sort key and plan a migration.

For the [placement epic](../epic-placement/epic-placement.md), REQ-01 corresponds to refusal under FR-3, REQ-02 to NFR-2, REQ-03 to the atomic part of FR-3 and FR-6, and REQ-04 to the deferred list in FR-7. The broader PRD retains the performance and pricing questions. Neither becomes a passing test by assignment to an epic.
