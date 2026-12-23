# Chapter 72 · Testing Interrupted Work, Retries and Reconciliation

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIV · Testing, Evaluation and Framework Reliability

[← Chapter 71](chapter-71.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-72/README.md) · [Chapter 73 →](chapter-73.md)

## 72.1 Recovery of a reminder after an uncertain write

The reminder worker crashes between sending a message and saving its receipt. When the replacement process starts it sees an unfinished task. Sending again risks two messages. Marking the task complete risks sending none.

Distinguish the logical intention from every attempt to deliver it. The business wants at most one visible reminder for a site, episode and offer generation within the agreed policy. A local flag cannot settle a remote effect after a lost response. Recovery depends on what the destination can establish about the original operation.

**The design problem.** Decide what evidence would allow the reliability engineer to defend a decision about one durable reminder intention and a destination lookup. Be ready to explain why the design rules out unlimited retries against a non-idempotent receiver. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 72.2 Four places to interrupt one delivery

Stop the worker before the intent transaction commits. On restart the system should find either the whole committed intention or no committed intention under the transaction's rules. Now stop it after commit but before dispatch. The intention should be discoverable and still have the original identity.

The third interruption is harder. Let the receiver commit and suppress its reply. The worker now has local evidence of an attempt and no conclusive result. Ask the receiver about the exact operation. Finally interrupt the process after saving the receipt but before acknowledging the queue. A redelivery should recognize the durable completion and avoid dispatch.

### Choose a key that means what the user means

If the key is only E41, a future offer for the same episode can be suppressed forever. If the key is a fresh timestamp for every attempt, every retry looks like new work. Include the relevant tenant, site, episode, offer generation and reminder purpose. Define the receiver's treatment of a reused key with a different payload. A conflicting request should produce a visible disagreement.

Consider the lifetime of that identity. Suppose the receiver remembers a key for one day and the local team replays an old queue after a three-day outage. The apparent guarantee has expired. Require another authoritative check or operational reconciliation before a replay outside the protected interval. Waiting longer can change the safety of the operation.

### Distinguish three useful guarantees

The database can enforce one stored intent per business key. The receiver may guarantee one accepted effect for repeated calls under its contract. The operator may still see two notifications if a later channel duplicates delivery. Write acceptance examples at the boundary the business actually cares about. Observing a unique database row says little about what appeared on two devices. Record the destination, time and visible outcome separately during the exercise.

## 72.3 Read the decision as a sequence of facts

![Recovery of a reminder after an uncertain write](images/chapter-72/decision.png)

*Figure 72.1 · Recovery of a reminder after an uncertain write.* [Editable Mermaid source](images/chapter-72/decision.mmd)

Read the arrows from `NEW`. An event in this diagram is a claim that something has been established. For example, the label `unavailable` stands for a specific observation. The lookup service cannot establish what happened. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs durable work records and a destination with explicit deduplication semantics.

### Field note · A reminder delivered after it ceased to matter

The destination reports that the first attempt was never accepted. The receiver can still recognize the original key. Everything appears ready for a retry. Ravi accepted the offer five minutes ago.

The technical right to retry and the business reason to retry have separated. Recheck the current generation and lifecycle before sending. A negative lookup answers what happened to the earlier operation. It cannot establish that a pending reminder is still appropriate.

For the rehearsal, pause immediately after the lookup. Advance the offer to accepted and then resume the worker. Observe whether the destination received another call. Repeat with the offer still pending. The two runs should differ at the point where the worker checks current eligibility. A second check still leaves a race with any later acceptance. If the product requires a stronger guarantee, define where acceptance and notification eligibility are ordered, and what the destination does with previously accepted but undelivered work.

### Predict the branch

Follow `persist claim dispatch lost` to `UNCERTAIN`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The destination reports the original operation as accepted.
2. The lookup service cannot establish what happened.

The first observation calls for `DONE`. Attach the recovered receipt without dispatching another message. Reconcile the original attempt and the lookup separately. The second calls for `HELD`. Bound automatic recovery and assign the case to an operator. Uncertainty is a legitimate outcome that needs an owner. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 72.4 A guided review of the decision table

### C01 · The service records the intent for one eligible offer generation

Commit the stable business key and required work durably. A restart must discover the same intention without inventing another identity.

Give the first event its own acceptance check. Before `persist` the instance is at `NEW`. Afterwards it should be possible to show why it moved to `SAVED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `present`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · A worker claims the persisted intention for a bounded interval

Use an atomic ownership check and guard against stale workers. Expiring a lease alone cannot revoke an in-flight request.

Read the example twice, once as the author and once as the reliability engineer. The author can point to the line mapping `SAVED` and `claim` to `OWNED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `claim`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The worker calls the destination with the stable operation key

Record the attempt before handing off control. Reusing a key requires the same logical payload and destination.

Imagine a handover immediately before the last event. A colleague has recorded `OWNED` and the intended next action. Should the incoming engineer supply `dispatch`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `persist claim` and check the intermediate state. Then replay `persist claim dispatch` in a fresh process and compare the result with `INFLIGHT`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · The destination confirms one accepted reminder

Persist a matching receipt before declaring completion. A separate test must establish whether acceptance means visible delivery.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `persist claim dispatch ack ack`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The connection fails after the receiver may have committed

On recovery consult authoritative evidence instead of inferring a failure from the missing reply. Keep the original key.

Put a breakpoint immediately before the transition out of `INFLIGHT`. Change only the final input from `lost` to `persist`. The control reaches `UNCERTAIN` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `UNCERTAIN` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The destination reports the original operation as accepted

Attach the recovered receipt without dispatching another message. Reconcile the original attempt and the lookup separately.

At this point in the exercise, introduce a second instance. Give the first one `persist claim dispatch lost` and prepare the same prefix for a different subject. Deliver `present` to the second instance only. The first must remain at `UNCERTAIN` while the second reaches `DONE`. The unequal results make accidental sharing easy to see.

### C07 · The lookup service cannot establish what happened

Bound automatic recovery and assign the case to an operator. Uncertainty is a legitimate outcome that needs an owner.

Place this decision on a review card with the destination covered. The claim is that `unavailable` can be consumed at `UNCERTAIN`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `HELD` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The receiver guarantees safe replay for the still-valid key and payload

Check the operation remains appropriate for the offer and within the deduplication window. Schedule a bounded retry with the same identity.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `SAVED`. In particular, consider a destination forgetting a key before the retry window ends. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `persist claim dispatch lost`, the last established position is `UNCERTAIN`. An operator may suspect that `retry` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 72.5 Java workshop · RecoveryDrill

Open `code/chapter-72` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `NEW`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | persist | SAVED | The service records the intent for one eligible offer generation |
| C02 | persist claim | OWNED | A worker claims the persisted intention for a bounded interval |
| C03 | persist claim dispatch | INFLIGHT | The worker calls the destination with the stable operation key |
| C04 | persist claim dispatch ack | DONE | The destination confirms one accepted reminder |
| C05 | persist claim dispatch lost | UNCERTAIN | The connection fails after the receiver may have committed |
| C06 | persist claim dispatch lost present | DONE | The destination reports the original operation as accepted |
| C07 | persist claim dispatch lost unavailable | HELD | The lookup service cannot establish what happened |
| C08 | persist claim dispatch lost retry | SAVED | The receiver guarantees safe replay for the still-valid key and payload |
| C09 | ack | INVALID | No ack transition from NEW |
| C10 | persist claim dispatch lost unavailable unavailable | INVALID | No unavailable transition from HELD |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-72/starter/RecoveryDrill.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
PASS C06
FAIL C07 expected HELD, saw UNCERTAIN
PASS C08
PASS C09
FAIL C10 expected INVALID, saw UNCERTAIN
Cases = 10, failures = 2
```

Isolate C07. Before the last event the program should be at `UNCERTAIN`. The test then supplies `unavailable` and expects `HELD`. The starter preserves `UNCERTAIN`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\RecoveryDrill.java persist claim dispatch lost unavailable
$LASTEXITCODE
java .\completed\RecoveryDrill.java persist claim dispatch lost unavailable
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for RecoveryDrill. Explain the first point at which C07 diverges. Predict the effect of adding `present` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The lookup service cannot establish what happened. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/RecoveryDrill.java`. Find the branch selected by `UNCERTAIN/unavailable`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class RecoveryDrill {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "NEW";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "NEW/persist" -> "SAVED";
                case "SAVED/claim" -> "OWNED";
                case "OWNED/dispatch" -> "INFLIGHT";
                case "INFLIGHT/ack" -> "DONE";
                case "INFLIGHT/lost" -> "UNCERTAIN";
                case "UNCERTAIN/present" -> "DONE";
                case "UNCERTAIN/unavailable" -> "HELD";
                case "UNCERTAIN/retry" -> "SAVED";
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

Append `present` to C07. The correct history now ends at `INVALID`. The defective reader produces `DONE`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 63, failures = 0`. The extended suite exposes 4 discrepancies in the starter. The [test reader](../code/chapter-72/tests/Checks.java) and [extended suite](../code/chapter-72/tests/Explore.java) are complete Java programs in the project.

## 72.6 Transition coverage and its limits

The exercise has 7 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 7 times 9, or 63 combinations. There are 8 declared transitions. The remaining 55 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| NEW | the initial position | `persist` | 8 |
| SAVED | `persist` | `claim` | 8 |
| OWNED | `persist claim` | `dispatch` | 8 |
| INFLIGHT | `persist claim dispatch` | `ack`, `lost` | 7 |
| DONE | `persist claim dispatch ack` | None | 9 |
| UNCERTAIN | `persist claim dispatch lost` | `present`, `unavailable`, `retry` | 6 |
| HELD | `persist claim dispatch lost unavailable` | None | 9 |

Look at `HELD`. One way to get there is `persist claim dispatch lost unavailable`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `NEW`, `SAVED`, `OWNED`, `INFLIGHT`, `UNCERTAIN`, `HELD`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-72/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the reliability engineer to invent an independent case before consulting the [decision notes](../code/chapter-72/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `NEW` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · persist | `claim` | INVALID | OWNED |
| C03 | 1 · persist | `claim dispatch` | INVALID | INFLIGHT |
| C04 | 1 · persist | `claim dispatch ack` | INVALID | DONE |
| C05 | 1 · persist | `claim dispatch lost` | INVALID | UNCERTAIN |
| C06 | 1 · persist | `claim dispatch lost present` | INVALID | DONE |
| C07 | 1 · persist | `claim dispatch lost unavailable` | INVALID | HELD |
| C08 | 1 · persist | `claim dispatch lost retry` | INVALID | SAVED |
| C08 | 5 · retry | `persist claim dispatch lost` | UNCERTAIN | SAVED |

Across the 28 single omissions from 7 histories, 21 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `retry` at position 5 leaves `persist claim dispatch lost`. The reader reports `UNCERTAIN` instead of `SAVED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to RecoveryDrill. To establish whether an operation really occurred, consult the authority that produced the event.

## 72.7 Stage an interruption with a controlled receiver

### Build a deterministic fault injection point

A common rehearsal sends a request and randomly terminates the worker. After many runs nobody knows whether the crucial interruption happened. Instead, have a synthetic destination persist the operation and signal a test barrier before it releases the response. Stop the worker at that barrier. The team now knows which side of the commit the experiment reached.

Restart with the original local record and inspect the destination independently. Verify how many logical effects exist, how many delivery attempts took place and whether the recovered worker established a final disposition. A rising attempt count can be acceptable under a bounded retry policy while a second user-visible effect remains a defect.

### Test the refusal to guess

Disable the authoritative lookup after the simulated response loss. If the receiver offers no safe replay guarantee, the worker should hand the case to a responsible person. Give that person the operation key, subject, last known attempt and permitted investigation steps. Exclude private message content unless it is needed for the review.

Measure the age of unresolved intentions. A conservative hold can protect against duplication while also creating a growing queue of cases that need attention. Agree how the duty team detects that queue, who handles it overnight and when the business should switch to a separate authorized process.

### Questions from the review table

**Which interruption exposes the most uncertainty?** Losing the reply after a possible commit leaves the caller unable to distinguish success from failure using local state alone.

**Can a new worker reuse the previous payload?** First confirm the offer is still eligible and the receiver accepts a repeat under the original contract. A changed payload can represent a different business action.

**What if the offer closes during reconciliation?** Preserve the evidence of the earlier attempt. Suppress further pending reminders and determine whether a previously accepted notification needs a compensating update.

**Does a lease guarantee one worker effect?** A stale worker may continue after lease expiry. Protect the effect with receiver-side enforcement or another appropriate coordination mechanism.

## 72.8 Handover exercise · A lost acknowledgement after the destination commits

The incoming team receives a short report of a lost acknowledgement after the destination commits. It also receives the output of RecoveryDrill, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the durable intention for the original generation. Prevent a second visible reminder for one logical event. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the receiver's recorded operation and original payload identity. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a replay outside the receiver's retention period. Also consider a destination forgetting a key before the retry window ends. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on durable work records and a destination with explicit deduplication semantics. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `UNCERTAIN` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `persist claim dispatch lost unavailable` | `persist claim dispatch lost retry` |
| Distinguishing fact | The lookup service cannot establish what happened | The receiver guarantees safe replay for the still-valid key and payload |
| Result if established | HELD | SAVED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `HELD`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Check the operation remains appropriate for the offer and within the deduplication window. Schedule a bounded retry with the same identity.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `unavailable` followed by `retry` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `persist claim dispatch lost unavailable`. Expect `HELD`. Then start a fresh instance and supply `persist claim dispatch lost present`. Expect `DONE`. Both paths arrive at `UNCERTAIN` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that operations investigates the uncertain effect before authorizing any replacement. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the reliability engineer. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 72.9 BMAD workshop · Recovery of a reminder after an uncertain write

Ask the story author to write the user's experience after an uncertain send. A separate engineering note should identify the receiver's actual duplicate-handling contract. Link a recipient observation to the release evidence, then remove the lookup service from the rehearsal. Confirm that the duty team can find the unresolved intention without sending a second message. This is a recovery story with an observable stopping point even though no automatic retry occurs.

Use the [decision record](../code/chapter-72/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a destination forgetting a key before the retry window ends. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 72.10 The test that ends with no automatic retry

At the end of the exercise, let the destination become unavailable just after the worker sends its request. The service cannot confirm whether it accepted the reminder. The deduplication window expires while operations is investigating. A manager asks the engineer to press Retry so the case can leave the dashboard.

The correct classroom answer is a hold. The original key may no longer protect the user from a duplicate. A fresh key would deliberately identify another operation. A decision to send again requires an authorized business judgment informed by the risk of duplication and the risk of leaving the case unattended.

Prepare a recovery card containing the resource generation, intended recipient, original operation identity, time of the attempt, evidence already checked and the next authorized investigation. Keep sensitive content in its proper system. An operator should be able to decide what to inspect without receiving the entire original payload.

Next, restore the destination and return a receipt confirming acceptance of the first operation. The operator should attach that observation to the unresolved record and close the uncertainty without creating another reminder. Repeat with a definitive refusal from the destination. Reevaluate the current offer before deciding whether a new delivery remains appropriate.

This exercise is useful because it measures the team's ability to stop. Many recovery demonstrations prove that an operation eventually succeeds when infrastructure returns. Far fewer establish that the worker can decline to repeat an uncertain action, explain why it stopped and preserve enough information for a responsible successor to finish the investigation.

The distinction will matter when the team starts measuring reliability. A held operation can protect correctness while still consuming time and attention. The next chapter gives both consequences a place in the release decision.

[← Chapter 71](chapter-71.md) · [Contents](contents.md) · [Chapter 73 →](chapter-73.md)
