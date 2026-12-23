param([Parameter(Mandatory)][string]$Cli, [Parameter(Mandatory)][string]$Destination)
$ErrorActionPreference = 'Stop'
$exe = (Resolve-Path -LiteralPath $Cli).Path
if (Test-Path -LiteralPath $Destination) {throw 'Use a fresh destination'}
function Invoke-Open {
    $result = & $exe @args
    if ($LASTEXITCODE) {throw "OpenSpec failed for $args"}
    return $result
}
if ((Invoke-Open --version) -ne '2.4.1') {throw 'Use OpenSpec 2.4.1'}
$root = New-Item -ItemType Directory -Path $Destination
Push-Location $root.FullName
try {
    git init -q
    if ($LASTEXITCODE) {throw 'Git failed'}
    Invoke-Open init --scope project --profile core --tools claude --no-animation . | Out-Null
    $live = 'openspec/specs/stock-allocation'
    $change = 'openspec/changes/suspend-stock'
    New-Item -ItemType Directory -Path $live | Out-Null
    Copy-Item "$PSScriptRoot/accepted.md" "$live/spec.md"
    Invoke-Open validate --specs --strict --no-interactive
    Invoke-Open new change suspend-stock | Out-Null
    New-Item -ItemType Directory -Path "$change/specs/stock-allocation" | Out-Null
    Copy-Item "$PSScriptRoot/delta.md" "$change/specs/stock-allocation/spec.md"
    foreach ($f in 'tasks.md','design.md','proposal.md') {Copy-Item "$PSScriptRoot/$f" $change}
    Invoke-Open validate suspend-stock --type change --strict --no-interactive
    $state = Invoke-Open instructions apply --change suspend-stock --json | ConvertFrom-Json
    if ($state.progress.complete -ne 0 -or $state.progress.total -ne 2) {throw 'Unexpected tasks'}
    & pwsh -NoProfile -File "$PSScriptRoot/compare.ps1"
    if ($LASTEXITCODE) {throw 'Comparison failed'}
    if ((Get-FileHash "$live/spec.md").Hash -ne (Get-FileHash "$PSScriptRoot/accepted.md").Hash) {throw 'Baseline drift'}
    Write-Output 'PASS suspend-stock active, 0/2 tasks marked, baseline unchanged'
} finally {Pop-Location}
