# Chapter 80 · Capstone Project for a Multi-Tenant Specification-Driven Delivery Platform

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVI · Enterprise Adoption and Capstone

[← Chapter 79](chapter-79.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-80/README.md) · [Chapter 81 →](chapter-81.md)

## 80.1 A release decision for the North and South handover desks

It is Friday at 17:55. Meera still owns E41. Ravi has been invited to take it. Another customer has a warehouse with the same site code and an episode with the same number. The release candidate changes how both desks see the reminder. Maya has five minutes to decide whether the pilot may continue.

Bring the delivery lifecycle and the operational lifecycle together without confusing them. A release can be ready for a pilot even though a particular reminder must be hidden. A beautifully rendered message can belong to a build that nobody approved. The final demonstration must establish both the identity of the software and the correctness of its decisions.

**The design problem.** Decide what evidence would allow the joint product and engineering review board to defend a decision about a reviewed pilot build for two named desks. Be ready to explain why the design rules out an unrestricted rollout based on a successful demonstration. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 80.2 An acceptance meeting with two independent demonstrations

Start with the desk demonstration. Use two synthetic tenants, T and U, each with site N and episode E41. Hold the local revision at 4. A supervisor in T sees the qualified message for T. Substitute U's resource and require a denial. Restore the correct resource and substitute a label from the other tenant. Require another denial. Return to the first tenant and withdraw the offer while the label still lags. The reference must disappear.

Now demonstrate the delivery system. Present the policy revision, source artifact, paired examples, executable reader and recorded results. Reverse the first evidence binding. The gate should identify the affected requirement. Restore the binding and present an untested package under the same display label. The release path should stop again, this time for a different reason. A single green demonstration cannot answer both questions.

### The final design review

Ask Meera to identify who owns E41 while the offer remains pending. Ask Ravi what happens if he accepts while a refresh is in progress. Ask Maya what the desk should do when membership cannot be established. The answers must agree with the scoped data access, the observable message and the recovery procedure.

The threshold example from the earlier chapters deserves a place in this meeting. If the offer opened at 17:55 exactly and remains eligible, 18:00 is the 300-second boundary. Acceptance before that decision suppresses the pending reminder. A concurrent acceptance requires a defined ordering at the authoritative service. The classroom renderer cannot settle the ordering of two real transactions.

### What the executable capstone includes

The script compiles a reusable policy interpreter and a small local adapter. It exercises the four supplements and a reversed control, invokes the earlier paired replay and the composed desk checks, then runs four launch histories. With an explicit OpenSpec path it also creates a disposable project and exercises the schema extension. The launch histories are test inputs. They are not authorization receipts from a live service.

A final submission should include an operational rehearsal on the intended infrastructure before any real rollout. The classroom project intentionally leaves identity integration, live storage, concurrent clients and actual organizational approvals outside its execution boundary.

## 80.3 Read the decision as a sequence of facts

![A release decision for the North and South handover desks](images/chapter-80/decision.png)

*Figure 80.1 · A release decision for the North and South handover desks.* [Editable Mermaid source](images/chapter-80/decision.mmd)

Read the arrows from `IDEA`. An event in this diagram is a claim that something has been established. For example, the label `leak` stands for a specific observation. The isolation exercise reveals an unauthorized reference. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a protected release path and a live desk isolation exercise.

### Field note · Make one last change in front of the reviewer

Replace the label revision with 5 while leaving the pending offer at 4. Before touching the keyboard, ask the reviewer to predict the desk outcome and the release decision. The desk should request a refresh. A candidate that correctly withholds the reference can still pass its release test.

Now change the binding so the demonstration uses a withdrawal instead of a revision mismatch. The screen remains blank. The delivery evidence should fail because the new example never exercises the disputed comparison. If the team evaluates the screenshot alone, both demonstrations appear equally reassuring.

Return to the approved binding and keep the two observations in the handover packet. They show why the project needed an independent checker and why the business example still matters after the checker exists. A maintainer who can repeat this demonstration has a practical way to test the next change to the framework.

### Predict the branch

Follow `specify extend verify` to `TESTED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The deployment subject differs from the object that passed.
2. An independent reviewer accepts the same build and limited scope.

The first observation calls for `HOLD`. Stop promotion and recover the tested object or rerun the evidence on the replacement. Preserve the mismatch for investigation. The second calls for `APPROVED`. Record the target, decision owner and recovery conditions. Separate this decision from permission to read a particular episode. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 80.4 A guided review of the decision table

### C01 · The desk owner accepts the pending, withdrawal and wrong-tenant examples

Freeze the qualified reference, both actor roles and the forbidden disclosure. Name the separate owner of the reminder timing policy.

Give the first event its own acceptance check. Before `specify` the instance is at `IDEA`. Afterwards it should be possible to show why it moved to `AGREED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `stale`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The framework adds a paired evidence obligation to the review

Choose one authoritative source and expose it through the selected adapter. Check that an inverted refusal is caught before implementation.

Read the example twice, once as the author and once as the joint product and engineering review board. The author can point to the line mapping `AGREED` and `extend` to `CONFIGURED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `extend`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The candidate passes boundary, workflow and display observations

Bind the actual candidate and fixtures to the results. Include the refusal whose outcome a reviewer can reproduce independently.

Imagine a handover immediately before the last event. A colleague has recorded `CONFIGURED` and the intended next action. Should the incoming engineer supply `verify`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `specify extend` and check the intermediate state. Then replay `specify extend verify` in a fresh process and compare the result with `TESTED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · The deployment subject differs from the object that passed

Stop promotion and recover the tested object or rerun the evidence on the replacement. Preserve the mismatch for investigation.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `specify extend verify stale stale`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · An independent reviewer accepts the same build and limited scope

Record the target, decision owner and recovery conditions. Separate this decision from permission to read a particular episode.

Put a breakpoint immediately before the transition out of `TESTED`. Change only the final input from `approve` to `extend`. The control reaches `APPROVED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `APPROVED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The exact approved build reaches the selected desks

Observe the active package and policy in the target environment. Begin with synthetic colliding identifiers before involving real operators.

At this point in the exercise, introduce a second instance. Give the first one `specify extend verify approve` and prepare the same prefix for a different subject. Deliver `launch` to the second instance only. The first must remain at `APPROVED` while the second reaches `PILOT`. The unequal results make accidental sharing easy to see.

### C07 · The isolation exercise reveals an unauthorized reference

Suspend the affected view, protect incident evidence and arrange a verified handover. Reopening needs a fresh decision after remediation.

Place this decision on a review card with the destination covered. The claim is that `leak` can be consumed at `PILOT`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `STOPPED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The agreed tests and operator review succeed for the pilot scope

Record outstanding limitations and ownership of ongoing evidence. Acceptance applies to the defined cohort and reviewed version only.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `ACCEPTED`. In particular, consider a stale browser retaining an earlier tenant's message. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `specify extend verify approve launch`, the last established position is `PILOT`. An operator may suspect that `accept` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 80.5 Java workshop · DeskLaunch

Open `code/chapter-80` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `IDEA`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | specify | AGREED | The desk owner accepts the pending, withdrawal and wrong-tenant examples |
| C02 | specify extend | CONFIGURED | The framework adds a paired evidence obligation to the review |
| C03 | specify extend verify | TESTED | The candidate passes boundary, workflow and display observations |
| C04 | specify extend verify stale | HOLD | The deployment subject differs from the object that passed |
| C05 | specify extend verify approve | APPROVED | An independent reviewer accepts the same build and limited scope |
| C06 | specify extend verify approve launch | PILOT | The exact approved build reaches the selected desks |
| C07 | specify extend verify approve launch leak | STOPPED | The isolation exercise reveals an unauthorized reference |
| C08 | specify extend verify approve launch accept | ACCEPTED | The agreed tests and operator review succeed for the pilot scope |
| C09 | accept | INVALID | No accept transition from IDEA |
| C10 | specify extend verify approve launch accept verify | INVALID | No verify transition from ACCEPTED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-80/starter/DeskLaunch.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
PASS C06
FAIL C07 expected STOPPED, saw PILOT
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C07. Before the last event the program should be at `PILOT`. The test then supplies `leak` and expects `STOPPED`. The starter preserves `PILOT`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\DeskLaunch.java specify extend verify approve launch leak
$LASTEXITCODE
java .\completed\DeskLaunch.java specify extend verify approve launch leak
$LASTEXITCODE
```

### Ask Claude Code to review the failure

> Read the cases and starter for DeskLaunch. Explain the first point at which C07 diverges. Predict the effect of adding `accept` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The isolation exercise reveals an unauthorized reference. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/DeskLaunch.java`. Find the branch selected by `PILOT/leak`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class DeskLaunch {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "IDEA";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "IDEA/specify" -> "AGREED";
                case "AGREED/extend" -> "CONFIGURED";
                case "CONFIGURED/verify" -> "TESTED";
                case "TESTED/stale" -> "HOLD";
                case "TESTED/approve" -> "APPROVED";
                case "APPROVED/launch" -> "PILOT";
                case "PILOT/leak" -> "STOPPED";
                case "PILOT/accept" -> "ACCEPTED";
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

Append `accept` to C07. The correct history now ends at `INVALID`. The defective reader produces `ACCEPTED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 81, failures = 0`. The extended suite exposes 3 discrepancies in the starter. The [test reader](../code/chapter-80/tests/Checks.java) and [extended suite](../code/chapter-80/tests/Explore.java) are complete Java programs in the project.

## 80.6 Transition coverage and its limits

The exercise has 9 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 9 times 9, or 81 combinations. There are 8 declared transitions. The remaining 73 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| IDEA | the initial position | `specify` | 8 |
| AGREED | `specify` | `extend` | 8 |
| CONFIGURED | `specify extend` | `verify` | 8 |
| TESTED | `specify extend verify` | `stale`, `approve` | 7 |
| HOLD | `specify extend verify stale` | None | 9 |
| APPROVED | `specify extend verify approve` | `launch` | 8 |
| PILOT | `specify extend verify approve launch` | `leak`, `accept` | 7 |
| STOPPED | `specify extend verify approve launch leak` | None | 9 |
| ACCEPTED | `specify extend verify approve launch accept` | None | 9 |

Look at `STOPPED`. One way to get there is `specify extend verify approve launch leak`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `IDEA`, `AGREED`, `CONFIGURED`, `TESTED`, `APPROVED`, `PILOT`, `STOPPED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-80/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the joint product and engineering review board to invent an independent case before consulting the [decision notes](../code/chapter-80/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `IDEA` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · specify | `extend` | INVALID | CONFIGURED |
| C03 | 1 · specify | `extend verify` | INVALID | TESTED |
| C04 | 1 · specify | `extend verify stale` | INVALID | HOLD |
| C05 | 1 · specify | `extend verify approve` | INVALID | APPROVED |
| C06 | 1 · specify | `extend verify approve launch` | INVALID | PILOT |
| C07 | 1 · specify | `extend verify approve launch leak` | INVALID | STOPPED |
| C08 | 1 · specify | `extend verify approve launch accept` | INVALID | ACCEPTED |
| C08 | 6 · accept | `specify extend verify approve launch` | PILOT | ACCEPTED |

Across the 30 single omissions from 7 histories, 23 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `accept` at position 6 leaves `specify extend verify approve launch`. The reader reports `PILOT` instead of `ACCEPTED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to DeskLaunch. To establish whether an operation really occurred, consult the authority that produced the event.

## 80.7 Run the integrated project

```powershell
& pwsh -NoProfile -File .\scripts\capstone.ps1
if ($LASTEXITCODE) { throw "Inspect the capstone results" }
```

[capstone.ps1](../code/chapter-80/scripts/capstone.ps1)

```powershell
param([string]$Cli)
$ErrorActionPreference='Stop'
$code=(Resolve-Path "$PSScriptRoot/../..").Path
$temp=Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -Type Directory $temp | Out-Null
try {
    $files=@("$code/chapter-53/completed/WitnessCheck.java",
        "$code/chapter-74/workshop/Kernel.java",
        "$code/chapter-77/workshop/Bridge.java")
    & javac -encoding UTF-8 -d $temp @files
    if ($LASTEXITCODE) { throw 'Compilation' }
    foreach ($file in Get-ChildItem "$code/chapter-77/workshop" -Filter *.md) {
        if ($file.Name -eq 'review.md') {continue}
        $out=& java -cp $temp Bridge $file.FullName
        $expected=if ($file.Name -eq 'reversed.md') {'WRONG R1'} else {'MATCH'}
        if ($out[-1] -ne $expected -or ($LASTEXITCODE -eq 0) -ne ($expected -eq 'MATCH')) {throw $file.Name}
        Write-Output "$($file.Name) $expected"
    }
    foreach ($i in 59,60) {
        & pwsh -NoProfile -File "$code/chapter-$i/scripts/compose.ps1"
        if ($LASTEXITCODE) {throw "Composition $i"}
    }
    foreach ($row in Get-Content "$code/chapter-80/workshop/scenarios.tsv") {
        $p=$row.Split("`t")
        $events=$p[0].Split(' ')
        $result=& java -cp $temp Kernel "$code/chapter-80/workshop/policy.tsv" IDEA @events
        if ($result -cne $p[1] -or ($LASTEXITCODE -eq 0) -ne ($p[1] -ne 'INVALID')) {throw $row}
        Write-Output "Launch $result"
    }
    if ($Cli) {
        & pwsh -NoProfile -File "$code/chapter-55/scripts/rehearse.ps1" -Cli $Cli -Destination "$temp/guard"
        if ($LASTEXITCODE) {throw 'OpenSpec integration'}
    }
} finally { Remove-Item -LiteralPath $temp -Recurse -Force }
```

Pass an absolute path to the OpenSpec 2.4.1 executable through -Cli to repeat the optional exercise from Chapter 55. Expect HOLD, STOPPED, ACCEPTED and INVALID for the four separate release histories.

## 80.8 Defend the release in front of the duty team

### Prepare the final demonstration

Give one participant the role of reviewer and another the role of duty supervisor. The reviewer chooses an unseen order for four exercises. Present a coherent pending offer, a withdrawal with a stale label, a candidate whose evidence belongs to an earlier build and a request using another tenant's resource. The supervisor predicts the visible result and identifies the authority that should settle each disagreement.

Switch roles. Require the second participant to recover the evidence without relying on the first person's memory. Record which references led directly to an observation and which required a conversation. A demonstration that only its author can navigate is a poor foundation for an operational handover.

### Evaluate the implementation as a portfolio

Preserve the original problem statement, the changed framework artifact, the failing control, the repaired implementation and the procedure for restoring the prior behavior. Show an actual failed run. Explain what the framework could enforce, which checks ran externally and which judgment remained with a human.

An experienced interviewer may ask why the team customized the workflow at all. A defensible answer begins with an observed failure. A reviewer could reach task planning without a defined refusal witness. The added dependency made omission visible. A separate checker caught reversed evidence. The actual execution established how the reader behaved. These are three distinct contributions. Being able to distinguish them is more useful than memorizing the installation command for any single framework.

### Questions from the review table

**What should Meera see before Ravi accepts?** The current owner remains Meera. The qualified reference helps identify the case without implying that the invitation transferred responsibility.

**What if a test passes on the wrong package?** Hold the proposed release. Recover the exact tested object or repeat the verification on the intended one and obtain the required approval.

**Which demonstration should stop the pilot immediately?** A confirmed cross-tenant disclosure triggers the stop rule. An ordinary availability improvement cannot offset it.

**What remains after classroom acceptance?** Live authorization, scoped storage, deployment identity, browser clearing and operator recovery need evidence from the actual target environment.

## 80.9 Handover exercise · A successful build attached to the wrong release candidate

The incoming team receives a short report of a successful build attached to the wrong release candidate. It also receives the output of DeskLaunch, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the duty team's ability to identify the current owner. Prevent continued use of a view that exposes another tenant. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the tested package, approvals and observed desk result. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a live projection retaining the previous tenant's message. Also consider a stale browser retaining an earlier tenant's message. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a protected release path and a live desk isolation exercise. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `PILOT` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `specify extend verify approve launch leak` | `specify extend verify approve launch accept` |
| Distinguishing fact | The isolation exercise reveals an unauthorized reference | The agreed tests and operator review succeed for the pilot scope |
| Result if established | STOPPED | ACCEPTED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `STOPPED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Record outstanding limitations and ownership of ongoing evidence. Acceptance applies to the defined cohort and reviewed version only.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `leak` followed by `accept` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `specify extend verify approve launch leak`. Expect `STOPPED`. Then start a fresh instance and supply `specify extend verify approve launch accept`. Expect `ACCEPTED`. Both paths arrive at `PILOT` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the duty manager suspends the new view and assigns a verified manual handover. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the joint product and engineering review board. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 80.10 Cross-framework review workshop · A release decision for the North and South handover desks

Open the Chapter 77 supplements beside the original Chapter 59 handoff. Ask the reviewer to trace binding D to the newer label and explain why it requests a refresh. Then run the capstone with the reviewed CLI and locate the rejection of the inverted pair. Present the tenant refusal independently. The paired snapshot witnesses alone cannot establish access isolation. Preserve both outputs when preparing the portfolio demonstration.

Use the [decision record](../code/chapter-80/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a stale browser retaining an earlier tenant's message. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 80.11 Who still owns E41?

At the end of the demonstration Maya asks the first question again. Meera still owns E41 while Ravi's invitation is pending. If the authoritative ledger records acceptance, the pending reminder disappears. If the desk cannot establish the correct tenant or a coherent reference, it withholds the message and follows the agreed recovery procedure.

An engineer joining the team tomorrow should be able to find that answer in the accepted behavior, trace it to a decision in the implementation and reproduce a case that would fail if the rule disappeared. An architect should be able to explain why the rule exists and what would force another design review. An operations lead should know what to do while the normal evidence is unavailable.

The most persuasive demonstration of framework extension is a small one. Show the work before the intervention. Remove the refusal evidence and observe the consequence. Install the extension, repeat the same omission and show precisely where the workflow stops. Supply plausible but reversed evidence and explain why a second check is necessary. Then restore the earlier workflow and account for the work that remains open.

Keep that demonstration with the project. When a future upgrade changes the tooling, it gives the team an executable account of what it intended to preserve. When a new requirement changes the business decision, the same demonstration identifies which assumptions deserve another look.

The policy workbook began with a question about working from specifications. It ends at a warehouse desk with a person who needs to make a decision before leaving for the evening. The value of the specification is visible in what that person can safely conclude, what the system refuses to guess and who takes responsibility when the answer is still uncertain.

[← Chapter 79](chapter-79.md) · [Contents](contents.md) · [Chapter 81 →](chapter-81.md)
