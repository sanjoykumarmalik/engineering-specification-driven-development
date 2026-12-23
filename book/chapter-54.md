# Chapter 54 · Enforcing OpenSpec Checks in Continuous Integration

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part X · Customizing and Extending OpenSpec

[← Chapter 53](chapter-53.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-54/README.md) · [Chapter 55 →](chapter-55.md)

## 54.1 When the last command succeeds

An engineer demonstrates the new evidence check. With the wrong pair, the terminal prints WRONG R1. The next command runs the Java tests, which pass. The build summary is green.

Every individual tool has behaved as designed. The pipeline has lost the first failure.

This chapter builds two small pieces of continuous integration. The first runs real processes and stops at a failed boundary. The second reconciles reports when checks run separately. Their common rule is simple. A reviewer should know what passed, what failed and what never ran.

![A complete negative result calls for a different investigation from an incomplete run.](images/chapter-54/decision.png)

*Figure 54.1 · A complete negative result calls for a different investigation from an incomplete run.* [Mermaid source](images/chapter-54/decision.mmd)

## 54.2 Choose what each process owns

| Check | Input | Claim on success | Example of a blind spot |
| :--- | :--- | :--- | :--- |
| shape | OpenSpec change | Strict validation succeeded for this change | Wrong register polarity |
| mapping | Evidence register | Both selected pairs match the reviewed policy | Broken reader implementation |
| replay | Chapter 48 implementation and fixtures | The reference passed the named, generated and paired observations | Stale content left in the browser |

This chapter uses the known Chapter 48 class as the subject to keep the result reproducible. The change directory supplies the register and delta. A production job must explicitly select the proposed build under review. Leaving the path pointed at a known-good reference when evaluating a pull request would make almost every green result misleading.

## 54.3 Read the fail-fast runner

[gate.ps1](../code/chapter-54/scripts/gate.ps1)

```powershell
param([Parameter(Mandatory)][string]$Cli)
$ErrorActionPreference = 'Stop'
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$change = 'openspec/changes/guard-demo'
if (!(Test-Path "$change/evidence.txt")) {throw 'No register'}
& $Cli validate guard-demo --type change --strict --no-interactive
if ($LASTEXITCODE -ne 0) { throw 'shape failed' }
& java "$code/chapter-53/completed/WitnessCheck.java" "$change/evidence.txt"
if ($LASTEXITCODE -ne 0) { throw 'mapping failed' }
foreach ($name in 'verify','explore') {
    & pwsh -NoProfile -File "$code/chapter-48/scripts/$name.ps1" -Variant completed
    if ($LASTEXITCODE -ne 0) { throw "replay failed in $name" }
}
& pwsh -NoProfile -File "$code/chapter-59/scripts/compose.ps1"
if ($LASTEXITCODE -ne 0) { throw 'fixture replay failed' }
Write-Output 'REVIEW'
```

Run the file in a child PowerShell process. A native executable reports failure through its process status. The runner checks that status immediately, before another command can overwrite it. The explicit exception also identifies the failing stage. The final replay calls a small adapter from Chapter 59, which runs the four witnesses against Snapshot and checks the observed outcomes. It has no dependency on an AI session.

From the repository root, reuse the corrected project and executable from Chapter 51. The gate resolves the change relative to its working directory and the reference implementation relative to its script. Confusing those two roots is a common source of accidental passes against stale data.

```powershell
$gate = (Resolve-Path .\code\chapter-54\scripts\gate.ps1).Path
Push-Location $guard
try {
    & pwsh -NoProfile -File $gate -Cli $os
    if ($LASTEXITCODE -ne 0) { throw 'Hold review' }
} finally { Pop-Location }
```

Read the full output once. Find MATCH, the named case count, the revision sweep, the four observed decisions and PARITY before REVIEW. In a hosted job, retain the command log alongside the revision and runner identity. The terminal word REVIEW is useful to a human but is unsafe as the only success signal. A program that prints REVIEW and then exits unsuccessfully has failed.

## 54.4 Test the job that tests the change

The [challenge runner](../code/chapter-54/scripts/challenge.ps1) copies only the classroom OpenSpec tree into a separate temporary workspace. It removes the register from its expected path, writes a reversed pair, then puts back the original contents. On each trial it checks the status and a diagnostic marker. It removes its own temporary workspace afterwards.

```powershell
& pwsh -NoProfile -File .\code\chapter-54\scripts\challenge.ps1 -Cli $os -Project $guard
if ($LASTEXITCODE) { throw 'Gate controls disagree' }
```

The expected lines are `missing No register`, `swapped WRONG R1` and `valid REVIEW`. A missing Java executable should not pass the swapped trial just because it also exits unsuccessfully. Requiring the specific reason makes that false success less likely.

## 54.5 When checks run in parallel

Consider three separate jobs on the same candidate. Shape completes, mapping refuses the pair, and replay is cancelled. The lead has a real mapping problem and an incomplete run. The Java exercise returns ERROR for the aggregate in this situation. Preserve the original mapping failure in the underlying reports. ERROR tells the operator that the complete decision cannot be reconstructed.

Start from an approved list of required job names. Consume each result once. Reject an unexpected name, an unrecognized status or a second record for the same check. When a retry is legitimate, identify the workflow attempt explicitly and select one complete attempt before aggregation. Mixing yesterday’s replay and today’s validation can produce a plausible result no single version ever earned.

### Adapt to a hosted pipeline

Run the command in a clean checkout with pinned tools. Give ordinary verification no publishing authority. Separate the trusted harness and approved fixtures from the proposed implementation. Treat a timeout, missing artifact or cancelled required job as a hold. Bind the required status to the exact integration revision and rerun when that revision changes. Have the platform enforce the required result. A contributor should be able to propose a policy change without quietly changing the rule that decides their own review.

This is a local CI entry point. The book does not install a remote workflow or configure repository protection. Before making the check mandatory, observe failures in a limited rollout and assign responsibility for runner outages as well as product defects.

## 54.6 Java workshop · Gate

**Working directory** · [code/chapter-54](../code/chapter-54/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Space-separated check/result records must cover shape, mapping and replay exactly once. Only pass is affirmative. Missing, unknown or duplicate records are errors. An incomplete run takes precedence over an observed rejection.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | shape/pass mapping/pass replay/pass | REVIEW | Complete |
| C02 | shape/pass mapping/pass | ERROR | Replay missing |
| C03 | shape/fail replay/pass mapping/pass | BLOCK | Validation failure |
| C04 | shape/pass shape/pass | ERROR | Duplicate |
| C05 | mapping/pass replay/pass shape/skip | ERROR | Skipped |
| C06 | shape/fail | ERROR | Failure and missing data |
| C07 | shape/pass mapping/pass other/pass | ERROR | Undeclared check |
| C08 | replay/pass mapping/fail shape/pass | BLOCK | Wrong witness |

**Claude Code review brief**

> Construct a report that contains no failures and still cannot support review. Include a duplicate check and an unknown status in separate examples. Explain how to keep the original failure visible when another job is missing.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-54/starter/Gate.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected ERROR, saw REVIEW
PASS C03
PASS C04
PASS C05
FAIL C06 expected ERROR, saw BLOCK
PASS C07
PASS C08
Cases = 8, failures = 2
```

The starter validates every record it receives but never checks for names left over. Require the remaining set to be empty. Unknown results need explicit handling. Treating every word other than fail as success would admit skipped checks.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Gate.java`. Keep the [case table](../code/chapter-54/specifications/cases.md) and [test reader](../code/chapter-54/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Gate {
    public static String run(String input) {
        var required = new HashSet<>(List.of("shape","mapping","replay"));
        boolean failed = false;
        for (var entry : input.split(" ")) {
            var p = entry.split("/", -1);
            if (p.length != 2 || !required.remove(p[0])) return "ERROR";
            if (p[1].equals("fail")) failed = true;
            else if (!p[1].equals("pass")) return "ERROR";
        }
        if (!required.isEmpty()) return "ERROR";
        return failed ? "BLOCK" : "REVIEW";
    }
}
```

## 54.7 Can a green subset open the gate?

Enumerate the seven nonempty subsets of the three expected reports. This isolates missing results from failing results. The outer runner must also reject an absent report stream.

Run the [generated checks](../code/chapter-54/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for shape/pass
Expected ERROR, saw REVIEW
Checks = 7, failures = 6
```

The reference result is `Checks = 7, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Gate.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        String[] records = {"shape/pass","mapping/pass","replay/pass"};
        for (int mask = 1; mask < 8; mask++) {
            var rows = new ArrayList<String>();
            for (int i = 0; i < 3; i++) if ((mask & (1 << i)) != 0) rows.add(records[i]);
            expect(String.join(" ",rows),mask == 7 ? "REVIEW" : "ERROR");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 54.8 On-call exercise

A reviewer sees shape/pass, mapping/pass and no replay. A colleague suggests removing replay from the expected list until the runner recovers. What evidence would that discard?

The answer includes the positive display, withdrawal and both directions of revision disagreement. A correct register can coexist with a reader that always displays a label. Restore the runner or use an independently approved equivalent path with the same subject and fixtures. Record any exceptional decision separately from a normal pass.

Next, imagine that all checks return success but the report refers to the previous commit. Apply Chapter 49 before Chapter 54. First establish which observations belong to this candidate, then check that all required observations are present.

The gate has become part of the project’s delivery contract. Chapter 55 upgrades the underlying tool and tests whether the team can still recognize the same failures.

[← Chapter 53](chapter-53.md) · [Contents](contents.md) · [Chapter 55 →](chapter-55.md)
