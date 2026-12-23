# Part XVII · Spring Boot and BMAD coverage guide

Use [the assembled workshop](bmad-workshop/README.md) to see the planning documents beside the application. For the gradual route start at [Chapter 81](../../book/chapter-81.md). The two routes teach the same reservation repair. Do not combine both setup sequences.

| Crash-course topic | Where to study it | What you can verify |
| :--- | :--- | :--- |
| 1 · Why start with a specification? | Chapters 81 and 82 | A successful HTTP response can conceal a missing reservation |
| 2 · Phases, routes, roles and handoffs | Chapters 81, 82 and 84 | Follow the brief through product, architecture, product owner, development and review |
| 3 · Spring Boot setup and context | [Chapter 81](../../book/chapter-81.md) and [project context](bmad-workshop/_bmad-output/project-context.md) | Inspect the Java tree and reviewed instructions. Local installation adds the tooling |
| 4 · Analysis and requirements | [Chapter 82](../../book/chapter-82.md) and [PRD](bmad-workshop/_bmad-output/planning-artifacts/prd.md) | Seven functional and five quality IDs with explicit scope |
| 5 · Architecture and ADR | [Architecture](bmad-workshop/_bmad-output/planning-artifacts/architecture.md) and [ADR-003](bmad-workshop/_bmad-output/planning-artifacts/ADR-003.md) | Package ownership, transaction, deployment questions and one executable architecture rule |
| 6 · Epics, stories and readiness | [Epic map](bmad-workshop/_bmad-output/planning-artifacts/epics.md) and [readiness](bmad-workshop/_bmad-output/planning-artifacts/readiness.md) | Four epics and thirteen stories. Native ticket exercise covers remaining E2 work |
| 7 · Sprint to working Java | [Chapter 83](../../book/chapter-83.md) and [opening snapshot](bmad-workshop/_bmad-output/implementation-artifacts/sprint-status.yaml) | Reproduce three failures, repair Story 2.2 and verify nine methods |
| 8 · QA and test design | [Chapter 85](../../book/chapter-85.md), [test map](../chapter-89/coverage.csv) and [Chapter 89](../../book/chapter-89.md) | Review acceptance criteria, break a layer rule and challenge test evidence. Optional Test Architect tooling is outside the core installation |
| 9 · Quick changes and inherited systems | [Chapter 84](../../book/chapter-84.md) and [Chapter 86](../../book/chapter-86.md) | Design a retry policy and migration sequence. Chapter 86 provides a separate GSD comparison |
| 10 · Adoption and improvement | Chapters 84 and 90 | Measure review quality and define the next pilot decision |
| A · Workflow reference | [Chapter 82](../../book/chapter-82.md) and [version record](../chapter-21/specifications/version-record.md) | Match each intention to installed skills before invoking it |
| B · Architecture checklist | [architecture.md](bmad-workshop/_bmad-output/planning-artifacts/architecture.md) | Check build, packages, transaction, errors, storage, security, events, scheduling, tests and operations |
| C · Terminology | [Glossary](../../book/appendices/appendix-l.md) | Cross-check project and method vocabulary |

## Differences that matter

- This release uses Java 21, Spring Boot 3.5.7, Maven and `com.example.orderflow`. The classroom service has one deployable unit and responsibility-based packages. The larger feature-based design is a direction for expansion.
- The exercise reports the first failing SKU in sorted order. It does not aggregate every invalid item. AC4 also forces the event insert to fail, making the transaction promise observable.
- The human-readable planning and implementation folders follow the course layout. Under the book's BMAD 7.2.1 baseline, the local Product Owner ticket tree is a separate working format. The initial YAML snapshot is maintained for teaching. No automatic update of that file is assumed.
- The included slice supports validation, stock reservation, owner lookup and a local creation record. Listing, payment, expiry, fulfillment, external event delivery, live identity integration and a load target are separate obligations. The retry proposal and framework upgrade are design exercises.
- The reproducible repair starts with a failing service. The Initializr walkthrough teaches project setup. The book does not claim that an assistant produced the whole application from an empty repository.
