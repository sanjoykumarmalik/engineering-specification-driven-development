param([Parameter(Mandatory=$true)][string]$Previous,
      [Parameter(Mandatory=$true)][string]$Candidate)
$ErrorActionPreference = 'Stop'
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$ids = @()
foreach ($project in $Previous,$Candidate) {
    $id = (Get-Content "$project/.claude/gsd-core/VERSION" -Raw).Trim()
    if (!$id -or $ids -contains $id) { throw 'Supply two distinct GSD versions' }
    $ids += $id
    Write-Output "GSD $id"
    foreach ($test in '40/scripts/check-adapter','41/scripts/profile','42/scripts/review-test') {
        $lines = & pwsh -NoProfile -File "$code/chapter-$test.ps1" -Project $project
        if ($LASTEXITCODE -ne 0) { throw "Failure in $test under $id" }
        $label = if ($test.StartsWith("40/")) { "adapter" } else { "contract" }
        $baseline = Get-Content "$code/chapter-$($test.Substring(0,2))/expected-output/$label.txt"
        if (($lines -join "|") -cne ($baseline -join "|")) { throw "Observation drift in $test" }
        Write-Output "PASS $test"
    }
    & pwsh -NoProfile -File "$PSScriptRoot/rollback.ps1" -Project $project
    if ($LASTEXITCODE -ne 0) { throw "Rollback failed under $id" }
}
& pwsh -NoProfile -File "$code/chapter-43/scripts/check-evidence.ps1"
if ($LASTEXITCODE -ne 0) { throw 'Independent evidence failed' }
Write-Output 'PASS bounded comparison only'
