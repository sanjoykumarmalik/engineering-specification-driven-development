param([Parameter(Mandatory=$true)][string]$Destination,
      [ValidateSet('starter','completed')][string]$Variant = 'starter')
$ErrorActionPreference = 'Stop'
$c = (Resolve-Path "$PSScriptRoot/../..").Path
if (Test-Path -LiteralPath $Destination) { throw 'Use a new destination' }
$root = (New-Item -ItemType Directory -Path $Destination).FullName
$phase = "$root/.planning/phases/01-reminder"
New-Item -ItemType Directory -Path $phase -Force | Out-Null
Copy-Item "$c/chapter-34/workshop/MAP.md" $root
Copy-Item "$c/chapter-35/workshop/*" "$root/.planning"
Copy-Item "$c/chapter-36/workshop/*","$c/chapter-37/workshop/*" $phase
Copy-Item "$c/chapter-38/workshop/*" $root
Copy-Item "$c/chapter-39/workshop/01-UAT.md" "$root/acceptance-worksheet.md"
Copy-Item "$c/chapter-40/workshop/config.json" "$root/.planning"
Copy-Item "$c/chapter-40/workshop/north-review.*" $root
foreach ($i in 1,2) {
    $n = 34 + 2*$i
    $lab = "$c/chapter-$n"
    Copy-Item "$lab/$Variant/*.java" $root
    $checks = New-Item -ItemType Directory -Path "$root/checks-$i"
    Copy-Item "$lab/tests/Checks.java","$lab/specifications/cases.md" $checks.FullName
    $file = (Get-ChildItem "$lab/$Variant/*.java").Name
    $script = [IO.File]::ReadAllText("$lab/scripts/verify.ps1")
    $script = $script.Replace('Split-Path -Parent $PSScriptRoot','$PSScriptRoot')
    $script = $script.Replace('$Variant/','').Replace('tests/',"checks-$i/").Replace('specifications/',"checks-$i/")
    $script = $script.Replace('[ValidateSet("starter","completed","work")][string]$Variant = "completed", ','')
    if ($i -eq 2) { $script = $script.Replace('exit $result','if ($result -eq 0) { & "$PSScriptRoot/run-pilot.ps1" }' + [Environment]::NewLine + 'exit $result') }
    [IO.File]::WriteAllText("$root/test-$i.ps1",$script)
}
