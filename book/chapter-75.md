# Chapter 75 · Composing Enterprise Policies and Project Profiles

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XV · Building an Enterprise SDD Framework

[← Chapter 74](chapter-74.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-75/README.md) · [Chapter 76 →](chapter-76.md)

## 75.1 Resolving a project profile against mandatory rules

The South desk wants a faster review for documentation. Its project profile sets the minimum number of reviewers to zero. On Monday a display change passes the same profile. The profile loader used the last value it saw, regardless of which team owned the rule.

Distinguish a default from a minimum and a permission from a requirement. A project may choose a language for generated examples. It may add reviewers to a mandatory minimum. It may narrow a set of permitted destinations. Each field needs a defined composition rule. A generic overlay cannot guess which of these meanings applies.

**The design problem.** Decide what evidence would allow the policy custodian to defend a decision about a project profile for display work. Be ready to explain why the design rules out a project overriding the enterprise tenant boundary. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 75.2 Different fields need different arithmetic

Let the enterprise floor for display reviews be one. The North profile requests two. A stricter-minimum rule selects two. If a profile explicitly requests zero, North rejects the configuration because it asks for a forbidden reduction. An alternative policy could simply select the maximum, but an operator who thinks zero was accepted would then be surprised. Choose the diagnostic behavior deliberately.

Destinations are different. Suppose the enterprise permits the internal tracker and a protected review store. The project permits the tracker and a chat room. Their intersection contains only the tracker. An empty intersection means no valid destination remains. Never interpret an empty set as permission to send anywhere. Decide whether an unauthorized requested destination should itself raise a configuration error in addition to narrowing the effective set.

### Follow one value to its source

A useful inspection command would show the effective reviewer count, the enterprise floor, the desk request, the rule used to combine them and the identities of both input documents. If a reviewer can see only the final number, it is difficult to tell which team can change it. Keep confidential values out of the explanation and use protected references where necessary.

An absent value means inherit. An explicit false value can mean disable an optional feature. A null may mean clear, inherit or invalid depending on the field definition. Avoid a loader that treats every false-like value as missing. Add separate examples for each supported type and refuse ambiguous conversions.

### Change the base safely

Raise the enterprise minimum from one to three on a copy of the profile catalog. Identify projects that rely on inheritance and projects with explicit lower values. They do not necessarily require the same migration. Check staffing as well as configuration. A rule requiring three independent reviewers cannot be met by a two-person on-call team without a legitimate escalation path. A technically valid profile can still make a service impossible to operate.

## 75.3 Read the decision as a sequence of facts

![Resolving a project profile against mandatory rules](images/chapter-75/decision.png)

*Figure 75.1 · Resolving a project profile against mandatory rules.* [Editable Mermaid source](images/chapter-75/decision.mmd)

Read the arrows from `EMPTY`. An event in this diagram is a claim that something has been established. For example, the label `weaken` stands for a specific observation. A lower layer explicitly requests zero reviewers for display work. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a typed rule catalog with protected ownership.

### Field note · A project moves between regions

North moves a desk into a region that permits a smaller set of publishing destinations. The team changes the region field on the project. Its cached effective profile still names a destination available only in the previous region.

Keep the project identifier unchanged during the exercise. Change only the region membership and calculate the effective profile again. If the cached value survives, inspect the dependency used to identify the cache entry. A project and profile version can both stay constant while the relationship selecting the parent policy changes.

Now introduce a queued publication prepared before the move. The team must decide which current restrictions apply when the worker is ready to send. Preserve the old policy as evidence of what was evaluated earlier and check today's permission at the point of effect. A historical explanation is useful even when the decision it describes has expired. This example gives the profile preview and the execution service different jobs to perform.

### Predict the branch

Follow `base merge` to `COMPOSED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. A lower layer explicitly requests zero reviewers for display work.
2. The local desk requests two independent reviewers.

The first observation calls for `CONFLICT`. Report a conflict with the protected minimum. Silently clamping the value would conceal the author's mistaken expectation. The second calls for `STRICT`. Keep the stricter count and verify that the team can actually supply two eligible people during the pilot. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 75.4 A guided review of the decision table

### C01 · The enterprise layer defines a floor of one independent reviewer

Record who owns the floor and which change classes it covers. The loader must distinguish absence from an explicit zero.

Give the first event its own acceptance check. Before `base` the instance is at `EMPTY`. Afterwards it should be possible to show why it moved to `BASED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `drift`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The project supplies an unrecognized setting

Reject the profile with a field-level diagnostic. A misspelled control should never disappear silently during loading.

Read the example twice, once as the author and once as the policy custodian. The author can point to the line mapping `BASED` and `unknown` to `CONFLICT`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `unknown`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The project selects a permitted language and a narrower destination set

Use a permitted override for presentation and set intersection for destinations. Preserve the source of each resolved value.

Imagine a handover immediately before the last event. A colleague has recorded `BASED` and the intended next action. Should the incoming engineer supply `merge`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `base` and check the intermediate state. Then replay `base merge` in a fresh process and compare the result with `COMPOSED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · A lower layer explicitly requests zero reviewers for display work

Report a conflict with the protected minimum. Silently clamping the value would conceal the author's mistaken expectation.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `base merge weaken weaken`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The local desk requests two independent reviewers

Keep the stricter count and verify that the team can actually supply two eligible people during the pilot.

Put a breakpoint immediately before the transition out of `COMPOSED`. Change only the final input from `strengthen` to `unknown`. The control reaches `STRICT` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `STRICT` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The stricter profile is published for an identified revision

Capture both input layers and their resolved result. A later evaluation must be able to explain why the minimum was two.

At this point in the exercise, introduce a second instance. Give the first one `base merge strengthen` and prepare the same prefix for a different subject. Deliver `freeze` to the second instance only. The first must remain at `STRICT` while the second reaches `FROZEN`. The unequal results make accidental sharing easy to see.

### C07 · The unmodified enterprise minimum remains in effect

Record the inherited owner as well as the project choice. Inheritance needs a trace even when no value was changed.

Place this decision on a review card with the destination covered. The claim is that `freeze` can be consumed at `COMPOSED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `FROZEN` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · A new enterprise revision changes a relevant constraint

Invalidate cached decisions using the affected profile and recompute before authorizing further work.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `STALE`. In particular, consider a configuration cache retained across a policy revision. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `base merge strengthen freeze`, the last established position is `FROZEN`. An operator may suspect that `drift` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 75.5 Java workshop · PolicyLayers

Open `code/chapter-75` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `EMPTY`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | base | BASED | The enterprise layer defines a floor of one independent reviewer |
| C02 | base unknown | CONFLICT | The project supplies an unrecognized setting |
| C03 | base merge | COMPOSED | The project selects a permitted language and a narrower destination set |
| C04 | base merge weaken | CONFLICT | A lower layer explicitly requests zero reviewers for display work |
| C05 | base merge strengthen | STRICT | The local desk requests two independent reviewers |
| C06 | base merge strengthen freeze | FROZEN | The stricter profile is published for an identified revision |
| C07 | base merge freeze | FROZEN | The unmodified enterprise minimum remains in effect |
| C08 | base merge strengthen freeze drift | STALE | A new enterprise revision changes a relevant constraint |
| C09 | drift | INVALID | No drift transition from EMPTY |
| C10 | base merge strengthen freeze drift weaken | INVALID | No weaken transition from STALE |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-75/starter/PolicyLayers.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected CONFLICT, saw COMPOSED
PASS C05
PASS C06
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C04. Before the last event the program should be at `COMPOSED`. The test then supplies `weaken` and expects `CONFLICT`. The starter preserves `COMPOSED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\PolicyLayers.java base merge weaken
$LASTEXITCODE
java .\completed\PolicyLayers.java base merge weaken
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for PolicyLayers. Explain the first point at which C04 diverges. Predict the effect of adding `freeze` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** A lower layer explicitly requests zero reviewers for display work. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/PolicyLayers.java`. Find the branch selected by `COMPOSED/weaken`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class PolicyLayers {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "EMPTY";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "EMPTY/base" -> "BASED";
                case "BASED/unknown" -> "CONFLICT";
                case "BASED/merge" -> "COMPOSED";
                case "COMPOSED/weaken" -> "CONFLICT";
                case "COMPOSED/strengthen" -> "STRICT";
                case "STRICT/freeze" -> "FROZEN";
                case "COMPOSED/freeze" -> "FROZEN";
                case "FROZEN/drift" -> "STALE";
                default -> "INVALID";
            };
            if (state.equals("INVALID")) break;
        }
        return state;
    }

    public static void main(String[] args) {
        String result = run(String.join(" ", args));
        System.out.println(result);
        if (result.equals("INVALID")) System.exit(2);
    }
}
```

### Test a consequence of the defect

Append `freeze` to C04. The correct history now ends at `INVALID`. The defective reader produces `FROZEN`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

```powershell
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant work
if ($LASTEXITCODE) { throw 'Review named examples' }
& pwsh -NoProfile -File .\scripts\explore.ps1 -Variant work
if ($LASTEXITCODE) { throw 'Review the state and event combinations' }
```

The reference summaries are `PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 0` and `Checks = 49, failures = 0`. The extended suite exposes 1 discrepancies in the starter. The [test reader](../code/chapter-75/tests/Checks.java) and [extended suite](../code/chapter-75/tests/Explore.java) are complete Java programs in the project.

## 75.6 Transition coverage and its limits

The exercise has 7 reachable positions and 7 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 7 times 8, or 56 combinations. There are 8 declared transitions. The remaining 48 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| EMPTY | the initial position | `base` | 7 |
| BASED | `base` | `unknown`, `merge` | 6 |
| CONFLICT | `base unknown` | None | 8 |
| COMPOSED | `base merge` | `weaken`, `strengthen`, `freeze` | 5 |
| STRICT | `base merge strengthen` | `freeze` | 7 |
| FROZEN | `base merge strengthen freeze` | `drift` | 7 |
| STALE | `base merge strengthen freeze drift` | None | 8 |

Look at `STALE`. One way to get there is `base merge strengthen freeze drift`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `EMPTY`, `BASED`, `COMPOSED`, `STRICT`, `FROZEN`, `STALE`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-75/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the policy custodian to invent an independent case before consulting the [decision notes](../code/chapter-75/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `EMPTY` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · base | `unknown` | INVALID | CONFLICT |
| C03 | 1 · base | `merge` | INVALID | COMPOSED |
| C04 | 1 · base | `merge weaken` | INVALID | CONFLICT |
| C05 | 1 · base | `merge strengthen` | INVALID | STRICT |
| C06 | 1 · base | `merge strengthen freeze` | INVALID | FROZEN |
| C07 | 1 · base | `merge freeze` | INVALID | FROZEN |
| C08 | 1 · base | `merge strengthen freeze drift` | INVALID | STALE |
| C08 | 3 · strengthen | `base merge freeze drift` | STALE | STALE |
| C08 | 5 · drift | `base merge strengthen freeze` | FROZEN | STALE |

Across the 22 single omissions from 7 histories, 13 produced INVALID, 7 reached another recognized position and 2 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

Consider C06. The shorter input `base merge freeze` still reaches `FROZEN`. An observer who retained only the final position could not tell whether `strengthen` occurred at position 3. Check the underlying event record before inferring a complete history from that answer. The experiment concerns the words delivered to PolicyLayers. To establish whether an operation really occurred, consult the authority that produced the event.

## 75.7 Diagnose the effective profile for one desk

### Compare two evaluation orders

An organization requires one reviewer. A region requires two. A desk asks for one. If the effective minimum is the maximum of all declared requirements, the final minimum is two regardless of evaluation order. If the system also rejects a child that explicitly requests less than its inherited floor, the desk declaration creates a conflict. The final number alone cannot tell you which policy the organization intended.

Ask the owner whether a project declaration means a minimum it needs, an exact number it can supply or an attempted override. These interpretations produce different answers from the same integer. Use separate fields when a team must express both its preferred staffing and a mandatory constraint.

### Provide a useful preview

Before publishing a base change, compute a comparison for each affected desk. Show the previous effective values, proposed effective values, new conflicts and which declaration caused each one. Group profiles that need human remediation separately from those that can inherit the change safely.

A project that already requires three reviewers may see no numeric difference when the enterprise floor rises from one to two. It should still record the new base revision. Otherwise an auditor examining the result later may reasonably conclude that the project was never considered during the migration.

### Questions from the review table

**Can an empty destination set mean all destinations?** Under North's rules it means no valid destination remains. Operators must resolve the conflict before publishing.

**Which profile wins when two optional preferences disagree?** Declare the scope order for that field. If two equally authoritative inputs disagree, produce a diagnostic rather than depending on file discovery order.

**Why capture the input revisions after resolving the profile?** Different inputs can produce the same final value today and different results after a base change. The source chain explains future impact.

**Should a missing optional value trigger failure?** Inherit its documented default. A missing mandatory base or an explicitly forbidden value requires another response.

## 75.8 Handover exercise · A project requesting a weaker minimum

The incoming team receives a short report of a project requesting a weaker minimum. It also receives the output of PolicyLayers, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the project's legitimate presentation choices. Prevent a local reduction of mandatory review obligations. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the resolved rule with its ordered input revisions. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a lower layer using zero to mean unspecified. Also consider a configuration cache retained across a policy revision. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a typed rule catalog with protected ownership. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `COMPOSED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `base merge strengthen` | `base merge freeze` |
| Distinguishing fact | The local desk requests two independent reviewers | The unmodified enterprise minimum remains in effect |
| Result if established | STRICT | FROZEN |

With only the shared prefix, neither final event has been established. The reviewer may prefer `STRICT`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Record the inherited owner as well as the project choice. Inheritance needs a trace even when no value was changed.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `strengthen` followed by `freeze` the model returns `FROZEN`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `base merge weaken`. Expect `CONFLICT`. Then start a fresh instance and supply `base merge strengthen`. Expect `STRICT`. Both paths arrive at `COMPOSED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the maintainer restores the last compatible profile and rechecks open work. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the policy custodian. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 75.9 GSD workshop · Resolving a project profile against mandatory rules

Use the project-profile approach from Chapter 41 to test a local minimum against an inherited floor. Insert a profile preview into planning and require the review artifact to show the source of the effective count. Generate one project with an explicit zero and one with the value absent. If both produce the same diagnostic, the loader has lost the inheritance distinction. Preserve an unrelated language preference while repairing the policy.

Use the [decision record](../code/chapter-75/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a configuration cache retained across a policy revision. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 75.10 A profile change with no visible difference

The enterprise removes an obsolete documentation option. The North project never used it. Its resolved profile looks identical before and after the change. A maintainer asks whether the updated base revision needs to be reflected in the review record.

Keep the new input identity even when the resulting values agree. It establishes which version was evaluated and lets a later investigator distinguish a project that inherited the new base from one that never refreshed. Whether the application must repeat every expensive test is a separate decision about evidence reuse.

One conservative strategy reruns the entire suite on every base revision. It is easy to explain and can be costly for a large portfolio. A selective strategy computes the affected decisions from declared dependencies and reruns those checks. It needs a trustworthy dependency model and a safe response to an unfamiliar field. An incomplete impact map can make a cheap evaluation dangerously reassuring.

For North, begin with the full replay while collecting an impact report in parallel. Compare the changes predicted by the report with the actual failures and differences observed across several revisions. Investigate any missed effect before giving the report authority to suppress tests. Keep a periodic complete run as a further check on the assumptions behind selective reuse.

Profiles are one of the places where a helpful local convenience can become an enterprise maintenance obligation. Preserve the explanation for each value, the effects of changing it and the decision about which evidence can travel across revisions. The workflow engine in the next chapter will need all three when a policy changes while a reviewer is away.

[← Chapter 74](chapter-74.md) · [Contents](contents.md) · [Chapter 76 →](chapter-76.md)
