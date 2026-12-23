param([ValidateSet('starter','completed','work')][string]$Variant = 'completed')
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$outDir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $outDir | Out-Null
try {
    $source = Join-Path $root "$Variant\CancellationPolicy.java"
    $checks = Join-Path $root 'tests\PolicyChecks.java'
    & javac -d $outDir $source $checks
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed. Check the JDK and source files.' }
    & java -cp $outDir PolicyChecks
    $result = $LASTEXITCODE
} finally {
    Remove-Item -LiteralPath $outDir -Recurse -Force
}
exit $result
