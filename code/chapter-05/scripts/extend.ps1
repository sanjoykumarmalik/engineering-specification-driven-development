$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$dir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $dir | Out-Null
try {
    $source = [IO.File]::ReadAllText((Join-Path $root 'tests/TraceChecks.java'))
    $marker = 'private static void register() {'
    if (-not $source.Contains($marker)) { throw 'Cannot locate registration method' }
    $extra = '        add("T11","P4",OLD,"CLAIM","J82",8,OK,"NONE CLAIMED 8 REJECTED");'
    $source = $source.Replace($marker,$marker + "`n" + $extra)
    $file = Join-Path $dir 'TraceChecks.java'
    $table = Join-Path $dir 'trace.md'
    $utf = [Text.UTF8Encoding]::new($false)
    [IO.File]::WriteAllText($file,$source,$utf)
    $rows = [IO.File]::ReadAllLines((Join-Path $root 'specifications/trace.md'))
    [IO.File]::WriteAllLines($table,($rows + '| P4 | LEGACY | PrinterAdapter | T11 | Integration |'),$utf)
    & javac -d $dir (Join-Path $root 'LabelGate.java') (Join-Path $root 'completed/PrinterAdapter.java') $file
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    & java -cp $dir TraceChecks $table
    if ($LASTEXITCODE -ne 0) { throw 'Extended checks failed' }
} finally {
    Remove-Item -LiteralPath $dir -Recurse -Force
}
