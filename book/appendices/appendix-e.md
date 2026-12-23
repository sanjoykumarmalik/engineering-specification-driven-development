# Appendix E · GSD Core reference for plans, evidence and recovery

[Book contents](../contents.md) · [Previous appendix](appendix-d.md) · [Next appendix](appendix-f.md)

Anika's phase plan once included the reminder boundary check. A later planning run regenerated the file and lost it. She wants the check to survive regeneration without showing up in every unrelated plan. This appendix follows the project-owned refinement from its configuration to an observed test result.

For a new Spring Boot application begin with [Chapter 91](../chapter-91.md). For an existing service use [Chapter 86](../chapter-86.md). The [project capability](../chapter-95.md) and [acceptance exercise](../chapter-96.md) both use the pinned teaching version.

## E.1 Match the distribution to the workshop

This edition uses [Open GSD Core](https://github.com/open-gsd/gsd-core), specifically `@opengsd/gsd-core@1.25.0`. The comparative rehearsal also exercises 1.24.0. Earlier tutorials may refer to different package or command names. Use the installed files as the version record for a specific project.

Run the following in a new disposable project after reviewing the package. The local installation writes integration files. The plan refinement in this book also uses Bash and Node. On Windows check that the intended Bash installation can see the same files as PowerShell and can invoke Node.

```powershell
Get-Command git, node, npx, bash, pwsh | Select-Object Name, Source
npx @opengsd/gsd-core@1.25.0 --claude --local
if ($LASTEXITCODE) { throw 'GSD installation failed' }
Get-Content .\.claude\gsd-core\VERSION
Get-Item .\.claude\commands\gsd-onboard.md
Get-Item .\.claude\gsd-core\bin\gsd-tools.cjs
```

Use [Chapter 34](../chapter-34.md) to separate discovery of an existing project from creation of the training project. An inventory of the current code can contradict a planning document. Preserve the disagreement until a reviewer establishes which behavior actually runs.

## E.2 Follow a phase across its artifacts

| Question | Evidence to inspect | Failure worth provoking |
| :--- | :--- | :--- |
| Which behavior belongs in the phase? | Requirement IDs and roadmap allocation | A timer requirement has no assigned phase |
| Which choice has already been made? | Discussion record and boundary examples | Two plans use different interpretations of 300 seconds |
| What may run together? | Dependencies, waves and files written | Two parallel tasks overwrite the same file |
| Which plan actually ran? | Plan identity and execution summary | An earlier summary survives regeneration |
| What was demonstrated? | Verification report tied to candidate and fixtures | Tests ran before the relevant case was added |
| Who accepts the result? | User acceptance and unresolved questions | A correct token remains ambiguous on the desk |

A plan can have a valid structure while the phase has no execution summaries. A passing summary can concern a different candidate. A technically correct candidate can still leave the supervisor unable to identify the owner. Keep those three reviews separate.

## E.3 Inspect the extension contract

The sample [configuration](../../code/chapter-40/workshop/config.json) selects an interactive workflow, retains plan checking and enables a two-pass plan refinement. The installed workflow calls this step a bounce. The [shell entry point](../../code/chapter-40/workshop/north-review.sh) invokes the [Node adapter](../../code/chapter-40/workshop/north-review.cjs).

In the controlled format, the adapter receives a project-local plan path and a pass count from one through five. It checks the resolved file location, recognizes an inline requirement list, and looks for the exact ID `REM-01`. It adds a versioned reminder inside the verification section. The first application reports `REFINED`. Repeating it reports `UNCHANGED` and preserves the file bytes.

A similar-looking ID such as REM-010 must not trigger the rule. An unrelated plan must remain intact. A conflicting or misplaced managed note must stop the operation. These controls are why a global text substitution would be a poor replacement for the supplied adapter.

The reader is intentionally narrow. A valid YAML document can use a list form this adapter rejects. Decide whether to adopt a structured parser or require the documented subset before applying this idea to another project.

## E.4 Run the installed helper against the fixture

From the extracted book root, provide the path to the prepared GSD installation. The [adapter rehearsal](../../code/chapter-40/scripts/check-adapter.ps1) creates and removes a separate phase fixture.

```powershell
$project = Read-Host 'Full path to the GSD Core 1.25.0 project'
pwsh -NoProfile -File .\code\chapter-40\scripts\check-adapter.ps1 -Project $project
if ($LASTEXITCODE) { throw 'Inspect the GSD adapter checks' }
```

The reference exercise checks 16 observations, including two waves, unchanged front matter, a byte-stable second application, rejection of conflicting content and recognition of missing summaries. The Java time and ledger exercises must pass as well.

If an unrelated plan changed, inspect how the adapter selects requirements. If the plan changed twice, inspect marker recognition. If a plan is structurally valid yet completion fails, inspect the summaries. Each symptom points to a different owner.

## E.5 Upgrade without losing completed decisions

Prepare two separate projects using the two recorded package versions. From the book root, invoke the [release comparison](../../code/chapter-44/scripts/compare.ps1).

```powershell
$old = Read-Host 'Full path to the GSD Core 1.24.0 project'
$new = Read-Host 'Full path to the GSD Core 1.25.0 project'
pwsh -NoProfile -File .\code\chapter-44\scripts\compare.ps1 -Previous $old -Candidate $new
if ($LASTEXITCODE) { throw 'Compare the earliest divergent observation' }
```

The comparison tests selected helper behavior. An assisted planning session needs its own recorded trial. Keep an existing plan and its summary before disabling refinement. Turning off future insertion does not remove the note from a saved file. Decide whether existing plans should retain the question, migrate it or remove it through a reviewed change.

**Desk check.** Ask which observed result establishes that an accepted offer at the threshold produces no pending reminder. If the only answer is a sentence in the plan, run the behavioral check before closing the phase.

[Book contents](../contents.md) · [Previous appendix](appendix-d.md) · [Next appendix](appendix-f.md)
