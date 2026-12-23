# Chapter 36 · Discussing a Phase and Settling Boundary Decisions

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VII · GSD Core

[← Chapter 35](chapter-35.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-36/README.md) · [Chapter 37 →](chapter-37.md)

## 36.1 Five minutes according to whom?

The offer was prepared at 17:54:58, recorded at 17:55:00 and displayed to Ravi at 17:55:07. At 18:00 Meera is still watching the queue. Is her reminder due?

A developer who starts the clock when the form opens gets 302 seconds. A developer using the stored offer gets 300. A developer using the browser display gets 293. Two may agree today and disagree as soon as another part of the system slows down.

This is the kind of question a useful phase discussion settles. Nobody needs a debate about every implementation detail. The team needs decisions that change the examples, the data it must retain or the meaning of the result.

![Eligibility uses elapsed time and the state visible at the observation.](images/chapter-36/decision.png)

*Figure 36.1 · Eligibility uses elapsed time and the state visible at the observation.* [Mermaid source](images/chapter-36/decision.mmd)

## 36.2 Facilitate the discussion with a disputed example

In the `north-live` checkout start `/gsd-discuss-phase 1`, substituting the phase ID confirmed in Chapter 35. Read the installed discussion command if you are using a different release. Its purpose is to collect decisions that downstream research and planning can use. Supply the three timestamps before suggesting a solution.

> Ask me to choose which recorded event starts the timer. Then walk through seconds 299, 300 and 301, a late scanner, a withdrawal and a new offer. Separate approved product choices from implementation options. Carry unanswered questions forward without widening this phase.

Here are the answers North chose for the reference project. This is an authored comparison document.

[01-CONTEXT.md](../code/chapter-36/workshop/01-CONTEXT.md)

```markdown
# Phase 1 · Reminder decisions

## Decisions

- D-01 Use elapsed whole seconds since the recorded offer, including second 300.
- D-02 Consult the committed status at evaluation. A prior acceptance or withdrawal suppresses creation. A later acceptance cannot erase an earlier intention.
- D-03 Address the owner recorded on this open offer. Never reselect a recipient from the current roster.
- D-04 Treat negative ages as invalid observations. Record no intention.
- D-05 Key the in-memory ledger by site, episode and generation inside one trusted tenant.

## Deferred

Scheduling frequency, service restart, loss of an acknowledgement and delivery after acceptance need separate operating decisions. No deployment follows from the fixture.
```

Notice the distinction between D-01 and D-02. The first determines when an offer becomes old enough. The second tells the observer which state to inspect. Elapsed time alone cannot tell us whether the offer is still actionable.

### Five questions to resolve with the operator

| Question | North's decision | Consequence for the plan |
| :--- | :--- | :--- |
| Which start event? | The accepted creation of the offer | Retain a trusted creation second. |
| What happens exactly at 300? | The threshold is inclusive. | Include equality in the example. |
| What if the scan runs at 327? | Still eligible if pending. | Use a threshold, not a one-second equality window. |
| Who sees it after a shift change? | The current owner of this offer | Do not consult the new duty roster. |
| What if the clock appears to run backward? | Emit a clock discrepancy. | Keep corrupt observations out of the ledger. |

The last row requires more thought than it first appears. Clamping a negative age to zero would delay the reminder and make an invalid observation look normal. North prefers an explicit signal that an operator can investigate. The teaching program reports CLOCK even if the observed status is closed. That diagnostic precedence is a choice, and the last table case makes it visible.

## 36.3 Separate eligibility from scheduling

North's pilot evaluates an observation. It does not promise that a worker will run at precisely the five-minute mark. Suppose scans occur at 17:59:58 and 18:00:28 for an offer created at 17:55:00. The first scan sees age 298. The second sees 328 and qualifies. Both evaluations are correct.

If the business asks for a reminder to be visible by 18:00:05, the team needs an additional service objective. A worker that wakes every thirty seconds cannot meet a five-second bound in every alignment. Queue delay, storage latency and rendering time matter too. Keep the threshold decision separate from the operating commitment, as we did with delivery in Chapter 10.

### The tie at 18:00

An acceptance and a scan can have the same displayed second. A timestamp rounded to a second cannot establish which one committed first. Give the observer a coherent view.

| Committed order | State evaluated by scanner | Result |
| :--- | :--- | :--- |
| Acceptance then scan | Accepted | CLOSED |
| Scan then acceptance | Pending at 300 | DUE at the scan |
| Withdrawal then scan | Withdrawn | CLOSED |

In the second history the system might already have created an intention when the acceptance arrives. Whether dispatch should cancel that intention is a separate requirement. Write it down for later. Do not let a developer infer the answer from a convenient implementation detail.

Compare the live phase context with the reference. A sentence such as “handle races appropriately” cannot distinguish these rows. Ask for the example to be written into the context while everyone still remembers why the distinction mattered.

## 36.4 Java workshop · ReminderWindow

**Working directory** · [code/chapter-36](../code/chapter-36/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each observation is state/offer-second/observation-second. Times are small, nonnegative, whole UTC seconds on a shared clock. Only pending offers can be due. accepted and withdrawn are terminal for that offer.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | pending/0/299 | WAIT | Before threshold |
| C02 | pending/0/300 | DUE | Exact threshold |
| C03 | pending/0/301 | DUE | After threshold |
| C04 | pending/400/700 | DUE | Shifted origin |
| C05 | withdrawn/1/302 | CLOSED | Withdrawn before decision |
| C06 | accepted/10/310 | CLOSED | Acceptance at threshold |
| C07 | pending/5/4 | CLOCK | Invalid timestamp |
| C08 | accepted/5/4 | CLOCK | Clock check comes first |

**Claude Code review brief**

> Predict the result at exactly 300 seconds for pending and accepted offers. Then move the start time to 400. Show which histories distinguish an elapsed-time comparison from a wall-clock comparison.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-36/starter/ReminderWindow.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected DUE, saw WAIT
PASS C03
FAIL C04 expected DUE, saw WAIT
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

The starter waits until the age exceeds 300. It fails at zero-based and shifted boundaries, yet succeeds one second later. Change the comparison without moving it ahead of the clock or state checks. An accepted offer with an age of 300 must stay closed.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/ReminderWindow.java`. Keep the [case table](../code/chapter-36/specifications/cases.md) and [test reader](../code/chapter-36/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class ReminderWindow {
    public static String run(String input) {
        var p = input.split("/");
        long age = Long.parseLong(p[2]) - Long.parseLong(p[1]);
        if (age < 0) return "CLOCK";
        if (!p[0].equals("pending")) return "CLOSED";
        return age >= 300 ? "DUE" : "WAIT";
    }
}
```

## 36.5 Does changing the time origin change the decision?

Move the offer and observation forward by the same offset. The elapsed time stays fixed. A test that always starts at zero cannot distinguish elapsed time from an absolute timestamp.

Run the [generated checks](../code/chapter-36/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for pending/0/300
Expected DUE, saw WAIT
Checks = 123, failures = 41
```

The reference result is `Checks = 123, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ReminderWindow.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int start = 0; start <= 1200; start += 30) {
            expect("pending/" + start + "/" + (start + 299), "WAIT");
            expect("pending/" + start + "/" + (start + 300), "DUE");
            expect("accepted/" + start + "/" + (start + 300), "CLOSED");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 36.6 An exercise in saying less

Read the following proposed context entry. “Use a cron job every minute, store timestamps in the existing orders table and send the supervisor a push notification.”

Which parts have actually been decided? The pilot needs a trusted creation time and a displayable owner intention. A scheduler, storage location and push channel introduce design commitments the team has not approved. Replace the entry with the chosen time origin, threshold and observed state. Record the deployment questions separately.

**Practice case.** A new offer is created at second 303 after the first offer was withdrawn. At second 600 its age is 297. It must wait. At second 603 it becomes eligible independently. A test using the original case creation time would alert too early.

**Review case.** A developer suggests using the local computer clock inside the Java method. Passing explicit timestamps lets the team repeat every boundary and compare both valid orderings without sleeping. A production adapter can supply observed time while the decision remains deterministic.

The discussion has produced enough information to plan two small changes. Their files are different. Their verification paths will show why the second one still depends on the first.

[← Chapter 35](chapter-35.md) · [Contents](contents.md) · [Chapter 37 →](chapter-37.md)
