# Chapter 47 · Writing Requirement Deltas That Preserve Scenarios

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IX · OpenSpec

[← Chapter 46](chapter-46.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-47/README.md) · [Chapter 48 →](chapter-48.md)

## 47.1 The regression hiding in an improved sentence

“Meera still owns N/E41@4. Ravi has not accepted.”

Maya likes the result. The engineer pastes it into a fresh requirement with one scenario and asks for approval. Read the sentence again. Does it say what happens when Ravi is the current owner? Would a program that always prints Meera first pass the new example?

One of the best tests in Chapter 45 was the least memorable. Two people simply exchanged places. Losing it makes a very plausible implementation defect invisible. This chapter develops a practical way to review a replacement as a set of decisions, including the ones nobody intended to edit.

![Account for each old decision and check whether the revised example still exposes its original defect.](images/chapter-47/decision.png)

*Figure 47.1 · Account for each old decision and check whether the revised example still exposes its original defect.* [Mermaid source](images/chapter-47/decision.mmd)

## 47.2 Choose the operation before writing the example

In the OpenSpec workflow used here, a modified requirement supplies the complete replacement block. Begin by copying the accepted heading, normative statement and scenarios. Change the smallest set of facts that expresses the new contract. A new independent obligation can deserve its own added requirement. Use a removal when the obligation genuinely ends, with the reason and migration implications visible to reviewers. A rename changes identity and deserves an explicit old-to-new mapping.

There is a practical test for deciding whether to split. If the desk could accept the new obligation while leaving every assertion of the existing one true, an addition is plausible. Here the accepted example asserts an exact sentence. The qualified reference changes that sentence. Adding a second requirement while keeping the old exact sentence makes two incompatible promises about the same screen.

## 47.3 Read the whole proposed block

[joint.md](../code/chapter-47/workshop/joint.md)

```markdown
## MODIFIED Requirements

### Requirement: Display a pending reminder

The authorized owner view SHALL show the current owner, episode and invited person for an eligible pending offer using the English wording "{owner} still owns {site}/{episode}@{revision}. {target} has not accepted."

#### Scenario: Meera is waiting for Ravi

- **WHEN** an eligible pending reminder for E41 at site N with revision 4 owned by Meera and offered to Ravi is displayed
- **THEN** the view shows "Meera still owns N/E41@4. Ravi has not accepted."

#### Scenario: The actors trade places

- **WHEN** an eligible pending reminder for E41 at site N with revision 4 owned by Ravi and offered to Meera is displayed
- **THEN** the view shows "Ravi still owns N/E41@4. Meera has not accepted."

#### Scenario: Two names have the same initial

- **WHEN** an eligible pending reminder for E44 at site N with revision 4 owned by Maya and offered to Meera is displayed
- **THEN** the view shows "Maya still owns N/E44@4. Meera has not accepted."

#### Scenario: South has its own E41

- **WHEN** an eligible pending reminder for E41 at site S with revision 7 owned by Meera and offered to Ravi is displayed
- **THEN** the view shows "Meera still owns S/E41@7. Ravi has not accepted."
```

The first three examples change the displayed reference but preserve actor relationships. The fourth makes the constant `N` implementation fail. A developer who hard-codes the value 4 now fails too. That fourth example changes two facts together. It is economical for acceptance and weak for diagnosis. If it fails, hold the site fixed and change only the revision, then reset and change only the site.

## 47.4 Maintain a decision ledger

| Local ID | Baseline question | Treatment | Discriminating defect |
| :--- | :--- | :--- | :--- |
| P1 | Who owns E41 while Ravi waits? | Retain, qualify reference | Treat invitation as acceptance |
| P2 | What if the actors exchange places? | Retain, qualify reference | Hard-code Meera first |
| P3 | What if both names start with M? | Retain, qualify reference | Collapse names to initials |
| P4 | Can another site reuse E41? | Add | Assume North and revision 4 |
| T1 and T2 | What follows acceptance or withdrawal? | Leave separate block intact | Continue showing the pending message |

These labels are local review aids. The heading used by the framework remains in the document. Keep the ledger beside the review, especially when an example is renamed. It lets an author revise English without concealing the removal of a decision.

Suppose a draft contains P1, P3, P4 and a new P5. Three original examples have become four. Yet P2 has vanished. The precise question is whether every earlier decision is still represented or explicitly retired. Subtract the approved retirements and proposed IDs from the baseline. Any remainder needs attention. Check that retirements refer to old cases and that no ID is both retained and retired.

## 47.5 Test the meaning behind an ID

A perfect set comparison can miss a destructive edit. Keep P2’s label and replace its body with a copy of P1. The ledger still balances. To detect this, write down the wrong program that should fail and predict which row will catch it.

From the lab directory, inspect the role reversal in both documents.

```powershell
$files = '..\chapter-45\expected-output\merged.md','.\workshop\joint.md'
foreach ($file in $files) {
    Select-String -Path $file -Pattern 'actors trade places' -Context 0,3
}
```

For both files the owner in the input must be Ravi, and the sentence must begin with Ravi. Search for the old unqualified sentence in the combined draft as well. If it remains as a second expected result, decide whether it describes a distinct legacy view or contradicts the new one.

### Ask Claude Code for a loss report

Give Claude Code the baseline and joint files with this instruction, before asking it to edit either one.

> For each original scenario, quote the actor relationship and identify the single assertion that made it valuable. Map it to a proposed scenario or state that it was lost. Identify any assertions that changed deliberately. Separate unchanged requirements outside the patch. Produce a review table only.

A useful answer says why a missing closed block is normal in the delta yet unacceptable in the merged document. That distinction prevents a common overcorrection in which the author copies the entire capability into every small change.

## 47.6 Retire a scenario honestly

Imagine a later policy forbids showing personal names. P3 no longer makes sense in its current form. Record the policy decision, the affected surfaces, who approved it and what replaces the ability to disambiguate people. Two different badge identifiers might supply a successor test. A deletion justified solely by the observation that the old test now fails should stop the review.

## 47.7 Java workshop · ScenarioDiff

**Working directory** · [code/chapter-47](../code/chapter-47/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Three space-separated sets are baseline scenario IDs, proposed IDs and explicitly retired IDs. Commas separate IDs. Dash denotes an empty set. IDs are labels in an independent review manifest.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A,B A,B,C - | COVERED | Add case |
| C02 | A,B A,C - | LOST B | Equal count |
| C03 | A,B A B | COVERED | Approved retirement |
| C04 | A,B A,B B | RETIREMENT_ERROR | Still active |
| C05 | A,B A C | RETIREMENT_ERROR | Unknown retirement |
| C06 | C,A,B A - | LOST B,C | Two omissions |
| C07 | A - A | COVERED | Set accounting only |
| C08 | A,B C,D,E - | LOST A,B | More examples but weaker coverage |

**Claude Code review brief**

> Give me a minimal equal-cardinality substitution that loses one baseline decision. Then construct a contradictory retirement. Explain why the two findings require different repairs and keep IDs in lexical order.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-47/starter/ScenarioDiff.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected LOST B, saw COVERED
PASS C03
PASS C04
PASS C05
PASS C06
PASS C07
FAIL C08 expected LOST A,B, saw COVERED
Cases = 8, failures = 2
```

The early return treats size as proof of containment. Compare individual identities after checking retirements. The use of sets deliberately discards repeated IDs. An ingestion layer should reject duplicate declarations before constructing these sets.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ScenarioDiff.java`. Keep the [case table](../code/chapter-47/specifications/cases.md) and [test reader](../code/chapter-47/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class ScenarioDiff {
    static Set<String> ids(String raw) {
        var result = new TreeSet<String>();
        if (!raw.equals("-")) result.addAll(List.of(raw.split(",")));
        return result;
    }
    public static String run(String input) {
        var p = input.split(" ");
        var old = ids(p[0]);
        var next = ids(p[1]);
        var retired = ids(p[2]);
        if (!old.containsAll(retired) || !Collections.disjoint(next, retired))
            return "RETIREMENT_ERROR";
        old.removeAll(retired);
        old.removeAll(next);
        return old.isEmpty() ? "COVERED" : "LOST " + String.join(",", old);
    }
}
```

## 47.8 Can extra examples compensate for the missing refusal?

Vary the number of newly invented witnesses. Keep the old refusal absent until the final assertion. Counting scenarios and preserving a decision lead to different results even on small documents.

Run the [generated checks](../code/chapter-47/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for allow,deny allow,new1 -
Expected LOST deny, saw COVERED
Checks = 48, failures = 24
```

The reference result is `Checks = 48, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ScenarioDiff.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 24; n++) {
            StringJoiner cases = new StringJoiner(",").add("allow");
            for (int i = 1; i <= n; i++) cases.add("new" + i);
            expect("allow,deny " + cases + " -", "LOST deny");
            expect("allow,deny " + cases + ",deny -", "COVERED");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 47.9 A short editorial exercise

Take P4 and write the two diagnostic examples promised earlier. With Meera and Ravi unchanged, use N/E41@7 and S/E41@4. Expect the corresponding qualified sentence in each case. A stale revision formatter fails the first. A fixed site formatter fails the second. If both pass while S/E41@7 fails, investigate interaction between the two fields.

Now retire P2 without changing the product. The Java lab will accept an explicitly recorded retirement. The reviewer should still decline it because no product decision justifies the loss. Keep this disagreement in mind when deciding which parts of review to automate.

Preserving a display example is only half the job. Chapter 48 asks where its site and revision came from, and what happens when two sources disagree.

[← Chapter 46](chapter-46.md) · [Contents](contents.md) · [Chapter 48 →](chapter-48.md)
