#requires -Version 7.4
param([Parameter(Mandatory)][string]$Project)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$core = (Resolve-Path "$Project/.claude/gsd-core").Path
if ((Get-Content "$core/VERSION" -Raw).Trim() -ne '1.25.0') { throw 'Use the GSD Core 1.25.0 teaching installation' }
$tool = Join-Path $core 'bin/gsd-tools.cjs'
function Read-PlanTool {
    $raw = & node $tool @args
    if ($LASTEXITCODE) { throw "Helper failed on $args" }
    $raw | ConvertFrom-Json
}
$dir = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))
try {
    Copy-Item -LiteralPath "$PSScriptRoot/blueprint/.planning" -Destination $dir.FullName -Recurse -Force
    Push-Location $dir.FullName
    try {
        git init -q
        if ($LASTEXITCODE) { throw 'Git initialization failed' }
        $plans = @(Get-ChildItem .planning/phases -Recurse -Filter '*-PLAN.md')
        if ($plans.Count -ne 4) { throw 'Expected four plans' }
        foreach ($p in $plans) {
            $path = [IO.Path]::GetRelativePath($dir.FullName, $p.FullName).Replace('\','/')
            $result = Read-PlanTool verify plan-structure $path
            if (!$result.valid) { throw "Review $path $($result | ConvertTo-Json -Depth 5)" }
            "PASS $($p.Name)"
        }
        foreach ($n in 1..3) {
            $result = Read-PlanTool phase-plan-index $n
            $expected = if ($n -eq 2) {'1,2'} else {'1'}
            if (($result.plans.wave -join ',') -ne $expected) { throw "Unexpected waves in $n" }
            "PASS phase $n waves $expected"
        }
    } finally { Pop-Location }
} finally { Remove-Item -LiteralPath $dir.FullName -Recurse -Force }
