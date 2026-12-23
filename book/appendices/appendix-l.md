# Appendix L · Glossary and concept finder

[Book contents](../contents.md) · [Previous appendix](appendix-k.md) · [Repository guide](../../README.md)

The same word can describe different decisions in different tools. In this book, an approved requirement tells an engineer what behavior is expected. An approved release authorizes a specific operational action. Neither one proves that a browser displayed the correct message. Use this glossary to identify which claim a term is making.

## L.1 Terms that are easy to confuse

| Pair | How to distinguish them | North example |
| :--- | :--- | :--- |
| Actor and principal | An actor participates in a scenario. A principal is an identity recognized for an access decision. | Maya may act through a service account with delegated authority. |
| Approval and evidence | Approval records a decision. Evidence supplies the observations behind it. | A reviewer approves b12 after inspecting its refusal cases. |
| Artifact and effect | An artifact is a stored work product. An effect changes the world a user experiences. | A task describes a notification. The receiver delivers it. |
| Authorization and correlation | Authorization decides whether the caller may act. Correlation establishes which facts belong together. | Matching E41 labels do not grant cross-tenant access. |
| Baseline and candidate | The baseline is the comparison point. The candidate is what the team is evaluating. | A new template competes with the installed one. |
| Failure and refusal | A refusal can be the correct product result. A failure can mean the test or service did not work. | REJECT is correct for a mismatched site. |
| Idempotency and deduplication | Idempotency concerns the effect of repetition. Deduplication recognizes repeated identities. | Two deliveries can describe one reminder. |
| Planning readiness and acceptance | Readiness allows the next activity. Acceptance records a judgment about the outcome. | OpenSpec finds the register even when its pair is reversed. |
| Rollback and compensation | Rollback restores an earlier state where possible. Compensation adds an action that addresses an existing effect. | Restoring a package cannot retract a message already read. |
| Scope and identity | Scope limits where a decision applies. Identity selects a particular subject. | N/E41@4 is meaningful within an authorized tenant. |

## L.2 Alphabetical glossary

### A–C

**Acceptance criterion.** A condition that must be satisfied for work to be accepted. A useful criterion names an observable result and the circumstances under which it is expected. See [Chapter 6](../chapter-06.md).

**Acceptance evidence.** Records that allow another person to judge whether a criterion was satisfied for the subject under review.

**Adapter.** A component translating between interfaces or representations. Its contract should say which distinctions it preserves and which inputs it refuses. See [Chapter 77](../chapter-77.md).

**Architecture decision record (ADR).** A compact statement of context, decision, consequences and reconsideration conditions. See the [tenant-scoped example](../../code/chapter-60/workshop/ADR-060.md).

**Artifact.** A reviewable work product such as a proposal, specification, plan, test report or deployment receipt. The artifact's existence and the correctness of its meaning are separate questions.

**Attempt.** One execution of a logical operation. A retry gets a new attempt identity while usually preserving the original operation identity.

**Binding.** An explicit relation between identifiers. North uses an ordered binding from a requirement to its positive and adverse witnesses.

**BMAD Method.** The role and workflow guidance used for discovery, planning and development in Parts V and VI. See [Appendix D](appendix-d.md).

**Bounce.** The optional plan refinement step examined in the book's pinned GSD Core workflow. Its observed contract is described in [Appendix E](appendix-e.md).

**Canary.** A deliberately limited exposure to a release, with defined observations and stopping conditions. A small rollout without observation provides weak evidence.

**Canonical representation.** The agreed form used to compare meaning-bearing fields across sources. It may omit presentation details. Record material omissions explicitly.

**Capability.** A coherent behavior that users or other components can rely on. In the OpenSpec examples a capability owns a current specification.

**Checkpoint.** A durable record of progress from which execution can resume under an identified workflow definition.

**Claude Code.** The coding assistant used in the book's guided sessions. Its instructions and proposed changes are separate from independently observed verification. See [Appendix C](appendix-c.md).

**Compensating action.** A new business operation intended to counteract an earlier effect while preserving the historical record.

**Constitution.** Durable project principles governing recurring decisions in the Spec Kit examples. A particular episode's expected message belongs in the feature.

**Context.** Information available to a person or model during a task. It can include files, instructions, retrieved material and tool results as well as the current request.

**Control.** An example with a known expectation used to interpret an experiment. A positive control exposes a checker that rejects everything. A negative control exposes one that accepts everything.

**Counterexample.** A concrete case that disproves a claim. One pair of tenants with the same local episode ID disproves global uniqueness of that ID.

### D–H

**Decision owner.** The person or role accountable for settling a particular question. The person implementing the answer may have a different responsibility.

**Delta.** A proposed change relative to a known baseline. A modified OpenSpec requirement in this workshop provides the complete replacement block.

**Dependency.** A prerequisite relationship between activities, artifacts or runtime components. Completion order may vary where no dependency fixes it.

**Disagreement.** A difference between expected and observed results. Investigate the expectation, fixture and implementation before assigning fault.

**Drift.** A meaningful divergence between a reviewed state and the state now in use. A template override can drift from its upstream base.

**Effective configuration.** The settings a consumer actually receives after selection, inheritance, override and validation.

**Episode.** The unit of operational work used in the North case study. E41 is a local example identifier. An episode can have multiple offer generations.

**Evidence plan.** A declaration of intended checks and witnesses before execution. It cannot establish that any check ran.

**Extension point.** A supported or explicitly agreed interface at which a project changes or augments behavior. See [Appendix I](appendix-i.md).

**Fixture.** Controlled input and setup used to reproduce a decision. A useful fixture makes the distinguishing fact easy to identify.

**Fork.** A copy of a maintained definition or implementation that a team evolves independently. North forks an OpenSpec schema within the project.

**Generation.** A distinct occurrence of an offer within an episode. Its identity can prevent a reminder for an earlier offer from suppressing a later one.

**GitHub Spec Kit.** The constitution, feature, plan and task workflow examined in Part XI. The pinned CLI executable is `specify`. See [Appendix G](appendix-g.md).

**GSD Core.** The Open GSD distribution used in Parts VII and VIII for phase planning, execution and verification.

**Guard condition.** A predicate that must hold before a transition is allowed. A trusted time comparison can determine whether an assignment is still active.

**Handoff.** Transfer of context and responsibility between people or components. A good handoff lets the recipient reconstruct the next decision without the original author.

**Hook.** A configured action at a defined tool or workflow event. Its enforcement power depends on the host, configuration and failure handling.

### I–P

**Idempotency.** The property that repeating an operation under its defined conditions has the same intended effect as performing it once. State the operation identity and applicable time period.

**Invariant.** A condition that must remain true over all permitted transitions. A rejected transfer must leave the current owner unchanged.

**Join.** A point at which several distinct prerequisites must be satisfied. Two deliveries of one result cannot satisfy two independent obligations.

**Kernel.** The small decision component separated from acquisition of facts and external effects in [Chapter 74](../chapter-74.md).

**Lifecycle.** The allowed positions and transitions of an entity over time. A pending offer and an approved release have different lifecycles.

**Loss policy.** A declaration of which source details an adapter can omit, which it preserves elsewhere and which omissions require rejection.

**MCP (Model Context Protocol).** A protocol for connecting applications to tools and other context providers. The service remains responsible for access decisions in the book's design.

**Mutation testing.** Deliberately changing a program to see whether its tests detect a meaningful behavioral difference. See [Chapter 70](../chapter-70.md).

**Negative witness.** A case that must prevent a specified outcome. A correctly observed refusal is a successful test.

**OpenSpec.** The capability and change workflow used in Parts IX and X. See [Appendix F](appendix-f.md).

**Oracle.** A source of expected behavior against which observations are judged. An oracle derived from the same mistaken assumption as the implementation can agree with a defect.

**Override.** A higher-priority selection that changes an effective value or template. Replacement and merging have different maintenance implications.

**pass@k.** In the book's fixed groups, the proportion of tasks with at least one successful attempt among k eligible attempts.

**pass^k.** In the same evaluation, the proportion of tasks for which every one of the k eligible attempts succeeds. Report the actual sampling protocol. See [Chapter 71](../chapter-71.md).

**Policy.** A rule or set of rules governing a decision. A configuration file can select a policy without having authority to weaken it.

**Positive witness.** A controlled example demonstrating that intended behavior remains available.

**Projection.** A view built from source data for a particular reader. It can lag the authoritative state.

**Provenance.** The documented origin and transformation history of an artifact, including the relevant subjects, inputs and producers.

### R–W

**Receipt.** Evidence returned by a destination about an operation. Check what the receipt confirms. Queue acceptance may precede visible delivery.

**Reconciliation.** Comparing observations with an authoritative source to settle a mismatch or uncertain outcome.

**Regression test.** A preserved example designed to expose the return of a previously observed defect.

**Replay.** Repeating a controlled evaluation or processing recorded events again. Replaying a local test is different from repeating an external write.

**Revision.** An identity for a particular version of a resource. Ordering is meaningful only when the source defines an ordering contract.

**Scenario.** A concrete set of conditions, an action and an observable consequence illustrating a requirement.

**Schema.** A definition of permitted structure. The OpenSpec schema in this book also defines artifact dependencies.

**Semantic check.** A check of meaning, such as whether a witness is attached to the correct requirement with the correct polarity.

**Skill.** Packaged guidance and, where applicable, supporting resources for a task. Check which version the host discovers in the active project.

**Specification-driven development (SDD).** A practice in which reviewed behavioral expectations guide implementation, verification and subsequent change.

**Subject.** The exact object a claim concerns. Verification of one package cannot automatically justify promotion of another.

**Tenant.** An organizational scope whose resources must remain appropriately isolated from other tenants in the North platform.

**Traceability.** The ability to follow a decision through its source, implementation, tests and observed outcome, and to walk back from an incident.

**Transition.** An allowed movement from one state to another in response to an event. A self-transition can consume a meaningful observation while leaving the state name unchanged.

**Wave.** A set of work that can proceed together under the plan's dependency and shared-resource assumptions.

**Witness.** A particular observation or example capable of distinguishing a required behavior from a plausible defect.

## L.3 Where to return

| If you need to… | Read |
| :--- | :--- |
| Reproduce a first failure | [Windows](appendix-a.md) and [Java debugging](appendix-b.md) |
| Choose a framework intervention | [Framework comparison](../chapter-59.md) and [extension patterns](appendix-i.md) |
| Turn an agreed decision into a review packet | [Templates](appendix-h.md) |
| Decide whether another desk can adopt the workflow | [Readiness](appendix-j.md) |
| Diagnose an unexpected result | [Troubleshooting](appendix-k.md) |
| Demonstrate the complete project | [Capstone](../chapter-80.md) |

## OrderFlow concept finder

| Question | Where to look |
| :--- | :--- |
| How do I pair Spring Initializr and BMAD? | [Workstation](../chapter-81.md) and [story](../chapter-82.md) |
| Why does a shortage roll back the first line? | [Implementation](../chapter-83.md) and [persistence tests](../chapter-85.md) |
| How do I test a customized BMAD prompt? | [Override and rollback](../chapter-84.md) |
| What is a repeat purchase? | [GSD Core investigation](../chapter-86.md) |
| How do suspension and expiry differ? | [OpenSpec](../chapter-87.md) and [Spec Kit](../chapter-88.md) |
| What can the build establish? | [Evidence gate](../chapter-89.md) and [HTTP rehearsal](../chapter-90.md) |

For greenfield GSD development, follow [setup](../chapter-91.md), [discovery](../chapter-92.md), [architecture](../chapter-93.md), [execution](../chapter-94.md), [customization](../chapter-95.md) and [acceptance](../chapter-96.md).

For greenfield OpenSpec work, see the [first change](../chapter-98.md), [boundary tests and archive checks](../chapter-99.md) and [optional checkout-review schema](../chapter-100.md).

For GitHub Spec Kit see the [two-feature Order Service](../../code/speckit-orders/README.md) and the [cancellation exercise](../chapter-104.md).

The final question is still the one the desk lead asks. Who owns E41 now, and what evidence would change that answer? Use the vocabulary above to make the answer precise enough for the next person to verify.

[Book contents](../contents.md) · [Previous appendix](appendix-k.md) · [Repository guide](../../README.md)
