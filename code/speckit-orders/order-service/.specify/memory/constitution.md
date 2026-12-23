# Order Service constitution

Version 1.0.0 · Ratified 23 December 2026

I. Test each story first. Show a failing assertion that identifies the missing behaviour. Require a clean Maven verification before acceptance. A compilation failure alone cannot describe a missing business rule.

II. Group by feature. Controllers must use the domain service. The API must never reference persistence and the domain must never reference Spring Web. Run LayeringRulesTest to keep database concerns out of HTTP.

III. Agree on the contract first. Review each operation under specs before changing code. Compare examples, required fields, status codes and responses with MockMvc to protect clients.

IV. Preserve data. Only Flyway changes the schema. Validate it on startup. Represent EUR as BigDecimal and numeric(19,2), time as UTC Instant. Check persisted values after a fresh read. Require a new migration for every correction.

V. Return RFC 9457 problem details. Give business failures stable type URIs and keep framework validation failures recognizable by status and media type. Test both. Never make clients parse a stack trace.

VI. Prefer simple code. Record a concrete reason and an alternative in research before adding libraries. Review the POM diff to prevent accidental dependencies.

VII. In an operational build expose health and info only, use structured logging and omit identifying data. Inspect endpoints and logs with synthetic orders. The classroom build without Actuator cannot pass this release gate.

VIII. Validate input at the HTTP boundary. Reject unknown properties and invalid lines. Inspect tracked files for secrets. Keep the local example on loopback until identity, authorization and pricing controls exist.

Changing a MUST requires a reviewed amendment, version bump, impact on templates and a migration note. Reviewers check all eight rules before and after planning. Breaking changes increment major, new obligations minor and wording corrections patch.
