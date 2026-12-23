param([Parameter(Mandatory=$true)][string]$Project)
$ErrorActionPreference = 'Stop'
$tool = (Resolve-Path "$Project/.claude/gsd-core/bin/gsd-tools.cjs").Path
$lab = (Resolve-Path "$PSScriptRoot/../../chapter-34/scripts/prepare.ps1").Path
$temp = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
function Assert-North($condition, $name) {
    if (!$condition) { throw "Check failed for $name" }
    Write-Output "PASS $name"
}
function Read-PlanStructure($file) {
    $json = & node $tool verify plan-structure $file
    if ($LASTEXITCODE -ne 0) { throw 'GSD plan validation could not run' }
    return ($json | ConvertFrom-Json)
}
& $lab -Destination $temp -Variant completed
Push-Location $temp
try {
    & git init -q
    if ($LASTEXITCODE -ne 0) { throw 'Local Git initialization failed' }
    $dir = '.planning/phases/01-reminder'
    $one = "$dir/01-01-PLAN.md"
    $two = "$dir/01-02-PLAN.md"
    $setting = & node $tool config-get workflow.plan_bounce_script --raw
    Assert-North ($setting -eq './north-review.sh') 'configured script'
    $index = & node $tool phase-plan-index 1 | ConvertFrom-Json
    Assert-North (($index.plans.wave -join ',') -eq '1,2') 'two waves'
    foreach ($plan in $one,$two) {
        Assert-North ((Read-PlanStructure $plan).valid) "baseline $plan"
    }
    $head = (Get-Content $one -Raw).Split('---')[1]
    $msg = & bash ./north-review.sh $one 2
    Assert-North ($LASTEXITCODE -eq 0 -and $msg -eq 'REFINED') 'first change'
    $digest = (Get-FileHash $one).Hash
    $msg = & bash ./north-review.sh $one 2
    Assert-North ($LASTEXITCODE -eq 0 -and $msg -eq 'UNCHANGED' -and $digest -eq (Get-FileHash $one).Hash) 'repeat is byte stable'
    Assert-North ($head -ceq (Get-Content $one -Raw).Split('---')[1]) 'unchanged front matter'
    Assert-North ((Read-PlanStructure $one).valid) 'refined plan structure'
    $prior = (Get-FileHash $two).Hash
    $msg = & bash ./north-review.sh $two 2
    Assert-North ($LASTEXITCODE -eq 0 -and $msg -eq 'UNCHANGED' -and $prior -eq (Get-FileHash $two).Hash) 'unrelated plan preserved'
    $broken = "$dir/01-03-PLAN.md"
    Copy-Item $one $broken
    Add-Content $broken '<!-- north-review:v2 -->'
    $prior = (Get-FileHash $broken).Hash
    & bash ./north-review.sh $broken 2 2>$null
    Assert-North ($LASTEXITCODE -ne 0 -and $prior -eq (Get-FileHash $broken).Hash) 'conflict rejected without edit'
    $baseline = Get-Content $one -Raw
    $badInputs = @{
        'unsupported format' = $baseline.Replace('requirements: [REM-01]', 'requirements: REM-01')
        'missing section' = $baseline.Replace('</verification>', '')
        'misplaced note' = $baseline.Replace('</verification>', '').Replace('<!-- north-review:v1 -->', "</verification>`n<!-- north-review:v1 -->")
    }
    foreach ($entry in $badInputs.GetEnumerator() | Sort-Object Name) {
        Set-Content $broken $entry.Value -NoNewline -Encoding utf8
        $prior = (Get-FileHash $broken).Hash
        & bash ./north-review.sh $broken 2 2>$null
        Assert-North ($LASTEXITCODE -ne 0 -and $prior -eq (Get-FileHash $broken).Hash) $entry.Key
    }
    Remove-Item $broken
    $status = & node $tool verify phase-completeness 1 | ConvertFrom-Json
    Assert-North ($status.complete -eq $false -and $status.summary_count -eq 0) 'missing summaries detected'
    & pwsh -NoProfile -File ./test-1.ps1 | Out-Null
    Assert-North ($LASTEXITCODE -eq 0) 'time model'
    & pwsh -NoProfile -File ./test-2.ps1 | Out-Null
    Assert-North ($LASTEXITCODE -eq 0) 'ledger and pilot'
} finally {
    Pop-Location
    Remove-Item -LiteralPath $temp -Recurse -Force
}
