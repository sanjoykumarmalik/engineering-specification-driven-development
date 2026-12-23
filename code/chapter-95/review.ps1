#requires -Version 7.4
param(
    [Parameter(Mandatory)][string]$Project,
    [Parameter(Mandatory)][string]$Plan,
    [Parameter(Mandatory)][ValidateSet('1','2')][string]$Policy
)
$ErrorActionPreference = 'Stop'
$core = Join-Path (Resolve-Path -LiteralPath $Project).Path '.claude/gsd-core'
if ((Get-Content -Raw -LiteralPath "$core/VERSION").Trim() -cne '1.25.0') {
    throw 'HOST_VERSION'
}
$file = (Resolve-Path -LiteralPath $Plan).Path
$tool = Join-Path $core 'bin/gsd-tools.cjs'
$shape = & node $tool verify plan-structure $file
if ($LASTEXITCODE -ne 0 -or ($shape | ConvertFrom-Json).valid -ne $true) {
    throw 'PLAN_SHAPE'
}
$meta = & node $tool frontmatter get $file
if ($LASTEXITCODE -ne 0) { throw 'FRONTMATTER' }
$planData = $meta | ConvertFrom-Json
$requirements = @($planData.requirements)
if ($requirements.Count -ne 2 -or $requirements -cnotcontains 'ORDER-03' -or
        $requirements -cnotcontains 'EVENT-01') { throw 'OWNERSHIP' }
$service = 'src/main/java/com/example/orderflow/application/OrderService.java'
if (@($planData.files_modified).Count -ne 1 -or $planData.files_modified[0] -cne $service) {
    throw 'WRITE_SET'
}

# Independent literals. Do not derive the expected answers from the prompt under test.
$expected = [ordered]@{
    'OF-AC2' = 'OF-AC2 | ac2RollsBack | HTTP 409 | A 5 to 5 | orders 0'
    'OF-AC3' = 'OF-AC3 | ac3LastUnit | 20 requests | created 1 | conflicts 19'
}
if ($Policy -eq '2') {
    $expected['OF-AC4'] = 'OF-AC4 | ac4OutboxFailure | inject_failure | orders 0 | events 0'
}
$rows = @{}
$commands = 0
$inside = $false
$closed = $false
foreach ($line in (Get-Content -LiteralPath $file)) {
    $text = $line.Trim()
    if ($text -ceq '<verification>') {
        if ($inside -or $closed) { throw 'SECTION' }
        $inside = $true
    } elseif ($text -ceq '</verification>') {
        if (-not $inside) { throw 'SECTION' }
        $inside = $false
        $closed = $true
    } elseif ($inside -and $text -ceq 'mvn clean verify') {
        $commands++
    } elseif ($text -match '^OF-AC') {
        if (-not $inside) { throw 'MISPLACED' }
        $key = ($text -split '\|', 2)[0].Trim()
        if ($expected.Keys -cnotcontains $key) { throw "UNEXPECTED $key" }
        if ($rows.ContainsKey($key)) { throw "DUPLICATE $key" }
        if ($text -cne $expected[$key]) { throw "WRONG $key" }
        $rows.Add($key, $true)
    }
}
if ($inside -or -not $closed) { throw 'SECTION' }
if ($commands -ne 1) { throw 'BUILD_COMMAND' }
foreach ($key in $expected.Keys) {
    if (-not $rows.ContainsKey($key)) { throw "MISSING $key" }
}
Write-Output "PASS policy $Policy with $($rows.Count) planned observations"
