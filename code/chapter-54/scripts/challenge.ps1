param([Parameter(Mandatory)][string]$Cli,
      [Parameter(Mandatory)][string]$Project)
$ErrorActionPreference = 'Stop'
$exe = (Resolve-Path $Cli).Path
$source = (Resolve-Path "$Project/openspec").Path
$temp = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -Type Directory $temp | Out-Null
Push-Location $temp
try {
    Copy-Item $source . -Recurse
    $file = 'openspec/changes/guard-demo/evidence.txt'
    $valid = Get-Content $file -Raw
    foreach ($case in 'missing','swapped','valid') {
        switch ($case) {
            missing {Move-Item $file saved.txt}
            swapped {Set-Content $file 'R1/B/A R2/C/D'}
            valid {Set-Content $file $valid}
        }
        $log = & pwsh -NoProfile -File "$PSScriptRoot/gate.ps1" -Cli $exe 2>&1
        $exit = $LASTEXITCODE
        $marker = switch ($case) {
            missing {'No register'}
            swapped {'WRONG R1'}
            valid {'REVIEW'}
        }
        if (($exit -eq 0) -ne ($case -eq 'valid') -or "$log" -notmatch $marker) {
            throw "Unexpected $case outcome $log"
        }
        Write-Output "$case $marker"
    }
} finally {
    Pop-Location
    Remove-Item -LiteralPath $temp -Recurse -Force
}
