# Chapter 65 · Connecting a Specification to an Issue Tracker Without Losing Intent

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIII · Enterprise Integrations and Advanced Extensibility

[← Chapter 64](chapter-64.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-65/README.md) · [Chapter 66 →](chapter-66.md)

## 65.1 Synchronizing an accepted requirement with a work item

Somebody closes issue 318 as a duplicate. A synchronization job notices the status change and marks the associated requirement retired. The desk still needs the reminder. The duplicate was a tracking problem. Retirement was a product decision nobody made.

Start integration design by assigning authority field by field. North keeps the normative sentence and its scenarios in the reviewed capability. The issue tracker owns scheduling, assignment and day-to-day discussion. A link carries stable identity in both directions. Neither system can infer a change of meaning from an unrelated workflow label.

**The design problem.** Decide what evidence would allow the delivery coordinator to defend a decision about a reviewed capability with a stable requirement key. Be ready to explain why the design rules out an issue title treated as the identity of a rule. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 65.2 A three-way comparison for item 318

Keep a copy of the last synchronized value. Call it B. Let L be the newly reviewed local wording and R the field currently visible on item 318. If both still equal B, the bridge has no work. If L changed and R still equals B, a conditional export is plausible. If only R changed, decide which authority owns the field. An assignee may flow inward. A revised requirement should become a proposed change for review.

The interesting case appears when both changed. Sometimes L equals R because someone already performed the same correction manually. Record convergence without writing the value again. If they differ, present B, L and R together. Reviewers need the baseline to tell whether a contributor was correcting a typo or restoring a deliberately removed obligation.

### Work a concrete conflict

B says to hide a withdrawn offer. L says to hide accepted and withdrawn offers. R says to hide an expired invitation. A mechanical union produces three conditions. It also introduces expiry without defining the time source, boundary or owner. The safe action is to retain the accepted local semantics and open a question about expiry. A field-level merge cannot settle a new product decision.

When the owner resolves the question, reread the remote version. If another edit landed while the reviewer was working, the comparison is stale. Use the provider's supported conditional update or an equivalent serialized process. A local lock cannot coordinate a second user editing the remote item directly.

### Keep identities useful after migration

A project key and issue number can change during a move. Preserve the provider identity, workspace and immutable identifier when available. Store earlier display references so old review notes remain intelligible. If the provider cannot guarantee a unique external correlation field, handle an ambiguous creation response through reconciliation. Never treat a fuzzy title match as permission to attach the requirement to an unrelated project.

## 65.3 Read the decision as a sequence of facts

![Synchronizing an accepted requirement with a work item](images/chapter-65/decision.png)

*Figure 65.1 · Synchronizing an accepted requirement with a work item.* [Editable Mermaid source](images/chapter-65/decision.mmd)

Read the arrows from `UNBOUND`. An event in this diagram is a claim that something has been established. For example, the label `concurrent` stands for a specific observation. A local wording change races with a remote edit to the same field. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs an issue API with conditional updates and durable link storage.

### Field note · A deletion with two interpretations

When a tracker returns no visible work item for 318, Ravi proposes clearing the stored relationship. Anika tries the same lookup under a separately authorized administrative view and finds the item in a restricted project. A missing result can describe what a caller is allowed to see.

Give the connector three synthetic outcomes. In the first the provider confirms a move. In the second an authorized operation confirms deletion. In the third the connector cannot establish whether the object exists. Preserve the relationship during the third outcome and suspend outbound updates until a responsible reviewer can account for it.

Now ask what the review screen should reveal. A coordinator entitled to the old project may have no authority over the new one. Showing the destination title in a diagnostic can disclose the information the provider withheld. Give ordinary users a useful unresolved-link message and keep the detailed reconciliation available to the authorized integration team. The accepted requirement remains independently retrievable throughout this exercise.

### Predict the branch

Follow `reserve create` to `LINKED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The team changes the delivery assignee.
2. A local wording change races with a remote edit to the same field.

The first observation calls for `LINKED`. Update the schedule view without rewriting the accepted requirement. Avoid generating another event when the exported content is unchanged. The second calls for `CONFLICT`. Use the stored baseline to identify concurrent edits. Retain both versions and pause automatic propagation of the contested field. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 65.4 A guided review of the decision table

### C01 · The requirement R17 needs its first work item

Reserve a unique mapping for the project and requirement before dispatch. Concurrent exporters must agree on the same logical operation.

Give the first event its own acceptance check. Before `reserve` the instance is at `UNBOUND`. Afterwards it should be possible to show why it moved to `RESERVED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `resolve`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The tracker returns item 318 and version v1

Store the remote identifier, remote version and last exported local revision together. A title can change without breaking the relationship.

Read the example twice, once as the author and once as the delivery coordinator. The author can point to the line mapping `RESERVED` and `create` to `LINKED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `create`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · Creation times out before the tracker returns an ID

Search by the reserved correlation key when supported. An empty eventually consistent search may still require manual investigation.

Imagine a handover immediately before the last event. A colleague has recorded `RESERVED` and the intended next action. Should the incoming engineer supply `uncertain`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `reserve` and check the intermediate state. Then replay `reserve uncertain` in a fresh process and compare the result with `LOOKUP`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · The tracker confirms one matching item

Check the project and immutable key before adopting it. Multiple matches need an explicit reconciliation decision.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `reserve uncertain found found`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The team changes the delivery assignee

Update the schedule view without rewriting the accepted requirement. Avoid generating another event when the exported content is unchanged.

Put a breakpoint immediately before the transition out of `LINKED`. Change only the final input from `assign` to `create`. The control reaches `LINKED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `LINKED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · A local wording change races with a remote edit to the same field

Use the stored baseline to identify concurrent edits. Retain both versions and pause automatic propagation of the contested field.

At this point in the exercise, introduce a second instance. Give the first one `reserve create` and prepare the same prefix for a different subject. Deliver `concurrent` to the second instance only. The first must remain at `LINKED` while the second reaches `CONFLICT`. The unequal results make accidental sharing easy to see.

### C07 · The owner approves a merged sentence and the remote version still matches

Apply the agreed representation conditionally. A further edit during review should reopen comparison against the newer version.

Place this decision on a review card with the destination covered. The claim is that `resolve` can be consumed at `CONFLICT`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `LINKED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · A coordinator closes item 318 as a duplicate of 411

Preserve the link history and leave the capability active. Confirm the replacement item's identity before establishing another mapping.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `DETACHED`. In particular, consider a remote write committed before the mapping was saved. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `reserve create`, the last established position is `LINKED`. An operator may suspect that `duplicate` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 65.5 Java workshop · IssueBridge

Open `code/chapter-65` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `UNBOUND`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | reserve | RESERVED | The requirement R17 needs its first work item |
| C02 | reserve create | LINKED | The tracker returns item 318 and version v1 |
| C03 | reserve uncertain | LOOKUP | Creation times out before the tracker returns an ID |
| C04 | reserve uncertain found | LINKED | The tracker confirms one matching item |
| C05 | reserve create assign | LINKED | The team changes the delivery assignee |
| C06 | reserve create concurrent | CONFLICT | A local wording change races with a remote edit to the same field |
| C07 | reserve create concurrent resolve | LINKED | The owner approves a merged sentence and the remote version still matches |
| C08 | reserve create duplicate | DETACHED | A coordinator closes item 318 as a duplicate of 411 |
| C09 | assign | INVALID | No assign transition from UNBOUND |
| C10 | reserve create duplicate uncertain | INVALID | No uncertain transition from DETACHED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-65/starter/IssueBridge.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
FAIL C06 expected CONFLICT, saw LINKED
FAIL C07 expected LINKED, saw INVALID
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 2
```

Isolate C06. Before the last event the program should be at `LINKED`. The test then supplies `concurrent` and expects `CONFLICT`. The starter preserves `LINKED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\IssueBridge.java reserve create concurrent
$LASTEXITCODE
java .\completed\IssueBridge.java reserve create concurrent
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for IssueBridge. Explain the first point at which C06 diverges. Predict the effect of adding `assign` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** A local wording change races with a remote edit to the same field. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/IssueBridge.java`. Find the branch selected by `LINKED/concurrent`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class IssueBridge {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "UNBOUND";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "UNBOUND/reserve" -> "RESERVED";
                case "RESERVED/create" -> "LINKED";
                case "RESERVED/uncertain" -> "LOOKUP";
                case "LOOKUP/found" -> "LINKED";
                case "LINKED/assign" -> "LINKED";
                case "LINKED/concurrent" -> "CONFLICT";
                case "CONFLICT/resolve" -> "LINKED";
                case "LINKED/duplicate" -> "DETACHED";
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

Append `assign` to C06. The correct history now ends at `INVALID`. The defective reader produces `LINKED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 54, failures = 0`. The extended suite exposes 5 discrepancies in the starter. The [test reader](../code/chapter-65/tests/Checks.java) and [extended suite](../code/chapter-65/tests/Explore.java) are complete Java programs in the project.

## 65.6 Transition coverage and its limits

The exercise has 6 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 6 times 9, or 54 combinations. There are 8 declared transitions. The remaining 46 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| UNBOUND | the initial position | `reserve` | 8 |
| RESERVED | `reserve` | `create`, `uncertain` | 7 |
| LINKED | `reserve create` | `assign`, `concurrent`, `duplicate` | 6 |
| LOOKUP | `reserve uncertain` | `found` | 8 |
| CONFLICT | `reserve create concurrent` | `resolve` | 8 |
| DETACHED | `reserve create duplicate` | None | 9 |

Look at `DETACHED`. One way to get there is `reserve create duplicate`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `UNBOUND`, `RESERVED`, `LINKED`, `DETACHED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-65/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the delivery coordinator to invent an independent case before consulting the [decision notes](../code/chapter-65/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `UNBOUND` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · reserve | `create` | INVALID | LINKED |
| C03 | 1 · reserve | `uncertain` | INVALID | LOOKUP |
| C04 | 1 · reserve | `uncertain found` | INVALID | LINKED |
| C05 | 1 · reserve | `create assign` | INVALID | LINKED |
| C06 | 1 · reserve | `create concurrent` | INVALID | CONFLICT |
| C07 | 1 · reserve | `create concurrent resolve` | INVALID | LINKED |
| C08 | 1 · reserve | `create duplicate` | INVALID | DETACHED |
| C05 | 3 · assign | `reserve create` | LINKED | LINKED |
| C08 | 3 · duplicate | `reserve create` | LINKED | DETACHED |

Across the 20 single omissions from 7 histories, 13 produced INVALID, 6 reached another recognized position and 1 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

Consider C05. The shorter input `reserve create` still reaches `LINKED`. An observer who retained only the final position could not tell whether `assign` occurred at position 3. Check the underlying event record before inferring a complete history from that answer. The experiment concerns the words delivered to IssueBridge. To establish whether an operation really occurred, consult the authority that produced the event.

## 65.7 Settle a two-way edit without overwriting the author

### Design a connector that can be turned off

Start with a report-only importer. It compares the accepted specification with the linked issue and displays proposed field updates. A coordinator can assess whether the mappings are correct without allowing the bridge to write. Introduce automatic updates one field at a time, beginning with a low-risk link or display reference.

If a migration starts producing duplicate work items, stop outbound writes while retaining read-only comparisons. Preserve the outstanding operation identities and collect affected projects. Rebuilding the mapping from issue titles alone will create a second source of uncertainty. Prefer references recorded at creation and explicit reconciliation of ambiguous rows.

### Prevent formatting from becoming a workflow

The tracker may render a table differently, normalize whitespace or reorder labels. Comparing raw documents after every round trip can produce an endless series of harmless updates. Define a narrow canonical representation for fields where order and whitespace are genuinely immaterial. Keep exact strings when the user-facing wording is itself an acceptance condition.

For example, sorting an unordered set of issue labels is reasonable when the provider defines no ordering. Sorting the steps of an approval sequence changes the contract. Removing extra spaces in an English note may be harmless while doing so in a code example can break indentation. Apply normalization by field type and test a value whose meaning would change under the proposed transformation.

When a mismatch persists, show the original local and remote values alongside the canonical comparison. An operator should be able to discover why a field was considered equal without reverse engineering the connector.

### Questions from the review table

**Which changes deserve an export?** Compare the owned representation with its last exported value. An unrelated label change should leave the requirement untouched. A changed assertion needs a new reviewed revision.

**Why preserve a remote revision if the item ID is stable?** Identity selects the object. A revision protects an update from racing another edit to that same object.

**Can a closed item reopen automatically?** Decide who owns the workflow field. An open specification and a closed duplicate issue can coexist without any error requiring repair.

**How do we recognize an echo?** Compare the originating operation and the content actually applied. Suppressing every message from a service account can also hide legitimate changes made by that account.

## 65.8 Handover exercise · A delayed echo from the tracker

The incoming team receives a short report of a delayed echo from the tracker. It also receives the output of IssueBridge, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the accepted requirement and its scenario history. Prevent automatic updates to a contested field. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the last synchronized baseline and remote revision. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a user editing the mirrored field during reconciliation. Also consider a remote write committed before the mapping was saved. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on an issue API with conditional updates and durable link storage. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `LINKED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `reserve create concurrent` | `reserve create duplicate` |
| Distinguishing fact | A local wording change races with a remote edit to the same field | A coordinator closes item 318 as a duplicate of 411 |
| Result if established | CONFLICT | DETACHED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `CONFLICT`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Preserve the link history and leave the capability active. Confirm the replacement item's identity before establishing another mapping.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `concurrent` followed by `duplicate` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `reserve create concurrent`. Expect `CONFLICT`. Then start a fresh instance and supply `reserve create assign`. Expect `LINKED`. Both paths arrive at `LINKED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that a coordinator reconciles the remote item against the accepted revision. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the delivery coordinator. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 65.9 OpenSpec workshop · Synchronizing an accepted requirement with a work item

Give the issue projection its own capability and describe the field ownership table in design. Change the remote status in a fixture while leaving the accepted requirement untouched. Validate that closing a duplicate produces a detached link without removing the normative statement. During archive review inspect both the projection and the continuing requirement. A generic deletion of every artifact referencing the old issue number would violate the intended history.

Use the [decision record](../code/chapter-65/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a remote write committed before the mapping was saved. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 65.10 Migrate the bridge without duplicating work

North moves the training project into a different issue tracker. Item 318 acquires a new display number. A simple importer creates a new issue for every requirement that lacks the new provider's identifier. Running that importer immediately after migration would produce duplicates for work the migration already carried across.

Use the provider's migration crosswalk where available. Retain the old workspace, object identifier and last acknowledged revision. Associate each migrated object with its new identity after checking the project and requirement reference. Hold unmatched and multiply matched rows for investigation. A title that resembles the requirement can assist a reviewer without becoming the matching rule.

During the cutover, decide which tracker accepts edits. If both remain writable, collect changes from both sides against the recorded baseline and assign conflicts to an owner. A short read-only interval may be less disruptive than reconciling two active schedules. Record which operations were queued before the switch and which destination should receive them.

For the first comparison after migration, consider a local requirement whose issue was closed as a duplicate before the move. The absence of a new issue may be correct. Consult the recorded detachment and replacement decision before creating anything. A missing mapping and an intentional decision to stop mirroring can look identical to a naive importer.

A completed migration should preserve the ability to follow an earlier approval from an old ticket reference to its accepted requirement. It should also keep future events from the retired source from changing current work. The next chapter examines precisely that situation at the delivery boundary, where an old message can arrive after the team has advanced to a new view.

[← Chapter 64](chapter-64.md) · [Contents](contents.md) · [Chapter 66 →](chapter-66.md)
