# Chapter 33 · Testing and Upgrading a BMAD Customization

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VI · Customizing and Extending BMAD

[← Chapter 32](chapter-32.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-33/README.md) · [Chapter 34 →](chapter-34.md)

## 33.1 The upgrade that still passed its smoke test

Ravi updates a disposable copy of the workshop. The assistant starts, the product manager responds and an initiative PRD appears. Only after comparing the interview notes does Meera notice that nobody asked what happened to the losing actor.

An installation can be healthy while a local extension has stopped doing its job. A useful upgrade exercise has to test the agreement between the team and the installed framework. It also needs a way back.

This chapter brings the previous five workshops together. You can run the rehearsal against the pinned installation today and use its observations as a baseline for a future candidate. We will be careful about what a successful rehearsal proves. Running one snapshot twice does not establish compatibility with an untested release.

![A reversible rehearsal leaves a record of activation and removal.](images/chapter-33/decision.png)

*Figure 33.1 · A reversible rehearsal leaves a record of activation and removal.* [Mermaid source](images/chapter-33/decision.mmd)

## 33.2 Decide what belongs in the compatibility contract

The team cares about three different things. First, the files must be readable. Second, the resolved instructions must preserve the team's decisions. Third, the engineering behavior should still produce a useful outcome. A parser can settle the first question and help with the second. The last one requires a task.

| Surface | What to keep stable | Change worth investigating |
| :--- | :--- | :--- |
| Build route | Team full, personal oneshot, both facts retained | Personal setting silently stops taking effect |
| Shared role rule | PM and architect only in the tested inventory | New unintended audience |
| PRD | One ownership question immediately after invariants | Missing or displaced section |
| Review | Original thorough IDs plus one new ID | Accidental replacement |
| Story check | Complete and incomplete mappings get distinct results | Missing evidence appears acceptable |
| Rollback | Original Build configuration and interview order | Effective state survives removal |

The rehearsal below covers the BMAD profile, template and render checks. Run the separate Chapter 32 story checker on both fixture files as well. A field can remain present while its meaning changes. The review lens might still be named correctly but receive a different input. Retain a known faulty patch and a known acceptable patch for a behavioral trial after the structural checks.

## 33.3 Run the compatibility rehearsal

Use an initialized, clean project from Chapter 21. If you applied the earlier overrides manually, choose another clean workshop. The script copies the project's skill and BMAD directories into a unique temporary location. Use only a trusted teaching installation with local copies of skills. Avoid symlinks, linked configurations, credentials and production projects. The resolver and renderer run through uv and may need package access.

From the book root, supply the actual clean project path.

```powershell
$clean = Join-Path $HOME 'north-desk-bmad'
.\code\chapter-33\scripts\rehearse.ps1 -Project $clean
```

Read [the complete rehearsal](../code/chapter-33/scripts/rehearse.ps1) before running it. It refuses an existing customization inventory in the copy, apart from the standard ignore file. The temporary folder is removed on exit. No live assistant is required.

The reference run produced the following observations.

[rehearsal.txt](../code/chapter-33/expected-output/rehearsal.txt)

```text
PASS base workflow
PASS personal route and two facts
PASS team route
PASS scope pm
PASS scope architect
PASS scope dev
PASS placement note alone appends
PASS full interview order
PASS review lens inventory
PASS rendered ownership review
PASS workflow rollback
PASS template rollback
```

The first placement test deliberately reproduces a limitation. If an updated template resolver starts honoring the placement note, that check might fail for a good reason. Inspect the sequence and decide whether to retire the explicit list. Resist the temptation to replace every saved result with whatever a new installer produced.

### What the checks compare

The test reads the installed base list before adding a lens. It expects the resolved IDs to contain every base ID in its original order plus the new one. That protects against displacing a built-in rule during this particular merge. It does not tell you whether a built-in rule disappeared between releases. For that, compare the clean inventories of both versions separately.

Likewise, the template check derives its expected sequence from the clean installation. It catches a missing base section caused by an override. Compare the clean templates themselves as a second test. Otherwise the team can lose a question upstream and never notice.

### Compare clean installations in PowerShell

Set the two paths to independently installed projects before running this example. Leave the candidate directory absent until an actual upgrade is available.

```powershell
function Get-NorthLensIds([string]$Root) {
    $script = Join-Path $Root '_bmad\scripts\resolve_customization.py'
    $skill = Join-Path $Root '.claude\skills\bmad-build'
    $json = uv run $script --project-root $Root --skill $skill --key workflow --no-workspace
    if ($LASTEXITCODE -ne 0) { throw "Resolution failed in $Root" }
    return ($json | ConvertFrom-Json).workflow.thorough_lenses.id
}
$candidate = Join-Path $HOME 'north-bmad-candidate'
if (Test-Path $candidate) {
    Compare-Object @(Get-NorthLensIds $clean) @(Get-NorthLensIds $candidate)
} else {
    Write-Output 'A second installation is required for the comparison.'
}
```

An empty difference covers membership and multiplicity under the command's comparison rules. Compare ordered sequences and instruction content separately when either is significant. Run the rehearsal against both installations. Save the version record, output, differences, decisions and the person responsible for approving any deliberate contract change.

## 33.4 Java workshop · Upgrade

**Working directory** · [code/chapter-33](../code/chapter-33/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Two space-separated comma lists describe baseline and candidate capabilities by stable ID. Order is immaterial. Added IDs require review. Removed IDs block adoption and take priority.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | a,b b,a | SAME | Reordered |
| C02 | a,b a | BLOCK b | Removed |
| C03 | a,b a,c | BLOCK b | Replacement |
| C04 | a a,b | REVIEW b | New capability |
| C05 | a,b c,d,e | BLOCK a,b | Longer but incomplete |
| C06 | a,b,c a,b,c | SAME | Stable |
| C07 | a a,a | SAME | Set comparison only |
| C08 | a a,z,b | REVIEW b,z | Sort additions |

**Claude Code review brief**

> A dependency upgrade adds two reviewers and removes the ownership reviewer. Construct the smallest example in which the candidate has more capabilities and still loses a required one. Explain the difference between an added capability and an authorized replacement.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-33/starter/Upgrade.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected BLOCK b, saw REVIEW c
PASS C04
FAIL C05 expected BLOCK a,b, saw REVIEW c,d,e
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

The starter compares set sizes before inspecting what disappeared. Two different inventories can have equal size. Compute the missing identities first. If any are absent, report them before suggesting that the team review the additions. A production report should preserve both differences for investigation.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Upgrade.java`. Keep the [case table](../code/chapter-33/specifications/cases.md) and [test reader](../code/chapter-33/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Upgrade {
    public static String run(String input) {
        String[] sides = input.split(" ");
        var baseline = new TreeSet<>(List.of(sides[0].split(",")));
        var candidate = new TreeSet<>(List.of(sides[1].split(",")));
        var missing = new TreeSet<>(baseline);
        missing.removeAll(candidate);
        if (!missing.isEmpty()) return "BLOCK " + String.join(",", missing);
        candidate.removeAll(baseline);
        return candidate.isEmpty() ? "SAME" : "REVIEW " + String.join(",", candidate);
    }
}
```

## 33.5 Does a larger inventory guarantee compatibility?

Hold the number of entries fixed and rotate a single identity. Then restore the old identity while retaining the addition. Both cases deserve attention for different reasons.

Run the [generated checks](../code/chapter-33/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for edge,owner edge,new1
Expected BLOCK owner, saw REVIEW new1
Checks = 48, failures = 24
```

The reference result is `Checks = 48, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Upgrade.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 24; i++) {
            String fresh = "new" + i;
            expect("edge,owner edge," + fresh, "BLOCK owner");
            expect("edge,owner owner,edge," + fresh, "REVIEW " + fresh);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 33.6 Run a rollback drill before accepting the new version

Imagine the candidate has already generated a PRD using a changed template. Reinstalling the previous version will not undo that document. Archive the generated artifact and identify which decisions were made from it. Restore the known working installation in a separate location. Reapply the reviewed overrides and run the checks again. Reconcile any work completed under the candidate before reopening the process.

**Exercise.** The new release renames a lens and describes it as equivalent. Should the check pass? A stable-ID comparison should stop. Read the new instructions, run both challenge patches and record an explicit migration if the behavior is acceptable. A silent alias can hide a change in responsibility.

**Exercise.** Which artifact would you show in a technical interview? Start with the failed placement experiment. Show the sparse extension, the corrected sequence and the rollback evidence. Then explain why a human still has to evaluate the resulting interview. That sequence demonstrates a change to framework behavior and the ability to maintain it.

Part VII moves the same product into GSD Core. We will carry the decisions and the examples forward while giving the next framework a fresh project of its own.

[← Chapter 32](chapter-32.md) · [Contents](contents.md) · [Chapter 34 →](chapter-34.md)
