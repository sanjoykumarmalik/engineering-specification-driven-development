# Chapter 49 · Connecting OpenSpec Tasks to Executable Acceptance Evidence

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IX · OpenSpec

[← Chapter 48](chapter-48.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-49/README.md) · [Chapter 50 →](chapter-50.md)

## 49.1 A green result from before lunch

Ravi brings a passing test report to the review. Maya opens the revision history. At 12:10 the checks passed. At 12:18 a developer simplified the comparison. At 12:23 somebody marked the task complete.

“Which version did you run?”

That question is the starting point for a useful evidence system. A task records an intention and a progress mark. An observation records what happened to a particular subject under particular conditions. This chapter joins the two without asking a checkbox to carry more information than it contains.

![Join progress and observations before asking a reviewer to rely on a completed task.](images/chapter-49/decision.png)

*Figure 49.1 · Join progress and observations before asking a reviewer to rely on a completed task.* [Mermaid source](images/chapter-49/decision.mmd)

## 49.2 Give each checkbox a verifiable object

[tasks.md](../code/chapter-49/workshop/tasks.md)

```markdown
## 1. Rehearse the replacement

- [ ] 1.1 Compare the complete pending block and the unchanged closed block with the approved document.
- [ ] 1.2 Run the snapshot table and confirm eight cases pass.
- [ ] 1.3 Run the generated snapshot matrix and check the process result.
```

These are the actual classroom tasks used during the joint rehearsal. Each has a stopping condition. The first can succeed while the implementation is wrong. The second checks a selected set of examples, including compound failures. The third varies revisions systematically, leaving site and status fixed. None demonstrates how a supervisor interprets the sentence.

Here is a possible evidence record for a hypothetical candidate named c8. The symbol is deliberately short so that it is easy to see what changes in the lab.

| Task | Subject | Observed result | Review disposition |
| :--- | :--- | :--- | :--- |
| 1.1 | c8 | Both document sections agree | Inspect wording |
| 1.2 | c7 | Eight checks passed | Replay on c8 |
| 1.3 | c8 | One hundred checks passed | Inspect range and oracle |

Rerunning only the matrix will never close 1.2. The matrix contains no site mismatch. Reusing its hundred passes to replace the eight named checks silently changes the review contract.

## 49.3 Identify the subject without a circular dependency

Hashing a working directory including the report you are about to write creates a moving target. Define the inputs first. Record the implementation revision, selected fixture revision, test runner, toolchain and policy version. Place the results outside that input set. If editing progress changes the commit ID, record how the tested tree relates to the final candidate or replay the final tree in CI. Never assume that two revisions differ only in checkboxes.

Use this small local inspection from the chapter’s lab directory. It lists source and fixture fingerprints for the adjacent Chapter 48 exercise. A reader with the same files can reproduce the calculation. Line-ending conversion can legitimately change the raw bytes.

```powershell
$lab = Resolve-Path ..\chapter-48
$paths = 'completed/Snapshot.java','tests/Checks.java','tests/Explore.java',
         'specifications/cases.md','scripts/verify.ps1','scripts/explore.ps1'
foreach ($path in $paths) {
    $digest = (Get-FileHash (Join-Path $lab $path) -Algorithm SHA256).Hash
    "$path $digest"
}
```

A fingerprint helps identify bytes. It does not establish that an independent runner actually executed them. Preserve runner identity, command, exit status and the raw observation with the subject. In a shared pipeline, collect that information outside the proposed code’s control. Keep the expected task inventory under independent review as well.

## 49.4 Work through a failed join

In the lab notation, write `c8 t1/done/c8/pass t2/done/c7/pass t3/done/c8/pass`. The answer should name t2. Change only c7 to c8. Now the answer permits review. Change the final verdict to fail. Even with all boxes marked, the program must name t3.

There is a subtler mistake. Remove t2 entirely. The tiny checker only knows about tasks supplied to it. A completely absent task produces no gap. Treat its input as the result of a left join starting from the approved inventory. For each missing observation insert a row such as `t2/done/-/-`. Reject duplicate keys before assembling the input. A partial join that starts from reports can quietly erase every task whose runner crashed.

## 49.5 Where OpenSpec fits

The joint rehearsal reads `openspec instructions apply --change joint --json` while all three tasks are open. It checks the count, compares the proposed text against the reviewed document and runs both suites before marking the training file. The script knows the precise fixture and owns its disposable working directory. Replacing every empty checkbox in an evolving team file would also complete any new unrelated task.

A safer shared workflow proposes specific task IDs, rereads their text, and stops if either the count or meaning changed since review. Ask Claude Code to draft a progress update containing links and unresolved facts. Let the external runner supply the actual results. A reviewer can then decide whether a rerun is necessary.

## 49.6 Java workshop · TaskProof

**Working directory** · [code/chapter-49](../code/chapter-49/README.md) · JDK 21 and PowerShell 7

### Make a prediction

The first token is the candidate ID. Each later token is a unique task ID, checkbox state, observed candidate and verdict. Dash means absent. A pass is current only when its subject matches.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | b T1/done/b/pass | REVIEW | Current |
| C02 | b T1/done/a/pass | OPEN T1 | Old candidate |
| C03 | b T1/open/b/pass | OPEN T1 | Unchecked |
| C04 | b T1/done/b/fail | OPEN T1 | Failed |
| C05 | b T1/done/-/- | OPEN T1 | No result |
| C06 | b T2/done/a/pass T1/open/b/pass | OPEN T1,T2 | Two problems |
| C07 | b T1/done/b/pass T2/done/b/pass | REVIEW | All present |
| C08 | b T1/done/b/pass T2/done/a/pass | OPEN T2 | One stale row |

**Claude Code review brief**

> Explain why a result of pass from c7 is insufficient for c8. Show the smallest record that reveals the defect, then test a missing observation represented by a dash. Identify the assumption that cannot be verified from the input alone.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-49/starter/TaskProof.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected OPEN T1, saw REVIEW
PASS C03
PASS C04
PASS C05
FAIL C06 expected OPEN T1,T2, saw OPEN T1
PASS C07
FAIL C08 expected OPEN T2, saw REVIEW
Cases = 8, failures = 3
```

The starter calculates current and ignores it. Include the equality check in the condition that accumulates open tasks. Preserve every discrepancy so that the reviewer can request a single rerun covering all stale results.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/TaskProof.java`. Keep the [case table](../code/chapter-49/specifications/cases.md) and [test reader](../code/chapter-49/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class TaskProof {
    public static String run(String input) {
        var p = input.split(" ");
        var gaps = new TreeSet<String>();
        for (int i = 1; i < p.length; i++) {
            var t = p[i].split("/");
            boolean done = t[1].equals("done");
            boolean current = p[0].equals(t[2]);
            if (!done || !current || !t[3].equals("pass")) gaps.add(t[0]);
        }
        return gaps.isEmpty() ? "REVIEW" : "OPEN " + String.join(",", gaps);
    }
}
```

## 49.7 Can a stale result disappear in a long task list?

Move one obsolete result through all positions. Require the precise task ID in the diagnostic. A program that merely returns OPEN for every input cannot pass these observations.

Run the [generated checks](../code/chapter-49/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for b T1/done/a/pass T2/done/b/pass T3/done/b/pass T4/done/b/pass T5/done/b/pass T6/done/b/pass T7/done/b/pass T8/done/b/pass T9/done/b/pass T10/done/b/pass T11/done/b/pass T12/done/b/pass T13/done/b/pass T14/done/b/pass T15/done/b/pass T16/done/b/pass T17/done/b/pass T18/done/b/pass T19/done/b/pass T20/done/b/pass T21/done/b/pass T22/done/b/pass T23/done/b/pass T24/done/b/pass T25/done/b/pass T26/done/b/pass T27/done/b/pass T28/done/b/pass T29/done/b/pass T30/done/b/pass T31/done/b/pass T32/done/b/pass
Expected OPEN T1, saw REVIEW
Checks = 32, failures = 32
```

The reference result is `Checks = 32, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = TaskProof.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int stale = 1; stale <= 32; stale++) {
            var row = new StringJoiner(" ").add("b");
            for (int i = 1; i <= 32; i++) {
                row.add("T" + i + "/done/" + (i == stale ? "a" : "b") + "/pass");
            }
            expect(row.toString(), "OPEN T" + stale);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 49.8 Practice a handover

A test engineer says the named suite is redundant because the generated sweep is larger. Answer with C06. Only a named case combines a site mismatch and withdrawal. Ask for a counterexample covered solely by the matrix as well. N at revisions 9 and 8 is one. The two suites explore different dimensions.

Now suppose the owner corrects a spelling mistake in the description of task 1.2. Must the team rerun? Under a whole-commit policy, yes. Under a reviewed input-manifest policy, reuse may be permitted if the task identity, meaning, executable inputs and environment are demonstrably unchanged. Record which rule you used before the deadline arrives.

A complete evidence record gives the team a reason to proceed. The next problem begins when the archive command appears to have finished and the terminal disappears.

[← Chapter 48](chapter-48.md) · [Contents](contents.md) · [Chapter 50 →](chapter-50.md)
