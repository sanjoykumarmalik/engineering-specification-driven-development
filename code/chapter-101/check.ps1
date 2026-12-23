#requires -Version 7.4
[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$Project,
    [Parameter(Mandatory)][string]$Baseline
)
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$root = (Get-Item -LiteralPath $Project).FullName
$source = (Get-Item -LiteralPath $Baseline).FullName
if ($root -eq $source) { throw 'USE_A_COPY' }
$top = git -C $root rev-parse --show-toplevel
if ($LASTEXITCODE -ne 0 -or (Get-Item -LiteralPath $top).FullName -ne $root) {
    throw 'WRONG_ROOT'
}
function Read-WorkshopFile([string]$Relative) {
    $path = Join-Path $root $Relative
    if (!(Test-Path -LiteralPath $path -PathType Leaf)) { throw "MISSING $Relative" }
    Get-Content -LiteralPath $path -Raw -Encoding utf8
}
foreach ($file in @('pom.xml', 'CLAUDE.md', '.gitignore',
        'src/main/java/com/example/orders/OrdersApplication.java',
        'src/main/resources/application.properties')) {
    $from = Get-FileHash -LiteralPath (Join-Path $source $file)
    $to = Get-FileHash -LiteralPath (Join-Path $root $file)
    if ($from.Hash -ne $to.Hash) { throw "BASELINE_CHANGED $file" }
}
$state = Read-WorkshopFile '.specify/init-options.json' | ConvertFrom-Json
if ($state.speckit_version -ne '1.5.1' -or $state.script -ne 'ps' -or
    $state.integration -ne 'claude' -or $state.feature_numbering -ne 'sequential') {
    throw 'WRONG_PROFILE'
}
$skills = 'constitution','specify','clarify','plan','checklist','tasks','analyze','implement','converge'
foreach ($name in $skills) {
    $skill = Read-WorkshopFile ".claude/skills/speckit-$name/SKILL.md"
    if ($skill -cnotmatch "(?m)^name: `"speckit-$name`"\r?$") { throw "WRONG_SKILL $name" }
}
foreach ($file in @('.specify/scripts/powershell/create-new-feature.ps1',
                    '.specify/templates/spec-template.md',
                    '.specify/memory/constitution.md')) {
    if ([string]::IsNullOrWhiteSpace((Read-WorkshopFile $file))) { throw "EMPTY $file" }
}
foreach ($path in @('.specify/feature.json', 'specs')) {
    if (Test-Path -LiteralPath (Join-Path $root $path)) { throw "FEATURE_PRESENT $path" }
}
'READY_FOR_CONSTITUTION | 5 baseline files match | 9 skill names found'
