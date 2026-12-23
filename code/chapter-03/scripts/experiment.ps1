$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$original = Join-Path $root 'specifications/examples.md'
$trial = Join-Path $root 'trial.md'
if (Test-Path -LiteralPath $trial) { throw 'trial.md already exists. Keep it or rename it before rerunning.' }
$extra = '| A17 | MOVE_B@7 CANCEL@7 CANCEL@8 | APPLIED STALE APPLIED | CANCELLED | B | 9 | RECEIPT CONFIRM REFUND |'
$rows = [IO.File]::ReadAllLines($original) + $extra
[IO.File]::WriteAllLines($trial, $rows, [Text.UTF8Encoding]::new($false))
Write-Output 'Created trial.md with one extra example.'
