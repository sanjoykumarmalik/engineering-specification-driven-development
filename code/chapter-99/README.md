# Chapter 99 · Implementation and archive review

Begin with the [shared replay](../openspec-orderflow/README.md) and [chapter](../../book/chapter-99.md). Keep the live repository separate. The commands below assume the book root, a native PostgreSQL test fixture and a trial that has reached Green.

## Challenge the upper bound before archive

```powershell
$trial = Join-Path $HOME 'orderflow-os-replay'
pwsh -NoProfile -File ./code/chapter-99/boundary.ps1 -Trial $trial
if ($LASTEXITCODE) { throw 'Investigate the boundary case' }
```

The runner copies the trial POM and sources to a temporary directory and adds [UpperBoundTest.java](UpperBoundTest.java). It runs just that example, then removes the temporary directory. Only use a reviewed teaching project. With the container profile add `-Containers`. Expect fifty distinct lines to succeed and fifty-one to be refused with the first purchase intact. This separate run does not change the ordinary nine-test inventory.

## Reconcile a finished classroom archive

After the Archive step run the following.

```powershell
pwsh -NoProfile -File ./code/chapter-99/reconcile.ps1 -Trial $trial -Challenge
if ($LASTEXITCODE) { throw 'Review archived and accepted scenarios' }
```

The reader compares ten pairs of exact requirement and scenario titles with their scenario bodies in the [approved delta](../openspec-orderflow/change/specs/order-placement/spec.md), archived delta and main spec. It ignores blank lines, ordering and text outside the scenario bodies. The three controls change a quantity, duplicate a heading and rename a heading in memory. Expect CHANGED, REPEATED and ABSENT. This narrow reader assumes the supplied headings and flat bullet format. Use a real Markdown parser for a broader format. The check does not prove application behavior or replace review of requirement prose.
