# Retry investigation with GSD Core

The two plans describe a discovery phase. They do not authorize a service change. Use a disposable copy of the chapter directory and its sibling orderflow directory when recording results. The existing service deliberately has no retry identity.

From this chapter folder with JDK 21, Maven 3.9.11 and PowerShell 7.4+, run the following.

```powershell
pwsh -NoProfile -File ./characterize.ps1
if ($LASTEXITCODE) { throw 'Cannot establish the service baseline' }
java RetryDecision.java
if ($LASTEXITCODE) { throw 'Review proposal examples' }
```

The Spring test uses an isolated copy of the completed service. It must observe two orders. Use -Containers for the Docker-backed test profile. The sequential Java model demonstrates eleven proposed decisions without modifying the service. A run against a service that already implements retries will need a revised characterization.

Use [Chapter 34](../../book/chapter-34.md) to prepare a trusted GSD Core 1.25.0 local installation. With Git and Node present, run the following against the folder containing .claude. Change the location if necessary.

```powershell
pwsh -NoProfile -File ./check-plans.ps1 -Project "$HOME/north-reference"
if ($LASTEXITCODE) { throw 'Inspect plan structure and completeness' }
```

Expect two structurally valid plans, two waves and an incomplete phase. The checker copies the authored plans only and invokes the installed helper in a temporary Git project. Do not execute plan tasks in the temporary directory. The full lab files are required. See [Chapter 86](../../book/chapter-86.md) for live onboarding and evidence review.
