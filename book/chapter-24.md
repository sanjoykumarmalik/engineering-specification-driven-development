# Chapter 24 · Architecture Decisions with BMAD

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part V · BMAD Method

[← Chapter 23](chapter-23.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-24/README.md) · [Chapter 25 →](chapter-25.md)

## 24.1 Two correct screens

At 09:12 Meera and Ravi both see E41 as unassigned. Meera clicks Claim. Ravi clicks a fraction of a second later. Each screen was correct when it was drawn. Only one person can leave the desk believing the case is theirs.

An architect could draw a queue service, a database and two browser windows. The drawing would still leave the most important question unanswered. At what point does one claim become the decision every other caller has to respect?

This chapter gives the BMAD architect a precise problem. Choose where competing claims are decided, explain what a losing caller learns, and identify evidence the team must collect before deploying the design.

![A competing write can invalidate an earlier observation before the assignment commits.](images/chapter-24/decision.png)

*Figure 24.1 · A competing write can invalidate an earlier observation before the assignment commits.* [Mermaid source](images/chapter-24/decision.mmd)

## 24.2 Write the decision before the component list

Give Winston, the architect invoked with `/bmad-agent-architect` in this snapshot, the reviewed PRD and C02, C03 and C05 from the chapter lab. Use the [architecture workflow](https://docs.bmad-method.org/plan/design-ux-and-architecture/) to compare the options.

> Two authorized leads can read the same unassigned case. Compare a disabled button, a last-writer-wins update and a transactional conditional update. For each, walk both clients through a possible history. Specify the authoritative decision, what a losing caller sees and how to distinguish a lost reply from a failed write. Produce a short decision record and list the remaining integration tests.

A disabled button is helpful for a double click in one window. Ravi has a different window. Last-writer-wins gives the database a single final value while allowing both callers to receive success. That violates the business rule even if the stored record looks tidy. The third option can exclude a second acceptance if every writer obeys the same condition.

Read [ADR-24](../code/chapter-24/specifications/architecture.md). An architecture decision record captures the forces, choice and consequences so a later maintainer can tell what would invalidate the choice.

### The difference between stale and taken

| Step | Observed state | Command | Decision |
| :--- | :--- | :--- | :--- |
| 1 | Open, no owner, revision 1 | Meera claims at 1 | Accept and advance to 2 |
| 2 | Meera owns revision 2 | Ravi claims at 1 | Stale view |
| 3 | Meera owns revision 2 | Ravi refreshes and claims at 2 | Already taken |
| 4 | Case closes at revision 3 | Ravi claims at 2 | Closed |

Step 3 is the one reviewers often miss. A version check can prevent stale writes while happily allowing a fresh takeover. Requiring an empty owner protects the product rule. The revision answers a different question about what the caller saw.

### Translate the decision into a storage contract

Scope the operation to the trusted tenant, site and case. For authorized callers, the write must require an open case, the expected revision and an absent owner in the same atomic operation. A separate read followed by an unconditional update leaves a gap for the competing claim.

A zero-row update alone does not identify the reason. A scoped reread can explain the state now visible. It may have changed again since the rejected write. If the original decision must be replayed precisely, associate a durable result with the operation identity. A connection failure during commit can leave the outcome unknown. Reconcile that operation before treating it as a fresh claim.

The diagram's return path represents a known lost race. Do not feed an ambiguous commit outcome into a blind retry loop. The Java lab evaluates fresh commands in sequence. It has no operation identifier, database, connection or retry mechanism.

### A losing response can tell the truth and still mislead

Suppose Meera claims the case at 09:12:01. Ravi's conditional write fails a moment later. Before the service reads the row again, an operator closes the case. Ravi receives CLOSED.

Did closure cause his failed claim? We cannot establish that from the reread. At the instant his write lost, Meera may have owned an open case. CLOSED is still useful guidance for Ravi now. It would be inaccurate to record it as a proven historical cause of the earlier failure.

Separate two requirements in the architecture review.

| Consumer | Question | Evidence needed |
| :--- | :--- | :--- |
| Supervisor refreshing the desk | What can I do now? | Current authorized state |
| Investigator reconstructing the incident | What decision occurred for my command? | Durable operation outcome recorded at the decision boundary |

If a precise historical reason is a product requirement, choose a transaction design that can observe and preserve it. One possible design serializes the check and mutation for the scoped case in a transaction and records the decision before returning. Evaluate the cost of contention and the behavior of aborted transactions. A transaction that aborts cannot be relied upon to preserve its own record of rejection.

If the product needs only current guidance, a conditional change followed by a scoped reread may be adequate. Use wording such as “The case is now closed.” Keeping that wording modest avoids promising an audit capability that the implementation does not supply.

## 24.3 Lab · Expose a fresh takeover

Open `code/chapter-24` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-24/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

One preauthorized open review episode starts unassigned at version 1. Actor@version is a fresh claim command. The close event is an authoritative resolution. Replies are followed by historical owner and current version. Actors M and R are illustrative.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | M@1 | ACCEPT M@2 | Initial owner |
| C02 | M@1 R@1 | ACCEPT,STALE M@2 | Stale view |
| C03 | M@1 R@2 | ACCEPT,TAKEN M@2 | Current view cannot displace owner |
| C04 | R@1 M@2 | ACCEPT,TAKEN R@2 | Reverse actors |
| C05 | close M@1 | CLOSED,CLOSED -@2 | Closure wins |
| C06 | M@1 close R@3 | ACCEPT,CLOSED,CLOSED M@3 | Historical owner retained |
| C07 | R@0 | STALE -@1 | Old initial revision |
| C08 | M@1 M@2 | ACCEPT,TAKEN M@2 | New command is not a replay |

### Review with Claude Code

> Predict the entire response history for C02 and C03. Which check can be removed without breaking C02? Identify the invariant C03 protects. Keep this review read-only.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-24/starter/ClaimDesk.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected ACCEPT,TAKEN M@2, saw ACCEPT,ACCEPT R@3
FAIL C04 expected ACCEPT,TAKEN R@2, saw ACCEPT,ACCEPT M@3
PASS C05
PASS C06
PASS C07
FAIL C08 expected ACCEPT,TAKEN M@2, saw ACCEPT,ACCEPT M@3
Cases = 8, failures = 3
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

C02 already passes because Ravi used the old revision. In C03 the starter lets him replace Meera as soon as he refreshes. Require the owner to be absent after checking the revision. Preserve the historical owner on closure. C08 intentionally treats the second click as a fresh operation.

### Verify the change

Edit only `work/ClaimDesk.java` for the repair. Leave the approved cases and [runner](../code/chapter-24/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-24/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class ClaimDesk {
    public static String run(String input) {
        String owner = "-";
        int version = 1;
        boolean open = true;
        var replies = new ArrayList<String>();
        for (String event : input.split(" ")) {
            if (event.equals("close")) {
                if (open) { open = false; version++; }
                replies.add("CLOSED");
                continue;
            }
            var p = event.split("@");
            if (!open) replies.add("CLOSED");
            else if (Integer.parseInt(p[1]) != version) replies.add("STALE");
            else if (!owner.equals("-")) replies.add("TAKEN");
            else { owner = p[0]; version++; replies.add("ACCEPT"); }
        }
        return String.join(",", replies) + " " + owner + "@" + version;
    }
}
```

### Additional experiment · Can the loser take over after refreshing?

For each potential winner, let either supervisor make the next claim. Give that caller the original revision, the current revision and a revision that has never existed. Only the middle choice reaches the existing-owner check. All three leave the incumbent unchanged.

The test includes a second claim from the same person. Here each token represents a fresh command. If you instead intend the second click to resume an earlier operation, include the operation identity in the input before specifying a replay response.

Repeat the reasoning for a case whose status has changed to closed. A historical owner may still be present. That fact cannot make a new claim valid. The separate closure examples keep the status precedence visible.

Run [the experiment](../code/chapter-24/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for M@1 M@2
Expected ACCEPT,TAKEN M@2, saw ACCEPT,ACCEPT M@3
Checks = 12, failures = 4
```

**Reference observation**

```text
Checks = 12, failures = 0
```

The [PowerShell runner](../code/chapter-24/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ClaimDesk.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var leads = List.of("M", "R");
        for (String first : leads) for (String next : leads) {
            for (int version = 1; version <= 3; version++) {
                String reply = version == 2 ? "TAKEN" : "STALE";
                expect(first + "@1 " + next + "@" + version,
                       "ACCEPT," + reply + " " + first + "@2");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 24.4 Plan a concurrency test that could disprove the design

Set up a shared case at revision 1. Give two independent clients permission to claim it. Pause them after both have read revision 1, then release them. Capture the two replies, the durable row, the operation records and the outgoing work. Run the test with each actor winning at least once.

A satisfactory result has one committed assignment and one corresponding assignment event in the durable outgoing records. A consumer may observe repeated deliveries, so inspect distinct event identities. Two success replies with one final owner still fail the experiment. Repeat with closure racing the claim. If the claim commits first, later closure may legitimately preserve a historical owner.

**Exercise.** A developer offers to use an in-process lock. Under what condition would that be sufficient?

**Worked answer.** Every competing mutation would have to pass through that same lock instance for the entire relevant lifetime. A second service process, an administrative repair job or a failover writer can break the assumption. Document the writer population before accepting that design.

**Exercise.** Can the pilot roll back by restoring yesterday's data snapshot? That could erase accepted assignments. A safer plan stops new claims, preserves committed obligations and reconciles them before routing users to the previous interface.

The claim decision gives Meera a case. At shift change she needs a different operation. An unassigned-only claim cannot express a transfer from one responsible person to another.

[← Chapter 23](chapter-23.md) · [Contents](contents.md) · [Chapter 25 →](chapter-25.md)
