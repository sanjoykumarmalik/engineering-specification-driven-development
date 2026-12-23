param([ValidateSet("starter","completed","work")][string]$Variant = "completed")
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$outDir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $outDir | Out-Null
try {
    $source = Join-Path $root "$Variant\Escalation.java"
    $checks = Join-Path $root 'tests\OrderingChecks.java'
    & javac -d $outDir $source $checks (Join-Path $root "HoldPolicy.java") (Join-Path $root "Roster.java") (Join-Path $root "Inbox.java")
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed. Check the JDK and source files.' }
    & java -cp $outDir OrderingChecks
    $result = $LASTEXITCODE
} finally {
    Remove-Item -LiteralPath $outDir -Recurse -Force
}
exit $result
