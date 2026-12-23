# Chapter 50 · Archiving, Reconciling and Reversing OpenSpec Changes

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IX · OpenSpec

[← Chapter 49](chapter-49.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-50/README.md) · [Chapter 51 →](chapter-51.md)

## 50.1 Did the archive finish?

The terminal closes just after Ravi starts the archive. He reopens the project and sees the qualified sentence. Maya asks whether she can close the change.

There are two plausible histories. The archive may have completed. Or somebody may have copied the reviewed wording into the current specification while preparing the demonstration. The visible sentence is identical. The next safe action depends on which history occurred.

We will reconcile three versions of the document and an independent archive record, rehearse an actual local archive and separate restoration of a document from reversal of a running feature.

![Use the current document and archive evidence together before deciding whether another write is appropriate.](images/chapter-50/decision.png)

*Figure 50.1 · Use the current document and archive evidence together before deciding whether another write is appropriate.* [Mermaid source](images/chapter-50/decision.mmd)

## 50.2 Establish the expected result before writing

The exercise starts with the [Chapter 45 baseline](../code/chapter-45/expected-output/merged.md). The joint change has one modification and one addition. Its review package includes an independently readable [expected owner specification](../code/chapter-50/workshop/expected.md). Inspect the final two scenarios before reading the script.

[proposal.md](../code/chapter-50/workshop/proposal.md)

```markdown
## Why

Two desks can both see an E41. A freshly fetched label may describe a later transfer.

## What Changes

Show a qualified reference on a coherent snapshot and suppress mismatched pairs.

## Capabilities

### New Capabilities

- `snapshot-check` checks scope, lifecycle and revision.

### Modified Capabilities

- `owner-reminder` prints the qualified reference.

## Impact

The classroom contract and snapshot decision change. Rendering in a running product remains separate work.
```

[design.md](../code/chapter-50/workshop/design.md)

```markdown
## Boundary

Assume a single trusted tenant, an authorized reader and a correlated episode. Check site before status. Supply the formatter with one consistent token. Restrict the exercise to contract text and the snapshot function.

## Recovery

Rebuild the baseline in a separate directory. A live reversal would also need a compatible reader and explicit review of references already displayed.
```

The script compares the old closed block and the proposed replacement with the expected document before archive. It later checks the complete merged owner text, the disappearance of the live joint directory, the returned archive path and strict validation of the current specifications. These are separate observations. A directory move alone would tell us very little about the resulting capability.

## 50.3 Run the local rehearsal

Use the repository root and the local OpenSpec 2.4.1 executable from Chapter 46. If you are starting here, repeat that chapter’s installation block first. It creates one rehearsal already. This second run uses a fresh location. Read the [complete PowerShell script](../code/chapter-50/scripts/rehearse.ps1) before executing it. It invokes a noninteractive archive only in a newly created classroom project. Keep maintenance automation separate from interactive team approval.

```powershell
$again = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
& pwsh -NoProfile -File .\code\chapter-50\scripts\rehearse.ps1 -Cli $os -Destination $again
if ($LASTEXITCODE) { throw 'Inspect retained project before retrying' }
Get-ChildItem "$again/openspec/changes/archive" -Directory
Get-Content "$again/openspec/specs/snapshot-check/spec.md"
```

Expect three separately valid replacements, one archived joint change and a separate restored baseline copy. The other two live drafts are intentionally stale for inspection. In a real repository, close the corresponding proposals with a pointer to the accepted change and retire those drafts through the team’s normal review process. Archiving either stale draft could undo an accepted decision.

### An actual failure during rehearsal

Our first attempt supplied the new requirement and all its scenarios without a Purpose section. The CLI archived the change and generated a placeholder purpose for the new capability. Strict validation of the resulting specs then failed. The owner sentence was correct and the archive record already existed.

That is exactly the moment when a blind retry is dangerous. Inspect the new current specification and the archived proposal. In an existing project, prepare a reviewed correction to the placeholder purpose and revalidate. For the repeatable teaching fixture we added a purpose to the new capability delta and reran from a fresh base. The corrected run passed. Supplying a new purpose while creating a capability and editing an established purpose later are different operations.

## 50.4 A recovery worksheet

| Observation | Plausible explanation | Next move |
| :--- | :--- | :--- |
| Base content, no record | Command never started | Recheck preconditions and exclusive writer |
| Intended content, matching record | Archive applied | Validate both capabilities and inspect history |
| Intended content, no record | Manual copy or partial operation | Compare change directory and source history |
| Other content, no record | Concurrent change | Rebuild the proposal on the new base |
| Base content, matching record | Later reversal or partial write | Trace subsequent decisions before repair |

The program below models these observations for one document. For the real change, evaluate both destinations. The new capability starts absent. If one destination has advanced and the other has not, stop for reconciliation even if the owner document alone says RECORDED. A file hash check immediately before a command still leaves a race with another writer. Serialize integration or enforce a conditional update at the repository boundary.

## 50.5 Reversal has three audiences

The author wants the old document. Operations wants the old behavior. The supervisor wants to know whether a reference she already copied still points to the same offer.

The script restores the baseline into a separate file and verifies its bytes. It deliberately leaves the archive in place. To reverse the accepted meaning, open a compensating change against the **current** document, preserve any intervening edits, name the old references that remain in circulation and secure agreement on the fallback. If the older display makes E41 ambiguous, temporarily hide that view while a safer replacement is prepared. Removing the evidence of a release will not retract any message a person has already read.

## 50.6 Java workshop · Reconcile

**Working directory** · [code/chapter-50](../code/chapter-50/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Four tokens are reviewed base, observed current specification, intended result and archive record. IDs describe canonical content. The archive field is absent, match or other. Base and result are distinct.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | a a b absent | ELIGIBLE | Unchanged base |
| C02 | a b b match | RECORDED | Both observations |
| C03 | a b b absent | CHECK_HISTORY | Content without record |
| C04 | a c b absent | REBASE | Concurrent change |
| C05 | a a b match | INVESTIGATE | Record without content |
| C06 | a c b match | INVESTIGATE | Later change possible |
| C07 | a b b other | INVESTIGATE | Wrong archive |
| C08 | a a b other | INVESTIGATE | Different subject |

**Claude Code review brief**

> Give two histories that end in the same document and differ only in archive evidence. Recommend a read-only investigation for the ambiguous case. Keep a conflicting archive identity distinct from an absent one.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-50/starter/Reconcile.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected CHECK_HISTORY, saw RECORDED
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

The starter treats matching content as a receipt. Require the matching record as well. CHECK_HISTORY directs an operator to gather facts and deliberately grants no permission to repeat the operation.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Reconcile.java`. Keep the [case table](../code/chapter-50/specifications/cases.md) and [test reader](../code/chapter-50/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Reconcile {
    public static String run(String input) {
        var p = input.split(" ");
        if (p[3].equals("other")) return "INVESTIGATE";
        if (p[1].equals(p[2])) {
            return p[3].equals("match") ? "RECORDED" : "CHECK_HISTORY";
        }
        if (p[3].equals("match")) return "INVESTIGATE";
        return p[1].equals(p[0]) ? "ELIGIBLE" : "REBASE";
    }
}
```

## 50.7 What if the original response disappears?

Hold the visible specification fixed while varying the archive observation. Matching content can have arrived through another path. The experiment checks that recovery avoids requesting another write merely because a previous response was lost.

Run the [generated checks](../code/chapter-50/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for old v1 v1 absent
Expected CHECK_HISTORY, saw RECORDED
Checks = 50, failures = 25
```

The reference result is `Checks = 50, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Reconcile.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 25; i++) {
            String row = "old v" + i + " v" + i;
            expect(row + " absent", "CHECK_HISTORY");
            expect(row + " match", "RECORDED");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 50.8 Incident drill

After a timeout, the owner document matches the goal, the archive identifies joint, and snapshot-check still contains an unfinished purpose. What should the incident note say?

A defensible note records that the joint archive exists, the owner replacement agrees with the reviewed text, and strict validation of the new capability failed. Assign the purpose correction, hold release and retain the before and after observations. Avoid declaring the entire operation rolled back or successful.

Repeat the drill with a later accepted requirement inserted into the owner document. Restore the old file wholesale on paper. Which decision disappears? That lost decision is why a compensating change begins from today’s baseline.

Part IX ends with a project that reviewers can reconstruct. Part X asks how much of that discipline can travel with OpenSpec itself.

[← Chapter 49](chapter-49.md) · [Contents](contents.md) · [Chapter 51 →](chapter-51.md)
