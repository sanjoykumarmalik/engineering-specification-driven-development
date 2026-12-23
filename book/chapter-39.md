# Chapter 39 · Verification, User Acceptance and Milestone Decisions

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VII · GSD Core

[← Chapter 38](chapter-38.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-39/README.md) · [Chapter 40 →](chapter-40.md)

## 39.1 When the operator says the result is wrong

The demonstration reaches SHOW-M. Meera smiles and says, “Good. That means Ravi took it.”

The developer checks the console. It printed exactly what the test expected. The facilitator stops the demonstration anyway. Meera thinks the case has changed hands. The software intends to tell her that she is still responsible.

This is the kind of disagreement a team hopes to find before a pilot. Record the operator's interpretation in their own words. Explaining the correct answer immediately and then recording a successful demonstration would destroy the observation.

![A product misunderstanding can reopen work even after all automated examples pass.](images/chapter-39/decision.png)

*Figure 39.1 · A product misunderstanding can reopen work even after all automated examples pass.* [Mermaid source](images/chapter-39/decision.mmd)

## 39.2 Keep three questions separate

A GSD plan summary records an execution account. Programmatic verification can examine artifacts and behavior. User acceptance testing, or UAT, asks whether a person can use the delivered result to make the intended decision. Each has a useful role. Their evidence is different.

Try a revealing experiment in the reference project after completing the local repairs from Chapter 38.

```powershell
Set-Location (Join-Path $HOME 'north-reference')
pwsh -NoProfile -File .\test-1.ps1
pwsh -NoProfile -File .\test-2.ps1
$tool = '.\.claude\gsd-core\bin\gsd-tools.cjs'
$status = node $tool verify phase-completeness 1 | ConvertFrom-Json
$status | Select-Object complete,plan_count,summary_count
$status.incomplete_plans
```

The Java suites pass. The helper reports two plans, zero summaries and `complete: false` in this particular fixture. Nothing has gone wrong. We deliberately repaired a pair of classes without running a full GSD execution session. The command checks for execution records. It has no reason to infer those records from the contents of two Java files.

Creating empty summary files to make that output change would only remove the warning. A real team should reconstruct the work from reliable evidence, identify any gaps and follow the project's recovery procedure. Keep the reference project as an example of the distinction.

## 39.3 Facilitate a useful acceptance session

Use `/gsd-verify-work 1` in the live checkout after the relevant work is available. Read the installed command description. It supports conversational acceptance testing. Ask the assistant to present one observation at a time. Keep the following worksheet with the facilitator. Revealing expected answers to the participant can turn an observation into a memory test.

[01-UAT.md](../code/chapter-39/workshop/01-UAT.md)

```markdown
# Reminder desk · Facilitated acceptance worksheet

Status pending. Record the source revision and actual observer before beginning. This is a teaching worksheet, separate from GSD-generated state.

| ID | Action | Predicted observation | Actual | Decision |
| :--- | :--- | :--- | :--- | :--- |
| U1 | Observe North E41 at seconds 299 and 300. | WAIT then SHOW-M | Unobserved | Pending |
| U2 | Observe it again at 301. | SEEN and no new intention | Unobserved | Pending |
| U3 | Withdraw, then allow a new generation to age. | CLOSED then SHOW-M | Unobserved | Pending |
| U4 | Observe an accepted case at threshold. | CLOSED | Unobserved | Pending |
| U5 | Observe South E41 independently. | SHOW-A within the separate South observation | Unobserved | Pending |

Ask the operator what SHOW-M means. An interpretation that Ravi has accepted the case is an acceptance finding even when every token matches. This console fixture does not implement isolated user sessions.
```

This worksheet is intentionally pending. It gives you a script for an actual session. It contains no assertion that a supervisor approved the result. Compare your worksheet with the live verification records. Retain differences instead of copying a positive status into both.

### Ask for an action before asking for an opinion

Show Meera the outcome at second 300. Ask, “If your shift ended now, what would you do next?” Then ask who is responsible for E41 and what would make that responsibility change. Only after recording the response should you explain the intended meaning.

| Operator response | Interpretation | Follow-up |
| :--- | :--- | :--- |
| I would remain responsible until Ravi accepts. | Ownership understood | Ask about a later withdrawal. |
| Ravi has it now. | Reminder confused with acceptance | Revise the label and retest. |
| I received another alert. | An intention may be mistaken for delivery | Explain which delivery evidence exists. |
| I cannot identify M. | Display assumes knowledge of fixture codes | Test an explicit name and responsibility statement. |

A better interface might read “Meera still owns E41. Ravi has not accepted.” Evaluate that message with a fresh participant if possible. The first participant has already heard the intended meaning.

## 39.4 Decide what to do with a gap

Suppose U2 reveals that the participant sees SEEN as proof that somebody opened a message. The ledger uses it to mean that a reminder intention already exists. Record the wording, the observed interpretation, the expected meaning and the candidate identity. Decide whether the change belongs in a new presentation task or an amended acceptance criterion.

When an actual GSD verification run has produced actionable gap records, inspect them before using `/gsd-plan-phase 1 --gaps`. Review the proposed repair and its scope before executing it. Repeat the affected scenario on the new candidate. Retain the old failed observation for history.

Before archival, use `/gsd-audit-milestone` on the live project when there is an actual milestone to audit. Compare requirements, delivered changes, cross-plan behavior and unresolved decisions. The separate `/gsd-complete-milestone` command performs archival work. Leave it unused in these fixtures. There is no release or publication step in the exercise.

## 39.5 Java workshop · Disposition

**Working directory** · [code/chapter-39](../code/chapter-39/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Input fields are candidate/automated-subject/automated-result/human-subject/human-result. A dash is missing evidence. Results are pass or fail. A positive result opens a milestone review only.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | b/b/pass/b/pass | REVIEW | Consistent evidence |
| C02 | b/a/pass/b/pass | RETEST | Old automation |
| C03 | b/b/pass/a/pass | REPLAY | Old demonstration |
| C04 | b/b/fail/b/pass | REPAIR | Automated failure |
| C05 | b/b/pass/b/fail | INVESTIGATE | Operator disputes result |
| C06 | b/b/pass/-/- | REPLAY | No observation |
| C07 | b/-/-/-/- | RETEST | Start with checks |
| C08 | b/b/fail/a/pass | REPAIR | Repair before new demonstration |

**Claude Code review brief**

> Classify C03 and C05 separately. When do we need a fresh demonstration? When do we need to investigate a reported misunderstanding? Explain why a green test suite cannot supply the missing answer.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-39/starter/Disposition.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected REPLAY, saw REVIEW
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

The starter checks only for an absent human subject. An older demonstration with a real identifier passes. Bind the observation to the candidate before interpreting the verdict. Keep the automated check first under this teaching policy. A prior negative report must still remain available for investigation.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Disposition.java`. Keep the [case table](../code/chapter-39/specifications/cases.md) and [test reader](../code/chapter-39/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Disposition {
    public static String run(String input) {
        var p = input.split("/");
        if (!p[0].equals(p[1])) return "RETEST";
        if (!p[2].equals("pass")) return "REPAIR";
        if (!p[0].equals(p[3])) return "REPLAY";
        if (!p[4].equals("pass")) return "INVESTIGATE";
        return "REVIEW";
    }
}
```

## 39.6 Would a different build change the decision?

Cross every test subject with every demonstration subject. The only positive combinations require both identities to agree with the candidate. Keep a failed operator observation as a finding even if a later build supersedes it.

Run the [generated checks](../code/chapter-39/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for a/a/pass/b/pass
Expected REPLAY, saw REVIEW
Checks = 64, failures = 12
```

The reference result is `Checks = 64, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Disposition.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var builds = List.of("a","b","c","d");
        for (String current : builds) for (String test : builds) {
            for (String demo : builds) {
                String action = !current.equals(test) ? "RETEST"
                        : current.equals(demo) ? "REVIEW" : "REPLAY";
                expect(current + "/" + test + "/pass/" + demo + "/pass", action);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 39.7 Write the decision a future owner can understand

A defensible statement for the reference project is short. The two Java suites and the combined observer reproduced the intended sequence in memory. The sample has no GSD execution summaries. User acceptance, persistent recovery and real delivery remain unverified. No change to a production desk is authorized.

**Exercise.** A reviewer changes only the displayed label after the session. Can the team reuse the earlier user observation? The meaning of the label is exactly what was under test. Repeat that part of the session. Decide separately whether the unchanged timer needs new evidence under the team's policy.

**Exercise.** What would constitute a successful milestone for this classroom project? A team could accept a reviewed sequential model with independent examples and recorded limitations. Acceptance of that bounded outcome leaves the operational decisions open. Name the outcome explicitly.

Part VIII begins with a small extension to the GSD planning process. We will add a reminder about the three observations most easily lost when a plan is regenerated.

[← Chapter 38](chapter-38.md) · [Contents](contents.md) · [Chapter 40 →](chapter-40.md)
