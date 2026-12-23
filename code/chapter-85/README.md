# OrderFlow architecture probe

From the extracted book root, use JDK 21, Maven 3.9.11 and PowerShell 7.4 or later.

```powershell
pwsh -NoProfile -File ./code/chapter-85/architecture-probe.ps1
if ($LASTEXITCODE -ne 0) { throw 'Architecture rehearsal incomplete' }
```

The script builds the POM and source tree of [completed OrderFlow](../orderflow/completed/pom.xml) in a new temporary directory. The middle Maven invocation must fail on the dependency from DependencyProbe to StockRepository. The outer script checks the XML, removes that class and reruns the clean control. An ordinary build failure, a missing test or a skipped test cannot substitute for the expected violation. Maven needs its dependencies available. No live database is required for this probe.

Run the database suite separately as described in [Chapter 85](../../book/chapter-85.md). Never redirect its fixtures to a shared database. They truncate tables and inject a constraint. Only the temporary project is removed by the architecture probe. Normal Maven caches can persist.
