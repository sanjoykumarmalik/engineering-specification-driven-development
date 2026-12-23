# Chapter 53 · Checking the Meaning of an OpenSpec Evidence Register

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part X · Customizing and Extending OpenSpec

[← Chapter 52](chapter-52.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-53/README.md) · [Chapter 54 →](chapter-54.md)

## 53.1 The evidence was there, in the wrong order

Maya opens a one-line file. Both requirements appear. Each has two examples. The task author can begin.

Then Ravi reads the first pair aloud. “Withdrawn is our example of a successful display?”

The team has just discovered a limitation of an existence check. A file can meet every structural expectation of a workflow and say the opposite of what the product owner intended. This chapter builds a small, independently reviewable check for that particular mistake.

![Several different failures can hide behind a well-formed evidence file.](images/chapter-53/decision.png)

*Figure 53.1 · Several different failures can hide behind a well-formed evidence file.* [Mermaid source](images/chapter-53/decision.mmd)

## 53.2 Give polarity a concrete meaning

For this exercise a positive witness permits display. Its partner changes one fact that must prevent display. A negative observation can be an entirely successful test. The distinction is about what the desk permits.

| ID | Decision | Input to Chapter 48 | Expected observation |
| :--- | :--- | :--- | :--- |
| A | R1 · Pending offer | N/N/4/4/pending/E41 | SHOW N/E41@4 |
| B | R1 · Withdrawal | N/N/4/4/withdrawn/E41 | HIDDEN |
| C | R2 · Equal revisions | N/N/4/4/pending/E41 | SHOW N/E41@4 |
| D | R2 · Leading label | N/N/4/5/pending/E41 | REFRESH |

A and C intentionally share an input. A is the control for changing status. C is the control for changing label revision. Four labels give three distinct executions if you deduplicate the inputs. Keep the two relationships even when optimizing a large suite. Counting the four labels as four distinct scenarios would exaggerate the coverage.

The register covers two selected decisions. Site rejection, lagging labels and compound conditions remain in the Chapter 48 suite. Reviewers should be able to see that boundary without studying the Java code.

## 53.3 Run both files before inspecting the checker

From the chapter lab, use the source-file launcher in JDK 21. The first invocation should print WRONG R1 and exit 1. The second should print MATCH and exit 0.

[swapped.txt](../code/chapter-53/workshop/swapped.txt)

```text
R1/B/A R2/C/D
```

[valid.txt](../code/chapter-53/workshop/valid.txt)

```text
R1/A/B R2/C/D
```

```powershell
java .\completed\WitnessCheck.java .\workshop\swapped.txt
$LASTEXITCODE
java .\completed\WitnessCheck.java .\workshop\valid.txt
$LASTEXITCODE
```

The grammar deliberately favors a tiny review surface. Use one UTF-8 line with single ASCII spaces between records. The first field names a reviewed requirement and the next two fields name its witnesses in order. Trimming outer whitespace accommodates a final newline. The checker treats unknown requirement IDs and malformed records as invalid. A repeated requirement is a defect even when both records agree. An accidental duplicate can conceal the fact that a different requirement was omitted.

### Why the map is independent

If a generator builds both the file and its expected mapping from the same unreviewed source, a transposition will affect both. Keep the mapping under a reviewer who can explain A versus B. At North the desk lead owns the expected outcomes and an engineer maintains the executable bindings. A proposed change to either side must show the underlying decision.

Hard-coding two pairs is reasonable for this small example because the complete rule fits on one line. With hundreds of requirements, move the policy into an independently maintained catalog. Give each record a stable requirement key, fixture identity, expected predicate and revision. Validate the catalog separately and keep the evaluator’s version alongside the report.

## 53.4 Locate the fault before suggesting the repair

Suppose R2 points to C and B. Both B and D prevent a display, so a weak rule asking only whether a reference disappeared would accept the substitution. But B exercises withdrawal and never reaches the revision branch. The implementation could completely ignore revisions and still satisfy that weaker check.

Now imagine the file correctly points to D, but D’s fixture was changed from 5 to 4. The map passes. Only running the case and comparing its actual result against the approved REFRESH reveals the discrepancy. The [fixture replay](../code/chapter-59/workshop/Replay.java) makes the binding executable. Chapter 54 invokes it as part of the local check.

Give Claude Code a narrowly scoped review request.

> Read both one-line registers and the four fixtures. Identify the single fact that changes within each pair. Explain whether suppressing the label for the wrong reason would still pass. Leave the approved mapping untouched.

An answer that talks only about file syntax has missed the decision. Ask for a concrete faulty implementation that the pair should expose.

## 53.5 Java workshop · WitnessCheck

**Working directory** · [code/chapter-53](../code/chapter-53/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each token is requirement/positive/negative. The approved pairs are R1 with A and B, R2 with C and D. Direction matters. The external program reads one line of tokens from a UTF-8 file.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | R1/A/B R2/C/D | MATCH | Reviewed mapping |
| C02 | R1/B/A R2/C/D | WRONG R1 | Polarity reversed |
| C03 | R1/A/B | INCOMPLETE | Missing second clause |
| C04 | R1/A/B R1/A/B | DUPLICATE | Repeated ID |
| C05 | R2/C/D R1/A/B | MATCH | Order independent |
| C06 | R1/A/X R2/C/D | WRONG R1 | Unknown witness |
| C07 | R1/A/B R2/A/B | WRONG R2 | Wrong pair |
| C08 | R3/A/B | INVALID | Unsupported requirement |

**Claude Code review brief**

> Find a distinct but incorrect pair that passes the starter. Explain which requirement should be reported first and why an unanswered requirement is different from an unknown ID. Preserve the process exit behavior.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-53/starter/WitnessCheck.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected WRONG R1, saw MATCH
PASS C03
PASS C04
PASS C05
FAIL C06 expected WRONG R1, saw MATCH
FAIL C07 expected WRONG R2, saw MATCH
PASS C08
Cases = 8, failures = 3
```

The starter compares the two witness IDs with each other. Different IDs establish neither relevance nor direction. Compare the ordered pair against the independently approved entry for the named requirement, then check that both requirements appeared.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/WitnessCheck.java`. Keep the [case table](../code/chapter-53/specifications/cases.md) and [test reader](../code/chapter-53/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class WitnessCheck {
    public static String run(String input) {
        Map<String,String> expected = Map.of("R1","A/B", "R2","C/D");
        Set<String> seen = new HashSet<>();
        for (String row : input.split(" ")) {
            var p = row.split("/", -1);
            if (p.length != 3 || !expected.containsKey(p[0])) return "INVALID";
            if (!seen.add(p[0])) return "DUPLICATE";
            if (!expected.get(p[0]).equals(p[1] + "/" + p[2])) return "WRONG " + p[0];
        }
        return seen.equals(expected.keySet()) ? "MATCH" : "INCOMPLETE";
    }
    public static void main(String[] args) throws Exception {
        var file = java.nio.file.Path.of(args[0]);
        var result = run(java.nio.file.Files.readString(file).strip());
        System.out.println(result);
        if (!result.equals("MATCH")) System.exit(1);
    }
}
```

## 53.6 How many distinct pairs can look plausible?

Try every ordered pair from the four fixture IDs. Exactly one pair belongs to R1. The rule is deliberately local to this approved register. A new requirement needs a corresponding reviewed mapping, even when its examples appear self-explanatory.

Run the [generated checks](../code/chapter-53/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for R1/A/C R2/C/D
Expected WRONG R1, saw MATCH
Checks = 16, failures = 11
```

The reference result is `Checks = 16, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = WitnessCheck.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String a : List.of("A","B","C","D")) for (String b : List.of("A","B","C","D")) {
            String expected = a.equals("A") && b.equals("B") ? "MATCH" : "WRONG R1";
            expect("R1/" + a + "/" + b + " R2/C/D", expected);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 53.7 Exercise with worked answer

Add an R3 for site isolation on paper. Start with N/N/4/4/pending/E41 and change only the second N to S. Expect REJECT. Add the new key to the catalog and update both the positive control and a deliberately misbound register. A useful misbinding puts the withdrawal witness in R3’s negative position. It suppresses the message for the wrong reason.

Before installing that change, run the previous two-record file against the three-record policy. Expect INCOMPLETE. Decide who migrates open changes and whether the previous policy remains valid for work already in review. A stricter checker can interrupt delivery even when its implementation is flawless.

A meaningful check is valuable only when its failure reaches the decision maker. Chapter 54 connects the register, the actual program and the pipeline result.

[← Chapter 52](chapter-52.md) · [Contents](contents.md) · [Chapter 54 →](chapter-54.md)
