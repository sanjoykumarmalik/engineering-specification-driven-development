# Chapter 11 · Inside a Specification-Driven Framework

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part III · Internal Architecture of SDD Frameworks

[← Chapter 10](chapter-10.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-11/README.md) · [Chapter 12 →](chapter-12.md)

## 11.1 The decision at the bottom of the page

The first time North tries generating a release plan from its policies, the plan allows a change everyone remembers blocking. A reviewer opens the requirements file. The first section says R1 denies automatic release. The appendix says R1 allows it for a demonstration.

A human sees a contradiction. A program populating a map sees two assignments. An assistant given the combined text may produce a fluent explanation of either reading. The problem began before anyone called a model.

Part III opens the framework and examines the decisions it makes on its users' behalf. We will design a small reference architecture. Its components are teaching constructs. Actual products can combine these responsibilities or use entirely different storage and execution mechanisms.

![The planner should receive an unambiguous snapshot or a diagnostic it can act on.](images/chapter-11/decision.png)

*Figure 11.1 · The planner should receive an unambiguous snapshot or a diagnostic it can act on.* [Mermaid source](images/chapter-11/decision.mmd)

## 11.2 Separate interpretation from execution

Walk the failed release backwards. The execution engine applied a plan. The planner saw an allow decision. The document reader silently discarded the denial. Changing the planner prompt might make one demonstration look better without fixing the discarded fact.

The first boundary worth making explicit is the conversion of source material into a representation the rest of the framework can consume. A reader can extract text and preserve locations. A validator can check identifiers and controlled values. A reviewer can settle ambiguous meaning. A publisher can create one immutable snapshot of the accepted decisions.

| Boundary | Input | Output worth retaining |
| :--- | :--- | :--- |
| Intake | Documents at a known revision | Source identifiers, locations and original wording |
| Validation | Candidate structured records | Diagnostics or unique typed decisions |
| Planning | Accepted snapshot and task | Proposed work linked to rule IDs |
| Execution | Authorized plan and allowed tools | Change set and execution record |
| Verification | Candidate and independently held cases | Observations tied to the exact revision |

The table intentionally separates a plan from permission. A plan can propose that a service be deployed. A separate release mechanism decides whether a particular actor can initiate the change. A statement in a Markdown document cannot grant that actor additional authority.

## 11.3 Preserve provenance through normalization

Suppose an author moves the rule into a new folder. If the framework uses its line number as an identity, every link changes. If it uses only the words, two teams could accidentally collapse different rules into one. Give the decision a stable name within a namespace and record where that revision came from.

For North, `warehouse.release/R1` names a decision. A baseline adds its accepted revision, the source reference and the approval scope. A derived plan links to that record. A test failure can then name the original decision without forcing a developer to search for the same sentence after an editorial change.

Our lab restricts the input to assignments. A full Markdown reader would have to distinguish examples from normative text. An appendix might legitimately quote R1. A quoted example must not become a second binding merely because it contains an equals sign. Define the extraction boundary in the source format before applying the validator.

### Two kinds of disagreement

An identical duplicate feels harmless. Today both entries say deny. Tomorrow one owner changes the first entry and the appendix remains unchanged. North rejects both identical and conflicting duplicates because the organizational problem is ambiguous ownership. A framework that deliberately supports inheritance could choose another rule. It would need an explicit precedence model and an explanation of the effective decision.

### A maintainer's walk through one import

A product owner sends a revised rule sheet. The heading and layout have changed. The rule R7 still says review. Should the build regenerate every downstream artifact?

Follow the rule through four distinct representations.

| Representation | Example | Useful comparison |
| :--- | :--- | :--- |
| Source | A row in the approved sheet | Did the approved document change? |
| Parsed declaration | R7, review, row 14 | Can the tool point to the human decision? |
| Validated meaning | One active decision for R7 | Did the effective behavior change? |
| Published output | A reviewer checklist mentioning R7 | Does this artifact still describe the current decision? |

If the text moves from row 14 to row 18, a link into the original sheet may need replacement even though the decision is unchanged. A compiled rule may be reusable. A report that lists source locations is stale. A framework that keeps only normalized meaning cannot answer the second question. One that keeps only raw bytes will treat every layout adjustment as a potential policy change.

For a first implementation, keep the source identity and location beside each accepted declaration. Build the candidate set in isolation. If validation fails, return diagnostics and retain the last accepted set. Publish a complete new set only after all required checks succeed. That arrangement lets an operator answer two questions during a failed import. What was rejected, and what rules are still in force?

The Java example stops before publication. A successful string result is evidence that the declarations could be interpreted under a very small grammar. It carries no claim that the document was authorized or that any running service adopted it.

## 11.4 Lab · Reject the hidden override

Open `code/chapter-11` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-11/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

A tiny rule language for release policy. Tokens contain a capital R, a positive integer without leading zeroes, an equals sign and one lowercase decision. Keys use lexical order.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | R1=deny | {R1=deny} | One rule |
| C02 | R2=review R1=allow | {R1=allow, R2=review} | Canonical key ordering |
| C03 | R1=deny R1=allow | DUPLICATE | Do not hide conflict |
| C04 | R1=deny R1=deny | DUPLICATE | Identity collision even with agreement |
| C05 | R0=allow | SYNTAX | No zero identifier |
| C06 | R7=maybe | VALUE | Unrecognized decision |
| C07 | R1=allow R3= | VALUE | No partial result |
| C08 | R4=deny=review | SYNTAX | Single assignment required |

### Review with Claude Code

> In Plan mode, compare C03 and C04. Identify the first point where information can disappear. Show how reversing a pair of declarations could change the release decision. Do not edit the examples.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-11/starter/RuleCompiler.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected DUPLICATE, saw {R1=allow}
FAIL C04 expected DUPLICATE, saw {R1=deny}
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter disables the duplicate check. A second assignment silently replaces the first. Restore the membership test before insertion. Returning a diagnostic immediately is safe here because the local map is never published on failure. A service exposing a shared mutable map would need to build a separate candidate and publish only after validation.

### Verify the change

Edit only `work/RuleCompiler.java` for the repair. Leave the approved cases and [runner](../code/chapter-11/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-11/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class RuleCompiler {
    public static String run(String input) {
        Map<String,String> rules = new TreeMap<>();
        for (String token : input.split(" ")) {
            String[] p = token.split("=", -1);
            if (p.length != 2 || !p[0].matches("R[1-9][0-9]*")) return "SYNTAX";
            if (!Set.of("allow","deny","review").contains(p[1])) return "VALUE";
            if (rules.containsKey(p[0])) return "DUPLICATE";
            rules.put(p[0], p[1]);
        }
        return rules.toString();
    }
}
```

### Additional experiment · Would identical declarations be harmless?

Two authors can independently declare the same decision. The resulting text appears unambiguous until one author changes a copy. North rejects even identical duplicate declarations to maintain one place where the rule is defined. A framework supporting explicit inheritance could reasonably choose another policy.

Generate every ordered pair of allowed decisions for one identifier. Insert a different valid declaration between them to defeat an adjacent-line check. Repeat with several identifiers. A passing compiler must detect the collision even when the declarations are identical and several lines apart.

A useful diagnostic in a real parser would retain both source locations. The chapter model returns only a category. If you add file and line information later, preserve the category as a stable field. That lets automation act on the decision without parsing an English error sentence.

Run [the experiment](../code/chapter-11/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for R1=allow R99=deny R1=allow
Expected DUPLICATE, saw {R1=allow, R99=deny}
Checks = 108, failures = 108
```

**Reference observation**

```text
Checks = 108, failures = 0
```

The [PowerShell runner](../code/chapter-11/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = RuleCompiler.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var values = List.of("allow", "deny", "review");
        for (int id = 1; id <= 12; id++) {
            for (String first : values) {
                for (String second : values) {
                    String key = "R" + id + "=";
                    expect(key + first + " R99=deny " + key + second, "DUPLICATE");
                }
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 11.5 Read the output carefully

The TreeMap produces deterministic lexical order. R10 sorts before R2. That is harmless when keys are names. It would be wrong to infer execution priority from the ordering. Give priority its own field if it has business meaning.

C07 checks that a valid prefix cannot turn an invalid document into a partially accepted policy. The method returns the first error only. For an editor, consider collecting diagnostics with both declaration locations. For a build, a single rejection may be sufficient as long as no plan is published.

## 11.6 Exercises and review notes

**1. Give the appendix a legitimate override.** Add scope, activation conditions, approver and expiry. A demonstration setting should have no effect in production. Test a missing environment value and two equally specific overrides.

**2. The assistant extracts a novel decision.** Keep the proposed rule separate until an owner accepts it. Preserve the sentence it came from. A syntactically valid invention still lacks authority.

**3. Make a failed import observable.** Supply a valid baseline, then a malformed replacement. The active revision should remain available and diagnostics should name the rejected candidate. Our isolated map demonstrates rejection only.

A clean snapshot solves the ambiguity at intake. The next question is which downstream artifacts must be revisited when one decision changes.

[← Chapter 10](chapter-10.md) · [Contents](contents.md) · [Chapter 12 →](chapter-12.md)
