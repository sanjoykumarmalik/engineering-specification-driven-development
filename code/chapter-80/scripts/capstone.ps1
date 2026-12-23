param([string]$Cli)
$ErrorActionPreference='Stop'
$code=(Resolve-Path "$PSScriptRoot/../..").Path
$temp=Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -Type Directory $temp | Out-Null
try {
    $files=@("$code/chapter-53/completed/WitnessCheck.java",
        "$code/chapter-74/workshop/Kernel.java",
        "$code/chapter-77/workshop/Bridge.java")
    & javac -encoding UTF-8 -d $temp @files
    if ($LASTEXITCODE) { throw 'Compilation' }
    foreach ($file in Get-ChildItem "$code/chapter-77/workshop" -Filter *.md) {
        if ($file.Name -eq 'review.md') {continue}
        $out=& java -cp $temp Bridge $file.FullName
        $expected=if ($file.Name -eq 'reversed.md') {'WRONG R1'} else {'MATCH'}
        if ($out[-1] -ne $expected -or ($LASTEXITCODE -eq 0) -ne ($expected -eq 'MATCH')) {throw $file.Name}
        Write-Output "$($file.Name) $expected"
    }
    foreach ($i in 59,60) {
        & pwsh -NoProfile -File "$code/chapter-$i/scripts/compose.ps1"
        if ($LASTEXITCODE) {throw "Composition $i"}
    }
    foreach ($row in Get-Content "$code/chapter-80/workshop/scenarios.tsv") {
        $p=$row.Split("`t")
        $events=$p[0].Split(' ')
        $result=& java -cp $temp Kernel "$code/chapter-80/workshop/policy.tsv" IDEA @events
        if ($result -cne $p[1] -or ($LASTEXITCODE -eq 0) -ne ($p[1] -ne 'INVALID')) {throw $row}
        Write-Output "Launch $result"
    }
    if ($Cli) {
        & pwsh -NoProfile -File "$code/chapter-55/scripts/rehearse.ps1" -Cli $Cli -Destination "$temp/guard"
        if ($LASTEXITCODE) {throw 'OpenSpec integration'}
    }
} finally { Remove-Item -LiteralPath $temp -Recurse -Force }
