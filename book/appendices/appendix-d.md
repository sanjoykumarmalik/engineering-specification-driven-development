# Appendix D · BMAD Method reference and customization checks

[Book contents](../contents.md) · [Previous appendix](appendix-c.md) · [Next appendix](appendix-e.md)

A story can be technically clear yet leave the losing actor out of the conversation. Meera may withdraw an invitation. Can Ravi withdraw it on her behalf? When the answer is no, which fields stay unchanged? This is the question North adds to its BMAD workshop.

## D.1 Identify the installation

The book uses BMAD Method 7.2.1. The [version record](../../code/chapter-21/specifications/version-record.md) identifies the source revision, selected modules and preparation method. It also documents a certificate error in the original installer run and the use of a pinned upstream source archive. The rehearsal described here was run against the prepared local workshop. Check the [official installation guide](https://docs.bmad-method.org/start/install-bmad/) before adapting it to another release.

Use [Chapter 21](../chapter-21.md) for the installation procedure. The pinned project-local installation command used as the starting point in the book is shown below. Run it only in a new, disposable Git project after reviewing the package. Provision Git, Node, npm, npx and uv first. For an interactive session you also need an approved Claude Code installation.

```powershell
npx bmad-method@7.2.1 install -m method -t claude-code --copy --no-telemetry -y
if ($LASTEXITCODE) { throw 'Inspect installation before continuing' }
```

In the workshop directory, inspect what was installed before asking an assistant to begin.

```powershell
$required = @(
    '.claude/skills/bmad-build/SKILL.md',
    '.claude/skills/bmad-agent-pm/SKILL.md',
    '.claude/skills/bmad-agent-architect/SKILL.md',
    '_bmad/config.toml',
    '_bmad/scripts/resolve_customization.py'
)
foreach ($file in $required) {
    if (!(Test-Path $file -PathType Leaf)) { throw "Missing $file" }
    Get-Item $file | Select-Object FullName, Length
}
```

A skill visible in one checkout can be absent from another. Confirm the project root in the terminal where you start Claude Code. Use `/bmad` for orientation in the recorded setup. For the customization discussion, inspect the installed `bmad-customize` skill before trying `/bmad-customize`.

## D.2 Locate the smallest useful change

| Need | Book example | What proves the change reached its consumer |
| :--- | :--- | :--- |
| Change the build route | [Team file](../../code/chapter-28/workshop/bmad-build.toml) and [personal file](../../code/chapter-28/workshop/bmad-build.user.toml) | Effective route plus the ordered facts |
| Ask a question of specific roles | [Scoped rules](../../code/chapter-29/workshop/rules.toml) | PM and architect receive it once, developer does not |
| Change the sequence of a product interview | [PRD template](../../code/chapter-30/workshop/prd-north.md) | Ownership evidence immediately follows invariants |
| Add an ownership reviewer | [Review customization](../../code/chapter-31/workshop/bmad-build.toml) | Existing review lenses survive and the new one appears in rendered guidance |
| Check whether a clause has two witnesses | [StoryGate](../../code/chapter-32/completed/StoryGate.java) | A missing witness produces a named gap |

The two Build examples in Chapters 28 and 31 share a destination name. Copying the second over the first replaces the file. The rehearsal deliberately changes experiments. For a real team project, integrate the intended settings in one reviewed file and recheck the effective configuration.

### Read precedence from the result

The classroom baseline reports route `auto`. The team file selects `full`. The personal file selects `oneshot`. With both present, the personal route wins and two persistent facts remain. Removing the personal file exposes the team route again. Treat that as an observation about those fields in this installation. Test other fields before assuming they combine the same way.

### Check the interview position

A new question can exist and still arrive too late. The [placement-only control](../../code/chapter-30/workshop/placement-only.md) leaves the ownership question at the end. The complete version places it after the invariants. Ask a product owner to rehearse the interview. Does the team settle who can withdraw before it chooses the implementation? That is a more informative outcome than finding the heading somewhere in a document.

## D.3 Exercise the independent story check

From the book root, run the supplied file-based checker. It has no dependency on an assistant session.

```powershell
$lab = '.\code\chapter-32'
java "$lab/completed/StoryGate.java" "$lab/workshop/incomplete.txt"
$LASTEXITCODE
java "$lab/completed/StoryGate.java" "$lab/workshop/accepted.txt"
$LASTEXITCODE
```

The expected results are `GAP AC2` with status 1 and `MAPPED` with status 0. Each token has an acceptance-clause ID and two different case IDs. A dash marks missing evidence. The checker validates the mapping format, detects repeated clauses and rejects reuse of one case on both sides of a clause.

Try removing the entire AC2 token on paper. The remaining entries can still be well formed. StoryGate has no independent list of mandatory clauses. Compare the register against the reviewed inventory before accepting the result. Even two distinct case IDs can describe two permitted actions and omit refusal altogether.

## D.4 Rehearse and remove the customization

From the book root, supply the absolute path to a clean Chapter 21 project. The [rehearsal](../../code/chapter-33/scripts/rehearse.ps1) expects an empty custom area apart from its ignore file. It works in a temporary copy and uses uv to run the prepared Python tools.

```powershell
$project = Read-Host 'Full path to the clean BMAD workshop'
pwsh -NoProfile -File .\code\chapter-33\scripts\rehearse.ps1 -Project $project
if ($LASTEXITCODE) { throw 'Inspect the first unexpected BMAD observation' }
```

Look for the rendered ownership review, workflow rollback and template rollback. The reference rehearsal checks 12 observations. It does not establish that a model will consistently ask the question. Use a second, assisted exercise with a known ambiguous story and compare its result with a clear control story. Record both.

**Handoff question.** If the team removed your customization tomorrow, what exact mistake could slip through? At North, a recipient could be allowed to withdraw an invitation and change ownership. The strongest demonstration is the rejected operation together with the unchanged owner and pending recipient.

[Book contents](../contents.md) · [Previous appendix](appendix-c.md) · [Next appendix](appendix-e.md)
