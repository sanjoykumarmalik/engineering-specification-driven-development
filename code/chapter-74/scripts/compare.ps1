$ErrorActionPreference='Stop'
$lab=(Resolve-Path "$PSScriptRoot/..").Path
$temp=Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -Type Directory $temp | Out-Null
try {
    & javac -d $temp "$lab/workshop/Kernel.java" "$lab/workshop/Compare.java"
    if ($LASTEXITCODE) {throw 'Compile failed'}
    & java -cp $temp Compare (Split-Path $lab)
    if ($LASTEXITCODE) {throw 'Comparison failed'}
} finally {Remove-Item -LiteralPath $temp -Recurse -Force}
