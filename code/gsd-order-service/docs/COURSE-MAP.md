# Part XVIII · GSD course reading guide

Begin at [the service root](../README.md). For a live build use a new repository and the same interview brief. For the workshop use the assembled reference, the reversible source patch and the local checks. The source milestones are snapshots. The planning records teach how to reconstruct the decisions.

| Course topic | Book chapter | Exercise |
| :--- | :--- | :--- |
| 1 · Specifications and context loss | 91–92 | Ask a fresh session to recover cancellation, then compare the answer with ORD-03 |
| 2 · GSD lineage, setup and loop | 91 | Verify the pinned project-local installer and inspect the [command guide](COMMANDS.md) |
| 3 · Planning workspace | 91–92 | Find the current blocker in [STATE.md](../.planning/STATE.md) and distinguish research from decisions |
| 4 · Greenfield initialization | 91–92 | Turn the [interview](PRD.md) into ten requirement IDs and two milestones |
| 5 · Discuss and lock decisions | 93 | Recalculate two units at 10.015 before approving [domain context](../.planning/phases/01-order-domain/01-CONTEXT.md) |
| 6 · Plan and verify tasks | 93 | Review [01-01](../.planning/phases/01-order-domain/01-01-PLAN.md) and [01-02](../.planning/phases/01-order-domain/01-02-PLAN.md) |
| 7 · Waves and commits | 94 | Validate nine plans and compare the first and second Maven snapshots |
| 8 · Verify, repair and ship | 94 and 96 | Inspect the [problem response repair](../.planning/phases/02-order-api/02-02-PLAN.md), then run the HTTP walkthrough |
| 9 · Brownfield | 95 | Map a [legacy returns change](legacy-returns.md) without a Java upgrade |
| 10 · Small changes, debugging and milestones | 94–96 | Diagnose [currency input](../.planning/debug/currency.md), pause, resume and audit v1.1 |
| 11 · Java team configuration | 95 | Inspect [config.json](../.planning/config.json) and separate the two Maven build roots |
| 12 · Team conventions and misuse | 91, 95 and 96 | Challenge [CLAUDE.md](../CLAUDE.md) with a proposed schema change and decide when to skip orchestration |
| A · Commands | 91–96 | [Command lookup with version notes](COMMANDS.md) |
| B · One-page feature loop | 96 | [One feature on one page](COMMANDS.md) |

## Two useful review drills

**A deliberate gap.** In an isolated copy change the validation field key in ApiExceptionHandler from field to path. Run `mvn "-Dtest=OrderControllerTest" test`. Read the assertion failure. Capture the body and expected JSON path in the phase 2 UAT sheet. Restore field, rerun the focused check and the full suite, then repeat the HTTP trial. If the status alone passes before and after, explain why a mobile client still needs the field key.

**A misleading release claim.** The outbox test captures a stable event ID twice after a timeout. Ask which line proves a Kafka consumer committed exactly one business effect. No such line exists in the producer. Design a consumer inbox keyed by event ID and test the duplicate effect independently. Record the outcome before closing the milestone.

## Additional reading

Review the installed GSD Core command files and configuration template first. For library-level behavior consult [Spring Boot testing](https://docs.spring.io/spring-boot/reference/testing/), [Spring Kafka](https://docs.spring.io/spring-kafka/reference/), [springdoc-openapi](https://springdoc.org/) and [HTTP problem details](https://www.rfc-editor.org/rfc/rfc9457).
