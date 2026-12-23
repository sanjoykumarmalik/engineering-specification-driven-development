$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$tmp = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $tmp | Out-Null
try {
    $source = [IO.File]::ReadAllText((Join-Path $root 'completed/Escalation.java'))
    $cases = @(
        @('freeze recipient','roster.matches(at)','roster.matches(recordedAt)','S04,S05,S07,S08,S14,S15'),
        @('pick first','matches.size() != 1','matches.isEmpty()','S09'),
        @('repeat delivery','if (status != Status.PENDING) return;', 'if (status != Status.PENDING && status != Status.DELIVERED) return;','S07,S12,S16'),
        @('skip suppression','if (status == Status.PENDING) status = Status.SUPPRESSED;','','S10,S13')
    )
    foreach ($case in $cases) {
        $file = Join-Path $tmp 'Escalation.java'
        [IO.File]::WriteAllText($file,$source.Replace($case[1],$case[2]),[Text.UTF8Encoding]::new($false))
        $inputs = @('HoldPolicy.java','Roster.java','Inbox.java','tests/ScenarioChecks.java') | ForEach-Object { Join-Path $root $_ }
        & javac -d $tmp $file $inputs
        if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
        $output = & java -cp $tmp ScenarioChecks (Join-Path $root 'specifications/scenarios.md')
        $status = $LASTEXITCODE
        $ids = ($output | Where-Object { $_ -like 'FAIL *' } | ForEach-Object { $_.Split(' ')[1] }) -join ','
        if ($status -ne 1 -or $ids -ne $case[3]) { throw "Unexpected result for $($case[0]) - $ids" }
        Write-Output "Detected $($case[0]) - $ids"
    }
} finally {
    Remove-Item -LiteralPath $tmp -Recurse -Force
}
