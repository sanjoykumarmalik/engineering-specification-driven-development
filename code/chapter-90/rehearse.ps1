param([Parameter(Mandatory)][string]$Destination, [switch]$Containers)
$ErrorActionPreference = 'Stop'
$source = (Resolve-Path "$PSScriptRoot/../orderflow/completed").Path
if (Test-Path -LiteralPath $Destination) { throw 'Choose a new destination' }
$project = (New-Item -ItemType Directory -Path $Destination).FullName
Copy-Item "$source/pom.xml" $project
Copy-Item "$source/src" $project -Recurse
Copy-Item "$PSScriptRoot/ReleaseTest.java" "$project/src/test/java/com/example/orderflow/"
Push-Location $project
try {
    $options = @('clean','verify')
    if ($Containers) { $options += '-Pcontainers' }
    mvn @options
    if ($LASTEXITCODE -ne 0) { throw 'Build failed. Retain the reports for diagnosis.' }
    $expected = @('mixedCart','conflictPreservesPriorWork','repeatedPostIsANewPurchase')
    [xml]$report = Get-Content 'target/surefire-reports/TEST-com.example.orderflow.ReleaseTest.xml' -Raw
    $suite = $report.testsuite
    if ($suite.tests -ne '3' -or $suite.errors -ne '0' -or $suite.failures -ne '0' -or $suite.skipped -ne '0') {
        throw 'Incomplete or failing release suite'
    }
    if (Compare-Object $expected @($suite.testcase.name)) { throw 'Unexpected release cases' }
    (Get-FileHash 'target/orderflow-1.0.0.jar' -Algorithm SHA256).Hash
    Write-Output 'PASS local rehearsal. HOLD external traffic.'
} finally {
    Pop-Location
}
