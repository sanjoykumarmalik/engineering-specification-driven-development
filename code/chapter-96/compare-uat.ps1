#requires -Version 7.4
param([Parameter(Mandatory)][string]$Project)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$core = (Resolve-Path "$Project/.claude/gsd-core").Path
if ((Get-Content "$core/VERSION" -Raw).Trim() -ne '1.25.0') { throw 'Use the pinned GSD Core 1.25.0 lab' }
$tool = Join-Path $core 'bin/gsd-tools.cjs'
$expected = @('1|Successful training purchase','2|Second submission','3|Identity integration')
$example = (Get-Content -Raw "$PSScriptRoot/03-UAT.md").Replace("`r`n","`n")
$header = $example.Replace('status: partial','status: complete')
$complete = $header -replace '(?s)## Current Test.*?## Tests',"## Current Test`n`n[testing complete]`n`n## Tests"
$complete = $complete -replace '(?s)result: blocked.*?## Summary',"result: pass`n`n## Summary"
$complete = $complete.Replace('passed: 2','passed: 3').Replace('blocked: 1','blocked: 0')
$short = $complete -replace '(?s)### 3\. Identity integration.*?## Summary','## Summary'
$short = $short.Replace('total: 3','total: 2').Replace('passed: 3','passed: 2')
$dir = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))
function Test-Example([string]$name,[string]$content,[bool]$pass,[bool]$covered) {
    Set-Content -LiteralPath '.planning/phases/03-release/03-UAT.md' -Value $content -Encoding utf8
    $raw = & node $tool phase uat-passed 3
    $code = $LASTEXITCODE
    $answer = $raw | ConvertFrom-Json
    if ($answer.passed -isnot [bool] -or $answer.passed -ne $pass -or $code -ne [int](!$pass)) {
        throw "Unexpected GSD result for $name. Inspect the version and fixture."
    }
    $names = @($answer.checks | ForEach-Object { "$($_.test)|$($_.name)" })
    $match = !(Compare-Object -ReferenceObject $expected -DifferenceObject $names -CaseSensitive)
    if ($match -ne $covered) { throw "Unexpected inventory for $name" }
    if (!$pass -and $answer.checks[2].result -ne 'blocked') { throw 'Wrong failure cause' }
    "$name gsd=$pass inventory=$match"
}
try {
    Push-Location $dir.FullName
    try {
        git init -q
        if ($LASTEXITCODE) { throw 'Temporary Git project unavailable' }
        New-Item -Type Directory '.planning/phases/03-release' -Force | Out-Null
        Test-Example 'blocked' $example $false $true
        Test-Example 'header-only' $header $false $true
        Test-Example 'complete-example' $complete $true $true
        Test-Example 'omitted-example' $short $true $false
        'PASS four synthetic comparisons. No live approval.'
    } finally { Pop-Location }
} finally { Remove-Item -LiteralPath $dir.FullName -Recurse -Force }
