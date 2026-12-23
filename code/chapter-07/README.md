# Chapter 7 lab · Who received the escalation?

[Chapter 7](../../book/chapter-07.md) · [ROUTE-01](specifications/ROUTE-01.md) · [Scenarios](specifications/scenarios.md) · [Design worksheet](specifications/scenario-template.md)

Open this chapter folder in VS Code with PowerShell and JDK 21. The Claude Code prompts are in the chapter. No device, broker, external dependency or live messaging account is required. The simulation records names in memory.

## Reproduce and repair

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
.\scripts\orderings.ps1 -Variant starter
$LASTEXITCODE
```

Both starter runs intentionally return 1. Create a working copy once. Preserve any existing work folder.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

In work/Escalation.java, change the roster lookup to use the delivery attempt instant instead of the request recording instant. Compare the [starter](starter/Escalation.java) and [solution](completed/Escalation.java) after testing.

```powershell
.\scripts\verify.ps1 -Variant work
.\scripts\orderings.ps1 -Variant work
.\scripts\verify.ps1 -Variant completed
.\scripts\orderings.ps1 -Variant completed
.\scripts\mutations.ps1
```

| Runner | Starter | Completed |
| :--- | :--- | :--- |
| [Scenario checks](tests/ScenarioChecks.java) | [6 component passes and 6 scenario failures](expected-output/starter.txt) | [6 component and 16 scenario passes](expected-output/completed.txt) |
| [Generated schedules](tests/OrderingChecks.java) | [762 failures](expected-output/orderings-starter.txt) | [2,178 passes](expected-output/orderings-completed.txt) |
| [Mutation experiments](scripts/mutations.ps1) | Uses temporary copies of the reference source | [Four faults detected](expected-output/mutations.txt) |

For the S17 exercise in Section 7.7, append the data row to a trial copy, then run `.\scripts\verify.ps1 -Variant work -Examples .\trial.md`. Keep the original header, one row per line, UTF-8 without a byte order mark. The mutation script assumes the supplied reference text and original sixteen examples.

## Manual fallback

Where scripts are restricted, run the following PowerShell commands directly. Change the variant to starter or work as appropriate. Compile one variant at a time.

```powershell
$variant = 'completed'
$classes = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $classes | Out-Null
try {
    javac -d $classes ".\$variant\Escalation.java" .\HoldPolicy.java .\Roster.java .\Inbox.java .\tests\ScenarioChecks.java .\tests\OrderingChecks.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $classes ScenarioChecks .\specifications\scenarios.md
    Write-Output "Scenarios exit = $LASTEXITCODE"
    java -cp $classes OrderingChecks
    Write-Output "Schedules exit = $LASTEXITCODE"
} finally {
    Remove-Item -LiteralPath $classes -Recurse -Force
}
```

The tests cover sequential histories with a fixed roster and synchronous delivery. Real transport failures, roster version changes and transactional races require separate integration evidence.
