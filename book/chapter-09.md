# Chapter 9 · Event Contracts and Schema Evolution

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part II · Specification Engineering and Design

[← Chapter 8](chapter-08.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-09/README.md) · [Chapter 10 →](chapter-10.md)

## 9.1 The closure that arrived first

A dashboard shows an open escalation. The warehouse closed it twenty minutes ago. A support engineer refreshes the page. The same row comes back.

The engineer follows two messages. The first to arrive says that the escalation closed. The second says it opened. A consumer that simply assigns the most recently received value will reopen the case. A consumer that always keeps the highest sequence can display the right final state and still miss a required side effect from the earlier event.

Before choosing an algorithm, ask what the subscriber owes its users. A current-state display and a complete activity history have different obligations. North wants an auditable, contiguous projection for this exercise.

![Only an understood successor advances the projection.](images/chapter-09/decision.png)

*Figure 9.1 · Only an understood successor advances the projection.* [Mermaid source](images/chapter-09/decision.mmd)

## 9.2 Define the stream and its promises

One stream describes one tenant's one hold episode. Its producer allocates a contiguous positive sequence starting at one. Each record declares the state observed after a business change. The exercise omits unrelated events. If an upstream feed filters a global log, a skipped number may be perfectly normal. Do not install this algorithm until the producer guarantees contiguity at the consumer's scope.

| Field | Question it answers | Mistake if omitted |
| :--- | :--- | :--- |
| Stream identity | Which history does this belong to? | Independent orders interfere. |
| Event ID | Have we applied this occurrence before? | Retries repeat effects. |
| Sequence | What must precede this event? | Delivery order determines business history. |
| State | What fact does the producer assert? | The consumer guesses from a generic change notice. |
| Optional metadata | What else may help observers? | Incidental additions become breaking changes. |

The token `b/2/CLOSE` supplies three of those values. The test supplies stream identity through isolation. A production envelope should carry that identity explicitly and define its trust boundary.

### A missing predecessor is a decision

When event 2 arrives first, a consumer might buffer it, ask for replay, or rebuild from an authoritative snapshot. We choose to report GAP and leave its application to a caller that can arrange redelivery. C04 supplies the missing predecessor and then resubmits event 2. Without the last step the projection remains incomplete.

Define recovery ownership before deploying such a consumer. Who can request replay? How long is history retained? What if reconstruction takes longer than the support desk can tolerate? Give the dashboard a visible last-contiguous position and a way to indicate that later records are waiting. An accurate old value shown without its age can mislead a supervisor.

## 9.3 Separate structural and semantic compatibility

A producer adds a color tag to help the dashboard. The reader can ignore it while determining the state. Now the producer adds PAUSE. Treating PAUSE as OPEN may invite someone to act during a hold. Ignoring it while advancing the cursor could make replay impossible without a manual reset.

North therefore distinguishes an optional trailing field from a new state. The former is accepted on a new event. The latter stops advancement. The duplicate policy in this lab compares exact tokens, including metadata. If the producer republishes the same ID with a different tag, that is a conflict even though the display might look the same. A production team must settle which representation of an event is immutable.

### Run a rollout on paper

Place an old reader beside a candidate reader. Feed both a prefix ending at sequence 8. Add PAUSE at 9 and CLOSE at 10. Verify the old reader reports an unknown state at 9 and a gap at 10. Verify that the upgraded reader can replay from 9 without duplicating previous effects. A schema registry alone cannot tell you whether the old reader knows what to do with a paused parcel.

### Migration rehearsal · Read yesterday's history with tomorrow's code

An engineer adds the state PAUSE. The product owner explains that a paused episode can later reopen. A dashboard team proposes displaying it as CLOSED until every client upgrades. That makes the interface look stable while changing which items disappear from the duty list.

Write down the four combinations of producer and consumer before agreeing to a rollout.

| Producer | Consumer | Evidence to collect |
| :--- | :--- | :--- |
| Original | Original | Save the projected state and cursor as a baseline. |
| Original | Revised | Replay the saved stream and compare every state and cursor. |
| Revised | Original | Observe how the old reader handles PAUSE and the following event. |
| Revised | Revised | Verify pause, resume and close with stakeholder-approved examples. |

C06 exercises the dangerous third row. An old reader that stops at PAUSE can recover after an upgrade if the missing input is retained. A reader that silently acknowledges and discards PAUSE may have no way to reconstruct the intervening state. A reader that interprets it as CLOSED can trigger irreversible follow-up work before anyone notices.

A workable release sequence begins with an updated reader that recognizes both generations. Exercise it on old histories first. Make sure every consumer that can trigger a business action has a defined response. Only then enable new production events. If you have to roll back the writer, remember that yesterday's new events are still in the log. Reverting a binary does not rewrite history. Include a rebuild from the oldest retained event in the rollback rehearsal.

## 9.4 Lab · Rebuild the missing history

Open `code/chapter-09` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-09/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

One ordered stream per row. Each token is event ID, positive sequence and state separated by slashes, optionally followed by metadata. A second copy must match the exact token. Rejected events are not retained. This is a projection, not a command validator.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | a/1/OPEN | APPLY OPEN@1 | First state |
| C02 | a/1/OPEN a/1/OPEN | APPLY,DUP OPEN@1 | Identical redelivery |
| C03 | a/1/OPEN a/1/CLOSE | APPLY,CONFLICT OPEN@1 | Reused identity |
| C04 | b/2/CLOSE a/1/OPEN b/2/CLOSE | GAP,APPLY,APPLY CLOSE@2 | Replay after gap recovery |
| C05 | a/1/OPEN c/3/CLOSE | APPLY,GAP OPEN@1 | Keep last contiguous projection |
| C06 | a/1/OPEN b/2/PAUSE c/3/CLOSE | APPLY,UNKNOWN,GAP OPEN@1 | Unknown event must not advance cursor |
| C07 | a/1/OPEN/blue b/2/CLOSE | APPLY,APPLY CLOSE@2 | Ignore optional metadata for projection |
| C08 | a/1/OPEN b/2/CLOSE z/1/OPEN | APPLY,APPLY,OLD CLOSE@2 | Late distinct identity |

### Review with Claude Code

> Read C02, C03, C04 and C06. Explain why remembering an event ID before successful application would break recovery. Give a sequence where a correct final label hides missed work.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-09/starter/Projection.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected GAP,APPLY,APPLY CLOSE@2, saw APPLY,OLD,DUP CLOSE@2
FAIL C05 expected APPLY,GAP OPEN@1, saw APPLY,APPLY CLOSE@3
FAIL C06 expected APPLY,UNKNOWN,GAP OPEN@1, saw APPLY,UNKNOWN,APPLY CLOSE@3
PASS C07
PASS C08
Cases = 8, failures = 3
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

C04 is particularly instructive. The starter accepts event 2, discards the late event 1 and recognizes the second appearance of 2. The final label looks respectable. The history shows that the first transition was missed. Restore the requirement that the next accepted sequence equal the current position plus one, after the old-event check and before the state mapping.

### Verify the change

Edit only `work/Projection.java` for the repair. Leave the approved cases and [runner](../code/chapter-09/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-09/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class Projection {
    public static String run(String input) {
        int version = 0;
        String state = "EMPTY";
        var seen = new HashMap<String,String>();
        var log = new ArrayList<String>();
        for (String event : input.split(" ")) {
            String[] fields = event.split("/");
            String id = fields[0];
            int sequence = Integer.parseInt(fields[1]);
            String type = fields[2];
            String result;
            if (seen.containsKey(id)) {
                result = seen.get(id).equals(event) ? "DUP" : "CONFLICT";
            } else if (sequence <= version) result = "OLD";
            else if (sequence != version + 1) result = "GAP";
            else if (!Set.of("OPEN","CLOSE").contains(type)) result = "UNKNOWN";
            else {
                state = type;
                version = sequence;
                seen.put(id, event);
                result = "APPLY";
            }
            log.add(result);
        }
        return String.join(",", log) + " " + state + "@" + version;
    }
}
```

### Additional experiment · What happens to the event that arrived first?

Suppose the closing event arrives before the opening event. A gap response is useful only if the system can eventually process that same event. Writing the identifier to a deduplication table before detecting the gap could make recovery impossible.

We deliberately deliver the last event first, play a complete ordered history and repeat the last event. Its three appearances must produce GAP, APPLY and DUP. The loop includes longer gaps so a special case for sequence 2 cannot pass. The state is a projection of the latest fact. Consecutive OPEN values are acceptable in this particular projection.

For a durable consumer, ask where the early event waits. A retry queue needs a retention period and a way to detect missing predecessors that never arrive. A replay from the source needs a reliable cursor. Either choice deserves an operator exercise with an unavailable predecessor.

Run [the experiment](../code/chapter-09/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for e2/2/CLOSE e1/1/OPEN e2/2/CLOSE e2/2/CLOSE
Expected GAP,APPLY,APPLY,DUP CLOSE@2, saw APPLY,OLD,DUP,DUP CLOSE@2
Checks = 31, failures = 31
```

**Reference observation**

```text
Checks = 31, failures = 0
```

The [PowerShell runner](../code/chapter-09/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Projection.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int end = 2; end <= 32; end++) {
            String last = "e" + end + "/" + end + "/CLOSE";
            var events = new StringJoiner(" ").add(last);
            for (int i = 1; i < end; i++) events.add("e" + i + "/" + i + "/OPEN");
            events.add(last).add(last);
            expect(events.toString(), "GAP" + ",APPLY".repeat(end)
                   + ",DUP CLOSE@" + end);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 9.5 Inspect the failure boundaries

The map holds only successfully applied records. An unknown state does not burn its ID. A gap does not acknowledge delivery. A persistent implementation needs a coordinated write of the applied event, projection and cursor. Otherwise a restart can advance one without the others.

The sequence in this lesson is a state observation. It is not a command to validate whether an employee may reopen a case. If the producer is responsible for enforcing legal transitions, document that dependency. A consumer performing independent business validation would need additional cases.

## 9.6 Exercises and review notes

**1. Reissue a known ID with new metadata.** Try `a/1/OPEN/red a/1/OPEN/blue`. The second event conflicts. Discuss whether your own producer guarantees byte stability or a canonical content representation.

**2. Deliver the same missing event repeatedly.** Two GAP results should leave the cursor unchanged. In an integration, verify bounded retry and an operational alert so one stream cannot starve others.

**3. Remove the original event ID from storage.** A duplicate can then look like OLD rather than DUP. Decide whether the distinction still matters to audit and define the retention window accordingly.

A backlog of unresolved gaps can make a projection useless long before it becomes incorrect. Chapter 10 turns that observation into a measurable service requirement.

[← Chapter 8](chapter-08.md) · [Contents](contents.md) · [Chapter 10 →](chapter-10.md)
