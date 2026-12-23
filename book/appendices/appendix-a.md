# Appendix A · Preparing a Windows workstation

[Book contents](../contents.md) · [Chapter 104](../chapter-104.md) · [Next appendix](appendix-b.md)

When a new team member joins North, the first milestone is a failing test. A particular failing test. The Chapter 48 starter should display a label from the wrong revision twice in eight examples. If a colleague sees those two failures and then runs the reference successfully, you have both reproduced the same problem.

For Spring Boot, use the [Part XVII setup](../chapter-81.md) and the [OrderFlow prerequisites](../../code/orderflow/README.md) alongside this workstation guide.

## A.1 Choose the smallest setup for today

| Intended work | Install or provide | Proof before moving on |
| :--- | :--- | :--- |
| Read the manuscript | A Markdown viewer | Open a chapter and its PNG preview |
| Run the Java labs | A full JDK 21 and PowerShell 7.4 or a compatible newer 7.x release | Reproduce the two Chapter 48 transcripts |
| Debug in an editor | VS Code and Java language support | Stop at the comparison in Snapshot |
| Work with an assistant | An approved Claude Code installation and access | Inspect a synthetic working directory and its effective permissions |
| Repeat a framework installation | The additional tools in Appendices D–G | Check the specific consumer used by that workshop |

Keep a short path for the extraction. For example, extract the ZIP under `C:\SDD`. The directory immediately containing `book`, `code` and `scripts` is the repository root. Preserve the folder hierarchy. Several later exercises compile classes from earlier chapters.

Use [Microsoft's PowerShell installation guide](https://learn.microsoft.com/en-us/powershell/scripting/install/installing-powershell-on-windows) and your approved JDK distribution. A runtime alone can run compiled programs but lacks the compiler the test runners call. Open a **new** terminal after installation so it receives the current environment.

## A.2 Find the active tools

Open PowerShell 7 in the repository root. Commands throughout these appendices assume this starting location unless a section says otherwise. Run each block in a fresh terminal if you are unsure which directory the previous exercise left active.

```powershell
$PSVersionTable.PSVersion
Get-Location
Get-Command pwsh, java, javac -All | Select-Object Name, Source
java -version
javac -version
Test-Path .\book\contents.md
Test-Path .\code\chapter-48\specifications\cases.md
```

The two path checks should both return True. If the command list shows more than one compiler, inspect the first resolved path. A JAVA_HOME value pointing to one JDK does not establish which executable PowerShell found. Compare results inside the editor and in a separate terminal if they disagree.

The convenience check below deliberately targets Java 21. An environment using another version may be perfectly useful for a different project. Use a dedicated terminal configured for the book before changing shared workstation settings.

```powershell
pwsh -NoProfile -File .\scripts\check-workstation.ps1
if ($LASTEXITCODE -ne 0) { throw 'Inspect the workstation diagnostic' }
```

[Inspect the script](../../scripts/check-workstation.ps1). It resolves three tools, checks the Java versions and compares the starter and reference output with the saved Chapter 48 observations. The final lines should read as follows.

```text
starter Cases = 8, failures = 2
completed Cases = 8, failures = 0
PASS local Java baseline
```

The starter's child process returns 1. The parent returns zero only when that failure is the expected one and the completed program passes. This distinction matters when a compilation error and a deliberately wrong implementation both produce red terminals.

## A.3 Keep three kinds of work separate

Keep the extracted copy intact as a reference. Create a working copy of the specific exercise for changes. Give framework installers their own disposable project outside both directories. An installer may write project instructions, settings and helper scripts that affect subsequent assistant sessions.

For a first experiment, the following creates a new copy without overwriting an earlier attempt. Keep the printed path so you can reopen it.

```powershell
$parent = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $parent -ErrorAction Stop | Out-Null
Copy-Item .\code\chapter-48 $parent -Recurse -ErrorAction Stop
$lab = Join-Path $parent 'chapter-48'
Write-Output $lab
pwsh -NoProfile -File "$lab/scripts/verify.ps1" -Variant completed
if ($LASTEXITCODE) { throw 'Copied lab did not reproduce the reference' }
```

Chapter 48's Java checks can run in isolation. For Chapters 59, 60, 74 and 80 use the complete tree. Temporary directories may be cleared by the operating system. Move work you intend to retain into a project you control.

## A.4 Diagnose the first failure

| Observation | Next useful check |
| :--- | :--- |
| Windows PowerShell opens with version 5.1 | Launch `pwsh` and inspect the version in that process |
| The shell cannot find a script | Check the current directory and whether the archive was fully extracted |
| A policy prevents script execution | Read the script and use the organization's approved execution process |
| Java works but the compiler is missing | Select a full JDK and confirm PATH in the same terminal |
| Reference output differs | Compare the case table, class and runner with an untouched extraction |
| Only framework setup fails | Keep the Java baseline and investigate that tool's dependencies separately |

When requesting help, include the first error, command, exit status and relevant versions. Remove personal paths and customer details. A complete terminal history is rarely necessary.

**Exit check.** A colleague should be able to start a new terminal, locate the repository and reproduce both outcomes without your editor session or a model account. Continue with [Appendix B](appendix-b.md) when that works.

[Book contents](../contents.md) · [Chapter 104](../chapter-104.md) · [Next appendix](appendix-b.md)
