# Chapter 32 · A Runnable Acceptance Check for BMAD Stories

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VI · Customizing and Extending BMAD

[← Chapter 31](chapter-31.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-32/README.md) · [Chapter 33 →](chapter-33.md)

## 32.1 A convincing paragraph and an empty cell

The new story says, “Only the outgoing lead may withdraw an offer.” It includes a successful example and a link to a passing test. The product manager asks what happens when the recipient tries to withdraw. The author points back to the word *only*.

A developer can implement the successful example without noticing that word. A reviewer can read right past it. North decides that each authority clause in this workshop should identify at least one positive and one negative observation.

This chapter introduces a small external check that an engineer can run after BMAD planning. It checks the declared relationship between clauses and witnesses. Then a project skill helps the reviewer decide whether those witnesses actually say what the author claims.

![A structural check is the first of three tests for usable acceptance evidence.](images/chapter-32/decision.png)

*Figure 32.1 · A structural check is the first of three tests for usable acceptance evidence.* [Mermaid source](images/chapter-32/decision.mmd)

## 32.2 Design the handoff between a story and a program

Read the [HAND-4 change request](../code/chapter-26/workshop/HAND-4.md). Its human-readable table has a clause label and two scenario references. A reviewer can follow the links manually. For the exercise we maintain a deliberately simple export of the three rows.

[accepted.txt](../code/chapter-32/workshop/accepted.txt)

```text
AC1/C01/C02 AC2/C03/C04 AC3/C05/C08
```

An incomplete version omits the second witness for AC2.

[incomplete.txt](../code/chapter-32/workshop/incomplete.txt)

```text
AC1/C01/C02 AC2/C03/- AC3/C05/C08
```

The compact format has one line, one space between declarations and no free-text commentary. A slash divides fields. It is a teaching interface we own. BMAD has no obligation to produce it automatically. In a maintained integration, generate the register from a reviewed source and check that it belongs to the same revision as the story. Keeping two manually edited copies introduces a synchronization problem.

### Run the checker outside the assistant

From the Chapter 32 lab folder, use Java's source-file launcher. The reference class includes a main method, so no build tool is needed.

```powershell
java .\completed\StoryGate.java .\workshop\accepted.txt
$LASTEXITCODE
java .\completed\StoryGate.java .\workshop\incomplete.txt
$LASTEXITCODE
```

The first run prints `MAPPED` and exits zero. The second prints `GAP AC2` and exits one. Save both observations. A command that always returns success would look convincing with the first input alone.

### Try to fool a well-behaved checker

Write a new file that contains a real clause ID and two plausible, nonexistent case numbers. Keep the fixtures untouched.

```powershell
$trial = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
try {
    [IO.File]::WriteAllText($trial,'AC1/C901/C902')
    java .\completed\StoryGate.java $trial
    $LASTEXITCODE
} finally {
    Remove-Item -LiteralPath $trial -ErrorAction SilentlyContinue
}
```

This input passes. It also omits AC2 and AC3 altogether. Those observations tell us exactly what the gate lacks. It has no authoritative list of required clauses and no scenario index. If your release policy depends on either assertion, join the register to those independent sources before interpreting the result.

## 32.3 Add an explicit Claude Code review step

The following [project skill](https://code.claude.com/docs/en/skills) sits alongside the BMAD workflow. It is an example of extending the surrounding delivery process without editing vendor-owned files.

[SKILL.md](../code/chapter-32/workshop/SKILL.md)

```markdown
---
name: north-story-check
description: Review a North story against independent evidence after BMAD planning.
disable-model-invocation: true
---
Read HAND-4.md, accepted.txt and cases.md from this exercise root. For every clause, find the two case IDs, predict the decisions and explain why they test distinct behavior. Flag a missing ID, a duplicate witness or an unsupported business claim. Give a reviewer the exact local verification command for StoryGate.java. Do not edit files or claim a command passed without an observed result. Do not authorize publication.
```

To try it, begin at the repository root. Use an empty project for this exercise. The relative chapter references below assume the cumulative archive has been extracted.

```powershell
$review = Join-Path $HOME 'north-story-lab'
if (Test-Path $review) { throw 'Choose a fresh review directory' }
$slot = "$review\.claude\skills\north-story-check"
New-Item -ItemType Directory -Path $slot -Force | Out-Null
Copy-Item .\code\chapter-32\workshop\SKILL.md $slot
Copy-Item .\code\chapter-26\workshop\HAND-4.md $review
Copy-Item .\code\chapter-26\specifications\cases.md $review
Copy-Item .\code\chapter-32\workshop\accepted.txt $review
Copy-Item .\code\chapter-32\completed\StoryGate.java $review
Set-Location $review
java StoryGate.java accepted.txt
claude
```

Invoke `/north-story-check`. Compare its answer about AC3 with C05 and C08. C05 contains a successful acceptance followed by a stale withdrawal. C08 starts with a successful withdrawal and tests that a fresh second withdrawal is refused. Together they touch the boundary, but only the first history actually begins with a successful transfer. A reviewer might reasonably request the additional command history from Chapter 26. That judgment is beyond the register parser.

If you want the review to stop a merge, put the deterministic check in an independently managed job and define which inputs it reads. A project skill is useful for obtaining an explanation. Its existence cannot demonstrate that the job ran.

## 32.4 Java workshop · StoryGate

**Working directory** · [code/chapter-32](../code/chapter-32/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each clause is an ID, a positive witness and a negative witness separated by slashes. Dash means absent. IDs identify independent observations in the workshop register. Require unique clauses and two distinct witnesses. Report the first defect.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | AC1/C01/C02 | MAPPED | Pair |
| C02 | AC1/C01/- | GAP AC1 | Missing negative |
| C03 | AC1/-/C02 | GAP AC1 | Missing positive |
| C04 | AC1/-/- | GAP AC1 | No evidence |
| C05 | AC1/C01/C01 | REUSED AC1 | Same witness twice |
| C06 | AC1/C01/C02 AC1/C03/C04 | DUPLICATE AC1 | One clause repeated |
| C07 | AC1/C01/C02 AC2/C03/C04 | MAPPED | Two mappings |
| C08 | AC1/C01 | FORMAT | Malformed row |

**Claude Code review brief**

> Use C02, C03 and C04 to explain the difference between either field missing and both fields missing. Find another well-formed mapping that the structural checker would accept even though its evidence is useless.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-32/starter/StoryGate.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected GAP AC1, saw FORMAT
FAIL C03 expected GAP AC1, saw FORMAT
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

The starter uses a conjunction. A declaration with one missing entry falls through to a format error. It still exits unsuccessfully, which can hide the mistake in an exit-code-only test. Check the diagnostic category as well as the exit status. The correct result tells the author which clause lacks a witness.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/StoryGate.java`. Keep the [case table](../code/chapter-32/specifications/cases.md) and [test reader](../code/chapter-32/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class StoryGate {
    public static String run(String input) {
        Set<String> seen = new HashSet<>();
        for (String clause : input.split(" ")) {
            String[] p = clause.split("/", -1);
            if (p.length != 3 || !p[0].matches("AC[1-9][0-9]*")) return "FORMAT";
            if (!seen.add(p[0])) return "DUPLICATE " + p[0];
            if (p[1].equals("-") || p[2].equals("-")) return "GAP " + p[0];
            if (p[1].equals(p[2])) return "REUSED " + p[0];
            if (!p[1].matches("C[0-9]+") || !p[2].matches("C[0-9]+")) return "FORMAT";
        }
        return "MAPPED";
    }
    public static void main(String[] args) throws Exception {
        String input = java.nio.file.Files.readString(java.nio.file.Path.of(args[0])).strip();
        String result = run(input);
        System.out.println(result);
        if (!result.equals("MAPPED")) System.exit(1);
    }
}
```

## 32.5 What if the final clause is the only gap?

Place an incomplete mapping after a growing prefix of valid clauses. The parser must continue through all clauses. It deliberately checks shape rather than truth. A fabricated but well-formed witness still needs independent review.

Run the [generated checks](../code/chapter-32/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for AC1/C01/-
Expected GAP AC1, saw FORMAT
Checks = 50, failures = 25
```

The reference result is `Checks = 50, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = StoryGate.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        String prefix = "";
        for (int i = 1; i <= 25; i++) {
            String clause = "AC" + i;
            expect(prefix + clause + "/C01/-", "GAP " + clause);
            prefix += clause + "/C01/C02 ";
            expect(prefix.strip(), "MAPPED");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 32.6 Review the integration contract

| Failure | Suggested reporting owner | Evidence to retain |
| :--- | :--- | :--- |
| Register could not be read | Build maintainer | Path and process result |
| Mapping is incomplete | Story author | Clause ID and missing side |
| Referenced case is absent | Test maintainer | Scenario index and story revision |
| The two cases prove the wrong thing | Product reviewer | Expected decision and counterexample |
| Candidate fails the approved case | Implementer | Exact input, observed result and build |

**Exercise.** Can two clauses share a negative scenario? Yes, if that one history independently demonstrates both decisions. The local rule rejects reuse within a pair. A global uniqueness restriction would force redundant scenarios without improving their explanatory value.

**Exercise.** What if a condition has no meaningful negative example? Document why, give the exception an owner and narrow the rule's applicability. Entering a fake witness turns a review convention into paperwork.

North now has a template, shared guidance, a specialist reviewer and a runnable check. The real maintenance test comes when the underlying framework changes.

[← Chapter 31](chapter-31.md) · [Contents](contents.md) · [Chapter 33 →](chapter-33.md)
