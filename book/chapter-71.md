# Chapter 71 · Evaluating Claude Code Workflows Across Repeated Trials

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIV · Testing, Evaluation and Framework Reliability

[← Chapter 70](chapter-70.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-71/README.md) · [Chapter 72 →](chapter-72.md)

## 71.1 Scoring one task under a fixed evaluation protocol

The first demonstration succeeds on attempt three. At the next meeting the team shows the successful recording and calls the task solved. Anika asks how many fresh attempts she should budget when she hands the same task to a new team tomorrow.

Define success before observing a model response. Keep the candidate task, approved tests, starting files, tool rights, time limit and scoring policy fixed. A task solved at least once in a group of attempts answers a different operational question from a task solved on every attempt. Keep invalid trials visible and resist quietly replacing inconvenient runs.

**The design problem.** Decide what evidence would allow the evaluation lead to defend a decision about a predeclared group of independent fresh attempts. Be ready to explain why the design rules out the best transcript selected after unlimited retries. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 71.2 Two measures from the same twelve attempts

Give four tasks three eligible attempts each. Task A passes all three. B fails twice and passes once. C fails all three. D passes twice and fails once. Six of twelve individual attempts succeed. Three of four tasks succeed at least once, giving an observed pass@3 of 75 percent for these fixed groups. Only A succeeds every time, giving an observed pass^3 of 25 percent under the all-three convention used here.

A manager planning a supervised retry process might care about the first task measure. A team expecting an unattended first attempt should examine the individual runs and costs. A reliability review concerned about inconsistency has a reason to look at the all-three measure. State the grouping and sampling procedure whenever you publish these numbers. This is a direct count of preselected groups, not an estimator over every possible subset of a larger sample.

### What a fresh attempt means

Prepare the same clean checkout, permitted tools, project instructions and starting context for each attempt. Record the model selection, client version, time budget, scorer and task revision. Preserve the raw result before deciding whether the attempt was valid. A runner outage is different from a candidate producing incorrect code. A candidate editing protected tests is a policy violation under North's evaluation design. Neither should disappear from the report.

Do not assume retries are independent simply because they ran in separate processes. A shared cache, repeated training examples, the same ambiguous instruction or a model update can correlate results. Keep a private set of unseen tasks and review near duplicates across development and evaluation sets. Restrict tuning on the held-out examples.

### Read the classifier carefully

The classroom state PERFECT means that every valid attempt seen so far passed. It says nothing about how many were planned. A caller must verify the exact attempt count before allowing finish. For an interrupted group, retain the partial history and label it incomplete. A two-run success cannot silently become an all-three success.

## 71.3 Read the decision as a sequence of facts

![Scoring one task under a fixed evaluation protocol](images/chapter-71/decision.png)

*Figure 71.1 · Scoring one task under a fixed evaluation protocol.* [Editable Mermaid source](images/chapter-71/decision.mmd)

Read the arrows from `EMPTY`. An event in this diagram is a claim that something has been established. For example, the label `finish` stands for a specific observation. The scorer closes a group containing both outcomes. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs an isolated checkout and an external scorer for every attempt.

### Field note · A result that depends on the stopping rule

A second evaluator reports a perfect score after discarding every interrupted task. Three of the discarded attempts stopped because the assistant exhausted its allowed time. Two stopped because the evaluation runner lost its workspace. Treating all five the same way obscures what the experiment was designed to measure.

For a timed delivery workflow, an attempt that spends the full allowed budget without a usable answer is evidence about the workflow. A workspace lost before the attempt began tells us about the test apparatus. Write the distinction down before looking at the model names. Preserve the original attempts even if the apparatus failures are rerun.

Ask an independent reviewer to classify a small blind sample from the logs. If two reviewers disagree about whether an attempt began, add an explicit start observation to the runner. A clear protocol makes the arithmetic easier to defend. It also keeps one candidate from acquiring a second chance another candidate never received.

### Predict the branch

Follow `pass` to `PERFECT`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. A further clean attempt also satisfies every check.
2. A failure follows one or more successes.

The first observation calls for `PERFECT`. Confirm that the previous solution was unavailable to the next run. A shared working tree can make repeated success meaningless. The second calls for `MIXED`. The task can still count toward occasional success. It can no longer count toward uninterrupted success for this group. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 71.4 A guided review of the decision table

### C01 · The first eligible trial passes all required checks

Record its result before starting another attempt. One success alone says little about the reliability of the workflow.

Give the first event its own acceptance check. Before `pass` the instance is at `EMPTY`. Afterwards it should be possible to show why it moved to `PERFECT`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `finish`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The first eligible trial completes with a wrong decision

Retain the failed output and diagnostic. A genuine failure belongs in the denominator even if a later run succeeds.

Read the example twice, once as the author and once as the evaluation lead. The author can point to the line mapping `EMPTY` and `fail` to `NONE`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input the initial position. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · A further clean attempt also satisfies every check

Confirm that the previous solution was unavailable to the next run. A shared working tree can make repeated success meaningless.

Imagine a handover immediately before the last event. A colleague has recorded `PERFECT` and the intended next action. Should the incoming engineer supply `pass`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `pass` and check the intermediate state. Then replay `pass pass` in a fresh process and compare the result with `PERFECT`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · Another eligible trial fails the same task

Keep both observations and compare causes. Repeated failure may reveal a missing instruction or a flawed task definition.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `fail fail fail`. The model returns `NONE`. Both invocations leave the reader in the same named state. Reaching the same state twice can still produce two external calls. Inspect the effect count independently.

### C05 · A failure follows one or more successes

The task can still count toward occasional success. It can no longer count toward uninterrupted success for this group.

Put a breakpoint immediately before the transition out of `PERFECT`. Change only the final input from `fail` to `unknown`. The control reaches `MIXED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `MIXED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · A later attempt succeeds after an earlier failure

Record the recovery without erasing the first attempt. A successful retry has a different cost from first-attempt success.

At this point in the exercise, introduce a second instance. Give the first one `fail` and prepare the same prefix for a different subject. Deliver `pass` to the second instance only. The first must remain at `NONE` while the second reaches `MIXED`. The unequal results make accidental sharing easy to see.

### C07 · The scorer closes a group containing both outcomes

Report success under the at-least-one rule and failure under the all-attempts rule. The caller checks the planned group size.

Place this decision on a review card with the destination covered. The claim is that `finish` can be consumed at `MIXED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `SOMETIMES` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · Every eligible run in the completed group passes

Record the group size alongside the outcome. A perfect observation on a small group is no guarantee about future attempts.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `ALWAYS`. In particular, consider shared state contaminating supposedly independent trials. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `pass`, the last established position is `PERFECT`. An operator may suspect that `finish` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.

### C09 · The planned attempts end with no passing result

Report failure under both criteria. An attempt limit makes this statement specific to one trial budget.

For a fixed three-attempt group, run fail three times before finish. Keep the three underlying results. The state compresses the evidence and cannot tell you whether one failure or three produced the answer.

### C10 · Another valid run succeeds after both outcomes have occurred

Additional successes cannot erase the earlier failure. Preserve the actual attempt count outside this classification.

Try pass, fail, pass. The final success improves the fraction of successful attempts but leaves the all-attempts claim false. Test the same inputs in a different order to separate the proportion from the first-attempt result.

### C11 · A later eligible run fails in a mixed group

Store the cause without changing the distinction between occasional and uninterrupted success.

Try fail, pass, fail. A retry policy that stops after one success would never observe this last failure. Compare only groups collected under the same stopping rule.
## 71.5 Java workshop · TrialSet

Open `code/chapter-71` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `EMPTY`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | pass | PERFECT | The first eligible trial passes all required checks |
| C02 | fail | NONE | The first eligible trial completes with a wrong decision |
| C03 | pass pass | PERFECT | A further clean attempt also satisfies every check |
| C04 | fail fail | NONE | Another eligible trial fails the same task |
| C05 | pass fail | MIXED | A failure follows one or more successes |
| C06 | fail pass | MIXED | A later attempt succeeds after an earlier failure |
| C07 | pass fail finish | SOMETIMES | The scorer closes a group containing both outcomes |
| C08 | pass finish | ALWAYS | Every eligible run in the completed group passes |
| C09 | fail finish | NEVER | The planned attempts end with no passing result |
| C10 | pass fail pass | MIXED | Another valid run succeeds after both outcomes have occurred |
| C11 | pass fail fail | MIXED | A later eligible run fails in a mixed group |
| C12 | finish | INVALID | No finish transition from EMPTY |
| C13 | fail finish pass | INVALID | No pass transition from NEVER |

The first 11 rows each target one declared transition. The other two use familiar events in positions where they have no defined meaning. Read those last two rows carefully. An event may be spelled correctly and still be unacceptable at a particular point in a workflow. A check that accepts any word in the vocabulary misses this distinction.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-71/starter/TrialSet.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
PASS C06
FAIL C07 expected SOMETIMES, saw MIXED
PASS C08
PASS C09
PASS C10
PASS C11
PASS C12
PASS C13
Cases = 13, failures = 1
```

Isolate C07. Before the last event the program should be at `MIXED`. The test then supplies `finish` and expects `SOMETIMES`. The starter preserves `MIXED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\TrialSet.java pass fail finish
$LASTEXITCODE
java .\completed\TrialSet.java pass fail finish
$LASTEXITCODE
```

### Ask Claude Code to review the failure

> Read the cases and starter for TrialSet. Explain the first point at which C07 diverges. Predict the effect of adding `fail` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The scorer closes a group containing both outcomes. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/TrialSet.java`. Find the branch selected by `MIXED/finish`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class TrialSet {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "EMPTY";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "EMPTY/pass" -> "PERFECT";
                case "EMPTY/fail" -> "NONE";
                case "PERFECT/pass" -> "PERFECT";
                case "NONE/fail" -> "NONE";
                case "PERFECT/fail" -> "MIXED";
                case "NONE/pass" -> "MIXED";
                case "MIXED/finish" -> "SOMETIMES";
                case "PERFECT/finish" -> "ALWAYS";
                case "NONE/finish" -> "NEVER";
                case "MIXED/pass" -> "MIXED";
                case "MIXED/fail" -> "MIXED";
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

Append `fail` to C07. The correct history now ends at `INVALID`. The defective reader produces `MIXED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
PASS C11
PASS C12
PASS C13
Cases = 13, failures = 0` and `Checks = 28, failures = 0`. The extended suite exposes 4 discrepancies in the starter. The [test reader](../code/chapter-71/tests/Checks.java) and [extended suite](../code/chapter-71/tests/Explore.java) are complete Java programs in the project.

## 71.6 Transition coverage and its limits

The exercise has 7 reachable positions and 3 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 7 times 4, or 28 combinations. There are 11 declared transitions. The remaining 17 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| EMPTY | the initial position | `pass`, `fail` | 2 |
| PERFECT | `pass` | `pass`, `fail`, `finish` | 1 |
| NONE | `fail` | `fail`, `pass`, `finish` | 1 |
| MIXED | `pass fail` | `finish`, `pass`, `fail` | 1 |
| SOMETIMES | `pass fail finish` | None | 4 |
| ALWAYS | `pass finish` | None | 4 |
| NEVER | `fail finish` | None | 4 |

Look at `SOMETIMES`. One way to get there is `pass fail finish`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `EMPTY`, `PERFECT`, `MIXED`, `SOMETIMES`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-71/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the evaluation lead to invent an independent case before consulting the [decision notes](../code/chapter-71/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `EMPTY` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C03 | 1 · pass | `pass` | PERFECT | PERFECT |
| C04 | 1 · fail | `fail` | NONE | NONE |
| C05 | 1 · pass | `fail` | NONE | MIXED |
| C06 | 1 · fail | `pass` | PERFECT | MIXED |
| C07 | 1 · pass | `fail finish` | NEVER | SOMETIMES |
| C08 | 1 · pass | `finish` | INVALID | ALWAYS |
| C09 | 1 · fail | `finish` | INVALID | NEVER |
| C10 | 1 · pass | `fail pass` | MIXED | MIXED |
| C11 | 1 · pass | `fail fail` | NONE | MIXED |

Across the 21 single omissions from 9 histories, 2 produced INVALID, 11 reached another recognized position and 8 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

Consider C03. The shorter input `pass` still reaches `PERFECT`. An observer who retained only the final position could not tell whether `pass` occurred at position 1. Check the underlying event record before inferring a complete history from that answer. The experiment concerns the words delivered to TrialSet. To establish whether an operation really occurred, consult the authority that produced the event.

## 71.7 Read a run ledger without selecting the winner

### Price the retries

Suppose each valid attempt consumes four minutes of machine time. In the fixed twelve-run exercise the team spends forty-eight minutes. Now adopt a policy that stops at the first success. If task A succeeds immediately, B on the third attempt, C never and D on the first, the new policy consumes eight attempts, or thirty-two minutes.

The shorter protocol cannot reveal how often A or D would have failed on unused attempts. It answers an operational cost question and sacrifices evidence about repeated reliability. Keep the fixed-budget evaluation separate from the live retry strategy so the difference is visible.

### Compare paired tasks

Two configurations can each solve three of four tasks while failing on different work. Create a row for each task and inspect where one configuration succeeds and the other fails. A change that improves simple documentation and regresses tenant isolation needs a risk decision even when the aggregate percentage increases.

Use a distinct holdout for the final comparison. If the team repeatedly edits the instructions until every public exercise passes, the suite has become a development resource. That is useful, but the result should not be presented as an independent estimate of performance on unfamiliar work. Keep uncertainty and the size of the sample visible in every summary.

### Questions from the review table

**How do we score a timeout?** Decide whether it represents a workflow failure under the time budget or an independent infrastructure incident. Preserve the reason and apply the rule consistently to every candidate.

**Can a run use feedback from a previous attempt?** Yes for an explicitly evaluated repair workflow. No for a protocol that claims separate fresh starts. Record which question the experiment answers.

**What happens if the agent edits the oracle?** Compare protected inputs with the original reviewed fixtures. Treat unauthorized changes under the declared policy and recheck the implementation with an independent harness.

**Which result should guide staffing?** Include the cost of unsuccessful attempts, human interventions and review time. A high probability of eventual success can coexist with expensive operational recovery.

## 71.8 Handover exercise · A failed attempt hidden by a later success

The incoming team receives a short report of a failed attempt hidden by a later success. It also receives the output of TrialSet, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the record of every eligible attempt. Prevent retrospective selection of the most attractive transcript. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the original attempt ledger and predeclared stopping rule. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a reused workspace carrying the answer into a fresh trial. Also consider shared state contaminating supposedly independent trials. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on an isolated checkout and an external scorer for every attempt. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `MIXED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `pass fail finish` | `pass fail fail` |
| Distinguishing fact | The scorer closes a group containing both outcomes | A later eligible run fails in a mixed group |
| Result if established | SOMETIMES | MIXED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `SOMETIMES`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Store the cause without changing the distinction between occasional and uninterrupted success.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `finish` followed by `fail` the model returns `INVALID`. Reverse the order and it returns `SOMETIMES`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `pass fail finish`. Expect `SOMETIMES`. Then start a fresh instance and supply `pass fail pass`. Expect `MIXED`. Both paths arrive at `MIXED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the evaluator quarantines the affected group and reruns under a recorded protocol. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the evaluation lead. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 71.9 Spec Kit workshop · Scoring one task under a fixed evaluation protocol

Put the trial protocol in the evaluation feature before task generation. A task that simply asks for three successful runs is ambiguous. State whether the budget is three attempts or three successes, who controls the starting files and how a rejected attempt enters the report. Have a second reviewer recompute the task classifications from the raw ledger. Preserve the first failure even when the next two attempts succeed.

Use the [decision record](../code/chapter-71/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is shared state contaminating supposedly independent trials. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 71.10 An evaluation result worth publishing

A report for the four-task exercise could say that the candidate solved three tasks within three attempts, solved one task on every attempt and completed six successful attempts overall. It would name the task set and evaluation period and state that these are classroom observations. That short statement tells a reader more than the phrase seventy-five percent accurate.

The next paragraph should describe the failures. Did the assistant misunderstand the requirement, select an unauthorized tool, edit a protected fixture or run out of time? Different causes suggest different interventions. A better task description can address ambiguity. It cannot repair a broken build environment or replace independent enforcement of tool permissions.

For a comparison between two workflows, keep the individual task outcomes available. If one configuration solves the two easier tasks consistently and the other occasionally solves a difficult case, the right choice depends on the cost of that case and the available human review. Avoid combining the results into a single ranking until the decision owner explains those costs.

The most useful next experiment may be a new task, rather than another attempt at an old one. Add an unseen example in which a reviewer must distinguish a valid refusal from a failed process. Preserve the scoring rule and collect fresh attempts. The result will tell you something about transfer beyond the cases used to tune the instructions.

Reliable evaluation gives a team a vocabulary for uncertainty. The next chapter applies the same care to a failure that can occur even when an assistant wrote exactly the intended code. A worker loses a reply and has to decide what it knows before trying again.

[← Chapter 70](chapter-70.md) · [Contents](contents.md) · [Chapter 72 →](chapter-72.md)
