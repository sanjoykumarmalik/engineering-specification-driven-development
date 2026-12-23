$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$tmp = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $tmp | Out-Null
try {
    $files = 11..15 | ForEach-Object { (Get-ChildItem (Join-Path $root "../chapter-$_/completed/*.java")).FullName }
    & javac -d $tmp $files (Join-Path $root 'tests/Pipeline.java')
    if ($LASTEXITCODE -ne 0) { throw "Compile failed" }
    & java -cp $tmp Pipeline
    if ($LASTEXITCODE -ne 0) { throw "Pipeline failed" }
} finally {
    Remove-Item -LiteralPath $tmp -Recurse -Force
}
