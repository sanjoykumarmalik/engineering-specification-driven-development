# Chapter 58 · Extending Spec Kit with a Project Template Override

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XI · GitHub Spec Kit and Comparative Framework Engineering

[← Chapter 57](chapter-57.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-58/README.md) · [Chapter 59 →](chapter-59.md)

## 58.1 Fix the question at its source

Three teams have submitted features with a section titled “Edge cases.” All three list empty fields. None describes what a supervisor must be prevented from seeing.

Maya could add another review meeting. Instead she asks for one small change to the starting document. Whenever an author proposes a display or a write, the document should ask what must remain unobservable and how the team will check it.

This chapter implements that change as a project template override. We will verify the resolved template, inspect an actual generated feature, exercise a failing prerequisite and remove the override without rewriting saved work.

![Check the consumer as well as the resolver, then verify what survives removal.](images/chapter-58/decision.png)

*Figure 58.1 · Check the consumer as well as the resolver, then verify what survives removal.* [Mermaid source](images/chapter-58/decision.mmd)

## 58.2 Choose the extension point

The constitution owns the rule. The template asks the author to supply evidence. The runner decides whether particular observations match. Putting a question into a template is an inexpensive intervention when authors are willing to answer but keep overlooking the issue.

In the pinned PowerShell implementation, a project override lives at `.specify/templates/overrides/spec-template.md`. The local override replaces the selected template. A file containing only the new paragraph would discard the rest of the feature structure. Read the resolved starting content, retain it and append the North section.

[section.md](../code/chapter-58/workshop/section.md)

```markdown
## North refusal review

For each display or write story, identify the actor, scope, precondition, forbidden effect, observing test and decision owner. For a write, link the recovery rehearsal. For docs, justify classification.

Include one pair differing in a single fact and name the expected decision for each. Record any observation the test cannot make.
```

Here is the answer added to the actual worked feature.

[answer.md](../code/chapter-58/workshop/answer.md)

```markdown
## North refusal review

The North desk lead compares C01 and C04. An authorized supervisor at N sees N/E41@4 for an N label. Change only the label site to S and expect REJECT with no reference. The Chapter 48 table observes the return value. It cannot detect a stale reference left in the browser. Require a separate screen test before release.
```

The last sentence matters. A Java function can withhold a token while a browser continues showing the previous one. Naming the unobserved effect tells the reviewer which additional test would justify release.

## 58.3 Exercise a complete round trip

Use the Chapter 56 environment with `specify` 1.5.1 on PATH. Start outside any other Spec Kit project and clear feature-selection overrides inherited from earlier experiments in a fresh terminal. From the extracted book root, run the following. The script creates a new directory and leaves it for inspection.

```powershell
$round = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
& pwsh -NoProfile -File .\code\chapter-58\scripts\rehearse.ps1 -Destination $round
if ($LASTEXITCODE) { throw 'Inspect retained trial' }
Get-Content "$round/desk/specs/001-owner-scope/spec.md"
Get-Content "$round/saved-template.md" -Tail 8
```

Read the program before using it in a workshop. The helper wrapper starts a separate PowerShell process, checks its exit status and reads JSON from standard output. The feature identity is explicitly supplied for subsequent calls. The completed example files stand in for editorial decisions a human and Claude Code could make together.

[rehearse.ps1](../code/chapter-58/scripts/rehearse.ps1)

```powershell
param([Parameter(Mandatory)][string]$Destination)
$ErrorActionPreference = 'Stop'
$code = (Resolve-Path "$PSScriptRoot/../..").Path
if (Test-Path $Destination) {throw 'Use a new directory'}
$project = (New-Item -Type Directory $Destination).FullName
$previous = $env:SPECIFY_FEATURE
Push-Location $project
try {
    $env:SPECIFY_FEATURE = $null
    & specify init desk --integration claude --script ps --ignore-agent-tools --non-interactive
    if ($LASTEXITCODE -ne 0) {throw 'Initialization'}
    Set-Location desk
    if (!(Test-Path .claude/skills/speckit-specify/SKILL.md)) {throw 'Claude integration missing'}
    Copy-Item "$code/chapter-56/workshop/constitution.md" .specify/memory/constitution.md -Force
    $bin = '.specify/scripts/powershell'
    function Invoke-Helper {
        $tail = @($args | Select-Object -Skip 1)
        $output = & pwsh -NoProfile -File "$bin/$($args[0]).ps1" @tail
        if ($LASTEXITCODE -ne 0) {throw "Helper $args"}
        return $output | ConvertFrom-Json
    }
    $base = (Invoke-Helper resolve-template spec-template -Json).TEMPLATE_CONTENT
    if (!$base) {throw 'Empty core'}
    $dir = '.specify/templates/overrides'
    New-Item -Type Directory $dir | Out-Null
    $file = "$dir/spec-template.md"
    $section = Get-Content "$code/chapter-58/workshop/section.md" -Raw
    Set-Content $file "$base`n`n$section"
    $custom = (Invoke-Helper resolve-template spec-template -Json).TEMPLATE_CONTENT
    if (!$custom.Contains('## North refusal review')) {throw 'Override ineffective'}
    Invoke-Helper create-new-feature -Json -Number 1 -ShortName owner-scope 'Protect owner reminders' | Out-Null
    $env:SPECIFY_FEATURE = '001-owner-scope'
    $feature = "specs/$env:SPECIFY_FEATURE"
    if (!(Get-Content "$feature/spec.md" -Raw).Contains('## North refusal review')) {throw 'Consumer ignored override'}
    $source = "$code/chapter-57/workshop"
    Copy-Item "$source/spec.md" $feature -Force
    Add-Content "$feature/spec.md" (Get-Content "$code/chapter-58/workshop/answer.md" -Raw)
    Invoke-Helper setup-plan -Json | Out-Null
    Copy-Item "$source/plan.md" $feature -Force
    $tasks = Invoke-Helper setup-tasks -Json
    if (!$tasks.TASKS_TEMPLATE_CONTENT -or (Test-Path "$feature/tasks.md")) {throw 'Unexpected task setup'}
    $missing = & pwsh -NoProfile -File "$bin/check-prerequisites.ps1" -Json -RequireSpec -RequireTasks -IncludeTasks 2>&1
    if ($LASTEXITCODE -eq 0 -or "$missing" -notmatch 'tasks.md') {throw 'Missing-task control'}
    Copy-Item "$source/tasks.md" $feature
    Invoke-Helper check-prerequisites -Json -RequireSpec -RequireTasks -IncludeTasks | Out-Null
    $hash = (Get-FileHash "$feature/spec.md").Hash
    Move-Item $file ../saved-template.md
    $after = (Invoke-Helper resolve-template spec-template -Json).TEMPLATE_CONTENT
    if ($after -cne $base -or (Get-FileHash "$feature/spec.md").Hash -ne $hash) {throw 'Recovery'}
    Write-Output 'PASS override, feature creation, missing tasks, completed prerequisites and restoration'
} finally {
    Pop-Location
    $env:SPECIFY_FEATURE = $previous
}
```

### What the assertions establish

The first resolution captures the installed baseline. The second confirms the new heading appears in resolved material. The feature creator then has to put the same heading into a newly created specification. Check this **before** copying any worked answer. Otherwise the supplied answer itself could make a broken template test pass.

The next negative control calls the prerequisite helper while tasks.md is absent. A valid failure must mention the missing file. A generic nonzero status could mean the wrong repository or a missing helper. Once the supplied tasks arrive, the same check must succeed. This establishes the file prerequisite. It cannot decide whether T004 actually depends on both reviews.

Finally the script moves the override outside the project, resolves the starting template again and compares the feature’s fingerprint. Future work should see the original template. The already authored feature should still contain its reviewed answer. If the team wants old work updated, that is a separate migration with its own review.

## 58.4 Understand the cost of replacement

Suppose a future core release adds a mandatory section about data retention. The project’s earlier copy still wins. New features can continue to look familiar while missing the upstream improvement. Retain three files during upgrade review. Keep the original resolved base, the North override and the newly resolved upstream base without the override. Compare old to local to find the intentional addition, then old to new to find incoming changes. Apply the North addition to the new base and repeat the consumer test.

The Java model below considers a project override, a single optional preset and core. The installed resolver has additional logic for the registry and template composition. The model deliberately adds a North quality rule. If the highest selected file lacks a reviewed section, report that file for repair. Silently choosing an older lower layer makes a broken customization difficult to detect. The live rehearsal uses project and core only.

## 58.5 Java workshop · TemplateChoice

**Working directory** · [code/chapter-58](../code/chapter-58/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Three tokens name the project override, a single optional preset and the core template. Dash means absent. A present template lacking a reviewed section is marked bad. This local policy checks the selected source.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | north kit standard | PROJECT north | Local wins |
| C02 | - kit standard | PRESET kit | Preset restored |
| C03 | - - standard | CORE standard | Factory default |
| C04 | bad kit standard | REPAIR PROJECT | Broken local |
| C05 | - bad standard | REPAIR PRESET | Invalid preset |
| C06 | north bad standard | PROJECT north | Shadowed defect |
| C07 | - - bad | REPAIR CORE | Bad fallback |
| C08 | - - - | MISSING | No source |

**Claude Code review brief**

> Show how an invalid local template could be concealed by a healthy lower layer. Distinguish a missing file from a present file requiring repair. Keep the policy model separate from claims about the installed resolver.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-58/starter/TemplateChoice.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected REPAIR PROJECT, saw PRESET kit
FAIL C05 expected REPAIR PRESET, saw CORE standard
PASS C06
FAIL C07 expected REPAIR CORE, saw MISSING
PASS C08
Cases = 8, failures = 3
```

The starter skips a bad selected layer exactly as it skips an absent one. Report the selected source as the repair target. A hidden invalid preset becomes relevant again as soon as the project override is removed.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/TemplateChoice.java`. Keep the [case table](../code/chapter-58/specifications/cases.md) and [test reader](../code/chapter-58/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class TemplateChoice {
    public static String run(String input) {
        var p = input.split(" ");
        var names = List.of("PROJECT","PRESET","CORE");
        for (int i=0;i<3;i++) {
            if (p[i].equals("-")) continue;
            if (p[i].equals("bad")) return "REPAIR " + names.get(i);
            return names.get(i)+" "+p[i];
        }
        return "MISSING";
    }
}
```

## 58.6 Can a lower layer disguise a broken override?

Change every lower layer while keeping the local section invalid. The repair destination stays the same. Then remove the override and see which underlying problems become visible.

Run the [generated checks](../code/chapter-58/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for bad kit standard
Expected REPAIR PROJECT, saw PRESET kit
Checks = 18, failures = 9
```

The reference result is `Checks = 18, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = TemplateChoice.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (var p : List.of("kit","bad","-")) for (var c : List.of("standard","bad","-")) {
            expect("bad "+p+" "+c,"REPAIR PROJECT");
            expect("north "+p+" "+c,"PROJECT north");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 58.7 Maintenance exercise

A newly generated feature has the North heading twice. Check whether the starting template already contained the section before appending it. Check the assistant’s authored output separately. A migration script should count exact headings and stop when there are multiple matches. If exactly one exists, compare its text before deciding whether to leave it alone.

Now suppose the platform team wants the same question in fifteen repositories. A reviewed shared preset may reduce repeated maintenance. Pilot it in a project with an existing override as well as a clean project. Verify which source wins, give project owners a way to opt out and assign someone to monitor upstream changes. The number of repositories alone cannot tell you whether all fifteen teams need identical wording.

North has now changed both a workflow graph and an authoring template. Chapter 59 compares those interventions with the earlier BMAD and GSD work using the same observable desk decisions.

[← Chapter 57](chapter-57.md) · [Contents](contents.md) · [Chapter 59 →](chapter-59.md)
