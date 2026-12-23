#requires -Version 7.4
param(
    [Parameter(Mandatory)][string]$Destination,
    [Parameter(Mandatory)][ValidateSet('Plan','Foundation','Red','Green','Release')][string]$Step,
    [switch]$Containers
)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$code = Split-Path $PSScriptRoot -Parent
$starter = "$code/orderflow/starter"
$reference = "$code/orderflow/completed"
$pkg = 'src/test/java/com/example/orderflow'
$service = 'src/main/java/com/example/orderflow/application/OrderService.java'
$base = @('pom.xml','src/main/java/com/example/orderflow/OrderFlowApplication.java',
          'src/main/resources/application.properties','src/main/resources/db/migration/V1__schema.sql',
          "$pkg/TestDatabase.java",'src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker')
$root = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Destination)
$stamp = Join-Path $root '.replay-state'
$profile = if ($Containers) { 'containers' } else { 'native' }

function Get-Inputs([string]$stage) {
    $files = @{}
    $blue = Join-Path $PSScriptRoot 'blueprint'
    foreach ($item in Get-ChildItem -LiteralPath $blue -Recurse -File -Force) {
        $files[[IO.Path]::GetRelativePath($blue,$item.FullName).Replace('\','/')] = $item.FullName
    }
    if ($stage -eq 'Foundation') {
        foreach ($path in $base) { $files[$path] = "$starter/$path" }
        $files["$pkg/FoundationTest.java"] = "$PSScriptRoot/FoundationTest.java"
    } elseif ($stage -in 'Red','Green','Release') {
        $from = if ($stage -eq 'Red') { $starter } else { $reference }
        $files['pom.xml'] = "$from/pom.xml"
        foreach ($item in Get-ChildItem -LiteralPath "$from/src" -Recurse -File -Force) {
            $files[[IO.Path]::GetRelativePath($from,$item.FullName).Replace('\','/')] = $item.FullName
        }
        if ($stage -eq 'Release') { $files["$pkg/ReleaseTest.java"] = "$code/chapter-90/ReleaseTest.java" }
    }
    return $files
}
function Confirm-Inputs($expected) {
    if ((Get-Item -LiteralPath $root -Force).LinkType) { throw 'Use a real directory' }
    $seen = 0
    foreach ($entry in Get-ChildItem -LiteralPath $root -Recurse -Force) {
        if ($entry.LinkType) { throw "Unexpected link $entry" }
        if ($entry.PSIsContainer) { continue }
        $path = [IO.Path]::GetRelativePath($root,$entry.FullName).Replace('\','/')
        if ($path -eq '.replay-state' -or $path.StartsWith('target/')) { continue }
        if (!$expected.ContainsKey($path)) { throw "Unexpected file $path. Keep work and choose a fresh trial." }
        if ((Get-FileHash -LiteralPath $entry.FullName).Hash -ne (Get-FileHash -LiteralPath $expected[$path]).Hash) {
            throw "Edited input $path. Keep work and choose a fresh trial."
        }
        $seen++
    }
    if ($seen -ne $expected.Count) { throw 'Missing source or blueprint. Keep this directory for review.' }
}
$next = Get-Inputs $Step
if ($Step -eq 'Plan') {
    if (Test-Path -LiteralPath $root) { throw 'Choose a new directory outside the book' }
    New-Item -ItemType Directory $root | Out-Null
    $old = @{}
} else {
    $previous = @{Foundation='Plan';Red='Foundation';Green='Red';Release='Green'}[$Step]
    $state = (Get-Content -LiteralPath $stamp -Raw).Trim()
    if ($state -ne $previous -and $state -ne "$previous $profile") { throw "Expected $previous with the same build profile" }
    $old = Get-Inputs $previous
    Confirm-Inputs $old
}
foreach ($path in $next.Keys) {
    $out = Join-Path $root $path
    if ($old.ContainsKey($path)) {
        if ((Get-FileHash -LiteralPath $old[$path]).Hash -eq (Get-FileHash -LiteralPath $next[$path]).Hash) { continue }
        if ($Step -ne 'Green' -or $path -ne $service) { throw "Unexpected change $path" }
    }
    [IO.Directory]::CreateDirectory((Split-Path $out -Parent)) | Out-Null
    [IO.File]::Copy($next[$path], $out, $old.ContainsKey($path))
}
if ($Step -eq 'Red') { Remove-Item -LiteralPath "$root/$pkg/FoundationTest.java" }
Confirm-Inputs $next
if ($Step -eq 'Plan') {
    Set-Content -LiteralPath $stamp -Value 'Plan'
    'PASS Plan. Frozen planning example only.'
    exit 0
}
Push-Location $root
try {
    $goal = if ($Step -in 'Foundation','Red') {'test'} else {'verify'}
    $options = @('-B','-ntp','clean',$goal)
    if ($Containers) { $options += '-Pcontainers' }
    & mvn @options
    $status = $LASTEXITCODE
    $reports = Join-Path $root 'target/surefire-reports'
    $actual = @()
    $failed = @()
    foreach ($file in Get-ChildItem -LiteralPath $reports -File -Filter 'TEST-*.xml') {
        [xml]$report = Get-Content -LiteralPath $file.FullName -Raw
        foreach ($case in $report.SelectNodes('/testsuite/testcase')) {
            if ($case.SelectSingleNode('skipped|error')) { throw "Skipped or broken case $($case.name)" }
            $actual += "$($case.classname)#$($case.name)"
            if ($case.SelectSingleNode('failure')) { $failed += $case.name }
        }
    }
    if ($Step -eq 'Foundation') {
        $expected = @('com.example.orderflow.FoundationTest#emptyStoreCanBeMigratedTwice')
    } else {
        $expected = @(Import-Csv "$code/chapter-89/coverage.csv" | ForEach-Object {
            "com.example.orderflow.$($_.suite)#$($_.method)"
        })
        if ($Step -eq 'Release') {
            foreach ($name in 'mixedCart','conflictPreservesPriorWork','repeatedPostIsANewPurchase') {
                $expected += "com.example.orderflow.ReleaseTest#$name"
            }
        }
    }
    if (Compare-Object -ReferenceObject $expected -DifferenceObject $actual -CaseSensitive) { throw 'Test inventory mismatch' }
    if ($Step -eq 'Red') {
        $wanted = @('ac2RollsBack','ac3LastUnit','unavailableCatalog')
        if ($status -ne 1 -or (Compare-Object $wanted $failed -CaseSensitive)) { throw 'Expected exactly three starter assertion failures' }
        'Expected failures detected. Inspect the three assertions before proceeding.'
    } else {
        if ($status -ne 0 -or $failed.Count) { throw "Build failed in $Step" }
        if ($Step -eq 'Green') { & "$code/chapter-89/challenge.ps1" -Reports $reports }
        if ($Step -eq 'Release') {
            (Get-FileHash -LiteralPath 'target/orderflow-1.0.0.jar').Hash
            'HOLD public traffic. Live identity, integration and recovery remain unverified.'
        }
    }
    Confirm-Inputs $next
    Set-Content -LiteralPath $stamp -Value "$Step $profile"
    "PASS $Step $($actual.Count) tests observed"
} finally { Pop-Location }
exit 0
