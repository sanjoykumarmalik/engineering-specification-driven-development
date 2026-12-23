#requires -Version 7.4
param([string]$Project = $PSScriptRoot, [string]$Tool = '_bmad/method/scripts/tickets.py')
$ErrorActionPreference = 'Stop'
if (!(Test-Path -LiteralPath $Tool -PathType Leaf)) { throw 'Install the pinned Method module or pass -Tool with the reviewed tickets.py path.' }
$toolPath = (Resolve-Path -LiteralPath $Tool).Path
$root = (Resolve-Path -LiteralPath $Project).Path
Push-Location $root
try {
    function Read-PlacementBoard([string]$Action) {
        $raw = python $toolPath --project-root $root $Action _bmad-output/epic-placement
        if ($LASTEXITCODE) { throw "Ticket tool failed on $Action" }
        $raw | ConvertFrom-Json
    }
    $trace = Read-PlacementBoard trace
    $next = Read-PlacementBoard next
    if (!$trace.clean -or ($trace.declared_ids -join ',') -cne 'REQ-01,REQ-02,REQ-03,REQ-04') {
        throw 'Check declared requirements and ticket coverage'
    }
    if (($next.ready_to_start.id -join ',') -ne '2' -or ($next.blocked.id -join ',') -ne '3' -or
        ($next.blocked[0].waiting_on -join ',') -ne '2') { throw 'Unexpected initial ticket state' }
    Write-Output 'Four requirements mapped. Entry 2 ready to start. Entry 3 waits for 2.'
} finally { Pop-Location }
