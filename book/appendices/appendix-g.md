# Appendix G · GitHub Spec Kit reference and template recovery

[Book contents](../contents.md) · [Previous appendix](appendix-f.md) · [Next appendix](appendix-h.md)

A release engineer reports that the refusal question is missing. The platform team checks the new core template and finds it exactly where it belongs. The project has a local override. The saved feature was created last week. Either fact could explain the discrepancy. Work through the consumer path before reinstalling anything.

For a greenfield Java application start with [Chapter 101](../chapter-101.md). Follow the [first specification](../chapter-102.md) and [implementation](../chapter-103.md), then practice [task template override and recovery](../chapter-104.md).

## G.1 Identify the baseline

The workshop targets [GitHub Spec Kit](https://github.com/github/spec-kit) tag `v1.5.1`, Python 3.12 and the Claude integration with PowerShell helpers. The executable is `specify`. Follow [Chapter 56](../chapter-56.md) for an isolated Windows installation using uv and the tagged source. Check which command this terminal resolves.

```powershell
Get-Command specify -All | Select-Object Source
$report = specify version --json | ConvertFrom-Json
if ($LASTEXITCODE -ne 0 -or $report.cli_version -ne '1.5.1') {
    throw 'Select the workshop version before comparing observations'
}
```

The worked example uses `specify init desk --integration claude --script ps --ignore-agent-tools --non-interactive` in a new parent directory. The integrated rehearsal below performs that initialization for you. It can inspect generated skills without an authenticated model conversation.

## G.2 Choose the artifact by the question

| Question | Starting point in this installation | What to inspect |
| :--- | :--- | :--- |
| What obligation recurs across features? | `/speckit-constitution` | [Decision owner, refusal and recovery](../../code/chapter-56/workshop/constitution.md) |
| What does the supervisor need? | `/speckit-specify` | [Feature and acceptance rules](../../code/chapter-57/workshop/spec.md) |
| Which outcome wins when two facts conflict? | `/speckit-clarify` | The answer preserved with the feature |
| Where can a test observe that outcome? | `/speckit-plan` | [Implementation boundary](../../code/chapter-57/workshop/plan.md) |
| What can run concurrently? | `/speckit-tasks` | [Task dependencies and separate outputs](../../code/chapter-57/workshop/tasks.md) |
| Which obligation was lost in translation? | `/speckit-analyze` | The findings checked against requirements |
| Which tasks have authority to proceed? | `/speckit-implement` | Approved scope, prerequisites and verification plan |

These are the skill names generated for the pinned integration. Read the installed SKILL.md before using a different version or host. A skill can guide an author through the process. A script that returns a template has done only one step of that work.

## G.3 Test the path all the way to a file

Run the [template rehearsal](../../code/chapter-58/scripts/rehearse.ps1) from the book root. Use a clean terminal with the pinned executable on PATH. Clear any inherited project-specific feature selection before starting a separate experiment.

```powershell
$trial = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
pwsh -NoProfile -File .\code\chapter-58\scripts\rehearse.ps1 -Destination $trial
if ($LASTEXITCODE) { throw 'Inspect the retained Spec Kit trial' }
$feature = Join-Path $trial 'desk/specs/001-owner-scope'
Get-ChildItem $feature
Select-String -Path "$feature/spec.md" -Pattern 'North refusal review'
Get-Content "$trial/saved-template.md" -Tail 8
```

The worker resolves the initial template, appends the [North section](../../code/chapter-58/workshop/section.md) and places the complete result in `.specify/templates/overrides/spec-template.md`. In the pinned PowerShell implementation that file replaces the selected template. Supplying only the North paragraph would discard the original structure.

The decisive assertion happens before the authored feature is copied into place. The newly created feature must already contain the added heading. Otherwise the worked answer could hide a consumer that ignored the override. The script later parks the override outside the project, checks that resolution returns to the original baseline and confirms the existing feature is unchanged.

## G.4 Distinguish a task template from a task file

The setup-tasks helper returns material for an author. In this rehearsal the prerequisite check requiring tasks still fails until tasks.md is written. Once the authored file exists the check succeeds. These observations establish availability. They cannot determine whether the final review depends on both branches.

Run the [Chapter 57 task exercise](../../code/chapter-57/scripts/execute.ps1) separately to inspect the evidence those tasks ask for.

```powershell
$review = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
pwsh -NoProfile -File .\code\chapter-57\scripts\execute.ps1 -Destination $review
if ($LASTEXITCODE) { throw 'Inspect the task replay' }
Get-Content "$review/display.md"
```

Look for W01. The original C06 uses a withdrawn offer from another site. It exercises rejection before withdrawal. W01 holds the site constant and reaches the withdrawal decision. A search for the word withdrawn would miss this distinction.

## G.5 Keep an override maintainable

Retain the original resolved template, the local replacement and the new upstream template. Compare the first two to recover local intent. Compare the original and new upstream versions to identify additions that a local replacement might hide. Reapply the intended local change to the new base in a disposable project.

Generate a new feature and inspect the required heading exactly once. Open an existing feature and check that it has not been rewritten. Where an older feature now lacks mandatory evidence, assign a deliberate editorial migration. A template upgrade cannot retroactively supply an answer that a team never recorded.

[Book contents](../contents.md) · [Previous appendix](appendix-f.md) · [Next appendix](appendix-h.md)
