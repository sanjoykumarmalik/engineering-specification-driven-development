# Chapter 12 · Artifact Dependencies and Selective Rebuilds

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part III · Internal Architecture of SDD Frameworks

[← Chapter 11](chapter-11.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-12/README.md) · [Chapter 13 →](chapter-13.md)

## 12.1 A diagram that survived its own decision

The warehouse architect updates the first-delivery rule. The API description changes. A sequence diagram still shows a recipient selected at recording time. The release report links to that diagram as evidence of review.

Nobody forgot to run a test. The regeneration job knew about the API description and had no idea the diagram depended on it.

A useful artifact model makes a change travel to the places that depend on it. The difficult part is deciding what a link means.

![A shared consumer should be reconsidered once, while unrelated material stays out of the rebuild.](images/chapter-12/decision.png)

*Figure 12.1 · A shared consumer should be reconsidered once, while unrelated material stays out of the rebuild.* [Mermaid source](images/chapter-12/decision.mmd)

## 12.2 Give every edge a verb

North has three links to the delivery rule. A handbook cites it, an API generator reads it and an approval record relies on it. Treating these links identically would either waste work or overlook a release obligation.

| Relation | Typical action after a change | Dangerous shortcut |
| :--- | :--- | :--- |
| Generates | Rebuild the derived output. | Edit generated text by hand. |
| Constrains | Evaluate compatibility with the revised behavior. | Regenerate and assume compatibility. |
| Supplies evidence for | Reassess whether the observation remains applicable. | Reuse a passing report from another revision. |
| Mentions | Review the reference when relevant. | Invalidate every file containing the same word. |

The exercise uses a single conservative edge meaning *must be reconsidered*. It cannot determine whether reconsideration ends in regeneration, explicit retention or a renewed approval. Put that decision in the build or review policy.

### Walk the diamond by hand

A is the routing decision. B describes the contract. C contains the disputed examples. D is the review packet that combines both. When A changes, D is affected through two paths. Do not schedule two independent publications of D.

A reviewer should be able to ask why D was marked. A set of affected names answers what, but loses why. A larger tool should preserve at least one predecessor per affected node, or all relevant reasons where multiple policies apply. The reason often tells the owner what to inspect.

## 12.3 Know where reachability stops helping

Imagine that a diagram is generated from a contract and the contract embeds text extracted from the diagram. Both depend on each other. If one changes, a traversal can find both and terminate. The build still has no first step.

Treat reachability and scheduling as separate operations. Validate the dependency graph for cycles before producing an execution order. A design team might break the cycle by introducing an independent decision record and deriving both documents from it. An intentionally iterative process needs a convergence condition and a limit.

### A rebuild that completes in the wrong order

Consider the diamond again. The contract generator runs in ten seconds. The examples take two minutes. The packet builder watches both output directories and rebuilds whenever either changes.

At second ten the packet contains the new contract and yesterday's examples. At minute two it contains both new artifacts. If a reviewer opens the first packet and the second replaces it under the same address, the approval record becomes ambiguous. All dependencies were eventually rebuilt. The workflow still presented a misleading candidate.

Give the rebuild a generation identifier. Have each producer record which generation it processed and what it emitted. The packet builder can then wait for both results or for an explicit decision to reuse a compatible prior result. Publish the packet with a stable identifier. Expose a separate pointer for people who want the latest version.

The reuse case requires particular care. Suppose the examples generator decides its output is unchanged. Silence looks identical to an unfinished job. It should report that it evaluated the new input and selected an existing output, along with the basis for reuse. That is enough for the packet builder to explain why an older artifact appears in a current generation.

A helpful failure drill delays the examples job, opens the reviewer page and checks which packet is offered. The last fully assembled packet can remain available as historical evidence. It should never acquire the new generation's label merely because the faster job finished.

## 12.4 Lab · Find consumers regardless of file order

Open `code/chapter-12` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-12/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

The token before the colon is the changed node. Each comma-separated A>B link means B consumes A. The output includes the seed. Use single uppercase node names. This exercise finds affected nodes, not a legal execution order.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A:A>B | A,B | Direct consumer |
| C02 | A:B>C,A>B | A,B,C | Reverse declaration order |
| C03 | A:B>D,C>D,A>B,A>C | A,B,C,D | Shared dependent |
| C04 | Z:A>B,B>C | Z | Isolated edit |
| C05 | B:A>B,B>C | B,C | Avoid upstream invalidation |
| C06 | C:C>B,B>C | B,C | Cycle terminates |
| C07 | A:A>B,A>B | A,B | Repeated link |
| C08 | A:C>D,B>C,A>B | A,B,C,D | Three levels |

### Review with Claude Code

> Explain C02 without reordering its input. Draw the set after each scan. Predict whether C06 can terminate and whether a successful traversal proves a valid build order.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-12/starter/Impact.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
FAIL C02 expected A,B,C, saw A,B
FAIL C03 expected A,B,C,D, saw A,B,C
PASS C04
PASS C05
PASS C06
PASS C07
FAIL C08 expected A,B,C,D, saw A,B
Cases = 8, failures = 3
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter scans the list once. In C02 it inspects B to C before B is known to be affected. Restore the loop condition so another pass occurs whenever a new name was added. Stop when a complete pass makes no change. Using a set bounds the number of successful additions by the number of distinct nodes.

### Verify the change

Edit only `work/Impact.java` for the repair. Leave the approved cases and [runner](../code/chapter-12/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-12/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class Impact {
    public static String run(String input) {
        var parts = input.split(":", -1);
        var edges = parts[1].split(",");
        var affected = new TreeSet<String>();
        affected.add(parts[0]);
        boolean changed;
        do {
            changed = false;
            for (String edge : edges) {
                var p = edge.split(">");
                if (affected.contains(p[0]) && affected.add(p[1])) changed = true;
            }
        } while (changed);
        return String.join(",", affected);
    }
}
```

### Additional experiment · Change the declaration order without changing the graph

Imagine a formatter that sorts dependencies by the name of the consumer. Reformatting must not change the affected set. The test uses a chain of five artifacts and visits all 24 orders of its four edges. For every order it moves the edit to each possible node.

The expected answer comes directly from a property of a chain. An edit affects the suffix beginning at that node. Computing the suffix independently avoids using another graph traversal as the judge. In particular, editing E should never invalidate A.

This experiment does not establish the behavior of arbitrary directed graphs. Keep the cycle and shared-consumer examples. A real pipeline may also distinguish a source change from a semantically unchanged regenerated artifact. That optimization requires a documented equivalence rule for each artifact type.

Run [the experiment](../code/chapter-12/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for A:A>B,B>C,D>E,C>D
Expected A,B,C,D,E, saw A,B,C,D
Checks = 120, failures = 55
```

**Reference observation**

```text
Checks = 120, failures = 0
```

The [PowerShell runner](../code/chapter-12/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Impact.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var edges = List.of("A>B", "B>C", "C>D", "D>E");
        var nodes = List.of("A", "B", "C", "D", "E");
        for (String a : edges) for (String b : edges) {
            for (String c : edges) for (String d : edges) {
                var order = List.of(a, b, c, d);
                if (new HashSet<>(order).size() != 4) continue;
                for (int i = 0; i < nodes.size(); i++) {
                    expect(nodes.get(i) + ":" + String.join(",", order),
                           String.join(",", nodes.subList(i, nodes.size())));
                }
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 12.5 A small implementation with a clear limit

A chain listed in reverse order can force almost one full scan per edge. The teaching implementation favors clarity. A large repository can build a reverse index once, put the changed node on a queue and visit only previously unseen consumers. In both designs, scope the graph to one consistent revision. Mixing edges from before and after a rename can invent a dependency that never existed.

An omitted edge remains invisible. Ask a second reviewer to start from a generated artifact and reconstruct its inputs. Compare that account with the recorded graph. In a build harness, record actual reads where feasible and investigate undeclared dependencies.

## 12.6 Exercises and review notes

**1. Change only C.** In the diamond the expected set is C and D. A and B supply context but do not automatically become invalid.

**2. Remove A rather than editing it.** Traverse the old links before dropping them. Otherwise the deletion can erase the only record that tells you who depended on A.

**3. Introduce a shared template.** Link it to every artifact that actually consumes it. A template upgrade may require a broad regeneration even when no business rule changed.

The affected set is a work list. Chapter 13 asks who can move an item from that list to release readiness.

[← Chapter 11](chapter-11.md) · [Contents](contents.md) · [Chapter 13 →](chapter-13.md)
