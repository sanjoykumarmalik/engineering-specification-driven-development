# Chapter 64 · Designing Audit Evidence That Survives a Disputed Handover

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XII · Enterprise Architecture, Governance and Security

[← Chapter 63](chapter-63.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-64/README.md) · [Chapter 65 →](chapter-65.md)

## 64.1 Reconstructing a contested transfer

Ravi remembers clicking Accept. Meera remembers seeing her own name ten minutes later. The service log contains the word success and the browser log contains a timeout. Both people are telling the truth about their experience. Neither log, read alone, tells us who owned E41 at the end of the shift.

Build an account of the decision from observations with distinct meanings. A recorded request, an authorization decision, an attempted effect and an authoritative receipt answer four different questions. Keep correlation identifiers stable while giving attempts their own identities. Preserve original observations when later evidence corrects the interpretation.

**The design problem.** Decide what evidence would allow the incident lead to defend a decision about a transfer with a stable operation identity. Be ready to explain why the design rules out a timestamp offered as proof of ownership. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 64.2 A timeline with two kinds of time

At 17:59:58 the desk submits o17. A worker receives the request at 17:59:59. At 18:00:01 the ledger commits revision 23. The client gives up at 18:00:02. A collector finally ingests the commit event at 18:00:09. Sorting only by collection time puts the timeout before the apparent transfer. Sorting only by clocks from different machines assumes a degree of synchronization the system may never have promised.

Keep the event's reported time, the observation time and a stable causal reference. Use the ledger's ordering for ownership revisions within the same episode. Record when a decision became visible on the desk separately. The question of when Ravi became responsible may have a different answer from when Meera learned about it.

### Write an incident answer with a confidence boundary

A careful incident note says that authoritative revision 23 records Ravi as the accepted owner under operation o17. The original client did not receive confirmation. At the time of investigation the desk projection still showed revision 22. The note names the evidence for each statement and leaves the reason for the lag open until somebody measures it.

An engineer suggests storing the full request and response in every log entry. Before accepting, ask who can read those logs, how long they remain, what a support export contains and whether the original payload can be retrieved through a controlled reference instead. A narrow event carrying operation, actor reference, policy revision, resource generation, verdict and relevant sequence can be more useful during an investigation than a page of raw data.

Finally rehearse a failure of the audit pipeline itself. If a durable ownership change succeeds while an independent log write fails, an operator needs to discover the missing record. A transactionally recorded delivery obligation or comparison with an authoritative ledger can expose that gap. A dashboard that counts only received audit records has no basis for detecting the absent one.

## 64.3 Read the decision as a sequence of facts

![Reconstructing a contested transfer](images/chapter-64/decision.png)

*Figure 64.1 · Reconstructing a contested transfer.* [Editable Mermaid source](images/chapter-64/decision.mmd)

Read the arrows from `OPEN`. An event in this diagram is a claim that something has been established. For example, the label `timeout` stands for a specific observation. The client connection closes before the reply arrives. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs an authoritative ownership ledger and a restricted event store.

### Field note · Reconcile a ten-minute dispute

The supervisor asks for the exact duration of the stale display. The last confirmed old screen is at 18:03 and the first confirmed new screen is at 18:10. The ledger changed at 18:00. Assuming comparable clocks and a single forward transition, the stale period lasted at least three minutes and no more than ten. The seven minutes between observations are an interval of uncertainty.

A report that says the screen was stale for exactly ten minutes confuses detection with occurrence. A report that says seven minutes subtracts the wrong pair of observations. If clients can switch between replicas and display an earlier revision again, even the single-transition assumption deserves a test.

Ask for one observation that could narrow the interval. A timestamped response from the same client at 18:06 carrying revision 23 would move the upper bound to six minutes under the stated assumptions. A response from a different browser might say something useful about service health while leaving Meera's experience unsettled. Attach the client scope to the answer.

### Predict the branch

Follow `request` to `LOGGED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The authority refuses the request before dispatch.
2. The policy service permits the current operation.

The first observation calls for `DENIED`. Record the decision reason in the restricted channel and verify that no downstream write was attempted. The second calls for `ALLOWED`. Save the evaluated policy revision and relevant scope. An allowance explains why dispatch was permissible but says nothing about its outcome. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 64.4 A guided review of the decision table

### C01 · The desk creates transfer operation o17 for E41

Capture the actor reference, episode generation, requested action and correlation ID. Avoid copying free-form support notes into the audit event.

Give the first event its own acceptance check. Before `request` the instance is at `OPEN`. Afterwards it should be possible to show why it moved to `LOGGED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `timeout`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The authority refuses the request before dispatch

Record the decision reason in the restricted channel and verify that no downstream write was attempted.

Read the example twice, once as the author and once as the incident lead. The author can point to the line mapping `LOGGED` and `refuse` to `DENIED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `refuse`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The policy service permits the current operation

Save the evaluated policy revision and relevant scope. An allowance explains why dispatch was permissible but says nothing about its outcome.

Imagine a handover immediately before the last event. A colleague has recorded `LOGGED` and the intended next action. Should the incoming engineer supply `permit`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `request` and check the intermediate state. Then replay `request permit` in a fresh process and compare the result with `ALLOWED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · A worker sends attempt a1 using operation o17

Keep attempt identity separate from operation identity so a retry can be recognized without erasing the first attempt.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `request permit dispatch dispatch`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The ledger confirms the transfer at ownership revision 23

Match the operation and episode before accepting the receipt. A successful response for another revision cannot answer this dispute.

Put a breakpoint immediately before the transition out of `SENT`. Change only the final input from `receipt` to `refuse`. The control reaches `APPLIED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `APPLIED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The client connection closes before the reply arrives

Preserve uncertainty explicitly. A timed-out caller cannot infer whether the server committed before the connection disappeared.

At this point in the exercise, introduce a second instance. Give the first one `request permit dispatch` and prepare the same prefix for a different subject. Deliver `timeout` to the second instance only. The first must remain at `SENT` while the second reaches `UNKNOWN`. The unequal results make accidental sharing easy to see.

### C07 · A later ledger query finds o17 at revision 23

Append the reconciled result with its source. Keeping the earlier timeout explains what the supervisor actually saw.

Place this decision on a review card with the destination covered. The claim is that `lookup` can be consumed at `UNKNOWN`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `APPLIED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · Operations compares the ledger with the desk display

Distinguish the successful ownership transition from a delayed projection. Assign a separate repair if the visible owner still lags.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `SETTLED`. In particular, consider a missing write between the database and audit sink. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `request permit dispatch receipt`, the last established position is `APPLIED`. An operator may suspect that `close` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 64.5 Java workshop · AuditTrail

Open `code/chapter-64` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `OPEN`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | request | LOGGED | The desk creates transfer operation o17 for E41 |
| C02 | request refuse | DENIED | The authority refuses the request before dispatch |
| C03 | request permit | ALLOWED | The policy service permits the current operation |
| C04 | request permit dispatch | SENT | A worker sends attempt a1 using operation o17 |
| C05 | request permit dispatch receipt | APPLIED | The ledger confirms the transfer at ownership revision 23 |
| C06 | request permit dispatch timeout | UNKNOWN | The client connection closes before the reply arrives |
| C07 | request permit dispatch timeout lookup | APPLIED | A later ledger query finds o17 at revision 23 |
| C08 | request permit dispatch receipt close | SETTLED | Operations compares the ledger with the desk display |
| C09 | close | INVALID | No close transition from OPEN |
| C10 | request permit dispatch receipt close timeout | INVALID | No timeout transition from SETTLED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-64/starter/AuditTrail.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
FAIL C06 expected UNKNOWN, saw SENT
FAIL C07 expected APPLIED, saw INVALID
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 2
```

Isolate C06. Before the last event the program should be at `SENT`. The test then supplies `timeout` and expects `UNKNOWN`. The starter preserves `SENT`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\AuditTrail.java request permit dispatch timeout
$LASTEXITCODE
java .\completed\AuditTrail.java request permit dispatch timeout
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for AuditTrail. Explain the first point at which C06 diverges. Predict the effect of adding `lookup` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The client connection closes before the reply arrives. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/AuditTrail.java`. Find the branch selected by `SENT/timeout`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class AuditTrail {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "OPEN";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "OPEN/request" -> "LOGGED";
                case "LOGGED/refuse" -> "DENIED";
                case "LOGGED/permit" -> "ALLOWED";
                case "ALLOWED/dispatch" -> "SENT";
                case "SENT/receipt" -> "APPLIED";
                case "SENT/timeout" -> "UNKNOWN";
                case "UNKNOWN/lookup" -> "APPLIED";
                case "APPLIED/close" -> "SETTLED";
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

Append `lookup` to C06. The correct history now ends at `APPLIED`. The defective reader produces `INVALID`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 72, failures = 0`. The extended suite exposes 4 discrepancies in the starter. The [test reader](../code/chapter-64/tests/Checks.java) and [extended suite](../code/chapter-64/tests/Explore.java) are complete Java programs in the project.

## 64.6 Transition coverage and its limits

The exercise has 8 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 8 times 9, or 72 combinations. There are 8 declared transitions. The remaining 64 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| OPEN | the initial position | `request` | 8 |
| LOGGED | `request` | `refuse`, `permit` | 7 |
| DENIED | `request refuse` | None | 9 |
| ALLOWED | `request permit` | `dispatch` | 8 |
| SENT | `request permit dispatch` | `receipt`, `timeout` | 7 |
| APPLIED | `request permit dispatch receipt` | `close` | 8 |
| UNKNOWN | `request permit dispatch timeout` | `lookup` | 8 |
| SETTLED | `request permit dispatch receipt close` | None | 9 |

Look at `SETTLED`. One way to get there is `request permit dispatch receipt close`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `OPEN`, `LOGGED`, `ALLOWED`, `SENT`, `APPLIED`, `SETTLED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-64/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the incident lead to invent an independent case before consulting the [decision notes](../code/chapter-64/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `OPEN` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · request | `refuse` | INVALID | DENIED |
| C03 | 1 · request | `permit` | INVALID | ALLOWED |
| C04 | 1 · request | `permit dispatch` | INVALID | SENT |
| C05 | 1 · request | `permit dispatch receipt` | INVALID | APPLIED |
| C06 | 1 · request | `permit dispatch timeout` | INVALID | UNKNOWN |
| C07 | 1 · request | `permit dispatch timeout lookup` | INVALID | APPLIED |
| C08 | 1 · request | `permit dispatch receipt close` | INVALID | SETTLED |
| C08 | 5 · close | `request permit dispatch receipt` | APPLIED | SETTLED |

Across the 25 single omissions from 7 histories, 18 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `close` at position 5 leaves `request permit dispatch receipt`. The reader reports `APPLIED` instead of `SETTLED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to AuditTrail. To establish whether an operation really occurred, consult the authority that produced the event.

## 64.7 Reconstruct a timeline that can withstand disagreement

### Test a reporting query against the wrong question

An investigator asks for the number of completed transfers. An analyst counts every event with a success flag. One transfer has a successful policy lookup, an accepted dispatch, a confirmed ledger result and a successful projection refresh. The report counts four. A second transfer receives two delivery acknowledgements but no authoritative result. The report adds two more.

Define the unit of analysis first. For this investigation count distinct transfers confirmed by the ownership ledger for the selected episodes and reporting window. Keep pending and disputed operations in separate columns. If o17 has two confirmed receipts for the same business transition, explain why before deciding whether the report should include one or two outcomes.

### Control access to explanations

A desk supervisor may need to know the currently responsible owner. An incident investigator may need the sequence of actor references and authorization decisions. A platform engineer debugging collection may need only receipt times, sizes and error categories. A single unrestricted log viewer would expose more detail than most users need.

Build different views over a controlled evidence store. Preserve links that let an authorized investigator move from a summary to supporting observations. Record access according to the organization's requirements. When a fact is corrected, show the original observation and the later correction together to those entitled to see both.

Finish the exercise by removing the ledger response from the evidence packet. The report should lose confidence in the final owner. If it still names Ravi solely because the worker logged success, the query is answering a different question.

### Questions from the review table

**Whose clock settles ownership?** North uses the ledger's ordered revisions within an episode. A client timestamp describes local experience and can be valuable without determining the authoritative order.

**Should a late success overwrite the timeout?** Preserve both. The timeout explains why the user retried. The later observation answers what the authoritative system eventually recorded.

**What if the same operation reference appears on two episodes?** Stop automatic reconciliation. Compare the complete resource identity and investigate the mapping before accepting either receipt as evidence for this transfer.

**Can a report name the responsible human?** An account reference alone may identify a shared service. Preserve delegation and review records where attribution is required, and avoid stronger claims than the evidence allows.

## 64.8 Handover exercise · A timeout followed by confirmed ownership

The incoming team receives a short report of a timeout followed by confirmed ownership. It also receives the output of AuditTrail, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the history of what the caller observed. Prevent a second attempt to transfer an already accepted offer. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the ledger revision associated with the operation identity. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a delayed projection showing the former owner. Also consider a missing write between the database and audit sink. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on an authoritative ownership ledger and a restricted event store. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `SENT` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `request permit dispatch receipt` | `request permit dispatch timeout` |
| Distinguishing fact | The ledger confirms the transfer at ownership revision 23 | The client connection closes before the reply arrives |
| Result if established | APPLIED | UNKNOWN |

With only the shared prefix, neither final event has been established. The reviewer may prefer `APPLIED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Preserve uncertainty explicitly. A timed-out caller cannot infer whether the server committed before the connection disappeared.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `receipt` followed by `timeout` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `request permit dispatch timeout`. Expect `UNKNOWN`. Then start a fresh instance and supply `request permit dispatch receipt`. Expect `APPLIED`. Both paths arrive at `SENT` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the current owner is confirmed through the ledger before another transfer. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the incident lead. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 64.9 Spec Kit workshop · Reconstructing a contested transfer

Extend a feature's recovery section with separate questions about request time, authoritative commit and visibility to the operator. Use the template override procedure from Chapter 58. Generate one new feature and inspect the resolved document. A feature describing a timeout should identify the query that settles ownership without asserting that the transfer failed. Park the override and confirm the written feature retains the reviewed answer. Keep live audit observations outside the example template.

Use the [decision record](../code/chapter-64/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a missing write between the database and audit sink. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 64.10 Explain the disagreement without blaming either operator

The incident lead returns with three observations. Operation o17 committed at ownership revision 23. The client never received confirmation. The screen that Meera consulted was still reading revision 22. An accurate explanation can now distinguish the ownership result from the user experience.

Tell the desk that the authoritative service recorded Ravi as the owner and that the display observed by Meera had not yet advanced. Explain how the duty team verified the active case. Avoid claiming that Ravi ignored the first reply or that Meera misunderstood the screen. The available evidence supports neither conclusion.

The platform team has a different task. It needs to establish whether revision 23 was published promptly, consumed by the projection worker, installed in the read model and returned to the client. One can measure each interval separately when suitable events exist. If the projection was current and only the browser was stale, adding more workers to the event pipeline would achieve little.

Use the incident to propose one additional observation with a clear purpose. For example, including the projection revision in a restricted diagnostic response can distinguish stale data supplied by the server from stale content retained by the viewer. Give that field an access policy and a retention decision. More logging has a cost even when a particular observation is useful.

At the end of the review, ask someone outside the original team to follow the chain from the episode to the accepted transfer and the delayed display. If the investigation depends on knowing a private nickname for a service or remembering which screen was open that week, the account remains fragile. A practical audit design allows a competent successor to reconstruct the decision from ordinary recorded facts.

[← Chapter 63](chapter-63.md) · [Contents](contents.md) · [Chapter 65 →](chapter-65.md)
