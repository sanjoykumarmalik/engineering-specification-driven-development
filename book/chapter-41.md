# Chapter 41 · Designing GSD Project Profiles and Reversible Overrides

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VIII · Customizing and Extending GSD Core

[← Chapter 40](chapter-40.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-41/README.md) · [Chapter 42 →](chapter-42.md)

## 41.1 The exception that became a default

Ravi has twenty minutes before a design review. He wants to see the plan GSD would produce without the extra verification note from Chapter 40. He opens the project configuration, turns refinement off and reruns planning. The comparison answers his question. He closes the laptop.

On Monday, Anika generates a different plan in the same checkout. The note is gone. She checks the extension, confirms that it is executable and runs it manually. It works. She reinstalls GSD. The note is still gone.

Ravi changed a project decision to answer a question about one run.

This chapter starts where many guides to customization end. We already know how to make an extension run. Now we need to predict when it will run, explain why it did not run and restore the team's decision without losing someone else's work. You will try a one-run exception, change typed settings through the installed helper, and build a small decision model that tests every combination in the teaching contract.

The term *profile* here means a reviewed combination of project settings for a particular purpose. It is North's convention. It is separate from the installer's command selection and GSD's model selection features.

![The run context determines whether the configured adapter is relevant.](images/chapter-41/decision.png)

*Figure 41.1 · The run context determines whether the configured adapter is relevant.* [Mermaid source](images/chapter-41/decision.mmd)

## 41.2 Separate three questions that sound identical

Ask a developer whether refinement is enabled. A good answer may start with a request to see the actual command.

| Question | Evidence | What can still go wrong |
| :--- | :--- | :--- |
| What is the team default? | The effective project configuration | A run can explicitly skip it. |
| What did this invocation request? | Phase number, arguments and workflow version | A gap plan follows a different path. |
| What actually happened? | Process result, plan diff and checker output | A failed refinement may restore the original plan. |

These are different observations. The first two let us predict behavior. The third lets us verify it. A configuration audit that never looks at the resulting plan can miss a broken executable. A reviewer who looks only at the file may mistake a note left by yesterday's run for evidence that today's adapter executed.

Take the example further. The adapter is idempotent. Yesterday's note is already present. A successful invocation prints UNCHANGED. A skipped invocation leaves the very same bytes. What evidence would let an investigator distinguish the two? At minimum, the selected phase, effective setting, invocation decision, script identity, process result and the observed plan before and after the attempt. A file comparison by itself cannot do it.

### Recreate the reference environment

The workshop uses the project-local [GSD Core](https://github.com/open-gsd/gsd-core) layout from Chapter 34. The inspected release is 1.25.0. Start with PowerShell 7.4, Git, Node and JDK 21. Git Bash is needed for the complete Chapter 40 adapter rehearsal. Open the extracted repository root in VS Code. Use a fresh local directory for this part.

```powershell
$book = (Get-Location).Path
$north = Join-Path $HOME 'north-profile-lab'
& "$book\code\chapter-34\scripts\prepare.ps1" -Destination $north
Set-Location $north
git init
npx @opengsd/gsd-core@1.25.0 --claude --local
if ($LASTEXITCODE -ne 0) { throw 'Inspect the installer output' }
$tool = './.claude/gsd-core/bin/gsd-tools.cjs'
Get-Content .\.claude\gsd-core\VERSION
Get-Content .\.planning\config.json
```

If you already have an isolated `north-reference` checkout from Chapter 34, you can use it for read-only inspection. The new directory avoids mixing a personal experiment with prior changes. The helper scripts for this part take the installed project as an argument and perform their write experiments in temporary folders.

## 41.3 Read the contract from the installation

In the project, open the command and workflow together. They serve different purposes. The command tells the assistant how to enter the workflow. The workflow describes the decision to refine plans. The detailed instructions explain what happens when the script fails.

```powershell
Get-Content .\.claude\commands\gsd-plan-phase.md -TotalCount 8
Select-String -Path .\.claude\gsd-core\workflows\plan-phase.md -Pattern 'skip-bounce'
$detail = '.\.claude\gsd-core\workflows\plan-phase\detail\elaboration.md'
Select-String -Path $detail -Pattern 'plan_bounce|pre-bounce'
node $tool config-get workflow.plan_bounce --raw
node $tool config-get workflow.plan_bounce_script --raw
node $tool config-get workflow.plan_bounce_passes --raw
```

For the prepared example the three values are true, `./north-review.sh` and 2. These values describe the book's [sample configuration](../code/chapter-40/workshop/config.json). A freshly initialized GSD project may have a different configuration. In particular, the shipped template in our installation leaves refinement off and the path unset.

The installed workflow excludes gap planning and honors an explicit skip. On an ordinary planning run the project setting or an explicit request can activate refinement. If the setting is active and the path is missing, the workflow describes a warning and a skip. The North preflight model uses CHECK_SCRIPT for either an absent path or a script we already know is broken. That label tells the team's developer to investigate. It is not an output string from GSD.

### Choose the scope of a change

Suppose the team is investigating why the reminder threshold was omitted. Choose the smallest change that answers the question.

| Intent | Appropriate operation in the checked release | Evidence to retain |
| :--- | :--- | :--- |
| Try a normal plan once without the adapter | `/gsd-plan-phase 1 --skip-bounce` | Requested flag and resulting plan |
| Evaluate the adapter once with a configured path | `/gsd-plan-phase 1 --bounce` | Script result and changed section |
| Plan fixes for documented verification gaps | `/gsd-plan-phase 1 --gaps` | Referenced gaps and resulting repair plan |
| Adopt refinement for eligible team runs | Review the project configuration | Typed values, migration note and rollback result |

The slash commands belong inside Claude Code. The installer and helper commands belong in PowerShell. Use the live project from Chapter 34 for interactive planning, replacing phase 1 with the actual phase. Plan generation can write files and create local commits. Use equivalent baseline copies when comparing two invocations. Generating a second plan on top of the first introduces another variable.

A useful experiment changes only the activation decision. Start from the same accepted context. Record both plan inputs and outputs. If a model generates different prose in the two sessions, you cannot attribute every difference to the adapter. For a controlled test, save one generated plan and run the deterministic Chapter 40 transformation on a separate copy. That isolates the text change.

## 41.4 Exercise the configuration round trip

North's first rehearsal should answer a more modest question. Can the installed helper change a setting, preserve its type and restore exactly the starting configuration? The following runnable script obtains the helper from the specified installation. It takes the book's clean fixture into a temporary Git repository. It never writes the installed project's settings.

```powershell
& "$book\code\chapter-41\scripts\profile.ps1" -Project $north
```

[contract.txt](../code/chapter-41/expected-output/contract.txt)

```text
PASS default enabled
PASS refinement disabled
PASS one pass and Boolean activation
PASS unrelated decisions preserved
PASS initial configuration restored
```

Read the implementation. Pay attention to the two cleanup paths. The inner one restores the input file even if an assertion fails. The outer one leaves the temporary directory and removes it. In a shared working copy, restoring a whole file could erase a colleague's edit. Here the whole file belongs exclusively to the test.

[profile.ps1](../code/chapter-41/scripts/profile.ps1)

```powershell
param([Parameter(Mandatory=$true)][string]$Project)
$ErrorActionPreference = 'Stop'
$tool = (Resolve-Path "$Project/.claude/gsd-core/bin/gsd-tools.cjs").Path
$source = (Resolve-Path "$PSScriptRoot/../../chapter-40/workshop/config.json").Path
$temp = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
function Read-Setting([string]$Key) {
    $value = & node $tool config-get $Key --raw
    if ($LASTEXITCODE -ne 0) { throw "Read failed for $Key" }
    return ($value -join ' ').Trim()
}
function Set-Setting([string]$Key, [string]$Value) {
    & node $tool config-set $Key $Value | Out-Null
    if ($LASTEXITCODE -ne 0 -or (Read-Setting $Key) -cne $Value) {
        throw "Round trip failed for $Key"
    }
}
New-Item -ItemType Directory -Path "$temp/.planning" -Force | Out-Null
Push-Location $temp
try {
    & git init -q
    if ($LASTEXITCODE -ne 0) { throw 'Git initialization failed' }
    $file = '.planning/config.json'
    Copy-Item $source $file
    $before = (Get-FileHash $file).Hash
    try {
        if ((Read-Setting 'workflow.plan_bounce') -cne 'true') { throw 'Wrong baseline' }
        Write-Output 'PASS default enabled'
        Set-Setting 'workflow.plan_bounce' 'false'
        Write-Output 'PASS refinement disabled'
        Set-Setting 'workflow.plan_bounce_passes' '1'
        Set-Setting 'workflow.plan_bounce' 'true'
        $w = (Get-Content $file -Raw | ConvertFrom-Json).workflow
        if ($w.plan_bounce -isnot [bool] -or $w.plan_bounce_passes -is [string] -or
            $w.plan_bounce_passes -ne 1) { throw 'Incorrect JSON types' }
        Write-Output 'PASS one pass and Boolean activation'
        foreach ($key in 'plan_check','verifier') {
            if ((Read-Setting "workflow.$key") -cne 'true') { throw "Lost $key" }
        }
        if ((Read-Setting 'workflow.auto_advance') -cne 'false') { throw 'Unexpected advance' }
        Write-Output 'PASS unrelated decisions preserved'
    } finally {
        Copy-Item $source $file -Force
    }
    if ((Get-FileHash $file).Hash -ne $before) { throw 'Different configuration bytes' }
    if ((Read-Setting 'workflow.plan_bounce_passes') -cne '2') { throw 'Wrong pass count' }
    Write-Output 'PASS initial configuration restored'
} finally {
    Pop-Location
    Remove-Item -LiteralPath $temp -Recurse -Force
}
```

### Why the raw value can mislead

A JSON Boolean and a string containing the letters t-r-u-e can look identical after formatting. A program testing the truthiness of a nonempty string might even treat the text “false” as enabled. The rehearsal inspects parsed JSON after using the helper. It verifies the Boolean and checks that the pass count is the requested numeric value rather than a quoted string.

This is also why a reviewer should ask how a setting was changed. A script that performs broad search and replace can change a second occurrence of the same text under a different key. The exact field path gives the change a predictable scope. Checking nearby controls gives the team a way to notice unintended side effects.

### A diagnostic conversation in Claude Code

Open the disposable project. Ask for a read-only diagnosis before allowing edits.

> Explain whether the North refinement would be attempted for an ordinary plan, a plan with an explicit skip, and a gap-closure plan. Name the installed command, the effective configuration and the workflow passage you used. Separate a missing path from a rejected plan. Do not regenerate any plans.

Compare the answer with the observed helper values. A response that names the default but omits gap planning is incomplete. A response that predicts an invocation because the script exists on disk has skipped the selection step.

## 41.5 Java workshop · Selection

**Working directory** · [code/chapter-41](../code/chapter-41/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Input is project-default/request/plan-kind/script-status. Defaults are on or off. Request is inherit, enable or skip. Plan kind is normal or gaps. Script status is ready, absent or broken. CHECK_SCRIPT is a North preflight decision, independent of the GSD planner.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | off/inherit/normal/absent | OFF | No request |
| C02 | on/inherit/normal/ready | REFINE | Team default |
| C03 | off/enable/normal/ready | REFINE | One run |
| C04 | on/skip/normal/ready | SKIP | Explicit exception |
| C05 | on/enable/gaps/ready | GAP_FLOW | Gap work excluded |
| C06 | on/inherit/normal/absent | CHECK_SCRIPT | Missing path |
| C07 | off/enable/normal/broken | CHECK_SCRIPT | Broken executable |
| C08 | off/skip/normal/absent | SKIP | No path needed |

**Claude Code review brief**

> Reconstruct C04 from a developer's point of view. Identify the project decision, the one-run request and the first condition that should settle the result. Then predict what the following ordinary invocation should do without changing the file.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-41/starter/Selection.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected SKIP, saw REFINE
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

The starter honors an explicit skip only when the project default is already off. That makes the flag least useful when it is most needed. Apply the skip before consulting the normal activation condition. Keep gap work first so the diagnostic records the reason that path was excluded. The model admits one request token at a time. It deliberately avoids a new rule for combinations outside that vocabulary.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Selection.java`. Keep the [case table](../code/chapter-41/specifications/cases.md) and [test reader](../code/chapter-41/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Selection {
    public static String run(String input) {
        var p = input.split("/");
        if (p[2].equals("gaps")) return "GAP_FLOW";
        if (p[1].equals("skip")) return "SKIP";
        boolean active = p[0].equals("on") || p[1].equals("enable");
        if (!active) return "OFF";
        return p[3].equals("ready") ? "REFINE" : "CHECK_SCRIPT";
    }
}
```

## 41.6 Can the project default overrule a deliberate exception?

The grid below enumerates the three script conditions and both project defaults. It checks obligations in groups instead of deriving every expectation from another copy of the production conditional. First hold eligibility fixed and vary the path. Next hold the path fixed and vary the request. Gap work has its own result even when a skip was also requested. That label explains our diagnostic precedence.

Run the [generated checks](../code/chapter-41/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for on/skip/normal/ready
Expected SKIP, saw REFINE
Checks = 36, failures = 3
```

The reference result is `Checks = 36, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Selection.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String path : List.of("ready", "absent", "broken")) {
            for (String setting : List.of("on", "off")) {
                String base = setting + "/";
                for (String mode : List.of("inherit", "enable", "skip")) {
                    expect(base + mode + "/gaps/" + path, "GAP_FLOW");
                }
                expect(base + "skip/normal/" + path, "SKIP");
                expect(base + "enable/normal/" + path,
                       path.equals("ready") ? "REFINE" : "CHECK_SCRIPT");
            }
            expect("off/inherit/normal/" + path, "OFF");
            expect("on/inherit/normal/" + path,
                   path.equals("ready") ? "REFINE" : "CHECK_SCRIPT");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 41.7 Run a support investigation from the symptom backward

Anika reports that the verification note is missing. Ask her for the plan's exact identity and the requirement list. The second reference plan is supposed to be untouched. A note missing from that plan is the correct behavior.

If the plan owns REM-01, inspect the run arguments. If the invocation was eligible, inspect script availability in the shell that ran the workflow. A positive PowerShell file check cannot establish that a Bash wrapper has suitable line endings and can invoke Node. Next inspect the result and any restoration messages. A successful transformation may have been discarded after a later checker found a different problem.

Only after those steps should you consider changing the default. A setting is a poor repair for a plan with an unsupported header.

**Exercise 1.** The team wants a permanent exception for one class of requirement. Would you tell every developer to remember a flag? A stable requirement-level condition belongs in the reviewed adapter contract or in a documented routing policy. Give the exception an explicit negative control. A flag remains useful for short investigations.

**Exercise 2.** Yesterday's plan has the marker. Today's invocation used a skip. Is it safe to remove the marker automatically? A skip says to omit the transformation on this run. It makes no claim about earlier reviewed text. A deletion is a separate migration with its own evidence.

**Exercise 3.** Which check would reveal a new default in a future GSD version? The supplied rehearsal begins with North's explicit configuration. It cannot see a change to a default it always overrides. Inspect a second project created without the North configuration and record the shipped template separately.

Ravi can now explain whether the reminder note was requested and applied. The note still cannot inspect the code a developer eventually writes. In Chapter 42 we give a separate program one very specific question about that code.

[← Chapter 40](chapter-40.md) · [Contents](contents.md) · [Chapter 42 →](chapter-42.md)
