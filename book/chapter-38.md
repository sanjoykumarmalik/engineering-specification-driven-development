# Chapter 38 · Executing a GSD Phase and Recovering Interrupted Work

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VII · GSD Core

[← Chapter 37](chapter-37.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-38/README.md) · [Chapter 39 →](chapter-39.md)

## 38.1 A green timer and a silent desk

The first plan finishes. The timing tests pass. Ravi is called into a shift meeting and closes the session. When Anika returns, the desk still fails to remind Meera after a second offer.

She has two plausible explanations. The earlier session may have changed the threshold without saving its work, or the timer may be entirely correct and the second plan unfinished. The first thing she needs is a reliable account of what is already true in the checkout.

This chapter follows the two changes to an observed result. Along the way we will distinguish a saved patch, a successful test, an execution summary and a product demonstration.

![A resumed session establishes current behavior before deciding what work remains.](images/chapter-38/decision.png)

*Figure 38.1 · A resumed session establishes current behavior before deciding what work remains.* [Mermaid source](images/chapter-38/decision.mmd)

## 38.2 Execute in the live project

Use the reviewed live plans from Chapter 37. Capture a local baseline before execution. A GSD workflow can create commits. A working-tree diff alone can therefore be empty after substantial changes.

```powershell
Set-Location (Join-Path $HOME 'north-live')
$before = git rev-parse HEAD
git status --short
pwsh -NoProfile -File .\test-1.ps1
pwsh -NoProfile -File .\test-2.ps1
```

For the reference division into waves, invoke `/gsd-execute-phase 1 --wave 1` in the live Claude Code project. Check the installed command and your live plan index before assuming a particular wave number. Inspect what ran, the files changed and the resulting summary. Use a disposable project with no remote deployment targets. Remain within the approved code exercise.

If you want to rehearse an interruption, use `/gsd-pause-work` at a safe stopping point after the first change has settled. Start a new session and use `/gsd-resume-work`. Review what the handoff claims against the current repository. Only after accounting for the earlier work should you authorize the remaining wave, for example `/gsd-execute-phase 1 --wave 2` for the reference division.

### Reconcile the handoff

| Evidence | Question it answers | Question it leaves open |
| :--- | :--- | :--- |
| Git history | Which changes were committed? | Did they satisfy the examples? |
| Working directory | Which edits are still local? | Which task authorized them? |
| Execution summary | What did the previous session report? | Is it still true after subsequent edits? |
| Fresh independent run | How does this checkout behave? | Was the same candidate shown to the user? |

When an engineer says the timer is fixed, check `test-1.ps1` against the current source. When the summary names a commit, inspect that commit and any later edits to its inputs. If the evidence disagrees, stop assigning credit and reproduce the smallest discrepancy.

## 38.3 A deterministic route without a model

Keep the `$book` variable from Chapter 34 set to the extracted repository root. Start from the `north-reference` starter built in Chapter 34. This exercise replaces only the two deliberate defects in that disposable project. Keep any personal repairs elsewhere. It does not create GSD execution summaries.

```powershell
$book = (Resolve-Path $book).Path
$reference = Join-Path $HOME 'north-reference'
Set-Location $reference
Copy-Item "$book\code\chapter-36\completed\ReminderWindow.java" . -Force
pwsh -NoProfile -File .\test-1.ps1
if ($LASTEXITCODE -ne 0) { throw 'Timer failed' }
pwsh -NoProfile -File .\test-2.ps1
```

The first command suite now passes. The second still fails C03, C06 and C08 because the earlier ledger treats a whole case as one reminder opportunity. Determine which input field is missing from the identity before copying the second reference.

```powershell
Copy-Item "$book\code\chapter-38\completed\ReminderLedger.java" . -Force
pwsh -NoProfile -File .\test-2.ps1
if ($LASTEXITCODE -ne 0) { throw 'Inspect the ledger and pilot' }
```

### Inspect the observer

[Pilot.java](../code/chapter-38/workshop/Pilot.java)

```java
import java.util.*;

public final class Pilot {
    record Observation(String site, String episode, String generation, String owner,
                       String status, int opened, int now) {}

    static List<String> simulate(List<Observation> observations) {
        var results = new ArrayList<String>();
        var accepted = new StringJoiner(" ");
        for (var o : observations) {
            String state = ReminderWindow.run(o.status() + "/" + o.opened() + "/" + o.now());
            if (!state.equals("DUE")) {
                results.add(state);
                continue;
            }
            accepted.add(o.site() + "/" + o.episode() + "/" + o.generation());
            String ledger = ReminderLedger.run(accepted.toString());
            String decisions = ledger.split(" ")[0];
            results.add(decisions.endsWith("NEW") ? "SHOW-" + o.owner() : "SEEN");
        }
        return results;
    }

    public static void main(String[] args) {
        var history = List.of(
            new Observation("N", "E41", "1", "M", "pending", 0, 299),
            new Observation("N", "E41", "1", "M", "pending", 0, 300),
            new Observation("N", "E41", "1", "M", "pending", 0, 301),
            new Observation("N", "E41", "1", "M", "withdrawn", 0, 302),
            new Observation("N", "E41", "2", "M", "pending", 303, 603),
            new Observation("N", "E42", "1", "R", "accepted", 303, 603),
            new Observation("S", "E41", "1", "A", "pending", 303, 603));
        var actual = simulate(history);
        var expected = List.of("WAIT", "SHOW-M", "SEEN", "CLOSED", "SHOW-M", "CLOSED", "SHOW-A");
        System.out.println(actual);
        if (!actual.equals(expected)) throw new AssertionError(expected);
    }
}
```

The program replays the accumulated eligible tokens on every new due observation. That keeps the two chapter interfaces unchanged and makes each history inspectable. For n eligible observations the ledger processes exactly n(n + 1)/2 tokens across all calls. This quadratic work is a deliberate cost of a small teaching observer. A running service would update maintained state incrementally.

The record holds an owner supplied by the fixture. Its fields cannot be reassigned by the observer. The fixture does not authenticate that owner, guarantee a coherent database snapshot or prove that a real supervisor saw anything.

### Read the output as a story

```text
[WAIT, SHOW-M, SEEN, CLOSED, SHOW-M, CLOSED, SHOW-A]
```

The first three observations cover threshold and retry. The fourth records a withdrawal. The fifth is the key to the second repair. Meera has opened a new offer for the same case. Her earlier reminder cannot satisfy this new obligation. The sixth demonstrates suppression after acceptance. The seventh gives a second site and owner the same local case number. This final output also defeats an observer that always prints M.

## 38.4 Java workshop · ReminderLedger

**Working directory** · [code/chapter-38](../code/chapter-38/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each token is an already eligible site/case/offer identity. Identical tokens are retries. The output records the order of NEW and SEEN decisions and the number of distinct reminder intentions. Each row represents one tenant.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | N/E41/1 | NEW count=1 | One eligible offer |
| C02 | N/E41/1 N/E41/1 | NEW,SEEN count=1 | Repeat scan |
| C03 | N/E41/1 N/E41/2 | NEW,NEW count=2 | Reoffer |
| C04 | N/E41/1 S/E41/1 | NEW,NEW count=2 | Different site |
| C05 | N/E41/1 N/E42/1 | NEW,NEW count=2 | Different case |
| C06 | N/E41/1 N/E41/2 N/E41/1 | NEW,NEW,SEEN count=2 | Late retry |
| C07 | N/E41/1 N/E41/1 N/E41/1 | NEW,SEEN,SEEN count=1 | Repeated scan |
| C08 | N/E41/2 N/E41/1 | NEW,NEW count=2 | Identity independent of order |

**Claude Code review brief**

> Predict which input histories would distinguish a key containing site and case from a key that also contains generation. Explain why the same recipient can legitimately receive two distinct reminders.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-38/starter/ReminderLedger.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected NEW,NEW count=2, saw NEW,SEEN count=1
PASS C04
PASS C05
FAIL C06 expected NEW,NEW,SEEN count=2, saw NEW,SEEN,SEEN count=1
PASS C07
FAIL C08 expected NEW,NEW count=2, saw NEW,SEEN count=1
Cases = 8, failures = 3
```

The starter replaces every generation with a constant. Deduplication appears to work until the user makes a new offer. Preserve the original generation in the typed key. A retry must supply the same generation it had before. Generating a fresh ID on every scan would introduce the opposite defect.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ReminderLedger.java`. Keep the [case table](../code/chapter-38/specifications/cases.md) and [test reader](../code/chapter-38/tests/Checks.java) unchanged. Run these commands after the repair.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

**Expected for each variant** · `Cases = 8, failures = 0` · exit 0

### Complete reference implementation

```java
import java.util.*;

public final class ReminderLedger {
    record Offer(String site, String episode, String generation) {}
    public static String run(String input) {
        var sent = new HashSet<Offer>();
        var log = new StringJoiner(",");
        for (String token : input.split(" ")) {
            var p = token.split("/");
            var key = new Offer(p[0], p[1], p[2]);
            log.add(sent.add(key) ? "NEW" : "SEEN");
        }
        return log + " count=" + sent.size();
    }
}
```

## 38.5 Can repeated scans suppress a later offer?

A scanner can see the same pending offer many times. It must remember the offer generation, even when the recipient stays the same. A repeated observation for an older generation is included only to exercise identity. Eligibility must be rechecked separately.

Run the [generated checks](../code/chapter-38/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for N/E41/1 N/E41/2
Expected NEW,NEW count=2, saw NEW,SEEN count=1
Checks = 30, failures = 30
```

The reference result is `Checks = 30, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ReminderLedger.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int copies = 1; copies <= 30; copies++) {
            String scans = "N/E41/1 ".repeat(copies) + "N/E41/2";
            expect(scans, "NEW" + ",SEEN".repeat(copies - 1) + ",NEW count=2");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 38.6 Decide what to put in the summary

A useful execution summary identifies the starting revision, changed files, observation commands and results, and the limits of those results. Include unexpected deviations. If an operator had to correct the fixture to run the test, preserve that fact and separate the corrected input from the implementation change.

In the live project compare the saved baseline with the new checkout.

```powershell
git log --oneline "$before..HEAD"
git diff --name-status $before
git status --short --untracked-files=all
```

**Exercise.** The ledger survives repeated scans during one run. What happens after restart? The Java set is lost. A fresh run can emit an intention again. A durable service needs an operation identity persisted across processes and a recovery design such as the one explored in Chapter 14.

**Exercise.** A new observation arrives for an older, withdrawn offer and is labeled pending. Should the ledger trust it? Eligibility belongs upstream. The fixture assumes an authoritative snapshot. In production validate the generation and current status before accepting new work. The ledger cannot infer a withdrawal it never received.

The desk now produces the expected seven observations. A supervisor still needs to tell us whether the labels mean what the team thinks they mean.

[← Chapter 37](chapter-37.md) · [Contents](contents.md) · [Chapter 39 →](chapter-39.md)
