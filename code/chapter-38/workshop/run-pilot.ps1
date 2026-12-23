$ErrorActionPreference = 'Stop'
$out = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $out | Out-Null
try {
    & javac -encoding UTF-8 -d $out "$PSScriptRoot/ReminderWindow.java" "$PSScriptRoot/ReminderLedger.java" "$PSScriptRoot/Pilot.java"
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    & java -cp $out Pilot
    if ($LASTEXITCODE -ne 0) { throw 'Pilot failed' }
} finally {
    Remove-Item -LiteralPath $out -Recurse -Force
}
