param([ValidateSet('starter','completed')][string]$SnapshotVersion='completed')
$ErrorActionPreference='Stop'
$lab = (Resolve-Path "$PSScriptRoot/..").Path
$out = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -Type Directory $out | Out-Null
try {
    & javac -d $out "$lab/../chapter-48/$SnapshotVersion/Snapshot.java" "$lab/completed/Boundary.java" "$lab/workshop/Desk.java"
    if ($LASTEXITCODE -ne 0) {throw 'Compilation failed'}
    & java -cp $out Desk
    if ($LASTEXITCODE -ne 0) {exit 1}
} finally {
    Remove-Item -LiteralPath $out -Recurse -Force
}
