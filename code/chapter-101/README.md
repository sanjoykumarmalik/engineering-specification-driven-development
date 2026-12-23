# Chapter 101 · Examine a fresh installation

**B2B course route.** Open the [standalone service](../speckit-orders/order-service/README.md) and follow [workshop sessions 1–5](../speckit-orders/order-service/docs/WORKSHOP.md). The rest of this lab covers the separate support exercise.

Run from the extracted book root in PowerShell 7.4 or later with Git, Maven 3.9.11, JDK 21 and Specify 1.5.1. Follow [Chapter 101](../../book/chapter-101.md) for the live route. The shorter rehearsal below uses a unique directory under your home outside any existing Git repository. Check that location first. The rehearsal deliberately skips the Claude executable check. No model or GitHub account is required for this path.

```powershell
$book = (Get-Location).Path
$source = Join-Path $book 'code/speckit-orders/baseline'
$check = Join-Path $book 'code/chapter-101/check.ps1'
$trial = Join-Path $HOME ('sk-lab-' + [guid]::NewGuid().ToString('N'))
if (Test-Path -LiteralPath $trial) { throw 'Choose a new path' }
Copy-Item -LiteralPath $source -Destination $trial -Recurse -Force -ErrorAction Stop
Push-Location -LiteralPath $trial
try {
    git init -b main
    if ($LASTEXITCODE) { throw 'Git initialization failed' }
    mvn clean verify
    if ($LASTEXITCODE) { throw 'Baseline build failed' }
    specify init --here --integration claude --script ps --ignore-agent-tools --force --non-interactive
    if ($LASTEXITCODE) { throw 'Specify initialization failed' }
    & $check -Project $trial -Baseline $source
    git status --short --untracked-files=all
    Write-Output $trial
} finally {
    Pop-Location
}
```

Expect READY_FOR_CONSTITUTION. This trial deliberately omits the live route's two commits. The check compares five files byte for byte, checks the Git root and profile, reads nine skill names, checks three other files for content and rejects existing feature state. It does not check executable trust, an active Claude session, template correctness, server startup or behavior.

For a negative control, use only this disposable copy. The modified note remains available for inspection.

```powershell
Add-Content -LiteralPath (Join-Path $trial 'CLAUDE.md') -Value 'Use a wrapper.'
& $check -Project $trial -Baseline $source
```

Expect BASELINE_CHANGED CLAUDE.md. Review the difference and leave this trial separate from the project you carry into Chapter 102.
