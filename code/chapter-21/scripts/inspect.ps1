param([string]$Project = ".")
$ErrorActionPreference = 'Stop'
$expected = @('bmad','bmod-core-tools','bmod-method','bmad-project-context','bmad-agent-pm','bmad-agent-architect','bmad-agent-po','bmad-build','bmad-code-review')
$failed = 0
foreach ($item in $expected) {
    $file = Join-Path $Project ".claude/skills/$item/SKILL.md"
    if (Test-Path -LiteralPath $file -PathType Leaf) { Write-Output "PRESENT $item" }
    else { Write-Output "MISSING $item"; $failed++ }
}
foreach ($item in @('_bmad/config.toml','_bmad/scripts/render_skill.py','_bmad/scripts/resolve_customization.py')) {
    if (Test-Path -LiteralPath (Join-Path $Project $item) -PathType Leaf) { Write-Output "PRESENT $item" }
    else { Write-Output "MISSING $item"; $failed++ }
}
if ($failed) { exit 1 }
