# Chapter 95 · OrderFlow review capability

For the parallel shop case study, use the [Order Service](../gsd-order-service/README.md) and its [course guide](../gsd-order-service/docs/COURSE-MAP.md). The instructions below belong to the separate OrderFlow lab.

Read [the chapter](../../book/chapter-95.md), inspect the two local capability manifests and review the scripts before running them. The experiment uses the project-scoped GSD Core capability lifecycle. It requires Git, Node, PowerShell 7.4 or later, the [reference plan](../gsd-orderflow/blueprint/.planning/phases/02-reservation/02-02-PLAN.md) and a trusted local GSD Core 1.25.0 installation for Claude Code. No Claude Code login or Maven build is required for the rehearsal.

From the extracted book root, supply the project containing the trusted .claude installation.

```powershell
$live = Join-Path $HOME 'orderflow-live'
pwsh -NoProfile -File ./code/chapter-95/rehearse.ps1 -Project $live
if ($LASTEXITCODE) { throw 'Inspect the first failed observation' }
```

Expect sixteen PASS lines ending in absence after removal. The [rehearsal](rehearse.ps1) copies [version one](v1/orderflow-review/capability.json) and then [version two](v2/orderflow-review/capability.json) into a temporary source. It creates a separate Git project, scopes GSD_HOME to a private temporary directory for the run and removes its workspace afterwards. The installed core and the book blueprint remain unchanged.

The [standalone reader](review.ps1) requires -Project, -Plan and -Policy 1 or 2. It checks only an explicitly selected repair plan. The unchanged reference plan must fail that local policy. Use a separate copy to add the planned observations. Passing means that plan structure, assigned requirements, declared write scope and named observations met the narrow classroom contract. No application behavior or agent response is certified.
