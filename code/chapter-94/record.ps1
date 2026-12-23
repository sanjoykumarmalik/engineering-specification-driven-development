#requires -Version 7.4
param(
    [Parameter(Mandatory)][string]$Trial,
    [Parameter(Mandatory)][ValidateSet('Red','Green')][string]$Stage,
    [Parameter(Mandatory)][string]$Folder
)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath $Trial).Path
$folderPath = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Folder)
$relative = [IO.Path]::GetRelativePath($root, $folderPath).Replace('\','/')
if (!($relative.StartsWith('../') -or [IO.Path]::IsPathRooted($relative))) {
    throw 'Choose a separate review folder outside the replay'
}
$state = (Get-Content "$root/.replay-state" -Raw).Trim()
if ($state -cnotmatch "^$Stage (native|containers)$") { throw "Expected completed step $Stage" }
$profileName = $Matches[1]
$files = @{}
$items = @(Get-Item "$root/pom.xml") + @(Get-ChildItem "$root/src" -File -Recurse -Force)
foreach ($file in $items) {
    $key = [IO.Path]::GetRelativePath($root, $file.FullName).Replace('\','/')
    $files[$key] = (Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash
}
$outcomes = @{}
foreach ($xml in Get-ChildItem "$root/target/surefire-reports" -Filter 'TEST-*.xml' -File) {
    [xml]$doc = Get-Content -Raw -LiteralPath $xml.FullName
    foreach ($test in $doc.SelectNodes('/testsuite/testcase')) {
        if ($test.SelectSingleNode('skipped|error')) { throw 'Incomplete test' }
        $identity = $test.GetAttribute('classname') + '#' + $test.GetAttribute('name')
        if ($outcomes.ContainsKey($identity)) { throw "Duplicate $identity" }
        $outcomes[$identity] = if ($test.SelectSingleNode('failure')) { 'FAIL' } else { 'PASS' }
    }
}
if ($outcomes.Count -ne 9) { throw 'Expected the nine-test exercise' }
$failures = @($outcomes.Keys | Where-Object { $outcomes[$_] -eq 'FAIL' })
if ($Stage -eq 'Red') {
    $expected = @('ac2RollsBack','ac3LastUnit','unavailableCatalog') |
        ForEach-Object { "com.example.orderflow.OrderFlowTest#$_" }
    if (Compare-Object $expected $failures -CaseSensitive) { throw 'Unexpected red evidence' }
    New-Item -ItemType Directory -Path $folderPath | Out-Null
} else {
    if ($failures.Count) { throw 'Unexpected green evidence' }
    $old = Get-Content "$folderPath/Red.json" -Raw | ConvertFrom-Json -AsHashtable
    if ($old.profile -cne $profileName) { throw 'Profile changed' }
    if (Compare-Object @($old.tests.Keys) @($outcomes.Keys) -CaseSensitive) { throw 'Test names changed' }
    if (Compare-Object @($old.inputs.Keys) @($files.Keys) -CaseSensitive) { throw 'File list changed' }
    $diff = @($files.Keys | Where-Object { $files[$_] -cne $old.inputs[$_] })
    if ($diff.Count -ne 1 -or $diff[0] -cne 'src/main/java/com/example/orderflow/application/OrderService.java') {
        throw 'Expected exactly one changed service file'
    }
}
$snapshot = [ordered]@{stage=$Stage; profile=$profileName; inputs=$files; tests=$outcomes}
$snapshot | ConvertTo-Json -Depth 4 | Out-File -FilePath "$folderPath/$Stage.json" -NoClobber
foreach ($item in $outcomes.Keys | Sort-Object) { "$($outcomes[$item]) $item" }
"RECORDED $Stage"
