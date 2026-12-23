# Chapter 37 · Planning Executable Work and Safe Parallel Waves

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VII · GSD Core

[← Chapter 36](chapter-36.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-37/README.md) · [Chapter 38 →](chapter-38.md)

## 37.1 Two files, one dependency

Ravi wants the timer and ledger built in parallel. The classes live in different files, the implementations are short and both have their own tests. Meera agrees until she opens the verification script for the second plan. The last step runs the combined pilot.

If the ledger finishes first, its developer can implement every requirement correctly and still fail the demonstration at second 300. The timer has yet to be repaired.

The interesting dependency is in the evidence. We can change the order of work, change where the integration test belongs or accept that the second plan cannot finish until the first is ready. We need to choose deliberately.

![A verification dependency can order plans even when they edit separate files.](images/chapter-37/decision.png)

*Figure 37.1 · A verification dependency can order plans even when they edit separate files.* [Mermaid source](images/chapter-37/decision.mmd)

## 37.2 Plan backward from the pilot

In the live workspace invoke `/gsd-plan-phase 1`. Keep automatic advancement disabled for this exercise. Before a plan is executed, ask the planner to explain which observation will fail if the timer is left at its original comparison and which one fails if the ledger ignores the offer generation.

> Limit implementation to ReminderWindow.java and ReminderLedger.java. Preserve the observer, approved examples and scripts. Include an independent verification command for each change. Explain how the final pilot will run against both repaired classes. Keep external delivery and persistence outside scope.

Inspect the generated plans. Differences in how the planner divides the work are useful discussion material. The reference project uses two plans. A reasonable alternative uses three.

| Arrangement | First wave | Second wave | Consequence |
| :--- | :--- | :--- | :--- |
| Reference | Timer and its tests | Ledger, its tests and pilot | Simple ordering, less parallel work |
| Split integration | Both repairs and independent checks | Combined pilot | Additional plan and separate integration owner |
| Unsafe shortcut | Both repairs with the existing combined check assigned to the ledger | None | A successful run can depend on timing |

The second arrangement needs a separate ledger-only command. In the reference project `test-2.ps1` invokes the combined observer once the ledger table passes. Assigning that command unchanged to a parallel first wave retains the original race.

## 37.3 Read a plan as an execution contract

Here is the first reference plan. It is ordinary Markdown with structured front matter and task elements understood by the checked GSD tools.

[01-01-PLAN.md](../code/chapter-37/workshop/01-01-PLAN.md)

```markdown
---
phase: 01-reminder
plan: 01
type: execute
wave: 1
depends_on: []
files_modified: [ReminderWindow.java]
autonomous: true
requirements: [REM-01]
must_haves:
  truths:
    - "A pending offer waits at 299 and qualifies at 300. A withdrawn offer stays closed."
  artifacts:
    - path: "ReminderWindow.java"
      provides: "Classify elapsed time without changing the offer"
  key_links:
    - from: "Pilot.java"
      to: "ReminderWindow.java"
      via: "ReminderWindow.run"
---

<objective>
Classify elapsed time without changing the offer
</objective>

<context>
@.planning/REQUIREMENTS.md
@.planning/phases/01-reminder/01-CONTEXT.md
</context>

<tasks>
<task type="auto">
  <name>Task 1: Classify elapsed time without changing the offer</name>
  <files>ReminderWindow.java</files>
  <read_first>ReminderWindow.java, Pilot.java, checks-1/cases.md</read_first>
  <action>Use the inclusive 300 second boundary after the negative-age and terminal checks. Keep the input vocabulary unchanged.</action>
  <verify><automated>pwsh -NoProfile -File ./test-1.ps1</automated></verify>
  <acceptance_criteria>
    - A pending offer waits at 299 and qualifies at 300. A withdrawn offer stays closed.
    - All eight table cases pass.
  </acceptance_criteria>
  <done>A pending offer waits at 299 and qualifies at 300. A withdrawn offer stays closed.</done>
</task>
</tasks>

<verification>
pwsh -NoProfile -File ./test-1.ps1
</verification>

<success_criteria>
A pending offer waits at 299 and qualifies at 300. A withdrawn offer stays closed.
</success_criteria>

<output>
Write .planning/phases/01-reminder/01-01-SUMMARY.md after verification. Include the candidate and observations.
</output>
```

Read the goal and the automated command together. The plan promises a particular boundary. Its cases exercise both sides of that boundary. The declared file list gives the reviewer a narrow diff to inspect. The source of the decision lives in the phase context so a fresh executor can reconstruct it.

Now open [the second plan](../code/chapter-37/workshop/01-02-PLAN.md). It declares `01-01` as a prerequisite, belongs to wave 2 and names REM-02 and REM-03. The actor display is already present in Pilot.java. The second plan verifies that it still works with the repaired ledger. Verifying an existing behavior can be a legitimate part of a change even if the file containing that behavior stays untouched.

### Inspect the installed plan index

Use PowerShell in `north-reference`. The index and validators below read the authored fixtures. They do not start a coding agent.

```powershell
Set-Location (Join-Path $HOME 'north-reference')
$tool = '.\.claude\gsd-core\bin\gsd-tools.cjs'
$dir = '.planning/phases/01-reminder'
$index = node $tool phase-plan-index 1 | ConvertFrom-Json
$index.plans | Select-Object id,wave,depends_on,has_summary
foreach ($id in '01-01','01-02') {
    $result = node $tool verify plan-structure "$dir/$id-PLAN.md" | ConvertFrom-Json
    if ($LASTEXITCODE -ne 0 -or !$result.valid) { throw "Inspect $id" }
    $result.tasks | Select-Object name,hasFiles,hasAction,hasVerify,hasDone
}
```

The reference index lists waves 1 and 2. Both plans have a single task and pass the structural check. Neither has a completion summary. A structural validator can identify the absence of a verification element. It cannot infer that a command runs the wrong case table just because it is written inside a valid element.

### Inspect what a fresh executor will see

Try explaining the first task to a colleague who has seen only the plan and the files named by it. Can that person locate the decision for a negative age? Can they see whether changing a test is authorized? Can they tell how to demonstrate a successful change? If the answer depends on a remark from yesterday's chat, move that decision into a reviewed artifact.

For a real codebase also check generated sources, shared migrations, output directories and any service used by the test. Two workers can write disjoint files and still delete each other's test data. A per-worker temporary compilation directory solves only one such problem.

## 37.4 Java workshop · WaveCheck

**Working directory** · [code/chapter-37](../code/chapter-37/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Plan tokens contain ID/wave/single-written-path/prerequisite. Dash means no prerequisite. IDs are unique. This conservative scheduling policy assumes exclusive writes, positive integer waves and at most one dependency per plan.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A/1/x/- B/1/y/- | OK | Disjoint |
| C02 | A/1/x/- B/1/x/- | COLLISION x | Shared file |
| C03 | A/1/x/- B/2/x/A | OK | Later writer |
| C04 | A/1/x/- B/1/y/A | DEPENDENCY B | Same wave dependency |
| C05 | B/2/y/A A/1/x/- | OK | Declaration order independent |
| C06 | A/1/x/Z | DEPENDENCY A | Unknown prerequisite |
| C07 | A/1/x/A | DEPENDENCY A | Self reference |
| C08 | A/2/x/- B/1/y/A | DEPENDENCY B | Backwards dependency |

**Claude Code review brief**

> Consider C01 and C02. Predict what a validator keyed by plan ID would overlook. Then explain why moving B to wave 2 is insufficient if the dependency is recorded in the opposite direction.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-37/starter/WaveCheck.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected COLLISION x, saw OK
PASS C03
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

The starter combines the wave with the unique plan ID. That key answers whether the same plan appeared twice. The question concerns two plans writing the same file. Key the reservation by wave and path. Keep the dependency check separate because different files can still require ordering.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/WaveCheck.java`. Keep the [case table](../code/chapter-37/specifications/cases.md) and [test reader](../code/chapter-37/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class WaveCheck {
    public static String run(String input) {
        var plans = input.split(" ");
        var waves = new HashMap<String,Integer>();
        for (String plan : plans) {
            var p = plan.split("/");
            waves.put(p[0], Integer.parseInt(p[1]));
        }
        var writes = new HashSet<String>();
        for (String plan : plans) {
            var p = plan.split("/");
            int wave = waves.get(p[0]);
            if (!p[3].equals("-") && waves.getOrDefault(p[3], Integer.MAX_VALUE) >= wave)
                return "DEPENDENCY " + p[0];
            if (!writes.add(wave + "/" + p[2])) return "COLLISION " + p[2];
        }
        return "OK";
    }
}
```

## 37.5 Does an extra wave actually resolve the conflict?

For each pair, separate the writes in time and introduce an explicit dependency. Then compare with independent writes in the same wave. The check says nothing about shared database state or hidden generated paths.

Run the [generated checks](../code/chapter-37/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for A/1/x/- B/1/x/-
Expected COLLISION x, saw OK
Checks = 60, failures = 20
```

The reference result is `Checks = 60, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = WaveCheck.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 20; i++) {
            String first = "A/" + i + "/x/- B/";
            expect(first + i + "/x/-", "COLLISION x");
            expect(first + (i + 1) + "/x/A", "OK");
            expect(first + i + "/y/-", "OK");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 37.6 Review a plan that looks impressively detailed

A proposed task says “Implement a robust reminder manager, add persistence, configure background processing, add tests, update documentation and deploy to the pilot.” Which line would you execute first?

Send it back for decomposition. No part of the approved pilot requires a background process or deployment. The task obscures the most valuable fact we have, namely a small repeatable failure. A useful plan can be short when the examples carry substantial information.

**Exercise.** A teammate suggests editing the shared test script in both plans. How could the work be organized? Give test infrastructure its own prerequisite change, or assign a single owner and introduce separate scripts for independent commands. Recheck the wave assignments after deciding.

**Exercise.** Are all cycles caught by the teaching policy? A declared prerequisite must be in a strictly earlier wave. A finite cycle cannot satisfy that rule on every edge. The model reports the first violated constraint. It does not reconstruct a cycle or detect dependencies that nobody declared.

The phase now has an execution order. The next question is what the next developer can recover if a session ends after only the first change.

[← Chapter 36](chapter-36.md) · [Contents](contents.md) · [Chapter 38 →](chapter-38.md)
