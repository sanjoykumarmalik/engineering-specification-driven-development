# OrderFlow · Greenfield OpenSpec rehearsal

Begin in [Chapter 97](../../book/chapter-97.md). Keep the live project, the replay and the tools installation in separate directories outside the book. The live route uses Claude Code and an authorized account. The replay uses a local OpenSpec 2.4.1 executable, the [reviewed change](change/proposal.md) and the [OrderFlow Maven sources](../orderflow/README.md). It installs project skills but never calls a model. Use Node 24, Git, a full JDK 21, Maven 3.9.11 and PowerShell 7.4 or later. Use synthetic data and a regular user account. The first Maven run needs dependency access.

## Replay the lifecycle

Run the following from the extracted repository root after installing the local CLI as described in Chapter 97. In a new shell restore the variables before continuing. The optional container profile requires Docker. If using it add `-Containers` consistently to the build steps and Archive.

```powershell
$book = (Get-Location).Path
$cli = (Resolve-Path "$HOME/orderflow-os-tools/node_modules/.bin/openspec.cmd").Path
$runner = Join-Path $book 'code/openspec-orderflow/replay.ps1'
$trial = Join-Path $HOME 'orderflow-os-replay'
$env:OPENSPEC_TELEMETRY = '0'
foreach ($step in 'Init','Propose','Red','Green','Archive') {
    pwsh -NoProfile -File $runner -Cli $cli -Destination $trial -Step $step
    if ($LASTEXITCODE) { throw "Inspect the failed $step run before continuing" }
    if ($step -ne 'Archive') {
        $reply = Read-Host 'Review this checkpoint. Type next to advance'
        if ($reply -cne 'next') { break }
    }
}
```

For a single stage replace the loop with the individual command in the corresponding chapter. The destination must be new at Init. Never point this exercise at your own application. Keep copies of the reports and notes outside the project. The next Maven clean replaces previous build output.

| Stage | What changes | What to examine before continuing |
| :--- | :--- | :--- |
| Init | Creates a local Git worktree and initializes the Claude core profile | Check the generated skill instructions and project configuration |
| Propose | Adds add-order-placement, one capability and four artifacts | Inspect four requirements, ten scenarios and three unchecked tasks |
| Red | Copies the defective Maven project and marks task 1.1 after nine named tests run with exactly three expected failures | Read ac2RollsBack, ac3LastUnit and unavailableCatalog before accepting the diagnosis |
| Green | Replaces OrderService.java and verifies the nine tests plus six report controls | Save the digest, inspect the assertions and review the three checked tasks |
| Archive | Uses the pinned CLI on this training copy, checks archived artifacts, replaces the generated purpose placeholder and verifies the accepted requirements | Reconcile the [archived change](../chapter-99/README.md) and main specification. No deployment or remote operation has occurred. |

The marker `.orderflow-stage` identifies the last completed step. It does not roll back a partially completed operation. After failure keep the directory for diagnosis and replay in a new location. The script checks the named work products against the supplied reference. It does not authenticate inputs, review the meaning of a test or approve a production deployment. The CLI's deterministic merge is in maintenance mode. Follow the installed archive skill for a live agent-assisted change.

The [Chapter 100 customization](../chapter-100/README.md) uses a different, empty location. No archived project needs to be reopened or rewritten.
