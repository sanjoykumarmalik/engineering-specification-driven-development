#requires -Version 7.4
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
foreach ($name in 'pwsh','java','javac') {
    $exe = Get-Command $name -CommandType Application -ErrorAction Stop | Select-Object -First 1
    Write-Output "$name $($exe.Source)"
}
$version = & javac -version 2>&1
if ($LASTEXITCODE -ne 0 -or "$version" -notmatch 'javac 21(\.|$)') {
    throw 'This baseline expects a JDK 21 compiler.'
}
$runtime = & java -version 2>&1
if ($LASTEXITCODE -ne 0 -or "$runtime" -notmatch 'version "21(\.|")') {
    throw 'Select a matching Java 21 runtime.'
}
$lab = Join-Path $root code/chapter-48
foreach ($variant in 'starter','completed') {
    $lines = & pwsh -NoProfile -File "$lab/scripts/verify.ps1" -Variant $variant
    $status = $LASTEXITCODE
    $expected = Get-Content "$lab/expected-output/$variant.txt"
    if ($status -ne [int]($variant -eq 'starter') -or
        ($lines -join "|") -cne ($expected -join "|")) {
        throw "Unexpected $variant transcript or exit status. Inspect Chapter 48."
    }
    Write-Output "$variant $($lines[-1])"
}
Write-Output 'PASS local Java baseline'
