# Chapter 22 · Adopting BMAD in an Existing Repository

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part V · BMAD Method

[← Chapter 21](chapter-21.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-22/README.md) · [Chapter 23 →](chapter-23.md)

## 22.1 The bug that became a convention

Ravi's first draft of the repository guide says, “The review desk lists every open review episode.” He can point to the exact loop that does it. Meera opens a South warehouse record from the North desk and asks whether the new guide is supposed to authorize that.

The loop describes what happens today. Turning it into project guidance would teach the next developer to preserve a defect.

This is the hardest part of introducing a specification workflow into a mature repository. A codebase contains carefully chosen rules, temporary workarounds, historical accidents and bugs. They often look identical in a search result. You need a way to decide which ones belong in the next change.

![A disagreement between code and an approved example deserves a decision before it becomes guidance.](images/chapter-22/decision.png)

*Figure 22.1 · A disagreement between code and an approved example deserves a decision before it becomes guidance.* [Mermaid source](images/chapter-22/decision.mmd)

## 22.2 Follow one obligation through the repository

Start with [ROUTE-01](../code/chapter-07/specifications/ROUTE-01.md). A routing decision can end in review. What does a person see next? Chapter 7 helps establish why the episode still matters. It cannot tell us who is entitled to see it. That is a separate decision.

For this exercise, North and South belong to the same tenant. An authenticated supervisor has one assigned site. An episode belongs to a site, carries a local identifier and has a routing outcome and a lifecycle state. A review that has already closed belongs in history. A delivered episode has no place in the active review queue.

Read [the context review](../code/chapter-22/specifications/context-review.md). Notice how little of the proposed guidance describes classes. It protects a decision that would survive a rewrite of the queue.

### A small enough first import

Use the initialized Chapter 21 workshop. In the same terminal copy the learner files. Leave the completed class outside the workshop. Take a local baseline after reviewing the selected paths.

```powershell
Set-Location $desk
$source = Join-Path $book 'code\chapter-22'
New-Item -ItemType Directory -Path queue | Out-Null
foreach ($name in 'starter','tests','scripts','specifications') {
    Copy-Item (Join-Path $source $name) .\queue -Recurse
}
Copy-Item .\queue\starter .\queue\work -Recurse
git add -- queue
git diff --cached --stat
```

The context review contains a link to Chapter 7 in the book. Consult it in the original tree. In a separate copy, identify it explicitly as external evidence. Do not give the model access to an entire corporate repository to settle one question about visibility.

Open Claude Code in the workshop root and invoke `/bmad-project-context`. For the [project-context workflow](https://docs.bmad-method.org/existing-codebases/set-and-maintain-project-context/), constrain the discovery to the sample and give the following direction.

> Examine queue/starter, queue/tests and queue/specifications. Before writing project guidance, separate observed implementation, approved scenarios and assumptions. Show the evidence for each statement. Flag conflicts for my decision. Keep the working files unchanged.

Inspect the proposed guidance in `AGENTS.md`. Preserve unrelated instructions when updating a managed section. For the Claude Code exercise explicitly ask the session to read the reviewed file, or import it from project `CLAUDE.md` using `@AGENTS.md`. Check the effective instructions in a fresh session. A file sitting in the repository tells you very little about what the session actually used.

### One record, two possible keys

Consider North E41 and South E41. A map keyed only by episode ID may merge their records before the site filter runs. If South is closed, North can disappear. If South is open, a user can see a case that belongs elsewhere. Applying a site filter to the surviving record cannot recover the overwritten entry.

Our reader visits the original rows, filters by site and state, then deduplicates the surviving identifiers. That order is safe within the single-site output contract. If the same API later combines several sites, return a scoped identifier and revisit pagination, sorting and cache keys.

### Decide what to leave out of project context

A tempting first project guide contains the current warehouse manager's name, every queue field, the disputed definition of a closed case and a rule requiring all teams to sort identifiers lexically. Each sentence probably came from a real conversation. Each has a different useful lifetime.

| Candidate fact | Better home | Reason |
| :--- | :--- | :--- |
| Current duty lead | Operational roster | The value can change during a shift. |
| Trusted site restriction | Project guidance and acceptance cases | A breach crosses a visibility boundary. |
| Lexical ordering for this view | View specification | Another view may order by age. |
| Temporary omission of closed history | Product decision record | Scope may change when history becomes available. |
| Exact line containing the defect | Review finding against one revision | The location changes as soon as the code is edited. |

The practical test is to imagine the same instruction being applied to a second feature. Would it still help? A requirement to respect the caller's authorized site is useful for an export. A requirement to sort exports by local identifier may actively conflict with a new audit requirement to sort by event time.

After repairing the reader, give a fresh session a proposed feature that exports review history. Ask it to name which rules transfer and which need a decision. A strong answer preserves site isolation, questions whether closed cases belong in the export, and asks about ordering. If it simply copies the active queue filter, the project context may be too specific.

## 22.3 Lab · Reconstruct the authorized queue

Open `code/chapter-22` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-22/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Before the colon is the authorized site. The remaining rows are site/episode/status/open-or-closed. Each key represents one snapshot with possible identical duplicates. No conflicting duplicates. Output is a lexically sorted list of eligible episode IDs.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | N:N/E41/REVIEW/open | E41 | Open review visible |
| C02 | N:S/E99/REVIEW/open | EMPTY | A different site |
| C03 | N:N/E41/REVIEW/closed | EMPTY | Closed history excluded |
| C04 | N:N/E41/DELIVERED/open | EMPTY | Delivered case outside queue |
| C05 | N:N/E52/REVIEW/open S/E40/REVIEW/open N/E41/REVIEW/open | E41,E52 | Mixed list |
| C06 | S:N/E41/REVIEW/open S/E41/REVIEW/closed | EMPTY | Same local identifier |
| C07 | N:N/E41/REVIEW/open N/E41/REVIEW/open | E41 | Identical repeated record |
| C08 | S:S/E77/REVIEW/open | E77 | Other site has its own queue |

### Review with Claude Code

> Walk through C06 in input order. Explain which site owns each E41 and why the result must be empty. Identify the trusted input. Do not change files.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-22/starter/ReviewQueue.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
FAIL C02 expected EMPTY, saw E99
PASS C03
PASS C04
FAIL C05 expected E41,E52, saw E40,E41,E52
FAIL C06 expected EMPTY, saw E41
PASS C07
PASS C08
Cases = 8, failures = 3
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter examines the routing outcome and the lifecycle flag. It even computes a site comparison. Follow that local variable to the conditional. A variable named `sameSite` has no effect until the filter uses it. Require all three conditions before adding an identifier.

### Verify the change

Edit only `work/ReviewQueue.java` for the repair. Leave the approved cases and [runner](../code/chapter-22/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-22/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class ReviewQueue {
    public static String run(String input) {
        var parts = input.split(":");
        var visible = new TreeSet<String>();
        for (String item : parts[1].split(" ")) {
            var row = item.split("/");
            boolean sameSite = row[0].equals(parts[0]);
            if (sameSite && row[2].equals("REVIEW") && row[3].equals("open")) {
                visible.add(row[1]);
            }
        }
        return visible.isEmpty() ? "EMPTY" : String.join(",", visible);
    }
}
```

### Additional experiment · Can another site's workload change my queue?

Suppose North has a single eligible case. South opens twenty more cases while North's data stays fixed. A supervisor at North should see exactly the same result. Insert foreign records both before and after the local one to detect accidental dependence on source order.

One foreign identifier deliberately matches the local ID. The output contains only local identifiers, so that collision could hide a foreign row in a set. The third assertion removes the local record altogether. An empty answer now becomes essential. This is why testing only mixed queues can give a false sense of isolation.

This property covers returned identifiers. A response might still reveal a global count, a foreign page token or timing information. Review those fields independently when extending the projection to an API.

Run [the experiment](../code/chapter-22/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for N:N/E41/REVIEW/open S/E30/REVIEW/open
Expected E41, saw E30,E41
Checks = 60, failures = 58
```

**Reference observation**

```text
Checks = 60, failures = 0
```

The [PowerShell runner](../code/chapter-22/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ReviewQueue.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        String local = "N/E41/REVIEW/open";
        for (int id = 30; id < 50; id++) {
            String foreign = "S/E" + id + "/REVIEW/open";
            expect("N:" + local + " " + foreign, "E41");
            expect("N:" + foreign + " " + local, "E41");
            expect("N:" + foreign, "EMPTY");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 22.4 Review the proposed change like a maintainer

Ask for a diff with the smallest change that fixes C02, C05 and C06. A rewrite to normalize all rows into a new map introduces a second decision about duplicate handling. A site check at the existing filter keeps that decision out of this repair.

**Exercise.** A teammate suggests a database query returning the first 50 open reviews across the tenant. The application will filter that page by site. Give a counterexample.

**Worked answer.** South owns the first 50 rows. North owns row 51. North sees an empty desk although it has open work. Apply authorization and eligibility before limiting the result. Use a stable ordering with a unique tie-breaker for pagination. Then test page boundaries with interleaved sites.

**Exercise.** Which sentence belongs in durable project guidance?

“Use a TreeSet” ties guidance to this implementation. “The desk displays only eligible cases within the authorized site” survives a change in collection or storage. Document lexical sorting separately if a consumer depends on it.

The repaired desk can show the right cases. Meera still has no idea whether anyone is working on them. That distinction becomes the central decision in the product requirements document.

[← Chapter 21](chapter-21.md) · [Contents](contents.md) · [Chapter 23 →](chapter-23.md)
