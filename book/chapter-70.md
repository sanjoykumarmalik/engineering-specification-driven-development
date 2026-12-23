# Chapter 70 · Testing Specifications with Counterexamples and Mutation Analysis

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIV · Testing, Evaluation and Framework Reliability

[← Chapter 69](chapter-69.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-70/README.md) · [Chapter 71 →](chapter-71.md)

## 70.1 Evaluating whether the reminder tests detect a boundary defect

A change from greater than or equal to greater than removes the reminder at exactly 300 seconds. Every existing timing test passes. The team has examples at 299 and 301. Nobody thought the instant between those examples deserved a test of its own.

Mutation analysis asks whether a suite distinguishes the accepted behavior from a small deliberate change. A mutant is the altered program. A test kills it when the test passes on the original and detects that behavioral difference on the mutant. A surviving mutant is an invitation to investigate the contract, reachability and assertions before judging the team.

**The design problem.** Decide what evidence would allow the test designer to defend a decision about a controlled change to the reminder boundary. Be ready to explain why the design rules out a compiler failure counted as a detected behavioral defect. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 70.2 One second on either side

Write a tiny table with three ages. At 299 seconds the eligible pending offer waits. At 300 it is due. At 301 it is still due if no earlier intention exists. Hold the actor, site, generation and status constant. Now compare the approved predicate with a strict greater-than comparison. Exactly one row distinguishes the two.

Add a second axis. At 300 seconds an accepted offer must be hidden. If a program checks the clock before consulting the status and immediately returns due, the equality case alone will pass while the accepted case fails. A useful mutation changes the order of decisions as well as the operators inside each one. Change one thing per experiment so the failing witness still has a clear interpretation.

### Count what the result can support

Suppose a classroom run produces twelve alterations. Two cannot compile. Reviewers establish that one remaining change is equivalent within the permitted input domain. Of the nine remaining alterations, seven are detected and two survive. Under the stated convention the score is seven divided by nine, about 77.8 percent. Keep the two invalid builds and the equivalence argument visible next to the fraction.

The number is sensitive to the selected operators. A hundred easy arithmetic changes can overwhelm a single surviving authorization defect. Group the results by the decision at risk and inspect critical survivors individually. A score is most useful as an invitation to choose the next example.

### Ask whether the oracle is independent

A developer computes the expected answer using the same helper invoked by the application. Mutating that helper changes both the observation and its supposed oracle. An approved table can expose the coupling because its expected values remain fixed. A table generated from a rule file still shares that rule's assumptions. Ask the desk lead to supply a new example before seeing the program, then compare their reasoning with the written rule. The disagreement may belong in the specification.

## 70.3 Read the decision as a sequence of facts

![Evaluating whether the reminder tests detect a boundary defect](images/chapter-70/decision.png)

*Figure 70.1 · Evaluating whether the reminder tests detect a boundary defect.* [Editable Mermaid source](images/chapter-70/decision.mmd)

Read the arrows from `PLAN`. An event in this diagram is a claim that something has been established. For example, the label `distinct` stands for a specific observation. An eligible pending offer at exactly 300 seconds separates the versions. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a reproducible build and an independently approved threshold.

### Field note · A mutant that the clock cannot reach

Suppose the scheduler wakes only once a minute. An offer begins at 17:55:17. The next two relevant samples arrive at 18:00:00 and 18:01:00, when the offer is 283 and 343 seconds old. Neither observation distinguishes greater than from greater than or equal to 300.

Does that make the two predicates equivalent? Change the creation instant to 17:55:00 and the first observation falls exactly on the boundary. Unless the input contract rules out such an instant, the counterexample is legitimate. The scheduler's ordinary sampling pattern explains why the defect was hard to see.

There is another requirement hiding here. An eligibility comparison can be correct at 300 seconds even when the actual reminder arrives later. Test the pure comparison using a controlled clock. Measure scheduling delay separately using realistic creation offsets. If the product promises a maximum delivery delay, include queueing and destination behavior in that measurement. The mutation result answers only the comparison question.

### Predict the branch

Follow `baseline alter` to `MUTATED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The modified program cannot compile.
2. A passing control test reports the wrong outcome on the altered reader.

The first observation calls for `EXCLUDED`. Record an invalid experiment separately. A failure before execution cannot demonstrate that the behavioral oracle detected a defect. The second calls for `KILLED`. Confirm the intended assertion failed. A missing dependency or unrelated timeout gives a different kind of evidence. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 70.4 A guided review of the decision table

### C01 · The unmodified program passes the approved timing examples

Establish a clean control before interpreting any failure. Keep the clock deterministic and record whether the offer is eligible.

Give the first event its own acceptance check. Before `baseline` the instance is at `PLAN`. Afterwards it should be possible to show why it moved to `GREEN`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `detected`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The experiment changes the threshold comparison in one isolated copy

Keep the rest of the program and test inputs fixed. Multiple simultaneous edits make the cause of a failure difficult to isolate.

Read the example twice, once as the author and once as the test designer. The author can point to the line mapping `GREEN` and `alter` to `MUTATED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `alter`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The modified program cannot compile

Record an invalid experiment separately. A failure before execution cannot demonstrate that the behavioral oracle detected a defect.

Imagine a handover immediately before the last event. A colleague has recorded `MUTATED` and the intended next action. Should the incoming engineer supply `invalid`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `baseline alter` and check the intermediate state. Then replay `baseline alter invalid` in a fresh process and compare the result with `EXCLUDED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · A passing control test reports the wrong outcome on the altered reader

Confirm the intended assertion failed. A missing dependency or unrelated timeout gives a different kind of evidence.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `baseline alter detected detected`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · Every existing case still passes after the threshold change

Inspect which inputs reached the comparison and what the test actually asserted. Coverage of a line alone cannot settle this.

Put a breakpoint immediately before the transition out of `MUTATED`. Change only the final input from `undetected` to `alter`. The control reaches `SURVIVED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `SURVIVED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The team proves no permitted input can distinguish a separate mutant

Retain the argument and domain assumptions. Failing to find a counterexample in a small sample is weaker than proving equivalence.

At this point in the exercise, introduce a second instance. Give the first one `baseline alter undetected` and prepare the same prefix for a different subject. Deliver `equivalent` to the second instance only. The first must remain at `SURVIVED` while the second reaches `EXCLUDED`. The unequal results make accidental sharing easy to see.

### C07 · An eligible pending offer at exactly 300 seconds separates the versions

Ask the owner for the expected outcome independently of the current implementation. The equality case should make the reminder due.

Place this decision on a review card with the destination covered. The claim is that `distinct` can be consumed at `SURVIVED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `GAP` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The new equality case passes on the control and fails on the mutant

Keep the example as a regression test. Repeat neighboring cases to guard against a repair that breaks the interval around the boundary.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `KILLED`. In particular, consider a mutant equivalent only under an undocumented precondition. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `baseline alter undetected distinct`, the last established position is `GAP`. An operator may suspect that `retest` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 70.5 Java workshop · OracleReview

Open `code/chapter-70` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `PLAN`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | baseline | GREEN | The unmodified program passes the approved timing examples |
| C02 | baseline alter | MUTATED | The experiment changes the threshold comparison in one isolated copy |
| C03 | baseline alter invalid | EXCLUDED | The modified program cannot compile |
| C04 | baseline alter detected | KILLED | A passing control test reports the wrong outcome on the altered reader |
| C05 | baseline alter undetected | SURVIVED | Every existing case still passes after the threshold change |
| C06 | baseline alter undetected equivalent | EXCLUDED | The team proves no permitted input can distinguish a separate mutant |
| C07 | baseline alter undetected distinct | GAP | An eligible pending offer at exactly 300 seconds separates the versions |
| C08 | baseline alter undetected distinct retest | KILLED | The new equality case passes on the control and fails on the mutant |
| C09 | alter | INVALID | No alter transition from PLAN |
| C10 | baseline alter undetected distinct undetected | INVALID | No undetected transition from GAP |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-70/starter/OracleReview.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
PASS C06
FAIL C07 expected GAP, saw SURVIVED
FAIL C08 expected KILLED, saw INVALID
PASS C09
PASS C10
Cases = 10, failures = 2
```

Isolate C07. Before the last event the program should be at `SURVIVED`. The test then supplies `distinct` and expects `GAP`. The starter preserves `SURVIVED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\OracleReview.java baseline alter undetected distinct
$LASTEXITCODE
java .\completed\OracleReview.java baseline alter undetected distinct
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for OracleReview. Explain the first point at which C07 diverges. Predict the effect of adding `distinct` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** An eligible pending offer at exactly 300 seconds separates the versions. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/OracleReview.java`. Find the branch selected by `SURVIVED/distinct`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class OracleReview {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "PLAN";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "PLAN/baseline" -> "GREEN";
                case "GREEN/alter" -> "MUTATED";
                case "MUTATED/invalid" -> "EXCLUDED";
                case "MUTATED/detected" -> "KILLED";
                case "MUTATED/undetected" -> "SURVIVED";
                case "SURVIVED/equivalent" -> "EXCLUDED";
                case "SURVIVED/distinct" -> "GAP";
                case "GAP/retest" -> "KILLED";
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

Append `distinct` to C07. The correct history now ends at `INVALID`. The defective reader produces `SURVIVED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 63, failures = 0`. The extended suite exposes 4 discrepancies in the starter. The [test reader](../code/chapter-70/tests/Checks.java) and [extended suite](../code/chapter-70/tests/Explore.java) are complete Java programs in the project.

## 70.6 Transition coverage and its limits

The exercise has 7 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 7 times 9, or 63 combinations. There are 8 declared transitions. The remaining 55 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| PLAN | the initial position | `baseline` | 8 |
| GREEN | `baseline` | `alter` | 8 |
| MUTATED | `baseline alter` | `invalid`, `detected`, `undetected` | 6 |
| EXCLUDED | `baseline alter invalid` | None | 9 |
| KILLED | `baseline alter detected` | None | 9 |
| SURVIVED | `baseline alter undetected` | `equivalent`, `distinct` | 7 |
| GAP | `baseline alter undetected distinct` | `retest` | 8 |

Look at `EXCLUDED`. One way to get there is `baseline alter invalid`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `PLAN`, `GREEN`, `MUTATED`, `EXCLUDED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-70/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the test designer to invent an independent case before consulting the [decision notes](../code/chapter-70/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `PLAN` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · baseline | `alter` | INVALID | MUTATED |
| C03 | 1 · baseline | `alter invalid` | INVALID | EXCLUDED |
| C04 | 1 · baseline | `alter detected` | INVALID | KILLED |
| C05 | 1 · baseline | `alter undetected` | INVALID | SURVIVED |
| C06 | 1 · baseline | `alter undetected equivalent` | INVALID | EXCLUDED |
| C07 | 1 · baseline | `alter undetected distinct` | INVALID | GAP |
| C08 | 1 · baseline | `alter undetected distinct retest` | INVALID | KILLED |
| C08 | 5 · retest | `baseline alter undetected distinct` | GAP | KILLED |

Across the 24 single omissions from 7 histories, 17 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `retest` at position 5 leaves `baseline alter undetected distinct`. The reader reports `GAP` instead of `KILLED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to OracleReview. To establish whether an operation really occurred, consult the authority that produced the event.

## 70.7 Design a mutation campaign around business risk

### Use the fixture as a teaching instrument

Choose three example programs on paper. The first triggers at an age greater than 300 seconds. The second triggers at an age greater than or equal to 300 seconds. The third triggers whenever an eligible offer exists, regardless of its age. Evaluate all three at 299, 300 and 301 seconds.

At 299 only the third program triggers. At 300 the second and third trigger. At 301 all three trigger. The last observation is useful for checking an ordinary late reminder, but it distinguishes none of these implementations. The first two observations together identify the intended program in this small family.

Now add a fourth program that triggers only at exactly 300. Suddenly the 301 example has a purpose the earlier comparison could not reveal. The value of a test depends on the plausible mistakes under consideration. Removing every apparently redundant case can make the suite brittle against the next implementation error.

### Keep generated tests explainable

A randomized test may discover a failing combination of lifecycle, age, revision and ownership. Reduce the input while preserving the failure and record a stable example in ordinary business language. Keep the generator as a wider search mechanism. The fixed example helps a future maintainer understand the regression even if the generator changes.

### Questions from the review table

**Which mutation should run first?** Choose a plausible implementation mistake with a consequential outcome. The easiest mutation to generate may have little relationship to a real regression.

**What does full line coverage miss?** A test can reach the right branch and inspect only a general success response. Change the returned decision while preserving success to expose the missing assertion.

**Can a mutant be equivalent on one project and useful on another?** A restriction on permitted inputs can remove a distinguishing value. Record and periodically recheck the domain assumption.

**When should the team stop adding cases?** Ask whether each proposed example distinguishes an important remaining fault or clarifies an ambiguous obligation. More rows can obscure the one boundary the operator needs to understand.

## 70.8 Handover exercise · A live mutant at the equality boundary

The incoming team receives a short report of a live mutant at the equality boundary. It also receives the output of OracleReview, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the original policy and reviewed fixtures. Prevent promotion of a candidate with a critical surviving defect. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the original predicate and an independent expected outcome. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a test that executes the comparison without checking the result. Also consider a mutant equivalent only under an undocumented precondition. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a reproducible build and an independently approved threshold. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `SURVIVED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `baseline alter undetected equivalent` | `baseline alter undetected distinct` |
| Distinguishing fact | The team proves no permitted input can distinguish a separate mutant | An eligible pending offer at exactly 300 seconds separates the versions |
| Result if established | EXCLUDED | GAP |

With only the shared prefix, neither final event has been established. The reviewer may prefer `EXCLUDED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Ask the owner for the expected outcome independently of the current implementation. The equality case should make the reminder due.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `equivalent` followed by `distinct` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `baseline alter undetected distinct`. Expect `GAP`. Then start a fresh instance and supply `baseline alter undetected equivalent`. Expect `EXCLUDED`. Both paths arrive at `SURVIVED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the team restores the original reader and adds a distinguishing example. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the test designer. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 70.9 OpenSpec workshop · Evaluating whether the reminder tests detect a boundary defect

Add the equality example to the complete eligibility requirement and retain the cases on both sides of the boundary. In design, document the comparison mutation and the existing-intention control. A task should run both versions and capture the differing row. Review the merged requirement after archive to confirm that the example at 301 seconds survived the edit. That row is what distinguishes an equality-only implementation from the intended interval.

Use the [decision record](../code/chapter-70/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a mutant equivalent only under an undocumented precondition. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 70.10 Write the counterexample before repairing the predicate

Take the surviving strict comparison and prepare the smallest history that exposes it. Use an eligible pending offer created at an agreed instant, an observation exactly 300 seconds later and no earlier reminder intention for that generation. The business owner predicts that the reminder is due. Capture that answer before asking the programmer to edit the implementation.

Run the faulty predicate and preserve its incorrect waiting result. Repair the comparator, replay the equality case and check the adjacent seconds. Repeat with an already recorded intention. The threshold can be satisfied while a second reminder remains forbidden. A repair that always returns due at 300 seconds would mishandle the second situation.

Now ask the engineer to explain which example proves which fact. The early case protects against premature action. The equality case establishes inclusion of the boundary. The later case protects continued eligibility. The existing-intention case protects against duplication. These explanations make it easier to maintain the suite when the product owner changes the threshold.

Suppose the next policy replaces five minutes with seven. The reasoning survives while the numbers move. Recalculate the examples from the new accepted threshold and preserve a historical record of the earlier contract. Keep one test that verifies the configured threshold itself. Deriving every test value from the same configuration used by the implementation can hide an accidental configuration change.

A good mutation review ends with a decision about the specification, the observation system or the example set. The score helps find places to look. The regression case is the part that will still be useful when the next maintainer changes the reminder rule.

[← Chapter 69](chapter-69.md) · [Contents](contents.md) · [Chapter 71 →](chapter-71.md)
