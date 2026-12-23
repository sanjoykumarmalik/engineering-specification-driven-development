# Chapter 103 · The exact customer lookup

**B2B course route.** Open the [standalone service](../speckit-orders/order-service/README.md) and follow [workshop sessions 9–10](../speckit-orders/order-service/docs/WORKSHOP.md). The rest of this lab covers the separate support exercise.

Read [Chapter 103](../../book/chapter-103.md) and the [first feature](../speckit-orders/feature-001/specs/001-create-and-list-orders/spec.md). Work from the extracted book root with PowerShell 7.4+, JDK 21, Maven 3.9.11 and an ordinary user account. Review the POM, Java sources and scripts before execution. Use only the isolated teaching fixture.

```powershell
Push-Location ./code/speckit-orders/feature-001
try {
    mvn -B -ntp clean verify
    if ($LASTEXITCODE) { throw 'Review the four feature tests' }
} finally { Pop-Location }
pwsh -NoProfile -File ./code/chapter-103/challenge.ps1
if ($LASTEXITCODE) { throw 'Review the control experiment' }
```

The optional container route requires Docker. Add `-Pcontainers` after `mvn` and `-Containers` after the PowerShell script path.

## Why Maven fails once

The [script](challenge.ps1) runs [ExactMatchTest](ExactMatchTest.java) against a temporary copy of the reference feature. It repeats the same test on a deliberately modified query. Expect a successful baseline, a failed second Maven build and a successful script exit with `DETECTED C1 leaked C10 in the modified copy`. The failure must identify two returned orders where one was expected. A skip or unrelated error fails the experiment.

The script removes its own temporary project after the run. Keep console output if investigating a failure. The exercise tests filtering on synthetic customer references. It establishes no access control.
