param(
    [ValidateSet('starter','completed','work')][string]$Variant = 'completed',
    [string]$Examples
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if (-not $Examples) { $Examples = Join-Path $root 'specifications/examples.md' }
$outDir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $outDir | Out-Null
try {
    $source = Join-Path $root "$Variant/AddressOrder.java"
    $runner = Join-Path $root 'tests/ExampleRunner.java'
    & javac -encoding UTF-8 -d $outDir $source $runner
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed. Check the JDK and the selected variant.' }
    & java -cp $outDir ExampleRunner $Examples
    $result = $LASTEXITCODE
} finally {
    Remove-Item -LiteralPath $outDir -Recurse -Force
}
exit $result
