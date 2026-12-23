# Chapter 3 lab · Make a decision table executable

[Chapter 3](../../book/chapter-03.md) · [Decision record](specifications/ADDR-03.md) · [Approved examples](specifications/examples.md) · [Runner](tests/ExampleRunner.java)

Use VS Code, Windows 11, PowerShell and JDK 21. Open this chapter folder and run commands from its root. The Claude Code exercises are in Chapter 3. The tests have no external dependencies.

## Reproduce and repair

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](starter/AddressOrder.java) clears the whole pending list on cancellation. Inspect A07 and A14 in the [starter output](expected-output/starter.txt). Create a working copy once. Skip this command if you already have one.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

In `work/AddressOrder.java` replace `pending.clear();` with `pending.removeIf(Job::isLabel);`. The [completed file](completed/AddressOrder.java) shows the full solution.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
.\scripts\check-runner.ps1
```

The last command runs eight checks. Diagnostic messages about invalid inputs are expected. Each case reports PASS when the actual exit code matches its expected code. The individual scripts run in temporary build directories.

## Extend the table

```powershell
.\scripts\experiment.ps1
.\scripts\verify.ps1 -Variant work -Examples .\trial.md
$LASTEXITCODE
```

The experiment writes `trial.md` once, retaining the original sixteen examples and adding A17. The script refuses to overwrite an existing trial. Use VS Code to edit the trial as described in Section 3.6. Keep the two header lines unchanged and save as UTF-8 without a byte order mark.

| Run | Expected result | Runner exit |
| :--- | :--- | :--- |
| Starter | A05, A07, A12 and A14 fail | 1 |
| [Completed output](expected-output/completed.txt) | All 16 pass | 0 |
| Corrected working file and trial | All 17 pass | 0 |
| Trial with expected version 10 in A17 | Only A17 fails | 1 |
| Trial with duplicate ID A07 in the last row | Line 19 rejected before execution | 2 |

## Manual compilation

If scripts are restricted, use these commands directly in PowerShell. Change `$variant` or `$examples` to select another run. To create the optional trial by hand, copy the approved table and append just the A17 data row from the chapter.

```powershell
$variant = 'completed'
$examples = '.\specifications\examples.md'
$classes = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $classes | Out-Null
try {
    javac -encoding UTF-8 -d $classes ".\$variant\AddressOrder.java" .\tests\ExampleRunner.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $classes ExampleRunner $examples
    Write-Output "Runner exit code = $LASTEXITCODE"
} finally {
    Remove-Item -LiteralPath $classes -Recurse -Force
}
```

Compile only one variant at a time. If Java is unavailable, check that the JDK bin directory is on PATH. If the runner rejects the header, compare it with the original in the archive. A missing row can leave all remaining rows green, so review removed IDs as well as failures.

The model is sequential, in memory and limited to authorized orders with unclaimed work. It has no database, printer or payment integration.
