# Appendix K · Troubleshooting from the first failed observation

[Book contents](../contents.md) · [Previous appendix](appendix-j.md) · [Next appendix](appendix-l.md)

Start with the earliest observation you cannot reproduce. If a review report is missing, it is tempting to rerun the last command. That can overwrite the evidence that would explain why the report disappeared. Preserve the candidate identity, current files, first diagnostic and process status before making another attempt.

![Diagnostic sequence](../images/appendices/diagnosis.png)

*Figure K.1 · Establish the local baseline, effective input and actual consumer before investigating the business decision.* [Mermaid source](../images/appendices/diagnosis.mmd)

## K.1 Run the smallest useful check

In a clean extraction, start at the repository root. The following command needs PowerShell 7.4 and JDK 21. It does not require a live assistant, package installation or connection to a tracker.

```powershell
pwsh -NoProfile -File .\scripts\verify-appendices.ps1
$LASTEXITCODE
```

The [verification script](../../scripts/verify-appendices.ps1) executes the workstation check, five readiness controls, the Chapter 74 policy comparison and the offline Chapter 80 capstone. A normal result includes `STOP isolation` and `WRONG R1` because deliberately bad inputs must be caught. Look for `PASS appendix exercises` and exit zero at the end.

If you only want to check the shell and compiler, use `scripts/check-workstation.ps1`. The optional framework installations are checked separately in Appendices D–G.

## K.2 Workstation and Java

| Symptom | Likely distinction | Action |
| :--- | :--- | :--- |
| The script path cannot be found | Archive root versus repository root | Check for `book/contents.md` and the `scripts` folder under the same root |
| Java starts but javac fails | Runtime versus development kit | Inspect both resolved executable paths in this terminal |
| The editor shows duplicate classes | Several variants share a class name | Open only the work folder or compile the selected variant |
| A reported failure lacks a case count | Build or input failure versus a behavioral failure | Find the first error before any PASS lines |
| A changed program still returns the old answer | Wrong variant or stale output | Run the work variant through the supplied script |
| An extra case is ignored | The wrong table was selected | Check the actual argument passed to Checks.java |
| A row with a pipe fails parsing | Classroom row format versus general Markdown | Inspect the exact header, delimiter count and ID uniqueness |
| A path works in one terminal only | Different process environments | Compare PATH and reopen the terminal after setup |

The Chapter 48 table reader expects a simple four-column Markdown file. Embedded pipes, changed headings or repeated IDs can fail before the program reaches a behavioral assertion. A formatting failure establishes nothing about the pending-offer rule.

## K.3 Assistant and framework symptoms

| Symptom | First inspection | Controlled experiment |
| :--- | :--- | :--- |
| A Claude Code skill is missing | Active directory and project integration files | Inspect the installed skill in the intended checkout |
| BMAD uses a surprising build route | Team and personal settings | In a copy, remove only the personal layer and resolve again |
| The BMAD interview asks the question too late | Effective facilitation sequence | Compare the placement-only and complete template |
| A GSD plan receives the same note twice | Marker, position and prior changes | Run the adapter twice on a disposable plan and compare bytes |
| A valid GSD plan does not close the phase | Expected execution summaries | Compare planned work with the observed summary inventory |
| OpenSpec accepts a wrong register | Dependency presence versus meaning | Reverse R1 and run the external checker |
| Archive succeeded but strict validation fails | Resulting capability purpose | Inspect the new current spec and archive before any retry |
| Spec Kit ignores a new default | Selected override and generated file age | Resolve without the override in a copy and create a fresh feature |
| Setup returned JSON but tasks are missing | Template material versus persisted tasks | Check the actual feature directory and required-task prerequisite |

Read the relevant appendix for the pinned executable and working directory. A modern command from another release may produce a different result even with a perfectly valid project.

## K.4 Three failure investigations

### The result is green for the wrong subject

Find the implementation revision, approved examples, policy and runner version recorded with the report. Compare them with the candidate selected for review. If the subject is different, do not reuse the green result without an explicit, reviewed reuse rule. Recover the tested object or replay the checks on the selected candidate. [Chapter 68](../chapter-68.md) traces the relationship through deployment.

### A label is hidden for the wrong reason

Run Chapter 48 C06. The result is REJECT because the sites differ. A screenshot of a blank label would look much the same after a legitimate withdrawal. Repeat with the same site and a withdrawn offer. Now expect HIDDEN. Check the internal result and the user-visible absence separately. If a browser already displayed the label, inspect whether the previous content was cleared.

### A remote write timed out

Preserve the original operation identity. Ask the destination whether it accepted that operation. If confirmed, reconcile the receipt without repeating the action. If the answer is unavailable, determine whether replay is still protected by the destination's contract. An expired duplicate window or changed payload calls for an authorized recovery decision. Use the [recovery card](../../companion/templates/recovery.md).

## K.5 Submit a useful defect report

Include the exact working directory relative to the repository, selected variant, command, tool versions, expected result, first observed disagreement and exit status. Attach a minimal synthetic fixture. State whether the defect occurs in a clean copy and which earlier step still passes.

A useful example is “Chapter 48, starter, C02, offer 4 and label 5, expected REFRESH, observed SHOW N/E41@4. C01 still passes.” That gives the recipient a single controlled disagreement. “The workflow is broken” gives them an investigation they must begin from scratch.

When the issue involves a shared system, remove customer data, private paths and credentials from the report. Keep restricted diagnostics in the authorized location and reference them through the team's normal process.

[Book contents](../contents.md) · [Previous appendix](appendix-j.md) · [Next appendix](appendix-l.md)
