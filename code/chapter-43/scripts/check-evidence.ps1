$ErrorActionPreference = 'Stop'
$root = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $root | Out-Null
try {
    foreach ($v in 'starter','completed') {
        & "$PSScriptRoot/../../chapter-34/scripts/prepare.ps1" -Destination "$root/$v" -Variant $v
        Set-Content "$root/$v/test-1.ps1" 'exit 0'
        & pwsh -NoProfile -File "$PSScriptRoot/evidence.ps1" -Candidate "$root/$v" -Report "$root/$v.json" 2> "$root/$v-errors.txt"
        if ($LASTEXITCODE -ne [int]($v -eq 'starter')) { throw "Unexpected status for $v" }
    }
    $before = Get-Content "$root/starter.json" -Raw | ConvertFrom-Json
    $after = Get-Content "$root/completed.json" -Raw | ConvertFrom-Json
    if ($before.candidate -eq $after.candidate -or $before.policy -ne $after.policy) { throw 'Identity error' }
    if ($before.observations.passed -contains $true) { throw 'Starter accepted' }
    if (($after.observations.suite -join ',') -ne 'timer,ledger,pilot' -or
        $after.observations.passed -contains $false) { throw 'Reference rejected' }
    Write-Output 'PASS independent runner, distinct candidates, same policy, three current results'
} finally {
    Remove-Item -LiteralPath $root -Recurse -Force
}
