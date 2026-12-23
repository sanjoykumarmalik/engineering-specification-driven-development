param([string]$Project = "$PSScriptRoot/../orderflow/completed")
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$projectRoot = (Resolve-Path -LiteralPath $Project).Path
$copy = (New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))).FullName
function Test-Architecture([bool]$expectFailure) {
    & mvn -B -ntp clean test '-Dtest=ArchitectureTest'
    $result = $LASTEXITCODE
    $report = 'target/surefire-reports/TEST-com.example.orderflow.ArchitectureTest.xml'
    if (-not (Test-Path $report)) { throw 'Missing ArchitectureTest report' }
    [xml]$xml = Get-Content -LiteralPath $report -Raw
    $cases = @($xml.SelectNodes("//testcase[@name='noPersistenceFromApi']"))
    if ($cases.Count -ne 1 -or $cases[0].SelectSingleNode('error|skipped')) {
        throw 'Architecture assertion did not run cleanly'
    }
    $failure = $cases[0].SelectSingleNode('failure')
    if ($expectFailure) {
        if ($result -eq 0 -or -not $failure -or
            $failure.InnerText -notmatch 'DependencyProbe' -or
            $failure.InnerText -notmatch 'StockRepository') {
            throw 'Expected a failure naming the forbidden dependency'
        }
    } elseif ($result -ne 0 -or $failure) {
        throw 'Clean control failed'
    }
}
try {
    Copy-Item -LiteralPath "$projectRoot/pom.xml","$projectRoot/src" -Destination $copy -Recurse
    Push-Location $copy
    try {
        Test-Architecture $false
        $file = 'src/main/java/com/example/orderflow/api/DependencyProbe.java'
        if (Test-Path $file) { throw 'Choose a clean project' }
        @'
package com.example.orderflow.api;

import com.example.orderflow.persistence.StockRepository;

final class DependencyProbe {
    private final StockRepository stock;
    DependencyProbe(StockRepository stock) { this.stock = stock; }
}
'@ | Set-Content -LiteralPath $file -Encoding utf8
        Test-Architecture $true
        Remove-Item -LiteralPath $file
        Test-Architecture $false
        Write-Output 'PASS clean, forbidden dependency detected, clean again'
    } finally { Pop-Location }
} finally {
    Remove-Item -LiteralPath $copy -Recurse -Force
}
