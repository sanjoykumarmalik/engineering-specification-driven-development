param([switch]$IncludeStarters)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$total = 0
$variants = @('completed')
if ($IncludeStarters) { $variants += 'starter' }
foreach ($number in 41..45) {
    $folder = Join-Path $root "code/chapter-$number"
    foreach ($variant in $variants) {
        foreach ($suite in 'verify','explore') {
            $lines = & pwsh -NoProfile -File "$folder/scripts/$suite.ps1" -Variant $variant
            $exit = $LASTEXITCODE
            $prefix = if ($suite -eq 'explore') { 'explore-' } else { '' }
            $saved = Get-Content -LiteralPath "$folder/expected-output/$prefix$variant.txt"
            if (($lines -join "|") -cne ($saved -join "|")) {
                throw "Observation changed for $number $variant $suite"
            }
            $lastLine = @($lines)[-1]
            if ($lastLine -notmatch '^(Cases|Checks) = ([0-9]+), failures = ([0-9]+)$') {
                throw "No completed checks for $number $variant $suite"
            }
            $checks = [int]$Matches[2]
            $failures = [int]$Matches[3]
            if ($variant -eq 'completed') {
                if ($exit -ne 0 -or $failures -ne 0) { throw "Reference failed in $number" }
                $total += $checks
            } elseif ($exit -ne 1 -or $failures -lt 1) { throw "Unexpected starter in $number" }
        }
    }
    Write-Output "PASS chapter $number"
}
Write-Output "Verified $total reference cases and generated checks."
