# Chapter 42 · Building an External Review Adapter for GSD Core

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VIII · Customizing and Extending GSD Core

[← Chapter 41](chapter-41.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-42/README.md) · [Chapter 43 →](chapter-43.md)

## 42.1 A one-character change that delays every reminder

The change is a single missing equals sign. A developer edits the timer so it now asks whether the age is greater than 300 seconds. At 299 seconds the offer still waits. At 301 it is still due. Most demonstrations look exactly as they did yesterday.

The shift meeting begins at 18:00. The offer was created at 17:55. This is precisely the instant at which the changed comparison gives the wrong answer.

Anika proposes a small review adapter. Give it the actual change and ask it to flag a suspicious timer expression. The team already has a Java test for this condition. Why add another check?

The test tells a developer that a particular history has failed. A review comment can point directly to the changed statement, explain why equality matters and name the exact histories worth rerunning. Each form of feedback has a different job. The integration is worthwhile only if that second form saves enough investigation to justify its upkeep.

![The external command supplies a review observation while the team retains responsibility for the decision.](images/chapter-42/decision.png)

*Figure 42.1 · The external command supplies a review observation while the team retains responsibility for the decision.* [Mermaid source](images/chapter-42/decision.mmd)

## 42.2 Locate the integration point before writing a program

Use the isolated GSD Core 1.25.0 project from Chapter 41. Inspect the installed shipping workflow locally. The inspection does not run the shipping workflow.

```powershell
$north = Join-Path $HOME 'north-profile-lab'
Set-Location $north
$ship = '.\.claude\gsd-core\workflows\ship.md'
Select-String -Path $ship -Pattern 'code_review_command|REVIEW_EXIT|INVALID_JSON' -Context 2,3
```

In this installation the external review appears in the shipping instructions after pull-request creation. The workflow obtains `workflow.code_review_command`, assembles a prompt with a diff, statistics and phase context, pipes it to the command and interprets a JSON result. It describes a 120-second timeout and retains a manual review path. A process failure or malformed output leads to a warning and a fallback. Even a successful external verdict leaves a human review option.

That position in the workflow is significant. If a team wants a check *before* any pull request is created, it must arrange that check earlier. If a team wants an independent condition before merge, it must configure and verify that separate condition. Installing this command alone establishes neither guarantee.

We will exercise the command locally, with real Git-generated diffs. No pull request, remote service or authenticated assistant is required. Do not invoke a shipping workflow merely to test a text adapter.

### Agree on a small contract

The installed workflow accepts a general review program. North implements one narrow rule for the exact teaching class. Its input is a text prompt on standard input. Its output is one JSON object on standard output. Diagnostic messages go to standard error. The distinction becomes important the first time a well-meaning developer adds a progress message.

| Observation | Exit | Meaning in the North adapter |
| :--- | :--- | :--- |
| Supported expression matches the approved spelling | 0 | APPROVED within the literal check's limited scope |
| Supported expression differs | 0 | REVISE with file, line and suggested tests |
| No eligible expression, missing delimiter or ambiguous input | 2 | No review result available |

A finding is a valid review result. Returning a process error for every finding would send useful diagnostics down the workflow's failure path. Conversely, returning an empty approval when the adapter found nothing it understood would misrepresent what it inspected.

### A worked example of the response

For the regressed statement on line 9, the local adapter produces the following object, formatted here for reading.

```json
{
  "verdict": "REVISE",
  "confidence": 100,
  "summary": "Literal timer comparison only. All other behavior remains unreviewed.",
  "issues": [
    {
      "severity": "high",
      "file": "ReminderWindow.java",
      "line_range": "9",
      "description": "The edited timer differs from the REM-01 boundary.",
      "suggestion": "Check pending at 299 and 300 seconds, then accepted at 300."
    }
  ]
}
```

The fixed confidence value is a convention for this deterministic text match. It has no statistical interpretation. In particular, it says nothing about whether REM-01 is implemented correctly in the rest of the application. If a dashboard treats this number as the probability of safe deployment, do not put the adapter on that dashboard.

## 42.3 Implement the boundary

The program below uses Node's standard library. It reads the prompt, locates the full diff, tracks the destination file and counts lines on the new side of each hunk. It looks for a deliberately restricted comparison in the exact root file used by the workshop.

[review.cjs](../code/chapter-42/workshop/review.cjs)

```javascript
'use strict';
const fs = require('node:fs');

function inspect(prompt) {
  const lines = prompt.replaceAll('\\n', '\n').split(/\r?\n/);
  const start = lines.indexOf('Full diff:');
  if (start < 0 || lines.lastIndexOf('Full diff:') !== start)
    throw Error('Expected one Full diff marker');
  const issues = [];
  let file = '', line = 0, hunk = false, seen = 0;
  for (const row of lines.slice(start + 1)) {
    if (row.startsWith('diff --git ')) {
      file = '';
      hunk = false;
    } else if (!hunk && row.startsWith('+++ b/')) {
      file = row.slice(6);
    } else if (row.startsWith('@@ ')) {
      const match = row.match(/^@@ -\d+(?:,\d+)? \+(\d+)(?:,\d+)? @@/);
      if (!match) throw Error('Unsupported hunk header');
      line = Number(match[1]);
      hunk = true;
    } else if (hunk && row.startsWith(' ')) {
      line++;
    } else if (hunk && row.startsWith('+')) {
      const text = row.slice(1).trim();
      if (file === 'ReminderWindow.java' && /^return age\s*>/.test(text)) {
        seen++;
        if (!/^return age\s*>=\s*300\s*\? "DUE" : "WAIT";$/.test(text)) {
          issues.push({
            severity: 'high', file, line_range: String(line),
            description: 'The edited timer differs from the REM-01 boundary.',
            suggestion: 'Check pending at 299 and 300 seconds, then accepted at 300.'
          });
        }
      }
      line++;
    }
  }
  if (!seen) throw Error('No supported timer expression in added lines');
  return {
    verdict: issues.length ? 'REVISE' : 'APPROVED',
    confidence: 100,
    summary: 'Literal timer comparison only. All other behavior remains unreviewed.',
    issues
  };
}
try {
  const prompt = fs.readFileSync(0, 'utf8');
  process.stdout.write(JSON.stringify(inspect(prompt)) + '\n');
} catch (error) {
  console.error(error.message);
  process.exitCode = 2;
}
```

### Count a line on the correct side of a diff

A unified diff describes two files at once. A deleted line consumes an old line number. An added line consumes a new one. An unchanged context line consumes both. This adapter reports a finding against the candidate, so it needs the new side.

Imagine a hunk beginning at new line 6. Three unchanged lines take you to line 9. A deletion removes the old comparison without consuming a new line. The replacement therefore belongs to new line 9. Incrementing the counter for the deletion would direct the reviewer to line 10.

The program also recognizes the two newline representations used in this rehearsal. One fixture joins prompt sections with physical newlines. Another supplies literal backslash-n separators around the diff. Replacing those sequences globally is convenient for the narrow timer fixture. It can distort a real source line that contains an escaped newline. A production adapter should receive an unambiguous structured input or separate the original diff from the human prompt before parsing.

### Evaluate an unsupported input honestly

Rename the timer class or replace the comparison with a method call. The adapter can return unsupported input. If another matching statement is present in the same patch, it can still review that one while missing the rewritten statement. It also cannot determine which branch actually executes.

Even a semantically correct expression such as `age > 299` yields a finding under this deliberately literal convention. For integer ages that expression is equivalent to `age >= 300`. A reviewer can close the finding with a short explanation or adopt a different implementation rule. Keep a record of false positives before expanding the check.

A general diff reader must handle paths with quoting, renames, multiple hunks, alternate encodings and files too large to buffer. This example reads the complete synthetic prompt and supports the simple paths from the book. It performs no evaluation of instructions in the prompt. Its only output is a decision about matching text.

## 42.4 Run the integration without shipping

Start at the cumulative repository root. The [local test](../code/chapter-42/scripts/review-test.ps1) creates a disposable repository. It registers a command in a temporary configuration, reads it through the installed GSD helper and calls the program with the known arguments. The test never executes arbitrary returned configuration text as a shell command.

```powershell
$book = (Get-Location).Path
$north = Join-Path $HOME 'north-profile-lab'
& "$book\code\chapter-42\scripts\review-test.ps1" -Project $north
```

[contract.txt](../code/chapter-42/expected-output/contract.txt)

```text
PASS review command round trip
PASS completed APPROVED
PASS completed APPROVED
PASS starter REVISE
PASS starter REVISE
PASS three unsupported inputs
```

The two pairs of identical verdicts correspond to the two newline forms. The repair and regression are generated by staging one version of the Chapter 36 class and supplying the other as the working change. The final check requires exit 2 and no JSON for each of the three unsupported prompts.

This experiment uses the staged-to-working comparison in a temporary checkout. The installed shipping instructions describe a base-branch-to-HEAD comparison. These are different ways of selecting changes. Our test verifies the reader on controlled diff text. A team also needs a separate test that the intended base revision is selected in its own workflow.

### Try the command yourself

The following PowerShell example sends a small complete prompt directly to the program. Run it from the Chapter 42 directory. The abbreviated source history contains one replacement and no context lines.

```powershell
$promptText = @'
Phase context: REM-01
Full diff:
diff --git a/ReminderWindow.java b/ReminderWindow.java
--- a/ReminderWindow.java
+++ b/ReminderWindow.java
@@ -9 +9 @@
-        return age >= 300 ? "DUE" : "WAIT";
+        return age > 300 ? "DUE" : "WAIT";
'@
$result = $promptText | node ./workshop/review.cjs
if ($LASTEXITCODE -ne 0) { throw 'No usable review was returned' }
($result | ConvertFrom-Json).issues | Format-List
```

For a future integration, place the reviewed program at a stable project-relative path and inspect the command as a team-owned setting. The fixture uses `node review.cjs` with the script at the temporary project root. If your host changes working directories, test path resolution there. Keep real customer changes out of any unapproved external review destination.

### Ask Claude Code to challenge the approach

> Read review.cjs and the timer examples. Give one semantically correct change the reviewer would flag and one incorrect implementation it could miss. Identify the exact evidence that could settle each disagreement. Do not run the shipping workflow or modify project configuration.

A useful answer might construct a new bug in the calculation of age while preserving the comparison exactly. That is the reason the independent shifted-start tests matter.

## 42.5 Java workshop · ReviewOutcome

**Working directory** · [code/chapter-42](../code/chapter-42/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each observation is process-result/payload/verdict/issue-count. The outer process records ok, timeout or error. A decoder classifies the body as json or bad. The remaining fields are pre-extracted test values. This consumer is a stricter local policy for a narrow review.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | ok/json/APPROVED/0 | NO_FINDING | Clean narrow review |
| C02 | ok/json/REVISE/2 | TRIAGE | Two observations |
| C03 | ok/json/APPROVED/1 | INCONSISTENT | Contradictory evidence |
| C04 | ok/json/REVISE/0 | INCONSISTENT | Nothing actionable |
| C05 | timeout/json/APPROVED/0 | UNAVAILABLE | Incomplete execution |
| C06 | error/bad/none/0 | UNAVAILABLE | Process result first |
| C07 | ok/bad/APPROVED/0 | MALFORMED | Decoder rejected output |
| C08 | ok/json/MAYBE/0 | UNKNOWN | Unsupported verdict |

**Claude Code review brief**

> Classify a completed review that returns APPROVED alongside one issue. Now imagine the process timed out after emitting the same text. Which observation is trustworthy in each case? Keep process success separate from product acceptance.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-42/starter/ReviewOutcome.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected INCONSISTENT, saw NO_FINDING
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

The starter accepts every APPROVED label even when an issue accompanies it. The local consumer requires zero issues for that verdict. A nonzero process outcome takes precedence over text that happens to look valid. These additional consistency rules belong to North's consumer and should not be attributed to the unmodified GSD workflow.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ReviewOutcome.java`. Keep the [case table](../code/chapter-42/specifications/cases.md) and [test reader](../code/chapter-42/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class ReviewOutcome {
    public static String run(String input) {
        var p = input.split("/");
        if (!p[0].equals("ok")) return "UNAVAILABLE";
        if (!p[1].equals("json")) return "MALFORMED";
        int issues = Integer.parseInt(p[3]);
        return switch (p[2]) {
            case "APPROVED" -> issues == 0 ? "NO_FINDING" : "INCONSISTENT";
            case "REVISE" -> issues > 0 ? "TRIAGE" : "INCONSISTENT";
            default -> "UNKNOWN";
        };
    }
}
```

## 42.6 What if a convincing approval arrives on a failed process?

Deliberately pair the same output with different process states. A timeout after writing the verdict is still an incomplete run. Only a successful process reaches the consistency check. The exercise models already decoded fields. It leaves size limits, text decoding and JSON validation to the actual adapter boundary.

Run the [generated checks](../code/chapter-42/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for ok/json/APPROVED/1
Expected INCONSISTENT, saw NO_FINDING
Checks = 80, failures = 20
```

The reference result is `Checks = 80, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ReviewOutcome.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 20; n++) {
            expect("ok/json/APPROVED/" + n, "INCONSISTENT");
            expect("ok/json/REVISE/" + n, "TRIAGE");
            expect("error/json/APPROVED/" + n, "UNAVAILABLE");
            expect("timeout/json/REVISE/" + n, "UNAVAILABLE");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 42.7 Conduct a design review before expanding coverage

**Exercise 1. A debug line appears before the JSON.** How should the caller respond? Treat the standard output as malformed. Send diagnostics to standard error and repeat the run. A parser that searches for the first opening brace can silently accept a different object from a mixed log.

**Exercise 2. An unrelated documentation patch produces exit 2.** Is the change defective? There is no supported timer change. The program cannot provide its narrow observation. A larger integration could route unrelated patches elsewhere before invoking it. Avoid interpreting unavailable coverage as evidence of a product failure.

**Exercise 3. A team wants this check to block a release.** Inspect the location of the external-review step and its fallback behavior. Then define an independent verification command that operates on a fixed candidate, with an explicit result when required evidence is absent. Keep the advisory comment useful even when a separate control makes the release decision.

### A review metric worth collecting

For the next ten eligible timer changes, record supported patches, findings, confirmed defects, false alarms and time to resolve. Also record important misses discovered by tests or human review. A growing number of comments can indicate a noisy detector. A useful detector makes a recurring mistake cheaper to find and easier to explain.

The adapter can direct attention to a line. Deciding whether the exact candidate meets the agreed behavior takes a separate observation. Chapter 43 builds that observation from a clean set of checks.

[← Chapter 41](chapter-41.md) · [Contents](contents.md) · [Chapter 43 →](chapter-43.md)
