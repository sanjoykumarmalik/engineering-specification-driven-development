# Chapter 27 · Closing an Epic with Evidence and a Retrospective

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part V · BMAD Method

[← Chapter 26](chapter-26.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-27/README.md) · [Chapter 28 →](chapter-28.md)

## 27.1 The last green build arrives late

At the end of the sprint, North's review dashboard changes from red to green. Nobody has pushed a repair. An older build has finished.

Ravi opens the latest notification and finds that it refers to revision 6. The failure the team was discussing belongs to revision 7. Both observations are genuine. Only one can help decide whether the current work is ready.

A retrospective is often remembered for the conversation in the room. Its value here depends on what the team can reconstruct after the conversation ends. We need a record of the result, the disagreements, the evidence that supported the decision and a small number of follow-up actions that someone can close.

![Evidence readiness and epic acceptance are separate decisions.](images/chapter-27/decision.png)

*Figure 27.1 · Evidence readiness and epic acceptance are separate decisions.* [Mermaid source](images/chapter-27/decision.mmd)

## 27.2 Reconstruct the North epic

Start with the [sample PRD](../code/chapter-23/specifications/product-requirements.md). REQ-1 concerns visibility. REQ-2 concerns initial responsibility. REQ-3 governs the transfer. The owner restriction in INV-2 makes a forwarded invitation interesting. The new withdrawal story adds a second actor relationship that the PRD alone cannot fully explain.

| Claim a colleague might make | Evidence you can inspect | Limit of that evidence |
| :--- | :--- | :--- |
| The correct site can see open reviews. | Chapter 22 mixed queue examples | No live authentication boundary |
| A first claim preserves one owner. | Chapter 24 serialized commands | No competing database clients |
| A forwarded invitation cannot be accepted by a colleague. | Chapter 25 C03 and C08 | Actor identities supplied by the fixture |
| Withdrawal has one winner. | Chapter 26 C04 and C05 | Sequential model only |

North has enough material for a design review. Describing this as a production pilot would require evidence about real operating conditions that the exercise has never collected. State the decision at the level the observations support.

### Assemble a real retrospective with BMAD

The `/bmad-retrospective` workflow in the Chapter 21 snapshot expects a finished epic folder in the BMAD ticket tree. It can draw on story files, plans, changes and commit history. The book's chapter directories are teaching snapshots. They do not contain an authentic sequence of team commits. Use a completed disposable epic for an interactive run. If you have only the book, use the manual evidence exercise below and preserve that distinction in your report.

In the initialized project, inspect the ticket tree before asking the workflow to summarize it.

```powershell
uv run .\_bmad\method\scripts\tickets.py --project-root "$PWD" status
git status --short
git log -5 --oneline
```

A fresh installation may report that it has no active initiative. Select the actual epic through the project workflow before requesting a retrospective. An empty history is a finding. Do not create a fictional implementation history to make a retrospective look finished. If you have a completed local epic, identify it when invoking the skill and use this brief.

> Separate observed defects, remaining uncertainties and proposed product changes. Attach a story and an artifact to each claim. For every action name an owner and a condition that would close it. Leave the deployment decision open where evidence is missing.

Read the result against this [worked retrospective](../code/chapter-27/workshop/retrospective.md). Ask which claim a future engineer could disprove. “Review quality improved” is hard to evaluate. “C08 continues to pass after an unauthorized attempt” has a clear test.

## 27.3 The missing result that sorting cannot fix

Suppose revision 7 passed. Revision 8 exists, but its build has yet to report. A program that selects the highest observed revision will confidently select 7. You need a second source of information to know that 8 exists.

Keep a candidate manifest outside the result stream. Freeze the set of story identities and expected revisions for the review. For each story match the expected revision, the test suite and its execution environment. Treat a missing exact match as pending. A new commit either changes that manifest or belongs to a different review. Make the choice explicit.

The exercise below teaches one narrow part of the problem. It handles delayed observations among known revisions. Deliberately try the missing-revision example after the lab. Seeing a limit in a passing program is one of the most valuable skills in specification work.

## 27.4 Java workshop · EpicEvidence

**Working directory** · [code/chapter-27](../code/chapter-27/README.md) · JDK 21 and PowerShell 7

### Make a prediction

The first token lists required story IDs separated by commas. Later tokens are story/revision/outcome observations in arrival order. The highest positive revision per story wins. Identical copies are allowed. Conflicting observations for the same revision are outside this model.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A A/1/pass | REVIEW | Evidence present |
| C02 | A,B A/1/pass | OPEN B | Missing story |
| C03 | A,B B/1/fail A/2/fail | OPEN A,B | Report both |
| C04 | A A/2/fail A/1/pass | OPEN A | Late green result |
| C05 | A A/2/pass A/1/fail | REVIEW | Late red result |
| C06 | A A/1/fail A/2/pass | REVIEW | Current repair |
| C07 | A A/1/pass A/1/pass | REVIEW | Duplicate result |
| C08 | A,B X/1/pass | OPEN A,B | Unrelated evidence |

**Claude Code review brief**

> Classify the evidence in C04 and C05. Explain which observation arrived last and which one should determine the result. Describe one history that the fixture cannot distinguish. Avoid any release recommendation.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-27/starter/EpicEvidence.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected OPEN A, saw REVIEW
FAIL C05 expected REVIEW, saw OPEN A
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

The faulty merge keeps the last arriving observation. The correction compares revision numbers within a story. Never compare revision numbers across unrelated stories. The returned word REVIEW means the packet can go to a reviewer. It carries no deployment authority.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/EpicEvidence.java`. Keep the [case table](../code/chapter-27/specifications/cases.md) and [test reader](../code/chapter-27/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class EpicEvidence {
    record Finding(int revision, String result) {}
    public static String run(String input) {
        var tokens = input.split(" ");
        var latest = new HashMap<String, Finding>();
        for (int i = 1; i < tokens.length; i++) {
            var parts = tokens[i].split("/");
            var incoming = new Finding(Integer.parseInt(parts[1]), parts[2]);
            latest.merge(parts[0], incoming,
                    (a,b) -> a.revision() > b.revision() ? a : b);
        }
        var open = new TreeSet<String>();
        for (String id : tokens[0].split(",")) {
            var item = latest.get(id);
            if (item == null || !item.result().equals("pass")) open.add(id);
        }
        return open.isEmpty() ? "REVIEW" : "OPEN " + String.join(",", open);
    }
}
```

## 27.5 Does transport order determine the review packet?

Advance the candidate revision while replaying old evidence last. A trustworthy packet is invariant under these two arrival orders. No conclusion follows about revisions that never produced a result. Compare the packet with a separate manifest of the expected revisions.

Run the [generated checks](../code/chapter-27/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for A A/2/fail A/1/pass
Expected OPEN A, saw REVIEW
Checks = 46, failures = 23
```

The reference result is `Checks = 46, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = EpicEvidence.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int revision = 2; revision <= 24; revision++) {
            String current = "A/" + revision + "/fail";
            expect("A " + current + " A/1/pass", "OPEN A");
            expect("A A/1/pass " + current, "OPEN A");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 27.6 From a retrospective finding to a maintained improvement

The two most interesting mistakes in HAND-3 and HAND-4 have a common feature. A developer tested the intended actor but missed another actor whose action looked plausible. One additional prompt at product review might expose both errors.

Propose the question “Who can try this operation and still be refused?” Then decide where it belongs. A note in one ticket helps the next developer on that ticket. A product template reaches the next epic. A review lens reaches a code change. An executable check can verify the presence of two examples but cannot judge whether they express the right authority.

**Exercise.** The archive contains two inconsistent results for revision 7. Should the last result win? The input contract excludes that case. In a real system retain both run identities and require an explicit supersession or investigation policy. Throwing away the failed run would make an intermittent defect hard to recover.

**Exercise.** Give the follow-up action a stopping condition. “Improve reviews” has none. “For the next two handover stories, record a rejected command and verify that the intended actor can still proceed” can be evaluated at the next retrospective.

Part VI takes this finding into BMAD itself. We will change what a role sees, what an interview asks and what a reviewer checks, then remove those changes and verify that the original behavior is recoverable.

[← Chapter 26](chapter-26.md) · [Contents](contents.md) · [Chapter 28 →](chapter-28.md)
