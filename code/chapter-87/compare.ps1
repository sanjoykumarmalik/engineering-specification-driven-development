$ErrorActionPreference = 'Stop'
$file = Join-Path $PSScriptRoot 'Decision.java'
$work = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))
try {
    & java $file
    if ($LASTEXITCODE) {throw 'Unexpected decision'}
    $fault = (Get-Content $file -Raw).Replace('line.evaluatedAt().isBefore(line.deadline())', '!line.evaluatedAt().isAfter(line.deadline())')
    $copy = Join-Path $work.FullName 'Decision.java'
    Set-Content -LiteralPath $copy -Value $fault -Encoding utf8
    $old = $PSNativeCommandUseErrorActionPreference
    $PSNativeCommandUseErrorActionPreference = $false
    $result = & java $copy 2>&1
    $exit = $LASTEXITCODE
    $PSNativeCommandUseErrorActionPreference = $old
    if ($exit -eq 0 -or "$result" -notmatch 'AssertionError: S5') {throw 'Failed to detect equality mutant'}
    Write-Output 'PASS eight pairs and equality control S5'
} finally {
    Remove-Item -Recurse -Force -LiteralPath $work.FullName
}
