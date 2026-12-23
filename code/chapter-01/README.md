# Chapter 1 lab · Cancellation eligibility

[Read Chapter 1](../../book/chapter-01.md) · [Review CAN-01](specifications/cancellation.md) · [Inspect the checks](tests/PolicyChecks.java)

Open this folder in VS Code. Use Windows 11, PowerShell and JDK 21. Confirm both `java -version` and `javac -version` report 21. Use the [Claude Code extension](https://code.claude.com/docs/en/vs-code) for the chapter's review and editing prompts. The tests require no model access.

## Reproduce the decision

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Copy once. If `work` exists, keep your previous work and skip the copy. Edit only `work/CancellationPolicy.java` as described in the chapter. Move PACKING from the ALLOW group to the TOO_LATE group.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

| Variant | Expected outcome | Exit code |
| :--- | :--- | :--- |
| [Starter](starter/CancellationPolicy.java) | [C04 fails](expected-output/starter.txt) | 1 |
| Working copy after correction | All nine pass | 0 |
| [Reference solution](completed/CancellationPolicy.java) | [All nine pass](expected-output/completed.txt) | 0 |

The verifier compiles one variant and the shared checks in a fresh temporary directory, then removes that directory. Running it without a variant selects completed. Select work explicitly to test your edits.

## Manual fallback

If your workstation blocks scripts, run these commands from the chapter folder. Change `$variant` to select another copy. Both variants define the same class, so compile one at a time.

```powershell
$variant = 'completed'
$classes = Join-Path $env:TEMP ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $classes | Out-Null
try {
    javac -d $classes ".\$variant\CancellationPolicy.java" .\tests\PolicyChecks.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $classes PolicyChecks
    Write-Output "Test exit code = $LASTEXITCODE"
} finally {
    Remove-Item -LiteralPath $classes -Recurse -Force
}
```

If javac is missing, point PATH at a JDK bin directory and reopen the terminal. If VS Code flags duplicate classes, open only the variant folder for Java editing and keep the terminal at the chapter root. If C04 passes on the original starter, confirm the selected variant and compare the tests with a fresh extraction. The single expected failure is deliberate.
