# Chapter 74 · Designing the Core of an Enterprise SDD Framework

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XV · Building an Enterprise SDD Framework

[← Chapter 73](chapter-73.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-74/README.md) · [Chapter 75 →](chapter-75.md)

## 74.1 Building a small decision kernel around an explicit contract

North has four ways to draft a requirement and three ways to report a test. A new team proposes a fifth document format to unify the others. Anika asks what the delivery service actually needs to know. Its first question is whether a named change can enter review.

Build a small core around a decision whose meaning survives a change of authoring tool. A kernel accepts a versioned record, checks the vocabulary, selects a supported policy and returns a typed disposition. It leaves file discovery, model conversations, issue creation and deployment to adapters. A small interface also makes the forbidden effects easier to name.

**The design problem.** Decide what evidence would allow the framework designer to defend a decision about a normalized request for a desk review. Be ready to explain why the design rules out an extension executing arbitrary commands inside the decision core. The practical exercise ends with a change to a working program, but start with the decision you would make if the program were unavailable.

## 74.2 From one Java class per rule to a reusable interpreter

The labs in Chapters 61–73 encode decisions directly in Java. Their similarities are deliberate. Each starts somewhere, accepts a small vocabulary, rejects impossible histories and gives the caller an observable state. After writing enough of these programs, the stable part of the design becomes easy to see. The differences fit in three columns.

A data-driven kernel moves those differences into a policy file. It reads a source state, event and destination. The key is the ordered pair of source and event. The destination is the value. Two rows with the same key would give two possible answers. Reject them while loading, even when the current rows happen to agree. Accepting duplicates today leaves a poorly defined result when one row changes tomorrow.

### Decide what the language cannot express

A table can express that an expiry event stops an active assignment. It cannot, by itself, determine whether a clock has reached the end of an authorized interval. Another component must derive that event from trusted facts. A table can express that a review has passed. It cannot establish who reviewed the change. Keep those responsibilities visible in the host contract.

You could add guards, variables and scripting to the table format. Before doing so, ask who will debug a failed rule, how to reproduce the inputs and how to prevent a policy from performing unexpected effects. A small language is valuable precisely when its limits are easy to explain. For North, deriving facts in ordinary typed code and sequencing them in a bounded model gives two independently testable boundaries.

### Load once, evaluate many times

Build the lookup structure privately. Validate the header and keys before publishing the resulting immutable map. Each evaluation keeps its current state in a local variable. A policy update creates another kernel instance. Existing reviews retain the earlier revision until a deliberate migration decision. The teaching implementation accepts a supplied initial state. A production catalog should bind that state to the selected policy so a caller cannot choose a later starting point.

## 74.3 Read the decision as a sequence of facts

![Building a small decision kernel around an explicit contract](images/chapter-74/decision.png)

*Figure 74.1 · Building a small decision kernel around an explicit contract.* [Editable Mermaid source](images/chapter-74/decision.mmd)

Read the arrows from `RAW`. An event in this diagram is a claim that something has been established. For example, the label `unsupported` stands for a specific observation. The requested policy version is absent from the trusted catalog. A caller who can simply invent that label can obtain a plausible state without supplying the evidence behind it. In the lab you play the caller. A deployed implementation needs a versioned input contract and a catalog of supported policies.

### Field note · Define the initial state outside the upload

An author uploads a valid table and puts the row for ELIGIBLE first. A demonstration utility that selects its starting position from the first row now begins one step away from recording a successful result. No individual row is malformed.

The comparison utility in this book deliberately trusts the ordering of its controlled fixtures. The standalone interpreter accepts an explicit starting state. Neither convention is an authorization design for untrusted uploads. A production host should select the approved definition and its initial state together from a protected catalog. A resumed instance needs a checkpoint belonging to the same definition and subject.

For a test, reorder all the rows while keeping the selected starting state constant. A lookup interpreter ought to return the same dispositions. Next substitute a different starting state at the host boundary. The host should refuse a caller who lacks authority to resume from that position. These two tests separate a harmless representation change from an attempt to bypass earlier work.

### Predict the branch

Follow `decode` to `PARSED`. Cover the right side of the drawing and ask two reviewers to predict what follows from these observations.

1. A record omits its subject or carries a forbidden field.
2. The record has a subject, policy key and evidence reference.

The first observation calls for `REFUSED`. Produce a stable error category. Never supply a convenient default identity for a missing subject. The second calls for `VALIDATED`. Separate shape validation from the meaning of the requested rule. A syntactically valid key can still name an unavailable policy. The shared history is useful because it keeps the disagreement local. Ask the reviewers which record would tell them that one observation actually occurred. If the team can produce only the name of the destination state, it has lost the explanation for its decision.

## 74.4 A guided review of the decision table

### C01 · An adapter reads a declared record version and known encoding

Keep the original reference alongside the decoded record. Reject ambiguous field duplication before constructing a map.

Give the first event its own acceptance check. Before `decode` the instance is at `RAW`. Afterwards it should be possible to show why it moved to `PARSED`. Capture the subject and the source of the observation at this point. If somebody reconstructs the entire history from the final answer, the reconstruction will already assume the very fact you wanted to establish.

For a negative control, start another instance with `deny`. That event has no defined meaning at the beginning. Expect INVALID and inspect whether any work nevertheless escaped from the caller. An empty database before the test and a clean state afterwards could hide a write followed by a compensating delete. An observer at the effect boundary can distinguish those histories.

### C02 · A record omits its subject or carries a forbidden field

Produce a stable error category. Never supply a convenient default identity for a missing subject.

Read the example twice, once as the author and once as the framework designer. The author can point to the line mapping `PARSED` and `invalid` to `REFUSED`. The owner needs to know why this observation deserves that consequence. Capture the evidence available immediately before the event. An explanation relying on facts that become available later cannot have justified the original decision.

Try the shorter input `invalid`. It yields `INVALID` under the command-line convention. Removing the opening event is a useful way of testing how much meaning the history contributes. Always distinguish the empty command from a successfully created instance waiting at its starting state.

### C03 · The record has a subject, policy key and evidence reference

Separate shape validation from the meaning of the requested rule. A syntactically valid key can still name an unavailable policy.

Imagine a handover immediately before the last event. A colleague has recorded `PARSED` and the intended next action. Should the incoming engineer supply `validate`? An intention cannot establish that the event happened. Ask for the observation in the heading, the identity it concerns and the point at which it became effective.

The test for an interruption has two parts. Replay `decode` and check the intermediate state. Then replay `decode validate` in a fresh process and compare the result with `VALIDATED`. The fresh process illustrates reconstruction from history. It does not exercise a durable checkpoint. To test a real checkpoint, stop the writer between storing the observation and recording the new position.

### C04 · The requested policy version is absent from the trusted catalog

Reject the request explicitly. Falling back to the newest available policy could change the question being answered.

Duplicate the last event and predict the outcome before running the class. The resulting sequence is `decode validate unsupported unsupported`. The model returns `INVALID`. The second copy finds no matching transition at the new position. A transport adapter could acknowledge an already processed delivery by its stable identity before it reaches this reader.

### C05 · The host resolves the exact approved policy for this project

Bind configuration and policy identities for the duration of the evaluation. Avoid rereading mutable defaults halfway through.

Put a breakpoint immediately before the transition out of `VALIDATED`. Change only the final input from `resolve` to `validate`. The control reaches `BOUND` while the altered history stops as INVALID. Both runs share the earlier decisions. If the altered version still reaches the control result, inspect a default branch, cached value or wrapper that discards unknown input.

Now remove the breakpoint and ask how an operator would recognize the same mistake from ordinary evidence. Record the prior state, event name, decision identity and resulting state together. A log containing only `BOUND` cannot explain which condition the program evaluated. Keep protected source details behind a controlled reference.

### C06 · The policy identifies an unresolved requirement

Return a reason the adapter can present without parsing human prose. Keep the raw evidence under the appropriate access controls.

At this point in the exercise, introduce a second instance. Give the first one `decode validate resolve` and prepare the same prefix for a different subject. Deliver `deny` to the second instance only. The first must remain at `BOUND` while the second reaches `BLOCKED`. The unequal results make accidental sharing easy to see.

### C07 · The supplied observations meet the selected policy

Return eligibility for review only. Publishing a comment or deploying software requires another authorized component.

Place this decision on a review card with the destination covered. The claim is that `allow` can be consumed at `BOUND`. Ask for one source that could confirm the claim and one circumstance that would invalidate it. Then uncover `ELIGIBLE` and compare the two explanations. A reviewer who predicts the correct word for the wrong reason may approve an unsafe generalization later.

### C08 · The caller records the exact decision and input identities

Use a separate persistence boundary so the core can be replayed without performing the original external effect.

Write the operational handoff before closing this case. Name the final observation, who supplied it and what remains unproven after `RECORDED`. In particular, consider an adapter silently discarding a field it cannot represent. Can the program observe that condition from its event names? An answer that needs another service should identify the service and the exact query or test it would perform.

Repeat the exercise with the final event deliberately withheld. With `decode validate resolve allow`, the last established position is `ELIGIBLE`. An operator may suspect that `record` occurred outside the recorded history. Keep that suspicion separate from the value used to make the next decision. Recover the missing fact from its authority before continuing.
## 74.5 Java workshop · DecisionKernel

Open `code/chapter-74` in VS Code. The lab uses JDK 21 and PowerShell 7. Start in the lab directory. Each input describes a complete history from `RAW`. Give the reader event names separated by spaces. The vocabulary is case sensitive. There are no network calls and the lab uses fictional data.

### Make the oracle visible

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | decode | PARSED | An adapter reads a declared record version and known encoding |
| C02 | decode invalid | REFUSED | A record omits its subject or carries a forbidden field |
| C03 | decode validate | VALIDATED | The record has a subject, policy key and evidence reference |
| C04 | decode validate unsupported | REFUSED | The requested policy version is absent from the trusted catalog |
| C05 | decode validate resolve | BOUND | The host resolves the exact approved policy for this project |
| C06 | decode validate resolve deny | BLOCKED | The policy identifies an unresolved requirement |
| C07 | decode validate resolve allow | ELIGIBLE | The supplied observations meet the selected policy |
| C08 | decode validate resolve allow record | RECORDED | The caller records the exact decision and input identities |
| C09 | allow | INVALID | No allow transition from RAW |
| C10 | decode validate resolve allow record validate | INVALID | No validate transition from RECORDED |

The last two rows supply real event names at the wrong time. Trace each prefix before looking at the result. The preceding eight rows exercise the declared transitions.

### Reproduce a failure before editing

```powershell
java -version
javac -version
& pwsh -NoProfile -File .\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](../code/chapter-74/starter/DecisionKernel.java) compiles. Its recorded output is below. Exit status 1 here means the case reader reached its comparison and found a difference. Check the summary before diagnosing a failure. An environment problem can also produce an unsuccessful process.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected REFUSED, saw VALIDATED
PASS C05
PASS C06
PASS C07
PASS C08
PASS C09
PASS C10
Cases = 10, failures = 1
```

Isolate C04. Before the last event the program should be at `VALIDATED`. The test then supplies `unsupported` and expects `REFUSED`. The starter preserves `VALIDATED`. This is a particularly awkward failure because the returned word is a real state. A client that checks only whether it recognizes the result will accept it.

Run the smallest distinguishing history directly.

```powershell
java .\starter\DecisionKernel.java decode validate unsupported
$LASTEXITCODE
java .\completed\DecisionKernel.java decode validate unsupported
$LASTEXITCODE
```

Both source-file invocations can finish with status zero. The standalone program uses status 2 for INVALID and prints any recognized decision on standard output. The test harness has another responsibility. It compares that decision with the expectation for this history. A successful process and a correct answer are different claims.

### Ask Claude Code to review the failure

> Read the cases and starter for DecisionKernel. Explain the first point at which C04 diverges. Predict the effect of adding `resolve` to that input. Propose one repair confined to the decision logic. Keep the expected values, scripts and tests unchanged. Identify a fact the program must trust someone else to establish. Wait for review before editing.

**Observation to explain.** The requested policy version is absent from the trusted catalog. Explain the consequences of the changed state to the person on duty. Compare the proposed repair with your own prediction before applying it. You can complete the same review manually without a model account.

### Repair the working copy

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/DecisionKernel.java`. Find the branch selected by `VALIDATED/unsupported`. Change the destination for that pair and leave other paths alone. If the work directory already exists, review its contents before proceeding. The reference implementation follows so you can compare the entire program after making your own attempt.

```java
import java.util.*;

public final class DecisionKernel {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "RAW";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "RAW/decode" -> "PARSED";
                case "PARSED/invalid" -> "REFUSED";
                case "PARSED/validate" -> "VALIDATED";
                case "VALIDATED/unsupported" -> "REFUSED";
                case "VALIDATED/resolve" -> "BOUND";
                case "BOUND/deny" -> "BLOCKED";
                case "BOUND/allow" -> "ELIGIBLE";
                case "ELIGIBLE/record" -> "RECORDED";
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

Append `resolve` to C04. The correct history now ends at `INVALID`. The defective reader produces `BOUND`. Trace those results back to the two competing positions immediately before the appended event. This second test is useful when a real consumer can observe what happens next but cannot inspect an internal workflow state.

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
Cases = 10, failures = 0` and `Checks = 72, failures = 0`. The extended suite exposes 1 discrepancies in the starter. The [test reader](../code/chapter-74/tests/Checks.java) and [extended suite](../code/chapter-74/tests/Explore.java) are complete Java programs in the project.

## 74.6 Transition coverage and its limits

The exercise has 8 reachable positions and 8 distinct declared event names. Add one deliberately unknown event. Taking one route to each position and trying every possible next input gives 8 times 9, or 72 combinations. There are 8 declared transitions. The remaining 64 combinations should produce INVALID. A large pass count can therefore owe much to a simple default branch.

| Position | Short route from the beginning | Defined next inputs | Other probes |
| :--- | :--- | :--- | :--- |
| RAW | the initial position | `decode` | 8 |
| PARSED | `decode` | `invalid`, `validate` | 7 |
| REFUSED | `decode invalid` | None | 9 |
| VALIDATED | `decode validate` | `unsupported`, `resolve` | 7 |
| BOUND | `decode validate resolve` | `deny`, `allow` | 7 |
| BLOCKED | `decode validate resolve deny` | None | 9 |
| ELIGIBLE | `decode validate resolve allow` | `record` | 8 |
| RECORDED | `decode validate resolve allow record` | None | 9 |

Look at `RECORDED`. One way to get there is `decode validate resolve allow record`. Feed the reader the same events from the beginning and save each intermediate result. In order, the positions including the starting point are `RAW`, `PARSED`, `VALIDATED`, `BOUND`, `ELIGIBLE`, `RECORDED`. A mistake in an intermediate position may disappear by the last observation. Inspecting the sequence is a stronger diagnostic than checking only the end.

These combinations exercise the local transition function. They do not enumerate all histories. Two paths arriving at the same position could carry different data in a real service. The Java state contains no actor, resource revision, clock or attempt identity. A workflow that depends on one of those values needs tests in which the words remain the same while the underlying fact changes.

The implementation and the extended examples share the instructional policy in [policy.tsv](../code/chapter-74/workshop/policy.tsv). Agreement can expose a programming mistake without discovering a flawed policy. Ask the framework designer to invent an independent case before consulting the [decision notes](../code/chapter-74/workshop/review.md). Record the predicted effect and compare that prediction to the existing model. A disagreement may justify revising the model itself.

### Fault injection · Remove one event

Suppose a recorder drops one observation. Take every valid named history with at least two events and remove one position at a time, restarting at `RAW` for each trial. Keep the order of the surviving events. In the table, the number beside the omitted event is its original position, counting from one.

| Original case | Omitted event | Remaining input | New result | Original result |
| :--- | :--- | :--- | :--- | :--- |
| C02 | 1 · decode | `invalid` | INVALID | REFUSED |
| C03 | 1 · decode | `validate` | INVALID | VALIDATED |
| C04 | 1 · decode | `validate unsupported` | INVALID | REFUSED |
| C05 | 1 · decode | `validate resolve` | INVALID | BOUND |
| C06 | 1 · decode | `validate resolve deny` | INVALID | BLOCKED |
| C07 | 1 · decode | `validate resolve allow` | INVALID | ELIGIBLE |
| C08 | 1 · decode | `validate resolve allow record` | INVALID | RECORDED |
| C08 | 5 · record | `decode validate resolve allow` | ELIGIBLE | RECORDED |

Across the 23 single omissions from 7 histories, 16 produced INVALID, 7 reached another recognized position and 0 preserved the original result. These totals count omissions by position, including trials that leave identical input. The table shows selected trials.

In C08, losing `record` at position 5 leaves `decode validate resolve allow`. The reader reports `ELIGIBLE` instead of `RECORDED`. A monitor that looks only for INVALID misses this omission. Compare the recorded outcome with the obligation for the original request before treating the shortened trace as complete. The experiment concerns the words delivered to DecisionKernel. To establish whether an operation really occurred, consult the authority that produced the event.

## 74.7 Complete table interpreter

[Kernel.java](../code/chapter-74/workshop/Kernel.java)

```java
import java.nio.file.*;
import java.util.*;

public final class Kernel {
    record Key(String state, String event) {}
    private final Map<Key,String> routes;
    private final String initial;

    public Kernel(Path file, String initial) throws Exception {
        var rows = Files.readAllLines(file);
        if (rows.isEmpty() || !rows.getFirst().equals("from\tevent\tto"))
            throw new IllegalArgumentException("Bad header");
        var map = new HashMap<Key,String>();
        for (String row : rows.subList(1,rows.size())) {
            var p = row.split("\t",-1);
            if (p.length != 3 || !p[0].matches("[A-Z]+") ||
                !p[1].matches("[a-z][a-zA-Z]*") || !p[2].matches("[A-Z]+") ||
                p[0].equals("INVALID") || p[2].equals("INVALID"))
                throw new IllegalArgumentException("Bad transition");
            if (map.putIfAbsent(new Key(p[0],p[1]),p[2]) != null)
                throw new IllegalArgumentException("Ambiguous transition");
        }
        if (map.keySet().stream().noneMatch(k -> k.state().equals(initial)))
            throw new IllegalArgumentException("Missing start");
        this.routes = Map.copyOf(map);
        this.initial = initial;
    }

    public String evaluate(List<String> events) {
        String state = initial;
        if (events.isEmpty()) return "INVALID";
        for (String event : events) {
            state = routes.get(new Key(state,event));
            if (state == null) return "INVALID";
        }
        return state;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 3) throw new IllegalArgumentException("policy start events");
        var engine = new Kernel(Path.of(args[0]),args[1]);
        String result = engine.evaluate(Arrays.asList(args).subList(2,args.length));
        System.out.println(result);
        if (result.equals("INVALID")) System.exit(2);
    }
}
```

```powershell
java .\workshop\Kernel.java .\workshop\policy.tsv RAW decode validate resolve allow record
```

Run `pwsh -NoProfile -File .\scripts\compare.ps1` to load the twenty tables in turn and replay 203 named histories with the same interpreter. The first source state in each supplied file identifies its starting point for this comparison. For the individual command above, expect RECORDED. Run the same command with unsupported after validate instead of resolve allow record. Expect REFUSED.

## 74.8 Give the kernel a contract it can enforce

### Analyze the interpreter as a data structure

For a table with one hundred transitions the loader constructs at most one hundred distinct keys. With a hash map, a lookup typically takes constant time under ordinary distribution assumptions. Evaluating a history of twenty events requires at most twenty lookups because the interpreter stops at the first undefined transition. The memory needed for the policy grows with its entries. A streaming evaluator could keep only the current state while reading the history.

These properties describe the interpreter, not the cost of fetching the facts behind each event. If every event involves a remote service call, reducing map lookups is unlikely to improve the operating experience. Measure validation, external reads, evaluation and persistence separately before optimizing.

### Reject a misleadingly valid graph

Add an isolated pair of states connected only to one another. The rows have valid keys and labels. No request starting from RAW can reach them. A static reachability pass can detect that problem without running the workflow. A different graph can contain a reachable loop with no exit to a permitted terminal state. Whether the loop is a defect depends on the intended behavior. A long-lived observer may deliberately wait for further events.

A useful framework therefore asks authors to identify expected terminal outcomes and permitted waiting states. It can report structural anomalies while leaving ambiguous operational intent to review. Avoid turning a diagram layout preference into a semantic rule.

### Questions from the review table

**Why reject duplicate rows with the same outcome?** They conceal conflicting ownership of the same transition. A later edit can change one row and introduce an order-dependent result.

**Does an accepted table guarantee reachability?** The teaching loader checks shape and keys. Start from the initial state and walk every outgoing edge to detect declared positions that no valid input can reach.

**Can a policy be changed while a request runs?** Select one immutable instance for that evaluation. Publish replacements for later requests with a distinct revision and a deliberate policy for outstanding work.

**What is the first boundary to extract?** Separate the pure evaluation from reading and writing files. That lets a test replay decisions without acquiring deployment access.

## 74.9 Handover exercise · A policy version missing from the catalog

The incoming team receives a short report of a policy version missing from the catalog. It also receives the output of DecisionKernel, a copy of the current specification and a message saying the earlier review was successful. Someone asks whether normal work can continue. Make your own decision before reading the worked investigation.

**Protect two outcomes at once.** Preserve the original record for a corrected submission. Prevent evaluation under an unintended fallback policy. A solution that disables every operation might achieve the second goal while making the first impossible. Prepare a positive control for the behavior that must remain available and an adverse control for the action that must stop. Run them against the same candidate with the same policy revision.

### First round · Question the evidence

Ask for the selected policy and original normalized request. Determine who produced it, which subject it describes and whether it was available when the original decision was made. Separate the value you can observe now from the value someone saw during the incident. When those differ, keep both with their observation times. An operator who remembers only the final screen may have missed the interval in which the problem occurred.

A condition worth investigating is a caller choosing its own initial state. Also consider an adapter silently discarding a field it cannot represent. Describe what evidence is available for each concern and where the two overlap. Draw a line around the Java process. It consumes words and returns a state. Which supporting facts must come from the other side of that line? For this investigation the team depends on a versioned input contract and a catalog of supported policies. Name the person who can inspect that dependency and the limits on what they may disclose.

### Second round · Give the reviewer two plausible histories

Use the following pair as a separate diagnostic exercise. Both reach `BOUND` before their last event. Imagine that the record of the final observation is temporarily unavailable.

| Review item | First history | Second history |
| :--- | :--- | :--- |
| Input | `decode validate resolve deny` | `decode validate resolve allow` |
| Distinguishing fact | The policy identifies an unresolved requirement | The supplied observations meet the selected policy |
| Result if established | BLOCKED | ELIGIBLE |

With only the shared prefix, neither final event has been established. The reviewer may prefer `BLOCKED`, but preference cannot resolve the missing observation. Obtain it from the component responsible for reporting the fact. If the second account is correct, the relevant reasoning is particularly important. Return eligibility for review only. Publishing a comment or deploying software requires another authorized component.

Try predicting the result when a colleague combines the accounts by simply sending both last events. With `deny` followed by `allow` the model returns `INVALID`. Reverse the order and it returns `INVALID`. A program accepting a sequence establishes only that its rules allow those transitions. Two accounts of one disputed event do not automatically become two genuine events because a program accepts the combination.

### Third round · Make the repair observable

The starter defect is one possible cause of a wrong result. Isolate it with `decode validate unsupported`. Expect `REFUSED`. Then start a fresh instance and supply `decode validate resolve`. Expect `BOUND`. Both paths arrive at `VALIDATED` before the last input. Changing the entire state handler to return a constant would lose the ability to respond to the different events.

### Fourth round · Decide what to do if the repair fails

North's operational fallback is that the host rejects the unsupported record and retains the original source. Verify that the person responsible can still take this action when the affected service is unavailable. A fallback that requires the broken feature to approve its own replacement will fail at the worst possible moment. Rehearse it on fictional records, observe the outcome from the receiving side and note what happened to work already underway.

The authority for this exercise is the framework designer. Ask for an explicit condition for resuming the affected work. A useful answer includes evidence of the corrected decision, the positive control, a check of outstanding instances and a named person responsible for unresolved cases. Restoring an executable file only repairs future runs if the wrong decisions already made are still sitting in a queue.

## 74.10 OpenSpec workshop · Building a small decision kernel around an explicit contract

Specify the kernel's policy-loading behavior separately from its handling of event histories. Give the loader an ambiguous table and the evaluator an unsupported event. Both exercises should fail for different reasons. Include an explicit task to confirm the failed candidate never replaces the current policy. During archive review compare the two outcomes with the public diagnostics expected by adapters, especially when a caller has no access to the original table.

Use the [decision record](../code/chapter-74/workshop/review.md) as the starting point. This is a design exercise for the reader. The Java tests run independently of the chosen authoring tool.

For a practical assessment, submit a before-and-after artifact, the observation from the faulty version and the observation from your repair. Add one sentence describing the most consequential uncertainty that remains. In this chapter a good candidate is an adapter silently discarding a field it cannot represent. Explain where you would place an additional observation and what result would change your decision. This is the point at which a classroom state model becomes a proposal that an engineering team can challenge.

## 74.11 Make an invalid policy fail before the first request

Create a copy of the supplied table in a disposable directory. Duplicate the row for VALIDATED and resolve. Give the second declaration another destination. Loading the file should fail with an ambiguity diagnostic before any user history is evaluated. This is an important distinction. An invalid policy is an installation problem. An invalid history is a request problem.

Repeat the experiment with a spelling change in a destination. Suppose ELIGIBLE becomes ELIGBLE in the row that grants review. The token still matches the expected uppercase syntax. The loader can accept it and the later record event will fail. A schema check alone cannot know which destination the author intended. Compare against the expected set of positions and replay the reviewed end-to-end path.

For a production loader, build a report of newly introduced positions, removed transitions and previously reachable outcomes that are now unreachable. Ask the author to explain each difference. A new terminal position may be deliberate. A spelling error can look remarkably similar in a raw text diff.

The host also needs a publication rule. If a new policy fails validation, keep the invalid candidate unavailable. Whether the previous policy may continue serving requests depends on its current validity and the reason for the change. A mandatory correction to an unsafe old policy may require holding the affected operation altogether.

This chapter has separated data from execution. The next challenge appears as soon as two teams want different policy values. The interpreter can apply either table faithfully. It needs a separate, explicit account of which decisions a project may change and which belong to the enterprise.

[← Chapter 73](chapter-73.md) · [Contents](contents.md) · [Chapter 75 →](chapter-75.md)
