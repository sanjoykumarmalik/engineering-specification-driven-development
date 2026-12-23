# Chapter 97 · Check an empty OpenSpec workspace

Use [the setup walkthrough](../../book/chapter-97.md) to establish the book root, the path to the approved local OpenSpec 2.4.1 executable and a fresh project with the Claude core profile. In PowerShell 7.4 or later, run this from the extracted book root.

```powershell
$cli = (Resolve-Path "$HOME/orderflow-os-tools/node_modules/.bin/openspec.cmd").Path
$live = Join-Path $HOME 'orderflow-os-live'
pwsh -NoProfile -File ./code/chapter-97/preflight.ps1 -Cli $cli -Project $live
if ($LASTEXITCODE) { throw 'Review setup before proposing a change' }
```

For the [local replay](../openspec-orderflow/README.md), replace the live path with the replay path immediately after Init. Expect two PASS lines. A completed change, a current specification or a root-level Maven project will cause the empty-project check to fail. Leave your files in place and check your path and stage.

The script expects the literal generated config lines, the core skill pairs and the installed package schema. It is a targeted classroom diagnostic. It cannot establish a trustworthy package origin, authenticate an assistant or prove the absence of other files. Inspect Git status and hidden project files separately.

Continue with [Chapter 98](../../book/chapter-98.md) in the same PowerShell session.
