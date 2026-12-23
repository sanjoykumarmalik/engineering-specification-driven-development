# Chapter 91 · Greenfield workstation

For the parallel shop case study, use the [Order Service](../gsd-order-service/README.md) and its [course guide](../gsd-order-service/docs/COURSE-MAP.md). The instructions below belong to the separate OrderFlow lab.

Start at [Chapter 91](../../book/chapter-91.md) with a fresh local project outside the book. Follow the installer and review its output before executing the local runtime. In PowerShell 7.4 or later, from the book root, run the following against the newly installed local Claude Code project.

```powershell
$live = Join-Path $HOME 'orderflow-live'
pwsh -NoProfile -File ./code/chapter-91/preflight.ps1 -Project $live
if ($LASTEXITCODE) { throw 'Read the first failed check' }
```

Expect the two PASS messages for local definitions and greenfield readiness. This exercise assumes GSD Core 1.25.0, a single fresh Git worktree, no application or planning files and a trusted installation. The helper checks what the local runtime reports. It cannot authenticate Claude Code, guarantee file integrity or judge the suitability of every file. The check deliberately rejects a project after planning begins.

Without a live installation, leave the preflight unobserved. Study [the discovery case](../chapter-92/README.md), then start the [authored replay](../gsd-orderflow/README.md) in Chapter 92. No service code is installed by this chapter.
