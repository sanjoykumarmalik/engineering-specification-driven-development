# Appendix H · Reusable specification and review templates

[Book contents](../contents.md) · [Previous appendix](appendix-g.md) · [Next appendix](appendix-i.md)

A useful template makes a missing decision conspicuous. At North the most revealing blank is often the observer column. An engineer can state that a withdrawn offer disappears and still have no way to tell whether an open browser removed the previous message.

The templates below are ordinary Markdown. Copy the one you need and replace the bracketed prompts. They are working documents for the team. They do not automatically become valid native artifacts in all four frameworks. Keep one authoritative version of a decision and refer to it from the other views.

## H.1 Choose the document by the disagreement

| The team cannot agree about… | Start with | Example in the book |
| :--- | :--- | :--- |
| Which action the user should observe | [Decision](../../companion/templates/decision.md) | [Chapter 48](../chapter-48.md) |
| What an approved change may replace | [Change](../../companion/templates/change.md) | [Chapter 47](../chapter-47.md) |
| Whether the result belongs to this build | [Evidence](../../companion/templates/evidence.md) | [Chapter 49](../chapter-49.md) |
| How a customization should behave | [Extension](../../companion/templates/extension.md) | [Chapter 40](../chapter-40.md) |
| Whether a retry is safe | [Recovery](../../companion/templates/recovery.md) | [Chapter 72](../chapter-72.md) |
| Whether another team should adopt the workflow | [Pilot](../../companion/templates/pilot.md) | [Chapter 79](../chapter-79.md) |

The [Claude Code instruction example](appendix-c.md) has a different purpose. It describes the working agreement for one assistant session. A project instruction cannot grant permission to publish a decision.

## H.2 Decision and paired observations

```markdown
# Decision [stable ID] · [observable action]

Owner [role and escalation contact]  
Revision [identity] · Status [proposed, accepted or superseded]  
Scope [actor, tenant, resource, operation and channel]

## Promise

When [conditions], the system shall [observable outcome]. If [refusal condition], it shall [safe outcome] and must not [forbidden effect].

## Conflicting conditions

When [condition A] and [condition B] both hold, [outcome] wins because [reason]. The authority for [disputed fact] is [source].

## Evidence

| Case | Starting facts | Action | Required observation | Forbidden effect | Observer |
| :--- | :--- | :--- | :--- | :--- | :--- |
| [Control] | [Fixed inputs] | [Request] | [Expected] | [Unexpected] | [Test or person] |
| [Contrast] | [One changed fact] | [Same request] | [Expected] | [Unexpected] | [Test or person] |

## Review boundary

Unproven behavior [limit]. Reopen when [trigger]. Previous decision [reference]. Authorized change [record].
```

### A completed example

**Decision SNAP-02 · Withhold a mismatched reference.** The North desk lead owns the wording. This proposed classroom rule concerns an authorized reader, one correlated pending episode and a label from the same site.

When the revisions agree, the desk can format the qualified reference. When they differ, the reader requests a refresh and returns no qualified reference. A closed offer takes precedence over a revision mismatch. Site disagreement is evaluated before either condition.

| Case | Starting facts | Action | Required observation | Forbidden effect | Observer |
| :--- | :--- | :--- | :--- | :--- | :--- |
| C01 | N, E41, pending, revisions 4 and 4 | Read | SHOW N/E41@4 | Suppress a valid reference | Snapshot test |
| C02 | Change only the label revision to 5 | Read | REFRESH | Show either revision | Snapshot test |
| C03 | Offer at 5 and label at 4 | Read | REFRESH | Use a trailing label | Snapshot test |
| C05 | Change C03 to accepted | Read | HIDDEN | Request another pending label | Snapshot test |

The Java result cannot establish what remains on a screen. Reopen the decision when a second tenant, another correlation key or a different display channel enters scope. The [original case table](../../code/chapter-48/specifications/cases.md) supplies the remaining site and revision examples.

## H.3 Change and impact

```markdown
# Change [ID] · [user consequence]

Accepted baseline [revision and authority]  
Proposed by [role] · Decision owner [role]

## Intent

[Describe the user problem and why existing behavior cannot satisfy it.]

| Destination | Operation | Decision retained | Decision changed | Conflict owner |
| :--- | :--- | :--- | :--- | :--- |
| [Capability and heading] | [Add, modify, remove or rename] | [Case IDs] | [Cases and reason] | [Role] |

## Dependencies

Reads [facts and sources]. Writes [effects]. Parallel changes [IDs or explicit finding of none]. Recheck the baseline at [integration point].

## Release

Pilot [cohort and limit]. Stop when [condition]. Recover through [action and owner]. Reconcile previously produced effects by [procedure].
```

For the competing site and revision edits, list both draft IDs against the same owner-reminder heading. Retain the actor reversal and shared-initial cases. Record the joint replacement as the intended result. A renamed requirement needs both old and new destinations. A removal needs a reason and a decision about any dependent scenarios.

## H.4 Verification record

```markdown
# Verification record [ID]

Subject [immutable candidate and intended target]  
Inputs [fixture, policy, configuration and harness revisions]  
Run [runner identity, environment, time and attempt]

| Obligation | Witness | Exact command or action | Expected | Observed | Result and evidence reference |
| :--- | :--- | :--- | :--- | :--- | :--- |
| [ID] | [Positive] | [Replay] | [Expected] | [Actual] | [Result and reference] |
| [ID] | [Refusal] | [Replay] | [Expected] | [Actual] | [Result and reference] |

Missing or stale results [list]. Remaining risks [list]. Independent reviewer [role]. Decision [hold, reject or eligible for review]. Recheck trigger [event].
```

A proposed witness belongs in a plan. Enter an observed result only after execution. If a command never starts, record the setup failure and leave the product verdict unresolved. Preserve the unsuccessful result when a later attempt passes. A reviewer should be able to tell which attempt earned the decision.

## H.5 Extension agreement

```markdown
# Extension [name and revision]

Recurring failure [one observed example]  
Owner [maintainer and support route]  
Host [distribution, version, integration and scope]

## Contract

Trigger [exact condition]. Inputs [schema and rights]. Output [artifact or verdict]. Permitted effects [list]. Time and retry budget [limits]. Missing prerequisites [response].

| Trial | What changes | Expected result | Evidence location |
| :--- | :--- | :--- | :--- |
| Intended use | [Matching case] | [Desired effect] | [Reference] |
| Unrelated use | [Nonmatching case] | [Unchanged behavior] | [Reference] |
| Repeated use | [Same subject twice] | [Repeat semantics] | [Reference] |
| Fault | [Specific bad input] | [Diagnostic and effect limit] | [Reference] |
| Removal | [Restore earlier version] | [Baseline and saved work checked] | [Reference] |

Known losses [unsupported inputs]. Upgrade trigger [host or project change]. Retirement condition [evidence that the extension is unnecessary].
```

For the plan adapter, an unrelated plan should remain byte-for-byte unchanged. For a generated review report, volatile metadata can legitimately differ. Decide what must stay equivalent before writing the comparison. Otherwise a timestamp can make a useful test noisy, or a loose comparison can miss changed meaning.

## H.6 Recovery card

```markdown
# Recovery card [incident ID]

Affected operation [stable identity] · Scope [affected subjects]  
Duty owner [role] · Next update [time with zone]

## Establish the facts

Last confirmed position [state and source]. Uncertain interval [start and end]. Attempts [IDs]. Evidence retained [controlled references]. Unknown effects [list].

## Stabilize

Suspend [specific action]. Preserve [essential service]. Notify [authorized role]. Fallback [approved procedure, prerequisite and owner].

## Reconcile

Authoritative lookup [operation and query]. Safe replay condition [contract and lifetime]. Escalate when [missing evidence or conflict]. Account for changes since the snapshot [method].

## Resume

Repaired version [identity]. Required controls [positive and adverse tests]. Outstanding cases [owners]. Decision to resume [authority, time and scope].
```

With a lost acknowledgement, write down the original operation ID before retrying anything. If the receiver's duplicate protection has expired, the service owner needs to establish what happened through another source. The card has room for uncertainty precisely because recording an invented failure could prompt an unsafe repeat.

## H.7 Pilot decision

```markdown
# Pilot decision [cohort and period]

Decision owner [role] · Comparator [team or earlier window]  
Intervention [one defined change] · Exclusions [reasons agreed in advance]

| Measure | Definition and unit | Baseline | Pilot | Missing observations |
| :--- | :--- | :--- | :--- | :--- |
| Accepted lead time | [Start and end] | [Value] | [Value] | [Count] |
| Active effort | [Draft, review, repair, support] | [Value] | [Value] | [Count] |
| Unfinished work | [Count and age] | [Value] | [Value] | [Count] |
| Critical refusals | [Independent cases and failures] | [Value] | [Value] | [Count] |

Hard stop [event and owner]. Recovery [tested route]. Decision [stop, revise, hold or expand within limits]. Reconsider when [specific evidence]. Next review [date and owner].
```

Record the number of unfinished items at both cutoffs. A pilot that finishes easy cases and leaves difficult ones waiting can show a misleading improvement in completed lead time. Preserve the evidence for a decision to shrink the intervention as carefully as the evidence for expansion.

**Editorial rule.** Remove a field when nobody can explain what decision it supports. Add a field when a concrete failure reveals that an important fact is unavailable at the point of review.

[Book contents](../contents.md) · [Previous appendix](appendix-g.md) · [Next appendix](appendix-i.md)
