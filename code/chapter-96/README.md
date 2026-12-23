# Chapter 96 · Acceptance and release review

For the parallel shop case study, use the [Order Service](../gsd-order-service/README.md) and its [course guide](../gsd-order-service/docs/COURSE-MAP.md). The instructions below belong to the separate OrderFlow lab.

From the extracted book root, finish the [five-step replay](../gsd-orderflow/README.md). Use the same native or container profile selected at Foundation. Release requires the Green stage and leaves its own reports and archive in the trial. Stop after Release. Running it a second time in the same directory is refused.

If you have a trusted GSD Core 1.25.0 installation, point this command at the project containing its local .claude folder.

```powershell
$live = Join-Path $HOME 'orderflow-live'
pwsh -NoProfile -File ./code/chapter-96/compare-uat.ps1 -Project $live
if ($LASTEXITCODE) { throw 'Inspect the GSD version and the comparison' }
```

The [sample UAT file](03-UAT.md) is fictional. The checker creates four versions of it in a temporary Git project. It never edits a real UAT result. The GSD predicate accepts the complete example and the shortened example. The independent list of required observations rejects the shortened one. The synthetic exercise does not authorize real traffic. Use [review.md](review.md) outside both workspaces to record your own review.
