#requires -Version 7.4
$ErrorActionPreference='Stop'
$root = Split-Path $PSScriptRoot
& pwsh -NoProfile -File "$PSScriptRoot/check-workstation.ps1"
if ($LASTEXITCODE) {throw 'Workstation'}
$lab = "$root/companion/readiness"
$trials = @(
    @('review',0,'REVIEW'),
    @('hold',1,'HOLD support'),
    @('stop',1,'STOP isolation'),
    @('duplicate',2,'INVALID'),
    @('missing',1,'HOLD recovery,support')
)
foreach ($trial in $trials) {
    $name,$status,$expected = $trial
    $observed = & java "$lab/Readiness.java" "$lab/$name.tsv"
    if ($LASTEXITCODE -ne $status -or "$observed" -cne $expected) {throw "Unexpected $name"}
    Write-Output "$name $observed"
}
foreach ($script in '74/scripts/compare','80/scripts/capstone') {
    & pwsh -NoProfile -File "$root/code/chapter-$script.ps1"
    if ($LASTEXITCODE) {throw "Check $script"}
}
Write-Output 'PASS appendix exercises'
