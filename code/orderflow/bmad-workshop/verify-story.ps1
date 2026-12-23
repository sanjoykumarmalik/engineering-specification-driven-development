#requires -Version 7.4
param([Parameter(Mandatory)][ValidateSet('Starter','Candidate')][string]$Stage)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $expected = @('ac1Reserves','ac2RollsBack','ac3LastUnit','ac4OutboxFailure',
        'ownership','validation','unauthenticated','unavailableCatalog','noPersistenceFromApi')
    $fail = if ($Stage -eq 'Starter') { @('ac2RollsBack','ac3LastUnit','unavailableCatalog') } else { @() }
    $reports = 'target/surefire-reports'
    if (Test-Path $reports) { throw 'Run mvn clean first to remove previous reports.' }
    mvn -B -ntp clean verify
    $result = $LASTEXITCODE
    if (($Stage -eq 'Candidate' -and $result -ne 0) -or ($Stage -eq 'Starter' -and $result -ne 1)) {
        throw "Unexpected Maven exit $result"
    }
    $seen = @()
    foreach ($file in Get-ChildItem $reports -Filter 'TEST-*.xml' -File) {
        [xml]$doc = Get-Content $file.FullName -Raw
        foreach ($case in $doc.SelectNodes('/testsuite/testcase')) {
            $name = $case.name
            $suite = if ($name -ceq 'noPersistenceFromApi') { 'ArchitectureTest' } else { 'OrderFlowTest' }
            if ($case.classname -cne "com.example.orderflow.$suite" -or $name -cnotin $expected -or $name -cin $seen) {
                throw "Unexpected case $name"
            }
            if ($case.SelectSingleNode('error|skipped')) { throw "Invalid outcome for $name" }
            $failure = $case.SelectSingleNode('failure')
            if (($null -ne $failure) -ne ($name -cin $fail)) { throw "Unexpected result for $name" }
            if ($failure) { Write-Output "Inspect $name $($failure.message)" }
            $seen += $name
        }
    }
    if ($seen.Count -ne 9) { throw 'Incomplete suite' }
    Write-Output "MATCH $Stage results for all nine methods. Inspect assertions before acceptance."
} finally { Pop-Location }
exit 0
