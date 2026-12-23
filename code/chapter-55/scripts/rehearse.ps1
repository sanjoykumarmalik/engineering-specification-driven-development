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
    $code = Split-Path $lab
    $version = Invoke-LocalOpenSpec --version
    if ($version -notin '2.3.0','2.4.1') {throw 'Unexpected version'}
    Invoke-LocalOpenSpec init --scope project --tools claude --no-animation . | Out-Null
    Copy-Item "$code/chapter-51/workshop/config.yaml" openspec/config.yaml -Force
    Invoke-LocalOpenSpec schema fork spec-driven north-guard --json | Out-Null
    $schema = 'openspec/schemas/north-guard'
    $yaml = Read-Normalized "$schema/schema.yaml"
    $patch = (Get-Content "$code/chapter-52/workshop/evidence.yaml" -Raw).TrimEnd()
    $marker = '  - id: tasks'
    $edge = '      - design'
    foreach ($target in $marker,$edge) {
        if (@($yaml.Split("`n") | Where-Object { $_ -ceq $target }).Count -ne 1) {throw 'Review fork'}
    }
    $yaml = $yaml.Replace("$marker`n","$patch`n`n$marker`n").Replace("$edge`n","$edge`n      - evidence`n")
    $yaml = $yaml -replace '(?m)^description: .+$','description: North snapshot review with paired evidence'
    Set-Content "$schema/schema.yaml"  $yaml
    Copy-Item "$code/chapter-52/workshop/evidence.md" "$schema/templates"
    Invoke-LocalOpenSpec schema validate north-guard --json | Out-Null
    Invoke-LocalOpenSpec new change guard-demo --schema north-guard | Out-Null
    foreach ($artifact in 'proposal','design','specs','tasks','evidence') {
        $j = Invoke-LocalOpenSpec instructions $artifact --change guard-demo --json | ConvertFrom-Json
        if ($j.context -notmatch 'NORTH_SCOPE' -or
            (($j.rules -join ' ') -match 'NORTH_PRESERVE') -ne ($artifact -eq 'specs') -or
            (($j.rules -join ' ') -match 'NORTH_REPLAY') -ne ($artifact -eq 'tasks')) {throw "Audience $artifact"}
    }
    $dir='openspec/changes/guard-demo'
    New-Item -Type Directory "$dir/specs/snapshot-check" | Out-Null
    Copy-Item "$code/chapter-48/workshop/snapshot.md" "$dir/specs/snapshot-check/spec.md"
    Copy-Item "$lab/workshop/proposal.md","$lab/workshop/design.md" $dir
    function Get-TaskState {
        $j = Invoke-LocalOpenSpec status --change guard-demo --json | ConvertFrom-Json
        return ($j.artifacts | Where-Object id -eq tasks).status
    }
    if ((Get-TaskState) -ne 'blocked') {throw 'Missing dependency'}
    Copy-Item "$code/chapter-53/workshop/swapped.txt" "$dir/evidence.txt"
    if ((Get-TaskState) -ne 'ready') {throw 'Unexpected task state'}
    $gate = "$code/chapter-54/scripts/gate.ps1"
    $bad = & pwsh -NoProfile -File $gate -Cli $cliPath 2>&1
    if ($LASTEXITCODE -eq 0 -or $bad -notcontains 'WRONG R1') {throw "No semantic refusal $bad"}
    Copy-Item "$code/chapter-53/workshop/valid.txt" "$dir/evidence.txt" -Force
    $good = & pwsh -NoProfile -File $gate -Cli $cliPath
    if ($LASTEXITCODE -ne 0 -or $good[-1] -ne 'REVIEW') {throw 'Positive control'}
    Write-Output "PASS $version blocked,ready,reject plus positive control"
} finally {
    Pop-Location
    $env:OPENSPEC_TELEMETRY = $prior
}
