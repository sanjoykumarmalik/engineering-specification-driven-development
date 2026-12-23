# Chapter 2 lab · Which operation won?

[Chapter 2](../../book/chapter-02.md) · [Change request](specifications/CR-17.md) · [Agreed behavior](specifications/CAN-02.md) · [Java checks](tests/CommitChecks.java)

Open this chapter folder in VS Code. Use PowerShell and JDK 21. The [Claude Code extension](https://code.claude.com/docs/en/vs-code) supports the review prompts in the chapter. The checks need only the JDK and PowerShell.

## First run

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Expect six failures, including R03. Inspect the pending list. Keep the original starter for comparison. Create a working copy once.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Edit only `work/OrderStore.java`. Reject invalid attempts before recording any change. Preserve the existing synchronized method. Publish the new state and work in one assignment.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

| Variant | Expected result | Exit |
| :--- | :--- | :--- |
| [Starter](starter/OrderStore.java) | [Four pass, six fail](expected-output/starter.txt) | 1 |
| Corrected work | Ten pass | 0 |
| [Reference](completed/OrderStore.java) | [Ten pass](expected-output/completed.txt) | 0 |

R10 allows either winning action. Its starter details can vary. Removing the stale-version rejection from the corrected working copy should fail R07 alone. Restore the line before finishing.

## Troubleshooting

If `work` already exists, skip the copy. If VS Code reports duplicate types, compile just one variant with the script. If your workstation restricts scripts, use the following PowerShell commands with your preferred variant. The folder contains a local copy of [CancellationPolicy.java](CancellationPolicy.java).

```powershell
$variant = 'completed'
$classes = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $classes | Out-Null
try {
    javac -d $classes .\CancellationPolicy.java ".\$variant\OrderStore.java" .\tests\CommitChecks.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $classes CommitChecks
    Write-Output "Test exit code = $LASTEXITCODE"
} finally {
    Remove-Item -LiteralPath $classes -Recurse -Force
}
```

The model uses a single in-memory order. No service sends messages or issues refunds.
