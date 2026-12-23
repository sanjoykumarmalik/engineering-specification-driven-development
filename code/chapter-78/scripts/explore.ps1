param([ValidateSet("starter","completed","work")][string]$Variant = "completed")
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$classes = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $classes | Out-Null
try {
    $source = Join-Path $root "$Variant/FrameworkRelease.java"
    & javac -encoding UTF-8 -d $classes $source (Join-Path $root "tests/Explore.java")
    if ($LASTEXITCODE -ne 0) { throw "Check JDK 21 and the selected source file." }
    & java -cp $classes Explore
    $result = $LASTEXITCODE
} finally {
    Remove-Item -LiteralPath $classes -Recurse -Force
}
exit $result
