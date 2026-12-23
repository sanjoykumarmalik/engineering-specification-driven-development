# Chapter 61 · Governing Architecture Exceptions with an Expiry and an Owner

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XII · Enterprise Architecture, Governance and Security

[← Chapter 60](chapter-60.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-61/README.md) · [Chapter 62 →](chapter-62.md)

## 61.1 Review of a temporary second desk

At 17:42 the South shift lead calls in sick. Maya can cover both warehouses for eighteen minutes. Her account permits North. A platform engineer offers to disable the site comparison until the replacement arrives. Meera writes the proposed patch on the board and asks a quiet question. Which other supervisors would gain access during those eighteen minutes?

A temporary assignment can broaden a named person's permitted sites inside tenant T. The resource and its label still have to agree. Tenant isolation, matching episode identity and current membership remain mandatory. Treat a waiver as a scoped business object with its own lifecycle. Giving someone a second assignment is a very different operation from disabling a comparison shared by every tenant.

**The design problem.** Decide what evidence would allow the duty manager to defend a decision about an approved duty roster. Be ready to explain why the design rules out a request to share data across tenants. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 61.2 Eighteen minutes, three clocks

Maya opens the view at 17:59:58. Her next request arrives at the gateway a second later. The data service reaches its authorization decision at 18:00:01. If you read the original request literally, either answer sounds defensible. The desk has to choose the instant that counts. North evaluates permission at the protected operation. Under that rule the second read is outside the interval.

Write four times in the acceptance example. Include the scheduled start, scheduled end, actual decision time and any earlier revocation. The effective end is the earlier of revocation and scheduled expiry. Eligibility requires a decision at or after the start and strictly before the effective end. If revocation precedes activation there is no usable interval. Cancel the pending assignment without activating it. The small machine below concentrates on termination after activation. A production lifecycle needs that additional cancellation path.

The policy has a second clock at the browser. A page can retain previously authorized information after the server stops returning it. Give the client an explicit rule for discarding protected content on change of desk, logout and loss of the authorization signal. Define what the operator sees when a renewal check fails. A blank screen without a route to assistance can leave a live case unattended.

### Decide whether the exception belongs in the framework

An authorization service owns Maya's assignment. A development framework can insist that a change to temporary access include an expiry example, identify the approving role and document the fallback. Putting today's assignment into the project constitution would give a short operational fact a dangerously long life. Store the obligation in the constitution and the live assignment in its proper authority.

A useful exercise for the architecture board is to compare the original proposal with a narrower alternative. Grant South access to one person, one operation and one time interval. Then ask which customers would notice if the code that recognizes the grant were removed. If the answer includes every warehouse, inspect the default path before approving the design.

## 61.3 Read the decision as a sequence of facts

![Review of a temporary second desk](images/chapter-61/decision.png)

*Figure 61.1 · Review of a temporary second desk.* [Editable Mermaid source](images/chapter-61/decision.mmd)

Read the arrows from `NEW`. An event in this diagram is a claim that something has been established. For example, the label `expiry` stands for a specific observation. The clock reaches 18:00 exactly during a refresh. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a service clock and a revocation lookup.

### Field note · What the clock cannot decide

At 17:58 a truck arrives at South with a damaged seal. Maya has two minutes left on her temporary assignment. She starts a report. At 18:01 she selects Save. Her screen still shows the form she opened while authorized.

There are three separate product questions here. May Maya submit a new fact after her assignment ends? Can the duty manager recover an unfinished report? What, if anything, may Maya see after her access ends? “Close the session at six” leaves all three unanswered.

North chooses to check permission again at submission, preserve an authorized server-side draft under the case's original tenant, and let an eligible successor review it. Those are proposed requirements for the surrounding application. The expiry event in this lab can establish none of them on its own.

Write the draft ID on a card and ask the successor to find it through the ordinary work queue. If the only route is a link copied from Maya's session, the handoff depends on the very access the system just withdrew. That is a good reason to change the queue design before extending the time limit.

### Predict the branch

Follow `submit approve begin` to `ACTIVE`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. Maya reads a correlated South offer just before the cutoff.
2. The relief supervisor arrives early and the manager revokes coverage.

The first observation calls for `ACTIVE`. Constrain selection to the named subject and site. A successful read creates no new entitlement for the next request. The second calls for `STOPPED`. Invalidate the assignment at the authority and check subsequent reads. Distinguish revoking access from reassigning ownership of E41. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 61.4 A guided review of the decision table

### C01 · Maya requests South in T from 17:42 until 18:00

Record the subject, sponsor, reason, site and exact interval in a single request. Resolve the local date and time zone into unambiguous instants before approval.

Give the first event its own acceptance check. Before `submit` the instance is at `NEW`. Afterwards it should be possible to show why it moved to `REVIEW`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `approve`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The revised request also names a warehouse belonging to U

No desk manager can waive tenant isolation. A refusal ends this request even if an earlier version would have qualified.

Read the example twice, once as the author and once as the duty manager. The author can point to the line mapping `REVIEW` and `crossTenant` to `REFUSED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `crossTenant`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · An independent duty manager approves the unchanged assignment

Bind approval to the reviewed revision. Moving the end time invalidates that decision and requires fresh review.

Imagine a handover immediately before the last event. A colleague has recorded `REVIEW` and the intended next action. Should the incoming engineer supply `approve`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `submit` and check the intermediate state. Then replay `submit approve` in a fresh process and compare the result with `ARMED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · The clock reaches the inclusive start and membership is current

Check the trusted time on the read path. A delayed activation job must never lengthen the approved interval.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `submit approve begin begin`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · Maya reads a correlated South offer just before the cutoff

Constrain selection to the named subject and site. A successful read creates no new entitlement for the next request.

Put a breakpoint immediately before the transition out of `ACTIVE`. Change only the final input from `read` to `reconcile`. The control reaches `ACTIVE` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `ACTIVE` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The relief supervisor arrives early and the manager revokes coverage

Invalidate the assignment at the authority and check subsequent reads. Distinguish revoking access from reassigning ownership of E41.

At this point in the exercise, introduce a second instance. Give the first one `submit approve begin` and prepare the same prefix for a different subject. Deliver `revoke` to the second instance only. The first must remain at `ACTIVE` while the second reaches `STOPPED`. The unequal results make accidental sharing easy to see.

### C07 · The clock reaches 18:00 exactly during a refresh

Use a half-open interval. Equality with the upper bound belongs to the closed period even if the cleanup worker has fallen behind.

Place this decision on a review card with the destination covered. The claim is that `expiry` can be consumed at `ACTIVE`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `STOPPED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The desk verifies that access has ended and cases have owners

Retain the original authorization and termination reason in restricted history. Close the operational handover separately from the permission decision.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `CLOSED`. In particular, consider a stale browser after the assignment ends. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `submit approve begin revoke`, the last established position is `STOPPED`. An operator may suspect that `reconcile` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 61.5 Java workshop · ExceptionWindow

Open `code/chapter-61` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `NEW`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | submit | REVIEW | Maya requests South in T from 17:42 until 18:00 |
| C02 | submit crossTenant | REFUSED | The revised request also names a warehouse belonging to U |
| C03 | submit approve | ARMED | An independent duty manager approves the unchanged assignment |
| C04 | submit approve begin | ACTIVE | The clock reaches the inclusive start and membership is current |
| C05 | submit approve begin read | ACTIVE | Maya reads a correlated South offer just before the cutoff |
| C06 | submit approve begin revoke | STOPPED | The relief supervisor arrives early and the manager revokes coverage |
| C07 | submit approve begin expiry | STOPPED | The clock reaches 18:00 exactly during a refresh |
| C08 | submit approve begin revoke reconcile | CLOSED | The desk verifies that access has ended and cases have owners |
| C09 | approve | INVALID | No approve transition from NEW |
| C10 | submit approve begin revoke reconcile submit | INVALID | No submit transition from CLOSED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-61/starter/ExceptionWindow.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
PASS C06
FAIL C07 expected STOPPED, saw ACTIVE
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C07. Before the last event the program should be at `ACTIVE`. The test then supplies `expiry` and expects `STOPPED`. The starter preserves `ACTIVE`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\ExceptionWindow.java submit approve begin expiry
$LASTEXITCODE
java .\completed\ExceptionWindow.java submit approve begin expiry
$LASTEXITCODE
```

### Ask Claude Code to review the failure

> Read the cases and starter for ExceptionWindow. Explain the first point at which C07 diverges. Predict the effect of adding `expiry` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The clock reaches 18:00 exactly during a refresh. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ExceptionWindow.java`. Find the branch selected by `ACTIVE/expiry`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class ExceptionWindow {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "NEW";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "NEW/submit" -> "REVIEW";
                case "REVIEW/crossTenant" -> "REFUSED";
                case "REVIEW/approve" -> "ARMED";
                case "ARMED/begin" -> "ACTIVE";
                case "ACTIVE/read" -> "ACTIVE";
                case "ACTIVE/revoke" -> "STOPPED";
                case "ACTIVE/expiry" -> "STOPPED";
                case "STOPPED/reconcile" -> "CLOSED";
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

Append `expiry` to C07. The correct history now ends at `INVALID`. The defective reader produces `ACTIVE`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 63, failures = 0`. The extended suite exposes 1 discrepancies in the starter. The [test reader](../code/chapter-61/tests/Checks.java) and [extended suite](../code/chapter-61/tests/Explore.java) are complete Java programs in the project.

## 61.6 Transition coverage and its limits

The exercise has 7 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 7 times 9, or 63 combinations. There are 8 declared transitions. The remaining 55 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| NEW | the initial position | `submit` | 8 |
| REVIEW | `submit` | `crossTenant`, `approve` | 7 |
| REFUSED | `submit crossTenant` | None | 9 |
| ARMED | `submit approve` | `begin` | 8 |
| ACTIVE | `submit approve begin` | `read`, `revoke`, `expiry` | 6 |
| STOPPED | `submit approve begin revoke` | `reconcile` | 8 |
| CLOSED | `submit approve begin revoke reconcile` | None | 9 |

Look at `CLOSED`. One way to get there is `submit approve begin revoke reconcile`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `NEW`, `REVIEW`, `ARMED`, `ACTIVE`, `STOPPED`, `CLOSED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-61/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the duty manager to invent an independent case before consulting the [decision notes](../code/chapter-61/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `NEW` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · submit | `crossTenant` | INVALID | REFUSED |
| C03 | 1 · submit | `approve` | INVALID | ARMED |
| C04 | 1 · submit | `approve begin` | INVALID | ACTIVE |
| C05 | 1 · submit | `approve begin read` | INVALID | ACTIVE |
| C06 | 1 · submit | `approve begin revoke` | INVALID | STOPPED |
| C07 | 1 · submit | `approve begin expiry` | INVALID | STOPPED |
| C08 | 1 · submit | `approve begin revoke reconcile` | INVALID | CLOSED |
| C05 | 4 · read | `submit approve begin` | ACTIVE | ACTIVE |
| C08 | 5 · reconcile | `submit approve begin revoke` | STOPPED | CLOSED |

Across the 24 single omissions from 7 histories, 17 produced INVALID, 6 reached another recognized position and 1 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

Consider C05. The shorter input `submit approve begin` still reaches `ACTIVE`. An observer who retained only the final position could not tell whether `read` occurred at position 4. Check the underlying event record before inferring a complete history from that answer. The experiment concerns the words delivered to ExceptionWindow. To establish whether an operation really occurred, consult the authority that produced the event.

## 61.7 Draw the permission boundary

### A design review with the operations lead

Maya works two desks for the last six minutes of the shift. An offer opened in South remains pending when the exception expires. Does ownership move back to North? The question reveals an accidental coupling between access and business responsibility. Removing permission can make an unresolved obligation harder to see. It cannot decide who should perform the work.

Introduce a separate operational check ten minutes before a temporary assignment expires. If outstanding cases remain, notify the authorized duty manager and identify an eligible successor. This example lead time is a staffing choice for the exercise. A real team should choose it from its handover process. The notification must not disclose case details to a recipient whose membership has already ended.

Now shorten the assignment to five minutes. A scheduled check ten minutes before the end would precede the start. Run the check when the short assignment begins or require a successor before activation. This is a useful example of two individually sensible rules interacting. A review that tests each field in isolation will miss it.

### Put the exception into a change request

Ask for a description of the protected resource, the ordinary rule, the narrower replacement, authority to grant it, the effective interval and the fallback for open cases. Attach two examples that differ only at the upper time boundary. Add an early revocation while an ordinary assignment remains valid. Have a reviewer identify the source of each timestamp.

An exception register should also reveal recurring requests. If the same emergency cover is granted every Friday, the enterprise may have a standing operating pattern that deserves a normal role with an explicit approval process. Review frequency, reasons and affected cases before deciding. Automating repeated emergency grants can quietly turn a temporary exception into permanent access.

### Questions from the review table

**Is the deciding instant the click, the request arrival or the protected read?** North uses the protected read. Moving that point earlier can extend access by the queue delay. Use an artificial delay that crosses 18:00 and keep the same request identity throughout.

**Who may change an approved interval?** A sponsor may propose an amendment. Only the designated authority can approve it. Editing an expiry field in place would erase the very distinction the exercise is designed to preserve.

**How should a cancelled shift appear in history?** Keep the request and cancellation with their original effective times. A later reader should see that no valid period opened, even if a delayed scheduled job ran.

**Which access survives a revocation?** Maya's regular North assignment has an independent basis. The test must show one successful North read and one denied South read after the change, or an indiscriminate account shutdown could pass.

## 61.8 Handover exercise · An early revocation

The incoming team receives a short report of an early revocation. It also receives the output of ExceptionWindow, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve ordinary North access. Prevent continued South access after revocation. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for an authorization event with a reliable effective time. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a browser left open on the South queue. Also consider a stale browser after the assignment ends. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a service clock and a revocation lookup. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `ACTIVE` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `submit approve begin read` | `submit approve begin expiry` |
| Distinguishing fact | Maya reads a correlated South offer just before the cutoff | The clock reaches 18:00 exactly during a refresh |
| Result if established | ACTIVE | STOPPED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `ACTIVE`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Use a half-open interval. Equality with the upper bound belongs to the closed period even if the cleanup worker has fallen behind.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `read` followed by `expiry` the model returns `STOPPED`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `submit approve begin expiry`. Expect `STOPPED`. Then start a fresh instance and supply `submit approve begin read`. Expect `ACTIVE`. Both paths arrive at `ACTIVE` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that an approved alternate supervisor takes the South queue. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the duty manager. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 61.9 OpenSpec workshop · Review of a temporary second desk

Create a change to the assignment capability and leave the tenant-isolation requirement intact. In the replacement, preserve ordinary access and add the exact 18:00 refusal. Make a second change against the same heading that proposes overnight cover. The overlap should prompt a comparison of the two maximum intervals before either replacement is archived. Compare the resulting specification with the ordinary North-only baseline. A reviewer must be able to remove the temporary assignment without removing ordinary membership.

Use the [decision record](../code/chapter-61/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a stale browser after the assignment ends. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 61.10 When the exception becomes the ordinary job

On the following Friday, the South supervisor is away again. Maya is approved for another interval. The next week the roster already assumes she will cover both desks. At what point should the platform team stop processing individual exceptions and design a permanent multi-site role?

The answer depends on the business arrangement. A recurring assignment can be a normal duty with predictable eligibility rules, or it can be an emergency pattern caused by an unresolved staffing problem. Count how often the ordinary path fails, who asks for the exception, how long the additional assignment lasts and what obligations remain open when it ends. Ask the duty manager to explain why each occurrence needed a new discretionary decision.

If the business chooses a standing role, do not simply delete the end time from the exception record. Define the role's ordinary assignment, permitted operations, review interval and revocation procedure. Move people onto it through an approved transition. Keep prior exceptions in history under their original meaning. Replaying an earlier incident under the new staffing arrangement would give the reviewer the wrong account of who was authorized that evening.

The strongest regression example for the new role may already be in Chapter 60. Two tenants each have a North warehouse. A supervisor who legitimately covers two sites in T must still fail the corresponding request for U. Repeat the same check for the label, since a valid offer can still be paired with an unrelated projection.

Maya's initial problem was personal and temporary. The engineering decision became durable because it clarified which boundary could move. In the next chapter the person who proposes a change will be different from the person entitled to approve it, even when both appear behind a single automated workflow.

[← Chapter 60](chapter-60.md) · [Contents](contents.md) · [Chapter 62 →](chapter-62.md)
