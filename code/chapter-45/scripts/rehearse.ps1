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
    Copy-Item "$lab/workshop/current/owner-reminder" openspec/specs -Recurse
    $current = 'openspec/specs/owner-reminder/spec.md'
    $before = Get-FileHash $current
    Invoke-LocalOpenSpec validate owner-reminder --type spec --strict --no-interactive | Out-Null
    Write-Output 'PASS current specification and project skill'
    Invoke-LocalOpenSpec new change clarify-owner | Out-Null
    $change = 'openspec/changes/clarify-owner'
    $start = Invoke-LocalOpenSpec status --change clarify-owner --json | ConvertFrom-Json
    if ($start.isPlanningComplete -ne $false) { throw 'Unexpected ready change' }
    Copy-Item "$lab/workshop/clarify-owner/*" $change -Recurse
    Invoke-LocalOpenSpec validate --all --strict --no-interactive | Out-Null
    $plan = Invoke-LocalOpenSpec status --change clarify-owner --json | ConvertFrom-Json
    $apply = Invoke-LocalOpenSpec instructions apply --change clarify-owner --json | ConvertFrom-Json
    if (!$plan.isPlanningComplete -or $apply.progress.complete -ne 0 -or
        $apply.progress.total -ne 4) { throw 'Unexpected planning state' }
    Write-Output 'PASS planning complete with 0 of 4 tasks checked'
    if ((Get-FileHash $current).Hash -ne $before.Hash) { throw 'Premature change' }
    $baseline = & pwsh -NoProfile -File "$lab/scripts/verify.ps1" -Variant starter
    if ($LASTEXITCODE -ne 1 -or $baseline[-1] -ne 'Cases = 8, failures = 5') { throw 'Wrong baseline' }
    Copy-Item "$lab/completed/OwnerMessage.java" .
    foreach ($suite in 'verify','explore') {
        & pwsh -NoProfile -File "$lab/scripts/$suite.ps1" -Variant completed | Out-Null
        if ($LASTEXITCODE -ne 0) { throw "Failed $suite" }
    }
    if ((Get-FileHash OwnerMessage.java).Hash -ne (Get-FileHash "$lab/completed/OwnerMessage.java").Hash) {
        throw 'Source mismatch'
    }
    Write-Output 'PASS starter discrepancies and 188 reference checks'
    $delta = Read-Normalized "$change/specs/owner-reminder/spec.md"
    $gold = Read-Normalized "$lab/expected-output/merged.md"
    $closed = '### Requirement: Hide a closed offer'
    $snap = Read-Normalized $current
    if (!$snap.Contains($closed) -or !$gold.EndsWith($snap.Substring($snap.IndexOf($closed))) -or
        !$gold.Contains($delta.Substring($delta.IndexOf('### Requirement:')))) { throw 'Review expected merge' }
    $tasks = Join-Path $project "$change/tasks.md"
    [IO.File]::WriteAllText($tasks, [IO.File]::ReadAllText($tasks).Replace('- [ ]','- [x]'))
    $ready = Invoke-LocalOpenSpec instructions apply --change clarify-owner --json | ConvertFrom-Json
    if ($ready.state -ne 'all_done' -or $ready.progress.complete -ne 4) { throw 'Incomplete tasks' }
    Write-Output 'PASS four classroom tasks recorded'
    $result = Invoke-LocalOpenSpec archive clarify-owner --yes --json | ConvertFrom-Json
    if ($result.archive.totals.modified -ne 1 -or !(Test-Path $result.archive.path) -or
        (Test-Path $change) -or (Read-Normalized $current) -cne $gold) { throw 'Unexpected archive result' }
    Invoke-LocalOpenSpec validate --specs --strict --no-interactive | Out-Null
    Write-Output 'PASS archived delta and unchanged terminal behavior'
} finally {
    Pop-Location
    $env:OPENSPEC_TELEMETRY = $prior
}
