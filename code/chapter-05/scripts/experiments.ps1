$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$dir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $dir | Out-Null
try {
    & javac -d $dir (Join-Path $root 'LabelGate.java') (Join-Path $root 'completed/PrinterAdapter.java') (Join-Path $root 'tests/TraceChecks.java')
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    $rows = [IO.File]::ReadAllLines((Join-Path $root 'specifications/trace.md'))
    $content = $rows -join "`n"
    $cases = @(
        @('original',$content,0),
        @('missing row',(($rows | Where-Object { $_ -notmatch 'T02' }) -join "`n"),2),
        @('duplicate',($content + "`n" + $rows[2]),2),
        @('wrong rule',$content.Replace('P2 |','P3 |'),2),
        @('wrong profile',$content.Replace('LEGACY','REPLACEMENT'),2),
        @('unknown check',$content.Replace('T09','T99'),2),
        @('empty owner',$content.Replace('Warehouse',''),2),
        @('invented owner',$content.Replace('Warehouse','Unassigned'),0)
    )
    $file = Join-Path $dir 'trial.md'
    foreach ($case in $cases) {
        [IO.File]::WriteAllText($file,$case[1],[Text.UTF8Encoding]::new($false))
        & java -cp $dir TraceChecks $file > $null
        if ($LASTEXITCODE -ne $case[2]) { throw "Unexpected result for $($case[0])" }
        Write-Output "PASS $($case[0]) with exit $LASTEXITCODE"
    }
} finally {
    Remove-Item -LiteralPath $dir -Recurse -Force
}
