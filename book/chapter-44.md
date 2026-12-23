# Chapter 44 · Upgrading and Rolling Back a GSD Extension

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VIII · Customizing and Extending GSD Core

[← Chapter 43](chapter-43.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-44/README.md) · [Chapter 45 →](chapter-45.md)

## 44.1 The upgrade meeting starts with a missing question

“Did it install?” asks the engineering manager.

“Yes,” says Ravi.

“Did it still catch the missing equals sign?”

The second question changes the meeting. The installation log is useful, but it cannot answer whether a project-specific extension still has the effect the team depends on. To answer that question we need a known bad change, a known acceptable change and a way to compare two installations without changing the sample between runs.

This chapter completes the GSD section with a real comparison of releases 1.24.0 and 1.25.0. The exercise uses the same North fixtures against both local installations. We also remove the effect of a plan refinement and inspect what survives. The result is deliberately bounded. The experiments exercise selected helpers and project-owned programs. They do not represent a full migration of every GSD workflow.

![The upgrade decision depends on independent expectations and a demonstrated recovery path.](images/chapter-44/decision.png)

*Figure 44.1 · The upgrade decision depends on independent expectations and a demonstrated recovery path.* [Mermaid source](images/chapter-44/decision.mmd)

## 44.2 Specify compatibility as an observable promise

Start by writing down the changes that would upset the North team. The adapter must still find the plan. It must still preserve the front matter. A second invocation must leave the file unchanged. A timer regression must still produce a revision finding. An unrelated workload must remain outside the adapter's scope.

Those observations are more useful than a demand that every generated file be identical between releases. A release may improve a help message or introduce a new optional field without harming North. Conversely, the same broken output on two installations is still broken.

| Interface | Stable expectation | Deliberate challenge |
| :--- | :--- | :--- |
| Configuration | Read and write typed settings through the installed helper | Disable the feature, change the pass count and restore the baseline. |
| Plan discovery | Identify one phase and two ordered plans | Inspect a phase with no completion summaries. |
| Refinement | One note in the eligible plan, unchanged unrelated plan | Supply a conflicting marker and malformed input. |
| External review | A recognizable regression yields a line-specific finding | Supply a process input with no supported timer. |
| Independent checks | The approved contract distinguishes the starter and repair | Replace the candidate's own timer script. |
| Recovery | A known plan can be recovered separately from the settings | Preserve the refined copy while restoring the original. |

Keep the reference expectations in the review package. Do not regenerate them from the candidate during the comparison. If a changed expectation is justified, record the decision separately and rerun the comparison under the newly approved policy.

### Decide which version numbers you are comparing

Several versions coexist in the workshop. The GSD distribution has a release number. The adapter's managed note has a format identifier. The plan describes a phase and a plan number. The Java exercise uses a result format called v1. They change for different reasons.

A GSD upgrade can preserve the adapter format. A change from five to ten minutes may require a new managed note without changing the GSD release. Document which identifier controls each migration. Using one number for all four makes it hard to tell which component should be rolled back.

## 44.3 Build an isolated comparison

The following commands start in the book root. Use a machine where the two pinned packages can be reviewed and installed. As in Chapter 34, installation writes host configuration. Use fresh directories outside the book and do not run these commands against a working delivery repository.

```powershell
$book = (Get-Location).Path
$trial = Join-Path $HOME 'north-gsd-comparison'
if (Test-Path $trial) { throw 'Choose an empty comparison location' }
New-Item -ItemType Directory -Path $trial | Out-Null
foreach ($version in '1.24.0','1.25.0') {
    $folder = Join-Path $trial $version
    New-Item -ItemType Directory -Path $folder | Out-Null
    Push-Location $folder
    try {
        git init
        npx "@opengsd/gsd-core@$version" --claude --local
        if ($LASTEXITCODE -ne 0) { throw "Install failed for $version" }
        $actual = (Get-Content .\.claude\gsd-core\VERSION -Raw).Trim()
        if ($actual -cne $version) { throw "Unexpected installation $actual" }
    } finally { Pop-Location }
}
```

The recorded experiment used the local installer entry points of the two npm distributions on Linux with Node 24.24.0 and PowerShell 7.4.19. The programs below rely on the project-local paths in those releases. An installation for another runtime may have a different layout. Read the [GSD Core repository](https://github.com/open-gsd/gsd-core) and the installed helper before porting the comparison.

The use of two distinct directories avoids an important trap. Updating the first installation in place can leave files that a clean second installation would never have produced. Conversely, comparing clean installations does not exercise an in-place migration. A production upgrade needs another controlled run on a representative copy of existing project state. Keep that test separate from this one.

## 44.4 Execute the contract suite

```powershell
$old = Join-Path $trial '1.24.0'
$new = Join-Path $trial '1.25.0'
pwsh -NoProfile -File "$book\code\chapter-44\scripts\compare.ps1" -Previous $old -Candidate $new
if ($LASTEXITCODE -ne 0) { throw 'Do not infer compatibility from a partial run' }
```

The driver below delegates to the same reproducible labs you have already used. Notice where the independent Java evidence check sits. Its inputs are held constant. It runs once after the two installed-tool comparisons, so we can distinguish an application fixture problem from a version-specific helper failure.

[compare.ps1](../code/chapter-44/scripts/compare.ps1)

```powershell
param([Parameter(Mandatory=$true)][string]$Previous,
      [Parameter(Mandatory=$true)][string]$Candidate)
$ErrorActionPreference = 'Stop'
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$ids = @()
foreach ($project in $Previous,$Candidate) {
    $id = (Get-Content "$project/.claude/gsd-core/VERSION" -Raw).Trim()
    if (!$id -or $ids -contains $id) { throw 'Supply two distinct GSD versions' }
    $ids += $id
    Write-Output "GSD $id"
    foreach ($test in '40/scripts/check-adapter','41/scripts/profile','42/scripts/review-test') {
        $lines = & pwsh -NoProfile -File "$code/chapter-$test.ps1" -Project $project
        if ($LASTEXITCODE -ne 0) { throw "Failure in $test under $id" }
        $label = if ($test.StartsWith("40/")) { "adapter" } else { "contract" }
        $baseline = Get-Content "$code/chapter-$($test.Substring(0,2))/expected-output/$label.txt"
        if (($lines -join "|") -cne ($baseline -join "|")) { throw "Observation drift in $test" }
        Write-Output "PASS $test"
    }
    & pwsh -NoProfile -File "$PSScriptRoot/rollback.ps1" -Project $project
    if ($LASTEXITCODE -ne 0) { throw "Rollback failed under $id" }
}
& pwsh -NoProfile -File "$code/chapter-43/scripts/check-evidence.ps1"
if ($LASTEXITCODE -ne 0) { throw 'Independent evidence failed' }
Write-Output 'PASS bounded comparison only'
```

The recorded observations were as follows.

[comparison.txt](../code/chapter-44/expected-output/comparison.txt)

```text
GSD 1.24.0
PASS 40/scripts/check-adapter
PASS 41/scripts/profile
PASS 42/scripts/review-test
PASS disabling left prior content intact
PASS original bytes and structure restored with separate review copy
GSD 1.25.0
PASS 40/scripts/check-adapter
PASS 41/scripts/profile
PASS 42/scripts/review-test
PASS disabling left prior content intact
PASS original bytes and structure restored with separate review copy
PASS independent runner, distinct candidates, same policy, three current results
PASS bounded comparison only
```

The driver compares each suite's output with the approved observations in Chapters 40, 41 and 42. It expects the full ordered result. A change in diagnostic wording can therefore stop the comparison even if behavior remains compatible. That is a signal to inspect the difference. After understanding it, you may decide to replace a brittle text comparison with a versioned structured field.

### What happened in this comparison?

Both helper versions found the expected plans and accepted their structure. The adapter refined the first plan and left the second alone. Its unsupported-input checks preserved their files. The same configuration round trips succeeded, and the local review program identified the deliberate regression.

The plan transformation and review program are project-owned. Running the same program twice does not prove that both host versions will call it in the same way. The test reads and writes configuration using each installed helper and exercises the adapters directly. It does not start Claude Code, simulate a model's planning decisions or create a pull request. A supervised session with a representative plan remains a separate acceptance step.

### Locate the first changed boundary

Suppose version B can read the configuration but the plan index is empty. Do not start by rewriting the adapter. It never received a plan. Inspect the selected project root, phase identifier, naming convention and folder contents. Compare the raw index output between releases before interpreting it.

If the index agrees and structure validation fails, examine the input contract. If the structure passes and the human note moves outside the verification section, inspect the transformation. A defect in this sequence can make later observations misleading. Preserve the first failing input and the first divergent result.

## 44.5 Rehearse withdrawal of the extension

Operations asks to turn off the extension immediately. What does that mean for a plan a supervisor has already reviewed? North distinguishes three actions.

1. Disable future automatic refinement. An explicitly requested run may still activate the script, so inspect saved invocations as well.
2. Decide whether the existing note should remain. It may contain the only record of a review concern.
3. Restore an earlier artifact only when the owner confirms that subsequent work has been accounted for.

The following rehearsal owns a temporary directory. It saves the original plan, applies the real adapter, keeps the refined plan as a separate review copy and disables the setting. The first assertion shows that disabling a feature does not undo its prior writes. It then restores the original, compares bytes and asks the installed helper to inspect structure again.

[rollback.ps1](../code/chapter-44/scripts/rollback.ps1)

```powershell
param([Parameter(Mandatory=$true)][string]$Project)
$ErrorActionPreference = 'Stop'
$tool = (Resolve-Path "$Project/.claude/gsd-core/bin/gsd-tools.cjs").Path
$temp = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
& "$PSScriptRoot/../../chapter-34/scripts/prepare.ps1" -Destination $temp
Push-Location $temp
try {
    git init -q
    if ($LASTEXITCODE -ne 0) { throw 'Local Git initialization failed' }
    $plan = '.planning/phases/01-reminder/01-01-PLAN.md'
    $baseline = (Get-FileHash $plan).Hash
    Copy-Item $plan 'original.md'
    & bash ./north-review.sh $plan 2 | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Adapter failed' }
    $refined = (Get-FileHash $plan).Hash
    if ($refined -eq $baseline) { throw 'Expected a real change' }
    Copy-Item $plan 'retained-review.md'
    node $tool config-set workflow.plan_bounce false | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Disable failed' }
    $flag = node $tool config-get workflow.plan_bounce --raw
    if ($flag -cne 'false' -or (Get-FileHash $plan).Hash -ne $refined) {
        throw 'Setting and artifact were not independent'
    }
    Write-Output 'PASS disabling left prior content intact'
    if ((Get-FileHash $plan).Hash -ne $refined) { throw 'Plan edited after review' }
    Copy-Item original.md $plan -Force
    $shape = node $tool verify plan-structure $plan | ConvertFrom-Json
    if ($LASTEXITCODE -ne 0 -or !$shape.valid -or (Get-FileHash $plan).Hash -ne $baseline -or
        (Get-FileHash retained-review.md).Hash -ne $refined) { throw 'Bad restoration' }
    Write-Output 'PASS original bytes and structure restored with separate review copy'
} finally {
    Pop-Location
    Remove-Item -LiteralPath $temp -Recurse -Force
}
```

The copy saved inside the rehearsal is intentionally temporary. It exists long enough to demonstrate preservation during the rollback. A real incident requires an evidence location outside the directory being replaced. Preserve any generated summaries and dependent approvals too.

The digest comparison before overwriting is a useful warning about later edits. It cannot coordinate concurrent writers. This workshop has one writer in a private directory. For shared work, review a version-control change against a known revision and stop if that revision is no longer current.

### A rollback can reopen a business decision

Imagine the refined plan contained the only instruction to test acceptance at second 300. Restoring the original plan removes that sentence. The underlying business requirement still applies. Check that the approved cases remain attached and that somebody has reviewed the resulting plan. A successful byte comparison is an accurate technical observation with a limited meaning.

## 44.6 Java workshop · Compatibility

**Working directory** · [code/chapter-44](../code/chapter-44/README.md) · JDK 21 and PowerShell 7

### Make a prediction

The first token names the candidate format revision. Remaining tokens are unique probe/expected/observed triples. Required probes are read, edit, repeat and restore. Dash means no observation. The exercise supports format v1, independent of the GSD release number.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | v1 read/a/a edit/b/b repeat/b/b restore/a/a | COMPATIBLE | All assertions hold |
| C02 | v1 read/a/a edit/b/b repeat/b/b restore/a/b | DRIFT restore | Rollback lost |
| C03 | v1 read/a/a edit/b/b repeat/b/b | UNKNOWN restore | Rollback untested |
| C04 | v1 read/a/a edit/b/c repeat/b/d restore/a/a | DRIFT edit,repeat | Two different outcomes |
| C05 | v1 read/a/a edit/b/- repeat/b/b restore/a/a | UNKNOWN edit | No observation |
| C06 | v2 read/a/a | FORMAT | New result schema |
| C07 | v1 read/a/a edit/b/b restore/a/a | UNKNOWN repeat | No second pass |
| C08 | v1 read/a/c | DRIFT read | Known discrepancy takes priority |

**Claude Code review brief**

> Construct a comparison in which the two versions agree with one another and both fail the restore promise. Distinguish an absent observation from an observed difference. Explain why those results require different investigations.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-44/starter/Compatibility.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected DRIFT restore, saw COMPATIBLE
FAIL C03 expected UNKNOWN restore, saw COMPATIBLE
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

The starter leaves restore out of the required set. It reports compatibility when restoration failed and when no restoration attempt was made. Restore the missing obligation. Report known drift first and retain the underlying raw observations so missing evidence can still be investigated. A compatibility word in this model covers only the four declared probes.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Compatibility.java`. Keep the [case table](../code/chapter-44/specifications/cases.md) and [test reader](../code/chapter-44/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Compatibility {
    public static String run(String input) {
        var tokens = input.split(" ");
        if (!tokens[0].equals("v1")) return "FORMAT";
        var pending = new TreeSet<>(Set.of("read","edit","repeat","restore"));
        var changed = new TreeSet<String>();
        for (int i = 1; i < tokens.length; i++) {
            String[] p = tokens[i].split("/");
            if (!pending.contains(p[0]) || p[2].equals("-")) continue;
            pending.remove(p[0]);
            if (!p[1].equals(p[2])) changed.add(p[0]);
        }
        if (!changed.isEmpty()) return "DRIFT " + String.join(",", changed);
        return pending.isEmpty() ? "COMPATIBLE" : "UNKNOWN " + String.join(",", pending);
    }
}
```

## 44.7 Can matching failures look like a successful upgrade?

Set one observed value to an unexpected result while the other three retain their expected values. A comparison that merely checks whether two installations produced the same output would accept the same regression twice. Compare each against the independently agreed expectation.

Run the [generated checks](../code/chapter-44/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for v1 read/r1/r1 edit/r1/r1 repeat/r1/r1 restore/r1/different
Expected DRIFT restore, saw COMPATIBLE
Checks = 40, failures = 10
```

The reference result is `Checks = 40, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Compatibility.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var probes = List.of("read","edit","repeat","restore");
        for (String selected : probes) {
            for (int version = 1; version <= 10; version++) {
                var row = new StringJoiner(" ").add("v1");
                for (String probe : probes) {
                    String expected = "r" + version;
                    row.add(probe + "/" + expected + "/" +
                            (probe.equals(selected) ? "different" : expected));
                }
                expect(row.toString(), "DRIFT " + selected);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 44.8 Write a decision the next maintainer can defend

A suitable entry for the team's upgrade record would read as follows.

> North tested the declared local extension contracts against GSD Core 1.24.0 and 1.25.0 using fixed synthetic input. Both installations passed the selected helper and adapter checks. The original plan was recovered in the isolated rollback trial. An interactive planning session, existing-project migration and real release workflow remain outside the result. Recommend a supervised trial on a representative repository copy.

A decision like this gives another team a starting point. They can repeat the evidence, disagree with the remaining risk and choose a different adoption date.

**Exercise 1.** Both releases generate plans that look acceptable, but the new command no longer accepts a configured path containing spaces. Should North care? Test the actual installation paths used by developers and build agents. If a supported path fails, the contract needs another fixture. A successful short-path example does not settle it.

**Exercise 2.** The upgraded assistant produces fewer review comments. Is the extension more accurate? Use the same known defects and acceptable changes. Compare missing findings, false alarms and review effort separately. A lower comment count can arise from a weaker detector.

**Exercise 3.** Which artifact would you show in a framework engineering interview? Start with the actual requirement that prompted the change. Show the project setting, the reviewed code, one negative case, the two-version comparison and the rollback result. Finish with the evidence you still need before deployment. Each item should be inspectable without trusting a chat transcript.

Part VIII ends with a team that can install, change, test and retire a local extension. Part IX takes a different route into the same product. We will ask OpenSpec to make a single disputed sentence visible as a proposed change to an existing capability.

[← Chapter 43](chapter-43.md) · [Contents](contents.md) · [Chapter 45 →](chapter-45.md)
