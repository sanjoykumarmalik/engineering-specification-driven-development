# Chapter 5 lab · Two meanings of OK

[Chapter 5](../../book/chapter-05.md) · [Contract](specifications/PRN-05.md) · [Trace matrix](specifications/trace.md) · [Evidence register](specifications/evidence.md) · [Review template](specifications/review-template.md)

Open this folder in VS Code with PowerShell and JDK 21. Use the Claude Code prompts in Section 5.7 or edit manually. The device profiles are fictional. No printer or network is required.

## Run the exercise

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter](starter/PrinterAdapter.java) fails five checks. Compare the [saved failure output](expected-output/starter.txt). Copy once if no work folder exists.

```powershell
Copy-Item .\starter .\work -Recurse
```

Change the REPLACEMENT branch in the working file to use Signal.COMPLETE alone. Preserve the legacy behavior.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
.\scripts\experiments.ps1
.\scripts\extend.ps1
```

| Run | Expected result |
| :--- | :--- |
| Starter | T02, T03, T06, T07 and T09 fail. Exit 1. |
| Corrected work and [reference](completed/PrinterAdapter.java) | [Ten passing checks](expected-output/completed.txt). Exit 0. |
| Missing T02 in a trial table | Trace validation stops execution. Exit 2. |
| Experiments | Eight expected outcomes. Six intentional trace diagnostics. |
| Extension | Eleven passing checks including T11, in temporary copies only. |

To test an edited copy use `.\scripts\verify.ps1 -Variant completed -Trace .\trial.md` from this folder. Save as UTF-8 without a byte order mark. The runner expects a single table with the original header. The E3 reminder is fixed text. No live evidence is collected.

## Manual fallback

If local policy restricts scripts, run these commands in PowerShell. Compile one variant at a time. Set the variant to starter or work as needed.

```powershell
$variant = 'completed'
$classes = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $classes | Out-Null
try {
    javac -d $classes .\LabelGate.java ".\$variant\PrinterAdapter.java" .\tests\TraceChecks.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $classes TraceChecks .\specifications\trace.md
    Write-Output "Exit code = $LASTEXITCODE"
} finally {
    Remove-Item -LiteralPath $classes -Recurse -Force
}
```

[Inspect the checks](tests/TraceChecks.java) and [shared gate](LabelGate.java). The temporary experiment scripts leave the baseline files unchanged.
