#requires -Version 7.4
param([Parameter(Mandatory)][string]$Change, [string]$Reports)
$ErrorActionPreference = 'Stop'
$delta = Join-Path $Change 'specs/order-placement/spec.md'
$map = Join-Path $Change 'reservation-checks.tsv'
$reference = Import-Csv "$PSScriptRoot/policy.tsv" -Delimiter "`t"
$lines = @(Get-Content -LiteralPath $map)
if ($lines.Count -ne 4 -or $lines[0] -cne "risk`tscenario`tmethod`tobservation") { throw 'FORMAT' }
foreach ($line in $lines) {
    if ($line.Split("`t").Count -ne 4 -or $line.Contains('"')) { throw 'FORMAT' }
}
$rows = @($lines | ConvertFrom-Csv -Delimiter "`t")
$headings = @(Get-Content -LiteralPath $delta)
foreach ($rule in $reference) {
    $id = $rule.risk
    $matchesForRisk = @($rows | Where-Object { $_.risk -ceq $id })
    if ($matchesForRisk.Count -ne 1) { throw "CARDINALITY $id" }
    $row = $matchesForRisk[0]
    foreach ($column in 'scenario','method','observation') {
        if ($row.$column -cne $rule.$column) { throw "PAIR $id $column" }
    }
    $title = "#### Scenario: $($rule.scenario)"
    if (@($headings | Where-Object { $_ -ceq $title }).Count -ne 1) { throw "HEADING $id" }
}
if ($Reports) {
    $path = Join-Path $Reports 'TEST-com.example.orderflow.OrderFlowTest.xml'
    [xml]$xml = Get-Content -LiteralPath $path -Raw
    $suite = $xml.DocumentElement
    if ($suite.GetAttribute('name') -cne 'com.example.orderflow.OrderFlowTest') { throw 'SUITE' }
    foreach ($rule in $reference) {
        $cases = @($suite.SelectNodes('./testcase') | Where-Object {
            $_.GetAttribute('classname') -ceq 'com.example.orderflow.OrderFlowTest' -and
            $_.GetAttribute('name') -ceq $rule.method
        })
        if ($cases.Count -ne 1 -or $cases[0].SelectSingleNode('error|failure|skipped')) {
            throw "RESULT $($rule.risk)"
        }
    }
    'PASS three named results'
}
'PASS three reviewed mappings'
