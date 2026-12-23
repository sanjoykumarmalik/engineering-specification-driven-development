# Chapter 79 · Adopting Specification-Driven Development Across Engineering Teams

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVI · Enterprise Adoption and Capstone

[← Chapter 78](chapter-78.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-79/README.md) · [Chapter 80 →](chapter-80.md)

## 79.1 A measured adoption decision for a second desk

The pilot team writes a specification in twenty minutes instead of an hour. Reviewers now spend the afternoon correcting examples and answering clarification requests. The team dashboard celebrates faster drafting. The warehouse still waits until Friday for a decision.

Measure the flow of accepted work through the whole system. Define the start and finish before the pilot, include queue time and rework, and compare changes of similar complexity. Observe who absorbs effort when the assistant makes drafting easier. A useful adoption decision can be to shrink the workflow.

**The design problem.** Decide what evidence would allow the engineering director to defend a decision about a limited trial in two comparable engineering groups. Be ready to explain why the design rules out a productivity claim based solely on generated text. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 79.2 The saving that moved down the queue

Consider two illustrative weeks with ten comparable changes each. Before the pilot, drafting consumes sixty minutes per change and review takes thirty. After the pilot, drafting falls to twenty minutes while review rises to eighty. For ten changes the team saves four hundred drafting minutes and spends five hundred additional review minutes. Total direct effort increases by one hundred minutes before training and support are counted.

The lead time story can be worse. If the only reviewer has six hundred minutes available each week, demand rises from three hundred to eight hundred minutes. Even if the author finishes every document immediately, the new review load exceeds that capacity. A reported improvement in the first activity can coexist with an expanding queue.

### Design a credible follow-up

Keep the same intake boundary. Introduce one change to the template that asks for a refusal witness with its observation point. Ask reviewers to record the main reason for a return. Compare similar work by size, risk and familiarity. Count abandoned and incomplete items at the cutoff. A week containing only spelling corrections is a poor control for a week of access-policy changes.

Time spent helping the first team is part of adoption cost. So is the ongoing work of resolving template conflicts and answering questions from later teams. Separate one-time setup from recurring support. State any uncertainty about the comparison, including staffing changes and differences in the mix of work. A small local pilot can justify another measured step without proving a universal productivity gain.

### Teach an exit route

Give the receiving team a sanctioned way to flag a rule that generates work without improving a decision. Require a concrete example, a proposed alternative and evidence about the risk the original rule addressed. Review exceptions regularly. The framework owner should be able to remove low-value rituals as readily as add new ones.

## 79.3 Read the decision as a sequence of facts

![A measured adoption decision for a second desk](images/chapter-79/decision.png)

*Figure 79.1 · A measured adoption decision for a second desk.* [Editable Mermaid source](images/chapter-79/decision.mmd)

Read the arrows from `START`. An event in this diagram is a claim that something has been established. For example, the label `burden` stands for a specific observation. Drafting improves but review time and rework grow. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a consistent intake record and observations from downstream reviewers.

### Field note · Follow one returned item

A feature arrives on Monday, reaches review on Tuesday and comes back on Wednesday because its only adverse example exercises the wrong branch. The author corrects it in fifteen minutes. It spends another two days waiting for a reviewer.

A time sheet shows a small repair. The desk sees most of a working week between intake and acceptance. Neither measure is wrong. The team needs to know why a short correction lost its place in the queue and whether the missing assertion could have been caught before submission.

Try a limited experiment. Ask authors to name the exact decision branch their negative example reaches. Record how many items return for the original reason and how long they wait after resubmission. Preserve the other return categories. If the template adds substantial author effort without reducing the queue, simplify it. If waiting persists after the example improves, the next intervention may concern reviewer allocation rather than specification writing.

### Predict the branch

Follow `interview baseline trial` to `RUNNING`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. A mandatory tenant refusal disappears during the trial.
2. The planned observation period ends with the comparison data available.

The first observation calls for `STOPPED`. Pause expansion immediately and repair the affected review path. Time savings cannot compensate for an unsafe decision. The second calls for `REVIEW`. Examine the distribution and mix of work alongside average effort. Ask which team now owns the longest queue. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 79.4 A guided review of the decision table

### C01 · The team identifies repeated rework around missing refusal examples

Collect specific rejected changes and interview both authors and reviewers. Name the decision the pilot should improve.

Give the first event its own acceptance check. Before `interview` the instance is at `START`. Afterwards it should be possible to show why it moved to `NEED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `support`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The lead measures intake through accepted delivery for comparable work

Include waiting time and work returned for repair. Preserve open items at the cutoff to avoid selecting only quick completions.

Read the example twice, once as the author and once as the engineering director. The author can point to the line mapping `NEED` and `baseline` to `MEASURED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `baseline`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · A small cohort adds one review question and an executable example

Keep the intervention narrow enough to explain. Record training effort and support requests as part of the cost.

Imagine a handover immediately before the last event. A colleague has recorded `MEASURED` and the intended next action. Should the incoming engineer supply `trial`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `interview baseline` and check the intermediate state. Then replay `interview baseline trial` in a fresh process and compare the result with `RUNNING`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · A mandatory tenant refusal disappears during the trial

Pause expansion immediately and repair the affected review path. Time savings cannot compensate for an unsafe decision.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `interview baseline trial harm harm`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The planned observation period ends with the comparison data available

Examine the distribution and mix of work alongside average effort. Ask which team now owns the longest queue.

Put a breakpoint immediately before the transition out of `RUNNING`. Change only the final input from `assess` to `baseline`. The control reaches `REVIEW` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `REVIEW` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · Drafting improves but review time and rework grow

Test a smaller intervention and repeat measurement. Avoid moving the finish line to the point where the improvement looks largest.

At this point in the exercise, introduce a second instance. Give the first one `interview baseline trial assess` and prepare the same prefix for a different subject. Deliver `burden` to the second instance only. The first must remain at `REVIEW` while the second reaches `REVISE`. The unequal results make accidental sharing easy to see.

### C07 · Comparable work reaches acceptance sooner with guardrails intact

Authorize one additional cohort and publish observed limitations. Keep a way for receiving teams to report missing evidence.

Place this decision on a review card with the destination covered. The claim is that `benefit` can be consumed at `REVIEW`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `EXPAND` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · A named team accepts ongoing training and framework maintenance

Fund upgrade rehearsals and practical support. Track exceptions and retire customizations that no longer solve a demonstrated problem.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `OWNED`. In particular, consider a queue of difficult changes excluded from the comparison. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `interview baseline trial assess benefit`, the last established position is `EXPAND`. An operator may suspect that `support` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 79.5 Java workshop · AdoptionPilot

Open `code/chapter-79` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `START`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | interview | NEED | The team identifies repeated rework around missing refusal examples |
| C02 | interview baseline | MEASURED | The lead measures intake through accepted delivery for comparable work |
| C03 | interview baseline trial | RUNNING | A small cohort adds one review question and an executable example |
| C04 | interview baseline trial harm | STOPPED | A mandatory tenant refusal disappears during the trial |
| C05 | interview baseline trial assess | REVIEW | The planned observation period ends with the comparison data available |
| C06 | interview baseline trial assess burden | REVISE | Drafting improves but review time and rework grow |
| C07 | interview baseline trial assess benefit | EXPAND | Comparable work reaches acceptance sooner with guardrails intact |
| C08 | interview baseline trial assess benefit support | OWNED | A named team accepts ongoing training and framework maintenance |
| C09 | assess | INVALID | No assess transition from START |
| C10 | interview baseline trial assess benefit support trial | INVALID | No trial transition from OWNED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-79/starter/AdoptionPilot.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
FAIL C06 expected REVISE, saw REVIEW
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C06. Before the last event the program should be at `REVIEW`. The test then supplies `burden` and expects `REVISE`. The starter preserves `REVIEW`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\AdoptionPilot.java interview baseline trial assess burden
$LASTEXITCODE
java .\completed\AdoptionPilot.java interview baseline trial assess burden
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for AdoptionPilot. Explain the first point at which C06 diverges. Predict the effect of adding `benefit` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** Drafting improves but review time and rework grow. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/AdoptionPilot.java`. Find the branch selected by `REVIEW/burden`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class AdoptionPilot {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "START";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "START/interview" -> "NEED";
                case "NEED/baseline" -> "MEASURED";
                case "MEASURED/trial" -> "RUNNING";
                case "RUNNING/harm" -> "STOPPED";
                case "RUNNING/assess" -> "REVIEW";
                case "REVIEW/burden" -> "REVISE";
                case "REVIEW/benefit" -> "EXPAND";
                case "EXPAND/support" -> "OWNED";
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

Append `benefit` to C06. The correct history now ends at `INVALID`. The defective reader produces `EXPAND`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 81, failures = 0`. The extended suite exposes 3 discrepancies in the starter. The [test reader](../code/chapter-79/tests/Checks.java) and [extended suite](../code/chapter-79/tests/Explore.java) are complete Java programs in the project.

## 79.6 Transition coverage and its limits

The exercise has 9 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 9 times 9, or 81 combinations. There are 8 declared transitions. The remaining 73 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| START | the initial position | `interview` | 8 |
| NEED | `interview` | `baseline` | 8 |
| MEASURED | `interview baseline` | `trial` | 8 |
| RUNNING | `interview baseline trial` | `harm`, `assess` | 7 |
| STOPPED | `interview baseline trial harm` | None | 9 |
| REVIEW | `interview baseline trial assess` | `burden`, `benefit` | 7 |
| REVISE | `interview baseline trial assess burden` | None | 9 |
| EXPAND | `interview baseline trial assess benefit` | `support` | 8 |
| OWNED | `interview baseline trial assess benefit support` | None | 9 |

Look at `OWNED`. One way to get there is `interview baseline trial assess benefit support`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `START`, `NEED`, `MEASURED`, `RUNNING`, `REVIEW`, `EXPAND`, `OWNED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-79/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the engineering director to invent an independent case before consulting the [decision notes](../code/chapter-79/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `START` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · interview | `baseline` | INVALID | MEASURED |
| C03 | 1 · interview | `baseline trial` | INVALID | RUNNING |
| C04 | 1 · interview | `baseline trial harm` | INVALID | STOPPED |
| C05 | 1 · interview | `baseline trial assess` | INVALID | REVIEW |
| C06 | 1 · interview | `baseline trial assess burden` | INVALID | REVISE |
| C07 | 1 · interview | `baseline trial assess benefit` | INVALID | EXPAND |
| C08 | 1 · interview | `baseline trial assess benefit support` | INVALID | OWNED |
| C08 | 6 · support | `interview baseline trial assess benefit` | EXPAND | OWNED |

Across the 29 single omissions from 7 histories, 22 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `support` at position 6 leaves `interview baseline trial assess benefit`. The reader reports `EXPAND` instead of `OWNED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to AdoptionPilot. To establish whether an operation really occurred, consult the authority that produced the event.

## 79.7 Compare whole queues before funding expansion

### Conduct a handover interview

Ask the receiving team to explain one accepted change using only the stored artifacts. A helpful interview begins with the operator's problem, continues through the most important refusal and ends with the recovery path. Time how long it takes to find the evidence. Record each occasion on which the receiving team needs to contact the original author.

A missing explanation can appear as a documentation problem when the real cause is unclear authority. If two reviewers offer different answers about who can waive a rule, adding another paragraph to a template may merely preserve the disagreement. Assign the decision to a named owner before revising the workflow.

### Make the second cohort different on purpose

Choose a team with one meaningful difference, such as a larger codebase, a different release frequency or a stricter approval path. Keep the underlying evaluation question stable. Write down which adaptation you expect to need and which behavior must remain common. Compare the predicted adaptations with the work actually required.

A shared framework earns its keep when it makes an important decision easier to reproduce without requiring every team to copy the original project. Keep the minimum common obligation small enough to maintain. Let teams choose presentation details when those choices have no effect on the outcome under review.

### Questions from the review table

**Why include work that has not finished?** A pilot can appear faster by leaving difficult items open. Report age and count of unfinished work alongside completed cycle times.

**Does a shorter median guarantee better delivery?** A small group of high-risk changes can wait much longer while routine items become faster. Inspect the distribution and affected teams.

**Which costs belong to adoption?** Include installation, training, review effort, interrupted work, support and ongoing upgrade tests. Separate one-time expenses from recurring costs.

**What would justify a smaller pilot?** A promising improvement in one group alongside uncertain transfer to other teams supports another bounded experiment with explicit criteria.

## 79.8 Handover exercise · A faster authoring step and a slower review queue

The incoming team receives a short report of a faster authoring step and a slower review queue. It also receives the output of AdoptionPilot, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the most useful counterexamples collected during the pilot. Prevent an unsupported claim of productivity improvement. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for matched intake and acceptance records across the pilot window. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is difficult work left open at the reporting cutoff. Also consider a queue of difficult changes excluded from the comparison. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a consistent intake record and observations from downstream reviewers. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `REVIEW` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `interview baseline trial assess burden` | `interview baseline trial assess benefit` |
| Distinguishing fact | Drafting improves but review time and rework grow | Comparable work reaches acceptance sooner with guardrails intact |
| Result if established | REVISE | EXPAND |

With only the shared prefix, neither final event has been established. The reviewer may prefer `REVISE`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Authorize one additional cohort and publish observed limitations. Keep a way for receiving teams to report missing evidence.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `burden` followed by `benefit` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `interview baseline trial assess burden`. Expect `REVISE`. Then start a fresh instance and supply `interview baseline trial assess benefit`. Expect `EXPAND`. Both paths arrive at `REVIEW` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the team returns to its earlier process while retaining useful examples. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the engineering director. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 79.9 Spec Kit workshop · A measured adoption decision for a second desk

Pilot the refusal section from Chapter 58 in one receiving team. Capture returned features before and after the change and distinguish missing evidence from ambiguous business meaning. Compare the active review effort and the number of complete handoffs. If the new prompt merely adds a paragraph that reviewers must rewrite, remove or narrow it and repeat the trial. The template's continued existence is not the success measure.

Use the [decision record](../code/chapter-79/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a queue of difficult changes excluded from the comparison. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 79.10 A decision memo for the sponsor

The pilot reduced drafting time but increased the total effort required to obtain an accepted change. The review queue exceeded the available capacity in the illustrative comparison. The immediate recommendation is to retain the useful refusal examples, simplify the authoring workflow and repeat the trial before expanding.

A second trial should make the intervention explicit. Remove the requirement to duplicate a decision in several documents. Keep one authoritative record and provide links for other consumers. Ask authors to identify the forbidden effect and the observing assertion before submitting a change. Ask reviewers to record whether a return resulted from ambiguous meaning, missing evidence or a tooling problem.

The sponsor should expect a report on comparable work, total active effort, time waiting for review, unfinished items, escaped defects and support cost. The report should identify workload or staffing differences that could explain an apparent improvement. A favorable result under one set of conditions supports a bounded expansion with monitoring. It does not settle the economics of every team in the company.

The engineering director should also decide who will own the framework after the pilot. A small group that builds and demonstrates a promising extension may have little time to maintain it across releases. Assign support coverage, upgrade responsibilities and an escalation route before another team depends on it.

A useful adoption memo can end with a sentence about what would change the recommendation. If the simplified workflow lowers total effort while preserving the mandatory refusals and keeping the review queue within capacity, expand to one additional desk. Otherwise revisit the source of rework. That sentence makes the next decision inspectable, which is exactly the habit the framework is meant to teach.

[← Chapter 78](chapter-78.md) · [Contents](contents.md) · [Chapter 80 →](chapter-80.md)
