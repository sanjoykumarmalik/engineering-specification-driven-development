# Chapter 4 lab · A printer timeout

[Chapter](../../book/chapter-04.md) · [Worked specification](specifications/LBL-04.md) · [Editable template](specifications/specification-template.md) · [Transition table](specifications/transitions.md)

Open this folder in VS Code on Windows 11 with JDK 21 and PowerShell. The Claude Code prompts are in Section 4.7. The Java model has no external dependencies.

## Compare histories and transitions

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
.\scripts\matrix.ps1 -Variant starter
$LASTEXITCODE
```

[Starter](starter/LabelGate.java) contains one deliberate defect. Both runners should exit 1. Copy once, skipping this command if you already have a working copy.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

In the working file, make TIMEOUT move CLAIMED to UNCERTAIN. Leave the table and runners unchanged.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\matrix.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
.\scripts\matrix.ps1 -Variant completed
```

| Runner | Starter | [Reference solution](completed/LabelGate.java) |
| :--- | :--- | :--- |
| [Histories](tests/GateChecks.java) | [4 failures](expected-output/starter.txt) | [13 passes](expected-output/completed.txt) |
| [Transitions](tests/MatrixChecks.java) | [2 mismatches and 24 setup failures](expected-output/matrix-starter.txt) | [132 passes](expected-output/matrix-completed.txt) |

For the mutation exercise add `|| current == Phase.HELD` to the PRINT_OK condition before the question mark. Expect L04 and the HELD print confirmation cell to fail. Undo the change afterwards. The matrix requires the supplied header, alignment and eleven unique source rows. Save as UTF-8 without a byte order mark.

## Manual fallback

If scripts are restricted, run these commands in PowerShell. Compile one variant at a time.

```powershell
$variant = 'completed'
$classes = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $classes | Out-Null
try {
    javac -d $classes ".\$variant\LabelGate.java" .\tests\GateChecks.java .\tests\MatrixChecks.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $classes GateChecks
    Write-Output "Scenario exit = $LASTEXITCODE"
    java -cp $classes MatrixChecks .\specifications\transitions.md
    Write-Output "Matrix exit = $LASTEXITCODE"
} finally {
    Remove-Item -LiteralPath $classes -Recurse -Force
}
```

Use the six field experiments in LBL-04 for production planning. Passing these checks establishes behavior only for the in-memory model.
