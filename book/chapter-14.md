# Chapter 14 · Durable Execution and Recovery

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part III · Internal Architecture of SDD Frameworks

[← Chapter 13](chapter-13.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-14/README.md) · [Chapter 15 →](chapter-15.md)

## 14.1 A worker comes back with no memory of success

The North build worker stops while publishing a review packet. Its last local entry says that an attempt began. The destination already contains the packet. A replacement worker sees an incomplete job and prepares to submit it again.

The incident looks familiar because we met the same ambiguity in Chapter 8. The client is now a workflow engine. Its recovery policy can affect every repository it serves.

![A new attempt must recover the same logical job.](images/chapter-14/decision.png)

*Figure 14.1 · A new attempt must recover the same logical job.* [Mermaid source](images/chapter-14/decision.mmd)

## 14.2 Decide what survives a crash

Draw a vertical line through the workflow just after the receiver commits. Pick up the diagram on the right of the line. Which facts can the replacement worker still read?

| Fact | Owner | Consequence of losing it |
| :--- | :--- | :--- |
| Intended operation and payload | Workflow store | A restart may invent a different instruction. |
| Stable job identity | Both participants | A retry becomes a new effect. |
| Accepted result | Receiver | An existing job cannot be distinguished from a new one. |
| Local completion record | Workflow store | The worker may attempt the same logical job again. |

The final loss is recoverable only if the other facts are still available. A worker can retry the same job and recover its recorded result. This requires the receiver to retain its deduplication record for at least the supported retry period and to coordinate that record with the effect it controls.

### Write the recovery decision before the happy path

If a publication system cannot identify prior requests, the worker cannot infer acceptance from its own timeout. An operator might reconcile by looking up the destination artifact and comparing its identity and contents. If that observation is unavailable, preserve an unresolved state. The cost of waiting may be preferable to publishing twice.

Reversing a side effect is another operation with its own risks. Deleting a duplicate review packet after people have commented on it can destroy useful records. Design compensation around the business outcome. An explicit superseded marker might be more appropriate than removal.

## 14.3 Keep attempt identity for diagnostics

A durable operation may have several attempts. Give each attempt its own trace identifier while retaining the same business key. If both are called requestId, a developer will eventually use the wrong one at a boundary. The receiver deduplicates the operation. Support investigates individual attempts.

### The second worker wakes up

During an incident, a dispatcher takes a lease on a pending instruction. It sends the request and pauses long enough for the lease to expire. A replacement worker discovers the same pending row and takes a new lease. Then the original worker resumes.

An operator asks why two workers were active when the design specified one lease holder. A lease controls who is currently entitled to act. It cannot recall a request already travelling through the network. The old process may also take time to discover that it has lost its claim.

Walk both workers through three separate decisions.

| Decision | Identity to preserve | Failure to look for |
| :--- | :--- | :--- |
| Choose a worker | Current lease generation | An old worker overwrites a newer worker's progress. |
| Submit the instruction | Stable logical operation | A replacement worker creates another job. |
| Record a response | Operation and applicable state | A late failure erases a confirmed success. |

A conditional update tied to the current lease generation can keep an old worker from taking control of the local record. The receiver still needs a rule for repeated submissions. Using the lease generation as the receiver's operation key would make a replacement look like a new business request.

Ask what should happen if the original worker returns with the only valid receipt. A design that discards every late observation may need a reconciliation path to retrieve it. Keep the receipt as evidence and let the current owner reconcile it against the stable operation. The exercise models the simpler case in which the next attempt can retrieve acknowledgement.

## 14.4 Lab · Recover an acknowledgement

Open `code/chapter-14` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-14/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

SAVE records a single durable intention. LOST and ACK both reach the receiver but only ACK confirms locally. CRASH is a logical boundary retaining all modeled durable facts. Output is state/attempts/accepted effects. No real persistence is involved.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | ACK | EMPTY/0/0 | No obligation |
| C02 | SAVE CRASH | PENDING/0/0 | Intent survives |
| C03 | SAVE LOST | PENDING/1/1 | Receiver ahead |
| C04 | SAVE LOST CRASH ACK | DONE/2/1 | Reconcile after recovery |
| C05 | SAVE ACK CRASH ACK | DONE/1/1 | Completed work suppressed |
| C06 | SAVE LOST LOST ACK | DONE/3/1 | Repeated ambiguity |
| C07 | SAVE SAVE ACK | DONE/1/1 | Same job |
| C08 | SAVE CRASH CRASH ACK | DONE/1/1 | Several restarts |

### Review with Claude Code

> Work through C03, C04 and C06 as two ledgers. Record what the worker knows and what the receiver has done after each event. Which value may increase without increasing deliveries?

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-14/starter/Recovery.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected DONE/2/1, saw DONE/2/2
PASS C05
FAIL C06 expected DONE/3/1, saw DONE/3/3
PASS C07
PASS C08
Cases = 8, failures = 2
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter uses the attempt number as the receiver's key. Replace it with a stable identifier for the single episode modeled here. Verify that attempts still increase. A patch that stops all retries would miss the acknowledgement and leave the job pending.

### Verify the change

Edit only `work/Recovery.java` for the repair. Leave the approved cases and [runner](../code/chapter-14/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-14/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class Recovery {
    public static String run(String input) {
        boolean intent = false, done = false;
        int deliveries = 0, attempts = 0;
        Set<String> accepted = new HashSet<>();
        for (String event : input.split(" ")) {
            if (event.equals("SAVE")) intent = true;
            else if (event.equals("CRASH")) continue;
            else if (event.equals("LOST") || event.equals("ACK")) {
                if (!intent || done) continue;
                attempts++;
                String key = "North/E41/first";
                if (accepted.add(key)) deliveries++;
                if (event.equals("ACK")) done = true;
            } else throw new IllegalArgumentException(event);
        }
        String state = done ? "DONE" : intent ? "PENDING" : "EMPTY";
        return state + "/" + attempts + "/" + deliveries;
    }
}
```

### Additional experiment · Separate the count of attempts from the count of effects

The receiver can complete a request many times from the sender's perspective. A useful recovery test needs two observations. Did the sender eventually record success? How many business effects did the receiver accept?

Here every lost response occurs after receiver acceptance. A crash follows each loss. The first assertion checks the pending state before recovery. The second adds a confirmed reply, another crash and one unnecessary dispatch request. The last request must be ignored after completion.

No amount of repeating this in-memory experiment proves crash durability. To test the deployed version, stop the worker process after the receiving service commits. Restart it with a fresh process and inspect both durable stores. A receiver that remembers keys only in memory could pass an uninterrupted retry test and fail after a restart.

Run [the experiment](../code/chapter-14/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for SAVE LOST CRASH ACK CRASH ACK
Expected DONE/2/1, saw DONE/2/2
Checks = 50, failures = 49
```

**Reference observation**

```text
Checks = 50, failures = 0
```

The [PowerShell runner](../code/chapter-14/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Recovery.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int lost = 1; lost <= 25; lost++) {
            String history = "SAVE " + "LOST CRASH ".repeat(lost);
            expect(history.strip(), "PENDING/" + lost + "/1");
            expect(history + "ACK CRASH ACK", "DONE/" + (lost + 1) + "/1");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 14.5 Read CRASH honestly

CRASH performs no state change in this small simulator. Every variable represents a fact we have assumed durable or a cumulative observation. The exercise verifies the consequences of retaining that state. It cannot verify that a storage provider actually retains it. The accepted set is neither a transactional database nor a mechanism for coordinating a physical printer.

A practical integration fixture starts a disposable worker process, pauses it after a destination commit, terminates it, starts a new process against the same stores and inspects both ledgers. Run a second fixture that fails before destination acceptance. Both should converge if the receiver honors the agreed key.

## 14.6 Exercises and review notes

**1. Introduce a second episode.** The fixed demonstration key would merge two jobs. Include tenant, episode and operation kind in the input before reusing the algorithm.

**2. Expire the receipt between attempts.** Reconcile or escalate when the receiver's retention guarantee is over. Blind retry is no longer justified.

**3. Reuse a key with different contents.** Apply the Chapter 8 conflict rule. Stable identity cannot make inconsistent instructions equivalent.

The next chapter treats extensions as participants in the workflow. Their version, permissions and order become part of what a run must remember.

[← Chapter 13](chapter-13.md) · [Contents](contents.md) · [Chapter 15 →](chapter-15.md)
