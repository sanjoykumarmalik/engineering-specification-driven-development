param([Parameter(Mandatory=$true)][string]$Cli,
      [Parameter(Mandatory=$true)][string]$Destination)
$ErrorActionPreference = 'Stop'
$lab = (Resolve-Path "$PSScriptRoot/..").Path
$cliPath = (Resolve-Path $Cli).Path
if (Test-Path -LiteralPath $Destination) { throw 'Use a new project directory' }
$project = (New-Item -ItemType Directory -Path $Destination).FullName
$prior = $env:OPENSPEC_TELEMETRY
$env:OPENSPEC_TELEMETRY = '0'
function Invoke-LocalOpenSpec {
    $response = & $cliPath @args
    if ($LASTEXITCODE -ne 0) { throw "OpenSpec failed for $args" }
    return $response
}
function Read-Normalized([string]$File) {
    return (Get-Content $File -Raw).Replace("`r`n","`n").Trim()
}
Push-Location $project
try {
    if ((Invoke-LocalOpenSpec --version) -ne '2.4.1') { throw 'Expected OpenSpec 2.4.1' }
    git init -q
    if ($LASTEXITCODE -ne 0) { throw 'Local Git initialization failed' }
    Invoke-LocalOpenSpec init --scope project --profile core --tools claude --no-animation . | Out-Null
    if (!(Test-Path '.claude/skills/openspec-propose/SKILL.md')) { throw 'No project skill' }
    $code = Split-Path $lab
    $owner = 'openspec/specs/owner-reminder'
    New-Item -Type Directory $owner | Out-Null
    $base = "$code/chapter-45/expected-output/merged.md"
    Copy-Item $base "$owner/spec.md"
    foreach ($name in 'add-site','add-revision','joint') {
        Invoke-LocalOpenSpec new change $name | Out-Null
        $change = "openspec/changes/$name"
        New-Item -Type Directory "$change/specs/owner-reminder" | Out-Null
        $n = if ($name -eq 'joint') {47} else {46}
        Copy-Item "$code/chapter-$n/workshop/$name.md" "$change/specs/owner-reminder/spec.md"
        Invoke-LocalOpenSpec validate $name --type change --strict --no-interactive | Out-Null
    }
    Write-Output 'PASS three separately valid replacements'
    New-Item -Type Directory "$change/specs/snapshot-check" | Out-Null
    Copy-Item "$code/chapter-48/workshop/snapshot.md" "$change/specs/snapshot-check/spec.md"
    Copy-Item "$code/chapter-49/workshop/tasks.md","$lab/workshop/proposal.md","$lab/workshop/design.md" $change
    Invoke-LocalOpenSpec validate joint --type change --strict --no-interactive | Out-Null
    $state = Invoke-LocalOpenSpec instructions apply --change joint --json | ConvertFrom-Json
    if ($state.progress.complete -ne 0 -or $state.progress.total -ne 3) {throw 'Task inventory'}
    $expected = Read-Normalized "$lab/workshop/expected.md"
    $closed = '### Requirement: Hide a closed offer'
    $current = Read-Normalized "$owner/spec.md"
    $patch = Read-Normalized "$change/specs/owner-reminder/spec.md"
    if (!$expected.EndsWith($current.Substring($current.IndexOf($closed))) -or
        !$expected.Contains($patch.Substring($patch.IndexOf('### Requirement:')))) {throw 'Text drift'}
    foreach ($suite in 'verify','explore') {
        $lines = & pwsh -NoProfile -File "$code/chapter-48/scripts/$suite.ps1" -Variant completed
        if ($LASTEXITCODE -ne 0 -or ($suite -eq 'verify' -and $lines[-1] -ne 'Cases = 8, failures = 0')) {throw 'Snapshot'}
    }
    (Get-Content "$change/tasks.md" -Raw).Replace('- [ ]','- [x]') | Set-Content "$change/tasks.md"
    if ((Get-FileHash $base).Hash -ne (Get-FileHash "$owner/spec.md").Hash) {throw 'Rebase'}
    $result = Invoke-LocalOpenSpec archive joint --yes --json | ConvertFrom-Json
    if (!(Test-Path $result.archive.path) -or (Test-Path $change) -or
        (Read-Normalized "$owner/spec.md") -cne $expected) {throw 'Reconcile'}
    Invoke-LocalOpenSpec validate --specs --strict --no-interactive | Out-Null
    Write-Output 'PASS joint archive and preserved closed scenarios'
    Copy-Item $base restored.md
    if ((Get-FileHash restored.md).Hash -ne (Get-FileHash $base).Hash) {throw 'Restore'}
    Write-Output 'PASS separate baseline copy. Never archive the two superseded drafts.'
} finally {
    Pop-Location
    $env:OPENSPEC_TELEMETRY = $prior
}
