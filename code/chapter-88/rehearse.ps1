param([Parameter(Mandatory)][string]$Destination)
$ErrorActionPreference = 'Stop'
$report = specify version --json | ConvertFrom-Json
if ($LASTEXITCODE -ne 0 -or $report.cli_version -ne '1.5.1') {throw 'Use Specify 1.5.1'}
if (Test-Path -LiteralPath $Destination) {throw 'Choose a new directory'}
$base = New-Item -ItemType Directory -Path $Destination
$old = $env:SPECIFY_FEATURE
Push-Location $base.FullName
try {
    $env:SPECIFY_FEATURE = $null
    specify init orders --integration claude --script ps --ignore-agent-tools --non-interactive
    if ($LASTEXITCODE) {throw 'Initialization failed'}
    Set-Location orders
    if (!(Test-Path '.claude/skills/speckit-specify/SKILL.md')) {throw 'Missing Claude integration'}
    $bin = '.specify/scripts/powershell'
    function Invoke-Helper([string]$Name) {
        $json = & pwsh -NoProfile -File "$bin/$Name.ps1" @args
        if ($LASTEXITCODE) {throw "$Name failed"}
        return $json | ConvertFrom-Json
    }
    Copy-Item "$PSScriptRoot/constitution.md" .specify/memory/constitution.md -Force
    $core = (Invoke-Helper resolve-template spec-template -Json).TEMPLATE_CONTENT
    if (!$core) {throw 'No template'}
    $overrides = New-Item -ItemType Directory -Path .specify/templates/overrides -Force
    Set-Content "$overrides/spec-template.md" ($core + [Environment]::NewLine + [Environment]::NewLine + (Get-Content "$PSScriptRoot/section.md" -Raw))
    Invoke-Helper create-new-feature -Json -Number 1 -ShortName unpaid-stock 'Return unpaid stock' | Out-Null
    $env:SPECIFY_FEATURE = '001-unpaid-stock'
    $folder = "specs/$env:SPECIFY_FEATURE"
    if (!(Get-Content "$folder/spec.md" -Raw).Contains('## Reservation conservation review')) {throw 'Missing section'}
    Copy-Item "$folder/spec.md" ../generated.md
    Copy-Item "$PSScriptRoot/spec.md" "$folder/spec.md" -Force
    Invoke-Helper setup-plan -Json | Out-Null
    Copy-Item "$PSScriptRoot/plan.md" "$folder/plan.md" -Force
    $template = (Invoke-Helper setup-tasks -Json).TASKS_TEMPLATE_CONTENT
    if (!$template -or (Test-Path "$folder/tasks.md")) {throw 'Task setup drift'}
    foreach ($name in 'tasks.md','payment.md','release.md','Expiry.java') {Copy-Item "$PSScriptRoot/$name" $folder}
    Invoke-Helper check-prerequisites -Json -RequireSpec -RequireTasks -IncludeTasks | Out-Null
    & java "$folder/Expiry.java"
    if ($LASTEXITCODE) {throw 'Schedule check failed'}
    Write-Output 'PASS feature override, task prerequisites and model'
} finally {
    Pop-Location
    $env:SPECIFY_FEATURE = $old
}
