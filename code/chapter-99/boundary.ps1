#requires -Version 7.4
param([Parameter(Mandatory)][string]$Trial, [switch]$Containers)
$ErrorActionPreference = 'Stop'
$source = (Resolve-Path -LiteralPath $Trial).Path
$project = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))
try {
    Copy-Item -LiteralPath "$source/pom.xml","$source/src" -Destination $project.FullName -Recurse
    $target = Join-Path $project.FullName 'src/test/java/com/example/orderflow/UpperBoundTest.java'
    [IO.File]::Copy("$PSScriptRoot/UpperBoundTest.java", $target, $false)
    Push-Location $project.FullName
    try {
        $options = @('-B','-ntp','clean','test','-Dtest=UpperBoundTest')
        if ($Containers) { $options += '-Pcontainers' }
        & mvn @options
        if ($LASTEXITCODE) { throw 'Boundary test failed' }
        [xml]$xml = Get-Content -LiteralPath './target/surefire-reports/TEST-com.example.orderflow.UpperBoundTest.xml' -Raw
        $test = @($xml.SelectNodes("/testsuite/testcase[@name='acceptsFiftyAndRefusesFiftyOne']"))
        if ($test.Count -ne 1 -or $test[0].SelectSingleNode('failure|error|skipped')) {
            throw 'Expected one completed boundary example'
        }
        'PASS fifty accepted, fifty-one refused, original purchase preserved'
    } finally { Pop-Location }
} finally { Remove-Item -LiteralPath $project.FullName -Recurse -Force }
