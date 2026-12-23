#requires -Version 7.4
param([Parameter(Mandatory)][string]$Project, [switch]$Challenge)
$ErrorActionPreference = 'Stop'
$expected = [ordered]@{
    'FOUND-01' = 1
    'ORDER-01' = 2
    'ORDER-02' = 2
    'ORDER-03' = 2
    'ACCESS-01' = 2
    'EVENT-01' = 2
    'VERIFY-01' = 3
}
$requirements = Get-Content -LiteralPath "$Project/.planning/REQUIREMENTS.md" -Raw
$roadmap = Get-Content -LiteralPath "$Project/.planning/ROADMAP.md" -Raw
function Test-Assignment([string]$Text) {
    $phase = 0
    $assignments = @{}
    foreach ($line in ($Text -split '\r?\n')) {
        if ($line -cmatch '^### Phase (\d+):') { $phase = [int]$Matches[1] }
        if ($line -cmatch '^\*\*Requirements\*\*:\s*(.+)$') {
            $ids = $Matches[1] -split ',\s*'
            foreach ($id in $ids) {
                if (!$expected.Contains($id) -or $assignments.ContainsKey($id)) {
                    throw "Unexpected or repeated assignment $id"
                }
                $assignments.Add($id, $phase)
            }
        }
    }
    foreach ($id in $expected.Keys) {
        $number = $expected[$id]
        if ($assignments[$id] -ne $number) { throw "Check roadmap $id" }
        if ([regex]::Matches($requirements, "(?m)^- \[ \] \*\*$id\*\*:").Count -ne 1) {
            throw "Check pending requirement $id"
        }
        if ([regex]::Matches($requirements, "(?m)^\| $id \| Phase $number \| Pending \|").Count -ne 1) {
            throw "Check trace row $id"
        }
    }
}
Test-Assignment $roadmap
'PASS seven reference assignments across three phases'
if ($Challenge) {
    $finding = ''
    try { Test-Assignment ($roadmap.Replace(', EVENT-01','')) }
    catch { $finding = $_.Exception.Message }
    if ($finding -cne 'Check roadmap EVENT-01') { throw "Unexpected diagnostic $finding" }
    'PASS missing event assignment detected'
}
