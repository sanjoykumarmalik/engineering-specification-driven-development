# Chapter 55 · Upgrading a Custom OpenSpec Workflow and Proving Rollback

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part X · Customizing and Extending OpenSpec

[← Chapter 54](chapter-54.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-55/README.md) · [Chapter 56 →](chapter-56.md)

## 55.1 The upgrade that looked harmless

The release review starts with a screenshot of an identical task list on two versions of OpenSpec. Maya asks to see the screen one minute earlier, before the evidence file existed.

Nobody took that screenshot.

The important property of the North extension is a transition. A task must wait for a register, become available once it exists, and still fail independent review if the register is wrong. Comparing the final list tells us almost nothing about the intervening decisions. We will capture those transitions on two pinned releases and repeat the original experiment after switching back.

![A successful candidate run and a reproducible fallback answer separate operational questions.](images/chapter-55/decision.png)

*Figure 55.1 · A successful candidate run and a reproducible fallback answer separate operational questions.* [Mermaid source](images/chapter-55/decision.mmd)

## 55.2 Define compatibility in observable terms

The local schema contains prose, artifact paths, dependencies, tasks and an apply instruction. An upstream release can improve the prose without breaking the dependency. It can also preserve every sentence and change the response field consumed by a checker. Compare both the fork and the behavior.

| Checkpoint | Expected observation | Why it matters |
| :--- | :--- | :--- |
| Instructions | Five artifacts receive the intended context and rules | A loaded schema can still have the wrong audience |
| Missing register | Tasks blocked | The new prerequisite is active |
| Swapped register | Tasks ready | File discovery and semantic review remain distinct |
| External check | WRONG R1 and unsuccessful process | The refusal traveled through the runner |
| Corrected register | REVIEW and successful process | A broken runner cannot win by always failing |

Before running anything, agree on what a change of behavior means. Suppose an upgraded tool learns to reject malformed evidence earlier. That might be an improvement. It still breaks a rehearsal that expects a ready state. Investigate where responsibility moved, amend the contract with a deliberate decision and preserve the old result for comparison.

## 55.3 Install two isolated executables

From the extracted repository root use PowerShell 7, Node 24, npm and JDK 21. The following commands create two project-local installs and invoke the comparison without modifying a global executable. Keep the lockfiles if you need to repeat the exact dependency resolution later.

```powershell
$matrix = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
$bins = @{}
foreach ($v in '2.3.0','2.4.1') {
    $install = Join-Path $matrix $v
    New-Item -ItemType Directory -Path $install -Force | Out-Null
    Push-Location $install
    try {
        npm init -y | Out-Null
        npm install --save-exact "@fission-ai/openspec@$v"
        if ($LASTEXITCODE) { throw "Cannot install $v" }
        $bins[$v] = (Resolve-Path .\node_modules\.bin\openspec.cmd).Path
    } finally { Pop-Location }
}
$trials = Join-Path $matrix runs
& pwsh -NoProfile -File .\code\chapter-55\scripts\compare.ps1 -Old $bins['2.3.0'] -Candidate $bins['2.4.1'] -Root $trials
if ($LASTEXITCODE) { throw 'Inspect project directories' }
```

The recorded runs produced the same trace, `blocked,ready,reject`, followed by the positive control on 2.3.0, 2.4.1 and the rebuilt 2.3.0. The compact trace is our notation. It is assembled only after the underlying assertions pass.

## 55.4 Inspect the actual migration

Read the two programs in execution order. The coordinator selects a distinct project for each trial. The worker forks the installed base and applies the small North change. Rebuilding from the new upstream source lets the team see when the extension no longer fits.

[compare.ps1](../code/chapter-55/scripts/compare.ps1)

```powershell
param([Parameter(Mandatory)][string]$Old,
      [Parameter(Mandatory)][string]$Candidate,
      [Parameter(Mandatory)][string]$Root)
$ErrorActionPreference = 'Stop'
if (Test-Path $Root) {throw 'Use a fresh directory'}
New-Item -Type Directory $Root | Out-Null
foreach ($trial in 'base','candidate','restored') {
    $cli = if ($trial -eq 'candidate') {$Candidate} else {$Old}
    $version = if ($trial -eq 'candidate') {'2.4.1'} else {'2.3.0'}
    $line = & pwsh -NoProfile -File "$PSScriptRoot/rehearse.ps1" -Cli $cli -Destination "$Root/$trial"
    if ($LASTEXITCODE -ne 0 -or $line -notcontains "PASS $version blocked,ready,reject plus positive control") {throw "Check $trial"}
    Write-Output "$trial $line"
}
```

[rehearse.ps1](../code/chapter-55/scripts/rehearse.ps1)

```powershell
param([Parameter(Mandatory=$true)][string]$Cli,
      [Parameter(Mandatory=$true)][string]$Destination)
$ErrorActionPreference = 'Stop'
$lab = (Resolve-Path "$PSScriptRoot/..").Path
$cliPath = (Resolve-Path $Cli).Path
if (Test-Path -LiteralPath $Destination) { throw 'Use a new project directory' }
$project = (New-Item -ItemType Directory -Path $Destination).FullName
$prior = $env:OPENSPEC_TELEMETRY
$env:OPENSPEC_TELEMETRY = '0'
function Invoke-LocalOpenSpec {
    $response = & $cliPath @args
    if ($LASTEXITCODE -ne 0) { throw "OpenSpec failed for $args" }
    return $response
}
function Read-Normalized([string]$File) {
    return (Get-Content $File -Raw).Replace("`r`n","`n").Trim()
}
Push-Location $project
try {
    $code = Split-Path $lab
    $version = Invoke-LocalOpenSpec --version
    if ($version -notin '2.3.0','2.4.1') {throw 'Unexpected version'}
    Invoke-LocalOpenSpec init --scope project --tools claude --no-animation . | Out-Null
    Copy-Item "$code/chapter-51/workshop/config.yaml" openspec/config.yaml -Force
    Invoke-LocalOpenSpec schema fork spec-driven north-guard --json | Out-Null
    $schema = 'openspec/schemas/north-guard'
    $yaml = Read-Normalized "$schema/schema.yaml"
    $patch = (Get-Content "$code/chapter-52/workshop/evidence.yaml" -Raw).TrimEnd()
    $marker = '  - id: tasks'
    $edge = '      - design'
    foreach ($target in $marker,$edge) {
        if (@($yaml.Split("`n") | Where-Object { $_ -ceq $target }).Count -ne 1) {throw 'Review fork'}
    }
    $yaml = $yaml.Replace("$marker`n","$patch`n`n$marker`n").Replace("$edge`n","$edge`n      - evidence`n")
    $yaml = $yaml -replace '(?m)^description: .+$','description: North snapshot review with paired evidence'
    Set-Content "$schema/schema.yaml"  $yaml
    Copy-Item "$code/chapter-52/workshop/evidence.md" "$schema/templates"
    Invoke-LocalOpenSpec schema validate north-guard --json | Out-Null
    Invoke-LocalOpenSpec new change guard-demo --schema north-guard | Out-Null
    foreach ($artifact in 'proposal','design','specs','tasks','evidence') {
        $j = Invoke-LocalOpenSpec instructions $artifact --change guard-demo --json | ConvertFrom-Json
        if ($j.context -notmatch 'NORTH_SCOPE' -or
            (($j.rules -join ' ') -match 'NORTH_PRESERVE') -ne ($artifact -eq 'specs') -or
            (($j.rules -join ' ') -match 'NORTH_REPLAY') -ne ($artifact -eq 'tasks')) {throw "Audience $artifact"}
    }
    $dir='openspec/changes/guard-demo'
    New-Item -Type Directory "$dir/specs/snapshot-check" | Out-Null
    Copy-Item "$code/chapter-48/workshop/snapshot.md" "$dir/specs/snapshot-check/spec.md"
    Copy-Item "$lab/workshop/proposal.md","$lab/workshop/design.md" $dir
    function Get-TaskState {
        $j = Invoke-LocalOpenSpec status --change guard-demo --json | ConvertFrom-Json
        return ($j.artifacts | Where-Object id -eq tasks).status
    }
    if ((Get-TaskState) -ne 'blocked') {throw 'Missing dependency'}
    Copy-Item "$code/chapter-53/workshop/swapped.txt" "$dir/evidence.txt"
    if ((Get-TaskState) -ne 'ready') {throw 'Unexpected task state'}
    $gate = "$code/chapter-54/scripts/gate.ps1"
    $bad = & pwsh -NoProfile -File $gate -Cli $cliPath 2>&1
    if ($LASTEXITCODE -eq 0 -or $bad -notcontains 'WRONG R1') {throw "No semantic refusal $bad"}
    Copy-Item "$code/chapter-53/workshop/valid.txt" "$dir/evidence.txt" -Force
    $good = & pwsh -NoProfile -File $gate -Cli $cliPath
    if ($LASTEXITCODE -ne 0 -or $good[-1] -ne 'REVIEW') {throw 'Positive control'}
    Write-Output "PASS $version blocked,ready,reject plus positive control"
} finally {
    Pop-Location
    $env:OPENSPEC_TELEMETRY = $prior
}
```

Pay particular attention to the two marker checks. They make a narrow claim about these specific source layouts. Even a single exact line can move to an unrelated section. The schema validation and the blocked-to-ready transition provide additional checks on the result. For a long-lived extension, parse the upstream YAML with a maintained library and assert that the changed dependency belongs to tasks. Keep a readable diff of generated files alongside behavioral checks.

## 55.5 Rehearse the part automation cannot infer

The three clean projects prove that the old environment can be reconstructed from these inputs. They leave a further question about work in progress. Can an old reader open a change last written by the new tool?

Before an actual migration, copy representative in-flight changes into isolated projects. Include one without evidence, one with a register and unfinished tasks, and one ready for archive. Preserve the original metadata. Read status, instructions and task counts under the candidate. Make one planned edit in the copy. Reopen that copy under the prior version and compare the meaning of the fields. If the old reader cannot represent a new field, retain the original snapshots and define how new work will be carried forward. Reinstalling an executable cannot reverse an incompatible data conversion.

A release owner should publish the stop condition and the restoration owner before the first pilot. In this example the loss of a required refusal stops expansion even when most other cases pass.

## 55.6 Java workshop · Compatibility

**Working directory** · [code/chapter-55](../code/chapter-55/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Three strings describe the original, candidate and restored observations. Required events are blocked, ready and reject. Event order and multiplicity are significant. A dash means no trace.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | blocked,ready,reject blocked,ready,reject blocked,ready,reject | REVIEW | Round trip |
| C02 | blocked,ready,reject ready,blocked,reject blocked,ready,reject | DRIFT | Order changed |
| C03 | blocked,ready,reject blocked,ready,reject - | RESTORE | Lost fallback |
| C04 | - - - | BASELINE | No experiments |
| C05 | blocked,ready,reject blocked,ready blocked,ready,reject | DRIFT | Missing negative |
| C06 | blocked,ready,reject - - | RESTORE | Both paths broken |
| C07 | ready ready ready | BASELINE | Consistent defect |
| C08 | blocked,ready,reject blocked,ready,reject,reject blocked,ready,reject | DRIFT | Repeated event |

**Claude Code review brief**

> Analyze three traces in which the candidate and restoration disagree in different ways. Decide which incident deserves immediate attention. Avoid sorting or deduplicating events before comparing them.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-55/starter/Compatibility.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected RESTORE, saw REVIEW
PASS C04
PASS C05
FAIL C06 expected RESTORE, saw DRIFT
PASS C07
PASS C08
Cases = 8, failures = 2
```

The starter compares only the candidate and original. A failed fallback goes unnoticed. Check the validity of the baseline first, then the recovered behavior, then the candidate. The compact output prioritizes one finding. Retain all three raw observations for diagnosis.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Compatibility.java`. Keep the [case table](../code/chapter-55/specifications/cases.md) and [test reader](../code/chapter-55/tests/Checks.java) unchanged. Run these commands after the repair.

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
        var p = input.split(" ");
        if (!p[0].equals("blocked,ready,reject")) return "BASELINE";
        if (!p[2].equals(p[0])) return "RESTORE";
        return p[1].equals(p[0]) ? "REVIEW" : "DRIFT";
    }
}
```

## 55.7 When two paths break, which problem comes first?

Cross a healthy, incomplete and absent candidate with the same three restoration states. A broken restoration is reported first so the operator knows the fallback is uncertain.

Run the [generated checks](../code/chapter-55/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for blocked,ready,reject blocked,ready,reject ready
Expected RESTORE, saw REVIEW
Checks = 9, failures = 6
```

The reference result is `Checks = 9, failures = 0`. Inspect how the expected values are constructed before trusting the count.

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
        var good = "blocked,ready,reject";
        var traces = List.of(good,"ready","-");
        for (int i=0;i<3;i++) for (int j=0;j<3;j++)
            expect(good+" "+traces.get(i)+" "+traces.get(j),
                   j > 0 ? "RESTORE" : i > 0 ? "DRIFT" : "REVIEW");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 55.8 Upgrade review questions

**Both releases accept the wrong register. Are they compatible?** They agree with one another and violate the approved baseline. The refusal is independently specified. Establish a valid baseline before comparing versions.

**The fork description changed. Should the team stop?** Read the difference. A clearer explanation of the same graph is an editorial change. A new instruction directing an agent to skip evidence changes the working contract even if the file dependencies are identical. Include an assisted authoring trial when instructions change materially.

North now has an extension with a defined dependency, independent checker and tested reconstruction path. Part XI carries the same desk decision into GitHub Spec Kit and asks which parts of the design travel well.

[← Chapter 54](chapter-54.md) · [Contents](contents.md) · [Chapter 56 →](chapter-56.md)
