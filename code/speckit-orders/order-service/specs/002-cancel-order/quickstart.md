# A lost response

With a fresh local test application running, open another PowerShell 7 terminal at the service root.

```powershell
pwsh -NoProfile -File scripts/uat.ps1
if ($LASTEXITCODE) { throw 'Receipt verification failed' }
```

The script places a purchase, checks listing and duplicate rejection, then sends two different explanations. It reads back the first one. For a deterministic stale writer, stop the application and run the following.

```powershell
mvn '-Dtest=OrderApiTest#staleWriter' test
if ($LASTEXITCODE) { throw 'Stale writer was accepted or test failed' }
```
