param([Parameter(Mandatory)][string]$Project)
$ErrorActionPreference = 'Stop'
$gsd = (Resolve-Path -LiteralPath "$Project/.claude/gsd-core").Path
if ((Get-Content -Raw "$gsd/VERSION").Trim() -ne '1.25.0') { throw 'Use the GSD Core 1.25.0 workshop' }
$tool = "$gsd/bin/gsd-tools.cjs"
function Read-Tool {
    $raw = & node $tool @args
    if ($LASTEXITCODE -and ($args -join " ") -ne "verify phase-completeness 1") { throw "GSD command failed $args" }
    return ($raw | ConvertFrom-Json)
}
$temp = (New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))).FullName
try {
    Push-Location $temp
    try {
        git init -q
        if ($LASTEXITCODE) { throw 'Git initialization failed' }
        $dir = '.planning/phases/01-retry'
        New-Item -ItemType Directory $dir -Force | Out-Null
        Copy-Item "$PSScriptRoot/plans/*-PLAN.md" $dir
        foreach ($id in '01-01','01-02') {
            $valid = Read-Tool verify plan-structure "$dir/$id-PLAN.md"
            if (-not $valid.valid) { throw "Invalid structure $id" }
            "PASS structure $id"
        }
        $index = Read-Tool phase-plan-index 1
        if (($index.plans.wave -join ',') -ne '1,2') { throw 'Unexpected wave structure' }
        'PASS two waves'
        $phase = Read-Tool verify phase-completeness 1
        if ($phase.complete -ne $false -or $phase.summary_count -ne 0) { throw 'Inspect completion state' }
        'PASS phase incomplete as intended'
    } finally { Pop-Location }
} finally {
    Remove-Item -LiteralPath $temp -Recurse -Force
}
