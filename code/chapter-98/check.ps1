#requires -Version 7.4
param(
    [Parameter(Mandatory)][string]$Cli,
    [string]$Source = "$PSScriptRoot/../openspec-orderflow/change"
)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$exe = (Resolve-Path -LiteralPath $Cli).Path
$origin = (Resolve-Path -LiteralPath $Source).Path
$prior = $env:OPENSPEC_TELEMETRY
$change = 'add-order-placement'
$delta = 'specs/order-placement/spec.md'
$sample = 'Earlier shortage before missing item'
$expected = '- **THEN** the response is 409 with sku B'
function Invoke-WorkshopOpenSpec {
    $output = & $exe @args
    if ($LASTEXITCODE -ne 0) { throw "OpenSpec command failed: $args" }
    $output
}
function Test-Example([string]$label, [string]$content, [string]$want) {
    Set-Content -LiteralPath "$folder/$delta" -Value $content -Encoding utf8 -NoNewline
    $validation = & $exe validate $change --type change --strict --no-interactive --json
    $exit = $LASTEXITCODE
    $report = $validation | ConvertFrom-Json
    if ($report.items.Count -ne 1 -or $report.items[0].id -cne $change) { throw 'Unexpected validation target' }
    $item = $report.items[0]
    if ($exit -eq 1 -and $item.valid -eq $false -and
        @($item.issues | Where-Object { $_.level -ceq 'ERROR' -and
            $_.message -cmatch 'Protect the purchase.*at least one scenario' }).Count -eq 1) {
        $observed = 'NO_SCENARIOS'
    } elseif ($exit -eq 0 -and $item.valid -eq $true) {
        $parsed = Invoke-WorkshopOpenSpec show $change --type change --json | ConvertFrom-Json
        $all = @($parsed.deltas | ForEach-Object { $_.requirement.scenarios })
        if ($parsed.deltaCount -ne 4) { throw 'Review the changed requirement inventory' }
        $found = @($all | Where-Object { $_.name -ceq $sample })
        if ($all.Count -ne 10 -or $found.Count -ne 1) {
            $observed = 'INVENTORY'
        } elseif (($found[0].rawText -split '\r?\n') -cnotcontains $expected) {
            $observed = 'OUTCOME'
        } else {
            $observed = 'MATCH'
        }
    } else { throw "Unexpected CLI result for $label. Review the JSON and installed version." }
    if ($observed -cne $want) { throw "Expected $want for $label but observed $observed" }
    "PASS $label strict=$($item.valid) review=$observed"
}
$temp = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))
try {
    $env:OPENSPEC_TELEMETRY = '0'
    Push-Location $temp.FullName
    try {
        if ((Invoke-WorkshopOpenSpec --version) -cne '2.4.1') { throw 'Use OpenSpec 2.4.1' }
        git init -q
        if ($LASTEXITCODE -ne 0) { throw 'Git initialization failed' }
        Invoke-WorkshopOpenSpec init --scope project --profile core --tools claude --no-animation . | Out-Null
        Invoke-WorkshopOpenSpec new change $change | Out-Null
        $folder = "openspec/changes/$change"
        New-Item -ItemType Directory -Path "$folder/specs/order-placement" | Out-Null
        foreach ($file in 'proposal.md','tasks.md','design.md') {
            Copy-Item -LiteralPath "$origin/$file" -Destination $folder
        }
        $base = (Get-Content -LiteralPath "$origin/$delta" -Raw).Replace("`r`n","`n")
        $owner = $base.IndexOf('#### Scenario: Owner reads a known purchase',[StringComparison]::Ordinal)
        $start = $base.IndexOf("#### Scenario: $sample",[StringComparison]::Ordinal)
        $end = $base.IndexOf('#### Scenario: Inactive product',[StringComparison]::Ordinal)
        if ($start -lt 0 -or $end -le $start -or $owner -le $end) { throw 'Unexpected fixture layout' }
        $section = $base.Substring($start,$end-$start)
        $altered = $section.Replace($expected, $expected.Replace('409','422'))
        if ($altered -ceq $section) { throw 'Expected outcome missing from fixture' }
        Test-Example 'original' $base 'MATCH'
        Test-Example 'unillustrated' $base.Substring(0,$owner) 'NO_SCENARIOS'
        Test-Example 'one-missing' $base.Remove($start,$end-$start) 'INVENTORY'
        Test-Example 'changed-answer' $base.Replace($section,$altered) 'OUTCOME'
        Test-Example 'restored' $base 'MATCH'
    } finally { Pop-Location }
} finally {
    $env:OPENSPEC_TELEMETRY = $prior
    Remove-Item -LiteralPath $temp.FullName -Recurse -Force
}
