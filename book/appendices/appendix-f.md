# Appendix F · OpenSpec change and schema reference

[Book contents](../contents.md) · [Previous appendix](appendix-e.md) · [Next appendix](appendix-g.md)

The fastest way to find an OpenSpec mistake is to ask which document you are reading. Yesterday's accepted behavior, tomorrow's proposed change and the record of a completed archive can contain nearly identical sentences. Their authority differs.

Use [Chapter 97](../chapter-97.md) for a greenfield installation, [Chapter 98](../chapter-98.md) for a first proposal, [Chapter 99](../chapter-99.md) for implementation and archive, and [Chapter 100](../chapter-100.md) for a custom schema. [Chapter 87](../chapter-87.md) covers a change to an existing capability.

## F.1 Find the document that answers the question

| Location in the training project | Question it answers |
| :--- | :--- |
| `openspec/specs/owner-reminder/spec.md` | What is the currently accepted owner message? |
| `openspec/changes/joint/proposal.md` | Why combine site and revision work? |
| `openspec/changes/joint/specs/owner-reminder/spec.md` | What complete requirement will replace the old one? |
| `openspec/changes/joint/design.md` | How will the two capabilities interact? |
| `openspec/changes/joint/tasks.md` | What work needs recording? |
| `openspec/changes/archive` | Which change was archived? |
| `openspec/config.yaml` | What project context and artifact rules apply? |
| `openspec/schemas/north-guard` | How does the customized workflow order artifacts? |

The joint change and north-guard experiment live in separate disposable projects. The paths show what to inspect at the relevant stage. An archived change should no longer occupy its original active directory.

## F.2 Install the pinned CLI in its own directory

This exercise uses OpenSpec 2.4.1, Node 24, npm, Git, PowerShell 7 and JDK 21. See the [OpenSpec customization guide](https://github.com/Fission-AI/OpenSpec/blob/main/docs/customization.md) and [Chapter 46](../chapter-46.md). Run from the book root in a PowerShell 7 terminal on Windows. The installer requires network access.

```powershell
$tools = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -Type Directory $tools | Out-Null
Push-Location $tools
try {
    npm init -y | Out-Null
    if ($LASTEXITCODE) { throw 'Package initialization failed' }
    npm install --save-exact @fission-ai/openspec@2.4.1
    if ($LASTEXITCODE) { throw 'Installation failed' }
    $os = (Resolve-Path .\node_modules\.bin\openspec.cmd).Path
    & $os --version
} finally { Pop-Location }
```

Keep the same terminal for the remaining commands. The executable variable points to the pinned local installation.

## F.3 Resolve two changes against one baseline

Read the [site-only](../../code/chapter-46/workshop/add-site.md) and [revision-only](../../code/chapter-46/workshop/add-revision.md) deltas. Both contain a modified requirement with the same heading. Each file is locally reasonable. Applying either as the complete replacement after the other can erase an accepted decision.

Before archive, compare capability and heading together. Preserve the original role reversal and same-initial examples. Use the [joint replacement](../../code/chapter-47/workshop/joint.md) to inspect the result. A new snapshot capability has its own [purpose and scenarios](../../code/chapter-48/workshop/snapshot.md). Assign a reviewer to each changed capability.

```powershell
$archiveTrial = Join-Path $tools 'archive-trial'
pwsh -NoProfile -File .\code\chapter-50\scripts\rehearse.ps1 -Cli $os -Destination $archiveTrial
if ($LASTEXITCODE) { throw 'Inspect the retained archive trial' }
Get-ChildItem "$archiveTrial/openspec/changes/archive" -Directory
Get-Content "$archiveTrial/openspec/specs/owner-reminder/spec.md"
```

The [script](../../code/chapter-50/scripts/rehearse.ps1) archives only the joint solution in its new classroom project. It leaves the two competing drafts for inspection. Do not archive either one afterward. Check the archived location, complete owner specification and strict validation of both resulting capabilities. If the session disappeared after the archive command, inspect these facts before requesting another write.

## F.4 Follow the custom artifact from absence to approval

North's project context travels to every artifact. A scenario-preservation rule goes only to specs. A replay rule goes only to tasks. The [schema addition](../../code/chapter-52/workshop/evidence.yaml) makes evidence depend on both specs and design. The installer also adds the evidence dependency to tasks.

```powershell
$guard = Join-Path $tools 'guard-trial'
pwsh -NoProfile -File .\code\chapter-55\scripts\rehearse.ps1 -Cli $os -Destination $guard
if ($LASTEXITCODE) { throw 'Inspect the generated schema and change' }
pwsh -NoProfile -File .\code\chapter-54\scripts\challenge.ps1 -Cli $os -Project $guard
if ($LASTEXITCODE) { throw 'A negative or positive control failed' }
```

| Input to the experiment | Planning observation | Independent result |
| :--- | :--- | :--- |
| No evidence register | Tasks blocked | No register |
| R1 witnesses reversed | Tasks ready | WRONG R1 |
| Both reviewed pairs present | Tasks ready | REVIEW after replay |

The middle row is the key to the extension. The workflow has enough material to plan. Only the independent policy can determine whether the witness direction is correct. A ready task can remain unwritten, and a valid mapping can still point to a broken implementation.

## F.5 Diagnose a version change

Inspect the [fork installer](../../code/chapter-55/scripts/rehearse.ps1) before upgrading. It deliberately checks specific insertion markers in two pinned releases. A changed upstream layout should trigger review. Compare the effective artifact graph, instruction audiences, missing-file behavior and swapped-pair refusal before accepting a new version.

The [comparison program](../../code/chapter-55/scripts/compare.ps1) reconstructs the original environment in a fresh directory. To rehearse recovery of active projects, also copy a real synthetic in-flight change, edit it under the candidate release and reopen the edited copy with the earlier reader. Successful reconstruction and backward compatibility are separate properties.

[Book contents](../contents.md) · [Previous appendix](appendix-e.md) · [Next appendix](appendix-g.md)
