# Chapter 6 lab · At the deadline

[Chapter](../../book/chapter-06.md) · [HOLD-06](specifications/HOLD-06.md) · [Examples](specifications/examples.md) · [Review worksheet](specifications/requirement-review.md)

Open this chapter folder in VS Code on Windows 11. Run PowerShell here with JDK 21 on PATH. The Claude Code exercises in Section 6.8 are optional for execution. The lab needs no scheduler, network, database or external libraries.

## Reproduce and repair

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
.\scripts\boundaries.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](starter/HoldPolicy.java) waits at equality. Both scripts should return 1. Create a working copy once. Skip the next command if you already have edits.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Change the WAIT condition in work/HoldPolicy.java to `observed.isBefore(due)`. Preserve the earlier branches. Compare against the [reference](completed/HoldPolicy.java) only after making a prediction.

```powershell
.\scripts\verify.ps1 -Variant work
.\scripts\boundaries.ps1 -Variant work
.\scripts\verify.ps1 -Variant completed
.\scripts\boundaries.ps1 -Variant completed
.\scripts\mutations.ps1
```

| Suite | Starter | Reference |
| :--- | :--- | :--- |
| [Business examples](tests/ExampleChecks.java) | [H03 and H12 fail](expected-output/verify-starter.txt) | [16 pass](expected-output/verify-completed.txt) |
| [Generated boundaries](tests/BoundaryChecks.java) | [Three equality failures](expected-output/boundaries-starter.txt) | [2,412 pass](expected-output/boundaries-completed.txt) |
| [Mutation script](scripts/mutations.ps1) | Uses temporary copies of completed source | [Four changes detected](expected-output/mutations.txt) |

The mutation script uses literal source replacements against the supplied reference file. If you refactor that file, review the replacements too. To test the optional H17, follow Section 6.8 and run `.\scripts\verify.ps1 -Variant work -Examples .\trial.md`. Keep the original table header and alignment, use one row per line and save as UTF-8 without a byte order mark. All row times refer to 15 April 2030 UTC. The generated checks use full dates independently.

## Manual fallback

If scripts are restricted, use these commands in PowerShell. Select one variant only. The separate folders intentionally contain classes with identical names.

```powershell
$variant = 'completed'
$classes = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $classes | Out-Null
try {
    javac -d $classes ".\$variant\HoldPolicy.java" .\tests\ExampleChecks.java .\tests\BoundaryChecks.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $classes ExampleChecks .\specifications\examples.md
    Write-Output "Examples exit = $LASTEXITCODE"
    java -cp $classes BoundaryChecks
    Write-Output "Boundaries exit = $LASTEXITCODE"
} finally {
    Remove-Item -LiteralPath $classes -Recurse -Force
}
```

A missing JDK, malformed table or compilation error needs separate diagnosis. A REQUEST result is a decision only. Delivery, roster lookup, audit history and atomic request recording require independent evidence.
