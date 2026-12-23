# Chapter 17 · Context Engineering for a Bounded Change

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IV · AI Coding Agents, Context and Execution

[← Chapter 16](chapter-16.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-17/README.md) · [Chapter 18 →](chapter-18.md)

## 17.1 The log that crowded out the rule

North's support engineer attaches a long production trace to a handover ticket. The first line names the wrong recipient. Several hundred lines later a debug message says the sender selected the person recorded on the original request.

A coding assistant summarizes the trace accurately and implements that behavior more consistently. It has learned the defect.

Ask what the assistant needed but never received. One short sentence in ROUTE-01 defines the recipient at the delivery attempt. A ten-line history could have shown why the existing code was wrong.

![Optional history enters only after the active decision and counterexample fit.](images/chapter-17/decision.png)

*Figure 17.1 · Optional history enters only after the active decision and counterexample fit.* [Mermaid source](images/chapter-17/decision.mmd)

## 17.2 Classify information by the decision it supports

Read the [worked context pack](../code/chapter-17/specifications/context-pack.md). It deliberately links to three artifacts in Chapter 7. The first tells us which behavior North chose. The second lets us predict what would falsify the choice. The third gives us an implementation to inspect.

| Material | Useful question | Risk when used alone |
| :--- | :--- | :--- |
| Accepted rule | What outcome was authorized? | A reader may miss an edge case. |
| Distinguishing example | Which competing behavior is wrong? | A developer may hard-code the example. |
| Current code | Where is the divergence? | Existing behavior can look authoritative. |
| Incident log | What happened in one run? | The defect can masquerade as the specification. |
| Historical decision | Why was an earlier approach chosen? | An obsolete decision can be mistaken for current policy. |

A retrieval system that ranks by textual similarity alone may put the incident log first because it repeats the exact error message. Select by authority and applicability before allocating space. Filter by tenant, project, revision and task. If you cannot establish access or currency, keep the source out until resolved.

## 17.3 Use two passes in Claude Code

In the cumulative checkout, start a read-only review of the three linked files. Give Claude Code the following instruction in Plan mode.

> Read the context pack and the three referenced artifacts. First list normative facts, observed behavior and open questions separately. Predict S05 and S06 before proposing a patch. Stop after identifying the argument responsible for the discrepancy.

Next, start a fresh session with the defective code and an incident description alone. Ask what the code does and which facts would be required to judge correctness. A responsible answer can infer the lookup time from the code. It should leave the policy choice open.

The comparison is a workshop exercise, not a measured claim about model behavior. Record the actual model, files and responses if you want to compare runs.

### Budget the answer as well as the input

Suppose a session has room for twelve teaching units. Reserve two for tool output and two for the final explanation. That leaves eight. If the rule costs two, the examples one and the relevant code two, only three remain for diagnostic evidence. A five-unit trace no longer fits intact. Extract the exact event interval or reduce the task.

Never compress away the condition that makes an example distinguishing. “A message arrived around handover” loses the ordering that separates S05 from S06.

### A worked handoff that fits on one screen

Here is a review note a developer could give a colleague who has just joined the incident. The colleague should be able to make a prediction before opening the implementation.

> North 407 concerns a request recorded just before handover and sent just after it. ROUTE-01 revision 1.0, rule A2, assigns the recipient at the first attempt. In S05, POLL occurs at −2 and SEND at +3. At zero Meera's shift ends and Ravi's starts. The result must name Ravi. S06 moves POLL to +1 and retains SEND at +3. It must also name Ravi. Compare the two instants used in the roster lookup. Leave roster definitions unchanged. The current fixture cannot tell us what to do if the roster is corrected after an attempt.

Why include S06 when S05 already fails? Because S06 is a control. If both examples fail, the problem may lie in the roster itself. If S05 alone fails, the fact that the recording time moved across zero becomes a promising lead. The pair gives the next engineer a better first experiment.

Now remove the first sentence about A2. The two examples still suggest a behavior, but the next engineer cannot tell whether a mistaken fixture should be corrected. Remove the actual offsets and the note becomes difficult to reproduce. Remove the last sentence and a well-intentioned maintainer may extend the conclusion to retroactive roster changes.

That is a practical editing test for a context pack. Delete one paragraph and ask which decision becomes less reliable. Keep the paragraphs that carry a decision, a distinguishing observation or an important limit.

## 17.4 Lab · Refuse an incomplete pack

Open `code/chapter-17` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-17/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

The integer before the colon is the available input budget after reservations. Unique category/size tokens use fictional units. Approved artifacts were already filtered for scope and freshness. All sizes are positive integers.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | 6:rule/2 case/2 code/2 | rule,case,code | Exact fit |
| C02 | 5:rule/2 case/2 code/2 | INCOMPLETE | Never drop code |
| C03 | 8:rule/1 code/2 | INCOMPLETE | Missing decision example |
| C04 | 8:case/2 code/2 | INCOMPLETE | Missing rule |
| C05 | 8:history/2 code/2 case/1 rule/2 log/3 | rule,case,code,log | Priority independent of file order |
| C06 | 7:rule/2 case/2 code/1 log/4 history/1 | rule,case,code,history | Skip large optional item |
| C07 | 6:rule/2 case/9 code/2 | INCOMPLETE | Oversized essential evidence |
| C08 | 9:rule/1 case/2 code/2 note/1 | rule,case,code | Ignore unrelated category |

### Review with Claude Code

> Identify the two ways the essential example can disappear in C03 and C07. Explain why a pack containing the current code and a log can still be inadequate for deciding the intended behavior.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-17/starter/ContextPack.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected INCOMPLETE, saw rule,code
PASS C04
PASS C05
PASS C06
FAIL C07 expected INCOMPLETE, saw rule,code
PASS C08
Cases = 8, failures = 2
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter treats cases as optional. Add case to the essential set. Confirm that oversized optional material can still be skipped and that a smaller later item remains eligible. The units are invented for the exercise. A real host must measure the representation actually sent to the model.

### Verify the change

Edit only `work/ContextPack.java` for the repair. Leave the approved cases and [runner](../code/chapter-17/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-17/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class ContextPack {
    public static String run(String input) {
        String[] parts = input.split(":");
        int budget = Integer.parseInt(parts[0]);
        var sizes = new HashMap<String,Integer>();
        for (String item : parts[1].split(" ")) {
            var pair = item.split("/");
            sizes.put(pair[0], Integer.parseInt(pair[1]));
        }
        var pack = new ArrayList<String>();
        for (String key : List.of("rule","case","code","log","history")) {
            boolean essential = Set.of("rule","case","code").contains(key);
            if (!sizes.containsKey(key) || sizes.get(key) > budget) {
                if (essential) return "INCOMPLETE";
                continue;
            }
            pack.add(key);
            budget -= sizes.get(key);
        }
        return String.join(",",pack);
    }
}
```

### Additional experiment · Give the assistant more room and watch what changes

Allocate two units to the rule, three to the distinguishing case and four to the code. Together they require nine units. Raise the available budget one unit at a time. The useful observation is the first point at which a complete pack exists.

With eleven units, a five-unit log will not fit after the essentials, but a two-unit history will. At fourteen the log takes priority and the history drops out. A larger budget can therefore remove an optional item. The set of included items need not grow monotonically.

If the history contains the only recorded exception to a rule, calling it optional was the original mistake. Promote that exception into the reviewed case or rule before optimizing the pack. The selection algorithm cannot discover the importance of facts that were classified incorrectly.

Run [the experiment](../code/chapter-17/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for 6:history/2 code/4 log/5 rule/2
Expected INCOMPLETE, saw rule,code
Checks = 40, failures = 15
```

**Reference observation**

```text
Checks = 40, failures = 0
```

The [PowerShell runner](../code/chapter-17/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ContextPack.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int budget = 1; budget <= 20; budget++) {
            String prefix = budget + ":history/2 code/4 log/5 rule/2";
            expect(prefix, "INCOMPLETE");
            String essentials = "rule,case,code";
            String answer;
            if (budget < 9) answer = "INCOMPLETE";
            else if (budget < 11) answer = essentials;
            else if (budget < 14) answer = essentials + ",history";
            else if (budget < 16) answer = essentials + ",log";
            else answer = essentials + ",log,history";
            expect(prefix + " case/3", answer);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 17.5 Design the handoff after compaction

Keep a concise working record with the current baseline, decision, observed failure, changed files and next verification step. Preserve links to authoritative artifacts. After a long conversation is condensed, re-read the active rule and the counterexample before authorizing an edit. A summary can omit the word *first* while preserving the rest of a sentence.

## 17.6 Exercises and review notes

**1. Two current-looking rules disagree.** Resolve authority before optimizing the context window. A larger allowance will not decide which rule governs.

**2. History fits but the example does not.** Return INCOMPLETE. A fallback can split the investigation into smaller tasks while retaining the governing example in each decision.

**3. Add a confidential trace.** The educational packer has no permission model. Prepare an authorized, minimized input before calling it. A low token cost is not a reason to include a sensitive record.

A second agent often receives less history than the first. Chapter 18 makes the handoff itself an explicit contract.

[← Chapter 16](chapter-16.md) · [Contents](contents.md) · [Chapter 18 →](chapter-18.md)
