param([Parameter(Mandatory=$true)][string]$Destination)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if (Test-Path -LiteralPath $Destination) { throw 'Choose a new directory' }
New-Item -ItemType Directory -Path $Destination | Out-Null
foreach ($item in @('specifications','tests','scripts')) {
    Copy-Item -LiteralPath (Join-Path $root $item) -Destination $Destination -Recurse
}
Copy-Item -LiteralPath (Join-Path $root 'starter') -Destination (Join-Path $Destination 'work') -Recurse
Copy-Item (Join-Path $root '../chapter-23/specifications/product-requirements.md') $Destination
Copy-Item (Join-Path $root '../chapter-24/specifications/architecture.md') $Destination
$file = Join-Path $Destination 'specifications/story.md'
$doc = [IO.File]::ReadAllText($file).Replace('../../chapter-23/specifications/','../').Replace('../../chapter-24/specifications/','../')
[IO.File]::WriteAllText($file,$doc)
$file = Join-Path $Destination 'architecture.md'
[IO.File]::WriteAllText($file,[IO.File]::ReadAllText($file).Replace('../../chapter-23/specifications/',''))
