# GSD and Claude Code · Working reference

The book uses OpenGSD Core 1.25.0 in a separate live project. Run `npx '@opengsd/gsd-core@1.25.0' --claude --local` in that repository after reviewing the package. Restart Claude Code and check `/gsd-help`. Earlier installations may use a colon separator. Check the command file for your release before relying on a switch.

| Purpose | Command in Claude Code | Decision or evidence |
| :--- | :--- | :--- |
| Initialize | `/gsd-new-project` | Review the brief, exclusions and numbering |
| Inherit a system | `/gsd-onboard` or `/gsd-map-codebase` | Check assumptions against the repository |
| Inspect known risks | `/gsd-map-codebase --focus concerns` | Identify high-risk seams |
| Compare and refresh | `/gsd-map-codebase --query diff` then `/gsd-map-codebase --query refresh` | Review changes before accepting the updated map |
| Discuss | `/gsd-discuss-phase 1` | Ask about money and state transitions. Use `--assumptions` to challenge defaults |
| Plan | `/gsd-plan-phase 1` | Inspect inputs, files, task checks and wave dependencies |
| Execute | `/gsd-execute-phase 1 --wave 1` | Check actual commits and the summary before continuing |
| Accept | `/gsd-verify-work 2` | Record the actual status, header and response body |
| Repair | `/gsd-plan-phase 2 --gaps` and `/gsd-execute-phase 2 --gaps-only` | Inspect the generated gap plan before execution |
| Review | `/gsd-code-review 2` | Reproduce a finding before accepting a fix |
| Ship | `/gsd-ship 2` | Inspect remote, permissions and change scope before authorizing publication |
| Small change | `/gsd-quick --validate "Correct the local request example"` | Use `--research` for a bounded investigation |
| Diagnose | `/gsd-debug --diagnose "Lowercase currency returned 500"` | Keep the smallest reproducer |
| Investigate the workflow | `/gsd-forensics` | Compare state, running work and Git |
| Replan | `/gsd-phase --insert 2`, `/gsd-phase --edit 3` or `/gsd-phase --remove 4` | Review dependent IDs first. These are alternatives |
| Capture | `/gsd-capture --backlog "Order export"` or `/gsd-capture --seed "Evaluate cursors"` | Keep ideas outside the active phase |
| Locate work | `/gsd-progress` | Review the next action before using `--next` |
| Suspend | `/gsd-pause-work --report` then `/gsd-resume-work` | Confirm branch and working tree |
| Release | `/gsd-audit-milestone`, `/gsd-complete-milestone`, `/gsd-new-milestone` | Resolve blockers before completion. Check Git tag policy |
| Configure | `/gsd-settings` or `/gsd-config --profile balanced` | Review local configuration changes |
| Upgrade | `/gsd-update` | Test in a disposable clone. Review patches before `--reapply` |

## One feature on one page

1. Choose a clean Git root. Confirm the Maven baseline and project instructions. Use one installer version.
2. Start a project or milestone. Reject any requirement without an example and an owner. Store decisions before using Claude Code's `/clear`.
3. Discuss one phase, review its context and clear the conversation. Plan with a small file list, an executable check and a stopping condition for every task.
4. Review the dependency graph. Execute one wave. Compare the Git diff, summary and test report. Repeat for dependent waves.
5. Verify the phase as a user. Convert discrepancies into focused repairs. Perform an independent code review and authorize a PR only after inspecting the destination.
6. Audit requirement coverage and release evidence. Record limitations, approve completion and check any tag before starting the next milestone.

## Recover an interrupted phase

A session stops after the order table was created but before the summary was written. Start with `git status --short`, `git log -5 --oneline` and the last test report. Compare the migration checksum tracked by Flyway with the reviewed source. Do not rerun a task just because its summary is absent. Identify whether the interruption lost code, evidence or a state update. Use the pause and resume commands around a planned break. Use forensics for contradictory workflow state and debug for an application failure.

Suppose the team asks for request replay before the planned paging work. Capture the request first. Record how key scope, stored receipts and data retention change the release. Insert a phase only after approval. Recheck the downstream numbers, plan dependencies, migration filenames, README commands and milestone acceptance list. An approved requirement ID stays stable even if its phase moves.

## Working in waves

A unit test and a documentation example may run independently if they have disjoint files and a shared accepted contract. Two changes to the same POM cannot. Give each worker a separate worktree, target directory, database and server port. Review inherited environment variables before starting services. Run an integrated build after merging. For team repositories, require explicit confirmation before publication, enable plan checking and verification, and review costs before assigning larger models to planning or review. Use the installed profile names. Do not commit individual provider credentials or assume an old configuration field still controls model choice.

## PR review example

A useful PR description names ORD-03, shows the starting state, repeats the cancellation twice, records both 204 responses and shows the unchanged version after the second call. Include a link to the test report, describe the migration and state what remains unverified. Check the diff for unrelated dependency changes. Inspect the actual remote and branch before using any command that creates or updates a PR.
