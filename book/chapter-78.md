# Chapter 78 · Packaging, Versioning and Supporting an Internal Framework

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XV · Building an Enterprise SDD Framework

[← Chapter 77](chapter-77.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-78/README.md) · [Chapter 79 →](chapter-79.md)

## 78.1 Promoting an internal framework through a canary cohort

A release note says the upgrade changes only a template. The next morning every generated task omits the refusal question. The CLI still starts. All the familiar commands remain available. The change affected a contract the release team had forgotten to list.

Version the behavior consumers depend on, including generated artifacts, supported profile keys, diagnostics and recovery instructions. A release needs a compatibility statement, a migration plan and an identifiable fallback. The pilot should include an old in-flight project as well as a new installation. Each reveals a different failure.

**The design problem.** Decide what evidence would allow the framework release lead to defend a decision about a pinned internal release and a named pilot cohort. Be ready to explain why the design rules out an automatic upgrade of every active project. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 78.2 Release the combination the consumer actually sees

A framework package may contain a command runner, template resolver, example catalog, optional adapters and a project migration tool. A compatibility promise should say which combinations the team tested. Testing an updated runner with the old template tells us little about a new installation that receives both updates together.

Start with a clean project. Generate a feature and locate its required refusal question. Next load a working project that contains an override. Determine which template actually wins. Finally open a partially completed workflow and verify its pending obligations. The three cases cover creation, customization and continuation. A successful installation is only the beginning of each test.

### Pick a truthful version boundary

A change to a default that removes a required witness can break a workflow without changing any command name. Treat the supported behavior as part of the public contract. Publish an example before and after migration, the consumers affected, known incompatible profiles and a route back. A version number is a short summary of these decisions. It cannot replace them.

### Roll back an active project

Place a snapshot at the start of a canary and allow one user to make a legitimate edit after migration. Now induce a template failure. Restoring the old package may leave the migrated project unreadable. Restoring the original snapshot may erase the user's edit. Preserve a record of intervening changes, recover the compatible environment and replay or reconcile those changes under review.

A pilot should include a measurable stop rule. At North a missing refusal question halts expansion even when startup and basic commands remain healthy. Put the failing document beside the earlier working document and determine whether previously generated files need repair. A fixed template usually changes future generation. It cannot silently repair every feature already saved by an author.

## 78.3 Read the decision as a sequence of facts

![Promoting an internal framework through a canary cohort](images/chapter-78/decision.png)

*Figure 78.1 · Promoting an internal framework through a canary cohort.* [Editable Mermaid source](images/chapter-78/decision.mmd)

Read the arrows from `DEV`. An event in this diagram is a claim that something has been established. For example, the label `regression` stands for a specific observation. The pilot loses a required refusal in generated work. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a package registry and a preserved compatibility corpus.

### Field note · Test the removal path while the canary is small

The candidate introduces a new mandatory question and stores its answer in a section unknown to the previous reader. After a regression, the support engineer reopens the project under the former release. The document looks fine. The engineer changes a date and saves it. The unfamiliar answer disappears.

An open-only test would have reported a successful recovery. Add a harmless edit and save to the rollback exercise. Compare the meaning-bearing sections before and after the save. Reopen the result under the candidate reader to check whether the original answer survived.

Where an older writer cannot preserve new content, the team can keep the project read-only during recovery, restore a compatible snapshot and reconcile subsequent changes, or provide a reviewed reverse migration. Record which option the release owner actually tested. A promise that users can go back should describe what they may do once they get there.

### Predict the branch

Follow `package verify` to `TESTED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The previous reader cannot recover a migrated open project.
2. One representative desk installs the exact tested bundle.

The first observation calls for `HOLD`. Document the incompatibility and require a tested restoration strategy before exposing active work. The second calls for `CANARY`. Record cohort membership and a comparable baseline. Keep other desks on their earlier release for a meaningful comparison. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 78.4 A guided review of the decision table

### C01 · The release job assembles the host, templates and approved adapters

Identify every component and its input revision. Publish the tested bundle without rebuilding it during promotion.

Give the first event its own acceptance check. Before `package` the instance is at `DEV`. Afterwards it should be possible to show why it moved to `SEALED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `pilot`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The compatibility suite covers fresh projects and older records

Check unchanged consumers as well as new features. Verify error behavior and generated files alongside successful startup.

Read the example twice, once as the author and once as the framework release lead. The author can point to the line mapping `SEALED` and `verify` to `TESTED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `verify`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The previous reader cannot recover a migrated open project

Document the incompatibility and require a tested restoration strategy before exposing active work.

Imagine a handover immediately before the last event. A colleague has recorded `TESTED` and the intended next action. Should the incoming engineer supply `unsafe`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `package verify` and check the intermediate state. Then replay `package verify unsafe` in a fresh process and compare the result with `HOLD`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · One representative desk installs the exact tested bundle

Record cohort membership and a comparable baseline. Keep other desks on their earlier release for a meaningful comparison.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `package verify pilot pilot`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The pilot loses a required refusal in generated work

Stop further distribution and preserve the failing project. Determine whether the defect affected saved work as well as future generation.

Put a breakpoint immediately before the transition out of `CANARY`. Change only the final input from `regression` to `restore`. The control reaches `ROLLBACK` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `ROLLBACK` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The previous package and compatible project snapshot are reopened

Replay the failed consumer path and account for edits since the snapshot. Restoring files can otherwise erase legitimate new decisions.

At this point in the exercise, introduce a second instance. Give the first one `package verify pilot regression` and prepare the same prefix for a different subject. Deliver `restore` to the second instance only. The first must remain at `ROLLBACK` while the second reaches `RESTORED`. The unequal results make accidental sharing easy to see.

### C07 · The cohort completes the agreed exposure window without a blocking regression

Publish the compatibility notes and expand in controlled steps. Keep a support contact and a clear withdrawal decision.

Place this decision on a review card with the destination covered. The claim is that `accept` can be consumed at `CANARY`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `RELEASED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The supported migration period ends and remaining consumers are accounted for

Archive the release evidence and communicate the final support boundary. Preserve the ability to reconstruct old decisions when required.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `RETIRED`. In particular, consider newly written project data unreadable by the former version. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `package verify pilot accept`, the last established position is `RELEASED`. An operator may suspect that `retire` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 78.5 Java workshop · FrameworkRelease

Open `code/chapter-78` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `DEV`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | package | SEALED | The release job assembles the host, templates and approved adapters |
| C02 | package verify | TESTED | The compatibility suite covers fresh projects and older records |
| C03 | package verify unsafe | HOLD | The previous reader cannot recover a migrated open project |
| C04 | package verify pilot | CANARY | One representative desk installs the exact tested bundle |
| C05 | package verify pilot regression | ROLLBACK | The pilot loses a required refusal in generated work |
| C06 | package verify pilot regression restore | RESTORED | The previous package and compatible project snapshot are reopened |
| C07 | package verify pilot accept | RELEASED | The cohort completes the agreed exposure window without a blocking regression |
| C08 | package verify pilot accept retire | RETIRED | The supported migration period ends and remaining consumers are accounted for |
| C09 | accept | INVALID | No accept transition from DEV |
| C10 | package verify pilot accept retire verify | INVALID | No verify transition from RETIRED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-78/starter/FrameworkRelease.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
FAIL C05 expected ROLLBACK, saw CANARY
FAIL C06 expected RESTORED, saw INVALID
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 2
```

Isolate C05. Before the last event the program should be at `CANARY`. The test then supplies `regression` and expects `ROLLBACK`. The starter preserves `CANARY`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\FrameworkRelease.java package verify pilot regression
$LASTEXITCODE
java .\completed\FrameworkRelease.java package verify pilot regression
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for FrameworkRelease. Explain the first point at which C05 diverges. Predict the effect of adding `accept` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The pilot loses a required refusal in generated work. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/FrameworkRelease.java`. Find the branch selected by `CANARY/regression`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class FrameworkRelease {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "DEV";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "DEV/package" -> "SEALED";
                case "SEALED/verify" -> "TESTED";
                case "TESTED/unsafe" -> "HOLD";
                case "TESTED/pilot" -> "CANARY";
                case "CANARY/regression" -> "ROLLBACK";
                case "ROLLBACK/restore" -> "RESTORED";
                case "CANARY/accept" -> "RELEASED";
                case "RELEASED/retire" -> "RETIRED";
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

Append `accept` to C05. The correct history now ends at `INVALID`. The defective reader produces `RELEASED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 81, failures = 0`. The extended suite exposes 4 discrepancies in the starter. The [test reader](../code/chapter-78/tests/Checks.java) and [extended suite](../code/chapter-78/tests/Explore.java) are complete Java programs in the project.

## 78.6 Transition coverage and its limits

The exercise has 9 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 9 times 9, or 81 combinations. There are 8 declared transitions. The remaining 73 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| DEV | the initial position | `package` | 8 |
| SEALED | `package` | `verify` | 8 |
| TESTED | `package verify` | `unsafe`, `pilot` | 7 |
| HOLD | `package verify unsafe` | None | 9 |
| CANARY | `package verify pilot` | `regression`, `accept` | 7 |
| ROLLBACK | `package verify pilot regression` | `restore` | 8 |
| RESTORED | `package verify pilot regression restore` | None | 9 |
| RELEASED | `package verify pilot accept` | `retire` | 8 |
| RETIRED | `package verify pilot accept retire` | None | 9 |

Look at `RESTORED`. One way to get there is `package verify pilot regression restore`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `DEV`, `SEALED`, `TESTED`, `CANARY`, `ROLLBACK`, `RESTORED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-78/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the framework release lead to invent an independent case before consulting the [decision notes](../code/chapter-78/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `DEV` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · package | `verify` | INVALID | TESTED |
| C03 | 1 · package | `verify unsafe` | INVALID | HOLD |
| C04 | 1 · package | `verify pilot` | INVALID | CANARY |
| C05 | 1 · package | `verify pilot regression` | INVALID | ROLLBACK |
| C06 | 1 · package | `verify pilot regression restore` | INVALID | RESTORED |
| C07 | 1 · package | `verify pilot accept` | INVALID | RELEASED |
| C08 | 1 · package | `verify pilot accept retire` | INVALID | RETIRED |
| C08 | 5 · retire | `package verify pilot accept` | RELEASED | RETIRED |

Across the 26 single omissions from 7 histories, 19 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `retire` at position 5 leaves `package verify pilot accept`. The reader reports `RELEASED` instead of `RETIRED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to FrameworkRelease. To establish whether an operation really occurred, consult the authority that produced the event.

## 78.7 Decide whether the former release can still read the project

### Build a release matrix around consumers

Choose one clean installation, one project with a custom template, one pending review, one completed archive and one project with a required external adapter. For each, record the old behavior, expected candidate behavior and recovery observation. The matrix is small enough for a release owner to inspect and broad enough to catch many integration errors.

Use deliberately awkward examples. A project with an obsolete optional setting may be easy to migrate. A project with an obsolete mandatory control needs a decision about its replacement. A workflow waiting at a step removed by the candidate needs an explicit mapping or completion under its original definition.

### Communicate what the recipient should do

Write the release note as an answer to three practical questions. Which existing projects need action? How can a team tell that migration succeeded? What should it do when the expected result is absent? Provide one representative before-and-after example and the owner of the recovery procedure.

For the missing refusal question, the example can be a newly generated feature with the required section visible. Include an older saved feature to demonstrate the difference between future generation and retained content. Ask a team unfamiliar with the release to follow the instructions from a clean workspace before expanding the pilot.

### Questions from the review table

**Why include an old project in the canary?** A new installation cannot expose an incompatibility with an existing override or partially completed workflow.

**What should happen to a project that cannot migrate?** Keep it on a supported compatible route or explicitly hold the migration. Avoid transforming active data until recovery is understood.

**When is restoring the package enough?** Only when the previous package can interpret the current project correctly and its dependencies remain compatible. Rehearse the actual operation.

**How do we know consumers have moved?** Collect version observations from the projects in scope and reconcile them with an inventory. Absence of complaints does not establish migration.

## 78.8 Handover exercise · A new file format written during a pilot

The incoming team receives a short report of a new file format written during a pilot. It also receives the output of FrameworkRelease, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the operator's legitimate changes since migration. Prevent expansion of a release with a missing refusal question. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for a preserved project snapshot and its corresponding tool bundle. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is an edit made between the snapshot and withdrawal. Also consider newly written project data unreadable by the former version. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a package registry and a preserved compatibility corpus. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `CANARY` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `package verify pilot regression` | `package verify pilot accept` |
| Distinguishing fact | The pilot loses a required refusal in generated work | The cohort completes the agreed exposure window without a blocking regression |
| Result if established | ROLLBACK | RELEASED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `ROLLBACK`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Publish the compatibility notes and expand in controlled steps. Keep a support contact and a clear withdrawal decision.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `regression` followed by `accept` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `package verify pilot regression`. Expect `ROLLBACK`. Then start a fresh instance and supply `package verify pilot accept`. Expect `RELEASED`. Both paths arrive at `CANARY` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the lead freezes rollout and restores the prior package with its matching data. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the framework release lead. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 78.9 OpenSpec workshop · Promoting an internal framework through a canary cohort

Treat the custom evidence schema from Chapter 52 as a consumer of the internal release. Rebuild it from the selected upstream version in a clean directory and inspect an existing change under the candidate. Confirm tasks remain blocked before the register appears, then supply the reversed pair. The separate gate should still refuse it. Keep both the original project and an edited candidate copy for the restoration exercise.

Use the [decision record](../code/chapter-78/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is newly written project data unreadable by the former version. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 78.10 An upgrade that the support team can explain

An application team reports that its generated features still lack the refusal question after installing the fixed release. The platform team has already verified that a clean installation includes it. Both observations can be correct.

Check the project override before reinstalling the package. A local replacement template can continue to shadow the corrected default. Compare the resolved template, the file actually consumed by the feature generator and the saved document the team is examining. An older feature generated before the upgrade will retain its previous contents unless someone explicitly migrates it.

A good support response identifies which of those cases applies and proposes the smallest repair. Reconcile the local override with the new default if the override is responsible. Reopen an existing feature for editorial review if it contains a decision that is now mandatory. Investigate the consumer if the resolver supplies the correct material and the newly generated file still omits it.

Turn the support incident into a fixture. Keep a project with the relevant override and an existing feature. Include both in the next release rehearsal. The support engineer should be able to explain the difference between future generation and existing work from the recorded observations.

This is how a framework becomes maintainable across teams. Each real disagreement improves the compatibility corpus, the instructions or the version contract. A release process that merely increases its checklist after every incident will eventually become expensive to follow. Remove checks that no longer protect a supported behavior and retain the evidence for decisions that still matter.

The final part of the book asks whether the resulting framework is worth adopting and how a team can demonstrate its value with a concrete end-to-end project.

[← Chapter 77](chapter-77.md) · [Contents](contents.md) · [Chapter 79 →](chapter-79.md)
