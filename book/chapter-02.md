# Chapter 2 · Understanding Specification-Driven Development

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part I · Foundations of Specification-Driven Development

[← Chapter 1](chapter-01.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-02/README.md) · [Chapter 3 →](chapter-03.md)

## 2.1 Everyone brought evidence

Imagine sitting in on the morning review at North, the retailer we met in Chapter 1. A support engineer has put three records on the screen. Each refers to order 407.

| Who brought the record | What the record says |
| :--- | :--- |
| Warehouse supervisor | The order is in packing. |
| Application engineer | The cancellation request returned TOO_LATE. |
| Finance analyst | A refund has been requested. |

The first two people are ready to close the ticket. The third would like to know who is going to call the customer.

Take a moment to choose the first test you would write. What would you inspect after the cancellation request returns?

If your test checks the response, it passes. If it reads the order from storage, it passes again. The first observation that could explain the finance analyst's concern is the **work the application left behind**. Somewhere, a request to refund the order may be waiting for another system to pick it up.

In Chapter 1 we established when a customer may attempt cancellation. We also anticipated a race between the customer and the warehouse. We left a sentence in the proposed acceptance example that turns out to carry most of the weight in this incident.

> The cancellation attempt must produce no success confirmation and no refund request.

This chapter follows that sentence from a proposed rule to a reproducible test. Along the way, we will decide which parts of the existing specification still hold, who should settle a disputed outcome, and how much evidence a reviewer needs before accepting a change.

By the end, you should be able to take a change request on an existing system and answer three questions with specific examples.

1. Which behavior have we agreed to preserve?
2. What observation would prove that our proposed implementation is wrong?
3. What can we honestly claim after our checks pass?

## 2.2 What makes development specification-driven?

Suppose the engineer opens a pull request that moves a line of Java and adds a paragraph explaining the fix. The paragraph is accurate and the change works. Was the work specification-driven?

You would need to know how the team chose the new behavior. A paragraph written after the change can explain the implementation very well. It can also give a mistaken decision an air of permanence.

In **specification-driven development (SDD)**, a team uses an explicit agreement about observable behavior to choose between implementations, judge a change, and resolve later disagreements. The agreement can be challenged. When a challenge succeeds, the team updates the agreement and its examples so that the next person can tell what changed.

Here is a practical test. Imagine that two developers independently fix order 407.

- **Meera** deletes every pending instruction whenever a cancellation fails. The unwanted refund disappears.
- **Ravi** prevents the failed cancellation from adding any instructions. The warehouse's existing instruction remains.

Both fixes satisfy the sentence quoted at the beginning of this chapter. Only one preserves the work that the warehouse legitimately started.

A specification earns its place when it helps a reviewer choose between these patches. We need a stronger rule.

> A rejected attempt leaves the order and all previously pending work exactly as it found them.

That sentence rules out Meera's patch. It also gives us a way to design a test. Put something valuable in the pending list before the rejected attempt. Then compare the entire list afterwards. Starting with an empty list would let both patches pass.

This is what it means for a specification to drive the work. A decision changes the example we choose, the code we accept and the evidence we ask to see.

### How much do we have to write before coding?

Enough to identify a meaningful disagreement and decide how to resolve it. In an unfamiliar system, you may need to write a small diagnostic program before anyone knows where to look. You might discover that the refund request is created by a separate subscriber. That discovery changes the scope of the investigation.

Exploration is useful. Keep a clear distinction between what you observed in today's system and what the organization wants to guarantee tomorrow. You can reproduce a defect perfectly and still have an open product question.

### Where do tests and examples fit?

A team using test-driven development might start with a failing Java assertion about pending work. A team using behavior-driven development might bring the customer, warehouse and finance perspectives together in a concrete scenario. Both practices fit naturally here.

The specification also carries information that is awkward to infer from a passing test. Why does a warehouse scan take precedence over an earlier customer click? Which team can change that policy? Does a refund request imply a completed refund? Readers will need those answers long after the original pull request has been merged.

## 2.3 Sort the evidence before changing the rule

Our fictional incident has a change request, [CR-17](../code/chapter-02/specifications/CR-17.md). It reports what people saw. The report does not tell us whether Finance received a fresh request, replayed an old one, or acted on a different order with the same number.

Before touching the code, ask what each record identifies. In this case, the team needs the tenant, order number and individual attempt. Where available, the order version and the identifier of the outgoing request help connect observations across systems. A timestamp alone can be misleading. Two clocks can disagree, and a queue can delay delivery.

The lab narrows the investigation deliberately. We will create one prepaid order for North, give two callers the same starting version, and inspect the work each attempt records. If we reproduce the inconsistency, we will have established one mechanism that can cause the incident. A real incident review would still need to connect that mechanism to the actual transaction.

### Keep the questions separate

| Artifact | Question it answers | Example for order 407 |
| :--- | :--- | :--- |
| Change request | What prompted the investigation? | Finance saw a refund request for an order in packing. |
| Specification | Which outcomes are acceptable? | A losing operation preserves the winner's work. |
| Design | How will this implementation uphold the rule? | Replace one immutable snapshot while holding a lock. |
| Verification | What did we observe when we exercised it? | R03 retained exactly one packing instruction. |

These can be four short sections of one pull request. A separate file is useful when the information has a longer life than the ticket. We keep the accepted rule in [CAN-02](../code/chapter-02/specifications/CAN-02.md) because a future developer replacing our in-memory store will still need it.

### Decide whether the agreement has changed

If a previously accepted rule already forbids an outcome, preserve the rule and add a regression example. If two outcomes remain reasonable under the existing text, take the disputed case to the person who owns the decision.

In this case, CAN-01 still answers the eligibility question correctly. Chapter 1 proposed the packing-first outcome. We are now accepting that proposal for the teaching model, adding its reverse, and making the obligation to preserve prior work explicit. We can leave the eligibility method alone.

![A change request leads to a regression test or a decision by the owner, followed by verification against the old and new implementations.](images/chapter-02/change.png)

*Figure 2.1 · Two routes from a change request to a reviewed baseline.* [Mermaid source](images/chapter-02/change.mmd)

A baseline is simply the version of the agreement against which the team is reviewing the change. If a test unexpectedly passes on the old code, pause. Perhaps the defect is elsewhere. Perhaps the test observes the wrong thing. In either case, changing production code at that point would be a guess.

## 2.4 Choosing the winner

At the review, a customer service manager raises a fair objection.

> The customer clicked Cancel before the warehouse scanned the parcel. Why should the warehouse win?

That question exposes a product decision hiding inside the word *before*. Here are three possible policies.

| Policy | Fact that settles the dispute | Consequence for the design |
| :--- | :--- | :--- |
| Earliest user action wins | When each person acted | The team must establish trustworthy ordering across devices and handle late arrivals. |
| First accepted request wins | When a shared intake service accepted each request | Both paths need to honor the intake order even if processing is delayed. |
| First valid transition to commit wins | Which change the authoritative order store recorded first | The store must prevent a competing write from silently replacing the winner. |

Our fictional Order Operations team chooses the third policy. The warehouse begins physical work only after its transition succeeds. A customer sees a cancellation confirmation only after cancellation succeeds. The application may have to explain that availability changed while the customer was looking at the page.

If the real warehouse begins packing while its scanner is offline, stop here. The central store may say the order is still available while someone is taping up the box. A correct implementation of this specification would then make a promise the business cannot keep. The operating procedure belongs in the review.

### The examples that establish the policy

Both callers saw order 407 in `PLACED` at version 7. Each presents that version when attempting a change. A successful change advances the version once.

| Case | First attempt | Second attempt | Final order | All pending work |
| :--- | :--- | :--- | :--- | :--- |
| R03 | Packing succeeds | Cancellation is too late | PACKING, version 8 | Start packing |
| R04 | Cancellation succeeds | Packing sees an already cancelled order | CANCELLED, version 8 | Confirm cancellation and request a refund |
| R05 | Cancellation succeeds | Cancellation is repeated | CANCELLED, version 8 | One confirmation and one refund request |

R03 alone would let the warehouse win every time. R04 rules that out. R05 adds a different question. What if the second attempt comes from the same customer, perhaps because the first response never reached the browser?

The team chooses to report `ALREADY_CANCELLED` on the second attempt. The customer gets a different response, while the effect on the order remains the same. A client that requires an exact replay of the original response would need another agreement about request identity, how long results are retained and what happens when the same identifier accompanies a different request.

### A rejection can carry information

Why does R03 return `TOO_LATE` when version 7 is also stale? Order Operations wants a caller who can see the order to learn that packing has begun. A generic instruction to refresh would offer little help.

The review establishes an order of precedence. Check the tenant and order number first. For a matching order, report an already cancelled or closed stage before checking the version. If the order is still placed but the version differs, return `STALE`. R07 isolates that last condition by presenting version 6 against a placed order at version 7.

An engineer could reasonably prefer version checks first. Changing their order would change what clients observe. That makes precedence part of the specification.

![Both actors start at version 7. Packing commits at version 8. Cancellation preserves the entire resulting snapshot.](images/chapter-02/commit.png)

*Figure 2.2 · R03 preserves the packing instruction as well as the order stage.* [Mermaid source](images/chapter-02/commit.mmd)

## 2.5 Lab · Reproduce the finance analyst's observation

Allow about 35 minutes. Open `code/chapter-02` in VS Code on Windows 11. Use PowerShell, JDK 21 and the Claude Code extension. You can also complete the Java exercise by hand. The chapter folder includes the unchanged Chapter 1 policy, so you can work independently of the previous lab.

### Step 1 · Write down your prediction

Open `specifications/CR-17.md`. Before inspecting Java, sketch the two calls in R03. Write down the response, version, stage and pending list after each call. Compare your prediction with `specifications/CAN-02.md`.

Ask Claude Code to review the agreement in Plan mode.

> Read specifications/CR-17.md and specifications/CAN-02.md only. Give me two plausible implementations that would both return TOO_LATE and preserve PACKING but would produce different pending work. Which observation distinguishes them? Identify one question the specification leaves outside its scope. Do not edit files.

Look for an answer that accounts for the original packing instruction. If the assistant proposes checking that no refund exists, ask whether that check would catch a patch that empties the entire list.

### Step 2 · Run the unchanged starter

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied starter should report ten checks and six failures, with exit code 1. Read R03 first. The runner prints the complete expected and observed snapshots. Here is that comparison with the fields separated for readability.

| Observation | Expected | Observed in the starter |
| :--- | :--- | :--- |
| Results | APPLIED, TOO_LATE | APPLIED, TOO_LATE |
| Stage | PACKING | PACKING |
| Version | 8 | 8 |
| Pending work | START_PACKING | START_PACKING, CONFIRM_CANCELLATION, REQUEST_REFUND |

Look at the last two rows together. The pending work changed while the order version stayed the same. An investigation that inspected only version history could miss the defect.

Read `starter/OrderStore.java`. Find the first assignment to `current` inside `attempt`. The starter has already recorded the outgoing work when it asks whether the change is eligible. Returning early prevents the stage from changing but leaves that assignment in place.

The method is already synchronized. A second lock would leave the same instructions in the same order. In fact, you can reproduce this bug with one thread executing two calls in sequence.

### Step 3 · Repair a working copy

Run the copy command once in a fresh chapter folder. If you already have a `work` folder, keep your edits and skip this command.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Choose an editing mode that lets you review the proposed changes. Give Claude Code this task.

> Edit only work/OrderStore.java. Use specifications/CAN-02.md as the agreement. Preserve the method signatures, the existing lock and the eligibility policy. Check every rejection condition before replacing current. On success, publish the new stage, version and pending work together. Do not modify the runner or read the completed solution. Explain why your patch preserves the packing instruction in R03.

Before approving, look for a tempting shortcut. A patch that removes a refund entry at the end of a failed request can delete work belonging to the first successful cancellation. R05 should make you suspicious of any cleanup that guesses which request created a pending entry.

### Step 4 · Verify the file you edited

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
```

Expect `Checks = 10, failures = 0` and exit code 0. For comparison, run the reference implementation separately.

```powershell
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

R10 submits two tasks to an executor. Either may win. The check requires one winner and demands the matching result, final stage, version and complete pending list. The order of the tasks in the source file gives neither task priority. The detailed R10 failure in a starter run may differ from the saved sample.

R03 and R04 are deliberately less exciting. They force the two possible orders of entry to the synchronized method. They establish both expected histories every time you run the suite. A hundred runs of R10 could happen to exercise the same winner.

**How to read the saved transcript.** R10 prints results in cancellation, packing order, even when packing finished first. If cancellation wins, expect APPLIED and ALREADY_CANCELLED. If packing wins, expect TOO_LATE and APPLIED. Compare the pending instructions with the winning operation. The starter adds work from the losing request in either order. Its six failures are reproducible even when the last snapshot differs from the saved example.

## 2.6 Reading the implementation against the agreement

Here is the complete [reference store](../code/chapter-02/completed/OrderStore.java). It compiles with the [eligibility policy](../code/chapter-02/CancellationPolicy.java) supplied in the lab. Read down to the first assignment inside `attempt`. How much has the method established by the time it reaches that line?

```java
import java.util.List;

import static java.util.Objects.requireNonNull;

/** One pre-paid order. Create a new store for each independent scenario. */
public final class OrderStore {
    public enum Action { CANCEL, PACK }
    public enum Result { APPLIED, NOT_FOUND, TOO_LATE, ALREADY_CANCELLED, STALE }
    public enum Intent { CONFIRM_CANCELLATION, REQUEST_REFUND, START_PACKING }
    public record Key(String tenant, long id) {
        public Key { requireNonNull(tenant); }
    }
    public record Snapshot(Key key, long version, CancellationPolicy.Stage stage,
                           List<Intent> pending) {
        public Snapshot {
            requireNonNull(key);
            requireNonNull(stage);
            pending = List.copyOf(pending);
        }
    }

    private Snapshot current;

    public OrderStore(Key key, long version, CancellationPolicy.Stage stage) {
        current = new Snapshot(key, version, stage, List.of());
    }

    // For the lab observer only. Real reads must be tenant scoped.
    public synchronized Snapshot inspect() {
        return current;
    }

    public synchronized Result attempt(Key key, long expectedVersion, Action action) {
        requireNonNull(action);
        if (!current.key().equals(key)) return Result.NOT_FOUND;

        var order = new CancellationPolicy.Order(key.tenant(), current.stage());
        var eligibility = CancellationPolicy.decide(key.tenant(), order);
        if (eligibility == CancellationPolicy.Decision.ALREADY_CANCELLED) {
            return Result.ALREADY_CANCELLED;
        }
        if (eligibility != CancellationPolicy.Decision.ALLOW) return Result.TOO_LATE;
        if (current.version() != expectedVersion) return Result.STALE;

        var nextStage = action == Action.CANCEL
                ? CancellationPolicy.Stage.CANCELLED : CancellationPolicy.Stage.PACKING;
        var intents = action == Action.CANCEL
                ? List.of(Intent.CONFIRM_CANCELLATION, Intent.REQUEST_REFUND)
                : List.of(Intent.START_PACKING);

        current = new Snapshot(key, Math.incrementExact(current.version()), nextStage, intents);
        return Result.APPLIED;
    }
}
```

### One assignment carries the decision

Every ordinary rejection returns before the assignment. A successful attempt builds a new value containing the stage, the incremented version and the pending work. Java evaluates the right-hand side before assigning the result. Even if the version cannot be incremented because it has reached the maximum value of a `long`, the old snapshot remains in place.

Both `attempt` and `inspect` synchronize on the same instance. A caller using those methods cannot observe a partially updated snapshot. The list is copied into an unmodifiable list, and its elements are enum constants. Code holding an earlier snapshot cannot append a refund behind the store's back.

### A deliberate shortcut has an expiry date

The implementation replaces the pending list on success. Why is that safe here when we have spent so much time defending previously queued work?

Look at the starting conditions. A store begins with no pending work. Only a placed order can change. Either successful action takes it out of that stage, and this model has no transition back. Consequently there is at most one successful transition in the lifetime of this instance.

Add an address correction that leaves the order in `PLACED` and queues a label update. Suddenly a successful cancellation could erase legitimate pending work. Before reusing this design, decide whether the label update must run, be superseded, or be withdrawn. Each answer needs its own example.

There is a second shortcut. The warehouse and customer currently share the same eligibility rule. If the business later introduces a payment hold that prevents packing while still allowing cancellation, the two permissions diverge. The shared call to `CancellationPolicy` will need another look.

These assumptions make good review comments. They tell the next engineer exactly which future change would invalidate today's reasoning.

### Try to fool the suite

On your working copy, temporarily remove the line that returns `STALE` on a version mismatch. Predict which checks will fail, then run the verifier. Restore the line afterwards.

R07 should fail by itself. It is the only case in which the caller has the right key, the stage is still eligible and the version is wrong. The packing-first and cancellation-first checks remain green because the stage already prevents the losing operation.

That small experiment explains why a version check deserves a separate example. A collection of realistic races can look impressive while leaving an important condition untested.

## 2.7 Keeping a specification useful after release

A month later, Finance asks whether every customer who receives a confirmation has already been refunded. Someone opens CAN-02 and points to the two pending entries. Would you accept that as evidence?

A refund *request* can be waiting, rejected, retried or settled. Our model ends before any of those outcomes can be observed. The distinction is important enough to preserve in the change record.

A useful handover for CR-17 could fit in a pull request description.

> **Decision.** Order Operations selected the first valid transition committed by the order store. A rejected attempt preserves the previous snapshot, including pending work.
>
> **Evidence.** R03 and R04 exercise both winners. R05 checks that a second cancellation adds no work. R07 rejects an outdated version while the order is still placed.
>
> **Remaining work.** The in-memory store loses its contents on restart. Before deploying the change, verify durable storage, recovery and downstream processing with the actual infrastructure.

Keep that evidence attached to a revision. A test result from last month says little about a later change to the order store. In a repository, the commit that contains the agreed examples, implementation and tests gives a reviewer a way to rerun the same checks.

### When the code and the specification disagree

Suppose a later pull request changes R03 to expect `STALE` because a new database adapter checks the version first. The developer points out that every test passes after the edit.

Ask for two separate answers. Has Order Operations changed what it wants the customer to hear? If so, where is the revised agreement? If the policy stands, how will the adapter preserve it?

A conditional write that updates zero rows can reflect several situations. The tenant might be wrong, packing might have begun, or the visible order might still be placed at a newer version. To distinguish them, the adapter may need another tenant-scoped read. That read describes the state at the time of the read. If the distinction matters, the team must specify how to handle further changes between the failed write and the read.

An AI coding assistant can help locate all the call sites affected by the result change. Give it a specific review question.

> Trace R03 from its specification to the check and the result returned by the store. List every place that assumes TOO_LATE. Separate changes required by a revised business decision from changes that merely accommodate the current implementation. Leave the files untouched.

A productive review ends with a named decision owner and an example that can fail. “The generated tests agree with the generated code” leaves the original question unanswered.

## 2.8 Where the in-memory demonstration ends

A process can stop after updating an order and before handing work to a message broker. A different failure occurs when the broker accepts the message but the publisher stops before recording the acknowledgement. A retry can deliver the same instruction twice.

One design worth evaluating is a **transactional outbox**. The service stores the order change and its outgoing records in the same database transaction. A separate publisher forwards committed records. This can close the gap between saving an order and saving the intention to notify other systems. It still leaves the team responsible for retries, duplicate handling and eventual delivery.

For our prepaid order, the next integration review should ask for concrete observations.

| Experiment | Evidence to collect |
| :--- | :--- |
| Reject cancellation after packing commits | The order remains in packing and no cancellation or refund records were added. |
| Fail the transaction while saving outgoing records | The order update and all new outgoing records roll back together. |
| Restart after commit and before publication | The committed outgoing records remain available for publication. |
| Deliver the same refund instruction twice | The payment integration recognizes the same business operation and produces at most one financial effect. |

The Java lab does not establish any of these database or payment guarantees. Its value is that we now know which behavior an integration test must preserve and which additional failure points the infrastructure introduces.

For a deeper treatment, see the [transactional outbox pattern](https://microservices.io/patterns/data/transactional-outbox.html) and the Java Language Specification on [synchronization](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html#jls-17.1).

## 2.9 A small customization worth carrying forward

If this were the only incident of its kind, I would keep the decision in CAN-02. Imagine, however, that the inventory team reports an unnecessary replenishment order after a rejected reservation. The billing team then reports a reminder sent after an invoice dispute was accepted.

The repeated omission is easy to describe. Reviewers check the reply and the record. They forget the work left for someone else.

Try the following table in the next change proposal that schedules downstream work. The first row is a completed example. Replace it with a case from your own service.

| Attempt | What the caller sees | What remains stored | Work that must survive | Work that must never be added |
| :--- | :--- | :--- | :--- | :--- |
| Cancel after packing | TOO_LATE | PACKING, version 8 | Start packing | Confirm cancellation or request refund |

A team can add these columns to a framework's proposal template. That is a customization. It can later extend the review workflow to detect a missing rejection example on changes that schedule downstream work. Such a check can establish that an example exists. Only a review of its meaning and a test of the implementation can establish whether the example protects the right behavior.

Keep the extra questions for changes that need them. A proposal to correct a spelling error in an order label should not require a justification for five empty cells.

## 2.10 Exercises and review notes

### Exercise 1 · An easy test that misses the defect

A colleague checks that R03 produces no refund. Write a faulty behavior that would pass that check. What is the smallest useful improvement?

**Review note.** A patch could clear every pending instruction. Compare the complete pending list with the list saved immediately after packing. In the teaching model, compare the entire snapshot as well. This catches loss of the packing instruction, an unexpected confirmation and an unintended version change.

### Exercise 2 · A change of policy

North opens a new warehouse that can accept a recall during packing. The original warehouse still cannot. Should the team edit R03 to allow cancellation?

**Review note.** First ask whether a recall request guarantees cancellation. Then identify the warehouse and capability applicable to the order. Preserve R03 for the original site. Add an example for the new site that names the outcome, its owner and the work it may schedule. A pending recall may need a separate transition before anyone can authorize a refund.

### Exercise 3 · Find the limit of the evidence

R05 passes. A developer offers to tell Finance that the customer can never receive two refunds. What would you ask to see next?

**Review note.** R05 shows that a second call to this store adds no instruction. It says nothing about delivery retries. Ask for evidence from the payment boundary, including a case where the first request succeeded but its acknowledgement was lost. Identify the stable operation identifier used on the retry and inspect the resulting financial effects.

### Exercise 4 · Change one assumption

Order Operations introduces a new accepted change that updates the delivery address and advances the version without leaving `PLACED`. The customer then attempts cancellation using the old version. What should happen?

**Review note.** Under the current precedence rule, the result is `STALE`. The revised address and any pending work must survive. Now repeat with the fresh version. The business must decide what to do with a pending label update on a successful cancellation. The present model cannot express that choice. Record the decision before generalizing the store.

## 2.11 Back at the morning review

This time, the engineer brings one extra line to the meeting.

> After the rejected cancellation, the only pending instruction was START_PACKING, exactly as it was before the request.

The finance analyst now has evidence about the part of the system she was worried about. She also knows where that evidence stops. If a refund still appears, the next investigation can follow the instruction through publication and payment processing.

That is a useful measure of a specification. It should help the next person decide what to inspect, which outcome would be wrong, and who can authorize a different one.

Chapter 3, *From Business Intent to Executable Specifications*, will pick up the address-change exercise. We will turn a business request into examples that a reviewer can read and a test runner can execute.

[← Chapter 1](chapter-01.md) · [Contents](contents.md) · [Chapter 3 →](chapter-03.md)
