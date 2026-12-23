# OrderFlow review extension

Use PowerShell 7.4+, uv and a trusted copy-mode, project-local, single-repository BMAD installation as described in [Chapter 21](../../book/chapter-21.md). Start with a disposable, uncustomized installation. The script copies the installation, renders into its own temporary workspace, exercises a personal override and verifies rollback. Do not use a project containing private material or linked directories. The model exercise is optional and separate.

From this folder, if the installation is in `$HOME/north-desk-bmad`, run the following.

```powershell
pwsh -NoProfile -File ./rehearse.ps1 -Project "$HOME/north-desk-bmad"
if ($LASTEXITCODE -ne 0) { throw 'Resolve the failed check before using this version' }
```

Expect ten PASS lines ending with PM question removed. The personal bypass is deliberately introduced and then removed. A pass establishes configuration behavior only. Compare [starter](../orderflow/starter/pom.xml) with [completed](../orderflow/completed/pom.xml) using the experiment in [Chapter 84](../../book/chapter-84.md). Keep credentials out of every review input.
