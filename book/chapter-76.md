# Chapter 76 · Building a Resumable Workflow Engine

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XV · Building an Enterprise SDD Framework

[← Chapter 75](chapter-75.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-76/README.md) · [Chapter 77 →](chapter-77.md)

## 76.1 Joining human and automated work without losing progress

Maya finishes the wording review while a test worker runs the revision matrix. The worker finishes first. A restart occurs before the two results meet. On recovery the engine creates another review request and Maya approves the same document twice.

Persist the workflow instance separately from its definition. A definition names the possible steps. An instance names one candidate, one definition revision and the results already accepted for that pair. An independent branch can finish first. A join must remember which distinct prerequisites have arrived and whether they still describe the current subject.

**The design problem.** Decide what evidence would allow the workflow operator to defend a decision about a two-branch review with a durable checkpoint. Be ready to explain why the design rules out counting two copies of one answer as two different prerequisites. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 76.2 A join is a set of obligations

Represent the pending reviews as the set containing wording and execution. A matching human decision removes wording. A matching automated result removes execution. Removing the same completed obligation twice changes nothing. A counter that simply decrements on every received message can incorrectly reach zero after duplicate delivery.

The four pre-join states in the small program encode that set. OPEN means both remain. HUMAN means only execution remains. TESTED means only wording remains. BOTH means the join is eligible. A larger engine can store the obligations directly. Give each obligation a stable key and keep the identity of the evidence that satisfied it.

### Restart between the last two writes

Suppose the engine saves BOTH and then crashes before creating the next work item. On recovery it must discover the unfinished dispatch. Conversely, if it creates a work item and crashes before recording that fact, a repeated dispatch can create a duplicate. Store the new state and the obligation to dispatch together where possible. Have the consumer handle the same logical work identity consistently on replay.

A checkpoint should name the workflow definition revision, instance identity, subject revision, accepted inputs and last committed position. A snapshot called latest is insufficient when someone edits the workflow during a long human review. Replaying old events under a changed graph can reach a state that never existed under the original rules.

### Handle rejection as a product decision

The example studies successful branches and invalidation after a revision. A complete implementation needs a refusal and an amendment route. Decide whether a rejected wording review cancels the outstanding test, lets it finish for diagnosis or permits reuse under a documented input identity. Record that choice in the definition. A worker that finishes after cancellation should not be able to reopen the instance simply by posting its result.

## 76.3 Read the decision as a sequence of facts

![Joining human and automated work without losing progress](images/chapter-76/decision.png)

*Figure 76.1 · Joining human and automated work without losing progress.* [Editable Mermaid source](images/chapter-76/decision.mmd)

Read the arrows from `OPEN`. An event in this diagram is a claim that something has been established. For example, the label `revise` stands for a specific observation. A new candidate arrives while the join waits for dispatch. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a conditional state store and durable work queue.

### Field note · Do not mistake completion for success

A worker reports that its test job finished. The workflow engine marks the automated branch complete. When the human approval arrives, the join dispatches the package. The report itself contains a failed assertion.

The classroom event named tests means the required matching evidence was accepted. It is easy for an adapter to translate any job-completed event into that word. Give the adapter a successful process with a failed product verdict, a failed process with no verdict and a complete passing observation for the wrong subject. None should satisfy the outstanding obligation.

Keep rejected observations in the execution history where the team can investigate them. Removing them makes it hard to distinguish a worker that never reported from a job that failed three times. The join should consume evidence only after the result is interpreted, correlated and accepted. That is a stronger test than checking whether a row exists for each branch.

### Predict the branch

Start at `OPEN`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The reviewer accepts the wording before the tests finish.
2. The automated checks finish before the human decision.

The first observation calls for `HUMAN`. Persist the reviewer identity and subject. Keep the automated obligation open regardless of how many reviewers agree. The second calls for `TESTED`. Record the runner and fixture revision without manufacturing a human decision. Preserve this branch across a restart. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 76.4 A guided review of the decision table

### C01 · The reviewer accepts the wording before the tests finish

Persist the reviewer identity and subject. Keep the automated obligation open regardless of how many reviewers agree.

Give the first event its own acceptance check. Before `human` the instance is at `OPEN`. Afterwards it should be possible to show why it moved to `HUMAN`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `revise`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The automated checks finish before the human decision

Record the runner and fixture revision without manufacturing a human decision. Preserve this branch across a restart.

Read the example twice, once as the author and once as the workflow operator. The author can point to the line mapping `OPEN` and `tests` to `TESTED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input the initial position. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The matching test result arrives after wording approval

Check that both observations refer to the same workflow instance and revision before enabling the join.

Imagine a handover immediately before the last event. A colleague has recorded `HUMAN` and the intended next action. Should the incoming engineer supply `tests`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `human` and check the intermediate state. Then replay `human tests` in a fresh process and compare the result with `BOTH`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · The human decision arrives after the automated checks

Reach the same joined state in either completion order. Preserve the original event order for audit.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `tests human human`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The transport redelivers the exact same automated result

Deduplicate by event identity before counting prerequisites. A different result under the same identity needs investigation outside this model.

Put a breakpoint immediately before the transition out of `TESTED`. Change only the final input from `tests` to `claim`. The control reaches `TESTED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `TESTED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · A new candidate arrives while the join waits for dispatch

Invalidate the old permission to proceed. Launch a separate review for the new candidate and preserve the original history.

At this point in the exercise, introduce a second instance. Give the first one `human tests` and prepare the same prefix for a different subject. Deliver `revise` to the second instance only. The first must remain at `BOTH` while the second reaches `STALE`. The unequal results make accidental sharing easy to see.

### C07 · A single worker conditionally claims the joined work

Use a version check so only one owner advances the instance. A second claimant must reload the committed state.

Place this decision on a review card with the destination covered. The claim is that `claim` can be consumed at `BOTH`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `CLAIMED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The final work receipt matches the claimed instance

Store the completion and next notification durably. A restart after commit should see the recorded result.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `COMPLETE`. In particular, consider two workers racing to consume the same join. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `human tests claim`, the last established position is `CLAIMED`. An operator may suspect that `finish` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 76.5 Java workshop · WorkflowEngine

Open `code/chapter-76` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `OPEN`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | human | HUMAN | The reviewer accepts the wording before the tests finish |
| C02 | tests | TESTED | The automated checks finish before the human decision |
| C03 | human tests | BOTH | The matching test result arrives after wording approval |
| C04 | tests human | BOTH | The human decision arrives after the automated checks |
| C05 | tests tests | TESTED | The transport redelivers the exact same automated result |
| C06 | human tests revise | STALE | A new candidate arrives while the join waits for dispatch |
| C07 | human tests claim | CLAIMED | A single worker conditionally claims the joined work |
| C08 | human tests claim finish | COMPLETE | The final work receipt matches the claimed instance |
| C09 | claim | INVALID | No claim transition from OPEN |
| C10 | human tests claim finish tests | INVALID | No tests transition from COMPLETE |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-76/starter/WorkflowEngine.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
FAIL C06 expected STALE, saw BOTH
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C06. Before the last event the program should be at `BOTH`. The test then supplies `revise` and expects `STALE`. The starter preserves `BOTH`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\WorkflowEngine.java human tests revise
$LASTEXITCODE
java .\completed\WorkflowEngine.java human tests revise
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for WorkflowEngine. Explain the first point at which C06 diverges. Predict the effect of adding `claim` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** A new candidate arrives while the join waits for dispatch. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/WorkflowEngine.java`. Find the branch selected by `BOTH/revise`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class WorkflowEngine {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "OPEN";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "OPEN/human" -> "HUMAN";
                case "OPEN/tests" -> "TESTED";
                case "HUMAN/tests" -> "BOTH";
                case "TESTED/human" -> "BOTH";
                case "TESTED/tests" -> "TESTED";
                case "BOTH/revise" -> "STALE";
                case "BOTH/claim" -> "CLAIMED";
                case "CLAIMED/finish" -> "COMPLETE";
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

Append `claim` to C06. The correct history now ends at `INVALID`. The defective reader produces `CLAIMED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 42, failures = 0`. The extended suite exposes 3 discrepancies in the starter. The [test reader](../code/chapter-76/tests/Checks.java) and [extended suite](../code/chapter-76/tests/Explore.java) are complete Java programs in the project.

## 76.6 Transition coverage and its limits

The exercise has 7 reachable positions and 5 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 7 times 6, or 42 combinations. There are 8 declared transitions. The remaining 34 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| OPEN | the initial position | `human`, `tests` | 4 |
| HUMAN | `human` | `tests` | 5 |
| TESTED | `tests` | `human`, `tests` | 4 |
| BOTH | `human tests` | `revise`, `claim` | 4 |
| STALE | `human tests revise` | None | 6 |
| CLAIMED | `human tests claim` | `finish` | 5 |
| COMPLETE | `human tests claim finish` | None | 6 |

Look at `COMPLETE`. One way to get there is `human tests claim finish`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `OPEN`, `HUMAN`, `BOTH`, `CLAIMED`, `COMPLETE`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-76/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the workflow operator to invent an independent case before consulting the [decision notes](../code/chapter-76/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `OPEN` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C03 | 1 · human | `tests` | TESTED | BOTH |
| C04 | 1 · tests | `human` | HUMAN | BOTH |
| C05 | 1 · tests | `tests` | TESTED | TESTED |
| C06 | 1 · human | `tests revise` | INVALID | STALE |
| C07 | 1 · human | `tests claim` | INVALID | CLAIMED |
| C08 | 1 · human | `tests claim finish` | INVALID | COMPLETE |

Across the 16 single omissions from 6 histories, 7 produced INVALID, 7 reached another recognized position and 2 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

Consider C05. The shorter input `tests` still reaches `TESTED`. An observer who retained only the final position could not tell whether `tests` occurred at position 1. Check the underlying event record before inferring a complete history from that answer. The experiment concerns the words delivered to WorkflowEngine. To establish whether an operation really occurred, consult the authority that produced the event.

## 76.7 Recover a join after one worker restarts

### Reproduce a lost update

Give two workers the same initial checkpoint. The first appends a human result. The second appends a test result based on the stale copy. If the second write replaces the record without checking its version, the human observation disappears. Both workers may report success while the workflow waits forever.

Run the exercise again with a conditional version check. The second worker should discover that its starting point is stale, load the human result and apply the test observation against the new position. Confirm that both accepted observations refer to the same subject. Replaying an event against the newest record without checking subject identity can join work from different candidates.

### Test the wake-up path

An outstanding obligation can be fully recorded but never scheduled after a crash. Periodically compare eligible instances with outstanding dispatches. Give the repair worker the same claim rules as the ordinary dispatcher. Otherwise the recovery system itself can create duplicate execution.

Measure the age of the oldest eligible instance without a claim. A queue depth of one can look harmless until someone notices that the same item has been waiting since Tuesday. Surface a link to the accepted branch evidence so the operator can investigate without repeating the whole review.

### Questions from the review table

**Which event can arrive first?** The human or automated branch can complete first. The order is observable in history but should not change eligibility when the subject and decisions agree.

**What does a duplicate result mean?** An identical redelivery can be acknowledged without a new obligation. A changed result under a reused identity requires investigation.

**Can an operator force a join by editing the counter?** That destroys the relationship between obligations and their evidence. Use an authorized repair that records the missing fact and its source.

**What happens if a new candidate appears after the claim?** The teaching graph stops modeling invalidation at claim. The actual dispatcher needs an explicit cancellation and reconciliation policy after that point.

## 76.8 Handover exercise · A duplicate test result arriving before human review

The incoming team receives a short report of a duplicate test result arriving before human review. It also receives the output of WorkflowEngine, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the valid evidence already collected for this instance. Prevent dispatch under a stale candidate revision. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for a checkpoint with distinct completed obligation identities. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a late result from an abandoned candidate. Also consider two workers racing to consume the same join. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a conditional state store and durable work queue. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `BOTH` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `human tests revise` | `human tests claim` |
| Distinguishing fact | A new candidate arrives while the join waits for dispatch | A single worker conditionally claims the joined work |
| Result if established | STALE | CLAIMED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `STALE`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Use a version check so only one owner advances the instance. A second claimant must reload the committed state.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `revise` followed by `claim` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `human tests revise`. Expect `STALE`. Then start a fresh instance and supply `human tests claim`. Expect `CLAIMED`. Both paths arrive at `BOTH` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the operator resumes from a verified checkpoint with the same definition. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the workflow operator. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 76.9 Spec Kit workshop · Joining human and automated work without losing progress

Represent the two independent reviews as parallel tasks writing separate outputs. Give the final task explicit prerequisites and require it to compare the two candidate identities. Reorder the parallel tasks and ensure the same release decision remains possible. Then deliver the automated result twice before any human observation. A plan that treats the second result as a human completion has confused a dependency with an event count.

Use the [decision record](../code/chapter-76/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is two workers racing to consume the same join. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 76.10 Retire a step without losing the people waiting there

The platform team replaces a manual formatting review with a deterministic check. Three hundred active workflow instances are waiting for the old review. A developer proposes renaming the stored state and moving every instance to the new branch.

First determine what the old reviewer actually did. If the reviewer also examined the meaning of the refusal example, an automated formatting check covers only part of the obligation. Separate the two questions before mapping any instance. A state with a shorter name can conceal a larger change of responsibility.

Classify active work into groups. Some instances have already satisfied the old obligation. Others have a review in progress. A third group has not yet reached the step. Continuing under the earlier definition may be simplest for the first two groups. The third group may be suitable for a reviewed migration if all required conditions remain represented.

For each proposed migration, record the source definition and position, target definition and position, evidence carried forward and obligations reopened. Run the mapping on a copy of the instance store. Compare the number of eligible dispatches before and after. An unexpected increase deserves investigation before any real work is released.

This exercise gives the team an operational definition of a compatible workflow change. Compatibility includes the ability to account for unfinished work and explain why the new state is justified. A service that starts successfully after an upgrade can still strand every person waiting at a removed step.

The next chapter takes the same question across an authoring boundary. A new adapter needs to carry the obligation forward even when the document that originally expressed it has another shape.

[← Chapter 75](chapter-75.md) · [Contents](contents.md) · [Chapter 77 →](chapter-77.md)
