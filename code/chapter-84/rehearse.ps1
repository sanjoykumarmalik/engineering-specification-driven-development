param([Parameter(Mandatory)][string]$Project)
$ErrorActionPreference = 'Stop'
$source = (Resolve-Path -LiteralPath $Project).Path
$lab = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid())
$skills = "$lab/.claude/skills"
$custom = "$lab/_bmad/custom"
function Assert-Check($ok, $label) {
    if (-not $ok) { throw "Mismatch at $label" }
    Write-Output "PASS $label"
}
function Get-Effective($skill, $key) {
    $arguments = @('run', "$lab/_bmad/scripts/resolve_customization.py",
        '--project-root',$lab,'--skill',"$skills/$skill",'--no-workspace')
    $raw = & uv @arguments --check
    if ($LASTEXITCODE -ne 0) { throw "Schema check failed for $skill" }
    $report = $raw | ConvertFrom-Json
    if (-not $report.ok -or $report.warnings.Count) { throw "Review settings for $skill" }
    $json = & uv @arguments --key $key
    if ($LASTEXITCODE -ne 0) { throw "Resolution failed for $skill" }
    return ($json | ConvertFrom-Json).$key
}
function Get-Review {
    if (Test-Path "$lab/_bmad/render/bmad-build") { Remove-Item -LiteralPath "$lab/_bmad/render/bmad-build" -Recurse -Force }
    & uv run "$lab/_bmad/scripts/render_skill.py" --project-root $lab --skill "$skills/bmad-build" --require-version 2 | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Build render failed' }
    $steps = @(Get-ChildItem "$lab/_bmad/render/bmad-build" -Recurse -Filter 'step-04-review.md')
    if ($steps.Count -ne 1) { throw "Expected one review file, found $($steps.Count)" }
    return [IO.File]::ReadAllText($steps[0].FullName)
}
New-Item -ItemType Directory -Path "$lab/.claude" -Force | Out-Null
try {
    Copy-Item "$source/.claude/skills" $skills -Recurse
    Copy-Item "$source/_bmad" "$lab/_bmad" -Recurse
    if (Get-ChildItem $custom -Force | Where-Object Name -ne '.gitignore') {
        throw 'Choose a disposable clean BMAD installation'
    }
    $before = Get-Effective bmad-build workflow
    $marker = 'OrderFlow reservation witness'
    Assert-Check ($before.review -ceq 'quick' -and $before.route -ceq 'auto' -and
        -not (Get-Review).Contains($marker)) 'clean control'
    Copy-Item "$PSScriptRoot/bmad-build.toml","$PSScriptRoot/rules.toml" $custom
    foreach ($role in 'pm','architect','dev') {
        $agent = Get-Effective "bmad-agent-$role" agent
        $hits = @($agent.persistent_facts | Where-Object { $_ -clike 'FR-3 asks*' })
        Assert-Check ($hits.Count -eq [int]($role -ne 'dev')) "question scope $role"
    }
    $active = Get-Effective bmad-build workflow
    $expected = @($before.thorough_lenses.id) + 'orderflow-stock-v1'
    Assert-Check ($active.route -ceq 'full' -and $active.review -ceq 'thorough' -and
        ($active.thorough_lenses.id -join ',') -ceq ($expected -join ',')) 'review set'
    $step = Get-Review
    Assert-Check ($step.Contains($marker) -and $step.Contains('serializes the decisions')) 'rendered instruction'
    $userFile = "$custom/bmad-build.user.toml"
    Set-Content $userFile -Value @('[workflow]','review = "quick"') -Encoding utf8
    $local = Get-Effective bmad-build workflow
    Assert-Check ($local.review -ceq 'quick' -and $local.thorough_lenses.id -ccontains 'orderflow-stock-v1' -and
        $local.quick_lenses.id -cnotcontains 'orderflow-stock-v1') 'personal bypass reproduced'
    Remove-Item -LiteralPath $userFile
    Assert-Check ((Get-Effective bmad-build workflow).review -ceq 'thorough') 'team review restored'
    Remove-Item -LiteralPath "$custom/bmad-build.toml","$custom/rules.toml"
    $after = Get-Effective bmad-build workflow
    Assert-Check (($before | ConvertTo-Json -Depth 40) -ceq ($after | ConvertTo-Json -Depth 40) -and
        -not (Get-Review).Contains($marker)) 'workflow rollback'
    $agent = Get-Effective bmad-agent-pm agent
    Assert-Check (-not ($agent.persistent_facts -clike 'FR-3 asks*')) 'PM question removed'
} finally {
    Remove-Item -LiteralPath $lab -Recurse -Force
}
