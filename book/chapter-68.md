# Chapter 68 · Tracing a Requirement Through Builds, Tests and Releases

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIII · Enterprise Integrations and Advanced Extensibility

[← Chapter 67](chapter-67.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-68/README.md) · [Chapter 69 →](chapter-69.md)

## 68.1 Linking an installed package to a reviewed requirement

Two packages carry the label 1.7. Ravi tested one at noon. The release job built another at three. When the desk reports the wrong reminder, the team can find the branch, the tests and the deployment ticket. Nobody can establish which bytes reached the desk.

Model provenance as a chain of claims about identifiable subjects. A requirement revision informs an implementation. A build produces a particular artifact from recorded inputs. A verification result applies to that artifact and its test policy. Deployment should select the verified object and record the actual target. A friendly version label remains useful for conversation.

**The design problem.** Decide what evidence would allow the build engineer to defend a decision about one packaged reader promoted without rebuilding. Be ready to explain why the design rules out a branch name offered as proof of deployed contents. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 68.2 Four questions for the incident room

Which requirement did the team intend to satisfy? Which source tree implemented that decision? Which artifact did the runner observe? Which artifact did the customer actually receive? Give each question its own column on the incident board. Leave an empty cell when you cannot establish a link. A conspicuous blank is often more useful than a plausible inference.

For b12, the expected story might begin with R17 revision 6, continue through a specific reviewed source tree and produce package P. The runner reports that P passed fixture set F. The deployment receipt identifies Q. A release label shared by P and Q cannot bridge that final gap. Fetch the package identities and builder records before making a claim about what was tested.

### Configuration belongs in the explanation

Imagine both records identify P. On the training desk, policy version 3 requires a refusal before review. On the live desk, an old profile still suppresses that question. Artifact equality narrows the investigation without resolving it. Identify the effective configuration, runtime dependencies and feature selections that materially affect the observed behavior. Protect secrets separately from the references used for diagnosis.

A build record also depends on who created it and how it was collected. An application can print the package name it expects to be running. Compare that claim with evidence from the deployment platform. Restrict who may change the evidence store and who can authorize promotion. A useful assurance argument identifies independent observations and their limits.

### Rehearse the backward walk

Start from a synthetic customer report containing only the desk and observation time. Find the active deployment, then the selected artifact, verification result, reviewed fixtures and accepted requirement. Record how long each lookup takes and where human memory substitutes for an identifier. Repeat after a release rolls back. A restoration is a new event with its own time and target, even if it reuses an older package.

## 68.3 Read the decision as a sequence of facts

![Linking an installed package to a reviewed requirement](images/chapter-68/decision.png)

*Figure 68.1 · Linking an installed package to a reviewed requirement.* [Editable Mermaid source](images/chapter-68/decision.mmd)

Read the arrows from `IDEA`. An event in this diagram is a claim that something has been established. For example, the label `rebuild` stands for a specific observation. The release job rebuilds the reader and produces different bytes. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs an immutable artifact store and independently recorded build metadata.

### Field note · Find the configuration that actually ran

The packaging team can account for every copy of P. The incident affects only one of four workers. All four report profile name north-default. The apparent match lasts until Anika compares when each process last loaded that profile.

Build a local example with two revisions of the same named profile. Start one worker with the old revision and three with the new one. Route two otherwise identical observations to different workers. A deployment record identifying only the package and profile name makes the resulting difference hard to explain.

Ask the serving component to report the effective configuration identity at the time it handles the observation. Keep a separate record of when the configuration service published the change. The gap between publication and adoption is a real operating interval. A query for the latest setting at incident-review time cannot reconstruct it.

Use the result to decide whether rollout completion means every process restarted, every process acknowledged the intended configuration, or a sample of requests exhibited the required behavior. These conditions catch different failures.

### Predict the branch

Follow `baseline implement package` to `BUILT`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. A test report identifies a different object with the same release label.
2. An independent runner records passing results for this object.

The first observation calls for `UNBOUND`. Block promotion until the tested subject can be identified. Comparing only the label would accept both packages. The second calls for `VERIFIED`. Check the runner, test revision and reviewed scope alongside the content identity. A digest by itself says nothing about behavior. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 68.4 A guided review of the decision table

### C01 · The team accepts R17 revision 6 and its counterexamples

Give the normative decision a retrievable identity. Keep the earlier revision available for comparison during incident review.

Give the first event its own acceptance check. Before `baseline` the instance is at `IDEA`. Afterwards it should be possible to show why it moved to `SPECIFIED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `implement`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · A reviewed source tree identifies the change and test fixtures

Record the complete source revision and the relevant dependency controls. A link to the latest branch is insufficient for later replay.

Read the example twice, once as the author and once as the build engineer. The author can point to the line mapping `SPECIFIED` and `implement` to `SOURCED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `implement`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The build publishes one package with a content identity

Save the selected inputs, builder identity and output reference. Protect the relationship independently of the display name.

Imagine a handover immediately before the last event. A colleague has recorded `SOURCED` and the intended next action. Should the incoming engineer supply `package`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `baseline implement` and check the intermediate state. Then replay `baseline implement package` in a fresh process and compare the result with `BUILT`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · A test report identifies a different object with the same release label

Block promotion until the tested subject can be identified. Comparing only the label would accept both packages.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `baseline implement package mismatch mismatch`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · An independent runner records passing results for this object

Check the runner, test revision and reviewed scope alongside the content identity. A digest by itself says nothing about behavior.

Put a breakpoint immediately before the transition out of `BUILT`. Change only the final input from `attest` to `baseline`. The control reaches `VERIFIED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `VERIFIED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The release job rebuilds the reader and produces different bytes

The new object needs its own established evidence even when the source revision matches. Preserve both build records.

At this point in the exercise, introduce a second instance. Give the first one `baseline implement package attest` and prepare the same prefix for a different subject. Deliver `rebuild` to the second instance only. The first must remain at `VERIFIED` while the second reaches `UNBOUND`. The unequal results make accidental sharing easy to see.

### C07 · The release service selects the verified package for the pilot desk

Check the target and environment configuration separately. The same code can behave differently under another policy profile.

Place this decision on a review card with the destination covered. The claim is that `promote` can be consumed at `VERIFIED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `DEPLOYED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · A runtime observation identifies the active package and configuration

Compare intended and observed deployment identities. Keep a record of partial rollout if workers report different versions.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `CONFIRMED`. In particular, consider a mutable dependency unavailable during reconstruction. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `baseline implement package attest promote`, the last established position is `DEPLOYED`. An operator may suspect that `observe` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 68.5 Java workshop · ArtifactLineage

Open `code/chapter-68` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `IDEA`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | baseline | SPECIFIED | The team accepts R17 revision 6 and its counterexamples |
| C02 | baseline implement | SOURCED | A reviewed source tree identifies the change and test fixtures |
| C03 | baseline implement package | BUILT | The build publishes one package with a content identity |
| C04 | baseline implement package mismatch | UNBOUND | A test report identifies a different object with the same release label |
| C05 | baseline implement package attest | VERIFIED | An independent runner records passing results for this object |
| C06 | baseline implement package attest rebuild | UNBOUND | The release job rebuilds the reader and produces different bytes |
| C07 | baseline implement package attest promote | DEPLOYED | The release service selects the verified package for the pilot desk |
| C08 | baseline implement package attest promote observe | CONFIRMED | A runtime observation identifies the active package and configuration |
| C09 | attest | INVALID | No attest transition from IDEA |
| C10 | baseline implement package attest promote observe rebuild | INVALID | No rebuild transition from CONFIRMED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-68/starter/ArtifactLineage.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
PASS C05
FAIL C06 expected UNBOUND, saw VERIFIED
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C06. Before the last event the program should be at `VERIFIED`. The test then supplies `rebuild` and expects `UNBOUND`. The starter preserves `VERIFIED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\ArtifactLineage.java baseline implement package attest rebuild
$LASTEXITCODE
java .\completed\ArtifactLineage.java baseline implement package attest rebuild
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for ArtifactLineage. Explain the first point at which C06 diverges. Predict the effect of adding `promote` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The release job rebuilds the reader and produces different bytes. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ArtifactLineage.java`. Find the branch selected by `VERIFIED/rebuild`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class ArtifactLineage {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "IDEA";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "IDEA/baseline" -> "SPECIFIED";
                case "SPECIFIED/implement" -> "SOURCED";
                case "SOURCED/package" -> "BUILT";
                case "BUILT/mismatch" -> "UNBOUND";
                case "BUILT/attest" -> "VERIFIED";
                case "VERIFIED/rebuild" -> "UNBOUND";
                case "VERIFIED/promote" -> "DEPLOYED";
                case "DEPLOYED/observe" -> "CONFIRMED";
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

Append `promote` to C06. The correct history now ends at `INVALID`. The defective reader produces `DEPLOYED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 72, failures = 0`. The extended suite exposes 1 discrepancies in the starter. The [test reader](../code/chapter-68/tests/Checks.java) and [extended suite](../code/chapter-68/tests/Explore.java) are complete Java programs in the project.

## 68.6 Transition coverage and its limits

The exercise has 8 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 8 times 9, or 72 combinations. There are 8 declared transitions. The remaining 64 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| IDEA | the initial position | `baseline` | 8 |
| SPECIFIED | `baseline` | `implement` | 8 |
| SOURCED | `baseline implement` | `package` | 8 |
| BUILT | `baseline implement package` | `mismatch`, `attest` | 7 |
| UNBOUND | `baseline implement package mismatch` | None | 9 |
| VERIFIED | `baseline implement package attest` | `rebuild`, `promote` | 7 |
| DEPLOYED | `baseline implement package attest promote` | `observe` | 8 |
| CONFIRMED | `baseline implement package attest promote observe` | None | 9 |

Look at `CONFIRMED`. One way to get there is `baseline implement package attest promote observe`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `IDEA`, `SPECIFIED`, `SOURCED`, `BUILT`, `VERIFIED`, `DEPLOYED`, `CONFIRMED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-68/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the build engineer to invent an independent case before consulting the [decision notes](../code/chapter-68/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `IDEA` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · baseline | `implement` | INVALID | SOURCED |
| C03 | 1 · baseline | `implement package` | INVALID | BUILT |
| C04 | 1 · baseline | `implement package mismatch` | INVALID | UNBOUND |
| C05 | 1 · baseline | `implement package attest` | INVALID | VERIFIED |
| C06 | 1 · baseline | `implement package attest rebuild` | INVALID | UNBOUND |
| C07 | 1 · baseline | `implement package attest promote` | INVALID | DEPLOYED |
| C08 | 1 · baseline | `implement package attest promote observe` | INVALID | CONFIRMED |
| C08 | 6 · observe | `baseline implement package attest promote` | DEPLOYED | CONFIRMED |

Across the 29 single omissions from 7 histories, 22 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `observe` at position 6 leaves `baseline implement package attest promote`. The reader reports `DEPLOYED` instead of `CONFIRMED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to ArtifactLineage. To establish whether an operation really occurred, consult the authority that produced the event.

## 68.7 Investigate a package that shares a release label

### Build the smallest useful evidence query

Ask for the package that served the training desk during a particular five-minute interval. A single deployment record may cover the interval, or an incremental rollout may leave several versions active at once. Specify whether the query concerns a particular request, a worker or the whole fleet.

For a particular reminder, correlate the observed request with the serving worker and configuration. A fleet-level report stating that most workers had the new version does not identify which one rendered E41. When that correlation is unavailable, report the set of plausible candidates and explain the missing observation. Avoid choosing the most recent version simply because it is easier to find.

### Manage evidence retention as a dependency

A release report can outlive the downloadable artifact it references. A source commit may remain available after its build dependencies disappear. Establish which materials must remain retrievable for the period in which the organization expects to investigate or restore a release.

Periodically select an older package and attempt the backward walk without asking the original engineer for help. Record broken references, access problems and results that cannot be interpreted under the current tooling. Restoration exercises often reveal dependencies that a static list missed. A well-maintained evidence system should make the limits of reconstruction apparent before an incident creates pressure to invent an answer.

### Questions from the review table

**Why retain the source tree if we already have the package?** Incident diagnosis often needs to identify the implementation decision and reproduce a change. An artifact identity alone does not explain its origin.

**Can two targets run the same bytes differently?** Yes. Runtime configuration, dependencies, feature selection and data can differ. Compare the effective environment before assuming a code regression.

**What if the builder reports its own success?** Check the provenance of the report and the runner's independence. The process producing the package should not be the sole authority for every release claim.

**When can an older package return to service?** Verify current data compatibility, permissions and known limitations. A historical pass applied to an earlier environment with a different set of risks.

## 68.8 Handover exercise · A rebuild after verification

The incoming team receives a short report of a rebuild after verification. It also receives the output of ArtifactLineage, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the immutable package selected by the runner. Prevent promotion of a new artifact under an old result. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the independently recorded identity of the tested artifact. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a policy override at one desk. Also consider a mutable dependency unavailable during reconstruction. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on an immutable artifact store and independently recorded build metadata. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `VERIFIED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `baseline implement package attest rebuild` | `baseline implement package attest promote` |
| Distinguishing fact | The release job rebuilds the reader and produces different bytes | The release service selects the verified package for the pilot desk |
| Result if established | UNBOUND | DEPLOYED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `UNBOUND`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Check the target and environment configuration separately. The same code can behave differently under another policy profile.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `rebuild` followed by `promote` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `baseline implement package attest rebuild`. Expect `UNBOUND`. Then start a fresh instance and supply `baseline implement package attest promote`. Expect `DEPLOYED`. Both paths arrive at `VERIFIED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that operations selects the previous verified object and records a new deployment. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the build engineer. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 68.9 BMAD workshop · Linking an installed package to a reviewed requirement

Give the release story two package references with the same version label and different content identities. Require the reviewer to point to the artifact actually tested. The definition of completion includes a receipt identifying what reached the target. In an upgrade rehearsal, deliberately change the package selected by the delivery job. A complete story can still contain a failing release decision, which is exactly the distinction the adapter must preserve.

Use the [decision record](../code/chapter-68/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a mutable dependency unavailable during reconstruction. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 68.10 The build that cannot be reproduced

Ravi finds the exact deployed package and verifies that it matches the recorded promotion. Rebuilding the same source today produces a different result. The incident team now has two questions. Did the original release process deploy its tested artifact? Can the team reproduce that artifact from the recorded inputs today?

A successful answer to the first question can coexist with a failure of the second. Build timestamps, file ordering, platform differences and changes in resolved dependencies can all affect output. Inspect the differences before deciding how significant they are. A changed dependency deserves a different response from an embedded generation timestamp, although either can change the package identity.

Create a controlled reconstruction environment. Recover the build instructions, toolchain, dependency references and relevant environment settings. Compare the reconstructed output with the archived package. If exact reproducibility is a project goal, agree on the scope of the comparison and the handling of separately generated signatures and metadata. Preserve the findings alongside the original build record.

The release decision should remain attached to what the runner actually observed. An engineer who rebuilds a package for convenience creates another candidate when the bytes change. Promote the archived verified object when permitted, or establish evidence for the replacement. A persuasive explanation of the difference is useful during review without being equivalent to testing the replacement.

Finally give the investigator a package from a different release with the same user-visible label. Ask them to identify the single observation that disqualifies it. A release process that answers this question quickly has given its operators something valuable. It has made the identity of the software independent of the label people happen to remember.

[← Chapter 67](chapter-67.md) · [Contents](contents.md) · [Chapter 69 →](chapter-69.md)
