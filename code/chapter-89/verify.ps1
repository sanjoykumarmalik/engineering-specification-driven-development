#requires -Version 7.4
param([switch]$Containers)
$ErrorActionPreference = 'Stop'
$project = (Resolve-Path "$PSScriptRoot/../orderflow/completed").Path
Push-Location $project
try {
    $parameters = @('-B', '-ntp', 'clean', 'verify')
    if ($Containers) { $parameters += '-Pcontainers' }
    & mvn @parameters
    if ($LASTEXITCODE -ne 0) {throw 'MAVEN_FAILED'}
    & "$PSScriptRoot/challenge.ps1" -Reports "$project/target/surefire-reports"
    $jar = Get-Item -LiteralPath "$project/target/orderflow-1.0.0.jar"
    $digest = (Get-FileHash $jar.FullName -Algorithm SHA256).Hash
    Write-Output "CANDIDATE $($jar.Name) SHA256 $digest"
} finally {
    Pop-Location
}
