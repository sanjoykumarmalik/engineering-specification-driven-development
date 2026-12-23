#requires -Version 7.4
param([Parameter(Mandatory)][string]$Trial,[switch]$Challenge)
$ErrorActionPreference = 'Stop'
$spec = 'specs/order-placement/spec.md'
$os = Join-Path (Resolve-Path -LiteralPath $Trial).Path 'openspec'
$approved = "$PSScriptRoot/../openspec-orderflow/change/$spec"
function Read-Text([string]$path) {
    (Get-Content -LiteralPath $path -Raw).Replace("`r`n","`n").Trim()
}
function Get-Scenarios([string]$text) {
    $items = [Collections.Generic.Dictionary[string,string]]::new([StringComparer]::Ordinal)
    $requirement = ''
    $key = ''
    foreach ($line in $text.Split("`n")) {
        if ($line.StartsWith('### Requirement: ')) {
            $requirement = $line.Substring(17)
            $key = ''
        } elseif ($line.StartsWith('#### Scenario: ')) {
            if (!$requirement) { throw 'ORPHAN' }
            $key = $requirement + ' / ' + $line.Substring(15)
            if (!$items.TryAdd($key,'')) { throw "REPEATED $key" }
        } elseif ($key -and $line.Trim()) {
            $items[$key] += "$line`n"
        }
    }
    return $items
}
function Compare-Scenarios($baseline,[string]$candidate) {
    $actual = Get-Scenarios $candidate
    foreach ($key in $baseline.Keys) {
        if (!$actual.ContainsKey($key)) { throw "ABSENT $key" }
        if ($baseline[$key] -cne $actual[$key]) { throw "CHANGED $key" }
    }
    if ($actual.Count -ne $baseline.Count) { throw 'UNEXPECTED SCENARIO' }
}
if (Test-Path -LiteralPath "$os/changes/add-order-placement") { throw 'CHANGE STILL ACTIVE' }
$history = @(Get-ChildItem -LiteralPath "$os/changes/archive" -Directory -Filter '*-add-order-placement')
if ($history.Count -ne 1) { throw 'EXPECTED ONE ARCHIVE' }
$source = Read-Text $approved
$expected = Get-Scenarios $source
if ($expected.Count -ne 10) { throw 'REVIEW BASELINE' }
$archived = Read-Text (Join-Path $history[0].FullName $spec)
$main = Read-Text "$os/$spec"
Compare-Scenarios $expected $archived
Compare-Scenarios $expected $main
'PASS ten scenario pairs agree in the archived delta and the current specification'
if ($Challenge) {
    $id = 'Refuse unavailable lines in order / Later shortage'
    $heading = '#### Scenario: Later shortage'
    $copies = [ordered]@{
        CHANGED = $main.Replace('A still has five','A still has four')
        REPEATED = $main.Replace($heading,"$heading`n$heading")
        ABSENT = $main.Replace($heading,'#### Scenario: Short item')
    }
    foreach ($name in $copies.Keys) {
        $message = ''
        try { Compare-Scenarios $expected $copies[$name] }
        catch { $message = $_.Exception.Message }
        if ($message -cne "$name $id") { throw "Unexpected $name diagnosis [$message]" }
        "DETECTED $message"
    }
}
