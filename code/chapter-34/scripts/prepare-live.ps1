param([Parameter(Mandatory=$true)][string]$Destination)
$ErrorActionPreference = 'Stop'
if (Test-Path $Destination) { throw 'Use a fresh project folder' }
$temp = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
& "$PSScriptRoot/prepare.ps1" -Destination $temp
try {
    $root = (New-Item -ItemType Directory -Path $Destination).FullName
    Copy-Item "$temp/*.java","$temp/*.ps1","$temp/checks-*","$temp/MAP.md" $root -Recurse
    Copy-Item "$temp/.planning/PROJECT.md" "$root/brief.md"
    Copy-Item "$temp/.planning/REQUIREMENTS.md" "$root/request.md"
} finally {
    Remove-Item -LiteralPath $temp -Recurse -Force
}
