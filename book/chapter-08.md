# Chapter 8 · Engineering API and Interface Contracts

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part II · Specification Engineering and Design

[← Chapter 7](chapter-07.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-08/README.md) · [Chapter 9 →](chapter-09.md)

## 8.1 The message that arrived twice

At 17:59:59, North's notification gateway accepts a request addressed to Meera. The response disappears. At 18:00:03 a retry worker looks up the current supervisor. Ravi has taken over. The worker delivers the alert to him.

The next morning, Meera asks why the handover report says Ravi received the first alert. She has a copy on her phone. Ravi has one too. Both timestamps are accurate.

Chapter 7 chose the recipient at the first delivery attempt. What exactly counts as the first attempt when the sender cannot tell whether the gateway accepted it?

Give the two teams a whiteboard. Ask the sender to mark the point where it loses confidence in the outcome. Ask the receiver to mark the point after which it owes the customer work. The interval between those marks is where a retry can do damage.

In this chapter we will make one obligation addressable, distinguish a replay from a competing instruction and test a failure after commitment. Keep the customer question in view. Can a support engineer explain why a second name appeared without guessing what the network did?

![A retry can recover a receipt without creating another job.](images/chapter-08/decision.png)

*Figure 8.1 · A retry can recover a receipt without creating another job.* [Mermaid source](images/chapter-08/decision.mmd)

## 8.2 Choose the resource before the verb

The first proposal is to send a message to a person's inbox. That puts the recipient in the identity of the operation. Sending to Meera and sending to Ravi look like unrelated jobs. Both can succeed even though the business asked for one first escalation.

North instead gives the first delivery instruction a home under the hold episode. Within an authenticated tenant, the resource is `/episodes/E41/first-delivery`. The recipient is a fact about that resource. Changing the recipient on replay is a disagreement about an existing instruction.

The [OpenAPI document](../code/chapter-08/specifications/delivery.yaml) defines a small PUT operation. The client knows the resource address before submitting. North's contract permits creation and faithful replay. Reassignment requires a separately authorized process.

```http
PUT /episodes/E41/first-delivery HTTP/1.1
Host: north.example
Content-Type: application/json
Content-Length: 21

{"recipient":"Meera"}
```

The example assumes a trusted caller context supplied outside this message. The fictional interface returns a receipt number. A receipt means the receiver accepted responsibility for a job. It says nothing about the state of a phone.

| Observation | Response | What the client may conclude |
| :--- | :--- | :--- |
| No previous instruction | 201 with receipt | The receiver created the instruction. |
| Same recipient, existing instruction | 200 with the original receipt | The original acceptance is recoverable. |
| Different recipient, existing instruction | 409 | This attempt cannot silently replace the original. |
| No response | Unknown | Recover the original operation before making a new decision. |

These status choices are the contract for this resource. HTTP's idempotency property concerns the intended effect of repeated identical requests. Responses can differ. See [RFC 9110, sections 9.2.2 and 9.3.4](https://www.rfc-editor.org/rfc/rfc9110.html#section-9.2.2) and the [OpenAPI 3.1 specification](https://spec.openapis.org/oas/v3.1.0.html).

## 8.3 Make the first decision recoverable at both ends

Putting a unique key on the receiver closes only one gap. Suppose Meera's original request never reached it. The retry worker has lost the selected recipient and asks the roster again. The receiver sees Ravi as the first instruction and accepts it. No unique constraint can reconstruct Meera.

Preserve the attempted routing decision before network submission. Bind it to the tenant, episode, alert kind, recipient and a stable representation of the relevant payload. A recovery worker should retrieve that decision. If it cannot, record an ambiguous operation for reconciliation. Whether a missing decision permits reselection is a product decision with consequences for handover.

A second gap lies between a database write and the outgoing command. The receiver must persist the decision and its pending work together or provide an equally strong recovery argument. A receipt row with no recoverable work would satisfy a shallow replay test and leave the parcel unattended.

### A compatibility review

Suppose a new client adds a language preference. Should a retry with a different language create a conflict? If the preference changes the legal text of a message, the team might bind it. If it is a display hint applied only when opening an inbox, the team might ignore it. Record the comparison rule explicitly. This sample rejects additional request fields at the schema boundary. Adding one requires a compatibility discussion with both old and new callers.

A concrete migration experiment sends the original request through version one and repeats it after upgrading the receiver. Keep the caller, resource and body fixed. A new internal representation must still find the prior receipt. Repeat with the body changed. The upgrade must not turn a genuine conflict into an apparent replay.

### Design review · The request that never arrived

Meera's phone gives the team a useful clue in the opening incident. Suppose she had no message to show them. Which of the following histories would the sender be able to distinguish from its timeout alone?

| What happened at the receiver | What the sender observed | Safe next action under this contract |
| :--- | :--- | :--- |
| The request never reached the receiver. | Timeout | Submit the stored instruction again. |
| The receiver stopped before committing. | Timeout | Submit the stored instruction again. |
| The receiver committed and lost the response. | Timeout | Submit the stored instruction again. |
| The receiver committed, then the sender stopped before recording the response. | No saved receipt | Recover the intention and submit it again. |

The recovery action is deliberately boring. We arranged the contract so that a worker has a useful action even when it cannot distinguish those histories. Look closely at the phrase *stored instruction*. Reconstructing an instruction from today's roster would invalidate the argument in every row.

Now give the receiver a seven-day retention limit. The sender can retry for ten days. On day eight, the same address may look unused. The recovery argument no longer holds. A support engineer needs a cutoff beyond which the worker stops automatic attempts and requests reconciliation. Alternatively, retain a smaller durable record of the original binding for as long as replay is permitted. Give the party responsible for cleanup the same test as the party responsible for retries.

Try writing the acceptance condition for that cleanup job. A useful version names the oldest operation still eligible for replay, the clock used to measure it, and the durable evidence that must remain after cleanup. “Delete old receipts nightly” supplies none of those facts.

## 8.4 Lab · Recover the lost receipt

Open `code/chapter-08` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-08/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Space-separated tenant/episode/recipient operations. Append /lost to discard a response after acceptance. The model counts accepted jobs. It assumes one first notification per tenant-wide episode ID and a validated recipient.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | N/E41/Meera | 201#1 jobs=1 | One accepted instruction |
| C02 | N/E41/Meera/lost N/E41/Meera | ?,200#1 jobs=1 | Lost response followed by faithful replay |
| C03 | N/E41/Meera/lost N/E41/Ravi | ?,409 jobs=1 | A shift change cannot rebind the first request |
| C04 | N/E41/Meera N/E41/Meera N/E41/Meera | 201#1,200#1,200#1 jobs=1 | Retries reuse the receipt |
| C05 | N/E41/Meera S/E41/Ravi | 201#1,201#2 jobs=2 | Independent tenant namespaces |
| C06 | N/E41/Meera N/E42/Meera | 201#1,201#2 jobs=2 | A new episode has a new intention |
| C07 | N/E41/Meera N/E41/Ravi N/E41/Meera | 201#1,409,200#1 jobs=1 | Conflict leaves original receipt intact |
| C08 | N/E41/Ravi/lost N/E41/Ravi/lost N/E41/Ravi | ?,?,200#1 jobs=1 | Several lost responses |

### Review with Claude Code

> In Plan mode read specifications/delivery.yaml and specifications/cases.md. Predict C03 from the sender's viewpoint and the receiver's viewpoint. Explain the fact hidden by the question mark. Identify a failure that could occur before the first instruction reaches the server.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-08/starter/DeliveryLedger.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected ?,409 jobs=1, saw ?,200#1 jobs=1
PASS C04
PASS C05
PASS C06
FAIL C07 expected 201#1,409,200#1 jobs=1, saw 201#1,200#1,200#1 jobs=1
PASS C08
Cases = 8, failures = 2
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

C03 exposes a common shortcut. The existing key is enough to locate a receipt but insufficient to show that the request means the same thing. C07 asks the receiver to prove that the conflict left the original receipt intact. In the working copy require equality between the submitted recipient and the recipient saved with the original job. Preserve the tenant in the key.

### Verify the change

Edit only `work/DeliveryLedger.java` for the repair. Leave the approved cases and [runner](../code/chapter-08/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-08/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class DeliveryLedger {
    record Key(String tenant, String request) {}
    record Receipt(String recipient, int number) {}

    public static String run(String input) {
        Map<Key,Receipt> saved = new LinkedHashMap<>();
        var results = new ArrayList<String>();
        for (String event : input.split(" ")) {
            String[] p = event.split("/");
            var key = new Key(p[0], p[1]);
            var prior = saved.get(key);
            String result;
            if (prior == null) {
                var receipt = new Receipt(p[2], saved.size() + 1);
                saved.put(key, receipt);
                result = "201#" + receipt.number();
            } else if (prior.recipient().equals(p[2])) {
                result = "200#" + prior.number();
            } else {
                result = "409";
            }
            results.add(p.length == 4 && p[3].equals("lost") ? "?" : result);
        }
        return String.join(",", results) + " jobs=" + saved.size();
    }
}
```

### Additional experiment · What must survive a client timeout?

Try to break the receipt contract without changing the number of jobs. Start with a lost response. Submit a different recipient for the same episode. Finally send the original request again. A server that silently replaces the recipient will show one job throughout. Only the last response tells you whether the original binding survived.

The experiment varies the first and second recipient independently. It also changes the tenant while holding the episode ID constant. A different tenant gets a fresh job, even when both names match. Within one tenant a changed recipient always conflicts. Returning to the original request should recover receipt 1 in either branch.

When a real implementation fails this test, inspect the key, stored request fields and conflict path separately. A uniqueness constraint may protect the row count while an update on conflict destroys the original intent. Capture the durable binding before and after the conflict. The in-memory ledger exposes only its responses and count.

Run [the experiment](../code/chapter-08/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for N/E41/M/lost N/E41/R N/E41/M
Expected ?,409,200#1 jobs=1, saw ?,200#1,200#1 jobs=1
Checks = 18, failures = 6
```

**Reference observation**

```text
Checks = 18, failures = 0
```

The [PowerShell runner](../code/chapter-08/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = DeliveryLedger.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String original : List.of("M", "R", "A")) {
            for (String next : List.of("M", "R", "A")) {
                String first = "N/E41/" + original;
                String retry = first + "/lost ";
                String reply = original.equals(next) ? "200#1" : "409";
                expect(retry + "N/E41/" + next + " " + first,
                       "?," + reply + ",200#1 jobs=1");
                expect(retry + "S/E41/" + next + " " + first,
                       "?,201#2,200#1 jobs=2");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 8.5 Read the evidence conservatively

The map is created once per history. The teaching job and receipt are a single value. An event ending in `lost` discards the reply only after the mapping is installed. That gives us a deterministic point at which to lose a response. The code has no HTTP listener, authentication, disk, broker or concurrent writers. The test exercises the decision behind the interface.

Move the map inside the event loop in a disposable copy. The final job count may still be one even after an incorrect replay because the earlier map vanished. Inspect the status sequence too. A repeated 201 is evidence that the receiver forgot its prior decision.

## 8.6 Exercises and review notes

**1. A second tenant uses E41.** What mistake does C05 expose? A global episode key collapses separate obligations. The sample receipt counter is global within one history and unsuitable as an externally guessable identifier in a real multi-tenant API.

**2. An old retry arrives after cleanup.** A missing row cannot distinguish a first request from a forgotten one. Specify the supported retry interval, the retention of decisions and the response for a known expired operation. Test both sides of the retention boundary.

**3. Two writers submit different recipients simultaneously.** Require one durable decision, one corresponding job and an explicit conflict for the loser. A sequential map does not supply that evidence. Use two independent transactions and hold them at the decision boundary.

The receiver can now explain what it accepted. Next we will ask how a consumer reconstructs the state when the messages describing that decision arrive in the wrong order.

[← Chapter 7](chapter-07.md) · [Contents](contents.md) · [Chapter 9 →](chapter-09.md)
