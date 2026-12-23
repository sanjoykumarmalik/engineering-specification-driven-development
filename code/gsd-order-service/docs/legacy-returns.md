# Legacy shop · A second repository exercise

The inherited shop uses Java 11, Spring Boot 2.7, javax imports, an oversized order service and a custom ApiError. Development has relied on automatic DDL. Production uses Liquibase. Treat these as interview statements until proven against the actual checkout. Keep its .planning folder separate from the reference service.

## Map first

Use onboarding or the codebase mapping command. Record the parent POM, compiler release, persistence profiles, production changelog root, transaction annotations, existing API status codes, refund client and test database choice. Match every claim to a file or mark it unknown. Compare a focused concerns pass with the map. Recheck the map after merging a change to shared infrastructure.

## Preserve the seam

| Case | Characterization observation | Change constraint |
| :--- | :--- | :--- |
| Known shipped order | Record returned identifier, owner and shipment evidence | Return requests refer to this order only |
| Missing purchase | Existing service method returns null in this example | Translate at the new boundary without changing the old caller |
| Cancelled purchase | Capture the legacy response and confirm the refund port stays silent | Reject the new return without altering history |
| Repeated approval | Capture call count and persisted approval state | One refund instruction per approved return |

## Split before coding

First write characterization tests around the existing lookup in its Java 11 harness. Run them before modifying the service. Then introduce a returns package, immutable request classes and a constructor-injected ReturnService. Keep the old API error envelope and minimize changes at the order seam. Map a request to the original owner and eligible lines. Have an authorized reviewer approve or refuse it.

Use a new Liquibase changelog included by the production root. Verify it against a disposable PostgreSQL instance built from the prior release. Record a unique refund instruction in the approval transaction. Simulate delivery failure and repeat approval before connecting any real payment system. Treat the Boot 3 migration and adoption of records or ProblemDetail as separate milestones.

This is a design and characterization exercise. The inherited monolith and refund provider are not part of the runnable service.
