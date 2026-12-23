param([ValidateSet('starter','completed','work')][string]$Variant = 'completed', [string]$Examples)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if (-not $Examples) { $Examples = Join-Path $root "specifications/examples.md" }
$outDir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $outDir | Out-Null
try {
    $source = Join-Path $root "$Variant\HoldPolicy.java"
    $checks = Join-Path $root 'tests\ExampleChecks.java'
    & javac -d $outDir $source $checks
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed. Check the JDK and source files.' }
    & java -cp $outDir ExampleChecks $Examples
    $result = $LASTEXITCODE
} finally {
    Remove-Item -LiteralPath $outDir -Recurse -Force
}
exit $result
