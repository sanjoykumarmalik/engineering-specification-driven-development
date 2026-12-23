# OrderFlow from a blank directory

Read [Chapter 91](../../book/chapter-91.md) before choosing a route. The live route uses a fresh repository, a project-local GSD Core 1.25.0 installation and an authorized Claude Code session. The reference replay uses reviewed files and Maven without a model. It never runs an agent or pretends to have generated GSD summaries. Keep the workspaces separate.

## Follow the planning decisions

Read the [project](blueprint/.planning/PROJECT.md), [requirements](blueprint/.planning/REQUIREMENTS.md), [roadmap](blueprint/.planning/ROADMAP.md) and [phase context](blueprint/.planning/phases/02-reservation/02-CONTEXT.md). This teaching snapshot holds four plan examples and an initial state. It is intentionally incomplete. Read the phase 2 red checkpoint as a supervised exercise. The first reservation plan is expected to fail the build and must never be shipped or merged as a completed feature.

For optional structure checks, pass the path to the project containing the trusted local installation. The helper reads the supplied plans in a temporary directory.

```powershell
pwsh -NoProfile -File ./code/gsd-orderflow/check-plans.ps1 -Project "$HOME/orderflow-live"
if ($LASTEXITCODE) { throw 'Review the installation and the four plan files' }
```

## Run the local exercise

Start in the extracted book root. Use a regular user account, PowerShell 7.4 or later, a complete JDK 21 and Maven 3.9.11. Dependencies are downloaded during the first build. The default runs native PostgreSQL 16.12. See the [service guide](../orderflow/README.md) for the optional Docker profile. Use the same profile for every build step. The script invokes the reviewed starter and reference files as source material. It does not generate code from Markdown.

```powershell
$trial = Join-Path $HOME 'orderflow-replay'
$runner = (Resolve-Path ./code/gsd-orderflow/replay.ps1).Path
foreach ($stage in 'Plan','Foundation','Red','Green','Release') {
    pwsh -NoProfile -File $runner -Destination $trial -Step $stage
    if ($LASTEXITCODE) { throw "Stop at $stage and keep the reports" }
    if ($stage -ne 'Release') {
        $answer = Read-Host 'Inspect this stage. Enter next to continue'
        if ($answer -cne 'next') { break }
    }
}
```

For individual commands, substitute the desired step name for the loop variable. Do not restart at Plan in an existing directory. Resume with the next step after a successful checkpoint. Use a new directory after a failed build. Do not point the runner at your live project. The replay needs a new location outside the extracted repository. Keep notes and archived reports elsewhere. Each Maven clean removes the previous target directory.

| Step | Expected observation |
| :--- | :--- |
| Plan | Creates a new workspace containing the frozen planning example and a local replay marker |
| Foundation | A single test checks an initial migration and an unchanged second pass |
| Red | Removes the temporary foundation test, adds the remaining starter sources and expects exactly three named assertion failures in nine tests |
| Green | Changes only OrderService.java in the application, verifies nine results and challenges six report controls |
| Release | Adds ReleaseTest.java from Chapter 90. Twelve tests pass. Public traffic is on hold. |

The marker tracks local progression only. Edits to the expected input files, unexpected files or profile changes stop the next stage. Use a separate copy for edits. Do not run stages concurrently. Each stage compares the trial against the currently supplied source files. Review the release tree before executing it. This comparison does not establish authorship or authenticity.

The synthetic customers and test decoder demonstrate ownership checks. They do not exercise a real identity provider or introduce a payment service. Keep the pending purchase and local creation event separate from a completed sale and delivered message.
