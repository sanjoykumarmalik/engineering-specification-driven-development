# Chapter 35 · From GSD Project Intent to a Traceable Roadmap

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VII · GSD Core

[← Chapter 34](chapter-34.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-35/README.md) · [Chapter 36 →](chapter-36.md)

## 35.1 Three different meanings of “remind me”

When Meera asks for a reminder she means, “Tell me I am still responsible.” A developer hears, “Send another message to Ravi.” The support lead assumes a supervisor will be alerted automatically if nobody accepts.

All three designs might increase the number of messages. Only the first one addresses Meera's request. Before estimating a phase, settle the recipient and the effect. The first useful outcome in this pilot is an observable intention addressed to the current owner. The actual delivery channel remains undecided.

A roadmap becomes easier to review when a reader can follow the same decision from the project brief to an example and back. We will do that for one small milestone.

![A phase takes responsibility for proving an outcome even when several tasks contribute to it.](images/chapter-35/decision.png)

*Figure 35.1 · A phase takes responsibility for proving an outcome even when several tasks contribute to it.* [Mermaid source](images/chapter-35/decision.mmd)

## 35.2 Give each planning artifact a distinct job

During GSD onboarding, review the proposed project description first. It should let the next engineer decide whether automatic reassignment belongs in this milestone. The reference project uses the following brief.

[PROJECT.md](../code/chapter-35/workshop/PROJECT.md)

```markdown
# North desk reminder pilot

An outgoing supervisor needs to notice a pending transfer before leaving the desk. The pilot displays a reminder intention to the current owner. Offering, reminding and accepting have different consequences. A reminder cannot change the owner.

## Constraints

Java 21 in memory. One authorized tenant. Existing offers have a site, case, generation, owner and trusted creation second. No external delivery, new scheduler, persistent store or automatic reassignment. The pilot supplies observations in order.
```

The requirements then give each decision a stable identity. The names can survive a change in plan numbering. A task can move from one wave to another without renaming the product requirement.

[REQUIREMENTS.md](../code/chapter-35/workshop/REQUIREMENTS.md)

```markdown
# Requirements

- [ ] **REM-01** A pending offer first qualifies at elapsed second 300. Accepted or withdrawn offers never qualify on later observations.
- [ ] **REM-02** Record one intention per eligible site, case and offer generation in a single run. A new generation may qualify independently.
- [ ] **REM-03** Show the current owner on a new intention. Preserve the owner throughout evaluation.

| ID | Accountable phase | Example |
| :--- | :--- | :--- |
| REM-01 | 1 | Age 299 waits and age 300 qualifies |
| REM-02 | 1 | A repeated scan cannot create a second intention |
| REM-03 | 1 | The new intention names Meera while Ravi remains the target |
```

The third requirement is the one most likely to disappear during implementation. A perfect timer and a perfect duplicate filter can still address the wrong person. Keeping REM-03 visible forces someone to decide where a recipient can be observed.

### Draw a line around the pilot

Suppose operations asks for automatic escalation if the owner has gone home. Write down what this would require. Who is the authorized replacement? Does the previous offer expire? Can Ravi still accept? Does the new person receive responsibility or only a notice? The proposed change introduces another ownership operation. Defer it explicitly and tell the sponsor what the pilot will demonstrate instead.

## 35.3 Make a roadmap that can be checked

The following authored sample is deliberately one phase. The output of an interactive session may have different wording or additional project state. Keep the reference copy separate.

[ROADMAP.md](../code/chapter-35/workshop/ROADMAP.md)

```markdown
# Roadmap

## Phases

- [ ] **Phase 1: Reminder** - Demonstrate a scoped owner reminder.

## Phase Details

### Phase 1: Reminder
**Goal**: The existing owner sees one reminder intention for an overdue pending offer.
**Depends on**: Nothing
**Requirements**: REM-01, REM-02, REM-03
**Success Criteria**:
  1. An offer waits at 299 seconds and qualifies at 300.
  2. Closed offers produce no new intention.
  3. A second scan is silent and a new offer can qualify independently.
  4. Meera remains the owner.
**Plans**: 2 plans

Plans:
- [ ] 01-01-PLAN.md — Settle time and status.
- [ ] 01-02-PLAN.md — Deduplicate and display owner intentions.
```

Why one phase and two plans? The value appears when the supervisor can see a reminder for an eligible offer and a repeat scan remains silent. A date calculation on its own is difficult for that supervisor to evaluate. The engineering work can still be split into two independently reviewable changes.

### Inspect what GSD Core actually reads

In the `north-reference` directory installed in Chapter 34, run the local helper. Use a new PowerShell session if necessary and restore the directory variables.

```powershell
$reference = Join-Path $HOME 'north-reference'
Set-Location $reference
$tool = '.\.claude\gsd-core\bin\gsd-tools.cjs'
$phase = node $tool roadmap get-phase 1 | ConvertFrom-Json
if ($LASTEXITCODE -ne 0 -or !$phase.found) { throw 'Phase 1 was not found' }
$phase.phase_name
$phase.goal
$phase.success_criteria
```

The verified fixture returns Reminder and four success criteria. If your parsed output differs, inspect the actual heading and list syntax before asking an assistant to rewrite the whole document. A human-readable heading and a machine-recognized heading can differ by a surprisingly small amount.

In the live checkout invoke `/gsd-progress` after onboarding and inspect `.planning/PROJECT.md`, `REQUIREMENTS.md`, `ROADMAP.md` and `STATE.md`. The last three are also in `.planning`. If the live phase number differs, substitute it in later commands. The reference directory deliberately supplies no fabricated progress history.

### Work backward from the demonstration

Give the team four index cards. On each card write one success criterion, the condition under which it will be observed and a reason that the observation might mislead.

| Observation | Related requirement | Possible false confidence |
| :--- | :--- | :--- |
| WAIT then SHOW-M | REM-01 and REM-03 | Opening at zero can hide an absolute-time defect. |
| No display after closure | REM-01 | The system might suppress every event. |
| No second intention | REM-02 | The key may also suppress a legitimate reoffer. |
| Meera remains owner | REM-03 | A constant M could pass a one-person example. |

Add a second site with a different owner and the same local case number. That single decision improves both the recipient and identity tests. It also shows why the team should design examples while the roadmap is still easy to change.

## 35.4 Java workshop · Allocation

**Working directory** · [code/chapter-35](../code/chapter-35/README.md) · JDK 21 and PowerShell 7

### Make a prediction

The first token lists committed requirement IDs separated by commas. Each later token assigns one requirement to a primary phase. Any number of supporting tasks may exist outside this ownership register.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A A/1 | COVERED | One owner |
| C02 | A,B A/1 | MISSING B | Forgotten requirement |
| C03 | A A/1 A/2 | CONFLICT A | Two primary phases |
| C04 | A A/1 A/1 | COVERED | Identical repeat |
| C05 | A X/1 | UNPLANNED X | Scope creep |
| C06 | A,B B/1 A/1 | COVERED | Shared phase |
| C07 | B,A | MISSING A,B | No assignment |
| C08 | A,B A/1 B/2 A/3 | CONFLICT A | Late change |

**Claude Code review brief**

> Explain the difference between C03 and C04. Which observation describes repeated ingestion of one decision? Which one requires a product planning decision? Preserve the requirement IDs.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-35/starter/Allocation.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected CONFLICT A, saw COVERED
PASS C04
PASS C05
PASS C06
PASS C07
FAIL C08 expected CONFLICT A, saw COVERED
Cases = 8, failures = 2
```

The starter silently replaces the owner in its map. Looking only at the final key set hides the reassignment. Inspect the previous phase before accepting another declaration. Identical declarations are harmless in this teaching inventory. The conflict stops the run before coverage can be claimed.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Allocation.java`. Keep the [case table](../code/chapter-35/specifications/cases.md) and [test reader](../code/chapter-35/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Allocation {
    public static String run(String input) {
        String[] words = input.split(" ");
        var needed = new TreeSet<>(List.of(words[0].split(",")));
        var owners = new HashMap<String, String>();
        for (int i = 1; i < words.length; i++) {
            String[] p = words[i].split("/");
            if (!needed.contains(p[0])) return "UNPLANNED " + p[0];
            String prior = owners.put(p[0], p[1]);
            if (prior != null && !prior.equals(p[1])) return "CONFLICT " + p[0];
        }
        needed.removeAll(owners.keySet());
        return needed.isEmpty() ? "COVERED" : "MISSING " + String.join(",", needed);
    }
}
```

## 35.5 Can a complete-looking roadmap hide two owners?

Hold coverage fixed and give one requirement a second accountable phase. Supporting work in another phase is legitimate. A second primary owner violates the chosen accountability convention.

Run the [generated checks](../code/chapter-35/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for A,B A/1 B/2 A/2
Expected CONFLICT A, saw COVERED
Checks = 46, failures = 23
```

The reference result is `Checks = 46, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Allocation.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int phase = 2; phase <= 24; phase++) {
            expect("A,B A/1 B/" + phase, "COVERED");
            expect("A,B A/1 B/" + phase + " A/" + phase, "CONFLICT A");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 35.6 Review a proposed second phase

A teammate wants Phase 2 to add a customer-facing notification. REM-01 will be relevant to both phases. Does that violate our ownership rule?

No. The rule applies to the *primary acceptance decision* for a committed requirement. Phase 2 can depend on the established timer. It needs its own requirement describing delivery, retries and disclosure. Calling that work REM-01 again would make it unclear which behavior the first approval covered.

**Exercise.** The roadmap includes a separate point about restart recovery while the brief excludes persistence. What should change? Either move recovery into a clearly deferred section or renegotiate the scope and supply an independent restart test. A milestone cannot quietly acquire a durability promise because a planner considers it standard practice.

**Exercise.** Why not equate a checked requirement box with evidence? A check mark tells us somebody updated a document. To establish behavior, identify the tested candidate and the observation that justified that update.

The roadmap now states five minutes. Chapter 36 asks which instant starts the clock and which decision wins at the boundary.

[← Chapter 34](chapter-34.md) · [Contents](contents.md) · [Chapter 36 →](chapter-36.md)
