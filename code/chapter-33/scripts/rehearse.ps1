param([Parameter(Mandatory=$true)][string]$Project)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path $Project).Path
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$temp = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
$custom = Join-Path $temp '_bmad/custom'
$skills = Join-Path $temp '.claude/skills'
function Assert-Observation($condition, $label) {
    if (-not $condition) { throw "Unexpected outcome for $label" }
    Write-Output "PASS $label"
}
function Read-Effective($name, $key) {
    $arguments = @('run', "$temp/_bmad/scripts/resolve_customization.py",
        '--project-root', $temp, '--skill', "$skills/$name", '--no-workspace')
    $check = & uv @arguments --check
    if ($LASTEXITCODE -ne 0) { throw "Schema failure for $name" }
    $report = $check | ConvertFrom-Json
    if (!$report.ok -or $report.warnings.Count) { throw "Inspect overrides for $name" }
    $json = & uv @arguments --key $key
    if ($LASTEXITCODE -ne 0) { throw "Resolution failed for $name" }
    return ($json | ConvertFrom-Json).$key
}
function Read-Sequence {
    $json = & uv run "$temp/_bmad/scripts/list_templates.py" --libraries-of "$skills/bmad-facilitate" "$skills/bmad-facilitate/assets" --project-root $temp --root $skills --template prd
    if ($LASTEXITCODE -ne 0) { throw 'Template lookup failed' }
    $t = ($json | ConvertFrom-Json).templates[0]
    if ($t.order_problems.Count -or $t.removed.Count) { throw 'Inspect template drift' }
    return $t.facilitation_order
}
New-Item -ItemType Directory -Path "$temp/.claude" -Force | Out-Null
try {
    Copy-Item "$root/.claude/skills" $skills -Recurse
    Copy-Item "$root/_bmad" "$temp/_bmad" -Recurse
    if (Get-ChildItem $custom -Force | Where-Object Name -ne '.gitignore') {
        throw 'Choose a clean Chapter 21 workshop without overrides'
    }
    $base = Read-Effective 'bmad-build' 'workflow'
    Assert-Observation ($base.route -eq 'auto' -and $base.review -eq 'quick') 'base workflow'
    Copy-Item "$code/chapter-28/workshop/*.toml" $custom
    $personal = Read-Effective 'bmad-build' 'workflow'
    Assert-Observation ($personal.route -eq 'oneshot' -and $personal.persistent_facts.Count -eq 2) 'personal route and two facts'
    Remove-Item "$custom/bmad-build.user.toml"
    Assert-Observation ((Read-Effective 'bmad-build' 'workflow').route -eq 'full') 'team route'
    Copy-Item "$code/chapter-29/workshop/rules.toml" $custom
    foreach ($role in 'pm','architect','dev') {
        $facts = (Read-Effective "bmad-agent-$role" 'agent').persistent_facts
        $hits = @($facts | Where-Object { $_ -eq 'A rejected transfer leaves the owner and pending recipient unchanged.' })
        Assert-Observation ($hits.Count -eq [int]($role -ne 'dev')) "scope $role"
    }
    $original = @(Read-Sequence)
    $dir = New-Item -ItemType Directory -Path "$custom/facilitate-templates"
    $target = Join-Path $dir.FullName 'prd-north.md'
    Copy-Item "$code/chapter-30/workshop/placement-only.md" $target
    $late = @(Read-Sequence)
    Assert-Observation ($late[-1] -eq 'ownership-evidence') 'placement note alone appends'
    Copy-Item "$code/chapter-30/workshop/prd-north.md" $target -Force
    $merged = @(Read-Sequence)
    $wanted = ($original -join ',').Replace('invariants,','invariants,ownership-evidence,')
    Assert-Observation (($merged -join ',') -eq $wanted -and $merged.Count -eq $original.Count+1) 'full interview order'
    Copy-Item "$code/chapter-31/workshop/bmad-build.toml" $custom -Force
    $build = Read-Effective 'bmad-build' 'workflow'
    $ids = @($build.thorough_lenses.id)
    Assert-Observation ($build.review -eq 'thorough' -and ($ids -join ',') -eq ((@($base.thorough_lenses.id) + 'north-ownership') -join ',')) 'review lens inventory'
    & uv run "$temp/_bmad/scripts/render_skill.py" --project-root $temp --skill "$skills/bmad-build" --require-version 2 | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Rendering failed' }
    $found = Get-ChildItem "$temp/_bmad/render/bmad-build" -Recurse -Filter '*.md' | Select-String 'North ownership reviewer'
    Assert-Observation ($null -ne $found) 'rendered ownership review'
    Remove-Item "$custom/bmad-build.toml","$custom/rules.toml",$target
    $restored = Read-Effective 'bmad-build' 'workflow'
    Assert-Observation (($base | ConvertTo-Json -Depth 30) -ceq ($restored | ConvertTo-Json -Depth 30)) 'workflow rollback'
    Assert-Observation (((Read-Sequence) -join ',') -eq ($original -join ',')) 'template rollback'
} finally {
    Remove-Item -LiteralPath $temp -Recurse -Force
}
