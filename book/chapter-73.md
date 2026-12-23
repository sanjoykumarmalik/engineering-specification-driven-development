# Chapter 73 · Measuring Framework Reliability and Making a Release Decision

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIV · Testing, Evaluation and Framework Reliability

[← Chapter 72](chapter-72.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-73/README.md) · [Chapter 74 →](chapter-74.md)

## 73.1 A pilot release with an explicit evidence budget

The dashboard reports ninety-nine successful reviews out of a hundred. The hundredth approved a reminder across tenants. Someone asks if the team can round up. Nobody wants to explain that calculation to the affected customer.

Separate hard safety conditions from performance objectives. North treats one confirmed cross-tenant disclosure as a reason to stop the pilot. For ordinary review availability the team specifies a population, an observation window and a tolerance for failed reviews. A silent observer cannot establish either claim simply by producing an empty error report.

**The design problem.** Decide what evidence would allow the pilot release manager to defend a decision about a bounded pilot with observable eligible reviews. Be ready to explain why the design rules out an average that cancels a disqualifying event. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 73.2 Turn a percentage into a release rule

North observes 1,200 eligible reviews during a pilot window. The local availability objective is at least 99.5 percent. At this population the maximum number of unsuccessful reviews is six. With five failures the observed success fraction is 1,195 divided by 1,200, approximately 99.58 percent. With seven failures the result is about 99.42 percent. Compare exact counts before rounding for the dashboard.

Now remove a collection agent responsible for a hundred reviews. If no one knows their outcomes, reporting the remaining fraction without explaining the missing population creates an attractive fiction. Reconcile eligible review identities against a separate intake source. Classify missing observations and hold the decision under North's coverage policy.

### Separate product refusals from service failure

A working review service can correctly refuse a defective change. Count that as a completed review if the objective concerns returning a timely and valid disposition. A timeout that prevents a release may be conservative, yet it still represents an unavailable review. State what the numerator counts. Otherwise a service that approves everything can appear healthier than one that detects defects.

The release team also needs a latency measure. A median can remain steady while a small desk waits an hour for results. Review the distribution by project size and service class. Define the start and stop of the timer, include waiting for retries when it affects the user and publish the number of observations supporting a high percentile.

### Make the stop rule operational

Name the person who can halt the rollout, the path for reporting a suspected incident and the fallback for a waiting team. Run a table exercise in which the availability target passes while an independent reviewer finds one cross-tenant disclosure. The release owner should stop expansion immediately. The reliability engineer can continue diagnosing the availability trend without confusing that work with authority to resume.

## 73.3 Read the decision as a sequence of facts

![A pilot release with an explicit evidence budget](images/chapter-73/decision.png)

*Figure 73.1 · A pilot release with an explicit evidence budget.* [Editable Mermaid source](images/chapter-73/decision.mmd)

Read the arrows from `START`. An event in this diagram is a claim that something has been established. For example, the label `breach` stands for a specific observation. A confirmed scope violation appears before the decision. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs independent observations with a known denominator.

### Field note · Count a logical review once

A service completes 98 reviews on the first attempt. Two more time out, retry and succeed. There are 100 logical requests and 102 attempts. A dashboard that divides successful attempts by all attempts reports approximately 98.04 percent. A dashboard counting eventual completion reports 100 percent.

Neither figure tells the desk whether its users received decisions on time. Suppose one retry completes inside the agreed deadline and the other finishes after it. For an objective defined as timely completion per logical request, the result is 99 out of 100. Use the first arrival to start the timer and the first valid final disposition to stop it. Restarting the timer at each retry would change the promise.

Put all three figures on the incident worksheet. The attempt rate helps explain infrastructure load. Eventual completion helps the team estimate outstanding work. Timely completion describes the service the desk experienced. Each belongs to a different decision. Name the denominator next to the number before asking a sponsor to act on it.

### Predict the branch

Follow `define sample` to `MEASURED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. Observed failures exceed the agreed availability allowance.
2. The observed review failures fit the local allowance.

The first observation calls for `HOLD`. Stop expansion and investigate recurring causes. Check whether the measurement window includes representative operating conditions. The second calls for `HEALTHY`. Verify the minimum exposure and independent safety checks. An acceptable availability result is only one condition for release. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 73.4 A guided review of the decision table

### C01 · The owner freezes the eligible population and observation period

Specify which retries belong to one logical review and how cancellations count. Decide the minimum evidence required before looking at the result.

Give the first event its own acceptance check. Before `define` the instance is at `START`. Afterwards it should be possible to show why it moved to `PLANNED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `exhausted`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The expected reporting channel has no reliable coverage

Investigate missing signals before interpreting a clean dashboard. A zero denominator cannot establish a perfect success rate.

Read the example twice, once as the author and once as the pilot release manager. The author can point to the line mapping `PLANNED` and `blind` to `HOLD`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `blind`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The collector reconciles observed reviews with the eligible population

Keep failure categories separate and retain the denominator. Confirm that a retry has not inflated the apparent throughput.

Imagine a handover immediately before the last event. A colleague has recorded `PLANNED` and the intended next action. Should the incoming engineer supply `sample`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `define` and check the intermediate state. Then replay `define sample` in a fresh process and compare the result with `MEASURED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · Observed failures exceed the agreed availability allowance

Stop expansion and investigate recurring causes. Check whether the measurement window includes representative operating conditions.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `define sample exhausted exhausted`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The observed review failures fit the local allowance

Verify the minimum exposure and independent safety checks. An acceptable availability result is only one condition for release.

Put a breakpoint immediately before the transition out of `MEASURED`. Change only the final input from `within` to `blind`. The control reaches `HEALTHY` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `HEALTHY` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · A confirmed scope violation appears before the decision

Apply the disqualifying rule immediately. Recalculate ordinary metrics for diagnosis without allowing them to override the incident.

At this point in the exercise, introduce a second instance. Give the first one `define sample within` and prepare the same prefix for a different subject. Deliver `breach` to the second instance only. The first must remain at `HEALTHY` while the second reaches `STOPPED`. The unequal results make accidental sharing easy to see.

### C07 · The incident is confirmed before availability has been assessed

Stop the trial even when the denominator is still being reconciled. Preserve the measurement work for later investigation.

Place this decision on a review card with the destination covered. The claim is that `breach` can be consumed at `MEASURED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `STOPPED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The safety review completes with sufficient coverage and no disqualifying event

Authorize only the named next cohort. Continue measuring after expansion and define who can withdraw the decision.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `PILOT`. In particular, consider a telemetry gap hiding the most consequential failures. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `define sample within`, the last established position is `HEALTHY`. An operator may suspect that `clear` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 73.5 Java workshop · ReleaseSignal

Open `code/chapter-73` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `START`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | define | PLANNED | The owner freezes the eligible population and observation period |
| C02 | define blind | HOLD | The expected reporting channel has no reliable coverage |
| C03 | define sample | MEASURED | The collector reconciles observed reviews with the eligible population |
| C04 | define sample exhausted | HOLD | Observed failures exceed the agreed availability allowance |
| C05 | define sample within | HEALTHY | The observed review failures fit the local allowance |
| C06 | define sample within breach | STOPPED | A confirmed scope violation appears before the decision |
| C07 | define sample breach | STOPPED | The incident is confirmed before availability has been assessed |
| C08 | define sample within clear | PILOT | The safety review completes with sufficient coverage and no disqualifying event |
| C09 | blind | INVALID | No blind transition from START |
| C10 | define sample within clear within | INVALID | No within transition from PILOT |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-73/starter/ReleaseSignal.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
FAIL C06 expected STOPPED, saw HEALTHY
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C06. Before the last event the program should be at `HEALTHY`. The test then supplies `breach` and expects `STOPPED`. The starter preserves `HEALTHY`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\ReleaseSignal.java define sample within breach
$LASTEXITCODE
java .\completed\ReleaseSignal.java define sample within breach
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for ReleaseSignal. Explain the first point at which C06 diverges. Predict the effect of adding `breach` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** A confirmed scope violation appears before the decision. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ReleaseSignal.java`. Find the branch selected by `HEALTHY/breach`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class ReleaseSignal {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "START";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "START/define" -> "PLANNED";
                case "PLANNED/blind" -> "HOLD";
                case "PLANNED/sample" -> "MEASURED";
                case "MEASURED/exhausted" -> "HOLD";
                case "MEASURED/within" -> "HEALTHY";
                case "HEALTHY/breach" -> "STOPPED";
                case "MEASURED/breach" -> "STOPPED";
                case "HEALTHY/clear" -> "PILOT";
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

Append `breach` to C06. The correct history now ends at `INVALID`. The defective reader produces `HEALTHY`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 56, failures = 0`. The extended suite exposes 3 discrepancies in the starter. The [test reader](../code/chapter-73/tests/Checks.java) and [extended suite](../code/chapter-73/tests/Explore.java) are complete Java programs in the project.

## 73.6 Transition coverage and its limits

The exercise has 7 reachable positions and 7 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 7 times 8, or 56 combinations. There are 8 declared transitions. The remaining 48 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| START | the initial position | `define` | 7 |
| PLANNED | `define` | `blind`, `sample` | 6 |
| HOLD | `define blind` | None | 8 |
| MEASURED | `define sample` | `exhausted`, `within`, `breach` | 5 |
| HEALTHY | `define sample within` | `breach`, `clear` | 6 |
| STOPPED | `define sample within breach` | None | 8 |
| PILOT | `define sample within clear` | None | 8 |

Look at `STOPPED`. One way to get there is `define sample within breach`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `START`, `PLANNED`, `MEASURED`, `HEALTHY`, `STOPPED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-73/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the pilot release manager to invent an independent case before consulting the [decision notes](../code/chapter-73/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `START` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · define | `blind` | INVALID | HOLD |
| C03 | 1 · define | `sample` | INVALID | MEASURED |
| C04 | 1 · define | `sample exhausted` | INVALID | HOLD |
| C05 | 1 · define | `sample within` | INVALID | HEALTHY |
| C06 | 1 · define | `sample within breach` | INVALID | STOPPED |
| C07 | 1 · define | `sample breach` | INVALID | STOPPED |
| C08 | 1 · define | `sample within clear` | INVALID | PILOT |
| C06 | 3 · within | `define sample breach` | STOPPED | STOPPED |
| C08 | 4 · clear | `define sample within` | HEALTHY | PILOT |

Across the 21 single omissions from 7 histories, 13 produced INVALID, 7 reached another recognized position and 1 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

Consider C06. The shorter input `define sample breach` still reaches `STOPPED`. An observer who retained only the final position could not tell whether `within` occurred at position 3. Check the underlying event record before inferring a complete history from that answer. The experiment concerns the words delivered to ReleaseSignal. To establish whether an operation really occurred, consult the authority that produced the event.

## 73.7 Run a release meeting with incomplete data

### Compare two views of the same data

One desk submits nine hundred routine changes and sees no unavailable decisions. Another submits one hundred complex changes and sees five unavailable decisions. The aggregate success rate is 99.5 percent. The smaller desk sees only 95 percent success. A single aggregate can satisfy the training threshold while hiding a serious local operating problem.

Ask whether the objective is defined globally, by desk or by risk class. It may be appropriate to enforce an overall objective and a minimum standard for each high-risk group. Establish minimum populations and reporting intervals so a small group with almost no exposure is not accidentally treated as proven.

### Design the follow-up action

A missed objective should produce a specific investigation. Separate resource exhaustion, tool outages, slow human decisions and invalid inputs. Determine which failures belong inside the objective and which deserve a related product metric. A policy that repeatedly forces users to resubmit an otherwise reasonable request may damage the workflow even if every refusal is timely.

Write one statement of the decision for operations and another for the pilot sponsor. Operations needs the failing group and immediate recovery path. The sponsor needs the scope of the hold, the conditions for resuming and the evidence that would change the decision. Both should refer to the same measurement window.

### Questions from the review table

**Does a correctly rejected change count as an available review?** Yes under this exercise's service objective, provided a valid decision arrives within the agreed time. Measure correctness independently.

**When does an empty window count as success?** It provides no observed evidence about the service's performance. Record an empty population separately from a window containing only successful reviews.

**What if the threshold changes during a pilot?** Preserve the original decision rule and show the alternative calculation separately. Establish a new evaluation period if the changed rule materially affects the decision.

**Who decides whether to resume after a breach?** The assigned authority reviews containment, remediation and independently reproduced evidence. A later healthy average cannot cancel the original stop condition.

## 73.8 Handover exercise · A serious incident inside an otherwise healthy window

The incoming team receives a short report of a serious incident inside an otherwise healthy window. It also receives the output of ReleaseSignal, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve access to the previous verified review path. Prevent expansion into another pilot cohort. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the eligible population and independent incident report. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a monitoring outage affecting one project class. Also consider a telemetry gap hiding the most consequential failures. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on independent observations with a known denominator. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `HEALTHY` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `define sample within breach` | `define sample within clear` |
| Distinguishing fact | A confirmed scope violation appears before the decision | The safety review completes with sufficient coverage and no disqualifying event |
| Result if established | STOPPED | PILOT |

With only the shared prefix, neither final event has been established. The reviewer may prefer `STOPPED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Authorize only the named next cohort. Continue measuring after expansion and define who can withdraw the decision.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `breach` followed by `clear` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `define sample within breach`. Expect `STOPPED`. Then start a fresh instance and supply `define sample within clear`. Expect `PILOT`. Both paths arrive at `HEALTHY` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the team pauses expansion and restores the last verified review path. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the pilot release manager. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 73.9 GSD workshop · A pilot release with an explicit evidence budget

Attach a release review to the milestone and use distinct fields for population coverage, availability and disqualifying incidents. Seed the review with a high aggregate success rate and a confirmed scope violation. The correct recommendation is a stop. Keep a second control where a legitimate product refusal arrives within the service objective. This checks that the report does not count every denied change as downtime.

Use the [decision record](../code/chapter-73/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a telemetry gap hiding the most consequential failures. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 73.10 Choose the next cohort deliberately

A pilot with sufficient volume can still leave the most important conditions unexplored. Suppose every observed change used the default project profile, one language and a single reviewer. The next desk has a custom profile, two approval paths and an integration with a slower issue tracker. The earlier result is useful evidence about the common components. It is weak evidence about those differences.

Before expanding, list the new dependencies and select one observation for each. Generate a feature under the custom profile. Exercise the alternate approval route with a deliberately stale decision. Simulate a slow tracker and check whether the review status remains intelligible. Keep the previous cohort available for comparison when diagnosing unexpected behavior.

Decide when the measurement window begins. Installation failures may be excluded from a steady-state service objective while still belonging in the cost of adoption. Record them as a separate category. Excluding the difficult first week without saying so gives the sponsor an incomplete picture of the next team's likely experience.

Finally define the smallest decision the evidence can support. The result might justify a supervised second desk during staffed hours. It may leave unattended use, overnight recovery and larger workloads open. Publish the scope in the same place as the result so that a later reader cannot mistake pilot success for unrestricted readiness.

The next part begins building the internal framework that must carry these decisions. Keep the measurement rules outside the component being evaluated wherever independence matters. A host can report what it saw. The organization still needs an independent way to establish which reviews should have appeared and which outcomes were unacceptable.

[← Chapter 72](chapter-72.md) · [Contents](contents.md) · [Chapter 74 →](chapter-74.md)
