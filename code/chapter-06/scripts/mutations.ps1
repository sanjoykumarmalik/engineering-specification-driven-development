$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$tmp = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $tmp | Out-Null
try {
    $source = [IO.File]::ReadAllText((Join-Path $root 'completed/HoldPolicy.java'))
    $cases = @(
        @('strictly after','observed.isBefore(due)','!observed.isAfter(due)','H03,H12'),
        @('rounded deadline','opened.plus(Duration.ofMinutes(10))','opened.plus(Duration.ofMinutes(10)).truncatedTo(java.time.temporal.ChronoUnit.SECONDS)','H11,H12'),
        @('forgotten request','if (recorded)','if (false)','H07'),
        @('record before close','if (recorded)','if (recorded)','H10')
    )
    foreach ($case in $cases) {
        $test = $source.Replace($case[1],$case[2])
        if ($case[0] -eq 'record before close') {
            $test = $test.Replace('if (resolved.isPresent()) return new Decision','if (resolved.isPresent() && !recorded) return new Decision')
        }
        $file = Join-Path $tmp 'HoldPolicy.java'
        [IO.File]::WriteAllText($file,$test,[Text.UTF8Encoding]::new($false))
        & javac -d $tmp $file (Join-Path $root 'tests/ExampleChecks.java')
        if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
        $output = & java -cp $tmp ExampleChecks (Join-Path $root 'specifications/examples.md')
        $status = $LASTEXITCODE
        $ids = ($output | Where-Object { $_ -like 'FAIL *' } | ForEach-Object { $_.Split(' ')[1] }) -join ','
        if ($status -ne 1 -or $ids -ne $case[3]) { throw "Unexpected result for $($case[0]) - $ids" }
        Write-Output "Detected $($case[0]) - $ids"
    }
} finally {
    Remove-Item -LiteralPath $tmp -Recurse -Force
}
