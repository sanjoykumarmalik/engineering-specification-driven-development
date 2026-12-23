param([Parameter(Mandatory)][string]$Cli)
$ErrorActionPreference = 'Stop'
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$change = 'openspec/changes/guard-demo'
if (!(Test-Path "$change/evidence.txt")) {throw 'No register'}
& $Cli validate guard-demo --type change --strict --no-interactive
if ($LASTEXITCODE -ne 0) { throw 'shape failed' }
& java "$code/chapter-53/completed/WitnessCheck.java" "$change/evidence.txt"
if ($LASTEXITCODE -ne 0) { throw 'mapping failed' }
foreach ($name in 'verify','explore') {
    & pwsh -NoProfile -File "$code/chapter-48/scripts/$name.ps1" -Variant completed
    if ($LASTEXITCODE -ne 0) { throw "replay failed in $name" }
}
& pwsh -NoProfile -File "$code/chapter-59/scripts/compose.ps1"
if ($LASTEXITCODE -ne 0) { throw 'fixture replay failed' }
Write-Output 'REVIEW'
