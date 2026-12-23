# Chapter 66 · Handling Duplicate and Out-of-Order Repository Events

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIII · Enterprise Integrations and Advanced Extensibility

[← Chapter 65](chapter-65.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-66/README.md) · [Chapter 67 →](chapter-67.md)

## 66.1 Updating a review projection from repository events

A webhook arrives twice while the worker is restarting. A third message describes a newer change. By the time the original delivery returns, the review page has advanced. The oldest payload is now the last thing the service heard.

Separate delivery identity from resource order. A stable delivery identifier can recognize a replay. Ordering needs a sequence guaranteed by the source for this resource, or a fresh authoritative read. North's teaching feed supplies a contiguous per-resource sequence. Many real providers do not. Never invent a sequence by sorting arrival times.

**The design problem.** Decide what evidence would allow the integration engineer to defend a decision about one repository resource with an authoritative sequence. Be ready to explain why the design rules out a global ordering inferred from wall clocks. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 66.2 A gap is a question about history

Suppose the desk received sequence 10 and now sees 14. Four events might be missing from a global feed if the subscription filters unrelated repositories. Under North's deliberately contiguous per-resource contract, three intermediate numbers are missing. Before writing a gap detector, inspect what the source actually promises. A monotonic revision can increase by more than one without any delivery loss.

With a provider that offers no useful sequence, treat the notification as an invitation to fetch current state. A fresh read can repair a projection of the current owner. It cannot recreate a history of every transition. A team that must account for every approval and withdrawal needs another source of history.

### Decide when to acknowledge

A receiver can acknowledge after a validated message is durably accepted into an inbox. A separate worker applies it to the review projection. If the process dies before the durable step, the sender's retry or a reconciliation job must recover the message. If it dies after acceptance but before the acknowledgement reaches the sender, another delivery should find the existing inbox entry.

Separate the identity of a received delivery from the identity of the business operation. Two provider events may describe one change. Deduplicating by delivery ID alone can still leave two notifications in a user's inbox. Define a second key for the effect the user should observe, with a lifetime long enough to cover the expected recovery period.

### Repair without moving backwards

While a snapshot request is outstanding, revision 16 arrives. A response covering 14 may be accurate and already insufficient. Retain the largest outstanding requirement and any buffered events. Install a snapshot only under the chosen coverage condition. If the backlog grows beyond what the worker can safely retain, discard the incomplete projection under a documented recovery procedure and rebuild from a trusted source. Operators need to know which decisions were suspended while this happened.

## 66.3 Read the decision as a sequence of facts

![Updating a review projection from repository events](images/chapter-66/decision.png)

*Figure 66.1 · Updating a review projection from repository events.* [Editable Mermaid source](images/chapter-66/decision.mmd)

Read the arrows from `EMPTY`. An event in this diagram is a claim that something has been established. For example, the label `gap` stands for a specific observation. The feed jumps from revision 11 to revision 14. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a durable inbox and conditional projection update.

### Field note · A projection can be right for the wrong reason

A desk projection says Ravi owns E41. An independent read of the ledger also says Ravi owns E41. The repair worker celebrates. Then the incident reviewer finds two transfers in the interval. Ownership briefly returned to Meera before Ravi accepted again.

The two observations agree about the current person. They tell us nothing about the intermediate obligation. A notification owed to Meera during that interval may still be missing. Rebuilding the current projection is appropriate for the display. It cannot settle the notification dispute.

Prepare an example in which revision 11 names Ravi, 12 names Meera and 13 names Ravi. Deliver 13 immediately after 11. Give one team a current-state reader and the other a transition archive. Ask each team to explain what it can prove about revision 12. A consumer required to report every transfer needs access to history or a separate recoverable obligation for each change. This distinction belongs in the provider agreement before the team commits to an integration.

### Predict the branch

Follow `seed` to `CURRENT`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. Delivery d10 arrives again with the identical body.
2. The next contiguous event names the same resource.

The first observation calls for `CURRENT`. Compare the stored identity and content before acknowledging a repeat. A no-op must leave the projection and effect count unchanged. The second calls for `CURRENT`. Advance the checkpoint and projection atomically. A later notification should be queued from a recoverable record of that commit. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 66.4 A guided review of the decision table

### C01 · The system obtains a complete snapshot at sequence 10

Save the projection and its checkpoint together. Begin consuming only after the initial state has a known relationship to incoming events.

Give the first event its own acceptance check. Before `seed` the instance is at `EMPTY`. Afterwards it should be possible to show why it moved to `CURRENT`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `stale`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · Delivery d10 arrives again with the identical body

Compare the stored identity and content before acknowledging a repeat. A no-op must leave the projection and effect count unchanged.

Read the example twice, once as the author and once as the integration engineer. The author can point to the line mapping `CURRENT` and `repeat` to `CURRENT`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `repeat`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The next contiguous event names the same resource

Advance the checkpoint and projection atomically. A later notification should be queued from a recoverable record of that commit.

Imagine a handover immediately before the last event. A colleague has recorded `CURRENT` and the intended next action. Should the incoming engineer supply `next`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `seed` and check the intermediate state. Then replay `seed next` in a fresh process and compare the result with `CURRENT`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · An earlier update arrives after a newer revision

Keep the higher authoritative checkpoint. Record the obsolete observation without replacing the current review state.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `seed old old`. The model returns `CURRENT`. Both invocations leave the reader in the same named state. Reaching the same state twice can still produce two external calls. Inspect the effect count independently.

### C05 · The feed jumps from revision 11 to revision 14

Withhold the incomplete projection from decisions that require current data. Request a covering snapshot or missing range.

Put a breakpoint immediately before the transition out of `CURRENT`. Change only the final input from `gap` to `repaired`. The control reaches `PAUSED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `PAUSED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The first repair snapshot is older than the observed gap

Require a repair that covers the outstanding high-water mark. Keep track of additional messages received during repair.

At this point in the exercise, introduce a second instance. Give the first one `seed gap` and prepare the same prefix for a different subject. Deliver `stale` to the second instance only. The first must remain at `PAUSED` while the second reaches `PAUSED`. Because the before and after labels coincide here, use independent event histories to tell which instance received the observation.

### C07 · An authoritative snapshot covers the outstanding revisions

Install the new checkpoint conditionally and reconcile buffered events beyond it. A snapshot arriving late must never overwrite a newer repair.

Place this decision on a review card with the destination covered. The claim is that `repaired` can be consumed at `PAUSED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `CURRENT` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The same delivery identifier appears with different content

Preserve both observations for investigation. Treat the identity conflict separately from ordinary duplicate delivery.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `QUARANTINE`. In particular, consider a crash between a side effect and marking the inbox complete. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `seed`, the last established position is `CURRENT`. An operator may suspect that `collision` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 66.5 Java workshop · DeliveryInbox

Open `code/chapter-66` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `EMPTY`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | seed | CURRENT | The system obtains a complete snapshot at sequence 10 |
| C02 | seed repeat | CURRENT | Delivery d10 arrives again with the identical body |
| C03 | seed next | CURRENT | The next contiguous event names the same resource |
| C04 | seed old | CURRENT | An earlier update arrives after a newer revision |
| C05 | seed gap | PAUSED | The feed jumps from revision 11 to revision 14 |
| C06 | seed gap stale | PAUSED | The first repair snapshot is older than the observed gap |
| C07 | seed gap repaired | CURRENT | An authoritative snapshot covers the outstanding revisions |
| C08 | seed collision | QUARANTINE | The same delivery identifier appears with different content |
| C09 | collision | INVALID | No collision transition from EMPTY |
| C10 | seed collision stale | INVALID | No stale transition from QUARANTINE |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-66/starter/DeliveryInbox.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
FAIL C05 expected PAUSED, saw CURRENT
FAIL C06 expected PAUSED, saw INVALID
FAIL C07 expected CURRENT, saw INVALID
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 3
```

Isolate C05. Before the last event the program should be at `CURRENT`. The test then supplies `gap` and expects `PAUSED`. The starter preserves `CURRENT`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\DeliveryInbox.java seed gap
$LASTEXITCODE
java .\completed\DeliveryInbox.java seed gap
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for DeliveryInbox. Explain the first point at which C05 diverges. Predict the effect of adding `collision` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The feed jumps from revision 11 to revision 14. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/DeliveryInbox.java`. Find the branch selected by `CURRENT/gap`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class DeliveryInbox {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "EMPTY";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "EMPTY/seed" -> "CURRENT";
                case "CURRENT/repeat" -> "CURRENT";
                case "CURRENT/next" -> "CURRENT";
                case "CURRENT/old" -> "CURRENT";
                case "CURRENT/gap" -> "PAUSED";
                case "PAUSED/stale" -> "PAUSED";
                case "PAUSED/repaired" -> "CURRENT";
                case "CURRENT/collision" -> "QUARANTINE";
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

Append `collision` to C05. The correct history now ends at `INVALID`. The defective reader produces `QUARANTINE`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 36, failures = 0`. The extended suite exposes 8 discrepancies in the starter. The [test reader](../code/chapter-66/tests/Checks.java) and [extended suite](../code/chapter-66/tests/Explore.java) are complete Java programs in the project.

## 66.6 Transition coverage and its limits

The exercise has 4 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 4 times 9, or 36 combinations. There are 8 declared transitions. The remaining 28 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| EMPTY | the initial position | `seed` | 8 |
| CURRENT | `seed` | `repeat`, `next`, `old`, `gap`, `collision` | 4 |
| PAUSED | `seed gap` | `stale`, `repaired` | 7 |
| QUARANTINE | `seed collision` | None | 9 |

Look at `QUARANTINE`. One way to get there is `seed collision`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `EMPTY`, `CURRENT`, `QUARANTINE`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-66/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the integration engineer to invent an independent case before consulting the [decision notes](../code/chapter-66/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `EMPTY` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · seed | `repeat` | INVALID | CURRENT |
| C03 | 1 · seed | `next` | INVALID | CURRENT |
| C04 | 1 · seed | `old` | INVALID | CURRENT |
| C05 | 1 · seed | `gap` | INVALID | PAUSED |
| C06 | 1 · seed | `gap stale` | INVALID | PAUSED |
| C07 | 1 · seed | `gap repaired` | INVALID | CURRENT |
| C08 | 1 · seed | `collision` | INVALID | QUARANTINE |
| C06 | 3 · stale | `seed gap` | PAUSED | PAUSED |
| C08 | 2 · collision | `seed` | CURRENT | QUARANTINE |

Across the 16 single omissions from 7 histories, 9 produced INVALID, 3 reached another recognized position and 4 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

Consider C02. The shorter input `seed` still reaches `CURRENT`. An observer who retained only the final position could not tell whether `repeat` occurred at position 2. Check the underlying event record before inferring a complete history from that answer. The experiment concerns the words delivered to DeliveryInbox. To establish whether an operation really occurred, consult the authority that produced the event.

## 66.7 Recover the projection while events continue arriving

### Separate queue pressure from correctness

During recovery, a high-volume repository can generate work faster than a single repair worker can apply it. Measure the rate of incoming messages, the age of the oldest unresolved item and the number of resources waiting for a refresh. A low average delay can conceal one resource whose gap never closes.

For a current-state view, it may be safe to combine several refresh requests into one request covering the newest required version. This optimization depends on the purpose of the projection. If each transition creates an individual business obligation, combining the requests can erase required effects. Write a separate acceptance example for the coalescing rule before enabling it.

### Scope the checkpoint

Repository A can reach revision 80 while repository B remains at revision 4. A worker using a single global checkpoint might discard B's next valid event as obsolete. Include the source, tenant, resource and stream generation wherever the provider scopes its sequence. Decide what happens if a repository is deleted and recreated under the same familiar name.

A practical test interleaves events from two resources, then interrupts the worker after only one checkpoint advances. Recover the process and compare both projections against their authoritative sources. The test should include a duplicate from the recovered resource and a genuinely new update from the other one. It exposes a global deduplication key that appeared correct in a single-resource demonstration.

### Questions from the review table

**Does receiving the same delivery twice imply two business actions?** Compare the stable operation identity and content. A repeated transport attempt may describe one logical action already committed.

**Can a later snapshot stand in for three missing decisions?** It can establish the current value under a supported snapshot contract. It cannot reconstruct the individual approvals or withdrawals that produced it.

**Where does the repair start after another restart?** Persist the repair requirement and verified checkpoint. An in-memory flag disappears precisely when a new worker needs to know that the projection is incomplete.

**What if a valid old event arrives after repair?** Compare it with the installed checkpoint under the provider's ordering contract. Record it as obsolete without undoing the repaired projection.

## 66.8 Handover exercise · A snapshot that loses a race with newer events

The incoming team receives a short report of a snapshot that loses a race with newer events. It also receives the output of DeliveryInbox, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the most recent confirmed resource state. Prevent publication from an incomplete projection. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the stored checkpoint and largest unresolved source position. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a repeated notification after acknowledgement loss. Also consider a crash between a side effect and marking the inbox complete. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a durable inbox and conditional projection update. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `PAUSED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `seed gap stale` | `seed gap repaired` |
| Distinguishing fact | The first repair snapshot is older than the observed gap | An authoritative snapshot covers the outstanding revisions |
| Result if established | PAUSED | CURRENT |

With only the shared prefix, neither final event has been established. The reviewer may prefer `PAUSED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Install the new checkpoint conditionally and reconcile buffered events beyond it. A snapshot arriving late must never overwrite a newer repair.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `stale` followed by `repaired` the model returns `CURRENT`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `seed gap`. Expect `PAUSED`. Then start a fresh instance and supply `seed repeat`. Expect `CURRENT`. Both paths arrive at `CURRENT` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the worker rebuilds the projection from a verified upstream snapshot. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the integration engineer. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 66.9 GSD workshop · Updating a review projection from repository events

Separate the inbox migration from the projection rollout. Plan a wave that records validated deliveries while leaving the existing reader authoritative. Compare the shadow projection against the trusted source after a gap, a duplicate and an older delivery. Only a subsequent wave may make the new reader authoritative. A rollback should disable the new projection without losing the inbox observations needed to investigate why it drifted.

Use the [decision record](../code/chapter-66/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a crash between a side effect and marking the inbox complete. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 66.10 Find a safe point to resume the feed

A repair finishes and reports a snapshot through sequence 16. Two messages remain buffered. One describes revision 15 and the other describes revision 17. The current-state projection can discard the earlier value after confirming that the snapshot covers the same resource generation. The next contiguous value can be applied under the normal rule.

Change the second message to revision 19. Installing 16 may improve the stored picture, but the worker still knows that the picture is incomplete. Keep the restriction on decisions requiring freshness until the outstanding gap is addressed. A status called repaired should tell an operator which guarantee has been restored.

Now change the source contract. The provider supplies an opaque revision token and a timestamp, with no arithmetic meaning attached to the token. Neither the difference between 16 and 19 nor lexical ordering can establish the missing history. Move comparison to an authoritative conditional read or supported change feed. Preserve the notification as a reason to refresh.

The distinction matters when choosing a connector. A provider may supply everything necessary for displaying the current owner while providing too little history for investigating every ownership change. Write the two capabilities as separate requirements and test them separately before committing to one integration.

Finish by asking the operator how they would recognize a permanent gap. A repair job that wakes up, receives an insufficient snapshot and reschedules itself forever can look healthy on a process dashboard. Report the age of the unresolved gap and the source position that would settle it. Give someone responsibility for the cases waiting behind that gap. Recovery becomes useful when the desk can tell which decisions it can safely make again.

[← Chapter 65](chapter-65.md) · [Contents](contents.md) · [Chapter 67 →](chapter-67.md)
