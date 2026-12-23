param([Parameter(Mandatory)][string]$Old,
      [Parameter(Mandatory)][string]$Candidate,
      [Parameter(Mandatory)][string]$Root)
$ErrorActionPreference = 'Stop'
if (Test-Path $Root) {throw 'Use a fresh directory'}
New-Item -Type Directory $Root | Out-Null
foreach ($trial in 'base','candidate','restored') {
    $cli = if ($trial -eq 'candidate') {$Candidate} else {$Old}
    $version = if ($trial -eq 'candidate') {'2.4.1'} else {'2.3.0'}
    $line = & pwsh -NoProfile -File "$PSScriptRoot/rehearse.ps1" -Cli $cli -Destination "$Root/$trial"
    if ($LASTEXITCODE -ne 0 -or $line -notcontains "PASS $version blocked,ready,reject plus positive control") {throw "Check $trial"}
    Write-Output "$trial $line"
}
