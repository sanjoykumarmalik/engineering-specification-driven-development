#requires -Version 7.4
param([Parameter(Mandatory)][string]$Tool)
$ErrorActionPreference = 'Stop'
$helper = (Resolve-Path -LiteralPath $Tool).Path
$version = Join-Path (Split-Path (Split-Path $helper)) 'VERSION'
if ((Get-Content $version -Raw).Trim() -ne '1.25.0') { throw 'Use GSD Core 1.25.0 for this exercise' }
Push-Location "$PSScriptRoot/.."
try {
    $plans = @(Get-ChildItem -Force .planning/phases -Filter '*-PLAN.md' -Recurse)
    if ($plans.Count -ne 9) { throw 'Expected nine plans' }
    foreach ($plan in $plans) {
        $file = [IO.Path]::GetRelativePath($PWD.Path,$plan.FullName).Replace('\','/')
        $data = node $helper verify plan-structure $file
        if ($LASTEXITCODE -or !($data | ConvertFrom-Json).valid) { throw "Invalid plan $file" }
    }
    foreach ($phase in 1..7) {
        $raw = node $helper phase-plan-index $phase
        if ($LASTEXITCODE) { throw "Index failed for $phase" }
        $index = $raw | ConvertFrom-Json
        $expected = if ($phase -le 2) { '1,2' } else { '1' }
        if (($index.plans.wave -join ',') -ne $expected) { throw "Bad waves for $phase" }
        foreach ($plan in $index.plans) {
            foreach ($path in $plan.files_modified) {
                if (!(Test-Path -LiteralPath $path -PathType Leaf)) { throw "Missing $path" }
            }
        }
    }
    Write-Output 'PASS nine plan structures, seven wave indexes and listed source paths'
} finally { Pop-Location }
