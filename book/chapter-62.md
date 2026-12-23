# Chapter 62 · Separating Proposal, Approval and Execution

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XII · Enterprise Architecture, Governance and Security

[← Chapter 61](chapter-61.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-62/README.md) · [Chapter 63 →](chapter-63.md)

## 62.1 Independent approval of a release candidate

The review screen says two approvals. The first belongs to Ravi. The second belongs to the release service that Ravi started from his laptop. Meera opens the event history and discovers that both decisions came from the same person. The screen counted accounts. The policy was about people.

Separate the identity that proposes a change from the authority that accepts its risk and the process that executes it. Delegation makes a principal's effective authority more important than the name on the process. Bind the decision to a particular candidate, target and policy revision. Editing the candidate creates a different question for the reviewer.

**The design problem.** Decide what evidence would allow the release owner to defend a decision about a reviewed deployment manifest. Be ready to explain why the design rules out a second account under the author's control. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 62.2 Who is the second person?

Draw a line from the deployment worker to the job that started it. Follow that line back through the scheduler to Ravi. The worker may have an identity, a service account and a detailed audit trail. Those facts establish which software acted. They do not establish that anybody challenged Ravi's judgment.

North uses independent review because the person who introduced a change is likely to share its assumptions. A manager who approves a screen without seeing the changed reference gives little protection against that failure. Ask the reviewer to predict the output for the same site and a different tenant before showing the recorded result. Now the review has a specific cognitive task.

### Close the gap between approval and execution

Imagine two workers that read APPROVED at the same time. Each writes CLAIMED. A final database query sees one row with the correct state, yet both workers may have dispatched the release. The state diagram describes the legal history of one instance. It gives no concurrency guarantee to the implementation.

Use a conditional claim on the reviewed revision. Exactly one claimant should observe a successful transition. Require an execution reference the downstream system can reconcile, and preserve uncertainty if a response disappears. A claim acquired before withdrawal needs an explicit race policy. North defines the accepted claim as the point after which cancellation becomes an operational response, with its own owner and record. A different business might need a second authorization immediately before effect.

Try a review involving a release target instead of new code. Keep b12 unchanged and replace the training desk with a customer desk. The build checks still refer to identical bytes. The risk decision has changed. This is why the approval subject includes a target as well as an artifact. Inspect the user interface too. Two confirmation screens that hide the target can defeat an otherwise careful backend policy.

## 62.3 Read the decision as a sequence of facts

![Independent approval of a release candidate](images/chapter-62/decision.png)

*Figure 62.1 · Independent approval of a release candidate.* [Editable Mermaid source](images/chapter-62/decision.mmd)

Read the arrows from `DRAFT`. An event in this diagram is a claim that something has been established. For example, the label `edit` stands for a specific observation. A spelling correction produces b13 after approval. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a directory of effective principals and a protected release service.

### Field note · Read the subject aloud

At the desk, ask two people to read the approval request independently. One says “Deploy b12.” The other says “Deploy b12 to the training desk for twenty minutes.” Their answers describe different grants of authority. Both can be accurate descriptions of what the interface showed if the target and duration were hidden in a collapsed panel.

For the rehearsal, print three cards. Give the first one the reviewed package and the wrong desk. Give the second one the reviewed desk and a rebuilt package. Give the third one the original pair. Shuffle them before handing them to the worker's operator. Only the third card matches the recorded decision.

Repeat with all three cards bearing the same friendly label, “Thursday release.” If the operator now needs to open an unrelated system to tell them apart, the approval screen has an information problem. Put the immutable package reference and resolved destination next to the action. Ask the person accepting responsibility to confirm the scope they can actually see.

### Predict the branch

Follow `submit countersign` to `APPROVED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. A spelling correction produces b13 after approval.
2. The business sponsor retracts approval before execution.

The first observation calls for `STALE`. Even a small correction can change the shipped bytes. Under the chosen whole-build policy, send the new identity back to review. The second calls for `CANCELLED`. Stop queued execution and recheck the authoritative decision immediately before committing an effect. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 62.4 A guided review of the decision table

### C01 · Ravi submits build b12 for the training desk

Freeze the build, deployment target and policy revision together. Reviewers should see enough evidence to reproduce that selection.

Give the first event its own acceptance check. Before `submit` the instance is at `DRAFT`. Afterwards it should be possible to show why it moved to `QUEUED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `withdraw`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The second account delegates back to Ravi

Resolve the chain to its effective principal before counting approvals. Multiple credentials do not necessarily establish independent judgment.

Read the example twice, once as the author and once as the release owner. The author can point to the line mapping `QUEUED` and `alias` to `CONFLICT`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `alias`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · Meera independently reviews b12 for the named desk

Check that the reviewer is eligible for this target and that the reviewed facts have remained stable.

Imagine a handover immediately before the last event. A colleague has recorded `QUEUED` and the intended next action. Should the incoming engineer supply `countersign`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `submit` and check the intermediate state. Then replay `submit countersign` in a fresh process and compare the result with `APPROVED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · A spelling correction produces b13 after approval

Even a small correction can change the shipped bytes. Under the chosen whole-build policy, send the new identity back to review.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `submit countersign edit edit`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · Ravi supplies the new diff and updated test results

Retain the previous decision as history. The new request must carry its own subject and cannot borrow the old signature.

Put a breakpoint immediately before the transition out of `STALE`. Change only the final input from `resubmit` to `submit`. The control reaches `QUEUED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `QUEUED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The business sponsor retracts approval before execution

Stop queued execution and recheck the authoritative decision immediately before committing an effect.

At this point in the exercise, introduce a second instance. Give the first one `submit countersign` and prepare the same prefix for a different subject. Deliver `withdraw` to the second instance only. The first must remain at `APPROVED` while the second reaches `CANCELLED`. The unequal results make accidental sharing easy to see.

### C07 · The deployment worker obtains the single execution claim

Perform claim and eligibility checks within one controlled transition. Two workers seeing the same approval must not both spend it.

Place this decision on a review card with the destination covered. The claim is that `claim` can be consumed at `APPROVED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `CLAIMED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The target reports the identity actually deployed

Compare the receipt with the claimed subject. An accepted queue message alone does not establish which build is running.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `RECORDED`. In particular, consider an administrator changing the target outside the pipeline. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `submit countersign claim`, the last established position is `CLAIMED`. An operator may suspect that `receipt` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 62.5 Java workshop · ApprovalChain

Open `code/chapter-62` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `DRAFT`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | submit | QUEUED | Ravi submits build b12 for the training desk |
| C02 | submit alias | CONFLICT | The second account delegates back to Ravi |
| C03 | submit countersign | APPROVED | Meera independently reviews b12 for the named desk |
| C04 | submit countersign edit | STALE | A spelling correction produces b13 after approval |
| C05 | submit countersign edit resubmit | QUEUED | Ravi supplies the new diff and updated test results |
| C06 | submit countersign withdraw | CANCELLED | The business sponsor retracts approval before execution |
| C07 | submit countersign claim | CLAIMED | The deployment worker obtains the single execution claim |
| C08 | submit countersign claim receipt | RECORDED | The target reports the identity actually deployed |
| C09 | alias | INVALID | No alias transition from DRAFT |
| C10 | submit countersign claim receipt withdraw | INVALID | No withdraw transition from RECORDED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-62/starter/ApprovalChain.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected STALE, saw APPROVED
FAIL C05 expected QUEUED, saw INVALID
PASS C06
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 2
```

Isolate C04. Before the last event the program should be at `APPROVED`. The test then supplies `edit` and expects `STALE`. The starter preserves `APPROVED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\ApprovalChain.java submit countersign edit
$LASTEXITCODE
java .\completed\ApprovalChain.java submit countersign edit
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for ApprovalChain. Explain the first point at which C04 diverges. Predict the effect of adding `claim` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** A spelling correction produces b13 after approval. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ApprovalChain.java`. Find the branch selected by `APPROVED/edit`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class ApprovalChain {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "DRAFT";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "DRAFT/submit" -> "QUEUED";
                case "QUEUED/alias" -> "CONFLICT";
                case "QUEUED/countersign" -> "APPROVED";
                case "APPROVED/edit" -> "STALE";
                case "STALE/resubmit" -> "QUEUED";
                case "APPROVED/withdraw" -> "CANCELLED";
                case "APPROVED/claim" -> "CLAIMED";
                case "CLAIMED/receipt" -> "RECORDED";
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

Append `claim` to C04. The correct history now ends at `INVALID`. The defective reader produces `CLAIMED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 72, failures = 0`. The extended suite exposes 5 discrepancies in the starter. The [test reader](../code/chapter-62/tests/Checks.java) and [extended suite](../code/chapter-62/tests/Explore.java) are complete Java programs in the project.

## 62.6 Transition coverage and its limits

The exercise has 8 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 8 times 9, or 72 combinations. There are 8 declared transitions. The remaining 64 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| DRAFT | the initial position | `submit` | 8 |
| QUEUED | `submit` | `alias`, `countersign` | 7 |
| CONFLICT | `submit alias` | None | 9 |
| APPROVED | `submit countersign` | `edit`, `withdraw`, `claim` | 6 |
| STALE | `submit countersign edit` | `resubmit` | 8 |
| CANCELLED | `submit countersign withdraw` | None | 9 |
| CLAIMED | `submit countersign claim` | `receipt` | 8 |
| RECORDED | `submit countersign claim receipt` | None | 9 |

Look at `RECORDED`. One way to get there is `submit countersign claim receipt`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `DRAFT`, `QUEUED`, `APPROVED`, `CLAIMED`, `RECORDED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-62/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the release owner to invent an independent case before consulting the [decision notes](../code/chapter-62/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `DRAFT` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · submit | `alias` | INVALID | CONFLICT |
| C03 | 1 · submit | `countersign` | INVALID | APPROVED |
| C04 | 1 · submit | `countersign edit` | INVALID | STALE |
| C05 | 1 · submit | `countersign edit resubmit` | INVALID | QUEUED |
| C06 | 1 · submit | `countersign withdraw` | INVALID | CANCELLED |
| C07 | 1 · submit | `countersign claim` | INVALID | CLAIMED |
| C08 | 1 · submit | `countersign claim receipt` | INVALID | RECORDED |
| C08 | 4 · receipt | `submit countersign claim` | CLAIMED | RECORDED |

Across the 21 single omissions from 7 histories, 14 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `receipt` at position 4 leaves `submit countersign claim`. The reader reports `CLAIMED` instead of `RECORDED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to ApprovalChain. To establish whether an operation really occurred, consult the authority that produced the event.

## 62.7 Review a decision under delegated authority

### Distinguish a witness from a decision maker

The release service can record the build digest, policy revision, deployment identity and execution time with admirable accuracy. It can observe that a reviewer clicked a button. Whether that reviewer had enough information to challenge the patch is a question about the design of the review itself.

For a small pilot, alternate two review presentations. One shows the generated summary alone. The other shows the summary, the relevant requirement, an actual failing witness and the proposed target. Use synthetic changes with known defects. Record which issues reviewers detect, the time required and what they say they relied on. Never stage a harmful defect in a live release to test attention.

### Deal with the emergency route

At 02:00 the usual reviewer is unavailable. The duty engineer asks the author to approve through a shared account. That would remove the independent decision without admitting that the policy changed. Either find another eligible reviewer or use an explicitly designed emergency procedure with limited scope, strong attribution, a short lifetime and mandatory follow-up.

Make the exception visible in reporting. If ordinary and exceptional approvals share the same green icon, later reviewers cannot tell which safeguards actually operated. Track how often emergency review is used, which systems generate the need and whether follow-up happens. Frequent use may indicate that staffing and policy have drifted apart.

Preserve the release evidence even after a rollback. A reversal can restore the old behavior and still leave a legitimate question about who authorized the intervening version. Separate the decision to deploy, the observation of deployment and the decision to reverse it. Each has its own subject and accountable person.

### Questions from the review table

**How many reviewers does a person with two accounts represent?** Under this policy there is one effective human. Resolve identities before aggregation, and hold the review if the mapping cannot be established reliably.

**What happens when approval and cancellation race?** Compare the committed positions of the cancellation and execution claim. Put the tie-breaking rule at the authority that can serialize both, and test both possible orders.

**Can a build be approved for two desks together?** Only when the review explicitly covers both targets and the reviewer holds the required authority. Adding a third desk later changes the subject.

**Which corrections need fresh approval?** The exercise uses a whole-build identity, so even a punctuation correction producing new bytes reopens review. A policy based on selected inputs would need a separately defended boundary.

## 62.8 Handover exercise · A queued release after approval withdrawal

The incoming team receives a short report of a queued release after approval withdrawal. It also receives the output of ApprovalChain, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the reviewed build in the training environment. Prevent a new deployment to a customer environment. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for a record of the effective reviewer and approved candidate. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is an automated job acting under the author's delegation. Also consider an administrator changing the target outside the pipeline. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a directory of effective principals and a protected release service. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `APPROVED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `submit countersign withdraw` | `submit countersign claim` |
| Distinguishing fact | The business sponsor retracts approval before execution | The deployment worker obtains the single execution claim |
| Result if established | CANCELLED | CLAIMED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `CANCELLED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Perform claim and eligibility checks within one controlled transition. Two workers seeing the same approval must not both spend it.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `withdraw` followed by `claim` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `submit countersign edit`. Expect `STALE`. Then start a fresh instance and supply `submit countersign withdraw`. Expect `CANCELLED`. Both paths arrive at `APPROVED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that operations pauses the candidate and retains the last approved build. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the release owner. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 62.9 BMAD workshop · Independent approval of a release candidate

Add an eligibility question to the story interview. Ask who can disagree with the author and what happens if the same person operates a second account. Keep the release target visible in the story example. Reuse the Chapter 32 clause checker for witness presence and have a human inspect the effective actors. The checker cannot infer that two account identifiers reach the same person. Test the interview with a documentation correction as a control for unnecessary escalation.

Use the [decision record](../code/chapter-62/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is an administrator changing the target outside the pipeline. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 62.10 The reviewer who leaves the team

Meera reviews b12 on Tuesday and transfers to another department on Wednesday. The rollout is scheduled for Thursday. Her decision was genuine when she made it. Whether it still permits a Thursday deployment depends on the organization's rules about continuing authority.

Two policies can be reasonable. One treats a completed review as a durable judgment about an immutable artifact. A later organizational move does not change what the reviewer inspected. The other requires the approving role to remain active until execution because the reviewer also accepts operational responsibility for the rollout. North chooses the second policy for this pilot. That choice creates a new integration requirement at claim time.

An acceptance example should specify the time of review, the time membership changes, the time of the claim and the expected outcome. If the directory cannot answer, hold the deployment and assign the decision to an eligible reviewer. Keep the earlier assessment available. Useful engineering analysis can remain valid after the associated authority ends.

There is a subtle cost to this choice. A release can become blocked by a directory outage even when every other check passed. The owner should know about that dependency, identify an approved recovery route and decide how long a pending release may wait before the test evidence itself needs refreshing.

Ask the next engineer to identify where the current lab detects a departmental transfer. It does not. An adapter would have to obtain a fresh eligibility decision and map the revoked authority to an appropriate hold or withdrawal before claim. This is the point of separating the evidence-producing service from the workflow interpreter. The former determines what is true now. The latter determines what a verified fact means for the proposed release.

[← Chapter 61](chapter-61.md) · [Contents](contents.md) · [Chapter 63 →](chapter-63.md)
