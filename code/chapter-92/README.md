# Chapter 92 · An OrderFlow discovery review

For the parallel shop case study, use the [Order Service](../gsd-order-service/README.md) and its [course guide](../gsd-order-service/docs/COURSE-MAP.md). The instructions below belong to the separate OrderFlow lab.

Read the [opening brief](brief.md) and [team conventions](conventions.md) with [Chapter 92](../../book/chapter-92.md). Use the brief in your own words during the interactive project interview. Treat the conventions as review proposals. Never replace a generated instruction file blindly.

From the book root, choose a fresh destination. Skip the Plan command if you already created this replay in the chapter.

```powershell
$trial = Join-Path $HOME 'orderflow-replay'
pwsh -NoProfile -File ./code/gsd-orderflow/replay.ps1 -Destination $trial -Step Plan
if ($LASTEXITCODE) { throw 'Inspect the plan setup' }
pwsh -NoProfile -File ./code/chapter-92/inspect.ps1 -Project $trial -Challenge
if ($LASTEXITCODE) { throw 'Inspect the discovery inventory' }
```

Expect seven assignments across three phases and detection of the missing event requirement. The script reads the teaching format only. The challenge alters an in-memory copy of roadmap text. The documents stay unchanged. Carry the replay to [Chapter 93](../../book/chapter-93.md).

For the live route, review your actual project and decision evidence separately. Do not force the reference identifiers into a different roadmap.
