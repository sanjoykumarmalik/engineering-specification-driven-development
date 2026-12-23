#requires -Version 7.4
param(
    [Parameter(Mandatory)][string]$Project,
    [string]$Plan = "$PSScriptRoot/../gsd-orderflow/blueprint/.planning/phases/02-reservation/02-02-PLAN.md"
)
$ErrorActionPreference = 'Stop'
$Project = (Resolve-Path -LiteralPath $Project).Path
$core = Join-Path (Resolve-Path -LiteralPath $Project).Path '.claude/gsd-core'
if ((Get-Content -Raw -LiteralPath "$core/VERSION").Trim() -cne '1.25.0') { throw 'HOST_VERSION' }
$tool = "$core/bin/gsd-tools.cjs"
$original = Get-Content -LiteralPath $Plan -Raw
$workspace = (New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))).FullName
$repo = "$workspace/orderflow"
$source = "$workspace/orderflow-review"
$relative = '.planning/phases/02-reservation/02-02-PLAN.md'
$trial = "$repo/$relative"
$oldHome = $env:GSD_HOME
$review = "$PSScriptRoot/review.ps1"

function Read-GsdResult {
    $raw = & node $tool @args
    if ($LASTEXITCODE -ne 0) { throw "GSD command failed $args" }
    return ($raw | ConvertFrom-Json)
}
function Get-ReviewHooks {
    $hooks = Read-GsdResult loop render-hooks plan:pre --raw
    if ($hooks.point -cne 'plan:pre' -or $null -eq $hooks.activeHooks) { throw 'HOOK_FORMAT' }
    $hooks.activeHooks | Where-Object { $_.capId -ceq 'orderflow-review' }
}
function Assert-Fragment([string]$version) {
    $resolved = @(Get-ReviewHooks)
    $spec = Get-Content -Raw "$PSScriptRoot/v$version/orderflow-review/capability.json" | ConvertFrom-Json
    if ($resolved.Count -ne 1 -or $resolved[0].kind -cne 'contribution' -or
        $resolved[0].into -cne 'planner' -or
        $resolved[0].fragment.inline -cne $spec.contributions[0].fragment.inline) {
        throw "Unexpected planner contribution for v$version"
    }
    Write-Output "PASS rendered v$version exactly once"
}
function Test-Sample([string]$body, [string]$version, [string]$expected) {
    Set-Content -LiteralPath $trial -Value $body -Encoding utf8 -NoNewline
    $actual = 'OK'
    try { & $review -Project $Project -Plan $trial -Policy $version | Out-Null }
    catch { $actual = $_.Exception.Message }
    if ($actual -cne $expected) { throw "Expected $expected, received $actual" }
    Write-Output "PASS policy $version observed $actual"
}
try {
    $env:GSD_HOME = (New-Item -ItemType Directory "$workspace/home").FullName
    New-Item -ItemType Directory (Split-Path -Parent $trial) -Force | Out-Null
    Copy-Item -LiteralPath "$PSScriptRoot/v1/orderflow-review" -Destination $source -Recurse
    Push-Location $repo
    try {
        git init -q
        if ($LASTEXITCODE -ne 0) { throw 'Cannot initialize temporary repository' }
        if (@(Get-ReviewHooks).Count -ne 0) { throw 'Expected clean host' }
        'PASS absent before install'
        Test-Sample $original 1 'MISSING OF-AC2'
        $initial = Read-GsdResult capability install $source --scope project
        if ($initial.status -cne 'installed' -or $initial.version -cne '1.0.0') { throw 'Install failed' }
        Assert-Fragment 1
        $a = 'OF-AC2 | ac2RollsBack | HTTP 409 | A 5 to 5 | orders 0'
        $b = 'OF-AC3 | ac3LastUnit | 20 requests | created 1 | conflicts 19'
        $c = 'OF-AC4 | ac4OutboxFailure | inject_failure | orders 0 | events 0'
        $v1 = $original.Replace('</verification>', "$a`n$b`n</verification>")
        Test-Sample $v1 1 OK
        Test-Sample ($v1.Replace('mvn clean verify','mvn clean compile')) 1 BUILD_COMMAND
        Test-Sample ($v1.Replace($a, "$a`n$a")) 1 'DUPLICATE OF-AC2'
        Test-Sample ($v1.Replace('conflicts 19','conflicts 18')) 1 'WRONG OF-AC3'
        Test-Sample ($v1.Replace($b, '') + "`n$b`n") 1 MISPLACED
        Test-Sample ($v1.Replace('ORDER-03','ORDER-30')) 1 OWNERSHIP
        Test-Sample ($v1.Replace('OrderService.java','Other.java')) 1 WRITE_SET
        Copy-Item -LiteralPath "$PSScriptRoot/v2/orderflow-review/capability.json" -Destination $source -Force
        $change = Read-GsdResult capability update orderflow-review --scope project
        if ($change.status -cne 'upgraded' -or $change.toVersion -cne '2.0.0') { throw 'Update failed' }
        Assert-Fragment 2
        Test-Sample $v1 2 'MISSING OF-AC4'
        $v2 = $v1.Replace('</verification>', "$c`n</verification>")
        Test-Sample $v2 2 OK
        Test-Sample $v2 1 'UNEXPECTED OF-AC4'
        Test-Sample ($v2.Replace('inject_failure','any_error')) 2 'WRONG OF-AC4'
        $removed = Read-GsdResult capability remove orderflow-review --scope project
        if ($removed.status -cne 'removed' -or @(Get-ReviewHooks).Count -ne 0) { throw 'Rollback failed' }
        'PASS absent after removal'
    } finally { Pop-Location }
} finally {
    $env:GSD_HOME = $oldHome
    Remove-Item -Recurse -Force -LiteralPath $workspace
}
