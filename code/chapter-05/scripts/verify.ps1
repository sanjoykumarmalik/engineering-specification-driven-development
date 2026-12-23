param([ValidateSet('starter','completed','work')][string]$Variant = 'completed', [string]$Trace)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if (-not $Trace) { $Trace = Join-Path $root "specifications/trace.md" }
$outDir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $outDir | Out-Null
try {
    $source = Join-Path $root "$Variant\PrinterAdapter.java"
    $checks = Join-Path $root 'tests\TraceChecks.java'
    & javac -d $outDir $source $checks (Join-Path $root "LabelGate.java")
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed. Check the JDK and source files.' }
    & java -cp $outDir TraceChecks $Trace
    $result = $LASTEXITCODE
} finally {
    Remove-Item -LiteralPath $outDir -Recurse -Force
}
exit $result
