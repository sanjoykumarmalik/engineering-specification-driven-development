param([Parameter(Mandatory)][string]$Destination)
$ErrorActionPreference = 'Stop'
$code = (Resolve-Path "$PSScriptRoot/../..").Path
if (Test-Path $Destination) {throw 'Use a new directory'}
$project = (New-Item -Type Directory $Destination).FullName
$previous = $env:SPECIFY_FEATURE
Push-Location $project
try {
    $env:SPECIFY_FEATURE = $null
    & specify init desk --integration claude --script ps --ignore-agent-tools --non-interactive
    if ($LASTEXITCODE -ne 0) {throw 'Initialization'}
    Set-Location desk
    if (!(Test-Path .claude/skills/speckit-specify/SKILL.md)) {throw 'Claude integration missing'}
    Copy-Item "$code/chapter-56/workshop/constitution.md" .specify/memory/constitution.md -Force
    $bin = '.specify/scripts/powershell'
    function Invoke-Helper {
        $tail = @($args | Select-Object -Skip 1)
        $output = & pwsh -NoProfile -File "$bin/$($args[0]).ps1" @tail
        if ($LASTEXITCODE -ne 0) {throw "Helper $args"}
        return $output | ConvertFrom-Json
    }
    $base = (Invoke-Helper resolve-template spec-template -Json).TEMPLATE_CONTENT
    if (!$base) {throw 'Empty core'}
    $dir = '.specify/templates/overrides'
    New-Item -Type Directory $dir | Out-Null
    $file = "$dir/spec-template.md"
    $section = Get-Content "$code/chapter-58/workshop/section.md" -Raw
    Set-Content $file "$base`n`n$section"
    $custom = (Invoke-Helper resolve-template spec-template -Json).TEMPLATE_CONTENT
    if (!$custom.Contains('## North refusal review')) {throw 'Override ineffective'}
    Invoke-Helper create-new-feature -Json -Number 1 -ShortName owner-scope 'Protect owner reminders' | Out-Null
    $env:SPECIFY_FEATURE = '001-owner-scope'
    $feature = "specs/$env:SPECIFY_FEATURE"
    if (!(Get-Content "$feature/spec.md" -Raw).Contains('## North refusal review')) {throw 'Consumer ignored override'}
    $source = "$code/chapter-57/workshop"
    Copy-Item "$source/spec.md" $feature -Force
    Add-Content "$feature/spec.md" (Get-Content "$code/chapter-58/workshop/answer.md" -Raw)
    Invoke-Helper setup-plan -Json | Out-Null
    Copy-Item "$source/plan.md" $feature -Force
    $tasks = Invoke-Helper setup-tasks -Json
    if (!$tasks.TASKS_TEMPLATE_CONTENT -or (Test-Path "$feature/tasks.md")) {throw 'Unexpected task setup'}
    $missing = & pwsh -NoProfile -File "$bin/check-prerequisites.ps1" -Json -RequireSpec -RequireTasks -IncludeTasks 2>&1
    if ($LASTEXITCODE -eq 0 -or "$missing" -notmatch 'tasks.md') {throw 'Missing-task control'}
    Copy-Item "$source/tasks.md" $feature
    Invoke-Helper check-prerequisites -Json -RequireSpec -RequireTasks -IncludeTasks | Out-Null
    $hash = (Get-FileHash "$feature/spec.md").Hash
    Move-Item $file ../saved-template.md
    $after = (Invoke-Helper resolve-template spec-template -Json).TEMPLATE_CONTENT
    if ($after -cne $base -or (Get-FileHash "$feature/spec.md").Hash -ne $hash) {throw 'Recovery'}
    Write-Output 'PASS override, feature creation, missing tasks, completed prerequisites and restoration'
} finally {
    Pop-Location
    $env:SPECIFY_FEATURE = $previous
}
