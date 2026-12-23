param([Parameter(Mandatory=$true)][string]$Project)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath $Project).Path
$skill = Join-Path $root '.claude/skills/bmad-agent-pm'
$resolver = Join-Path $root '_bmad/scripts/resolve_customization.py'
$target = Join-Path $root '_bmad/custom/bmad-agent-pm.toml'
$source = Join-Path $PSScriptRoot '../workshop/bmad-agent-pm.toml'
$baseFile = Join-Path $skill 'customize.toml'
$original = (Get-FileHash $baseFile).Hash
$common = @('run', $resolver, '--project-root', $root, '--skill', $skill, '--no-workspace')
function Read-ProductManagerSettings {
    $json = & uv @common --key agent --key workflow
    if ($LASTEXITCODE -ne 0) { throw 'Resolution failed' }
    return ($json -join [Environment]::NewLine | ConvertFrom-Json)
}
if ((Test-Path $target) -or (Test-Path ($target -replace '\.toml$', '.user.toml'))) {
    throw 'Use a disposable project without existing PM overrides.'
}
$before = Read-ProductManagerSettings
if ($before.agent.persistent_facts.Count -ne 0) { throw 'Unexpected initial facts' }
Write-Output 'PASS baseline'
[IO.File]::Copy($source, $target, $false)
try {
    & uv @common --check | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Override validation failed' }
    $active = Read-ProductManagerSettings
    $facts = $active.agent.persistent_facts
    if ($facts.Count -ne 2 -or
        $facts[0] -cne 'At the North desk, displaying a case never establishes ownership.' -or
        $facts[1] -cne 'An offer preserves the current owner until the named recipient accepts.') {
        throw 'Unexpected merged facts'
    }
    Write-Output 'PASS team facts'
} finally {
    Remove-Item -LiteralPath $target
}
$after = Read-ProductManagerSettings
if (($before | ConvertTo-Json -Depth 50) -cne ($after | ConvertTo-Json -Depth 50)) {
    throw 'Baseline was not restored'
}
if ($original -ne (Get-FileHash $baseFile).Hash) { throw 'Default file changed' }
Write-Output 'PASS rollback and unchanged defaults'
