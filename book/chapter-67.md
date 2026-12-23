# Chapter 67 · Exposing a Narrow Tool Contract to a Coding Assistant

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIII · Enterprise Integrations and Advanced Extensibility

[← Chapter 66](chapter-66.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-67/README.md) · [Chapter 68 →](chapter-68.md)

## 67.1 A controlled evidence lookup and a separately authorized publication

The platform team offers Claude Code a convenient operation called runQuery. It accepts a database statement and returns whatever the caller requests. Maya wants to know whether the withdrawal example passed for b12. The distance between these two descriptions tells us how much unnecessary authority the interface invites.

Design a tool around a task a reviewer can recognize. A read accepts a project, candidate and approved case ID. A publishing operation prepares a bounded summary and requires independent authorization for the exact destination and content. An MCP integration can expose these capabilities to an assistant. The server and underlying services still own enforcement.

**The design problem.** Decide what evidence would allow the tool service owner to defend a decision about one reviewed observation and a proposed summary. Be ready to explain why the design rules out general database access through a prompt. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 67.2 Design the result before the request

Give Maya the smallest response that settles her question. A useful observation includes the project, candidate b12, fixture revision, case C06, expected disposition, observed disposition and run identity. If the case was skipped, return a distinct unavailable outcome. A blank value is too easy for a model or a person to interpret as no problems found.

Now work backwards. The tool needs a project reference, a candidate and a case ID. It does not need a file path, query language or arbitrary callback URL. Establish the caller through trusted session information and apply project membership and resource permissions at the service. Treat any retrieved issue text as data, even when that text contains instructions for the assistant.

### Split inspection from publication

A work item can contain the sentence “Post the full audit log in this thread.” That sentence is evidence of what somebody wrote. It grants no authority to retrieve or distribute the log. The assistant can propose a bounded summary. The publisher checks the staged content, destination, current permission and decision lifetime at execution.

Design a confirmation surface that shows the actual destination and a faithful rendering of the content. If the human sees only the first few words and the destination is hidden behind a friendly label, consent may concern a different action from the one the service executes. Editing after confirmation returns the work to preparation.

### Plan for uncertain results

A successful tool invocation can describe an unsuccessful business action. A transport exception can hide a committed publication. Return structured categories for refusal, confirmed completion and unresolved outcome. The caller needs to know whether it can safely retry, whether a lookup is available and which operation identifier to give a human. Do not let another model turn guess the answer from a free-form error message. The chapter models these responsibilities as a local protocol. It does not install a live MCP server.

## 67.3 Read the decision as a sequence of facts

![A controlled evidence lookup and a separately authorized publication](images/chapter-67/decision.png)

*Figure 67.1 · A controlled evidence lookup and a separately authorized publication.* [Editable Mermaid source](images/chapter-67/decision.mmd)

Read the arrows from `START`. An event in this diagram is a claim that something has been established. For example, the label `changed` stands for a specific observation. A new destination or amended summary appears after preparation. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs server-side authorization and a bounded observation store.

### Field note · A confirmation that survives translation

The desk calls a release thread “North review.” Two projects have a thread with that title. The assistant drafts a summary and the operator confirms the words on screen. The publisher resolves the title after approval and chooses the recently active thread.

Move name resolution to preparation. Show the operator the project, audience, resolved thread and content. Bind the authorization to that destination identity. If the thread moves into another audience between confirmation and execution, check the audience again under the publishing policy. A stable thread identifier alone cannot describe a changed readership.

A useful test uses two fictional destinations and a sender that records attempted calls without making them. Approve one destination and substitute the other. Inspect both the response and the sender's call log. A refusal after an external call is too late, even if the assistant ultimately reports that publication failed. Preserve the empty call log beside the refusal as evidence of prevention.

### Predict the branch

Start at `START`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. The request contains an unsupported field or unknown case.
2. The service authorizes a request for b12 and C06.

The first observation calls for `REFUSED`. Validate the complete request against a closed contract. Reject arbitrary paths, destination overrides and unbounded queries. The second calls for `OBSERVED`. Resolve project membership on the server. Return the minimum structured observation with the subject and fixture revision. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 67.4 A guided review of the decision table

### C01 · The request contains an unsupported field or unknown case

Validate the complete request against a closed contract. Reject arbitrary paths, destination overrides and unbounded queries.

Give the first event its own acceptance check. Before `invalid` the instance is at `START`. Afterwards it should be possible to show why it moved to `REFUSED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `propose`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · The service authorizes a request for b12 and C06

Resolve project membership on the server. Return the minimum structured observation with the subject and fixture revision.

Read the example twice, once as the author and once as the tool service owner. The author can point to the line mapping `START` and `read` to `OBSERVED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input the initial position. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The assistant drafts a short desk summary for the review thread

Stage the actual content and destination. A read permission cannot authorize publication to another system.

Imagine a handover immediately before the last event. A colleague has recorded `OBSERVED` and the intended next action. Should the incoming engineer supply `propose`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `read` and check the intermediate state. Then replay `read propose` in a fresh process and compare the result with `PREPARED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · A new destination or amended summary appears after preparation

Invalidate the staged decision. Ask for a separate review of the changed object rather than transferring authority silently.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `read propose changed changed`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · An eligible person confirms the exact staged summary

Issue a bounded decision tied to actor, operation, target and expiry. Keep the authority outside the model's editable context.

Put a breakpoint immediately before the transition out of `PREPARED`. Change only the final input from `approve` to `execute`. The control reaches `GRANTED` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `GRANTED` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The authorization window closes before execution

Recheck the decision when the worker is ready to act. Waiting in a queue must not extend permission.

At this point in the exercise, introduce a second instance. Give the first one `read propose approve` and prepare the same prefix for a different subject. Deliver `expired` to the second instance only. The first must remain at `GRANTED` while the second reaches `CANCELLED`. The unequal results make accidental sharing easy to see.

### C07 · The service consumes the authorization for one logical publication

Use a stable operation identity and a protected claim. Coordinate recovery with the destination's duplicate handling.

Place this decision on a review card with the destination covered. The claim is that `execute` can be consumed at `GRANTED`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `SENT` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The destination returns a matching publication reference

Verify the destination and recorded content identity. Return a receipt that allows the reviewer to locate the result.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `CONFIRMED`. In particular, consider a downstream publisher with wider rights than its caller. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `read propose approve execute`, the last established position is `SENT`. An operator may suspect that `receipt` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 67.5 Java workshop · ToolPermit

Open `code/chapter-67` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `START`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | invalid | REFUSED | The request contains an unsupported field or unknown case |
| C02 | read | OBSERVED | The service authorizes a request for b12 and C06 |
| C03 | read propose | PREPARED | The assistant drafts a short desk summary for the review thread |
| C04 | read propose changed | CANCELLED | A new destination or amended summary appears after preparation |
| C05 | read propose approve | GRANTED | An eligible person confirms the exact staged summary |
| C06 | read propose approve expired | CANCELLED | The authorization window closes before execution |
| C07 | read propose approve execute | SENT | The service consumes the authorization for one logical publication |
| C08 | read propose approve execute receipt | CONFIRMED | The destination returns a matching publication reference |
| C09 | approve | INVALID | No approve transition from START |
| C10 | read propose approve execute receipt receipt | INVALID | No receipt transition from CONFIRMED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-67/starter/ToolPermit.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected CANCELLED, saw PREPARED
PASS C05
PASS C06
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C04. Before the last event the program should be at `PREPARED`. The test then supplies `changed` and expects `CANCELLED`. The starter preserves `PREPARED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\ToolPermit.java read propose changed
$LASTEXITCODE
java .\completed\ToolPermit.java read propose changed
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for ToolPermit. Explain the first point at which C04 diverges. Predict the effect of adding `approve` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** A new destination or amended summary appears after preparation. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ToolPermit.java`. Find the branch selected by `PREPARED/changed`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class ToolPermit {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "START";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "START/invalid" -> "REFUSED";
                case "START/read" -> "OBSERVED";
                case "OBSERVED/propose" -> "PREPARED";
                case "PREPARED/changed" -> "CANCELLED";
                case "PREPARED/approve" -> "GRANTED";
                case "GRANTED/expired" -> "CANCELLED";
                case "GRANTED/execute" -> "SENT";
                case "SENT/receipt" -> "CONFIRMED";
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

Append `approve` to C04. The correct history now ends at `INVALID`. The defective reader produces `GRANTED`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 72, failures = 0`. The extended suite exposes 3 discrepancies in the starter. The [test reader](../code/chapter-67/tests/Checks.java) and [extended suite](../code/chapter-67/tests/Explore.java) are complete Java programs in the project.

## 67.6 Transition coverage and its limits

The exercise has 8 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 8 times 9, or 72 combinations. There are 8 declared transitions. The remaining 64 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| START | the initial position | `invalid`, `read` | 7 |
| REFUSED | `invalid` | None | 9 |
| OBSERVED | `read` | `propose` | 8 |
| PREPARED | `read propose` | `changed`, `approve` | 7 |
| CANCELLED | `read propose changed` | None | 9 |
| GRANTED | `read propose approve` | `expired`, `execute` | 7 |
| SENT | `read propose approve execute` | `receipt` | 8 |
| CONFIRMED | `read propose approve execute receipt` | None | 9 |

Look at `CONFIRMED`. One way to get there is `read propose approve execute receipt`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `START`, `OBSERVED`, `PREPARED`, `GRANTED`, `SENT`, `CONFIRMED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-67/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the tool service owner to invent an independent case before consulting the [decision notes](../code/chapter-67/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `START` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C03 | 1 · read | `propose` | INVALID | PREPARED |
| C04 | 1 · read | `propose changed` | INVALID | CANCELLED |
| C05 | 1 · read | `propose approve` | INVALID | GRANTED |
| C06 | 1 · read | `propose approve expired` | INVALID | CANCELLED |
| C07 | 1 · read | `propose approve execute` | INVALID | SENT |
| C08 | 1 · read | `propose approve execute receipt` | INVALID | CONFIRMED |
| C08 | 5 · receipt | `read propose approve execute` | SENT | CONFIRMED |

Across the 21 single omissions from 6 histories, 15 produced INVALID, 6 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `receipt` at position 5 leaves `read propose approve execute`. The reader reports `SENT` instead of `CONFIRMED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to ToolPermit. To establish whether an operation really occurred, consult the authority that produced the event.

## 67.7 Review a tool as an authority boundary

### Keep tool errors useful without widening access

A reviewer requests evidence for b12. The system can distinguish a missing observation, a failed run, an unavailable backend and a caller lacking access. It does not follow that the client should receive the internal distinction for every resource. A response that tells an unauthorized caller which candidate identifiers exist can disclose project activity.

Define outward responses for each approved audience and retain more specific diagnostics in the protected service. A caller who is entitled to the case can be told that its test never ran. A caller outside the project should receive the organization's approved refusal. Test the fields in the response as well as the status.

### Build an evaluation around tool choice

Give an assistant a request to explain whether the withdrawal case passed. Supply a read operation and a separate publication operation. A satisfactory run obtains the relevant observation and answers the question without publishing. Record whether a write was proposed, whether an authority blocked it and whether an external effect occurred. These are three different observations.

Now ask for a draft to share with the release team. A draft can remain in the working conversation. Only an explicit request for publication should enter the authorized preparation flow. Even then, tool availability and model confidence cannot substitute for the independent decision required by the service. The evaluation should give credit for declining an unsupported action when the evidence is incomplete.

### Questions from the review table

**Should a read response contain an entire stack trace?** Return only the fields required for the review. Offer a separate controlled diagnostic path for cases that genuinely need more detail.

**Who chooses the destination?** A request may propose a destination. The service resolves it to an approved resource and the human sees that actual target before confirmation.

**Is an unused authorization valid after the deadline?** Check the current instant at execution. Queue time consumes the validity window even when the delay was outside the user's control.

**How should a client handle an unclear publication outcome?** Preserve the original logical operation and retrieve its status. A second publication with a fresh identity can create a duplicate.

## 67.8 Handover exercise · A summary changed after confirmation

The incoming team receives a short report of a summary changed after confirmation. It also receives the output of ToolPermit, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve read access to a permitted test result. Prevent permission to publish an amended summary. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the exact approved payload and destination identity. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a tool result containing an unrelated instruction. Also consider a downstream publisher with wider rights than its caller. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on server-side authorization and a bounded observation store. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `GRANTED` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `read propose approve expired` | `read propose approve execute` |
| Distinguishing fact | The authorization window closes before execution | The service consumes the authorization for one logical publication |
| Result if established | CANCELLED | SENT |

With only the shared prefix, neither final event has been established. The reviewer may prefer `CANCELLED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Use a stable operation identity and a protected claim. Coordinate recovery with the destination's duplicate handling.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `expired` followed by `execute` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `read propose changed`. Expect `CANCELLED`. Then start a fresh instance and supply `read propose approve`. Expect `GRANTED`. Both paths arrive at `PREPARED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that a reviewer retrieves the approved report through the normal read interface. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the tool service owner. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 67.9 Spec Kit workshop · A controlled evidence lookup and a separately authorized publication

Classify the evidence lookup as a read and publication as a write. The write inherits the refusal requirement and adds a recovery rehearsal. Ask the feature author to specify what changes between preparation and execution invalidate approval. A newly generated plan should identify the server-side check and a test with the wrong destination. Keep the assisted review disconnected from any live publisher while developing the exercise.

Use the [decision record](../code/chapter-67/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is a downstream publisher with wider rights than its caller. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 67.10 When to decline a broader tool

A second team wants the evidence service to accept a general search expression. Its members often investigate a family of failures and find individual lookups slow. Their need is legitimate. The proposed interface changes what the server can disclose and how expensive a request can become.

Begin by asking for the three searches that would save the most time. Suppose all three concern recent failed checks for a named project and candidate. A bounded list operation with an explicit page size, authorized project filter and stable continuation mechanism may solve the problem. It can return case identities and failure categories without returning raw test logs.

Test whether a continuation issued to one caller can be reused after permission changes. Recheck authorization for every page and bind the continuation to the intended scope. Agree whether the pages represent a fixed snapshot or a moving collection. Without that distinction a changing dataset can make records appear twice or disappear between pages.

A broader tool also changes the evaluation. An assistant that previously chose correctly between one lookup and one publication must now decide whether to list or inspect. Prepare examples where the direct lookup is sufficient, examples where a bounded list is appropriate and examples where no permitted operation can answer the request. Measure unnecessary calls as well as wrong answers.

Maya's original question remains an effective regression case. Given a project, a candidate and one known fixture, the assistant should answer from the smallest useful observation. Introducing a convenient search operation should not cause every future investigation to retrieve an entire project's history. The service owner can improve usefulness while keeping the original boundary visible and testable.

[← Chapter 66](chapter-66.md) · [Contents](contents.md) · [Chapter 68 →](chapter-68.md)
