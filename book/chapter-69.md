# Chapter 69 · Designing a Versioned Extension Contract and a Safe Failure Path

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIII · Enterprise Integrations and Advanced Extensibility

[← Chapter 68](chapter-68.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-69/README.md) · [Chapter 70 →](chapter-70.md)

## 69.1 Running a mandatory review extension inside a host

A small review extension used to print a list of concerns. Its author adds a progress message before the list. The host now receives a friendly greeting where it expects a decision. The desk is left waiting while two teams debate which component broke.

Treat the boundary between host and extension as a product interface. Agree on the supported contract version, request identity, result vocabulary, time budget and failure response. Keep progress on a separate diagnostic channel. A required reviewer that cannot answer leaves work on hold. An advisory extension can have another policy if its absence is made visible.

**The design problem.** Decide what evidence would allow the framework maintainer to defend a decision about a required review adapter with a typed result. Be ready to explain why the design rules out an arbitrary executable selected by an unreviewed change. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 69.2 What exactly crossed the process boundary?

The host sends a request identity, a contract version, a candidate reference and a deadline. The extension replies with the same identity and version, a disposition and a bounded list of findings. A useful finding identifies the affected requirement, a reproducible witness and a reason. A progress message is useful to a person watching the process. It belongs on a diagnostic channel.

Consider three responses. The first returns a clean decision for the wrong request. The second returns a valid finding and an unsuccessful process status that the contract reserves for execution errors. The third returns a clean decision after the deadline. None establishes a timely answer for the current request. Agree on how to retain diagnostics without accepting a late or ambiguous result.

### Make negotiation testable

A host supporting versions 1 and 2 meets an extension supporting 2 and 3. Select 2 under a highest-common-version policy. Now remove version 2 from the host. There is no supported intersection. A string comparison of version labels is a poor substitute for an explicit compatibility declaration. Record which optional fields can be ignored and which new obligations require a different contract.

### A timeout has two sides

The caller can stop waiting long before the operating system has stopped the extension and its children. A worker may still hold a file lock or be attempting a remote operation. Give inspection extensions a read-only view wherever practical. Bound output, execution time and concurrent launches. Separate execution identities from retry identities and quarantine results from abandoned attempts.

Decide in advance who can disable a faulty plugin. Disabling an optional spelling suggestion may be a routine maintenance action. Removing a required tenant review changes the release policy. The host should report that obligation as unresolved until an independently approved alternative supplies it.

## 69.3 Read the decision as a sequence of facts

![Running a mandatory review extension inside a host](images/chapter-69/decision.png)

*Figure 69.1 · Running a mandatory review extension inside a host.* [Editable Mermaid source](images/chapter-69/decision.mmd)

Read the arrows from `IDLE`. An event in this diagram is a claim that something has been established. For example, the label `timeout` stands for a specific observation. The required reviewer exceeds the allotted time. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs an isolated runner with resource limits and controlled cancellation.

### Field note · What a host should do with two replies

A reviewer emits a clean result and then discovers a blocking finding during shutdown. It writes a second result on the same channel. Taking the first message could approve a defect. Taking the last would make the meaning depend on an ordering the protocol never defined.

For the classroom adapter, require exactly one result for each request. Buffer a bounded response, confirm that the process completed under the agreed status convention, then parse one complete value. Reject trailing records. A streaming protocol would need its own explicit completion event and rules for partial results.

Give the host three fixtures. One contains a single verdict with a trailing newline. One contains two complete verdicts. The third contains half a verdict followed by an otherwise successful process exit. Only the first is usable. Keep routine progress on the diagnostic stream so an engineer can still investigate a slow run. This test tells us more about the integration than running a hundred well-behaved extensions against the same host.

### Predict the branch

Follow `discover negotiate start` to `RUNNING`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The required reviewer exceeds the allotted time.
2. The process returns success with an invalid response body.

The first observation calls for `HELD`. Stop waiting for a verdict, arrange cancellation and prevent late output from becoming the current answer. Check for leftover effects. The second calls for `HELD`. Validate the request identity and closed result vocabulary. A process exit code cannot supply a missing decision. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 69.4 A guided review of the decision table

### C01 · The host finds an approved descriptor for the review adapter

Resolve the executable from a trusted catalog. Inspect the requested capabilities before granting access to the project.

Give the first event its own acceptance check. Before `discover` the instance is at `IDLE`. Afterwards it should be possible to show why it moved to `FOUND`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `finding`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The plugin requires a contract version the host cannot interpret

Stop before launch and report both versions. A permissive fallback could reinterpret a refusal as an empty result.

Read the example twice, once as the author and once as the framework maintainer. The author can point to the line mapping `FOUND` and `incompatible` to `HELD`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `incompatible`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · Both sides select a supported contract and approved capability set

Persist the negotiated version with the request. A plugin update between discovery and launch should require a new comparison.

Imagine a handover immediately before the last event. A colleague has recorded `FOUND` and the intended next action. Should the incoming engineer supply `negotiate`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `discover` and check the intermediate state. Then replay `discover negotiate` in a fresh process and compare the result with `READY`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · The host launches the adapter with a bounded request

Supply only the reviewed input and a deadline. Send progress to a diagnostic stream that cannot corrupt the response.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `discover negotiate start start`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The required reviewer exceeds the allotted time

Stop waiting for a verdict, arrange cancellation and prevent late output from becoming the current answer. Check for leftover effects.

Put a breakpoint immediately before the transition out of `RUNNING`. Change only the final input from `timeout` to `discover`. The control reaches `HELD` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `HELD` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The process returns success with an invalid response body

Validate the request identity and closed result vocabulary. A process exit code cannot supply a missing decision.

At this point in the exercise, introduce a second instance. Give the first one `discover negotiate start` and prepare the same prefix for a different subject. Deliver `malformed` to the second instance only. The first must remain at `RUNNING` while the second reaches `HELD`. The unequal results make accidental sharing easy to see.

### C07 · The response identifies a reproducible policy violation

Preserve the finding and its witness. Route the defect to the change author rather than treating it as runner downtime.

Place this decision on a review card with the destination covered. The claim is that `finding` can be consumed at `RUNNING`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `BLOCKED` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The response is complete and contains no blocking findings

Make the result available to the reviewer alongside scope and timing. Further approvals remain independent of the adapter.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `REVIEW`. In particular, consider a child process continuing after its caller times out. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `discover negotiate start`, the last established position is `RUNNING`. An operator may suspect that `clean` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 69.5 Java workshop · ExtensionHost

Open `code/chapter-69` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `IDLE`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | discover | FOUND | The host finds an approved descriptor for the review adapter |
| C02 | discover incompatible | HELD | The plugin requires a contract version the host cannot interpret |
| C03 | discover negotiate | READY | Both sides select a supported contract and approved capability set |
| C04 | discover negotiate start | RUNNING | The host launches the adapter with a bounded request |
| C05 | discover negotiate start timeout | HELD | The required reviewer exceeds the allotted time |
| C06 | discover negotiate start malformed | HELD | The process returns success with an invalid response body |
| C07 | discover negotiate start finding | BLOCKED | The response identifies a reproducible policy violation |
| C08 | discover negotiate start clean | REVIEW | The response is complete and contains no blocking findings |
| C09 | clean | INVALID | No clean transition from IDLE |
| C10 | discover negotiate start clean timeout | INVALID | No timeout transition from REVIEW |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-69/starter/ExtensionHost.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
FAIL C05 expected HELD, saw RUNNING
PASS C06
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C05. Before the last event the program should be at `RUNNING`. The test then supplies `timeout` and expects `HELD`. The starter preserves `RUNNING`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\ExtensionHost.java discover negotiate start timeout
$LASTEXITCODE
java .\completed\ExtensionHost.java discover negotiate start timeout
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for ExtensionHost. Explain the first point at which C05 diverges. Predict the effect of adding `clean` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The required reviewer exceeds the allotted time. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ExtensionHost.java`. Find the branch selected by `RUNNING/timeout`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class ExtensionHost {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "IDLE";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "IDLE/discover" -> "FOUND";
                case "FOUND/incompatible" -> "HELD";
                case "FOUND/negotiate" -> "READY";
                case "READY/start" -> "RUNNING";
                case "RUNNING/timeout" -> "HELD";
                case "RUNNING/malformed" -> "HELD";
                case "RUNNING/finding" -> "BLOCKED";
                case "RUNNING/clean" -> "REVIEW";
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

Append `clean` to C05. The correct history now ends at `INVALID`. The defective reader produces `REVIEW`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 63, failures = 0`. The extended suite exposes 1 discrepancies in the starter. The [test reader](../code/chapter-69/tests/Checks.java) and [extended suite](../code/chapter-69/tests/Explore.java) are complete Java programs in the project.

## 69.6 Transition coverage and its limits

The exercise has 7 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 7 times 9, or 63 combinations. There are 8 declared transitions. The remaining 55 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| IDLE | the initial position | `discover` | 8 |
| FOUND | `discover` | `incompatible`, `negotiate` | 7 |
| HELD | `discover incompatible` | None | 9 |
| READY | `discover negotiate` | `start` | 8 |
| RUNNING | `discover negotiate start` | `timeout`, `malformed`, `finding`, `clean` | 5 |
| BLOCKED | `discover negotiate start finding` | None | 9 |
| REVIEW | `discover negotiate start clean` | None | 9 |

Look at `BLOCKED`. One way to get there is `discover negotiate start finding`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `IDLE`, `FOUND`, `READY`, `RUNNING`, `BLOCKED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-69/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the framework maintainer to invent an independent case before consulting the [decision notes](../code/chapter-69/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `IDLE` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · discover | `incompatible` | INVALID | HELD |
| C03 | 1 · discover | `negotiate` | INVALID | READY |
| C04 | 1 · discover | `negotiate start` | INVALID | RUNNING |
| C05 | 1 · discover | `negotiate start timeout` | INVALID | HELD |
| C06 | 1 · discover | `negotiate start malformed` | INVALID | HELD |
| C07 | 1 · discover | `negotiate start finding` | INVALID | BLOCKED |
| C08 | 1 · discover | `negotiate start clean` | INVALID | REVIEW |
| C08 | 4 · clean | `discover negotiate start` | RUNNING | REVIEW |

Across the 23 single omissions from 7 histories, 16 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `clean` at position 4 leaves `discover negotiate start`. The reader reports `RUNNING` instead of `REVIEW`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to ExtensionHost. To establish whether an operation really occurred, consult the authority that produced the event.

## 69.7 Break the adapter without breaking the host

### Design the first compatibility suite

Prepare a tiny substitute process that returns a known response, then vary one behavior at a time. Emit a second response, omit the request identifier, include a diagnostic before the machine-readable result and produce an oversized finding. For each case, predict whether the host should classify the result as invalid, incomplete or a legitimate refusal.

A particularly useful negative control sends a clean response for the immediately preceding request. All fields can be well formed. Only the correlation check distinguishes this reply from a current answer. Repeat the exercise after cancelling an attempt and starting another one for the same candidate. The logical review may be unchanged while the execution identity differs.

### Preserve a useful failure record

An operator investigating a broken adapter needs the host version, adapter identity, selected protocol, elapsed time, response category and a safe diagnostic excerpt. Bound and sanitize the excerpt before storing it. A plugin may inadvertently echo source material or environment details into a diagnostic stream.

A reviewer deciding whether to approve the candidate needs a different explanation. State that the required review did not complete, identify the owner of the repair and give the next permitted action. Redirecting a page of execution details to a product reviewer rarely helps them make that decision.

### Questions from the review table

**Does a zero exit status establish a clean review?** Parse and validate the bounded response first. A program can exit normally after emitting a malformed or unrelated result.

**Can the host share one deadline across retries?** Give the logical review a total budget and allocate attempts within it. Resetting the full budget after every timeout can defeat the caller's scheduling contract.

**What if a plugin adds an optional explanation?** The host can ignore it only when the negotiated contract permits that extension and the field carries no decision-changing obligation.

**Which failure belongs to the change author?** A reproducible blocking finding concerns the proposed change. A missing runtime or incompatible protocol belongs to the integration owner until the actual review can run.

## 69.8 Handover exercise · A late response from an abandoned attempt

The incoming team receives a short report of a late response from an abandoned attempt. It also receives the output of ExtensionHost, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the ability to inspect the failed review. Prevent reuse of an unverifiable result. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the selected contract and unique request identity. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is an orphaned worker still writing diagnostics. Also consider a child process continuing after its caller times out. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on an isolated runner with resource limits and controlled cancellation. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `RUNNING` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `discover negotiate start finding` | `discover negotiate start clean` |
| Distinguishing fact | The response identifies a reproducible policy violation | The response is complete and contains no blocking findings |
| Result if established | BLOCKED | REVIEW |

With only the shared prefix, neither final event has been established. The reviewer may prefer `BLOCKED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Make the result available to the reviewer alongside scope and timing. Further approvals remain independent of the adapter.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `finding` followed by `clean` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `discover negotiate start timeout`. Expect `HELD`. Then start a fresh instance and supply `discover negotiate start finding`. Expect `BLOCKED`. Both paths arrive at `RUNNING` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the release owner restores the previously verified extension version. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the framework maintainer. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 69.9 GSD workshop · Running a mandatory review extension inside a host

Adapt the Chapter 42 external review pattern with a test double that sends an old request identity. Give the phase two expected failure categories, an unavailable reviewer and a legitimate blocking finding. Route the first to the integration owner and the second to the author. Verify that both stop the required phase and that the retained evidence explains different repairs. Repeat with a valid result to rule out a host that always blocks.

Use the [decision record](../code/chapter-69/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a child process continuing after its caller times out. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 69.10 Keep the old reader in the compatibility suite

The plugin team wants to add severity to each finding. Existing consumers recognize a simple blocking verdict. If the new field merely helps display a finding, an older reader might safely ignore it under the negotiated contract. If the field now determines whether the finding blocks release, ignoring it changes behavior.

Create two fixtures with identical descriptions and different severities. Ask the old host to interpret them. If both receive the same disposition while the new contract requires different decisions, the feature changes the public meaning of the response. Require a compatible host or retain an explicit disposition that older consumers already understand.

Do the same experiment in reverse. An updated host receives a finding from an older extension without the new field. Assigning a low severity by default could make a previously mandatory refusal disappear. Preserve the older interpretation under its negotiated version or reject the pairing. Do not infer a new business decision from a missing field.

At the next release, add one fixture that represents a future unknown severity. A closed vocabulary requires an explicit response to that value. A helpful diagnostic can tell the operator which component needs an update while withholding an unsupported decision.

A small compatibility corpus built this way becomes an executable account of the team's promises to consumers. It is especially useful when plugin authors and host maintainers work on different schedules. Each can test a proposed change against the other side's accepted examples before agreeing to ship.

The following part turns that habit into a broader evaluation discipline. Its starting point is a deceptively simple question. Would the current examples actually notice if one important rule changed?

[← Chapter 68](chapter-68.md) · [Contents](contents.md) · [Chapter 70 →](chapter-70.md)
