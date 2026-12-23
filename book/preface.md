# Preface · What would make you change your mind?

**Engineering Specification-Driven Development**  
Sanjoy Kumar Malik · December 2026 · Release candidate 9

[Contents](contents.md) · [Chapter 1 →](chapter-01.md)

A developer shows you a passing test. The test says a customer can cancel an order before shipment. A warehouse supervisor asks whether that includes the parcel at the bottom of a sealed batch.

That question is worth keeping. It identifies a fact the program may need, a point at which responsibility changes and someone who knows what happens when the rule is wrong. Write the example while the supervisor is still in the room. Later you can ask a harder question. Would the software, the test suite or the review process notice if that decision disappeared?

This book is for engineers who write and review software, architects who choose development tools and technical leads who must decide whether a change is ready. Its central exercise is to take one disputed behavior and follow it from a conversation through a specification, implementation, failed check, repair and eventual handover.

## Where the story goes

North is a fictional warehouse operation. The early chapters examine cancellation, address corrections and shipping labels. Later, Meera, Ravi and Maya need to settle who owns an unresolved case at shift change. A reminder about an invitation must never persuade someone that responsibility has already transferred. The same question follows the team through four development frameworks.

The examples evolve as the scope changes. The reader in [Chapter 48](chapter-48.md) assumes a single authorized tenant. [Chapter 60](chapter-60.md) removes that assumption. The later decision DENY answers a different question from the earlier REJECT. The first concerns authority or invalid scope. The second concerns a mismatch inside the narrower snapshot exercise. Consult the contract in the chapter you are running before transferring an example into another setting.

## Eight ways through the book

| Your immediate question | Suggested route | What to produce |
| :--- | :--- | :--- |
| How do I write an executable rule? | [1](chapter-01.md), [3](chapter-03.md), [6](chapter-06.md), [7](chapter-07.md), [70](chapter-70.md) | A boundary example that catches a deliberate error |
| How do I show that I extended a framework? | [28](chapter-28.md), [40](chapter-40.md), [52](chapter-52.md), [58](chapter-58.md), [59](chapter-59.md) | One before-and-after demonstration with a rollback |
| Can I trust an AI-assisted change? | [16](chapter-16.md) through [20](chapter-20.md), then [63](chapter-63.md), [67](chapter-67.md) and [71](chapter-71.md) | A repeatable trial with protected expectations |
| How do I take this into an enterprise? | [60](chapter-60.md), [68](chapter-68.md), [73](chapter-73.md) through [80](chapter-80.md) | A scoped pilot, recovery procedure and adoption decision |
| How do I apply this in Spring Boot? | [81](chapter-81.md) through [90](chapter-90.md) | An OrderFlow reservation repair, extension review and release rehearsal |
| How do I start a Spring Boot service with GSD? | [91](chapter-91.md) through [96](chapter-96.md) | A three-phase roadmap, verified implementation and a project capability |
| How do I start with OpenSpec? | [97](chapter-97.md) through [100](chapter-100.md) | An archived first capability and a tested project schema |
| How do I start with GitHub Spec Kit? | [101](chapter-101.md) through [104](chapter-104.md) | A two-feature service, a custom task template and evidence checks |

If you prefer to start with code, run the [workstation check](appendices/appendix-a.md) and [debug the snapshot reader](appendices/appendix-b.md). The first two failures are intentional.

## How to use the companion projects

Each chapter has a directory under `code`. Follow its README for the working directory and parameters. Unless a section says otherwise, run repository-level commands from the folder containing `book`, `code` and `scripts`. Preserve the extracted hierarchy. The integrated exercises reuse adjacent chapters.

1. **Predict the result.** Read the case before opening the supplied solution. Identify a nearby input that would change the answer.
2. **Run the starter.** Confirm the expected discrepancy and check that the comparison actually ran. A compiler failure proves nothing about the rule.
3. **Repair a copy.** Keep the original program, expectations and runner available. If you use Claude Code, give it the smallest useful context and review the resulting diff.
4. **Compare the observations.** Reproduce the named case, run the broader suite and explain one important condition that neither test establishes.

Chapters 61 through 80 form a workbook. Each models a different policy using a small Java state machine. Start a fresh history for each row. An event label stands for an observation that a real system would have to establish. A missing transition yields INVALID. A self-transition may record a meaningful event even when the name of the state stays the same.

In these programs, a standalone invocation can exit successfully after printing a recognized but incorrect decision. The independent case reader compares the decision with its expected value. The omission exercises remove one event from a valid history to demonstrate which missing observations a state checker can detect. See the [comparison runner](../scripts/verify-omissions.ps1) to repeat the experiment.

In Part XVII the same warehouse team investigates a checkout failure in OrderFlow. Start with the [shared Maven projects](../code/orderflow/README.md). Chapters 81–90 use a common service and individual companion folders. The retry, suspension and expiry exercises record proposed changes. The Part XVII capstone asks which promises the running application can actually keep.

Part XVIII returns to the same OrderFlow purchase from an empty workspace. It keeps the business decision constant so you can compare the development process. The live route uses your own GSD decisions. The [reference replay](../code/gsd-orderflow/README.md) reconstructs an authored sequence from local sources. Follow the route you can reproduce, and label any steps you have not observed.

Part XIX follows a single OpenSpec change into the same Spring Boot application. Compare the [approved behavior](../code/openspec-orderflow/change/specs/order-placement/spec.md) with the scenario mapping a reviewer chooses in [Chapter 100](chapter-100.md). An additional test checks exactly fifty lines, a boundary the earlier rejection of fifty-one could not establish.

Follow the [B2B Order Service workshop](../code/speckit-orders/order-service/docs/WORKSHOP.md) alongside Chapters 101–104. The [course map](../code/speckit-orders/order-service/docs/COURSE-MAP.md) covers all twelve sessions and the quick reference. The smaller support exercise has its own contract.

Part XX revisits cancellation in a new local [Order Service](../code/speckit-orders/README.md). Follow the representative from a duplicate purchase to a lost response. Compare the original list contract with the second feature before deciding whether a release is safe.

## What the evidence means

The four framework workshops use recorded versions and local installations. The book distinguishes generated artifacts from authored examples and distinguishes reproducible local exercises from activities requiring an assistant account. The [lab index](../LABS.md) and framework appendices record the versions used. Check upstream release notes before adopting another version.

The warehouse situations, roles, metrics and release decisions are illustrative. The code is educational. Running these checks cannot establish production authorization, availability, privacy compliance or safety. Use synthetic data and a disposable environment. The author and this work are independent of the tool vendors. Product names identify the tools discussed. AI-assisted drafting and code generation were used in preparing the manuscript.

A good way to finish a chapter is to hand its example to a colleague. Ask them to identify the decision, the observation that could prove it wrong and the person who would settle a disagreement. If they can do that without you, the specification is beginning to do its job.

[Contents](contents.md) · [Begin Chapter 1](chapter-01.md)
