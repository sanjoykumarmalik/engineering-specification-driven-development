#requires -Version 7.4
param([Parameter(Mandatory)][string]$Project)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath $Project).Path
Push-Location -LiteralPath $root
try {
    $gitRoot = & git rev-parse --show-toplevel
    if ($LASTEXITCODE -ne 0) { throw 'NO_WORKTREE' }
    if ((Resolve-Path -LiteralPath $gitRoot).Path -ne $root) { throw 'WRONG_ROOT' }
    foreach ($name in '.planning','pom.xml','src','target','build.gradle','build.gradle.kts') {
        if (Test-Path -LiteralPath $name) { throw "NOT_FRESH $name" }
    }
    $tool = './.claude/gsd-core/bin/gsd-tools.cjs'
    foreach ($file in $tool,'.claude/commands/gsd-new-project.md',
                      '.claude/gsd-core/workflows/new-project.md','.claude/gsd-core/VERSION') {
        if (!(Test-Path -LiteralPath $file -PathType Leaf)) { throw "MISSING $file" }
    }
    $identity = & node $tool runtime-identity --raw
    if ($LASTEXITCODE -ne 0) { throw 'IDENTITY_PROBE' }
    $runtime = $identity | ConvertFrom-Json
    if ($runtime.packageName -cne '@opengsd/gsd-core' -or $runtime.version -cne '1.25.0' -or
        (Get-Content -Raw .claude/gsd-core/VERSION).Trim() -cne '1.25.0') { throw 'WRONG_RUNTIME' }
    $raw = & node $tool query init.new-project
    if ($LASTEXITCODE -ne 0) { throw 'INIT_QUERY' }
    $probe = $raw | ConvertFrom-Json
    foreach ($key in 'has_git','agents_installed') {
        if ($probe.$key -isnot [bool] -or !$probe.$key) { throw "EXPECTED_TRUE $key" }
    }
    foreach ($key in 'planning_exists','project_exists','has_existing_code',
                      'is_brownfield','in_nested_subdir','needs_codebase_map') {
        if ($probe.$key -isnot [bool] -or $probe.$key) { throw "EXPECTED_FALSE $key" }
    }
    if ($probe.agent_runtime -cne 'claude') { throw 'CHECK_HOST' }
    Write-Output 'PASS local GSD Core 1.25.0 and Claude definitions'
    Write-Output 'PASS workspace ready for greenfield questions'
} finally {
    Pop-Location
}
