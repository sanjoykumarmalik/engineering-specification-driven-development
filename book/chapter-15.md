# Chapter 15 · Designing Extension Points and Compatibility Rules

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part III · Internal Architecture of SDD Frameworks

[← Chapter 14](chapter-14.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-15/README.md) · [Chapter 16 →](chapter-16.md)

## 15.1 The last extension wins

Two teams add a review step to North's workflow. One checks the change record. The other prepares the release report. Each team chooses priority 20 because the documentation calls it the final review stage.

The Friday build publishes a beautifully formatted report. The change-record check has disappeared.

A registry implementation stored one extension per numeric priority. The second registration replaced the first. We began Part III with a similar mistake in a rule reader. This time it has removed an entire capability.

![Registration is a decision about the whole proposed plan.](images/chapter-15/decision.png)

*Figure 15.1 · Registration is a decision about the whole proposed plan.* [Mermaid source](images/chapter-15/decision.mmd)

## 15.2 Treat the extension point as a product interface

A useful extension contract names an invocation point, input schema, allowed effects, result shape, timeout behavior and compatibility policy. A promise that an extension can run “after planning” leaves open whether it sees a draft, an approved revision or the plan actually supplied to the builder.

For North's report stage, freeze a reviewed plan, provide read-only references to the evidence and require the extension to return a report reference or a typed error. A missing mandatory check must block readiness. An optional formatting failure may permit a plain-text fallback. The difference is a decision for the owner of the release policy.

| Question | Teaching decision | Production concern |
| :--- | :--- | :--- |
| Which extension? | Unique name | Publisher identity and provenance |
| Which contract? | Major version 1 | Supported feature set and migration window |
| Which access? | Read or report | Independent enforcement at invocation |
| Which order? | Unique numeric rank | Dependencies and conflicts across modules |
| What if validation fails? | Reject the candidate | Preserve the last accepted registry |

### A deterministic order can still be wrong

Sorting equal ranks alphabetically would give repeatable builds. It would also let an arbitrary rename change whether a report runs before a check. North chooses to reject collisions. A larger framework could express explicit prerequisites instead. The dependency analysis from Chapter 12 then becomes relevant.

## 15.3 A descriptor is a claim

An extension that declares read access might still attempt to change files. Descriptor validation only determines whether its proposed registration is acceptable. The host must restrict actual credentials, writable locations and callable operations independently. An instruction asking the extension to behave is a weak boundary for untrusted code.

Stage the release of a new extension by comparing its report with the current process on the same inputs. Review disagreements. Record its version in the execution manifest. A fallback must identify outstanding jobs that still expect the old interface.

### From a registration plan to an extension a team can maintain

Imagine publishing a small internal extension called review-summary. Its job is to summarize outstanding evidence after a plan is frozen. A team integrating the extension should be able to write its acceptance tests without inspecting the implementation.

| Contract item | First release of review-summary |
| :--- | :--- |
| Invocation | Once a reviewed plan has a stable identity |
| Required input | Plan identity, evidence identities and required check names |
| Output | Plan identity and a list of missing checks in lexical order |
| Permitted effect | Return a report to the caller |
| Incomplete input | Return an explicit incomplete result |
| Retry | Identical inputs give the same report without external publication |

The empty-list case deserves a conversation. Does it mean every check was satisfied, or did the caller forget to supply the required check names? Require a known policy with an explicit list. Decide separately whether a policy may intentionally require no checks. A template that silently turns a missing field into an empty array can make that distinction disappear.

The next team wants the extension to post its report to a ticket. That changes the operation from calculation to an external action. Keep report generation independently testable. Give publication its own authorization and retry contract. The same report can then be rendered locally during an upgrade comparison without writing duplicate comments.

A useful compatibility test runs the old and new report generators on a saved plan with one deliberately missing check. Compare the structured result before evaluating the prose. A friendlier report that drops the missing check is a regression.

## 15.4 Lab · Prevent a disappearing check

Open `code/chapter-15` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-15/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Each well-formed descriptor supplies name, major contract version, requested capability and integer rank. Verify the entire list before activation. The model returns a plan only. No plugin code runs.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | lint/1/read/10 | lint | One extension |
| C02 | report/1/report/20 lint/1/read/10 | lint>report | Explicit rank |
| C03 | a/1/read/1 b/1/report/1 | ORDER_COLLISION | Ambiguous priority |
| C04 | b/1/report/1 a/1/read/1 | ORDER_COLLISION | Order independent rejection |
| C05 | a/1/read/1 a/1/read/2 | NAME_COLLISION | One binding per name |
| C06 | a/2/read/1 | INCOMPATIBLE | Unsupported major |
| C07 | a/1/write/1 | DENIED | No write grant |
| C08 | a/1/read/1 b/2/report/2 | INCOMPATIBLE | Reject whole candidate |

### Review with Claude Code

> Predict the outcome of C03 and C04 when registration order is reversed. Explain whether an alphabetical tie-break would meet the agreed policy. Identify one capability the validator cannot enforce.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-15/starter/Extensions.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected ORDER_COLLISION, saw b
FAIL C04 expected ORDER_COLLISION, saw a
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

The starter inserts by rank and ignores the previous value returned by the map. Replace it with a conditional insertion that reports ORDER_COLLISION when the rank already exists. Keep the name check independent. Two descriptors can collide in one dimension without colliding in the other.

### Verify the change

Edit only `work/Extensions.java` for the repair. Leave the approved cases and [runner](../code/chapter-15/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-15/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class Extensions {
    public static String run(String input) {
        Set<String> names = new HashSet<>();
        var order = new TreeMap<Integer,String>();
        for (String entry : input.split(" ")) {
            var fields = entry.split("/");
            String name = fields[0];
            if (!names.add(name)) return "NAME_COLLISION";
            if (!fields[1].equals("1")) return "INCOMPATIBLE";
            if (!Set.of("read","report").contains(fields[2])) return "DENIED";
            int rank = Integer.parseInt(fields[3]);
            if (order.putIfAbsent(rank, name) != null) return "ORDER_COLLISION";
        }
        return String.join(">", order.values());
    }
}
```

### Additional experiment · Does a rename silently change policy?

A release coordinator changes the order in which two teams publish their descriptors. A correct registry should produce the same plan for both arrival orders when the descriptors are compatible. It should also reject the same collision in either order.

Use rank values 1 through 5. There are five equal pairs and twenty different pairs. For each pair, test both arrival orders. This makes a registry that chooses the first arrival just as visible as one that chooses the last.

When introducing a new stage, record the prior accepted plan, propose the complete candidate registry and compare both plans before activation. If activation fails halfway, a set of individually valid components can still leave a partial workflow. Test that rollback preserves the previously accepted plan as a separate integration exercise.

Run [the experiment](../code/chapter-15/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for audit/1/read/1 report/1/report/1
Expected ORDER_COLLISION, saw report
Checks = 50, failures = 10
```

**Reference observation**

```text
Checks = 50, failures = 0
```

The [PowerShell runner](../code/chapter-15/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Extensions.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int a = 1; a <= 5; a++) {
            for (int b = 1; b <= 5; b++) {
                String audit = "audit/1/read/" + a;
                String report = "report/1/report/" + b;
                String plan = a == b ? "ORDER_COLLISION"
                        : a < b ? "audit>report" : "report>audit";
                expect(audit + " " + report, plan);
                expect(report + " " + audit, plan);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 15.5 Read the plan before loading code

The method returns only names. No extension is loaded. That boundary lets us exercise incompatible versions, duplicate names and unauthorized capability requests without running arbitrary modules. It assumes a well-formed descriptor. A public input path needs validation of field count, integer bounds and a defined identifier normalization rule.

Before adopting any framework's extension API, try registering a deliberately incompatible descriptor in a disposable environment. Identify whether the host reports the mismatch before executing initialization code. An extension that performs work while being discovered complicates rollback.

## 15.6 Exercises and review notes

**1. Keep both rank-20 extensions.** Ask their owners whether one consumes the other's output. Encode that relationship explicitly. If independent, change the contract to support groups and define failure handling.

**2. Change the host major version.** Test old and new modules together during migration. Refuse silent interpretation of an old result under a new schema.

**3. A check exceeds its deadline.** State whether its work may still have taken effect. Reuse the recovery argument from Chapter 14 for external actions.

## 15.7 Part III retrospective

Together the five labs demonstrate intake, impact analysis, revision-bound decisions, recovery and registration. The [integration exercise](../code/chapter-15/scripts/pipeline.ps1) combines the five Java models in a single process. Compare a clean plan with a duplicate rule, a rank collision and a stale approval. The rejected histories should never attempt publication.

Part IV turns to the coding assistant that works inside these boundaries. The first question is what it should know about the repository before it changes anything.

[← Chapter 14](chapter-14.md) · [Contents](contents.md) · [Chapter 16 →](chapter-16.md)
