#requires -Version 7.4
param(
    [Parameter(Mandatory)][string]$Cli,
    [Parameter(Mandatory)][string]$Destination,
    [Parameter(Mandatory)][ValidateSet('Init','Propose','Red','Green','Archive')][string]$Step,
    [switch]$Containers
)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$exe = (Resolve-Path -LiteralPath $Cli).Path
$code = Split-Path $PSScriptRoot -Parent
$root = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Destination)
$label = 'add-order-placement'
$change = "openspec/changes/$label"
$spec = 'specs/order-placement/spec.md'
$service = 'src/main/java/com/example/orderflow/application/OrderService.java'
$stamp = '.orderflow-stage'
$profile = if ($Containers) {'containers'} else {'native'}
function Invoke-OrderSpec {
    $raw = & $exe @args
    if ($LASTEXITCODE) { throw "OpenSpec failed for $args" }
    return $raw
}
function Read-Doc([string]$path) {
    (Get-Content -LiteralPath $path -Raw).Replace("`r`n","`n").Trim()
}
function Get-Checklist([int]$count) {
    $lines = (Read-Doc "$PSScriptRoot/change/tasks.md").Split("`n")
    $seen = 0
    for ($i=0; $i -lt $lines.Length; $i++) {
        if ($lines[$i].StartsWith('- [ ] ')) {
            $seen++
            if ($seen -le $count) { $lines[$i] = $lines[$i].Replace('- [ ] ','- [x] ') }
        }
    }
    if ($seen -ne 3) { throw 'Review the expected task inventory' }
    $lines -join "`n"
}
function Confirm-Change([string]$folder,[int]$count) {
    foreach ($file in 'proposal.md','design.md',$spec) {
        if ((Read-Doc "$folder/$file") -cne (Read-Doc "$PSScriptRoot/change/$file")) { throw "Changed artifact $file" }
    }
    if ((Read-Doc "$folder/tasks.md") -cne (Get-Checklist $count)) { throw 'Changed tasks' }
}
function Confirm-Progress([int]$count) {
    Confirm-Change $change $count
    $state = Invoke-OrderSpec instructions apply --change $label --json | ConvertFrom-Json
    if ($state.progress.total -ne 3 -or $state.progress.complete -ne $count) { throw "Expected $count of three tasks" }
    "TASKS $count/3"
}
function Confirm-Sources([string]$variant) {
    $original = "$code/orderflow/$variant"
    if ((Get-FileHash 'pom.xml').Hash -ne (Get-FileHash "$original/pom.xml").Hash) { throw 'Edited build' }
    $files = @(Get-ChildItem "$original/src" -File -Recurse -Force)
    if (@(Get-ChildItem 'src' -File -Recurse -Force).Count -ne $files.Count) { throw 'Source inventory changed' }
    foreach ($file in $files) {
        $relative = [IO.Path]::GetRelativePath($original,$file.FullName)
        if ((Get-FileHash -LiteralPath $relative).Hash -ne (Get-FileHash $file.FullName).Hash) { throw "Edited source $relative" }
    }
}
function Test-Build([bool]$red) {
    $goal = if ($red) {'test'} else {'verify'}
    $options = @('-B','-ntp','clean',$goal)
    if ($Containers) { $options += '-Pcontainers' }
    & mvn @options
    $status = $LASTEXITCODE
    $reports = 'target/surefire-reports'
    $expected = @(Import-Csv "$code/chapter-89/coverage.csv" | ForEach-Object { "com.example.orderflow.$($_.suite)#$($_.method)" })
    $actual = @()
    $failed = @()
    foreach ($file in Get-ChildItem -LiteralPath $reports -Filter 'TEST-*.xml' -File) {
        [xml]$report = Get-Content -LiteralPath $file.FullName -Raw
        foreach ($case in $report.SelectNodes('/testsuite/testcase')) {
            if ($case.SelectSingleNode('error|skipped')) { throw "Error or skip in $($case.name)" }
            $actual += "$($case.classname)#$($case.name)"
            if ($case.SelectSingleNode('failure')) { $failed += $case.name }
        }
    }
    if (Compare-Object $expected $actual -CaseSensitive) { throw 'Unexpected case inventory' }
    if ($red) {
        $wanted = @('ac2RollsBack','ac3LastUnit','unavailableCatalog')
        if ($status -ne 1 -or (Compare-Object $wanted $failed -CaseSensitive)) { throw 'Expected three named failures' }
        "OBSERVED $($failed -join ', ')"
    } else {
        if ($status -or $failed.Count) { throw 'Expected a clean reference build' }
        & "$code/chapter-89/challenge.ps1" -Reports (Resolve-Path $reports).Path
        (Get-FileHash 'target/orderflow-1.0.0.jar').Hash
    }
}
if ((Invoke-OrderSpec --version) -ne '2.4.1') { throw 'Use OpenSpec 2.4.1' }
if ($Step -eq 'Init') {
    if (Test-Path -LiteralPath $root) { throw 'Use a new destination outside the book' }
    New-Item -ItemType Directory -Path $root | Out-Null
}
if ((Get-Item -LiteralPath $root -Force).LinkType) { throw 'Use a plain directory' }
Push-Location -LiteralPath $root
try {
    if ($Step -ne 'Init') {
        $previous = @{Propose='Init';Red='Propose';Green='Red';Archive='Green'}[$Step]
        $prior = Read-Doc $stamp
        if ($prior -ne $previous -and $prior -ne "$previous $profile") {
            throw "Expected $previous and the same database profile"
        }
        if (Test-Path 'openspec/specs/order-placement') { throw 'Existing accepted specification. Inspect instead of overwriting.' }
        if (Get-ChildItem -Force -Recurse -LiteralPath . | Where-Object { $_.LinkType -and $_.DirectoryName -ne "$root/.claude/skills" -and $_.Parent.FullName -ne (Join-Path $root ".claude/skills") } | Select-Object -First 1) { throw 'Unexpected links' }
    }
    switch ($Step) {
        Init {
            git init -q
            if ($LASTEXITCODE) { throw 'Cannot initialize Git' }
            Invoke-OrderSpec init --scope project --profile core --tools claude --no-animation .
            foreach ($skill in 'propose','apply-change','archive-change') {
                if (!(Test-Path ".claude/skills/openspec-$skill/SKILL.md")) { throw "Missing $skill" }
            }
        }
        Propose {
            if (Test-Path $change) { throw 'Existing change' }
            Invoke-OrderSpec new change $label
            Copy-Item "$PSScriptRoot/change/*" $change -Recurse
            Invoke-OrderSpec validate $label --type change --strict --no-interactive
            Confirm-Progress 0
        }
        Red {
            Confirm-Progress 0
            foreach ($path in 'pom.xml','src','target') { if (Test-Path $path) { throw "Unexpected $path" } }
            Copy-Item "$code/orderflow/starter/pom.xml","$code/orderflow/starter/src" . -Recurse
            Test-Build $true
            Confirm-Sources 'starter'
            Set-Content "$change/tasks.md" (Get-Checklist 1) -Encoding utf8
            Confirm-Progress 1
        }
        Green {
            Confirm-Progress 1
            Confirm-Sources 'starter'
            Copy-Item "$code/orderflow/completed/$service" $service -Force
            Test-Build $false
            Confirm-Sources 'completed'
            Set-Content "$change/tasks.md" (Get-Checklist 3) -Encoding utf8
            Confirm-Progress 3
        }
        Archive {
            Confirm-Progress 3
            Confirm-Sources 'completed'
            Invoke-OrderSpec validate $label --type change --strict --no-interactive
            Invoke-OrderSpec archive $label --yes
            $history = @(Get-ChildItem 'openspec/changes/archive' -Directory -Filter "*-$label")
            if ($history.Count -ne 1 -or (Test-Path $change)) { throw 'Inspect the active and archived directories' }
            Confirm-Change $history[0].FullName 3
            $main = "openspec/$spec"
            $text = Read-Doc $main
            $marker = "TBD - created by archiving change $label. Update Purpose after archive."
            if (!$text.Contains($marker)) { throw 'Review the generated purpose before editing' }
            $purpose = 'Reserve a complete basket for one authenticated buyer and protect the resulting purchase.'
            Set-Content $main ($text.Replace($marker,$purpose)) -Encoding utf8
            $body = (Read-Doc "$PSScriptRoot/change/$spec").Replace('## ADDED Requirements','## Requirements')
            if (!(Read-Doc $main).EndsWith($body,[StringComparison]::Ordinal)) { throw 'Merged requirements differ from the approved delta' }
            Invoke-OrderSpec validate --specs --strict --no-interactive
            "ARCHIVED $($history[0].Name)"
        }
    }
    $value = if ($Step -in 'Red','Green') { "$Step $profile" } else { $Step }
    Set-Content $stamp $value -Encoding utf8
    "PASS $Step"
} finally { Pop-Location }
exit 0
