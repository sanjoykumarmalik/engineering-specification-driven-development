#requires -Version 7.4
param(
    [Parameter(Mandatory)][string]$Cli,
    [Parameter(Mandatory)][string]$Destination,
    [switch]$Containers
)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$exe = (Resolve-Path -LiteralPath $Cli).Path
$code = Split-Path $PSScriptRoot -Parent
$packet = "$code/openspec-orderflow/change"
$review = "$PSScriptRoot/check.ps1"
$name = 'add-order-placement'
$change = "openspec/changes/$name"
$map = "$change/reservation-checks.tsv"
function Invoke-Workshop {
    $content = & $exe @args
    if ($LASTEXITCODE) { throw "OpenSpec failed for $args" }
    $content
}
function Get-TaskReadiness {
    $status = Invoke-Workshop status --change $name --json | ConvertFrom-Json
    ($status.artifacts | Where-Object id -eq tasks).status
}
function Confirm-Rejection([string]$reason,[string]$reports = '') {
    $message = ''
    try { & $review -Change $change -Reports $reports | Out-Null }
    catch { $message = $_.Exception.Message }
    if ($message -cne $reason) { throw "Expected $reason, received [$message]" }
    "DETECTED $reason"
}
if ((Invoke-Workshop --version) -ne '2.4.1') { throw 'Expected OpenSpec 2.4.1' }
if (Test-Path -LiteralPath $Destination) { throw 'Use a new directory' }
$root = New-Item -ItemType Directory -Path $Destination
Push-Location $root.FullName
try {
    git init -q
    if ($LASTEXITCODE) { throw 'Git initialization failed' }
    Invoke-Workshop init --scope project --profile core --tools claude --no-animation . | Out-Null
    Copy-Item "$PSScriptRoot/config.yaml" openspec/config.yaml -Force
    Invoke-Workshop schema fork spec-driven checkout-review --json | Out-Null
    $folder = 'openspec/schemas/checkout-review'
    $schema = (Get-Content "$folder/schema.yaml" -Raw).Replace("`r`n","`n")
    $extra = (Get-Content "$PSScriptRoot/controls.yaml" -Raw).Replace("`r`n","`n").TrimEnd()
    $node = '  - id: tasks'
    $edge = '      - design'
    foreach ($line in $node,$edge) {
        if (@($schema.Split("`n") | Where-Object { $_ -ceq $line }).Count -ne 1) {
            throw 'Schema layout changed. Review the fork.'
        }
    }
    $schema = $schema.Replace("$node`n","$extra`n`n$node`n").Replace("$edge`n","$edge`n      - reservation-checks`n")
    Set-Content "$folder/schema.yaml" $schema -Encoding utf8
    Copy-Item "$PSScriptRoot/reservation-checks.md" "$folder/templates"
    Invoke-Workshop schema validate checkout-review --json | Out-Null
    Invoke-Workshop new change $name --schema checkout-review | Out-Null
    Copy-Item "$packet/design.md","$packet/proposal.md","$packet/specs" $change -Recurse
    foreach ($id in 'proposal','specs','design','reservation-checks','tasks') {
        $i = Invoke-Workshop instructions $id --change $name --json | ConvertFrom-Json
        if ($i.context -notmatch 'ORDERFLOW_LAB' -or (($i.rules -join ' ') -match 'CONTROLLED_ROWS') -ne ($id -eq 'reservation-checks')) { throw "Routing $id" }
    }
    if ((Get-TaskReadiness) -ne 'blocked') { throw 'Missing dependency on reservation checks' }
    'PASS routed instructions and blocked tasks'
    $approved = Get-Content "$PSScriptRoot/proposed.tsv" -Raw
    $wrong = $approved.Replace('ac2RollsBack','temp').Replace('ac3LastUnit','ac2RollsBack').Replace('temp','ac3LastUnit')
    Set-Content $map $wrong -NoNewline
    if ((Get-TaskReadiness) -ne 'ready') { throw 'Expected structural readiness' }
    Confirm-Rejection 'PAIR AC2 method'
    Set-Content $map ($approved.Replace('AC3','AC2')) -NoNewline
    Confirm-Rejection 'CARDINALITY AC2'
    Set-Content $map ($approved.Replace('A remains five','A remains four')) -NoNewline
    Confirm-Rejection 'PAIR AC2 observation'
    Copy-Item "$PSScriptRoot/proposed.tsv" $map -Force
    $delta = "$change/specs/order-placement/spec.md"
    $text = Get-Content -LiteralPath $delta -Raw
    Set-Content $delta ($text.Replace('#### Scenario: Last unit','#### Scenario: Final unit')) -NoNewline
    Confirm-Rejection 'HEADING AC3'
    Copy-Item "$packet/specs/order-placement/spec.md" $delta -Force
    & $review -Change $change
    Copy-Item "$packet/tasks.md" $change
    Invoke-Workshop validate $name --type change --strict --no-interactive
    Copy-Item "$code/orderflow/completed/pom.xml","$code/orderflow/completed/src" . -Recurse
    $options = @('-B','-ntp','clean','verify')
    if ($Containers) { $options += '-Pcontainers' }
    & mvn @options
    if ($LASTEXITCODE) { throw 'Build did not pass' }
    $reports = (Resolve-Path 'target/surefire-reports').Path
    & "$code/chapter-89/evidence.ps1" -Reports $reports
    & $review -Change $change -Reports $reports
    $copy = New-Item -ItemType Directory -Path 'report-control'
    $file = 'TEST-com.example.orderflow.OrderFlowTest.xml'
    [xml]$doc = Get-Content "$reports/$file" -Raw
    $case = $doc.SelectSingleNode("/testsuite/testcase[@name='ac4OutboxFailure']")
    [void]$case.AppendChild($doc.CreateElement('skipped'))
    $doc.Save((Join-Path $copy.FullName $file))
    Confirm-Rejection 'RESULT AC4' $copy.FullName
    Invoke-Workshop new change ordinary-check | Out-Null
    $normal = Invoke-Workshop status --change ordinary-check --json | ConvertFrom-Json
    if ($normal.schemaName -ne 'spec-driven' -or $normal.artifacts.id -contains 'reservation-checks') { throw 'Unexpected default schema' }
    $special = Invoke-Workshop status --change $name --json | ConvertFrom-Json
    if ($special.schemaName -ne 'checkout-review') { throw 'Custom change lost its schema' }
    'PASS opt-in schema isolated. Both changes remain active.'
} finally { Pop-Location }
