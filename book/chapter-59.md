# Chapter 59 · Comparing BMAD, GSD, OpenSpec and Spec Kit on One Decision

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XI · GitHub Spec Kit and Comparative Framework Engineering

[← Chapter 58](chapter-58.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-59/README.md) · [Chapter 60 →](chapter-60.md)

## 59.1 Four teams, one difficult question

At the end of the pilot, the engineering manager asks each team to bring its best example of specification-driven development. One brings a story with a careful review. One brings a phase plan and a verification record. One brings an archived change. The last brings a feature directory and its constitution.

Maya has a simpler request. “If a new label arrives while I’m reading the old offer, which reference will I see?”

The team that answers with the most files has misunderstood the question. A fair comparison begins with the decision and follows it through each workflow. This chapter gives you a reproducible exercise for doing that comparison, along with a way to reject a deceptively reassuring result in which two implementations agree and both are wrong.

![Compare behavior with an independent expectation before comparing delivery effort.](images/chapter-59/decision.png)

*Figure 59.1 · Compare behavior with an independent expectation before comparing delivery effort.* [Mermaid source](images/chapter-59/decision.mmd)

## 59.2 Freeze the product question

Give each team the following one-page handoff. The decision owner should review the fixture expectations before either team starts. Keep an unmodified copy with the reviewer.

[handoff.md](../code/chapter-59/workshop/handoff.md)

```markdown
# Desk handoff · snapshot revision 1

Decision owner · North desk lead. Scope · one authorized tenant, one correlated episode. Proposed behavior only.

| Binding | Single change from control | Required outcome |
| :--- | :--- | :--- |
| R1 / A | Pending N/N and 4/4 for E41 | SHOW N/E41@4 |
| R1 / B | A with status withdrawn | HIDDEN |
| R2 / C | Pending N/N and 4/4 for E41 | SHOW N/E41@4 |
| R2 / D | C with label revision 5 | REFRESH |

Retain independent coverage for wrong site, trailing revision and a closed offer with stale data. The four rows omit tenant isolation and UI clearing. Never infer those results from this handoff.

For review, record candidate identity, fixture revision, command, exit status, observed values and remaining risks. Reopen the decision if the trusted scope changes.
```

The deliberately small scope prevents a new screen design from winning a comparison about correlation. It also keeps the comparison honest about what remains unresolved. The handoff does not specify how a tenant is selected. That omission will matter in Chapter 60.

## 59.3 Translate the decision into each workflow

The following are North’s chosen intervention points. Each framework admits other approaches. Use the earlier workshops to inspect the implementation details before adopting a pattern.

| Workflow | Where the question first appears | Extension the team owns | Evidence to request |
| :--- | :--- | :--- | :--- |
| BMAD | Story acceptance discussion | Project review skill and clause checker from Chapters 32–33 | Positive and negative observations for each clause |
| GSD Core | Phase planning and verification | Repeatable plan review and independent evidence from Chapters 40–43 | Candidate identity, expected cases and fresh run |
| OpenSpec | Current capability and proposed delta | Artifact dependency, register and gate from Chapters 51–55 | Retained scenarios, refusal and merged result |
| GitHub Spec Kit | Constitution and feature story | Template override and feature review from Chapters 56–58 | Answered refusal question, task trace and replay |

### BMAD · Recover the question during discovery

Start with the statement “The desk displays the latest label.” Ask the story author to act out the moment between two reads. A useful revised acceptance clause identifies the offer revision, label revision and the forbidden display. Bind C to the ordinary case and D to the disagreement. Reuse the review approach in [Chapter 32](chapter-32.md). Verify that the story reviewer asks why showing the newest available label could mislead the owner.

If this intervention prevents an ambiguous story from reaching estimation, it may be worth more than another downstream check. Measure how often the decision changes during review, and inspect whether the change removed a real ambiguity.

### GSD · Preserve a decision while work is underway

Imagine the phase plan is regenerated after a developer already ran A and B. The revised plan adds C and D. Reuse the approach in [Chapter 43](chapter-43.md) to bind evidence to the selected implementation and revised fixtures. The older run remains useful historical information. It cannot answer the new question about revision 5.

Apply the plan review twice and inspect the result. A duplicated instruction on every retry increases review effort and makes it harder to distinguish a new requirement from a repeated comment. Then apply the same extension to an unrelated phase and confirm it stays quiet.

### OpenSpec · Protect an accepted capability

Begin with the exact current statement. Compare the full replacement against the accepted examples. Keep old role reversals, introduce the snapshot obligation and inspect the final merged specification. Ask what happens if another change modifies the pending requirement while this work is open. [Chapter 46](chapter-46.md) supplies the collision exercise.

A custom dependency is useful here because task authors in several changes consume the same kind of register. If only one team ever needs a one-off question, the maintenance cost of a schema fork may outweigh the benefit.

### Spec Kit · Make the author answer earlier

Put the recurring obligation in the constitution, ask for the single changed fact in the template and identify the assertion in the feature plan. Generate a **new** feature after installing the override. Compare it with the existing feature that predates the change. [Chapter 58](chapter-58.md) explains why the existing document is an unreliable probe for a new template.

## 59.4 Run an independent behavioral comparison

The following adapter compiles against either version of Chapter 48’s Snapshot. It preserves the exact reference for a successful display by accepting only the expected string. It translates the two particular refusal outcomes into short labels for comparison. Unexpected results remain unexpected.

[Replay.java](../code/chapter-59/workshop/Replay.java)

```java
import java.util.List;

public final class Replay {
    static String observe(String input) {
        String result = Snapshot.run(input);
        if (result.equals("SHOW N/E41@4")) return "show";
        if (result.equals("HIDDEN")) return "hide";
        if (result.equals("REFRESH")) return "refresh";
        return "unexpected";
    }

    public static void main(String[] args) {
        var results = List.of(
            "A/" + observe("N/N/4/4/pending/E41"),
            "B/" + observe("N/N/4/4/withdrawn/E41"),
            "C/" + observe("N/N/4/4/pending/E41"),
            "D/" + observe("N/N/4/5/pending/E41"));
        String actual = String.join(",",results);
        String expected = "A/show,B/hide,C/show,D/refresh";
        String verdict = Parity.run(expected + " " + actual);
        System.out.println(actual);
        System.out.println(verdict);
        if (!verdict.equals("PARITY")) System.exit(1);
    }
}
```

From the chapter lab run the same adapter twice.

```powershell
& pwsh -NoProfile -File .\scripts\compose.ps1 -SnapshotVersion starter
$LASTEXITCODE
& pwsh -NoProfile -File .\scripts\compose.ps1 -SnapshotVersion completed
$LASTEXITCODE
```

The starter emits `A/show,B/hide,C/show,D/show` and the comparator reports RIGHT WRONG D with exit 1. The completed reader emits `A/show,B/hide,C/show,D/refresh` followed by PARITY and exit 0. These are observed Java outcomes. The book has not measured four independent teams or four autonomous implementations. The adapter supplies a common test that such teams can reuse.

A detail worth questioning is that C repeats A. This is intentional. Each serves as the control for one different change. Keep the pair relationships visible even when a runner shares setup. The adapter makes four calls to a pure function. If the implementation mutates state, isolate the trials and prove the initial conditions are equivalent.

## 59.5 Choose a framework without manufacturing a score

Run a short trial with the same brief and time budget. Rotate participants if a team already knows one tool well. Record the time until the first counterexample, minutes of active review, unresolved decisions at handover, incorrect approvals on a seeded defect and effort to restore a previous workflow. Separate installation time from subsequent changes. Report actual observations with denominators, including failed runs.

Make a refusal failure disqualifying for this pilot. For the remaining approaches, choose the lightest intervention that resolves the recurring failure. A team losing decisions during discovery might begin with the story review. A team losing them while reconciling concurrent changes might start with a capability baseline. A team that already has an effective feature workflow might need only the project override.

Avoid maintaining four authoritative copies of the same decision. When two tools must coexist, appoint one owner for the accepted behavior, give adapters a stable revision and have generated views point back to it. A correction proposed downstream must find its way back to the authoritative version before the next regeneration.

## 59.6 Java workshop · Parity

**Working directory** · [code/chapter-59](../code/chapter-59/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each side of the space lists comma-separated fixture/outcome pairs for A through D. Compare with an independent oracle. Outputs are canonical decision classes. Require exactly one result per fixture.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A/show,B/hide,C/show,D/refresh D/refresh,C/show,B/hide,A/show | PARITY | Different order |
| C02 | A/show A/show | LEFT MISSING | Shared omission |
| C03 | A/show,B/hide,C/show,D/show A/show,B/hide,C/show,D/show | LEFT WRONG D | Shared mistake |
| C04 | A/show,B/hide,C/show,D/refresh A/show | RIGHT MISSING | Partial report |
| C05 | A/show,A/show A/show | LEFT INVALID | Duplicate |
| C06 | A/show,B/hide,C/show,D/refresh A/show,B/show,C/show,D/refresh | RIGHT WRONG B | Withdrawal |
| C07 | A/show,B/hide,C/show,D/refresh A/show,B/hide,C/show,D/refresh | PARITY | Agreement |
| C08 | X/show X/show | LEFT INVALID | Unsupported ID |

**Claude Code review brief**

> Construct two identical reports that both omit D. Construct two others that both display the wrong revision. Show which independent expectation exposes each error, then reorder a valid report to ensure the comparison respects identity.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-59/starter/Parity.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected LEFT MISSING, saw PARITY
FAIL C03 expected LEFT WRONG D, saw PARITY
PASS C04
PASS C05
PASS C06
PASS C07
FAIL C08 expected LEFT INVALID, saw PARITY
Cases = 8, failures = 3
```

The starter treats identical text as proof. Remove the shortcut and evaluate each side independently. A report can be incomplete, internally inconsistent or wrong even when copied perfectly. The checker reports the first affected side. Retain both source reports for diagnosis.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Parity.java`. Keep the [case table](../code/chapter-59/specifications/cases.md) and [test reader](../code/chapter-59/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Parity {
    private static String inspect(String report) {
        var oracle = Map.of("A","show","B","hide","C","show","D","refresh");
        var seen = new TreeMap<String,String>();
        for (var record : report.split(",", -1)) {
            var p = record.split("/", -1);
            if (p.length!=2 || !oracle.containsKey(p[0]) ||
                seen.putIfAbsent(p[0],p[1])!=null) return "INVALID";
        }
        if (seen.size()!=oracle.size()) return "MISSING";
        for (var key : seen.keySet())
            if (!oracle.get(key).equals(seen.get(key))) return "WRONG "+key;
        return "OK";
    }
    public static String run(String input) {
        var p = input.split(" ");
        var a = inspect(p[0]);
        if (!a.equals("OK")) return "LEFT "+a;
        var b = inspect(p[1]);
        return b.equals("OK") ? "PARITY" : "RIGHT "+b;
    }
}
```

## 59.7 What if both workflows inherit the same bad assumption?

Substitute the same incorrect outcome for D on both sides. Each pair agrees perfectly. Only the independent fixture contract distinguishes the one acceptable report.

Run the [generated checks](../code/chapter-59/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for A/show,B/hide,C/show,D/show A/show,B/hide,C/show,D/show
Expected LEFT WRONG D, saw PARITY
Checks = 4, failures = 3
```

The reference result is `Checks = 4, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Parity.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (var status : List.of("show","hide","refresh","reject")) {
            var row="A/show,B/hide,C/show,D/"+status;
            expect(row+" "+row,status.equals("refresh")?"PARITY":"LEFT WRONG D");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 59.8 Decision exercise

An architecture council wants one mandatory framework because support costs are rising. Write a two-paragraph response.

A defensible first paragraph names the interoperability contract every team must meet. For North that includes the owner, current decision, counterexample, tested candidate and reversal path. The second proposes a limited comparison of training, upgrades and defect detection. Central support may justify standardizing a tool. The fixture contract gives the council a way to see whether standardization would discard an important behavior.

Now add a fifth team that already has another framework. Give it the same handoff. If it can recover the decision, expose the seeded defect and reproduce its evidence, the real question becomes the cost of maintaining its integration. That is a better conversation than comparing command names.

The four workflows now share a product question. In Part XII the business expands, and one of the most comfortable assumptions in that question stops being true.

[← Chapter 58](chapter-58.md) · [Contents](contents.md) · [Chapter 60 →](chapter-60.md)
