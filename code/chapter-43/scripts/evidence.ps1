param([Parameter(Mandatory=$true)][string]$Candidate,
      [Parameter(Mandatory=$true)][string]$Report)
$ErrorActionPreference = 'Stop'
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$src = (Resolve-Path $Candidate).Path
$out = [IO.Path]::GetFullPath($Report, (Get-Location).Path)
if (Test-Path $out) { throw 'Choose a new report path' }
$work = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
function Get-SetId([string[]]$Files) {
    $entries = foreach ($file in $Files) {
        $digest = (Get-FileHash -LiteralPath "$work/$file" -Algorithm SHA256).Hash
        "$file=$digest"
    }
    $bytes = [Text.Encoding]::UTF8.GetBytes(($entries -join "|"))
    return [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes))
}
function Invoke-NorthSuite([string]$Name,[string]$Script,[string]$Expected) {
    $lines = & pwsh -NoProfile -File "$work/$Script"
    $exitCode = $LASTEXITCODE
    $actual = ($lines -join "`n").Trim()
    $ok = ($exitCode -eq 0 -and $actual -ceq $Expected)
    return [ordered]@{suite=$Name; passed=$ok; exitCode=$exitCode; output=$actual}
}
& "$code/chapter-34/scripts/prepare.ps1" -Destination $work
try {
    $inputs = @('ReminderWindow.java','ReminderLedger.java')
    foreach ($file in $inputs) { Copy-Item -LiteralPath "$src/$file" -Destination $work -Force }
    $policy = @('checks-1/cases.md','checks-1/Checks.java','checks-2/cases.md',
        'checks-2/Checks.java','Pilot.java','test-1.ps1','test-2.ps1','run-pilot.ps1','evidence.ps1')
    Copy-Item -LiteralPath $PSCommandPath -Destination "$work/evidence.ps1"
    $candidateId = Get-SetId $inputs
    $policyId = Get-SetId $policy
    $cases = ((1..8 | ForEach-Object { 'PASS C{0:D2}' -f $_ }) -join "`n") + "`nCases = 8, failures = 0"
    $pilot = '[WAIT, SHOW-M, SEEN, CLOSED, SHOW-M, CLOSED, SHOW-A]'
    $observations = @(
        Invoke-NorthSuite 'timer' 'test-1.ps1' $cases
        Invoke-NorthSuite 'ledger' 'test-2.ps1' "$cases`n$pilot"
        Invoke-NorthSuite 'pilot' 'run-pilot.ps1' $pilot
    )
    if ($candidateId -ne (Get-SetId $inputs) -or $policyId -ne (Get-SetId $policy)) {
        throw 'Compared files changed during execution'
    }
    $reportData = [ordered]@{candidate=$candidateId; policy=$policyId
        java=(& java --version | Select-Object -First 1); powershell=$PSVersionTable.PSVersion.ToString()
        observations=$observations}
    $body = $reportData | ConvertTo-Json -Depth 6
    $stream = [IO.File]::Open($out, [IO.FileMode]::CreateNew)
    try {
        $bytes = [Text.Encoding]::UTF8.GetBytes($body)
        $stream.Write($bytes,0,$bytes.Length)
    } finally { $stream.Dispose() }
    if ($observations.passed -contains $false) { exit 1 }
} finally {
    Remove-Item -LiteralPath $work -Recurse -Force
}
