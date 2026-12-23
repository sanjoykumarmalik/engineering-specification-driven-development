# Chapter 94 · Red and green evidence

For the parallel shop case study, use the [Order Service](../gsd-order-service/README.md) and its [course guide](../gsd-order-service/docs/COURSE-MAP.md). The instructions below belong to the separate OrderFlow lab.

Use the [chapter walkthrough](../../book/chapter-94.md) and the [shared replay](../gsd-orderflow/README.md). Complete Plan, Foundation and Red in that order. Before Green runs, record the Red inputs in a fresh ordinary directory outside the trial. Keep the recording path for the next invocation.

```powershell
$trial = Join-Path $HOME 'orderflow-replay'
$folder = Join-Path $HOME ("orderflow-observations-" + [guid]::NewGuid())
pwsh -NoProfile -File ./code/chapter-94/record.ps1 -Trial $trial -Folder $folder -Stage Red
if ($LASTEXITCODE) { throw 'Inspect the red stage' }
```

Run Green as described in the chapter. Before the Release step, run this command from the same book root.

```powershell
pwsh -NoProfile -File ./code/chapter-94/record.ps1 -Trial $trial -Folder $folder -Stage Green
if ($LASTEXITCODE) { throw 'Inspect the green stage' }
```

The [reader](record.ps1) compares the POM and source tree, test identifiers and selected profile. It records case outcomes instead of raw logs. Check the actual assertions while their original reports are available. The snapshots are editable local records. They do not establish provenance. Use the [handover sheet](handover.md) outside the replay directory.
