param([Parameter(Mandatory)][string]$Destination)
$ErrorActionPreference='Stop'
if (Test-Path $Destination) { throw 'Use a new review directory' }
$review = (New-Item -Type Directory $Destination).FullName
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$lab = "$code/chapter-48"
Copy-Item "$lab/specifications/cases.md" "$review/cases.md"
Get-FileHash "$review/cases.md","$lab/completed/Snapshot.java" |
    Select-Object Path,Hash | ConvertTo-Json | Set-Content "$review/inputs.json"
$rows = Get-Content "$review/cases.md"
$rows[0,1,2,6] + '| W01 | N/N/4/4/withdrawn/E41 | HIDDEN | Same-site withdrawal |' |
    Set-Content "$review/display.md"
$rows[0,1,3,4,5,7] | Set-Content "$review/refusal.md"
foreach ($file in 'display','refusal','cases') {
    $log = & pwsh -NoProfile -File "$lab/scripts/verify.ps1" -Variant completed -Examples "$review/$file.md"
    if ($LASTEXITCODE -ne 0) {throw "Failed $file"}
    "$file $($log[-1])" | Add-Content "$review/run.txt"
}
$log = & pwsh -NoProfile -File "$lab/scripts/explore.ps1" -Variant completed
if ($LASTEXITCODE -ne 0) {throw 'Matrix failed'}
$log | Add-Content "$review/run.txt"
Get-Content "$review/run.txt"
