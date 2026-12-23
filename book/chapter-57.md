# Chapter 57 · From a Spec Kit Feature to an Executable Task Plan

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XI · GitHub Spec Kit and Comparative Framework Engineering

[← Chapter 56](chapter-56.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-57/README.md) · [Chapter 58 →](chapter-58.md)

## 57.1 A task list can be complete in the wrong order

The board has four cards. Prepare the examples. Check the ordinary display. Check the refusals. Run the integration review.

Ravi finishes the display checks early. He moves the integration card into progress because the build is green. Maya is still deciding what the screen should do when the label belongs to another site.

The board contains every card we wanted. Something important is missing between the cards. In this chapter we make those dependencies explicit, then execute the example and test the schedules the plan permits.

![The final replay depends on two completed reviews even though the teams can work independently after fixture selection.](images/chapter-57/decision.png)

*Figure 57.1 · The final replay depends on two completed reviews even though the teams can work independently after fixture selection.* [Mermaid source](images/chapter-57/decision.mmd)

## 57.2 Write a feature an operator can challenge

Use the project from Chapter 56. For an assisted session, begin with `/speckit-specify` and describe the reference a relief supervisor needs. Ask the assistant to preserve the difference between a closed offer, a mismatched site and a temporarily inconsistent revision. Keep implementation choices for planning.

[spec.md](../code/chapter-57/workshop/spec.md)

```markdown
# Protect the owner reference

Owner · North desk lead. Class · display. Status · proposed.

## US1 · Recognize my pending case

As an authorized supervisor I want a site-qualified reference so I can distinguish two desks using E41. Assume a single tenant and a previously correlated case.

- FR1. For a pending N offer and N label both at revision 4 show N/E41@4.
- FR2. A same-site withdrawn offer must hide the reference even if its label is stale.

## US2 · Avoid misleading labels

- FR3. On a site mismatch reject the pair before inspecting its status. Display no token.
- FR4. On a pending same-site revision mismatch withhold the token and request refresh in either direction.

## Success criterion

All eight reviewed Chapter 48 cases and 100 revision pairs must match exactly. Require a human reading of the desk wording before rollout. No change to reminder timing or ownership.
```

The feature captures two user needs. US1 makes the correct reference recognizable. US2 protects the user from a plausible wrong reference. Combining them into “show the latest owner” conceals both the correlation rule and the possibility that no reference should appear.

Use `/speckit-clarify` to resolve cases where two conditions are true. For a withdrawn offer from another site, FR3 wins. For a withdrawn offer from the correct site with a newer label, FR2 wins. Write these answers into the accepted feature or its linked decision examples. Do not leave the only copy in a conversation.

## 57.3 Make the plan earn its technical detail

Use `/speckit-plan` to propose the smallest implementation boundary that can observe both sources. Compare the result with the classroom plan.

[plan.md](../code/chapter-57/workshop/plan.md)

```markdown
# Snapshot decision plan

## Constitution check

The North desk lead owns this read. FR3 must expose no reference. There is no write. A notification request would reopen classification.

## Design

Use a pure Java 21 decision with six slash-delimited fixture fields. Check site before lifecycle and lifecycle before revision equality. Return a decision token. Supply name formatting elsewhere. Use Chapter 48 as the reference implementation.

## Verification

Freeze fixtures first. Give the positive and negative reviews separate files. Collect both before the full table and revision sweep. A green run covers the decision only. The renderer and authorization boundary are separate integrations.
```

A pure function lets the team test a cross-product of revisions without standing up a message broker or UI. It also leaves an integration obligation. Somebody must supply an authorized, correlated offer and clear any stale label in the UI. Put those responsibilities on the review agenda and keep the scope of the Java result explicit.

## 57.4 Convert dependencies into tasks

Ask `/speckit-tasks` to identify output files and dependencies. Then use `/speckit-analyze` to look for contradictions across the constitution, feature, plan and tasks before implementation. Compare its findings with a hand trace of the four requirements.

[tasks.md](../code/chapter-57/workshop/tasks.md)

```markdown
# Owner reference tasks

- [ ] T001 Freeze the Chapter 48 cases in review/cases.md and record the reviewed revision.
- [ ] T002 [P] [US1] After T001, trace FR1 and FR2 through C01, C05 and the withdrawn case in review/display.md.
- [ ] T003 [P] [US2] After T001, trace FR3 and FR4 through C02–C04 and C06 in review/refusal.md.
- [ ] T004 After T002 and T003, run both Chapter 48 suites and the explicit withdrawn case. Record exact outputs in review/run.txt for the desk lead.
```

The parallel marker is justified by the separate output files and common frozen input. A marker cannot prevent two workers from rewriting the same fixture. Restrict both reviews to reading the shared cases. Require changes to expected outcomes to go back through the decision owner.

| Decision | Task | Observation | Remaining question |
| :--- | :--- | :--- | :--- |
| FR1 | T002 | C01 returns N/E41@4 | Is the sentence understandable? |
| FR2 | T002 | C05 and W01 hide the token | Does an existing browser label disappear? |
| FR3 | T003 | C04 and C06 reject | Who authorized the input pair? |
| FR4 | T003 | C02 and C03 refresh | How many refreshes can the caller attempt? |

Note the extra W01. C05 exercises acceptance. C06 includes withdrawal, but a site mismatch wins before withdrawal can be considered. Searching the case table for the word withdrawn would give a false impression of coverage. W01 holds the site constant and reaches the actual withdrawal decision.

## 57.5 Run the work without an assistant

The [project rehearsal](../code/chapter-58/scripts/rehearse.ps1) in Chapter 58 uses the installed PowerShell helpers to create the feature, prepare a plan and obtain the tasks template. It supplies the authored files shown here. A successful setup-tasks invocation in this installation returns material for an author. Until somebody writes tasks.md, the prerequisite check that requires tasks still fails.

The following script performs the classroom task sequence using the Chapter 48 example, with separate files for the two reviews. Run it from the book root. It works independently of the generated Spec Kit project.

[execute.ps1](../code/chapter-57/scripts/execute.ps1)

```powershell
param([Parameter(Mandatory)][string]$Destination)
$ErrorActionPreference='Stop'
if (Test-Path $Destination) { throw 'Use a new review directory' }
$review = (New-Item -Type Directory $Destination).FullName
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$lab = "$code/chapter-48"
Copy-Item "$lab/specifications/cases.md" "$review/cases.md"
Get-FileHash "$review/cases.md","$lab/completed/Snapshot.java" |
    Select-Object Path,Hash | ConvertTo-Json | Set-Content "$review/inputs.json"
$rows = Get-Content "$review/cases.md"
$rows[0,1,2,6] + '| W01 | N/N/4/4/withdrawn/E41 | HIDDEN | Same-site withdrawal |' |
    Set-Content "$review/display.md"
$rows[0,1,3,4,5,7] | Set-Content "$review/refusal.md"
foreach ($file in 'display','refusal','cases') {
    $log = & pwsh -NoProfile -File "$lab/scripts/verify.ps1" -Variant completed -Examples "$review/$file.md"
    if ($LASTEXITCODE -ne 0) {throw "Failed $file"}
    "$file $($log[-1])" | Add-Content "$review/run.txt"
}
$log = & pwsh -NoProfile -File "$lab/scripts/explore.ps1" -Variant completed
if ($LASTEXITCODE -ne 0) {throw 'Matrix failed'}
$log | Add-Content "$review/run.txt"
Get-Content "$review/run.txt"
```

```powershell
$review = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
& pwsh -NoProfile -File .\code\chapter-57\scripts\execute.ps1 -Destination $review
if ($LASTEXITCODE) { throw 'Inspect partial observations' }
Get-Content "$review/display.md","$review/refusal.md"
```

Expect three display checks, four refusal checks, eight original checks and one hundred generated checks, all passing. Several cases are deliberately repeated. The runner binds the fixed classroom table by row position. If you adapt it to a changing repository, select each row by its exact ID and reject missing or repeated matches. Review the emitted tables before interpreting the count. The input fingerprints cover the table and class, leaving the runner and environment to be recorded by your CI job.

## 57.6 Pause before implementation

One useful Claude Code review asks for the path from a named requirement to the assertion that would catch its violation. Try asking for FR2 with C06 as the only witness. A careful review will notice that the rejection branch prevents the proposed witness from ever reaching the withdrawal behavior. Only after resolving such gaps should an assisted team invoke `/speckit-implement` in its working project. The supplied deterministic exercise uses the completed reference and makes no claim of an authenticated agent run.

## 57.7 Java workshop · Schedule

**Working directory** · [code/chapter-57](../code/chapter-57/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Tokens are task IDs in proposed execution order. Fixtures F precede independent display D and refusal R checks. Integration I needs both checks. Each task runs once.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | F D R I | READY | Display first |
| C02 | F R D I | READY | Refusal first |
| C03 | F D I R | EARLY I | Missing refusal |
| C04 | D F R I | EARLY D | No fixture |
| C05 | F D | PARTIAL | Unfinished |
| C06 | F R R | INVALID | Duplicate |
| C07 | F X | INVALID | Unknown |
| C08 | F R I D | EARLY I | Missing display |

**Claude Code review brief**

> Produce a schedule that finishes fixture preparation and display checks but enters integration one step too early. Keep both legitimate parallel orders. Explain why a topological order says nothing about whether a task passed.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-57/starter/Schedule.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected EARLY I, saw READY
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

The starter declares only D as the prerequisite of I. Add R as a second dependency. A schedule that puts I before either review should fail at I, even if the missing review appears later in the list.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Schedule.java`. Keep the [case table](../code/chapter-57/specifications/cases.md) and [test reader](../code/chapter-57/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Schedule {
    public static String run(String input) {
        var prerequisites = Map.of("F", "", "D", "F", "R", "F", "I", "D R");
        var seen = new HashSet<String>();
        for (var id : input.split(" ")) {
            if (!prerequisites.containsKey(id) || seen.contains(id)) return "INVALID";
            for (var need : prerequisites.get(id).split(" "))
                if (!need.isEmpty() && !seen.contains(need)) return "EARLY " + id;
            seen.add(id);
        }
        return seen.size()==4 ? "READY" : "PARTIAL";
    }
}
```

## 57.8 Which schedules can reach integration?

Permute the three tasks after fixture creation. Compare with a small hand-reviewed list of the two legal orders. This gives an independent oracle for a four-task graph.

Run the [generated checks](../code/chapter-57/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for F D I R
Expected EARLY I, saw READY
Checks = 6, failures = 1
```

The reference result is `Checks = 6, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Schedule.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (var order : List.of("D R I","R D I","I D R","I R D","D I R","R I D"))
            expect("F "+order,order.endsWith("I")?"READY":"EARLY I");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 57.9 Planning exercise

The reviews now both append to one human-readable report. Can T002 and T003 still run in parallel? Only with a safe combination strategy. Keep separate outputs and let T004 assemble the report in a stable order. If both reviewers edit the same paragraph, schedule a joint review or serialize that edit.

Next ask what happens when a reviewer changes the expected case after T002 finishes. Give the fixtures a new identity. Reevaluate the completed review against the new input and rerun affected checks before T004. A valid schedule cannot rescue a stale observation.

The plan exposed a missing negative witness. Chapter 58 makes that question appear in the project’s feature template before the next team starts writing.

[← Chapter 56](chapter-56.md) · [Contents](contents.md) · [Chapter 58 →](chapter-58.md)
