# Chapter 45 · OpenSpec and the First Change to an Existing Capability

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IX · OpenSpec

[← Chapter 44](chapter-44.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-45/README.md) · [Chapter 46 →](chapter-46.md)

## 45.1 Two supervisors named M

Meera and Maya work at the same desk. During a demonstration an alert appears beside E44.

**SHOW-M**

“Is that mine?” Maya asks.

The programmer can answer by inspecting the underlying offer. Maya cannot. The desk has selected the correct person and still failed to tell that person what to do.

In Chapter 39 another supervisor interpreted the reminder as proof that the incoming lead had accepted responsibility. The new example gives us two independent reasons to revisit the wording. An initial can be ambiguous. A reminder can also be mistaken for a transfer.

The operations team proposes a sentence.

> Maya still owns E44. Meera has not accepted.

That sentence is the subject of our first OpenSpec change. We will describe what the current view promises, propose a replacement for one requirement, implement it in a small Java class and examine the resulting specification after archival. Keep an eye on a second rule throughout the chapter. A withdrawn or accepted offer must stay hidden.

The last rule is why we are beginning with an existing capability. Changing one sentence is straightforward. Preserving the agreements around it takes more care.

![The proposed change and the current capability remain separate until the accepted edit is incorporated.](images/chapter-45/decision.png)

*Figure 45.1 · The proposed change and the current capability remain separate until the accepted edit is incorporated.* [Mermaid source](images/chapter-45/decision.mmd)

## 45.2 Understand the two places a reader can look

Imagine that Ravi joins the team tomorrow. He wants to know what the desk currently promises. Anika wants to know whether the proposed wording has been approved. A single document with the latest suggested sentence pasted over today's behavior cannot answer both questions reliably.

OpenSpec gives the project a place for the current capability specification and a separate directory for an active change. A delta describes requirements being added, modified or removed. The word *delta* means the intended difference relative to the current specification. A small change can still contain an entire replacement requirement.

| Reader's question | Path in the workshop | What to inspect |
| :--- | :--- | :--- |
| What does the agreed view currently promise? | `openspec/specs/owner-reminder/spec.md` | Present requirements and examples |
| Why change it? | `openspec/changes/clarify-owner/proposal.md` | Problem, scope and affected capability |
| What behavior should change? | `openspec/changes/clarify-owner/specs/owner-reminder/spec.md` | Modified requirement and scenarios |
| Where will the implementation sit? | `openspec/changes/clarify-owner/design.md` | Boundary, alternatives and risks |
| What work remains? | `openspec/changes/clarify-owner/tasks.md` | Concrete tasks and status |
| What happened to the accepted change? | `openspec/changes/archive/` | Preserved change package after archival |

A current specification is the project's recorded agreement. It is possible for a deployed system to drift away from it. To answer what actually ran last night, identify the deployed build and compare it with the relevant examples. Archiving Markdown does not deploy software.

### What travels from GSD?

The earlier work gives us a pending offer, an active owner, the intended recipient and a distinction between a new reminder and a repeated scan. We carry those facts into the change. We leave the GSD phase number, plan waves and adapter markers behind. A requirement such as “a withdrawn offer is hidden” remains useful even when the team adopts another planning tool.

The Chapter 38 console observer remains an internal diagnostic. We introduce a separate authorized presentation view whose original formatter uses an initial. This is an explicit teaching assumption. The exercise does not claim that a live product was deployed or that an operator approved an earlier interface.

## 45.3 Install the pinned CLI in a local tool directory

This chapter uses [OpenSpec](https://github.com/Fission-AI/OpenSpec) 2.4.1 with its `spec-driven` schema and core workflow profile. The package declares Node 22.20.0 or later. The verification run used Node 24.24.0. Start with PowerShell 7.4, Git, npm, JDK 21 and VS Code. Claude Code is optional for the deterministic rehearsal.

The following commands use a separate local tool directory. They make the executable available to this PowerShell session and its children. The Windows npm shim has a .cmd extension. The alternate filename lets the same example locate the local executable in a Unix verification shell.

```powershell
$book = (Get-Location).Path
$lab = Join-Path $book 'code\chapter-45'
$tools = Join-Path $HOME 'north-openspec-tools'
if (Test-Path $tools) { throw 'Choose a fresh tool directory' }
New-Item -ItemType Directory -Path $tools | Out-Null
Push-Location $tools
try {
    node --version
    npm init -y
    npm install --save-exact @fission-ai/openspec@2.4.1
    if ($LASTEXITCODE -ne 0) { throw 'Installation failed' }
} finally { Pop-Location }
$bin = Join-Path $tools 'node_modules\.bin'
$env:PATH = $bin + [IO.Path]::PathSeparator + $env:PATH
$env:OPENSPEC_TELEMETRY = '0'
$exe = if ($IsWindows) { 'openspec.cmd' } else { 'openspec' }
$cli = Join-Path $bin $exe
& $cli --version
& $cli init --help
```

Check that the returned version is 2.4.1. Keep the local lockfile if you want to repeat the installation with the same resolved dependencies. The chapter uses a pinned CLI so that an upgrade becomes a conscious change to the workshop.

### Choose one route

For a guided walkthrough follow the manual path below. For a repeatable comparison run the rehearsal script later in the chapter. The two paths use different project directories. Never point the script at an existing project. It creates a fresh demonstration and archives a completed classroom change inside it.

## 45.4 Establish the current agreement

The original view has two requirements. One tells the observer how to display a pending reminder. The other suppresses reminders after an offer closes. Read both before opening the change.

[spec.md](../code/chapter-45/workshop/current/owner-reminder/spec.md)

```markdown
# Owner reminder

## Purpose

Show the authorized supervisor which open case still needs attention while a handover is pending.

## Requirements

### Requirement: Display a pending reminder

The owner view SHALL show SHOW- followed by the first letter of the current owner's display name when a pending reminder is visible.

#### Scenario: Meera is waiting for Ravi

- **WHEN** an eligible pending reminder for E41 is displayed to Meera
- **THEN** the view shows SHOW-M

### Requirement: Hide a closed offer

The owner view SHALL hide the reminder when the offer is accepted or withdrawn.

#### Scenario: Accepted offer

- **WHEN** an accepted offer is evaluated
- **THEN** the reminder is hidden

#### Scenario: Withdrawn offer

- **WHEN** a withdrawn offer is evaluated
- **THEN** the reminder is hidden
```

We deliberately use a stable heading for each requirement. The heading will connect the proposed replacement to its target. If a writer casually renames the heading while replacing the body, the update may no longer identify the original requirement correctly. Keep a rename as an explicit decision when one is needed.

Create a new project, initialize project-scoped skills, then copy in the reviewed baseline.

```powershell
$desk = Join-Path $HOME 'north-openspec-manual'
if (Test-Path $desk) { throw 'Use a fresh project' }
New-Item -ItemType Directory -Path $desk | Out-Null
Set-Location $desk
git init
& $cli init --scope project --profile core --tools claude --no-animation .
if ($LASTEXITCODE -ne 0) { throw 'OpenSpec initialization failed' }
Get-Content .\openspec\config.yaml
Get-ChildItem .\.claude\skills -Name
Copy-Item "$lab\workshop\current\owner-reminder" .\openspec\specs -Recurse
& $cli validate owner-reminder --type spec --strict --no-interactive
if ($LASTEXITCODE -ne 0) { throw 'Check the starting specification' }
$spec = './openspec/specs/owner-reminder/spec.md'
$original = (Get-FileHash $spec).Hash
```

The explicit scope matters. In the inspected installation, leaving the scope unspecified in a fresh environment selected machine-wide skill placement. The project-scoped run created local skills visible under `.claude/skills` and recorded the project choice in the configuration. Inspect the actual folders generated on your machine before starting an assistant session.

At this point the baseline is a precise description of an unsatisfactory behavior. Strict validation can succeed. It has no way to know whether Meera understands the initial. This is a good starting point for discussing what specification validation measures.

## 45.5 Open the change and inspect the dependency order

```powershell
& $cli new change clarify-owner
if ($LASTEXITCODE -ne 0) { throw 'Inspect the change name and project root' }
$change = '.\openspec\changes\clarify-owner'
$start = & $cli status --change clarify-owner --json | ConvertFrom-Json
$start.artifacts | Select-Object id,status,requires
& $cli instructions proposal --change clarify-owner
```

In this schema the proposal is the first planning artifact. The specification delta and design depend on it. The task list depends on both. This order describes the planning dependencies in the selected schema. It does not require the team to stop discussing technical feasibility while writing the proposal.

### Proposal · State the problem without changing unrelated behavior

[proposal.md](../code/chapter-45/workshop/clarify-owner/proposal.md)

```markdown
## Why

A supervisor can read SHOW-M as proof of transfer. Two supervisors can also share the same initial. The owner needs a clear answer about responsibility before leaving the desk.

## What Changes

- Replace the internal initial display with an explicit sentence in the authorized owner view.
- Keep timing, authorization, identity resolution and closed-offer behavior unchanged.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `owner-reminder`: identify the current owner, episode and intended recipient in the pending message.

## Impact

The English classroom view and its examples change. Keep the internal ledger tokens and the earlier pilot intact. No database change or external notification is part of this exercise.
```

The proposal names an existing capability under Modified Capabilities. Adding a second, nearly identical capability could leave future readers unsure which one governs the desk. We keep the original capability identity.

```powershell
Copy-Item "$lab\workshop\clarify-owner\proposal.md" $change
& $cli instructions specs --change clarify-owner
& $cli instructions design --change clarify-owner
```

### Specification · Replace the whole requirement

[spec.md](../code/chapter-45/workshop/clarify-owner/specs/owner-reminder/spec.md)

```markdown
## MODIFIED Requirements

### Requirement: Display a pending reminder

The authorized owner view SHALL show the current owner, episode and invited person for an eligible pending offer using the English wording "{owner} still owns {episode}. {target} has not accepted."

#### Scenario: Meera is waiting for Ravi

- **WHEN** an eligible pending reminder for E41 owned by Meera and offered to Ravi is displayed
- **THEN** the view shows "Meera still owns E41. Ravi has not accepted."

#### Scenario: The actors trade places

- **WHEN** an eligible pending reminder for E41 owned by Ravi and offered to Meera is displayed
- **THEN** the view shows "Ravi still owns E41. Meera has not accepted."

#### Scenario: Two names have the same initial

- **WHEN** an eligible pending reminder for E44 owned by Maya and offered to Meera is displayed
- **THEN** the view shows "Maya still owns E44. Meera has not accepted."
```

There are two different kinds of preservation here.

First, include every scenario you want to keep **inside the modified requirement**. A replacement containing only the new same-initial example could discard the ordinary Meera-and-Ravi case. The example keeps the original scenario name, updates its expected result and adds two distinguishing histories.

Second, leave unrelated requirements outside the modified block. The closed-offer rule is absent from the delta precisely because it should remain as it was. We will check the merged result explicitly. Silence about an unrelated requirement and omission of a scenario inside a replacement have different consequences.

Why insist on exact English wording? For this pilot the sentence itself is the proposed change. In a multilingual product, a stable semantic contract and locale-specific acceptance examples would be easier to maintain. The requirement here deliberately makes a copy edit observable. Revisit that decision before moving beyond the workshop.

### Design · Keep the input boundary narrow

[design.md](../code/chapter-45/workshop/clarify-owner/design.md)

```markdown
## Context

The earlier console observer shows a decision token. This view receives an authorized snapshot with an episode, owner, target and offer status.

## Goals / Non-Goals

Make outstanding responsibility explicit. Leave eligibility, transfer and scheduling unchanged.

## Decisions

Use a pure formatter after eligibility and access checks. Read names from the same snapshot as the status. For terminal states return HIDDEN to the calling view, which suppresses rendering. Reserve the English sentence for this pilot.

## Risks / Trade-offs

An old snapshot can display stale ownership. Refresh before showing a live view. Full names require an authorized audience. Equal names may require a separate approved identifier. The classroom exercise assumes distinguishable names.

## Migration Plan

Compare both renderings on the same synthetic histories. Preserve the previous formatter for a controlled rollback. A product reviewer must still check comprehension before rollout.
```

The formatter receives a snapshot that has already passed access and eligibility checks. It has no clock or roster lookup. Asking it to reselect the current duty lead could direct the reminder to somebody other than the person still responsible. There is no need for a new persistence mechanism to change this sentence.

The Java sentinel HIDDEN is a private fixture result. A real view would suppress the reminder. It should never put the word HIDDEN on a supervisor's screen as a substitute for hiding the view.

### Tasks · Preserve the difference between a plan and its execution

[tasks.md](../code/chapter-45/workshop/clarify-owner/tasks.md)

```markdown
## 1. Formatter and evidence

- [ ] 1.1 Reproduce the ambiguous initial with the baseline formatter.
- [ ] 1.2 Implement the owner sentence for pending offers.
- [ ] 1.3 Run the approved and generated cases, including terminal offers.
- [ ] 1.4 Compare the proposed scenarios with the unchanged closed-offer requirement.
```

Populate the rest of the change and inspect both status surfaces.

```powershell
Copy-Item "$lab\workshop\clarify-owner\specs" $change -Recurse
Copy-Item "$lab\workshop\clarify-owner\design.md" $change
& $cli instructions tasks --change clarify-owner
Copy-Item "$lab\workshop\clarify-owner\tasks.md" $change
& $cli validate --all --strict --no-interactive
if ($LASTEXITCODE -ne 0) { throw 'Review the proposed change' }
$status = & $cli status --change clarify-owner --json | ConvertFrom-Json
$apply = & $cli instructions apply --change clarify-owner --json | ConvertFrom-Json
$status.isPlanningComplete
$apply.state
$apply.progress
if ((Get-FileHash $spec).Hash -ne $original) { throw 'Current specification changed too soon' }
```

On the checked release, planning is complete. The apply state is ready. Exactly zero of four tasks are checked. Both the current specification and the proposed change pass strict validation. The original view would still display an initial.

Pause here. If you were building a dashboard, which field would you use to tell an operator that the new feature was available? None of them. The CLI describes a planning state and a task register. Availability requires separate deployment evidence.

## 45.6 Use Claude Code without duplicating the manual change

For a separate assisted exercise, create another clean project with the same current specification and the starter class. Launch Claude Code from the shell that can find the local CLI. Check the installed skills. In the inspected core profile, `/openspec-propose` is the proposal entry point.

> Propose a change named clarify-owner to the existing owner-reminder capability. A pending message must identify the owner, case and invited person. Use Maya and Meera to expose ambiguous initials. Preserve closed-offer suppression. Keep the timer, ledger and transfer operations outside scope. Stop after the planning artifacts so I can review the delta.

Compare its proposal with the four supplied artifacts. If you have already created the change manually, inspect the existing change instead of proposing another one. The generated project includes the `openspec-apply-change` and `openspec-archive-change` skills. Before using the apply skill, identify the exact working source and test files in that project. Do not assume it can reach the book's separate reference checkout.

Ask the assistant to identify the unchanged requirement before implementation. If it cannot find one, review the baseline again. The result of a session depends on the model, installed skills and inputs. The local CLI transcript in this chapter is separate from any live conversation.

## 45.7 Java workshop · OwnerMessage

**Working directory** · [code/chapter-45](../code/chapter-45/README.md) · JDK 21 and PowerShell 7

### Make a prediction

An observation contains episode/current-owner/invited-person/status. Episode IDs and names are trusted, nonempty tokens. Status is pending, accepted or withdrawn. Messages are for the already authorized owner view. Only a pending offer produces a reminder.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | E41/Meera/Ravi/pending | Meera still owns E41. Ravi has not accepted. | Explicit responsibility |
| C02 | E41/Ravi/Meera/pending | Ravi still owns E41. Meera has not accepted. | Reversed actors |
| C03 | E41/Ravi/Ravi/accepted | HIDDEN | Transfer completed |
| C04 | E41/Meera/Ravi/withdrawn | HIDDEN | Offer withdrawn |
| C05 | E42/Meera/Anika/pending | Meera still owns E42. Anika has not accepted. | Different case |
| C06 | E43/Anika/Ravi/pending | Anika still owns E43. Ravi has not accepted. | Another owner |
| C07 | E44/Maya/Meera/pending | Maya still owns E44. Meera has not accepted. | Same initial |
| C08 | E45/Ravi/Anika/withdrawn | HIDDEN | No stale message |

**Claude Code review brief**

> Predict the exact output for C02 and C07. Explain why comparing initials cannot identify the responsible person. Locate the condition that must remain in front of formatting. Do not change the actor order or the closed-offer rule.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-45/starter/OwnerMessage.java) with the observed history. Look for completed checks and exit 1.

```text
FAIL C01 expected Meera still owns E41. Ravi has not accepted., saw SHOW-M
FAIL C02 expected Ravi still owns E41. Meera has not accepted., saw SHOW-R
PASS C03
PASS C04
FAIL C05 expected Meera still owns E42. Anika has not accepted., saw SHOW-M
FAIL C06 expected Anika still owns E43. Ravi has not accepted., saw SHOW-A
FAIL C07 expected Maya still owns E44. Meera has not accepted., saw SHOW-M
PASS C08
Cases = 8, failures = 5
```

The old formatter returns the initial of the owner. It passes the terminal cases because it already hides closed offers. Replace the pending branch only. The first person is the incumbent and the second is the invited person. A reversed sentence can look grammatical and still assign responsibility incorrectly.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/OwnerMessage.java`. Keep the [case table](../code/chapter-45/specifications/cases.md) and [test reader](../code/chapter-45/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class OwnerMessage {
    public static String run(String input) {
        var fields = input.split("/");
        String episode = fields[0];
        String owner = fields[1];
        String target = fields[2];
        if (!fields[3].equals("pending")) return "HIDDEN";
        return owner + " still owns " + episode + ". " + target + " has not accepted.";
    }
}
```

## 45.8 Would the message survive a change of people?

Generate the Cartesian product of four distinct names, remove self-offers, and vary the episode. Two of the people have the same first letter. A test limited to initials cannot distinguish them. Include a terminal observation for every pairing so a broad change to display behavior cannot accidentally resurrect a withdrawn offer.

Run the [generated checks](../code/chapter-45/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for E1/Meera/Maya/pending
Expected Meera still owns E1. Maya has not accepted., saw SHOW-M
Checks = 180, failures = 60
```

The reference result is `Checks = 180, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = OwnerMessage.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var people = List.of("Meera", "Maya", "Ravi", "Anika");
        for (String owner : people) for (String target : people) {
            if (owner.equals(target)) continue;
            for (int i = 1; i <= 5; i++) {
                String key = "E" + i + "/" + owner + "/" + target + "/";
                expect(key + "pending", "%s still owns E%d. %s has not accepted."
                        .formatted(owner, i, target));
                expect(key + "withdrawn", "HIDDEN");
                expect(key + "accepted", "HIDDEN");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 45.9 Complete the change and inspect the resulting specification

Return to the manual project after running the chapter's working variant. Retain the actual repaired class and evidence for review. Confirm the pending text, reversed actors, same initial and closed offers. Compare the unchanged requirement in the current document with the expected [merged capability](../code/chapter-45/expected-output/merged.md).

```powershell
Set-Location $desk
Copy-Item "$lab\work\OwnerMessage.java" .
& $cli instructions apply --change clarify-owner
Get-Content "$change\tasks.md"
```

Use the editor to mark a task complete only after performing it. Leave a task unchecked if its evidence is missing. For the supplied successful exercise all four lines eventually start with `- [x]`. Inspect the result before archiving.

```powershell
$done = & $cli instructions apply --change clarify-owner --json | ConvertFrom-Json
if ($done.state -ne 'all_done' -or $done.progress.complete -ne 4) { throw 'Tasks remain open' }
& $cli validate clarify-owner --type change --strict --no-interactive
if ($LASTEXITCODE -ne 0) { throw 'Change validation failed' }
& $cli archive --help
```

In 2.4.1 the archive help recommends the archive skill when working with an agent and describes deterministic CLI merging as being in maintenance mode. For this version-pinned local exercise we use the supported CLI path so the merge can be repeated and compared. Inspect the proposal and selected project before running it. The command updates the current specification and moves the active change to the local archive.

```powershell
$archived = & $cli archive clarify-owner --yes --json | ConvertFrom-Json
if ($LASTEXITCODE -ne 0) { throw 'Archive failed' }
$archived.archive.totals
$archived.archive.path
& $cli validate --specs --strict --no-interactive
if ($LASTEXITCODE -ne 0) { throw 'Merged specification failed validation' }
git diff --no-index --ignore-space-at-eol -- "$lab/expected-output/merged.md" $spec
if ($LASTEXITCODE -ne 0) { throw 'Inspect the merged agreement' }
```

The expected totals are one modified requirement, zero additions, zero removals and zero renames. Open both the archived change and the resulting capability. The new requirement should contain all three pending scenarios. The unchanged requirement should still contain both terminal scenarios. Read the text. A count of two requirements could conceal a wrong replacement.

### Repeat the whole experiment without a model

The [complete rehearsal script](../code/chapter-45/scripts/rehearse.ps1) initializes a fresh project, validates both states, reproduces the original five discrepancies and checks the completed Java class against the table and generated cases. It compares the old terminal requirement and the proposed text with the expected merged document before recording the four classroom tasks. It archives only in the newly created directory and leaves the result available to inspect.

```powershell
$trial = Join-Path $HOME 'north-openspec-rehearsal'
pwsh -NoProfile -File "$lab\scripts\rehearse.ps1" -Cli $cli -Destination $trial
if ($LASTEXITCODE -ne 0) { throw 'Review the first failed observation' }
```

[rehearsal.txt](../code/chapter-45/expected-output/rehearsal.txt)

```text
PASS current specification and project skill
PASS planning complete with 0 of 4 tasks checked
PASS starter discrepancies and 188 reference checks
PASS four classroom tasks recorded
PASS archived delta and unchanged terminal behavior
```

The CLI may also print progress messages. The saved observations are the assertions made by the rehearsal. Automatic task marking is restricted to that controlled fixture. Do not point a bulk task update at a real team change.

## 45.10 Review the change like an incoming maintainer

**Exercise 1.** What happens if the delta contains only the same-initial scenario? The modified requirement is a replacement. The team risks losing ordinary and reversed-role examples. Compare the merged scenarios with the intended set before accepting the edit.

**Exercise 2.** Maya and Meera have different names. What if two supervisors have exactly the same full name? This pilot has reached its stated limit. Ask operations which distinguishing attribute an authorized supervisor may see. Decide whether an approved staff label or role is needed. Avoid introducing personal information without a clear audience and purpose.

**Exercise 3.** Does the new sentence solve the misunderstanding from Chapter 39? The Java tests establish the wording. They cannot determine how a supervisor understands it. Give a fresh observer the sentence and ask who remains responsible, what the invited person has done and whether the outgoing lead may leave. Record the answer before explaining the design.

**Exercise 4.** Can a team reverse the production change by moving the archived folder back? That would leave the updated current specification and any deployed software untouched. Preserve history. Propose a reviewed corrective change and coordinate any operational rollback separately.

The team can now answer Maya's original question with a sentence, a requirement, a reproducible example and a record of the change. The next OpenSpec problem is what happens when a second team proposes a different change to the same capability before the first one has been accepted.

[← Chapter 44](chapter-44.md) · [Contents](contents.md) · [Chapter 46 →](chapter-46.md)
