# Chapter 90 · Release rehearsal

Use the [chapter](../../book/chapter-90.md) with [OrderFlow](../orderflow/README.md) and a new destination outside the repository. The script copies the reference project, adds one independent test class and runs Maven. It leaves the destination and reports for inspection.

```powershell
$dest = Join-Path $HOME ("release-" + [guid]::NewGuid())
pwsh -NoProfile -File ./rehearse.ps1 -Destination $dest
if ($LASTEXITCODE -ne 0) { throw 'Stop and inspect the output' }
```

With a suitable Docker installation add `-Containers` to the invocation. The expected final message is `PASS local rehearsal. HOLD external traffic.` Use [decision.md](decision.md) to record the findings. The optional [Dockerfile](Dockerfile) expects the tested Maven project as its build context. Follow the chapter for packaging and local startup. No identity provider, token, persistent database or live traffic is provisioned.
