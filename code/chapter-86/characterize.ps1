param([string]$Project = "$PSScriptRoot/../orderflow/completed", [switch]$Containers)
$ErrorActionPreference = 'Stop'
$source = (Resolve-Path -LiteralPath $Project).Path
$copy = (New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))).FullName
try {
    Copy-Item -LiteralPath "$source/pom.xml","$source/src" -Destination $copy -Recurse
    $target = "$copy/src/test/java/com/example/orderflow/RetryBaselineTest.java"
    [IO.File]::Copy("$PSScriptRoot/RetryBaselineTest.java", $target, $false)
    Push-Location $copy
    try {
        $arguments = @('-B','-ntp','clean','test','-Dtest=RetryBaselineTest')
        if ($Containers) { $arguments += '-Pcontainers' }
        & mvn @arguments
        if ($LASTEXITCODE -ne 0) { throw 'Baseline request test failed' }
        [xml]$report = Get-Content ./target/surefire-reports/TEST-com.example.orderflow.RetryBaselineTest.xml -Raw
        $cases = @($report.SelectNodes("//testcase[@name='repeatedHeaderStillCreatesTwoOrders']"))
        if ($cases.Count -ne 1 -or $cases[0].SelectSingleNode('failure|skipped|error')) {
            throw 'Baseline case absent or incomplete'
        }
        'OBSERVED two orders, two stock decrements, two creation events'
    } finally { Pop-Location }
} finally {
    Remove-Item -LiteralPath $copy -Recurse -Force
}
