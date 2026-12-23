# Chapter 43 · Extending GSD Verification with Independent Evidence

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VIII · Customizing and Extending GSD Core

[← Chapter 42](chapter-42.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-43/README.md) · [Chapter 44 →](chapter-44.md)

## 43.1 The passing build with a different question

At 10:15 Anika approves the reminder demonstration. At 11:00 the product owner adds a case in which two supervisors have the same first initial. At 11:05 Ravi brings up the earlier report. It is green. He asks whether the team really needs to rerun the tests. The application has barely changed.

Ask him to read the new question aloud. Did the 10:15 run establish that a supervisor could tell Maya from Meera?

The same application can pass one set of examples and fail another. A report needs to identify both the candidate and the questions it answered. If the two identities are missing, an assistant can assemble a convincing summary from observations that never belonged together.

In this chapter you will build an independent runner around the GSD reminder phase, deliberately replace a candidate's own test script, and inspect the evidence with a project skill. The exercise uses trusted teaching code. It gives the team a way to detect ordinary verification mistakes while leaving the actual acceptance decision with a reviewer.

![The evidence belongs to one selected candidate and one set of verification inputs.](images/chapter-43/decision.png)

*Figure 43.1 · The evidence belongs to one selected candidate and one set of verification inputs.* [Mermaid source](images/chapter-43/decision.mmd)

## 43.2 Decide what the candidate may supply

A common first attempt at independent verification is to ask another assistant to run the same script the builder just ran. That gives us a second observer. It also gives us the same test selection, the same working directory and the same opportunity to run a completed reference by mistake.

North separates the two sources of material. The candidate supplies `ReminderWindow.java` and `ReminderLedger.java`. A clean book extraction supplies the case tables, Java readers, combined observer and PowerShell launchers. The runner assembles a new working directory. Nothing in the candidate's own scripts decides which tests the runner invokes.

| Input | Source | Why it matters |
| :--- | :--- | :--- |
| Time comparison | Candidate | Determines the first eligible second |
| Offer identity | Candidate | Separates a retry from a later offer |
| Expected decisions | Independent extraction | Defines what the implementation must satisfy |
| Pilot.java | Independent extraction | Observes both classes together |
| Verification logic | Independent extraction | Chooses suites and interprets process results |
| Runtime versions | Actual runner | Explains some environment-specific differences |

The boundary is small on purpose. Adding a third application class without revising the input list can make a valid implementation fail to compile. That is a contract change. Decide which files are part of the candidate before broadening the copy command. Copying the whole workspace would reintroduce the scripts and expectations we set out to keep separate.

### Why two fingerprints are useful

Imagine a table of four runs. Build B differs from build A only in the timer expression. Policy Q differs from P only in one example that checks second 300.

| Run | Candidate | Test policy | Result |
| :--- | :--- | :--- | :--- |
| 1 | A | P | Pass |
| 2 | A | Q | Fail |
| 3 | B | P | Pass |
| 4 | B | Q | Pass |

This is an illustrative experiment. The first two rows isolate a stronger test. The middle pair changes both factors, so those two rows alone cannot explain the improvement. The second and fourth rows give us the useful comparison. Holding Q fixed, we can ask which application change brought the observed behavior into agreement.

The program uses a SHA-256 digest of an ordered manifest of filenames and file digests. The candidate and policy have separate manifests. Moving a checkout to another absolute directory does not change the relative names. Changing line endings can change the bytes and therefore the identity. That is a deliberate conservative choice for this exercise.

A content fingerprint does not identify the author or establish that a report came from a trusted job. The report remains an ordinary local file. In a real delivery environment, preserve the approved source revision, the build artifact identity, the CI job identity and the relevant toolchain as separate provenance. Manage the runner and expected outcomes independently of the candidate.

## 43.3 Run the independent observation

Start at the extracted repository root. The example creates a completed candidate from the supplied solution so we can examine a known result. For a live GSD change, substitute the path to the reviewed candidate that contains the two source files at its root.

```powershell
$book = (Get-Location).Path
$candidate = Join-Path $HOME 'north-evidence-candidate'
& "$book\code\chapter-34\scripts\prepare.ps1" -Destination $candidate -Variant completed
$report = Join-Path $candidate 'north-evidence.json'
pwsh -NoProfile -File "$book\code\chapter-43\scripts\evidence.ps1" -Candidate $candidate -Report $report
if ($LASTEXITCODE -ne 0) { throw 'Inspect the observation before proceeding' }
$evidence = Get-Content $report -Raw | ConvertFrom-Json
$evidence.observations | Format-Table suite,passed,exitCode
```

Use a new output name for every run. In a real trial, store the authoritative copy outside the working directory and give the reviewer a copy. The command here keeps the demonstration convenient for a local read-only exercise. The runner refuses to replace a report.

The [complete implementation](../code/chapter-43/scripts/evidence.ps1) is reproduced below. PowerShell 7.4 and JDK 21 are the workshop baseline. The script relies on the cumulative folder structure to obtain the Chapter 34 fixture.

[evidence.ps1](../code/chapter-43/scripts/evidence.ps1)

```powershell
param([Parameter(Mandatory=$true)][string]$Candidate,
      [Parameter(Mandatory=$true)][string]$Report)
$ErrorActionPreference = 'Stop'
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$src = (Resolve-Path $Candidate).Path
$out = [IO.Path]::GetFullPath($Report, (Get-Location).Path)
if (Test-Path $out) { throw 'Choose a new report path' }
$work = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
function Get-SetId([string[]]$Files) {
    $entries = foreach ($file in $Files) {
        $digest = (Get-FileHash -LiteralPath "$work/$file" -Algorithm SHA256).Hash
        "$file=$digest"
    }
    $bytes = [Text.Encoding]::UTF8.GetBytes(($entries -join "|"))
    return [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes))
}
function Invoke-NorthSuite([string]$Name,[string]$Script,[string]$Expected) {
    $lines = & pwsh -NoProfile -File "$work/$Script"
    $exitCode = $LASTEXITCODE
    $actual = ($lines -join "`n").Trim()
    $ok = ($exitCode -eq 0 -and $actual -ceq $Expected)
    return [ordered]@{suite=$Name; passed=$ok; exitCode=$exitCode; output=$actual}
}
& "$code/chapter-34/scripts/prepare.ps1" -Destination $work
try {
    $inputs = @('ReminderWindow.java','ReminderLedger.java')
    foreach ($file in $inputs) { Copy-Item -LiteralPath "$src/$file" -Destination $work -Force }
    $policy = @('checks-1/cases.md','checks-1/Checks.java','checks-2/cases.md',
        'checks-2/Checks.java','Pilot.java','test-1.ps1','test-2.ps1','run-pilot.ps1','evidence.ps1')
    Copy-Item -LiteralPath $PSCommandPath -Destination "$work/evidence.ps1"
    $candidateId = Get-SetId $inputs
    $policyId = Get-SetId $policy
    $cases = ((1..8 | ForEach-Object { 'PASS C{0:D2}' -f $_ }) -join "`n") + "`nCases = 8, failures = 0"
    $pilot = '[WAIT, SHOW-M, SEEN, CLOSED, SHOW-M, CLOSED, SHOW-A]'
    $observations = @(
        Invoke-NorthSuite 'timer' 'test-1.ps1' $cases
        Invoke-NorthSuite 'ledger' 'test-2.ps1' "$cases`n$pilot"
        Invoke-NorthSuite 'pilot' 'run-pilot.ps1' $pilot
    )
    if ($candidateId -ne (Get-SetId $inputs) -or $policyId -ne (Get-SetId $policy)) {
        throw 'Compared files changed during execution'
    }
    $reportData = [ordered]@{candidate=$candidateId; policy=$policyId
        java=(& java --version | Select-Object -First 1); powershell=$PSVersionTable.PSVersion.ToString()
        observations=$observations}
    $body = $reportData | ConvertTo-Json -Depth 6
    $stream = [IO.File]::Open($out, [IO.FileMode]::CreateNew)
    try {
        $bytes = [Text.Encoding]::UTF8.GetBytes($body)
        $stream.Write($bytes,0,$bytes.Length)
    } finally { $stream.Dispose() }
    if ($observations.passed -contains $false) { exit 1 }
} finally {
    Remove-Item -LiteralPath $work -Recurse -Force
}
```

### Read the report with some skepticism

Open the [saved example](../code/chapter-43/expected-output/example.json). In the reference run, timer and ledger each report eight passing table cases. The combined observer produces the seven expected decisions. The ledger script already calls the observer when its own table passes. The separate pilot observation runs the same integration again so that the reviewer can identify it directly. It is not an independent second implementation of the business rule. Avoid counting it as a second distinct test design.

The runner checks both the process outcome and the expected console text. That makes the example easy to inspect. It also couples the checker to presentation. If a maintainer improves the wording of a PASS line, these checks can fail without a behavior change. A production runner can publish a versioned machine-readable result and keep human progress messages separate.

The policy fingerprint covers the listed material, including the evidence script. It does not identify the entire operating system or every executable on the path. The before-and-after comparison detects persistent changes to the measured inputs. It cannot prove that nothing changed transiently during execution. A passing report still depends on the trustworthiness of the environment.

## 43.4 Try to obtain a false pass

Run the following experiment from the book root. It uses two temporary projects. One contains the original defects and the other contains the reference repair.

```powershell
& "$book\code\chapter-43\scripts\check-evidence.ps1"
```

The [test harness](../code/chapter-43/scripts/check-evidence.ps1) replaces the candidate's timer script with a file that exits successfully without running any tests. If the independent runner accidentally trusts that file, the observation can no longer be interpreted as intended. The harness expects the supplied starter to fail, the reference to pass, two distinct candidate identities and one common verification policy. It also checks the complete suite list.

A useful second experiment is to point the runner at a directory that contains only the timer. The input copy should fail before a report is published. Treat an absent report as an execution failure. A prior green report in a dashboard must never silently become the current observation when a new run produces nothing.

### Bring the evidence back into Claude Code

The project skill below is a small addition to the host used for GSD. It explains the evidence to a reviewer. The PowerShell script remains the source of the observation. This avoids editing GSD's installed verification workflow.

[SKILL.md](../code/chapter-43/workshop/SKILL.md)

```markdown
---
name: north-evidence
description: Inspect independent evidence for the North reminder phase.
disable-model-invocation: true
allowed-tools: Read
---
Read the supplied evidence JSON and the phase requirements. Identify the source
and policy fingerprints, then tabulate observed outcomes for timer, ledger and pilot.
Call out absent suites, failures and any result that belongs to a different pair.
Do not edit reports, execute candidate code, accept a milestone or infer human
approval. Explain what the operator must still demonstrate using the pending
offer and the later reoffer. If no report was supplied, say so and stop.
```

For the disposable candidate above, install only the skill in a fresh directory.

```powershell
$slot = Join-Path $candidate '.claude\skills\north-evidence'
if (Test-Path $slot) { throw 'Inspect the existing skill first' }
New-Item -ItemType Directory -Path $slot -Force | Out-Null
Copy-Item "$book\code\chapter-43\workshop\SKILL.md" $slot
Set-Location $candidate
claude
```

Invoke `/north-evidence` and identify `north-evidence.json` and `.planning/REQUIREMENTS.md`. Ask for the observation that demonstrates generation independence. The reviewer should point to the later SHOW-M after withdrawal and a new offer. If it claims that a human has accepted the screen, ask which field records that event. There is none.

The [Claude Code skill documentation](https://code.claude.com/docs/en/skills) explains explicit invocation and tool declarations. Treat the instruction to read only as part of the task description. Host permissions and the reviewer environment determine what the session can actually do.

## 43.5 Java workshop · EvidenceJoin

**Working directory** · [code/chapter-43](../code/chapter-43/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each row starts with candidate and policy identities joined by a slash. Every later token records a suite, candidate, policy and verdict. Required suites are timer, ledger and pilot. Records are trusted test fixtures. Current failure dominates success until investigated.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | b/p timer/b/p/pass ledger/b/p/pass pilot/b/p/pass | REVIEW | All current |
| C02 | b/p timer/b/p/pass ledger/b/p/pass pilot/b/q/pass | MISSING pilot | Policy changed |
| C03 | b/p timer/a/p/pass ledger/b/p/pass pilot/b/p/pass | MISSING timer | Wrong candidate |
| C04 | b/p timer/b/p/fail timer/b/p/pass | INVESTIGATE timer | Rerun cannot erase failure |
| C05 | b/p pilot/b/p/pass | MISSING ledger,timer | Only combined result |
| C06 | b/p other/b/p/pass | MISSING ledger,pilot,timer | Unrelated work |
| C07 | b/p pilot/b/q/fail timer/b/p/pass ledger/b/p/pass pilot/b/p/pass | REVIEW | Separate old incident |
| C08 | b/p pilot/b/p/fail ledger/b/p/fail | INVESTIGATE ledger,pilot | Multiple current failures |

**Claude Code review brief**

> A timer and ledger passed under policy p. The pilot passed under policy q. Explain why three green observations do not settle the candidate under p. Then reverse the pilot verdict under q and explain where that incident belongs.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-43/starter/EvidenceJoin.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected MISSING pilot, saw REVIEW
PASS C03
PASS C04
PASS C05
PASS C06
FAIL C07 expected REVIEW, saw INVESTIGATE pilot
PASS C08
Cases = 8, failures = 2
```

The starter compares only the build identifier. C02 shows a false positive. C07 shows the opposite problem, where a failure under another policy blocks a complete set of current observations. Match the pair before accumulating results. Previous incidents remain valuable in their own history. A disagreement inside the current pair must stay visible even if a later duplicate reports success.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/EvidenceJoin.java`. Keep the [case table](../code/chapter-43/specifications/cases.md) and [test reader](../code/chapter-43/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class EvidenceJoin {
    public static String run(String input) {
        var words = input.split(" ");
        var target = words[0].split("/");
        var required = Set.of("timer", "ledger", "pilot");
        var missing = new TreeSet<>(required);
        var failed = new TreeSet<String>();
        for (int i = 1; i < words.length; i++) {
            var record = words[i].split("/");
            if (!required.contains(record[0])) continue;
            if (!record[1].equals(target[0]) || !record[2].equals(target[1])) continue;
            if (record[3].equals("pass")) missing.remove(record[0]);
            else failed.add(record[0]);
        }
        if (!failed.isEmpty()) return "INVESTIGATE " + String.join(",", failed);
        if (!missing.isEmpty()) return "MISSING " + String.join(",", missing);
        return "REVIEW";
    }
}
```

## 43.6 Is an observation still valid after the expectations change?

Use a different policy identity for exactly one suite at a time. The software remains fixed. A stale pass cannot supply the missing witness. A stale failure should remain in the incident history without being presented as an observation on the current policy.

Run the [generated checks](../code/chapter-43/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for b/p1 timer/b/old/pass ledger/b/p1/pass pilot/b/p1/pass
Expected MISSING timer, saw REVIEW
Checks = 72, failures = 36
```

The reference result is `Checks = 72, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = EvidenceJoin.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var suites = List.of("timer", "ledger", "pilot");
        for (String changed : suites) {
            for (int rev = 1; rev <= 12; rev++) {
                String target = "p" + rev;
                var row = new StringJoiner(" ").add("b/" + target);
                for (String suite : suites) {
                    String policy = suite.equals(changed) ? "old" : target;
                    row.add(suite + "/b/" + policy + "/pass");
                }
                expect(row.toString(), "MISSING " + changed);
                expect(row + " " + changed + "/b/" + target + "/pass", "REVIEW");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 43.7 Decide what a reviewer can responsibly say

Here is a sample conclusion for the completed classroom candidate.

> Both selected sources were evaluated against the listed independent checks. The first pending reminder qualified at 300 seconds. A repeated scan produced no new intention. A later generation could produce a new intention. The operator's interpretation of SHOW-M remains open.

Compare that statement with “Verification complete.” The longer version tells the next reviewer which question still deserves a conversation.

**Exercise 1.** A revised policy adds a case while the candidate stays identical. Which identifier should change? The policy fingerprint changes. A new observation is required for the expanded claim. The old report still describes the older questions.

**Exercise 2.** A teammate changes only the candidate's local test script. Which fingerprint changes? Neither, because that file is outside both measured sets. If the team wants to approve the script itself, it must add a separate review of that artifact. The current conclusion is deliberately limited to the two selected application files.

**Exercise 3.** A successful rerun follows a failure with identical source and policy fingerprints. Which result wins? The Java exercise preserves the current failure. Check the runtime versions, input ordering and execution logs. Record the reason for superseding a failed observation before making a release decision. Repetition alone is not an explanation.

The independent runner gives us a useful constant for the next experiment. We can replace the installed GSD release while keeping the business behavior and its evidence fixed.

[← Chapter 42](chapter-42.md) · [Contents](contents.md) · [Chapter 44 →](chapter-44.md)
