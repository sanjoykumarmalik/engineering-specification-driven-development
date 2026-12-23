# Chapter 30 · Extending a BMAD PRD Template Without Forking It

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VI · Customizing and Extending BMAD

[← Chapter 29](chapter-29.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-30/README.md) · [Chapter 31 →](chapter-31.md)

## 30.1 The question that came after sign-off

Meera asks during a product interview what happens when the wrong person tries to accept an invitation. The facilitator promises to return to it. By the time the question comes up again the team has agreed on scope and divided the work into epics.

The answer changes the design. The incoming supervisor must see an active offer after somebody else's failed attempt. The team now needs a way to distinguish the intended recipient, preserve the invitation and explain a refusal. Three supposedly finished sections have to be revisited.

Placement matters when a question changes decisions that follow it. North wants ownership evidence immediately after the discussion of invariants. We will test that order in the resolved template.

![A valid extension can load successfully and still ask its question too late.](images/chapter-30/decision.png)

*Figure 30.1 · A valid extension can load successfully and still ask its question too late.* [Mermaid source](images/chapter-30/decision.mmd)

## 30.2 Identify the document you intend to change

The North pilot in Chapter 23 was deliberately small. Imagine that the next initiative combines ownership, shift reporting and supervisor training. The team wants a shared decision across several capabilities. In our BMAD installation the initiative PRD has the template ID `prd`. The one-capability template uses `prd-epic`. An extension to the first is not a global change to every product document.

Use the variables from Chapter 28. The listing tool discovers the installed template libraries. Save the base order before introducing a change.

```powershell
function Get-NorthInitiativeTemplate {
    $list = "$project\_bmad\scripts\list_templates.py"
    $facilitate = "$skills\bmad-facilitate"
    $json = uv run $list --libraries-of $facilitate "$facilitate\assets" --project-root $project --root $skills --template prd
    if ($LASTEXITCODE -ne 0) { throw 'Template lookup failed' }
    return ($json | ConvertFrom-Json).templates[0]
}
$base = Get-NorthInitiativeTemplate
$base.label
$base.facilitation_order
```

Keep the `file` and `source` values in the review notes. A different library can supply a document with the same ID. Knowing the effective source helps explain why a change appears in one project but not another.

## 30.3 First attempt · A placement instruction

[placement-only.md](../code/chapter-30/workshop/placement-only.md)

```markdown
---
extends: prd
---

## Ownership evidence
<!-- Place immediately after Invariants. Ask who owns a pending offer, which actor can change it, and what a denied attempt preserves. Require one losing command and the next valid command. -->
```

Put this version alone into the custom template folder. Do not install both sample files at once. They represent two versions of the same proposal.

```powershell
$library = Join-Path $custom 'facilitate-templates'
New-Item -ItemType Directory -Path $library -Force | Out-Null
$template = Join-Path $library 'prd-north.md'
$examples = "$book\code\chapter-30\workshop"
[IO.File]::Copy("$examples\placement-only.md",$template,$false)
$first = Get-NorthInitiativeTemplate
$first.extensions
$first.facilitation_order
$first.order_problems
```

In the verified snapshot, the new heading appears as `ownership-evidence` at the end of the facilitation sequence. The listing reports no order problems. The comment gives the facilitator guidance, but the structured order still places the question last. A successful schema check cannot know about the team's intended adjacency.

## 30.4 Second attempt · Make the interview order testable

The corrected file explicitly lists the sections in facilitation order. It inherits the existing text and adds a single heading.

[prd-north.md](../code/chapter-30/workshop/prd-north.md)

```markdown
---
extends: prd
facilitation_order: [problem-and-users, journeys, scope-and-non-goals, okrs, invariants, ownership-evidence, shared-nouns-and-seams, capabilities-matrix, epic-map, deferred-decisions-and-risks]
---

## Ownership evidence
<!-- Place immediately after Invariants. Ask who owns a pending offer, which actor can change it, and what a denied attempt preserves. Require one losing command and the next valid command. -->
```

Replace only the disposable example file created in the preceding step. Compare the entire sequence. A two-heading comparison would pass if every later section vanished.

```powershell
Copy-Item "$examples\prd-north.md" $template -Force
$next = Get-NorthInitiativeTemplate
$expected = ($base.facilitation_order -join ',').Replace('invariants,','invariants,ownership-evidence,')
if (($next.facilitation_order -join ',') -ne $expected) { throw 'Review the new order' }
if ($next.removed.Count -or $next.order_problems.Count) { throw 'Inspect the merged sections' }
$next.facilitation_order
```

The cost of the explicit list is maintenance. If a future template introduces a new section, yesterday's list may omit or reorder it. The Chapter 33 rehearsal compares against a clean base from the installation under test. That makes the cost visible during an upgrade.

### Rehearse the interview

Ask the PM to facilitate an initiative PRD. Give it three capabilities and one cross-cutting invariant. When it asks about ownership, answer with a person, a failed action and a later successful action. For example, Meera offers to Ravi. Anika's acceptance is refused. Ravi accepts at the original offered revision.

A useful resulting section names who can act, who cannot, and which facts survive. “Follow the access policy” is too vague for a developer to derive the second command. Ask the facilitator to identify what would make the story false.

## 30.5 Java workshop · SectionOrder

**Working directory** · [code/chapter-30](../code/chapter-30/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Lowercase tokens are the normalized facilitation sequence. The exercise requires exactly one invariants anchor and one ownership section immediately after it. Other section IDs may intervene elsewhere.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | invariants ownership | OK | Adjacent |
| C02 | goals invariants ownership scope | OK | Other headings |
| C03 | ownership invariants | ORDER | Reversed |
| C04 | invariants scope ownership | ORDER | Too late |
| C05 | invariants | SECTION | Missing extension |
| C06 | ownership | ANCHOR | Base heading removed |
| C07 | invariants ownership ownership | SECTION | Duplicate |
| C08 | invariants invariants ownership | ANCHOR | Ambiguous anchor |

**Claude Code review brief**

> Predict the outcome for a duplicate anchor, an appended section and an adjacent section. Explain why a successful listing command cannot establish all three requirements.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-30/starter/SectionOrder.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected ORDER, saw OK
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

The starter accepts any positive distance. That includes the first attempt's appended heading. Require a distance of one. Keep the duplicate checks because an index lookup alone can conceal a second occurrence. The Java model shortens the actual section ID to ownership.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/SectionOrder.java`. Keep the [case table](../code/chapter-30/specifications/cases.md) and [test reader](../code/chapter-30/tests/Checks.java) unchanged. Run these commands after the repair.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

**Expected for each variant** · `Cases = 8, failures = 0` · exit 0

### Complete reference implementation

```java
import java.util.*;

public final class SectionOrder {
    public static String run(String input) {
        var ids = List.of(input.split(" "));
        if (Collections.frequency(ids, "invariants") != 1) return "ANCHOR";
        if (Collections.frequency(ids, "ownership") != 1) return "SECTION";
        int delta = ids.indexOf("ownership") - ids.indexOf("invariants");
        return delta == 1 ? "OK" : "ORDER";
    }
}
```

## 30.6 Can an upstream insertion move the question?

Place unrelated sections before the pair and then between the two headings. Only the second placement breaks the agreed interview sequence. Adjacency is a local editorial decision. A team requiring only eventual coverage could relax it.

Run the [generated checks](../code/chapter-30/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for invariants item0 ownership
Expected ORDER, saw OK
Checks = 40, failures = 20
```

The reference result is `Checks = 40, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = SectionOrder.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 20; n++) {
            var labels = new StringBuilder();
            for (int i = 0; i < n; i++) labels.append("item").append(i).append(" ");
            expect(labels + "invariants ownership", "OK");
            expect("invariants " + labels + "ownership", "ORDER");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 30.7 What the experiment did and did not settle

**Does this guarantee final page order?** We inspected the order in which the facilitator is asked to cover sections. The final rendering can have a distinct layout. Inspect a generated document separately before making a promise about its page order.

**Would a complete template copy solve the problem?** It would give the team local control over every paragraph. It would also require somebody to compare future upstream text with the copy. Here one section and an explicit sequence express the intent with a smaller maintenance burden.

**What if different teams want different questions?** Choose a separate document variant when the audiences truly need different interviews. A shared extension should represent a decision that applies to all users of the targeted template in that project.

The product interview now asks for evidence. A change can still contradict the answer. The next chapter places a specific challenge inside the Build review.

[← Chapter 29](chapter-29.md) · [Contents](contents.md) · [Chapter 31 →](chapter-31.md)
