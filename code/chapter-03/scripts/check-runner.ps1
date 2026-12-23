$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$dir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $dir | Out-Null
try {
    $source = Join-Path $root 'completed/AddressOrder.java'
    $runner = Join-Path $root 'tests/ExampleRunner.java'
    & javac -encoding UTF-8 -d $dir $source $runner
    if ($LASTEXITCODE -ne 0) { throw 'Compiler failed' }
    $lines = [IO.File]::ReadAllLines((Join-Path $root 'specifications/examples.md'))
    $table = $lines -join "`n"
    $cases = @(
        @('approved', $table, 0),
        @('wrong expectation', $table.Replace('A01 | MOVE_B@7 | APPLIED','A01 | MOVE_B@7 | STALE'), 1),
        @('duplicate ID', $table.Replace('A16 |','A01 |'), 2),
        @('unknown action', $table.Replace('MOVE_C@8','SHIP@8'), 2),
        @('missing reply', $table.Replace('APPLIED UNCHANGED','APPLIED'), 2),
        @('invalid version', $table.Replace('MOVE_B@6','MOVE_B@-1'), 2),
        @('header only', ($lines[0..1] -join "`n"), 2),
        @('wrong column count', ($table + ' extra |'), 2)
    )
    $path = Join-Path $dir 'trial.md'
    foreach ($case in $cases) {
        [IO.File]::WriteAllText($path, $case[1], [Text.UTF8Encoding]::new($false))
        & java -cp $dir ExampleRunner $path > $null
        if ($LASTEXITCODE -ne $case[2]) { throw "Unexpected result for $($case[0])" }
        Write-Output "PASS $($case[0])"
    }
} finally {
    Remove-Item -LiteralPath $dir -Recurse -Force
}
