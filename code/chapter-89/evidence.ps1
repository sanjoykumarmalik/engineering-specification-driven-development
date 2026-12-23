#requires -Version 7.4
param([Parameter(Mandatory)][string]$Reports)
$ErrorActionPreference = 'Stop'
$map = @(Import-Csv "$PSScriptRoot/coverage.csv")
$expected = [Collections.Generic.Dictionary[string,string]]::new([StringComparer]::Ordinal)
$claims = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
foreach ($entry in $map) {
    if (!$entry.claim -or !$entry.suite -or !$entry.method -or !$claims.Add($entry.claim)) {
        throw 'INVALID_MAP'
    }
    $expected.Add("com.example.orderflow.$($entry.suite)#$($entry.method)", $entry.claim)
}
if ($expected.Count -ne 9) {throw 'MAP_SIZE'}
$seen = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
$files = @(Get-ChildItem -LiteralPath $Reports -Filter 'TEST-*.xml' -File)
if (!$files.Count) {throw 'NO_REPORTS'}
foreach ($file in $files) {
    $doc = [xml](Get-Content -Raw -LiteralPath $file.FullName)
    $suite = $doc.DocumentElement
    if ($suite.LocalName -cne 'testsuite') {throw 'SUITE_FORMAT'}
    foreach ($kind in 'errors','failures','skipped') {
        if ($suite.GetAttribute($kind) -cne '0') {throw "SUITE_STATUS $kind"}
    }
    $cases = $suite.SelectNodes('./testcase')
    if ($cases.Count -lt 1 -or $suite.GetAttribute('tests') -cne [string]$cases.Count) {throw 'COUNT_MISMATCH'}
    foreach ($item in $cases) {
        if ($item.SelectSingleNode('./skipped|./failure|./error')) {throw 'CASE_STATUS'}
        $class = $item.GetAttribute('classname')
        if ($class -cne $suite.GetAttribute('name')) {throw 'CLASS_MISMATCH'}
        $id = "$class#$($item.GetAttribute('name'))"
        if (!$expected.ContainsKey($id)) {throw "UNMAPPED $id"}
        if (!$seen.Add($id)) {throw "DUPLICATE $id"}
    }
}
foreach ($id in $expected.Keys) {
    if (!$seen.Contains($id)) {throw "MISSING $id"}
}
Write-Output "PASS $($seen.Count) mapped test identities"
