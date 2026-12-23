$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$files = foreach ($n in 61..80) {
    $sources = @(Get-ChildItem "$root/code/chapter-$n/completed/*.java")
    if ($sources.Count -ne 1) { throw "Expected one reference class in chapter $n" }
    $sources[0].FullName
}
$temp = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))
try {
    javac -encoding UTF-8 -d $temp.FullName "$root/companion/omissions/Probe.java" @files
    if ($LASTEXITCODE) { throw 'Compilation failed' }
    java -cp $temp.FullName Probe @files
    if ($LASTEXITCODE) { throw 'Omission check failed' }
} finally {
    Remove-Item -LiteralPath $temp.FullName -Recurse -Force
}
