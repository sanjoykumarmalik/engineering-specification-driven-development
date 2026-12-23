# Chapter 77 · Building Adapters for BMAD, GSD, OpenSpec and Spec Kit

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XV · Building an Enterprise SDD Framework

[← Chapter 76](chapter-76.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-77/README.md) · [Chapter 78 →](chapter-78.md)

## 77.1 Translating local artifacts into a common review request

A migration report says all forty stories were converted. In one of them the phrase must never display became a general note under background. Every heading survived. The prohibition no longer reached the checks that decide whether a change is ready.

Treat each adapter as a translator with a declared loss policy. Preserve source location, revision, requirement identity, polarity, observable outcome and authority. A canonical record should carry what downstream decisions actually need. Keep the source document for context the shared representation cannot express.

**The design problem.** Decide what evidence would allow the adapter author to defend a decision about a reviewed requirement and one positive and one negative witness. Be ready to explain why the design rules out an unreviewed prose summary promoted to policy. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 77.2 A translation can be valid and still be wrong

Take a requirement that forbids revealing another tenant's reference. In a story the refusal might appear in an acceptance example. In a phase plan it may appear as a verification step. In a requirement delta it belongs in the changed behavior. In a feature document it can be attached to a user story. The sentence has a different location in each artifact, but the obligation is the same.

A useful normalized record carries a source identifier, a decision key, the actor and scope, the condition, the forbidden effect and a binding to an executable witness. A mapping that preserves only the requirement title loses the fact that the example is a refusal. A mapping that preserves only the word denied loses the condition that made denial necessary.

### Choose a deliberately narrow adapter

The companion project supplies four Markdown supplements written for this book. Each places two explicit binding records on lines beginning with the word Binding. A common Java reader converts those lines to Chapter 53's register notation and invokes its independent checker. This is an integration through a local convention. It does not parse arbitrary native framework documents or establish compatibility with every upstream release.

Why use a supplement? An engineer can inspect a four-column binding and decide whether it matches the source. A fully automatic translation from free prose may introduce ambiguity. A small intermediate convention moves that ambiguity into an explicit editorial decision. Its cost is keeping the supplement current as the underlying story changes.

### Execute the loss test

Reverse the positive and negative IDs for R1 while retaining every heading. The reader still obtains a well-formed record. The independent checker refuses it. Next change a sentence in the source without touching the binding. This second defect escapes the little reader. A production adapter should bind the supplement to an exact source revision and send semantic changes back to a reviewer. Document which losses are automatically detected and which still require human judgment.

## 77.3 Read the decision as a sequence of facts

![Translating local artifacts into a common review request](images/chapter-77/decision.png)

*Figure 77.1 · Translating local artifacts into a common review request.* [Editable Mermaid source](images/chapter-77/decision.mmd)

Read the arrows from `SOURCE`. An event in this diagram is a claim that something has been established. For example, the label `loss` stands for a specific observation. A source qualification cannot be represented by the target. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs pinned source examples and independently approved canonical fixtures.

### Field note · What survives a round trip?

A team wants to turn each canonical record back into a native story. The proposed reader carries two witness IDs and the requirement key. The original story also contains the person entitled to withdraw, the reason for the rule and an exception during a scheduled migration.

Try reconstructing the story from just the three identifiers. Two different stories can produce the same record, so the reverse transformation cannot decide which original text to return. A model may supply fluent missing details that sound plausible. Those additions are new proposals requiring review.

For a display-only application, a narrow projection can be exactly right. Keep a reference to the approved source and present the normalized bindings as an index. For an editing application, preserve additional structure or route edits back to the native source and regenerate the shared view. The right test depends on which direction the integration promises. A successful import by itself establishes nothing about editing and export.

### Predict the branch

Follow `identify parse` to `EXTRACTED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. Two clauses claim the same requirement identity.
2. The adapter creates a shared record with explicit polarity.

The first observation calls for `REJECTED`. Report both locations and request a human decision. Last-write-wins would make document order determine policy. The second calls for `MAPPED`. Preserve the distinction between a prohibition and the successful test that demonstrates it. Keep positive and negative bindings ordered. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 77.4 A guided review of the decision table

### C01 · The adapter recognizes a supported artifact family and version

Choose the mapping deliberately. A familiar filename alone is weak evidence of the format that produced it.

Give the first event its own acceptance check. Before `identify` the instance is at `SOURCE`. Afterwards it should be possible to show why it moved to `KNOWN`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `loss`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The reader finds a requirement, its source span and two observations

Retain source anchors and revision identity. Reordering a document should not silently bind an observation to its neighbor.

Read the example twice, once as the author and once as the adapter author. The author can point to the line mapping `KNOWN` and `parse` to `EXTRACTED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `parse`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · Two clauses claim the same requirement identity

Report both locations and request a human decision. Last-write-wins would make document order determine policy.

Imagine a handover immediately before the last event. A colleague has recorded `EXTRACTED` and the intended next action. Should the incoming engineer supply `ambiguous`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `identify parse` and check the intermediate state. Then replay `identify parse ambiguous` in a fresh process and compare the result with `REJECTED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · The adapter creates a shared record with explicit polarity

Preserve the distinction between a prohibition and the successful test that demonstrates it. Keep positive and negative bindings ordered.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `identify parse map map`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · A source qualification cannot be represented by the target

Reject a material omission even when the target schema validates. Include the affected source location in the diagnostic.

Put a breakpoint immediately before the transition out of `MAPPED`. Change only the final input from `loss` to `map`. The control reaches `REJECTED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `REJECTED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The normalized record agrees with the reviewed golden fixture

Compare meaning-bearing fields and preserve original provenance separately. Byte-for-byte equality across formats is rarely the right goal.

At this point in the exercise, introduce a second instance. Give the first one `identify parse map` and prepare the same prefix for a different subject. Deliver `compare` to the second instance only. The first must remain at `MAPPED` while the second reaches `CHECKED`. The unequal results make accidental sharing easy to see.

### C07 · The host accepts a versioned review request

Make repeated conversion deterministic for the same source, adapter and policy. Keep timestamps outside the canonical decision content.

Place this decision on a review card with the destination covered. The claim is that `emit` can be consumed at `CHECKED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `READY` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · A changed adapter revises the interpretation of refusals

Replay both valid and deliberately inverted examples before carrying old evidence into the new interpretation.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `STALE`. In particular, consider a new upstream template changing the meaning of a section. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `identify parse map compare emit`, the last established position is `READY`. An operator may suspect that `upgrade` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 77.5 Java workshop · AdapterContract

Open `code/chapter-77` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `SOURCE`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | identify | KNOWN | The adapter recognizes a supported artifact family and version |
| C02 | identify parse | EXTRACTED | The reader finds a requirement, its source span and two observations |
| C03 | identify parse ambiguous | REJECTED | Two clauses claim the same requirement identity |
| C04 | identify parse map | MAPPED | The adapter creates a shared record with explicit polarity |
| C05 | identify parse map loss | REJECTED | A source qualification cannot be represented by the target |
| C06 | identify parse map compare | CHECKED | The normalized record agrees with the reviewed golden fixture |
| C07 | identify parse map compare emit | READY | The host accepts a versioned review request |
| C08 | identify parse map compare emit upgrade | STALE | A changed adapter revises the interpretation of refusals |
| C09 | ambiguous | INVALID | No ambiguous transition from SOURCE |
| C10 | identify parse map compare emit upgrade upgrade | INVALID | No upgrade transition from STALE |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-77/starter/AdapterContract.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
FAIL C05 expected REJECTED, saw MAPPED
PASS C06
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C05. Before the last event the program should be at `MAPPED`. The test then supplies `loss` and expects `REJECTED`. The starter preserves `MAPPED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\AdapterContract.java identify parse map loss
$LASTEXITCODE
java .\completed\AdapterContract.java identify parse map loss
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for AdapterContract. Explain the first point at which C05 diverges. Predict the effect of adding `compare` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** A source qualification cannot be represented by the target. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/AdapterContract.java`. Find the branch selected by `MAPPED/loss`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class AdapterContract {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "SOURCE";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "SOURCE/identify" -> "KNOWN";
                case "KNOWN/parse" -> "EXTRACTED";
                case "EXTRACTED/ambiguous" -> "REJECTED";
                case "EXTRACTED/map" -> "MAPPED";
                case "MAPPED/loss" -> "REJECTED";
                case "MAPPED/compare" -> "CHECKED";
                case "CHECKED/emit" -> "READY";
                case "READY/upgrade" -> "STALE";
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

Append `compare` to C05. The correct history now ends at `INVALID`. The defective reader produces `CHECKED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 72, failures = 0`. The extended suite exposes 1 discrepancies in the starter. The [test reader](../code/chapter-77/tests/Checks.java) and [extended suite](../code/chapter-77/tests/Explore.java) are complete Java programs in the project.

## 77.6 Transition coverage and its limits

The exercise has 8 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 8 times 9, or 72 combinations. There are 8 declared transitions. The remaining 64 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| SOURCE | the initial position | `identify` | 8 |
| KNOWN | `identify` | `parse` | 8 |
| EXTRACTED | `identify parse` | `ambiguous`, `map` | 7 |
| REJECTED | `identify parse ambiguous` | None | 9 |
| MAPPED | `identify parse map` | `loss`, `compare` | 7 |
| CHECKED | `identify parse map compare` | `emit` | 8 |
| READY | `identify parse map compare emit` | `upgrade` | 8 |
| STALE | `identify parse map compare emit upgrade` | None | 9 |

Look at `STALE`. One way to get there is `identify parse map compare emit upgrade`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `SOURCE`, `KNOWN`, `EXTRACTED`, `MAPPED`, `CHECKED`, `READY`, `STALE`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-77/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the adapter author to invent an independent case before consulting the [decision notes](../code/chapter-77/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `SOURCE` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · identify | `parse` | INVALID | EXTRACTED |
| C03 | 1 · identify | `parse ambiguous` | INVALID | REJECTED |
| C04 | 1 · identify | `parse map` | INVALID | MAPPED |
| C05 | 1 · identify | `parse map loss` | INVALID | REJECTED |
| C06 | 1 · identify | `parse map compare` | INVALID | CHECKED |
| C07 | 1 · identify | `parse map compare emit` | INVALID | READY |
| C08 | 1 · identify | `parse map compare emit upgrade` | INVALID | STALE |
| C08 | 6 · upgrade | `identify parse map compare emit` | READY | STALE |

Across the 27 single omissions from 7 histories, 20 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `upgrade` at position 6 leaves `identify parse map compare emit`. The reader reports `READY` instead of `STALE`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to AdapterContract. To establish whether an operation really occurred, consult the authority that produced the event.

## 77.7 The local reader

[Bridge.java](../code/chapter-77/workshop/Bridge.java)

```java
import java.nio.file.*;
import java.util.*;

public final class Bridge {
    record Review(String requirement, String positive, String negative) {}
    static Map<String,Review> read(Path file) throws Exception {
        var result = new TreeMap<String,Review>();
        for (String row : Files.readAllLines(file)) {
            if (!row.startsWith("Binding ")) continue;
            var p = row.split(" ",-1);
            if (p.length!=4 || !p[1].matches("R[12]") ||
                !p[2].matches("[A-D]") || !p[3].matches("[A-D]"))
                throw new IllegalArgumentException("Malformed binding");
            if (result.putIfAbsent(p[1],new Review(p[1],p[2],p[3]))!=null)
                throw new IllegalArgumentException("Duplicate requirement");
        }
        return result;
    }
    public static void main(String[] args) throws Exception {
        var rows = read(Path.of(args[0]));
        var tokens = rows.values().stream()
            .map(r -> String.join("/",r.requirement(),r.positive(),r.negative())).toList();
        var record = String.join(" ",tokens);
        String result = WitnessCheck.run(record);
        System.out.println(record);
        System.out.println(result);
        if (!result.equals("MATCH")) System.exit(1);
    }
}
```

The [capstone runner](../code/chapter-80/scripts/capstone.ps1) compiles this reader with WitnessCheck. It expects four matches and one WRONG R1.

## 77.8 Decide what the common record must preserve

### Write an adapter acceptance contract

Begin with a small set of positive fixtures. For each framework, identify the approved source revision and attach the local binding supplement. Normalize both requirement IDs in a deterministic order. Compare the ordered positive and negative observations with the approved reader. The four outputs should agree for the shared obligation even though the surrounding artifacts have different purposes.

Now change the order of the lines without changing the polarity inside either record. The canonical output should remain stable. Swap the two witness fields within R1 and expect a refusal. Remove R2 and expect an incomplete register. Repeat R1 and require an explicit duplicate error. These examples distinguish record ordering from the meaning of fields inside each record.

### Find the limit of the convention

The little reader recognizes lines beginning with a fixed prefix anywhere in a file. A Markdown example inside a fenced code block can unintentionally look like a binding. Keep the supplied supplements tightly controlled. For general documents use a parser that understands the relevant structure or a separate machine-readable file with an explicit schema.

A useful migration test creates a perfectly valid story containing a quoted example of the wrong binding. The importer must distinguish the example from an operative assertion. If it cannot, refuse that input and tell the author which form is supported.

### Questions from the review table

**Which source should win if the supplement contradicts the story?** Stop conversion and obtain an editorial decision. A syntactically valid supplement cannot override a reviewed requirement simply by being easier to parse.

**How should the importer handle a renamed heading?** Prefer an explicit stable identity or reviewed alias. Confirm that the underlying decision still has the same meaning.

**Can the destination generate the original document again?** Only if the representation deliberately preserves every relevant detail. North retains the source separately and makes no claim of lossless document reconstruction.

**Does matching two witness pairs prove the entire story is covered?** No. The classroom mapping covers the selected decisions and leaves site isolation and UI behavior to separate checks.

## 77.9 Handover exercise · A valid translation with reversed witness order

The incoming team receives a short report of a valid translation with reversed witness order. It also receives the output of AdapterContract, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve access to the original source and mapping version. Prevent silent acceptance of a meaning-changing translation. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the source span and independently approved binding. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is an upstream author removing a qualification. Also consider a new upstream template changing the meaning of a section. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on pinned source examples and independently approved canonical fixtures. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `MAPPED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `identify parse map loss` | `identify parse map compare` |
| Distinguishing fact | A source qualification cannot be represented by the target | The normalized record agrees with the reviewed golden fixture |
| Result if established | REJECTED | CHECKED |

With only the shared prefix, neither final event has been established. The reviewer may prefer `REJECTED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Compare meaning-bearing fields and preserve original provenance separately. Byte-for-byte equality across formats is rarely the right goal.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `loss` followed by `compare` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `identify parse map loss`. Expect `REJECTED`. Then start a fresh instance and supply `identify parse map compare`. Expect `CHECKED`. Both paths arrive at `MAPPED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that a reviewer compares the source with the last working adapter output. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the adapter author. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 77.10 BMAD workshop · Translating local artifacts into a common review request

Place the binding supplement beside a reviewed story and have the author explain which assertion establishes each negative outcome. Swap the two witnesses for the first clause. The story can remain perfectly readable while the canonical record fails. Preserve the actual failure as evidence for the extension. Add a second story with a qualification that the current register cannot represent and document why that translation requires human intervention.

Use the [decision record](../code/chapter-77/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a new upstream template changing the meaning of a section. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 77.11 Retaining the source of a refusal

The desk lead changes the wording of R1. It now applies to an invitation withdrawn by the current owner and to one withdrawn through an authorized support process. The two witness IDs in the supplement still match the old catalog. Every converter continues to produce the same satisfying result.

Does that establish the new behavior? The original withdrawal example checks a final status. It says nothing about who was entitled to cause the withdrawal. The updated requirement introduces an authority question that belongs at a different observation point. Preserve the display example and add a separate decision about which actors may change the offer.

This is the point at which a canonical model can help or hurt. If the shared representation supports only a positive and a negative example per display requirement, forcing the new authority question into the existing pair will hide either the actor condition or the original display outcome. Add another requirement identity and an appropriate checker. Version the expanded register and migrate its consumers deliberately.

A useful editorial practice is to write a short loss statement for each adapter. The statement names the source properties preserved by the transformation, properties available only through the original document and properties that force conversion to stop. A reviewer can compare that statement with an unusual source artifact before trusting the normalized output.

The ability to explain a failed translation is part of an adapter's usefulness. A clear rejection pointing to the missing authority clause lets an engineer fix the model. Silent conversion leaves the team with a beautiful report and an obligation nobody will implement. The following chapter packages the converter alongside the consumers that depend on its meaning.

[← Chapter 76](chapter-76.md) · [Contents](contents.md) · [Chapter 78 →](chapter-78.md)
