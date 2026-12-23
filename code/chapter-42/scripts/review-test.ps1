param([Parameter(Mandatory=$true)][string]$Project)
$ErrorActionPreference = 'Stop'
$tool = (Resolve-Path "$Project/.claude/gsd-core/bin/gsd-tools.cjs").Path
$code = (Resolve-Path "$PSScriptRoot/../..").Path
$temp = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path "$temp/.planning" -Force | Out-Null
Push-Location $temp
try {
    git init -q
    if ($LASTEXITCODE -ne 0) { throw 'Git initialization failed' }
    Copy-Item "$code/chapter-40/workshop/config.json" .planning
    Copy-Item "$code/chapter-42/workshop/review.cjs" .
    node $tool config-set workflow.code_review_command 'node review.cjs' | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Unable to set command' }
    $value = node $tool config-get workflow.code_review_command --raw
    if ($value -cne 'node review.cjs') { throw 'Wrong command' }
    Write-Output 'PASS review command round trip'
    $file = 'ReminderWindow.java'
    foreach ($base in 'starter','completed') {
        $candidate = if ($base -eq 'starter') { 'completed' } else { 'starter' }
        Copy-Item "$code/chapter-36/$base/$file" $file -Force
        git -c core.autocrlf=false add -- $file
        if ($LASTEXITCODE -ne 0) { throw 'Unable to stage fixture' }
        Copy-Item "$code/chapter-36/$candidate/$file" $file -Force
        $diff = git -c core.autocrlf=false diff --no-ext-diff -- $file
        if ($LASTEXITCODE -ne 0) { throw 'Unable to produce diff' }
        foreach ($sep in @("`n",'\n')) {
            $body = 'Phase context: reminder' + $sep + 'Full diff:' + $sep + ($diff -join "`n")
            $json = $body | node review.cjs
            if ($LASTEXITCODE -ne 0) { throw 'Adapter failed' }
            $answer = $json | ConvertFrom-Json
            if ($base -eq 'starter') {
                if ($answer.verdict -ne 'APPROVED' -or $answer.issues.Count) { throw 'Repair rejected' }
            } else {
                if ($answer.verdict -ne 'REVISE' -or $answer.issues.Count -ne 1 -or
                    $answer.issues[0].line_range -ne '9') { throw 'Regression missed' }
            }
            Write-Output "PASS $candidate $($answer.verdict)"
        }
    }
    foreach ($bad in @('missing marker',"Full diff:`nNo timer","Full diff:`nFull diff:")) {
        $out = $bad | node review.cjs 2>$null
        if ($LASTEXITCODE -ne 2 -or $out) { throw 'Unsupported input produced a result' }
    }
    Write-Output 'PASS three unsupported inputs'
} finally {
    Pop-Location
    Remove-Item -LiteralPath $temp -Recurse -Force
}
