# Chapter 46 · Concurrent OpenSpec Changes and Overlapping Requirements

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IX · OpenSpec

[← Chapter 45](chapter-45.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-46/README.md) · [Chapter 47 →](chapter-47.md)

## 46.1 Two good pull requests

Maya takes a photograph of the training screen. “Which E41 did I just read?”

Until yesterday, everybody in the room would have said North. Today a relief supervisor works two desks. Each desk has its own E41. Maya wants the site on the reminder. Across the hall Ravi has a different problem. He reads the right case twice and cannot tell which handover he is looking at. His team adds the offer revision.

Both teams start with the [accepted Chapter 45 document](../code/chapter-45/expected-output/merged.md). Each opens a separate OpenSpec change. Their new files live in different directories. A source control review can show two clean additions. Now imagine approving both and applying each replacement in turn. Which screen survives?

By the end of this chapter you should be able to find the shared destination before archive, distinguish a textual collision from a behavioral dependency and give the second team an actionable review decision.

![Compare the destination of each edit before deciding which examples to replay.](images/chapter-46/decision.png)

*Figure 46.1 · Compare the destination of each edit before deciding which examples to replay.* [Mermaid source](images/chapter-46/decision.mmd)

## 46.2 Read the two changes as future state

The first proposal adds a site. The second adds a revision. Read the headings as carefully as the sentences. These complete deltas belong under separate change directories, each at `specs/owner-reminder/spec.md`.

[add-site.md](../code/chapter-46/workshop/add-site.md)

```markdown
## MODIFIED Requirements

### Requirement: Display a pending reminder

The authorized owner view SHALL show the current owner, episode and invited person for an eligible pending offer using the English wording "{owner} still owns {site}/{episode}. {target} has not accepted."

#### Scenario: Meera is waiting for Ravi

- **WHEN** an eligible pending reminder for E41 at site N owned by Meera and offered to Ravi is displayed
- **THEN** the view shows "Meera still owns N/E41. Ravi has not accepted."

#### Scenario: The actors trade places

- **WHEN** an eligible pending reminder for E41 at site N owned by Ravi and offered to Meera is displayed
- **THEN** the view shows "Ravi still owns N/E41. Meera has not accepted."

#### Scenario: Two names have the same initial

- **WHEN** an eligible pending reminder for E44 at site N owned by Maya and offered to Meera is displayed
- **THEN** the view shows "Maya still owns N/E44. Meera has not accepted."
```

[add-revision.md](../code/chapter-46/workshop/add-revision.md)

```markdown
## MODIFIED Requirements

### Requirement: Display a pending reminder

The authorized owner view SHALL show the current owner, episode and invited person for an eligible pending offer using the English wording "{owner} still owns {episode}@{revision}. {target} has not accepted."

#### Scenario: Meera is waiting for Ravi

- **WHEN** an eligible pending reminder for E41 with revision 4 owned by Meera and offered to Ravi is displayed
- **THEN** the view shows "Meera still owns E41@4. Ravi has not accepted."

#### Scenario: The actors trade places

- **WHEN** an eligible pending reminder for E41 with revision 4 owned by Ravi and offered to Meera is displayed
- **THEN** the view shows "Ravi still owns E41@4. Meera has not accepted."

#### Scenario: Two names have the same initial

- **WHEN** an eligible pending reminder for E44 with revision 4 owned by Maya and offered to Meera is displayed
- **THEN** the view shows "Maya still owns E44@4. Meera has not accepted."
```

Look at the third scenario. The authors independently preserved the example that distinguishes Maya from Meera. That careful work makes the conflict harder to notice. Each block looks complete. Each has the authority, if accepted, to replace the same pending requirement.

A useful review technique is to read each version aloud with a finger covering the other draft. From the site version, can Ravi identify revision 4? From the revision version, can Maya distinguish South? The answer to each question is no. Simply choosing the most recent file loses one of the reasons the work began.

## 46.3 Build a small index before automating

| Change | Operation | Destination | Existing decision to retain |
| :--- | :--- | :--- | :--- |
| add-site | Modify | owner-reminder / Display a pending reminder | Name the current owner and invitee |
| add-revision | Modify | owner-reminder / Display a pending reminder | Keep the two roles distinct |
| Hypothetical close fix | Modify | owner-reminder / Hide a closed offer | A closed offer leaves no message |

The index key is a pair. A heading alone can occur under several capabilities. A capability alone makes unrelated edits look identical. Record both ends of a rename. Otherwise a change adding a new requirement at the destination can escape review.

The Java exercise uses short aliases such as `desk/show` for the full pair. Put the alias dictionary under review. If two authors give the same heading different aliases the set operation can be impeccable and the result worthless. A production extractor should obtain operations from the pinned tool, reject unknown shapes and keep the original heading beside each alias.

## 46.4 Reproduce the collision

Use a disposable working directory outside the extracted book. On Windows, run these commands in PowerShell 7 from the repository root. They need Git, Node.js 24, npm and network access for the local CLI install. The Claude Code integration is generated on disk. No account is needed for this experiment. The [rehearsal](../code/chapter-50/scripts/rehearse.ps1) also runs the later reconciliation in a disposable project. It leaves the original two drafts available for inspection.

```powershell
$root = $PWD.Path
$trial = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -ItemType Directory $trial | Out-Null
Push-Location $trial
try {
    npm init -y | Out-Null
    npm install --save-exact @fission-ai/openspec@2.4.1
    if ($LASTEXITCODE) { throw 'Install failed' }
    $os = (Resolve-Path .\node_modules\.bin\openspec.cmd).Path
    $desk = Join-Path $trial desk
    & pwsh -NoProfile -File "$root/code/chapter-50/scripts/rehearse.ps1" -Cli $os -Destination $desk
    if ($LASTEXITCODE) { throw 'Rehearsal failed' }
} finally { Pop-Location }
```

In the same session, compare the two surviving draft destinations. Treat them as superseded teaching material. The rehearsal already archived a combined solution.

```powershell
Push-Location $desk
try {
    foreach ($draft in 'add-site','add-revision') {
        Get-ChildItem "openspec/changes/$draft/specs" -Recurse -Filter spec.md |
            Select-String '^### Requirement:'
    }
} finally { Pop-Location }
```

The output paths differ above `specs`. Everything below that boundary and both requirement headings agree. The recorded run also validated all three replacements separately before archive. That result answers a question about each document in isolation.

## 46.5 Decide who moves

Maya owns the combined wording. Ravi supplies an example with the same site and a changed revision. Freeze the two source drafts, link their review records to the joint change and assign one person to refresh it if the current specification advances. If deadlines force separate releases, land one, reread the accepted requirement, then regenerate and review the second replacement against it. Keep a record of which baseline each reviewer actually saw.

A disjoint index still deserves a behavioral question. Suppose another team shortens the pending lifetime. The display requirement stays untouched, yet a reminder legitimate in yesterday’s example might arrive after the new cutoff. Add a read dependency on eligibility and replay a boundary example. A write index keeps review affordable precisely because it makes a limited claim.

## 46.6 Java workshop · Overlap

**Working directory** · [code/chapter-46](../code/chapter-46/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each side of the space is a comma-separated write set. Each key is capability/requirement, using stable aliases. A rename contributes both old and new keys. This advisory model considers direct writes only.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | desk/show desk/show | REVIEW desk/show | Two replacements |
| C02 | desk/show desk/hide | DISJOINT | Different headings |
| C03 | desk/show audit/show | DISJOINT | Different capability |
| C04 | desk/show desk/hide,desk/show | REVIEW desk/show | Second write overlaps |
| C05 | desk/show,desk/hide desk/show,desk/hide | REVIEW desk/hide,desk/show | Two overlaps |
| C06 | desk/show,desk/text desk/text | REVIEW desk/text | Rename destination |
| C07 | desk/a desk/aa | DISJOINT | Exact keys |
| C08 | desk/a,desk/a desk/a | REVIEW desk/a | Repeated touch |

**Claude Code review brief**

> Construct two changes whose only collision occurs at the second key of the right input. Reverse the two sides and explain any different answer. Preserve the exact diagnostic order and leave the approved cases alone.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-46/starter/Overlap.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected REVIEW desk/show, saw DISJOINT
FAIL C05 expected REVIEW desk/hide,desk/show, saw REVIEW desk/show
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

The starter takes element zero of the right list. An innocent change in document ordering can silence a warning. Retain the full right set. A sorted result makes a review comment stable when contributors reorder their changes.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Overlap.java`. Keep the [case table](../code/chapter-46/specifications/cases.md) and [test reader](../code/chapter-46/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Overlap {
    public static String run(String input) {
        var sides = input.split(" ");
        var left = new TreeSet<>(List.of(sides[0].split(",")));
        left.retainAll(List.of(sides[1].split(",")));
        return left.isEmpty() ? "DISJOINT" : "REVIEW " + String.join(",", left);
    }
}
```

## 46.7 Does the order of proposed edits affect the warning?

Put the only common requirement behind each unrelated write, then exchange the two proposals. Intersection is symmetric. The human decision about which change lands first need not be. A failure confined to one input order points to the detector.

Run the [generated checks](../code/chapter-46/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for desk/show other/r1,desk/show
Expected REVIEW desk/show, saw DISJOINT
Checks = 60, failures = 30
```

The reference result is `Checks = 60, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Overlap.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 30; i++) {
            String list = "other/r" + i + ",desk/show";
            expect("desk/show " + list, "REVIEW desk/show");
            expect(list + " desk/show", "REVIEW desk/show");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 46.8 Review clinic

**A team renames Display to Present while another removes Display. Can they proceed independently?** Both consume the old identity. Decide whether the behavior survives before writing the destination. If removal wins, carrying the old scenarios into Present quietly restores a retired decision.

**An analyst suggests locking the entire capability.** This is reasonable for a short emergency repair with one editor. For parallel teams, record how often a capability lock delays truly independent changes. Compare those delays with the cost of missed dependencies. Keep serialization around the final baseline check and update even when drafting is parallel.

**Try it.** Invent a third change that edits only the closed wording. Write one example for an acceptance arriving while the reminder is visible. A sound answer expects the existing message to disappear. A test that only checks whether a new message is created misses the stale screen.

The review has identified one destination and two legitimate needs. Chapter 47 writes the replacement and checks what could disappear with the old text.

[← Chapter 45](chapter-45.md) · [Contents](contents.md) · [Chapter 47 →](chapter-47.md)
