# Chapter 31 · Adding a Review Lens to BMAD Build

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VI · Customizing and Extending BMAD

[← Chapter 30](chapter-30.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-31/README.md) · [Chapter 32 →](chapter-32.md)

## 31.1 A reviewer with one job

The team's general code review catches a confusing variable name, two missing assertions and a branch that can never run. The patch still allows somebody other than the intended recipient to consume an offer.

It is tempting to add “check authorization carefully” to every review prompt. Try assigning one reviewer a much narrower job. Give that reviewer two possible winners, one unauthorized observer and the exact state that a failed attempt must preserve. Ask for a counterexample in the smallest possible history.

BMAD Build calls these specialized perspectives review lenses. We will add one to the thorough review set and examine the actual rendered step. Then we will ask what further evidence is needed to show that the reviewer did useful work.

![Registration in the thorough set matters only when the workflow selects that set.](images/chapter-31/decision.png)

*Figure 31.1 · Registration in the thorough set matters only when the workflow selects that set.* [Mermaid source](images/chapter-31/decision.mmd)

## 31.2 Find the extension point

Open the installed `bmad-build/customize.toml`. Search for `review`, `quick_lenses` and `thorough_lenses`. The checked snapshot provides distinct sets. The default review selection is quick. The routing choice and the review choice are separate fields. Setting the execution route to full by itself does not establish that the thorough review ran.

Inspect the current inventory before making a change. Use the variables established in Chapter 28. Leave the personal override disabled.

```powershell
function Read-NorthBuild {
    $raw = uv run $resolve --project-root $project --skill "$skills\bmad-build" --key workflow --no-workspace
    if ($LASTEXITCODE -ne 0) { throw 'Unable to resolve the workflow' }
    return ($raw | ConvertFrom-Json).workflow
}
$prior = Read-NorthBuild
$prior.review
$prior.thorough_lenses | Select-Object id,name
```

In the reference installation the thorough set has four IDs. They cover a fresh review, edge cases, missing verification and intent alignment. Extend the set with a new stable ID. An existing ID has replacement semantics in this array of tables. Reusing a name that sounds close enough could silently displace the earlier reviewer.

### The complete team file

[bmad-build.toml](../code/chapter-31/workshop/bmad-build.toml)

```toml
[workflow]
route = "full"
review = "thorough"
persistent_facts = ["North keeps approved cases separate from working code."]

[[workflow.thorough_lenses]]
id = "north-ownership"
name = "North ownership reviewer"
instruction = """
Inspect the unified diff at {diff_file} against the intent below.
{verbatim_intent}
Check withdrawal by the owner and acceptance by the target in both orders.
Report the earliest divergent state, a witness and any untested assumption.
Read only. Do not execute commands, change files or approve deployment.
"""
```

This file includes Chapter 28's team route and fact. We are replacing our own instructional example. In an existing project, review and merge the change against the actual team settings. The placeholders for the diff and intent belong to the workflow. Do not substitute the current checkout's path while authoring the reusable file.

## 31.3 Prove that the registered reviewer reaches the review step

Run these commands only in the disposable manual project. The first command writes over the Chapter 28 sample.

```powershell
Copy-Item "$book\code\chapter-31\workshop\bmad-build.toml" "$custom\bmad-build.toml" -Force
uv run $resolve --project-root $project --skill "$skills\bmad-build" --check --no-workspace
$current = Read-NorthBuild
$expected = @($prior.thorough_lenses.id) + 'north-ownership'
if (($expected -join ',') -ne ($current.thorough_lenses.id -join ',')) { throw 'Review the lens inventory' }
if ($current.review -ne 'thorough') { throw 'Wrong review selection' }
uv run "$project\_bmad\scripts\render_skill.py" --project-root $project --skill "$skills\bmad-build" --require-version 2
```

Open the first-step path returned by the renderer and inspect the sibling `step-04-review.md` in that particular rendering. Look for `North ownership reviewer`. A search through all previous render directories can find an obsolete draft. This matters especially when testing removal.

| Observation | Inference it supports |
| :--- | :--- |
| The resolver accepts the table. | The shape is recognized. |
| The merged list contains each original ID and one addition. | The registration survived composition. |
| The new heading appears in the active review step. | The instruction reached rendered material. |
| A review identifies the deliberately incorrect actor. | The exercise elicited a useful finding in that run. |
| A repaired candidate passes the independent cases. | The observed examples now agree with the contract. |

### Challenge the lens

In a disposable Build session supply HAND-4 and a candidate that lets Ravi withdraw. Ask for an inspection before changing code. A useful finding names the action, actor, revision and consequence. “Ravi can withdraw at 4, which clears Meera's invitation without her request” is sufficient to reproduce the problem.

For the negative control, give the reviewer a candidate where Anika is denied and the rejection is recorded only in a separate audit record. A finding that any audit entry violates the unchanged-state requirement may be a false positive. Ask whether the business revision or pending recipient changed.

Run the same challenge with the original review settings. If both configurations catch the same defect, report the result honestly. The new lens might still improve clarity. It may also be unnecessary overhead.

## 31.4 Java workshop · ReviewSet

**Working directory** · [code/chapter-31](../code/chapter-31/README.md) · JDK 21 and PowerShell 7

### Make a prediction

The first token selects quick or thorough. Later tokens are simplified lens IDs. Quick needs base. Thorough needs edge, gap and owner. This illustrative subset differs from the complete installed inventory.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | quick base | READY | Quick contract |
| C02 | quick owner | MISSING base | Wrong set |
| C03 | thorough edge gap | MISSING owner | Extension absent |
| C04 | thorough edge gap owner | READY | All present |
| C05 | thorough owner | MISSING edge,gap | Base lenses lost |
| C06 | thorough gap gap edge | MISSING owner | Count hides omission |
| C07 | thorough base | MISSING edge,gap,owner | Wrong mode |
| C08 | thorough owner gap edge extra | READY | Extra review permitted |

**Claude Code review brief**

> Distinguish selection of a review set from the presence of the required reviewers. Find a case where the report count looks adequate but a required perspective is missing.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-31/starter/ReviewSet.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected MISSING owner, saw READY
PASS C04
PASS C05
FAIL C06 expected MISSING owner, saw READY
FAIL C07 expected MISSING edge,gap,owner, saw MISSING edge,gap
PASS C08
Cases = 8, failures = 3
```

The starter omits owner from the thorough requirements. Adding more entries to the observed list cannot repair an incomplete definition of the expected set. Update the contract for thorough mode. Leave the quick mode alone.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ReviewSet.java`. Keep the [case table](../code/chapter-31/specifications/cases.md) and [test reader](../code/chapter-31/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class ReviewSet {
    public static String run(String input) {
        String[] p = input.split(" ");
        var required = new TreeSet<>(p[0].equals("quick")
                ? List.of("base") : List.of("edge", "gap", "owner"));
        for (int i = 1; i < p.length; i++) required.remove(p[i]);
        return required.isEmpty() ? "READY" : "MISSING " + String.join(",", required);
    }
}
```

## 31.5 Could a long review still omit the ownership check?

Add arbitrary reviewers. The contract names required capabilities, so the number of reports cannot compensate for a missing check. In the actual workflow, verify invocation and output as well as registration.

Run the [generated checks](../code/chapter-31/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for thorough edge gap extra
Expected MISSING owner, saw READY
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
        String actual = ReviewSet.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 20; i++) {
            String list = "thorough edge gap" + " extra".repeat(i);
            expect(list, "MISSING owner");
            expect(list + " owner", "READY");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 31.6 Evaluate the cost of a permanent reviewer

Record the number of actionable findings, duplicates already found by another reviewer, false alarms, missed known defects and elapsed review time. Compare the same patches under both configurations. A review that catches one important actor defect may justify its cost on ownership changes and add little value on documentation edits.

**Exercise.** A reviewer reports a defect in the command parser, but no test fails. What should happen? Determine whether the input belongs to the documented vocabulary. A missing check for trusted test data can still be a production integration concern. Record the boundary without weakening the story acceptance criteria.

**Exercise.** Will changing the Build file affect an independent `/bmad-code-review` session? The standalone skill owns a separate override surface. Inspect it independently. If the same question must reach both, write an explicit test for each resolved workflow.

A review lens can reason about a counterexample. A simple program can check whether the author supplied two different examples in the first place. We will use both.

[← Chapter 30](chapter-30.md) · [Contents](contents.md) · [Chapter 32 →](chapter-32.md)
