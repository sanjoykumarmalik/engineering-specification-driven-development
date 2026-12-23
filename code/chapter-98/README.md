# Chapter 98 · Challenge a proposed contract

Read [Chapter 98](../../book/chapter-98.md) and the [reference change](../openspec-orderflow/change/proposal.md). This optional experiment reads the four authored artifacts. It runs OpenSpec 2.4.1 in a temporary Git project, changes copies of the specification, then removes that temporary project. No Maven build, live assistant or active trial is required.

Use PowerShell 7.4+, Node, Git and the trusted local OpenSpec CLI from Chapter 97. From the book root run the following.

```powershell
$cli = Join-Path $HOME 'orderflow-os-tools/node_modules/.bin/openspec.cmd'
pwsh -NoProfile -File ./code/chapter-98/check.ps1 -Cli $cli
if ($LASTEXITCODE) { throw 'Inspect the validation result and CLI version' }
```

| Copy | Strict validation | Extra review |
| :--- | :--- | :--- |
| original | True | MATCH |
| unillustrated | False | NO_SCENARIOS |
| one-missing | True | INVENTORY |
| changed-answer | True | OUTCOME |
| restored | True | MATCH |

The reader expects the supplied headings, a particular scenario count and one exact outcome line. It demonstrates a second, deliberately limited check. It cannot judge an arbitrary specification, the validity of a business decision or the correctness of an application. The negative case checks the specific missing-scenario error. Other CLI failures must be investigated.

The optional `-Source` parameter selects a separate trusted copy of the teaching change for local exercises. Do not point it at a real project containing customer information. Keep the [local replay](../openspec-orderflow/README.md) at Propose until Chapter 99.
