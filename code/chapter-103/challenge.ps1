#requires -Version 7.4
param([switch]$Containers)
$ErrorActionPreference = 'Stop'
# Read expected nonzero Maven status explicitly for the second build.
$PSNativeCommandUseErrorActionPreference = $false
$source = (Resolve-Path -LiteralPath "$PSScriptRoot/../speckit-orders/feature-001").Path
$trial = [IO.Directory]::CreateTempSubdirectory('order-check-').FullName
function Invoke-ExactCheck([bool]$ExpectFailure) {
    $options = @('-B','-ntp','clean','test','-Dtest=ExactMatchTest')
    if ($Containers) { $options += '-Pcontainers' }
    & mvn @options
    $buildResult = $LASTEXITCODE
    [xml]$xml = Get-Content -LiteralPath './target/surefire-reports/TEST-com.example.orders.ExactMatchTest.xml' -Raw
    $cases = $xml.SelectNodes('/testsuite/testcase')
    if ($cases.Count -ne 1 -or $cases[0].GetAttribute('name') -ne 'exactCustomerAndOriginalLines' -or
        $cases[0].SelectSingleNode('error|skipped')) {
        throw 'Expected one executed example, without errors or skips.'
    }
    $failure = $cases[0].SelectSingleNode('failure')
    if (!$ExpectFailure) {
        if ($buildResult -ne 0 -or $failure) { throw 'The reference example failed.' }
        'PASS exact match and line order'
    } else {
        if ($buildResult -eq 0 -or !$failure -or
            $failure.GetAttribute('message') -notmatch '(?s)C1 must exclude C10.*expected: 1.*but was: 2') {
            throw 'Expected only the assertion that C1 returned two orders.'
        }
        'DETECTED C1 leaked C10 in the modified copy'
    }
}
try {
    Copy-Item -LiteralPath "$source/pom.xml","$source/src" -Destination $trial -Recurse
    [IO.File]::Copy("$PSScriptRoot/ExactMatchTest.java", "$trial/src/test/java/com/example/orders/ExactMatchTest.java", $false)
    Push-Location $trial
    try {
        Invoke-ExactCheck $false
        $before = 'findByCustomerIdOrderByIdAsc'
        $after = 'findByCustomerIdStartingWithOrderByIdAsc'
        foreach ($name in 'OrderRepository','OrderService') {
            $file = "$trial/src/main/java/com/example/orders/$name.java"
            $text = [IO.File]::ReadAllText($file)
            if ([regex]::Matches($text,$before).Count -ne 1) { throw "Unexpected query in $name" }
            [IO.File]::WriteAllText($file,$text.Replace($before,$after))
        }
        Invoke-ExactCheck $true
    } finally { Pop-Location }
} finally { Remove-Item -LiteralPath $trial -Recurse -Force }
exit 0
