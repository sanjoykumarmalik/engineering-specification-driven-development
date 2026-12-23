# Appendix C · A Claude Code field guide for specification work

[Book contents](../contents.md) · [Previous appendix](appendix-b.md) · [Next appendix](appendix-d.md)

A useful first request for a coding assistant is a prediction. Before asking for a patch, ask which example would distinguish the intended rule from the implementation. At North the answer often reveals whether the assistant has identified the right decision.

## C.1 Prepare a bounded session

Use an approved Claude Code installation and account. Read the [setup guide](https://code.claude.com/docs/en/setup) and [permission guidance](https://code.claude.com/docs/en/permissions) for the client you actually run. Check the installation from your project terminal.

```powershell
claude --version
claude --help
```

Create a fresh synthetic project containing only the inputs needed for the exercise. From the book root, use this example for a blind diagnosis. The reference class and recorded answers stay outside the working folder.

```powershell
$trial = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $trial -ErrorAction Stop | Out-Null
Copy-Item .\code\chapter-48\starter $trial -Recurse
Copy-Item .\code\chapter-48\specifications $trial -Recurse
Copy-Item .\code\chapter-48\starter "$trial/work" -Recurse
Write-Output $trial
```

Inspect parent instructions, active integrations, allowed directories and permissions. A small working directory reduces accidental context. It cannot enforce a security boundary by itself. Use a suitable isolated environment and independently enforced access controls for sensitive work. The project should contain no customer records, tokens or live publishing credentials.

## C.2 A reusable instruction file

The following is the complete [classroom CLAUDE.md example](../../companion/templates/claude-project.md). Copy its contents into a file named `CLAUDE.md` inside the trial folder. Review the file before starting Claude Code there.

```markdown
# North snapshot exercise

Use the synthetic case table in specifications/cases.md as the approved behavior. The first site belongs to the offer and the second to the label. Revisions are opaque tokens.

Begin with a prediction and wait for review. After approval, edit only work/Snapshot.java. Keep the starter and approved examples intact. Do not access external systems or publish changes.

Report changed files, unresolved assumptions and the exact checks actually run. Label every unexecuted check as pending. If a requirement and a test disagree, preserve both and ask the decision owner to resolve the discrepancy.
```

Project instructions describe the working agreement. A protected test suite and an independent runner enforce the important checks. A request to leave a file alone does not make that file immutable.

## C.3 Four requests with different stopping points

### Understand the failure

> Read the starter and the approved cases. Predict the actual result of C02, C03 and C08. Walk through the comparisons using the literal values in each row. Explain which single obligation the three rows test. Do not edit files or run commands.

C03 is the trap. The starter already refreshes for that direction. A diagnosis that predicts three failures deserves another look. Confirm observations independently before accepting a repair.

### Plan a change

> Propose the smallest edit in work/Snapshot.java that makes revision equality decisive. Explain how the change leaves acceptance, withdrawal and wrong-site rejection intact. Identify one compound input missing from the approved examples. Stop after the plan.

An adequate plan preserves the order of the checks. Replacing string ordering with integer ordering still leaves a directional comparison. Require the assistant to explain why both leading and trailing labels must be withheld.

### Implement the accepted plan

> Apply the reviewed comparison change only to work/Snapshot.java. Return the changed expression and a short explanation of its effect. Leave the case files and starter untouched. Report anything that prevents the repair. Do not claim that tests passed unless you have an observed result.

Review the actual diff. Keep a separate terminal at the extracted book root with the original `$trial` variable. The following runs the trusted runner against a disposable copy containing the proposed file. Inspect any proposed source before compiling or executing it. Use only the synthetic classroom code here.

```powershell
$check = Join-Path $trial 'check'
if (Test-Path $check) { throw 'Use a fresh verification directory' }
Copy-Item .\code\chapter-48 $check -Recurse -ErrorAction Stop
New-Item -ItemType Directory "$check/work" -Force | Out-Null
Copy-Item "$trial/work/Snapshot.java" "$check/work/Snapshot.java" -Force
foreach ($suite in 'verify','explore') {
    pwsh -NoProfile -File "$check/scripts/$suite.ps1" -Variant work
    if ($LASTEXITCODE) { throw "Failed $suite" }
}
```

End the assistant session before placing trusted material in that trial directory. In a team pipeline keep verification in a separate protected environment. The local exercise assumes a trusted developer and demonstrates file selection only.

### Review independently

> Review the changed method against the approved cases. Try to find an input where two conditions fail at once. State the expected decision, the branch that determines it and the limitation of your evidence. Produce findings only.

One useful answer compares a withdrawn cross-site offer with a withdrawn same-site offer. Both hide the reference, but their internal decisions must differ. The first is REJECT and the second HIDDEN. That is why the review needs more than a screenshot of an empty screen.

## C.4 Choose the right extension

| Recurring problem | First intervention | Independent check |
| :--- | :--- | :--- |
| The assistant forgets project terminology | Short project instructions | Ask for an example using two actors |
| Reviewers repeat a detailed procedure | A project skill | Invoke it against one known bad artifact |
| A process must run at a tool boundary | A supported hook with a narrowly defined purpose | Exercise denial, failure and ordinary use |
| A reviewer needs evidence outside the directory | A scoped read tool | Check access and returned fields at the service |
| An invalid result must prevent promotion | Required external verification | Submit a deliberately defective candidate |

Use [Chapter 63](../chapter-63.md) for context selection, [Chapter 67](../chapter-67.md) for tool authority and [Chapter 71](../chapter-71.md) for repeated evaluations. Record what the assistant proposed separately from what the runner observed. A reproducible review can survive the loss of the original conversation.

[Book contents](../contents.md) · [Previous appendix](appendix-b.md) · [Next appendix](appendix-d.md)
