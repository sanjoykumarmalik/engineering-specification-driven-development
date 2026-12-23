# Chapter 23 · Product Discovery and the BMAD Product Requirements Document

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part V · BMAD Method

[← Chapter 22](chapter-22.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-23/README.md) · [Chapter 24 →](chapter-24.md)

## 23.1 “I saw it” and “I have it”

During a shift review, Meera asks who took E52. Ravi remembers opening the case just before lunch. Anika remembers seeing Ravi's name in the activity panel. Neither of them accepted responsibility.

The first request to the product team is simple. Add a green tick beside every case a supervisor has viewed. Before discussing colors, ask the supervisor who leaves at six what the tick allows her to do. Can she go home knowing someone else has the case?

A product requirements document, or PRD, earns its keep when two plausible interpretations would lead to different decisions. Here we need to distinguish visibility, attention and responsibility. We can demonstrate the first and third with separate records. We have no reliable measure of attention.

![A coverage report first establishes whether the desk is showing the right work.](images/chapter-23/decision.png)

*Figure 23.1 · A coverage report first establishes whether the desk is showing the right work.* [Mermaid source](images/chapter-23/decision.mmd)

## 23.2 Interview the outgoing lead

Try three questions in sequence. Let the answer to each one narrow the next.

| Question | Illustrative answer | Consequence |
| :--- | :--- | :--- |
| When can you stop watching a case? | When another eligible lead accepts it. | Capture acceptance separately from viewing. |
| What if the next lead is delayed? | I still own it until they take it. | An offer preserves the incumbent. |
| What if I forward the message to someone else? | They may help, but I named Ravi. | The receiving identity matters. |

That last answer changes the scope of the product. A forwarded link can no longer serve as sufficient evidence of acceptance. Keep the authority rule in the PRD. Give the architect room to choose how to enforce it.

### Use the PM workflow

In the initialized workshop, start `/bmad-agent-pm`. Ask John, the product manager in this snapshot, to use the [PRD workflow](https://docs.bmad-method.org/plan/write-a-prd/). Provide the interview answers and the reviewed repository context. Keep the supplied [sample PRD](../code/chapter-23/specifications/product-requirements.md) aside for comparison.

> Draft the North exception desk requirements for one staffed site. Separate discovery evidence from assumptions. Include a journey, explicit non-goals, measurable outcomes and an example that would disprove each critical rule. Ask about unresolved ownership before setting a target. Stop for review before writing implementation tasks.

Read the draft aloud as the outgoing lead. Look for a verb that makes responsibility change. “The system supports handover” gives the implementer too much freedom. “The current lead remains responsible until the named recipient accepts” lets us decide a disputed case.

### A reversible BMAD customization

The interview uncovered two rules that apply every time this product manager discusses North's queue. Repeating them in each prompt invites drift. We can attach them to the PM's project-level configuration and test whether the next session will receive them in the resolved instructions.

The [team override](../code/chapter-23/workshop/bmad-agent-pm.toml) has a small, deliberate scope. It belongs in `_bmad/custom/bmad-agent-pm.toml` for this workshop. Open the installed PM skill's `customize.toml` and read the comments describing the team and personal layers. In this snapshot persistent facts are appended. A contradictory personal fact could leave the agent with two incompatible instructions.

```toml
[agent]
persistent_facts = [
  "At the North desk, displaying a case never establishes ownership.",
  "An offer preserves the current owner until the named recipient accepts."
]
```

Run the [customization test](../code/chapter-23/scripts/verify-customization.ps1) with the Chapter 21 variables still set. Use a fresh, idle workshop with no existing PM override. The test briefly places the file in the team location. It refuses to replace an existing file.

```powershell
& "$book\code\chapter-23\scripts\verify-customization.ps1" -Project $desk
```

Compare the output with [the saved run](../code/chapter-23/expected-output/customization.txt).

```text
PASS baseline
PASS team facts
PASS rollback and unchanged defaults
```

The first check establishes that no standing facts are present. The second validates the override with the installed resolver and compares both resolved strings. The last removes the temporary file, resolves again and compares the original settings and shipped file digest. The script isolates this project from outer BMAD workspaces. If the process is forcibly terminated, inspect the disposable directory before rerunning it.

To study the conversation separately, deliberately install the same file in the disposable project after the test. A new session should have access to the facts. Ask whether Ravi owns a case he merely opened. Keep the answer and compare it with a baseline session under the same conditions.

```powershell
$team = Join-Path $desk '_bmad\custom\bmad-agent-pm.toml'
$sample = Join-Path $book 'code\chapter-23\workshop\bmad-agent-pm.toml'
[IO.File]::Copy($sample, $team, $false)
try {
    Push-Location $desk
    try { claude } finally { Pop-Location }
} finally {
    Remove-Item -LiteralPath $team
}
```

Start `/bmad-agent-pm` inside that session. Keep the workshop idle apart from this experiment. The command removes the temporary override when the CLI exits. The automated run establishes configuration behavior. A conversation tests whether the assistant applies it. The acceptance examples still decide whether the resulting application honors the rule.

### Define the denominator before the dashboard

At a fixed observation time take the eligible set from independent review history. Derive the displayed set from what the desk returned. Derive ownership from accepted assignments still in force. Use the same tenant, site, cutoff and identity across all three. A different cutoff can turn an ordinary closure into a false omission.

Suppose the eligible set is A and B, the desk shows A and C, and both eligible cases have owners. A dashboard based on counts displays two of two. Set comparison reveals one missing case and one unexpected case. In a real investigation preserve both differences. The lab returns the first reason an operator should investigate.

| Measure | Calculation for this snapshot | Result |
| :--- | :--- | :--- |
| Visibility | Eligible and displayed divided by eligible | 1 of 2 |
| Ownership | Eligible and assigned divided by eligible | 2 of 2 |
| Unexpected visibility | Displayed outside eligibility | 1 |
| Omitted work | Eligible outside display | 1 |

An unexpected display could be a foreign case, a recently closed case or a timing discrepancy. The label `EXPOSURE` triggers inspection. Establish the cause before counting confirmed incidents. With no eligible cases, report the absence of work and still check unexpected visibility.

### Decide which requirement belongs at which level

Ravi wants the pending offer shown in amber. Meera wants the outgoing owner preserved. Both comments arrive in the same workshop. Should both become persistent PM facts?

Try changing the interface. The desk now has a text-only terminal view for a supervisor working over a slow connection. The amber requirement needs a different expression. The ownership requirement survives intact. A spoken handover over a support line would still need the same ownership rule.

| Decision | Where to maintain it | Evidence |
| :--- | :--- | :--- |
| Offering a case retains its owner. | Product invariant shared by the relevant stories | State before and after the offer |
| The desk must distinguish offered from accepted. | Journey and interaction requirements | A supervisor can identify outstanding work |
| The graphical view uses an amber indicator with text. | Proposed interface design | A usability review of that view |
| The Java exercise begins at revision 3. | Story fixture | Reproducible test history |

Use the same test before copying a requirement into a long-lived agent setting. A standing fact can be useful across several product conversations. It also creates another copy that can go stale. Name the authoritative decision and include the override in the review when that decision changes.

If the team later approves reassignment by an incident commander, the word “only” in the original story needs careful attention. Decide whether emergency takeover is an exception to acceptance or a separate operation. Write the distinguishing example before allowing either interpretation into the PM's standing context.

## 23.3 Lab · Challenge the product metric

Open `code/chapter-23` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-23/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Three comma-separated sets divided by slashes represent eligible, displayed and accepted assignments for one snapshot. Dash denotes the empty set. A letter is a fully scoped surrogate identity. Display errors take priority. The lab does not authenticate people.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A/A/A | COVERED | One acknowledged assignment |
| C02 | A,B/A,B/A | UNASSIGNED | Visibility alone |
| C03 | A,B/A/A | MISSING | Missing second episode |
| C04 | A/A,C/A | EXPOSURE | One extra episode |
| C05 | A,B/A,C/A | EXPOSURE | Equal counts hide two errors |
| C06 | -/-/- | NO_WORK | No eligible work |
| C07 | -/A/- | EXPOSURE | Unexpected entry |
| C08 | B,A/A,B/B,A | COVERED | Ordering independent |

### Review with Claude Code

> Classify C05 without consulting Java. Calculate both set differences. Explain why accepted ownership cannot override a display discrepancy. Identify one stakeholder question the data cannot answer.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-23/starter/QueueOutcome.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected EXPOSURE, saw MISSING
FAIL C05 expected EXPOSURE, saw MISSING
PASS C06
FAIL C07 expected EXPOSURE, saw MISSING
PASS C08
Cases = 8, failures = 3
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter interprets any mismatch as missing work. Test a display that contains all the eligible cases plus one other case. Nothing is missing. Check that every displayed identity belongs to the eligible set before testing equality. The order of those checks determines which fault wins in C05.

### Verify the change

Edit only `work/QueueOutcome.java` for the repair. Leave the approved cases and [runner](../code/chapter-23/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-23/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class QueueOutcome {
    public static String run(String input) {
        var groups = input.split("/", -1);
        Set<String> eligible = ids(groups[0]);
        Set<String> shown = ids(groups[1]);
        Set<String> owned = ids(groups[2]);
        if (!eligible.containsAll(shown)) return "EXPOSURE";
        if (!shown.equals(eligible)) return "MISSING";
        if (eligible.isEmpty()) return "NO_WORK";
        if (!owned.containsAll(eligible)) return "UNASSIGNED";
        return "COVERED";
    }
    private static Set<String> ids(String group) {
        if (group.equals("-")) return Set.of();
        return new HashSet<>(List.of(group.split(",")));
    }
}
```

### Additional experiment · Hold the count constant and change membership

Use three known identities and let the report show exactly one case. Give the eligible case a valid assignment. If the displayed identity changes, the count and apparent ownership rate remain unchanged. The only clue is the identity comparison.

Run each pairing again without an assignment. The error about unexpected display must still surface first. The product owner may prefer a report with several findings. Changing to that design affects downstream expectations, so keep the separate differences available rather than discarding them after choosing a primary label.

A useful follow-up is to investigate whether an episode ID has the same meaning in every source. Comparing a local display number with a tenant-wide key can manufacture both a missing record and a spurious exposure.

Run [the experiment](../code/chapter-23/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for A/B/A
Expected EXPOSURE, saw MISSING
Checks = 18, failures = 12
```

**Reference observation**

```text
Checks = 18, failures = 0
```

The [PowerShell runner](../code/chapter-23/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = QueueOutcome.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var ids = List.of("A", "B", "C");
        for (String eligible : ids) {
            for (String displayed : ids) {
                String pair = eligible + "/" + displayed + "/";
                if (eligible.equals(displayed)) {
                    expect(pair + eligible, "COVERED");
                    expect(pair + "-", "UNASSIGNED");
                } else {
                    expect(pair + eligible, "EXPOSURE");
                    expect(pair + "-", "EXPOSURE");
                }
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 23.4 Negotiate a pilot without inventing a service target

An early draft promises 99 percent assignment within five minutes. Where did five minutes come from? A staffed morning shift and a night shift with an on-call supervisor have different operating constraints. In the sample PRD the target stays open. The data collection decision can proceed.

**Exercise.** At 09:00 four eligible cases open. At 09:04 two are assigned. At 09:06 another is assigned. The fourth remains unassigned at 09:10. How many met a proposed five-minute objective?

**Worked answer.** Two of four. Measuring the three accepted cases alone would give two of three. The fourth case must remain in the denominator after its deadline. If the observation ended at 09:03, the cohort would still be too young for a final result.

**Review question.** Could the Java model prove that the named person took responsibility? No. The third input is already a set of cases with accepted assignments. An upstream fault could populate it from page views. Trace one assignment back to a decision with an actor before trusting this report.

REQ-2 sounds straightforward until two supervisors choose the same case. The architecture decision in Chapter 24 gives those two clicks an unambiguous outcome.

[← Chapter 22](chapter-22.md) · [Contents](contents.md) · [Chapter 24 →](chapter-24.md)
