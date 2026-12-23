# Chapter 63 · Controlling Sensitive Context in AI-Assisted Development

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XII · Enterprise Architecture, Governance and Security

[← Chapter 62](chapter-62.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-63/README.md) · [Chapter 64 →](chapter-64.md)

## 63.1 Preparing a support example for Claude Code

A supervisor sends a screenshot to explain a confusing message. The useful detail occupies one line. The rest contains other workers' names, an internal link and a note about an absence. Pasting the entire image into a development conversation would answer the engineer's question and distribute several facts the engineer never needed.

Begin with the engineering question. For this defect the assistant needs two people with the same first initial, a pending offer and an expected sentence. Synthetic actors reproduce the ambiguity. Context selection is an information release decision. It covers attachments, filenames, generated traces and tool results as well as the paragraph somebody types.

**The design problem.** Decide what evidence would allow the data steward to defend a decision about a synthetic reproduction of an ambiguous reminder. Be ready to explain why the design rules out a live support attachment with personal details. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 63.2 Preserve the cause while replacing the data

The original report says two names beginning with M appear as one initial. A well-meaning engineer substitutes Alice and Bob. The assistant produces a clean example in which A and B are distinct. The team concludes that the defect cannot be reproduced.

Treat anonymization for a development example as an experiment. First write the property that must survive the substitution. Here the strings must differ, their first visible initials must agree, and the owner and invitee must exchange roles in a second example. Then generate fictional names and run both examples locally. The result should expose the original ambiguity without sharing the names that happened to reveal it.

### Trace the whole context

A coding session can involve a working directory, project instructions, a selected file, automatic build output and responses from connected tools. A reviewer looking only at the text entered in the chat box will miss much of the available material. For this exercise make a fresh directory containing the two synthetic fixtures and the formatter under test. Inspect the files, use an approved environment and omit the customer repository entirely.

Consider a second change. The assistant wants to compare the fixture with a production trace. The local task was to distinguish two display strings. The proposed retrieval expands both purpose and access. Stop at that boundary and ask whether the extra evidence is necessary. An authorized investigator might compare behavior inside the support environment and return a synthetic counterexample without moving the original trace.

A response can add facts that were absent from the prompt. If a generated incident report claims that a named worker accepted an offer, verify that claim independently before anyone acts on it. The synthetic exercise proves something about the formatter. It has no standing as a record of an actual employee's behavior.

A practical acceptance test gives the reviewer a synthetic error log containing a deliberately unnecessary field. Ask the reviewer to identify where that field would leave the staging area. If the answer depends on remembering to remove it by hand every time, reduce the source material at collection.

## 63.3 Read the decision as a sequence of facts

![Preparing a support example for Claude Code](images/chapter-63/decision.png)

*Figure 63.1 · Preparing a support example for Claude Code.* [Editable Mermaid source](images/chapter-63/decision.mmd)

Read the arrows from `RAW`. An event in this diagram is a claim that something has been established. For example, the label `append` stands for a specific observation. A colleague adds a raw stack trace after review. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs an approved input staging area and destination registry.

### Field note · A clean example with a dirty filename

Anika replaces the customer names in a trace and saves the result under the original support directory. Her terminal prints the full path above the sanitized output. The last directory component contains a customer name and an incident number. The review covered the file body. The transcript includes something else.

For a rehearsal, use a fictional sentinel such as TRAINING-ONLY-407 in a folder name. Prepare two bundles from the same synthetic reproduction. In one, capture the whole terminal session. In the other, export just the selected assertions from a neutral directory. Search both for the sentinel and identify the step that introduced it.

A search for one token is a diagnostic aid. Passing that search gives no general assurance that a bundle is safe to share. Its value is the observation that the preparation process can carry information through an unexpected channel. Repair that process, then ask a second person to reproduce the formatter defect from the smaller bundle without knowing the original path.

### Predict the branch

Follow `inventory` to `LISTED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The reproduction depends on an unapproved private attachment.
2. Two fictional supervisors reproduce the shared initial.

The first observation calls for `LOCAL`. Keep the original inside its authorized support boundary. Request a controlled investigation if a synthetic substitute cannot reproduce the problem. The second calls for `DRAFT`. Preserve relationships that trigger the defect and replace unnecessary identifiers. A random name change that removes the common initial defeats the experiment. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 63.4 A guided review of the decision table

### C01 · A support report contains text, an image and a linked trace

Inventory every channel. Record the owner and intended purpose of each item before copying any content into a development workspace.

Give the first event its own acceptance check. Before `inventory` the instance is at `RAW`. Afterwards it should be possible to show why it moved to `LISTED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `rebuild`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The reproduction depends on an unapproved private attachment

Keep the original inside its authorized support boundary. Request a controlled investigation if a synthetic substitute cannot reproduce the problem.

Read the example twice, once as the author and once as the data steward. The author can point to the line mapping `LISTED` and `restricted` to `LOCAL`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `restricted`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · Two fictional supervisors reproduce the shared initial

Preserve relationships that trigger the defect and replace unnecessary identifiers. A random name change that removes the common initial defeats the experiment.

Imagine a handover immediately before the last event. A colleague has recorded `LISTED` and the intended next action. Should the incoming engineer supply `synthesize`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `inventory` and check the intermediate state. Then replay `inventory synthesize` in a fresh process and compare the result with `DRAFT`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · A reviewer checks the final input and the intended destination

Bind the review to the rendered bytes and approved destination. Check metadata and contextual files as well as visible text.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `inventory synthesize inspect inspect`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · A colleague adds a raw stack trace after review

Treat additions as a new release. Even a familiar file can contain request parameters or information from another case.

Put a breakpoint immediately before the transition out of `CLEARED`. Change only the final input from `append` to `inspect`. The control reaches `DIRTY` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `DIRTY` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The engineer recreates a minimal trace from synthetic inputs

Generate a fresh bundle from an allowlist. Removing one offending line from a large copied log gives weak assurance about the remainder.

At this point in the exercise, introduce a second instance. Give the first one `inventory synthesize inspect append` and prepare the same prefix for a different subject. Deliver `rebuild` to the second instance only. The first must remain at `DIRTY` while the second reaches `DRAFT`. The unequal results make accidental sharing easy to see.

### C07 · The approved example is made available in the permitted workspace

Restrict the assistant's accessible files and tools separately. A reviewed prompt cannot constrain an unrelated connector by itself.

Place this decision on a review card with the destination covered. The claim is that `release` can be consumed at `CLEARED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `SENT` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The response is inspected before inclusion in a public issue

Review output for accidental disclosure and invented details. Apply the project's retention and cleanup procedure to temporary copies.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `FINISHED`. In particular, consider a secondary tool fetching the original attachment. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `inventory synthesize inspect release`, the last established position is `SENT`. An operator may suspect that `review` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 63.5 Java workshop · ContextRelease

Open `code/chapter-63` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `RAW`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | inventory | LISTED | A support report contains text, an image and a linked trace |
| C02 | inventory restricted | LOCAL | The reproduction depends on an unapproved private attachment |
| C03 | inventory synthesize | DRAFT | Two fictional supervisors reproduce the shared initial |
| C04 | inventory synthesize inspect | CLEARED | A reviewer checks the final input and the intended destination |
| C05 | inventory synthesize inspect append | DIRTY | A colleague adds a raw stack trace after review |
| C06 | inventory synthesize inspect append rebuild | DRAFT | The engineer recreates a minimal trace from synthetic inputs |
| C07 | inventory synthesize inspect release | SENT | The approved example is made available in the permitted workspace |
| C08 | inventory synthesize inspect release review | FINISHED | The response is inspected before inclusion in a public issue |
| C09 | append | INVALID | No append transition from RAW |
| C10 | inventory synthesize inspect release review synthesize | INVALID | No synthesize transition from FINISHED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-63/starter/ContextRelease.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
PASS C04
FAIL C05 expected DIRTY, saw CLEARED
FAIL C06 expected DRAFT, saw INVALID
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 2
```

Isolate C05. Before the last event the program should be at `CLEARED`. The test then supplies `append` and expects `DIRTY`. The starter preserves `CLEARED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\ContextRelease.java inventory synthesize inspect append
$LASTEXITCODE
java .\completed\ContextRelease.java inventory synthesize inspect append
$LASTEXITCODE
```

### Ask Claude Code to review the failure

> Read the cases and starter for ContextRelease. Explain the first point at which C05 diverges. Predict the effect of adding `append` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** A colleague adds a raw stack trace after review. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ContextRelease.java`. Find the branch selected by `CLEARED/append`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class ContextRelease {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "RAW";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "RAW/inventory" -> "LISTED";
                case "LISTED/restricted" -> "LOCAL";
                case "LISTED/synthesize" -> "DRAFT";
                case "DRAFT/inspect" -> "CLEARED";
                case "CLEARED/append" -> "DIRTY";
                case "DIRTY/rebuild" -> "DRAFT";
                case "CLEARED/release" -> "SENT";
                case "SENT/review" -> "FINISHED";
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

Append `append` to C05. The correct history now ends at `INVALID`. The defective reader produces `CLEARED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 72, failures = 0`. The extended suite exposes 4 discrepancies in the starter. The [test reader](../code/chapter-63/tests/Checks.java) and [extended suite](../code/chapter-63/tests/Explore.java) are complete Java programs in the project.

## 63.6 Transition coverage and its limits

The exercise has 8 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 8 times 9, or 72 combinations. There are 8 declared transitions. The remaining 64 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| RAW | the initial position | `inventory` | 8 |
| LISTED | `inventory` | `restricted`, `synthesize` | 7 |
| LOCAL | `inventory restricted` | None | 9 |
| DRAFT | `inventory synthesize` | `inspect` | 8 |
| CLEARED | `inventory synthesize inspect` | `append`, `release` | 7 |
| DIRTY | `inventory synthesize inspect append` | `rebuild` | 8 |
| SENT | `inventory synthesize inspect release` | `review` | 8 |
| FINISHED | `inventory synthesize inspect release review` | None | 9 |

Look at `FINISHED`. One way to get there is `inventory synthesize inspect release review`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `RAW`, `LISTED`, `DRAFT`, `CLEARED`, `SENT`, `FINISHED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-63/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the data steward to invent an independent case before consulting the [decision notes](../code/chapter-63/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `RAW` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · inventory | `restricted` | INVALID | LOCAL |
| C03 | 1 · inventory | `synthesize` | INVALID | DRAFT |
| C04 | 1 · inventory | `synthesize inspect` | INVALID | CLEARED |
| C05 | 1 · inventory | `synthesize inspect append` | INVALID | DIRTY |
| C06 | 1 · inventory | `synthesize inspect append rebuild` | INVALID | DRAFT |
| C07 | 1 · inventory | `synthesize inspect release` | INVALID | SENT |
| C08 | 1 · inventory | `synthesize inspect release review` | INVALID | FINISHED |
| C08 | 5 · review | `inventory synthesize inspect release` | SENT | FINISHED |

Across the 25 single omissions from 7 histories, 18 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `review` at position 5 leaves `inventory synthesize inspect release`. The reader reports `SENT` instead of `FINISHED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to ContextRelease. To establish whether an operation really occurred, consult the authority that produced the event.

## 63.7 Inspect an assistant's actual working set

### Build a minimum reproduction by subtraction

Begin with a locally authorized view of the problem and identify the first observable difference between correct and incorrect behavior. In this case the desk cannot tell the owner from the invitee. The date of the absence, the supervisor's phone number and the customer's name contribute nothing to that distinction. Remove them before constructing a development fixture.

Now remove the site. If the ambiguity remains, the site is irrelevant to this particular test. Keep a separate fixture for site collisions. Remove one actor and the defect disappears. Restore the relationship using fictional names. This process turns data minimization into a practical debugging technique. The smaller fixture also makes it easier to explain why a future regression failed.

### A change of destination changes the question

A team member wants to reuse the same example in a conference demonstration. A synthetic name may coincide with a real employee. A local path in a screenshot may expose an internal project. A browser tab in the background can reveal another workspace. Review the final presentation as its own artifact. A prior decision about an internal development workspace says little about a recorded public event.

A valuable training exercise gives two participants different roles. One prepares the fixture and explains which facts survived substitution. The other receives only the fixture and attempts to reproduce the behavior. If the second participant needs the original screenshot to understand the defect, improve the synthetic explanation before adding more source material. If the participant can guess the customer from incidental details, remove those details and repeat the review.

### Questions from the review table

**What makes a substitute example adequate?** It must fail for the same observable reason. Two distinct fictional names beginning with the same visible initial preserve the ambiguity. Two arbitrary names may not.

**Should the engineer keep an identifier map?** The synthetic exercise needs no reversible relationship to a real employee. If a support investigation needs correlation, maintain that mapping separately under the support team's access rules.

**How does the reviewer check tool output?** Exercise the approved tool with a synthetic record carrying an unnecessary field. Inspect the response delivered to the assistant and confirm the field is absent at that boundary.

**Can an assistant's answer enter a public issue automatically?** North requires an output review. A response can join details from several sources and can invent a plausible explanation that the supplied evidence never established.

## 63.8 Handover exercise · A trace added after clearance

The incoming team receives a short report of a trace added after clearance. It also receives the output of ContextRelease, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the ability to reproduce a same-initial defect. Prevent disclosure of the original support narrative. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the reviewed input manifest and declared destination. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is an automatically included diagnostic file. Also consider a secondary tool fetching the original attachment. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on an approved input staging area and destination registry. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `CLEARED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `inventory synthesize inspect append` | `inventory synthesize inspect release` |
| Distinguishing fact | A colleague adds a raw stack trace after review | The approved example is made available in the permitted workspace |
| Result if established | DIRTY | SENT |

With only the shared prefix, neither final event has been established. The reviewer may prefer `DIRTY`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Restrict the assistant's accessible files and tools separately. A reviewed prompt cannot constrain an unrelated connector by itself.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `append` followed by `release` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `inventory synthesize inspect append`. Expect `DIRTY`. Then start a fresh instance and supply `inventory synthesize inspect release`. Expect `SENT`. Both paths arrive at `CLEARED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the engineer continues with a local synthetic case. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the data steward. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 63.9 GSD workshop · Preparing a support example for Claude Code

Place a context inventory before the first phase that calls an assistant. The inventory records synthetic fixture identities and the intended destination. A later phase adding a trace must return to clearance, even if the application code did not change. In a disposable plan, insert an unreviewed file reference after the initial approval and verify that the handoff is held. Remove the file and regenerate the plan twice to detect accidental duplication of the review step.

Use the [decision record](../code/chapter-63/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a secondary tool fetching the original attachment. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 63.10 A useful answer without the original report

The developer now has a working reproduction. Two fictional supervisors share an initial. Switching their roles changes which person should be named in the first half of the sentence. The team can test the defect, explain the fix and demonstrate the result without reopening the original case.

A week later a stakeholder asks for the number of real incidents caused by the ambiguity. The synthetic fixture cannot answer that question. It establishes a mechanism by which the mistake could occur. Estimating frequency requires an appropriately authorized analysis of operational data with a population, observation window and classification method.

This distinction matters in documents generated with assistance. A neatly written account of a synthetic example can sound like a field report. Mark examples as illustrative and keep operational findings attached to their actual evidence. A fictional reproduction should never become a statistic simply because it appeared in a polished review.

For the final exercise, prepare two short explanations. The first is for an engineer maintaining the formatter. It should name the actor relationship, expected output and regression test. The second is for a supervisor who raised the issue. It should explain what changed on the screen and how to report a remaining ambiguity through the authorized support route. Neither audience needs the unrelated absence note.

Compare the explanations word by word. What remains common is the decision the team had to preserve. What differs is the evidence each reader needs to act. The same principle will guide the audit design in the next chapter. A reliable record should answer the relevant question for the authorized reader without forcing every observer to receive the entire underlying case.

[← Chapter 62](chapter-62.md) · [Contents](contents.md) · [Chapter 64 →](chapter-64.md)
