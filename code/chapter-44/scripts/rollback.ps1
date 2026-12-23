param([Parameter(Mandatory=$true)][string]$Project)
$ErrorActionPreference = 'Stop'
$tool = (Resolve-Path "$Project/.claude/gsd-core/bin/gsd-tools.cjs").Path
$temp = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
& "$PSScriptRoot/../../chapter-34/scripts/prepare.ps1" -Destination $temp
Push-Location $temp
try {
    git init -q
    if ($LASTEXITCODE -ne 0) { throw 'Local Git initialization failed' }
    $plan = '.planning/phases/01-reminder/01-01-PLAN.md'
    $baseline = (Get-FileHash $plan).Hash
    Copy-Item $plan 'original.md'
    & bash ./north-review.sh $plan 2 | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Adapter failed' }
    $refined = (Get-FileHash $plan).Hash
    if ($refined -eq $baseline) { throw 'Expected a real change' }
    Copy-Item $plan 'retained-review.md'
    node $tool config-set workflow.plan_bounce false | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Disable failed' }
    $flag = node $tool config-get workflow.plan_bounce --raw
    if ($flag -cne 'false' -or (Get-FileHash $plan).Hash -ne $refined) {
        throw 'Setting and artifact were not independent'
    }
    Write-Output 'PASS disabling left prior content intact'
    if ((Get-FileHash $plan).Hash -ne $refined) { throw 'Plan edited after review' }
    Copy-Item original.md $plan -Force
    $shape = node $tool verify plan-structure $plan | ConvertFrom-Json
    if ($LASTEXITCODE -ne 0 -or !$shape.valid -or (Get-FileHash $plan).Hash -ne $baseline -or
        (Get-FileHash retained-review.md).Hash -ne $refined) { throw 'Bad restoration' }
    Write-Output 'PASS original bytes and structure restored with separate review copy'
} finally {
    Pop-Location
    Remove-Item -LiteralPath $temp -Recurse -Force
}
