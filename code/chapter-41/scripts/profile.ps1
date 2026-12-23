param([Parameter(Mandatory=$true)][string]$Project)
$ErrorActionPreference = 'Stop'
$tool = (Resolve-Path "$Project/.claude/gsd-core/bin/gsd-tools.cjs").Path
$source = (Resolve-Path "$PSScriptRoot/../../chapter-40/workshop/config.json").Path
$temp = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
function Read-Setting([string]$Key) {
    $value = & node $tool config-get $Key --raw
    if ($LASTEXITCODE -ne 0) { throw "Read failed for $Key" }
    return ($value -join ' ').Trim()
}
function Set-Setting([string]$Key, [string]$Value) {
    & node $tool config-set $Key $Value | Out-Null
    if ($LASTEXITCODE -ne 0 -or (Read-Setting $Key) -cne $Value) {
        throw "Round trip failed for $Key"
    }
}
New-Item -ItemType Directory -Path "$temp/.planning" -Force | Out-Null
Push-Location $temp
try {
    & git init -q
    if ($LASTEXITCODE -ne 0) { throw 'Git initialization failed' }
    $file = '.planning/config.json'
    Copy-Item $source $file
    $before = (Get-FileHash $file).Hash
    try {
        if ((Read-Setting 'workflow.plan_bounce') -cne 'true') { throw 'Wrong baseline' }
        Write-Output 'PASS default enabled'
        Set-Setting 'workflow.plan_bounce' 'false'
        Write-Output 'PASS refinement disabled'
        Set-Setting 'workflow.plan_bounce_passes' '1'
        Set-Setting 'workflow.plan_bounce' 'true'
        $w = (Get-Content $file -Raw | ConvertFrom-Json).workflow
        if ($w.plan_bounce -isnot [bool] -or $w.plan_bounce_passes -is [string] -or
            $w.plan_bounce_passes -ne 1) { throw 'Incorrect JSON types' }
        Write-Output 'PASS one pass and Boolean activation'
        foreach ($key in 'plan_check','verifier') {
            if ((Read-Setting "workflow.$key") -cne 'true') { throw "Lost $key" }
        }
        if ((Read-Setting 'workflow.auto_advance') -cne 'false') { throw 'Unexpected advance' }
        Write-Output 'PASS unrelated decisions preserved'
    } finally {
        Copy-Item $source $file -Force
    }
    if ((Get-FileHash $file).Hash -ne $before) { throw 'Different configuration bytes' }
    if ((Read-Setting 'workflow.plan_bounce_passes') -cne '2') { throw 'Wrong pass count' }
    Write-Output 'PASS initial configuration restored'
} finally {
    Pop-Location
    Remove-Item -LiteralPath $temp -Recurse -Force
}
