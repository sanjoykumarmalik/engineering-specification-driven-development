# Chapter 81 · OrderFlow workstation

Read the [setup walkthrough](../../book/chapter-81.md) in order. Work on local copies of the [completed build](../orderflow/completed/pom.xml) and the [starter](../orderflow/starter/pom.xml) outside the book.

Use PowerShell executable `pwsh` 7.4 or later, Git, Java 21 and Maven 3.9.11. Execute `mvn clean verify` inside each reviewed copy as a regular user. The reference should pass. In the starter, find a failed order assertion involving unavailable stock. Compare `mvn "-Dtest=ArchitectureTest" test`. The structural test should pass in both. For Docker use the optional `-Pcontainers` profile consistently.

For the live method exercise use Node, npm, npx, uv and Claude Code as recorded in the [Chapter 21 inventory](../chapter-21/specifications/version-record.md). Inspect setup using the [copy-layout probe](../chapter-21/scripts/inspect.ps1). Review [project-context.md](../orderflow/bmad-workshop/_bmad-output/project-context.md) before installing it in the disposable starter. Finish with [handover.md](handover.md).

For a manual session, give a colleague the context, the two test results and the handover sheet. Ask which files would change to fix the failure. Record live BMAD and Claude Code checks as unobserved.
