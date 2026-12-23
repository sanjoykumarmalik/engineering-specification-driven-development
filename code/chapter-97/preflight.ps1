#requires -Version 7.4
param(
    [Parameter(Mandatory)][string]$Cli,
    [Parameter(Mandatory)][string]$Project
)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$exe = (Resolve-Path -LiteralPath $Cli).Path
$root = (Resolve-Path -LiteralPath $Project).Path

function Read-OpenSpecValue {
    $lines = & $exe @args
    if ($LASTEXITCODE -ne 0) { throw "CLI_FAILED $args" }
    $lines -join [Environment]::NewLine
}
function Assert-LocalRoot($value) {
    if (!$value.root.path -or $value.root.source -cne 'nearest') { throw 'UNEXPECTED_ROOT' }
    $path = (Resolve-Path -LiteralPath $value.root.path).Path
    if (![string]::Equals($path,$root,[StringComparison]::OrdinalIgnoreCase)) { throw 'OTHER_PROJECT' }
}

Push-Location -LiteralPath $root
try {
    $top = git rev-parse --show-toplevel
    if ($LASTEXITCODE) { throw 'NO_GIT' }
    if ((Resolve-Path -LiteralPath $top).Path -ne $root) { throw 'WRONG_GIT_ROOT' }
    if ((Read-OpenSpecValue --version).Trim() -cne '2.4.1') { throw 'WRONG_VERSION' }
    foreach ($name in 'pom.xml','src','target','build.gradle','build.gradle.kts') {
        if (Test-Path -LiteralPath $name) { throw "APPLICATION_PRESENT $name" }
    }
    $cfg = Get-Content -LiteralPath 'openspec/config.yaml' -Raw
    if ($cfg -cnotmatch '(?m)^schema: spec-driven\s*$' -or
        $cfg -cnotmatch '(?m)^skillsScope: project\s*$') { throw 'CHECK_CONFIG' }
    foreach ($skill in 'openspec','openspec-explore','openspec-propose','openspec-update-change',
                         'openspec-apply-change','openspec-sync-specs','openspec-archive-change') {
        $source = ".agents/skills/$skill/SKILL.md"
        $claude = ".claude/skills/$skill/SKILL.md"
        if (!(Test-Path -LiteralPath $source -PathType Leaf) -or
            !(Test-Path -LiteralPath $claude -PathType Leaf)) { throw "MISSING_SKILL $skill" }
        if ((Get-FileHash -LiteralPath $source).Hash -ne (Get-FileHash -LiteralPath $claude).Hash) {
            throw "DIFFERENT_SKILL $skill"
        }
    }
    'PASS local tool, Git root and seven skill pairs'
    $changes = Read-OpenSpecValue list --json | ConvertFrom-Json
    $specs = Read-OpenSpecValue list --specs --json | ConvertFrom-Json
    Assert-LocalRoot $changes
    Assert-LocalRoot $specs
    if ($changes.changes -isnot [array] -or $specs.specs -isnot [array]) { throw 'LIST_FORMAT' }
    if ($changes.changes.Count -or $specs.specs.Count) { throw 'WORK_ALREADY_PRESENT' }
    $schemas = @(Read-OpenSpecValue schemas --json | ConvertFrom-Json |
        Where-Object { $_.name -ceq 'spec-driven' })
    if ($schemas.Count -ne 1 -or $schemas[0].source -cne 'package' -or
        ($schemas[0].artifacts -join ',') -cne 'proposal,specs,design,tasks') { throw 'CHECK_SCHEMA' }
    'PASS local root, empty lists and packaged spec-driven schema'
} finally { Pop-Location }
