# Chapter 100 · Enterprise reservation review

Review [the walkthrough](../../book/chapter-100.md), [risk policy](policy.tsv), [schema fragment](controls.yaml) and [rehearsal](rehearse.ps1). Use the same prerequisites as the [standard replay](../openspec-orderflow/README.md). Run from the extracted book root with a fresh project outside the book. Expect the first Maven build to download dependencies.

```powershell
$cli = (Resolve-Path "$HOME/orderflow-os-tools/node_modules/.bin/openspec.cmd").Path
$lab = Join-Path $HOME 'orderflow-os-policy'
$env:OPENSPEC_TELEMETRY = '0'
pwsh -NoProfile -File ./code/chapter-100/rehearse.ps1 -Cli $cli -Destination $lab
if ($LASTEXITCODE) { throw 'Review the last successful checkpoint' }
```

Use `-Containers` only with Docker and the container profile. The script creates a project-scoped fork of spec-driven, adds a reservation-checks artifact before tasks, asks the CLI for the effective instructions, then uses the [reader](check.ps1) to detect four planning faults. The reference application runs in the new project. A fifth comparison marks an outbox test skipped in a copied XML report. The original reports stay intact. The last experiment verifies that ordinary-check still selects spec-driven while add-order-placement retains checkout-review.

No task is marked complete. No change is archived. The workshop uses a reviewed reference snapshot for comparison. Keep the new directory for inspection. Never use its synthetic controls as operational approval.
