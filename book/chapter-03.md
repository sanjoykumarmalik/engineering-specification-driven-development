# Chapter 3 · From Business Intent to Executable Specifications

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part I · Foundations of Specification-Driven Development

[← Chapter 2](chapter-02.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-03/README.md) · [Chapter 4 →](chapter-04.md)

## 3.1 Two tabs, one order

On Tuesday morning, a customer at North opens order 407 on her phone. She notices that the parcel will go to her old flat. She selects her new address and taps **Save**.

A moment later, she remembers that she already ordered the same item last week. Her laptop is open on the original confirmation page. She clicks **Cancel** there.

Which address change, if any, should the warehouse see?

Before answering, consider what each screen knows. The phone has just received confirmation that the order changed. The laptop still shows the old address. Both screens belong to the same customer. Both are entitled to act on the order. They disagree about which order details are current.

This is the case we left open at the end of Chapter 2. The product manager has brought a short request to the team.

> Let customers correct a delivery address before packing. They shouldn't have to cancel a perfectly good order and place it again.

You can probably picture the edit form. Set it aside for a few minutes. The hardest part of this feature happens after the form closes.

The warehouse needs the right destination. Customer service needs to know what the customer was told. Finance still owes her a receipt for the original purchase. A few seconds after the address correction, she may legitimately want to cancel.

In this chapter, we'll agree on what each person should see and put those decisions into a Markdown table. Then we'll give the table to a Java program. You'll change a row, run it again and see exactly which part of the agreement the software violates.

By the end of the lab, you should be able to take a short request like the one above and produce three things a colleague can independently review.

- A business rule with a clear scope and a named decision owner.
- Examples that distinguish plausible interpretations of that rule.
- A repeatable check that reads those examples directly and reports disagreements in the language of the examples.

## 3.2 Find the decision inside the request

A useful question at the start of a feature discussion is, “What does the customer have to do today?”

At North, she calls support. A representative checks the order, changes the destination if the warehouse can still accept it, and asks the warehouse to use the new label. Sometimes the representative has to ask a second question. Has anyone already taken the original label to the packing bench?

That last question makes the team uneasy. The proposed change gives the customer a button. Will the button know what the representative knows?

The team invites a warehouse supervisor to walk through one order. Here is a condensed version of the conversation in our teaching case.

> **Engineer** — If we change the address twice, will someone print two labels?
>
> **Warehouse supervisor** — We need only the latest one. If neither request has reached the printer, replace the first request.
>
> **Engineer** — What if someone has already picked up the first request?
>
> **Warehouse supervisor** — That's a different problem. We need to know whether a label exists and where it went.
>
> **Finance analyst** — When you replace a request, what else is in that list?
>
> **Engineer** — At the moment, the customer's purchase receipt.
>
> **Finance analyst** — Leave that one alone. We still owe it to her if she cancels.

In less than a minute the team has learned two things that were missing from the ticket. A pending label can become obsolete. A purchase receipt remains due. The distinction will matter more to our design than the choice of field names on the edit form.

### Agree on the smallest useful scope

For this first implementation, North's Order Operations team chooses one prepaid order with a single shipment. The customer may choose between previously validated addresses that have the same delivery charge and tax treatment. We call them A, B and C. No example needs a real street address.

The warehouse has yet to claim any pending instruction. In particular, nobody has printed a label. The order is still in the part of the process where the list of pending work can be revised safely.

That last assumption is a boundary on the lesson. An engineer preparing a release must explain how the production system establishes that work remains unclaimed. If the printer can pick up a job between a check and a change, a check on its own is inadequate. We'll return to that gap in Section 3.10.

The customer also has permission to edit this order. Chapter 1 covered tenant visibility. We begin here after the application has identified the correct order and established the caller's authority. That lets us concentrate on one question. How does an accepted address correction affect the next operation?

### Give intent, rules and examples different jobs

| Form | What it contributes | North's example |
| :--- | :--- | :--- |
| Business intent | The problem worth solving | A customer can correct an address without starting a new purchase. |
| Rule | A decision that applies across cases | A genuine address change replaces obsolete pending label work and preserves unrelated work. |
| Example | A specific prediction someone can dispute | After moving from A to B and then C, the receipt and one label for C remain. |
| Execution evidence | What happened with a particular implementation | A08 reports the replies, destination, version and pending work for that sequence. |

There is an important gap between the first and last rows. Sixteen passing examples cannot tell us whether fewer customers have to call support. For that, North might follow address-related contacts per thousand eligible orders and check whether delivery errors increase. A customer who still has to call because the edit form is hard to find will never appear as a failed Java assertion.

## 3.3 Walk through one example slowly

Every example starts with the same order. The order store calls it version 7. Think of the version as a number printed on a copy of the order. If someone changes the order, an old copy still says 7, even though the store now holds version 8.

| Property | Starting value |
| :--- | :--- |
| Tenant and order | North 407 |
| Stage | PLACED |
| Delivery address | A |
| Version | 7 |
| Pending work | Send the purchase receipt |

The starting data is our **fixture**. Each example receives a fresh copy. Within a single example, each operation sees the state left by its predecessor.

### First request · The customer uses her phone

The phone asks to change the destination to B using version 7. The order is still placed and the version matches. North accepts the change, records B, advances to version 8 and adds a request for a label addressed to B. The original receipt remains pending.

The order stays in `PLACED`. This is the first feature in our case study where a successful change leaves the stage alone. A developer who checks just the stage might easily conclude that nothing happened.

### Second request · The customer uses her laptop

The laptop asks to cancel using version 7. North has a choice. It could accept cancellation against whatever details happen to be current. Alternatively, it could ask the customer to refresh and confirm that she still wants to cancel the revised order.

Order Operations chooses the second policy. The laptop receives `STALE`. The stored order stays at B, version 8. The warehouse still needs the new label. Removing it would turn a rejected cancellation into a change that could affect delivery.

### Third request · The customer refreshes

Now the laptop shows the new address. The customer confirms cancellation against version 8. North records `CANCELLED` at version 9. No parcel will ship, so the pending request for label B can go. The receipt stays. The system adds a cancellation confirmation and a refund request.

| Moment | Reply | Version | Address | Pending work |
| :--- | :--- | :--- | :--- | :--- |
| Before the phone edit | — | 7 | A | Receipt |
| After the phone edit | APPLIED | 8 | B | Receipt, label B |
| After the old laptop request | STALE | 8 | B | Receipt, label B |
| After the refreshed request | APPLIED | 9 | B | Receipt, confirmation, refund request |

Why keep B after cancellation? In this model the address field records the last accepted destination. The stage tells the warehouse whether it may ship. Clearing the field would discard a fact that customer service may need to explain the transaction. How long the organization should keep that information is a separate decision.

## 3.4 Choose examples that make the disagreement visible

The full story is easy to remember. For diagnosis, it helps to split it into shorter histories.

Imagine two copies of the order immediately after the phone edit. In one, the laptop submits version 7. In the other, it submits version 8. We hold everything else constant.

![A06 keeps the receipt and label when cancellation is stale. A07 accepts a fresh cancellation and withdraws only the label.](images/chapter-03/boundary.png)

*Figure 3.1 · One number changes the result. Each branch starts from the same accepted address correction.* [Mermaid source](images/chapter-03/boundary.mmd)

A06 and A07 are a useful pair because each exposes a different mistake. An implementation that accepts every cancellation while the stage is `PLACED` will fail A06. An implementation that refuses cancellation whenever a new label is pending will fail A07.

Now consider a more subtle pair. A customer changes A to B and asks for B again. Do we care which version she sends on the second call?

| Example | Second request | North's reply | Effect |
| :--- | :--- | :--- | :--- |
| A09 | Move to B using current version 8 | UNCHANGED | Nothing changes. |
| A10 | Move to B using old version 7 | STALE | Nothing changes. |

The final order is identical. A test that inspects only the order cannot distinguish the cases. A client can. After `UNCHANGED`, it can keep displaying the current order. After `STALE`, it should refresh because the caller acted on an obsolete copy.

This is a decision about precedence. For a visible order in our model, the agreed checks run in this order.

1. A cancelled order returns `ALREADY_CANCELLED`.
2. An order already in packing returns `TOO_LATE`.
3. A placed order with a mismatched version returns `STALE`.
4. A current request for the existing destination returns `UNCHANGED`.
5. A valid change returns `APPLIED` and advances the version once.

A different company might treat a repeated request for B as successful regardless of version. That could be a reasonable policy. A09 and A10 give reviewers a precise place to have that conversation.

### An example needs something worth preserving

In Chapter 2, the order started with an empty list of pending work. A developer could clear that list during cancellation and still pass the successful cancellation example.

For this chapter we deliberately give the order an outstanding receipt. Think of it as the piece of evidence that lets us tell two algorithms apart.

- Remove everything and add the new cancellation work.
- Remove only obsolete labels and add the new cancellation work.

Without the receipt, both produce the same answer for A07. With the receipt, the first loses an obligation. A well-chosen starting condition can expose a defect that dozens of extra inputs would miss.

## 3.5 Give the agreement an executable form

Open [the decision record](../code/chapter-03/specifications/ADDR-03.md) beside [the example table](../code/chapter-03/specifications/examples.md). The record explains who made the decisions and where they apply. The table contains the inputs and the outcomes we will compare.

Here are five rows from that table.

| ID | Requests | Replies | Stage | Address | Version | Pending |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| A01 | MOVE_B@7 | APPLIED | PLACED | B | 8 | RECEIPT LABEL_B |
| A06 | MOVE_B@7 CANCEL@7 | APPLIED STALE | PLACED | B | 8 | RECEIPT LABEL_B |
| A07 | MOVE_B@7 CANCEL@8 | APPLIED APPLIED | CANCELLED | B | 9 | RECEIPT CONFIRM REFUND |
| A09 | MOVE_B@7 MOVE_B@8 | APPLIED UNCHANGED | PLACED | B | 8 | RECEIPT LABEL_B |
| A10 | MOVE_B@7 MOVE_B@7 | APPLIED STALE | PLACED | B | 8 | RECEIPT LABEL_B |

Read `MOVE_B@7` aloud as “Move the order to B using the version 7 I saw.” The number belongs to the request. The Version column at the right describes the final stored order. Keeping those two numbers separate is essential to the laptop example.

Each row contains a short conversation. Read requests and replies in pairs from left to right. The last four columns describe the final snapshot. `CONFIRM` means request a cancellation confirmation. `REFUND` means request a refund. Neither entry tells us whether anyone has acted on it.

The list preserves the order in which obligations were recorded. A duplicate entry is observable. We compare an ordered list here because North has chosen a stable record for review. If only the number of occurrences of each job mattered, a comparison of counts would be a better fit. Converting the list to a set would conceal duplicate refunds.

### What makes this table executable?

The same file that a colleague reviews in a repository is the file the runner reads. It supplies both the actions and the expected outcomes. No one has to retype row A07 as a Java assertion.

There is still code between the table and the application. We need a reader that understands the notation, a way to apply a request, and a comparison that tells us whether reality matched the prediction. These are small enough to inspect in [ExampleRunner.java](../code/chapter-03/tests/ExampleRunner.java).

![The runner validates all rows, applies each sequence to a fresh order and compares actual outcomes against the expectations supplied by the table.](images/chapter-03/runner.png)

*Figure 3.2 · The expected result takes a separate path from the implementation.* [Mermaid source](images/chapter-03/runner.mmd)

Follow the two paths in Figure 3.2. The expected address comes straight from the table. The actual address comes from applying the requests to an order. A comparison would give us very little information if both paths called the same method to calculate where the parcel should go.

An executable specification can faithfully enforce a mistaken policy. The people who understand the obligation to send the receipt still have to review A07. Automation gives their decision a way to survive the next code change.

### A small format with a deliberate limit

The runner accepts a single seven-column table in UTF-8 without a byte order mark. Keep the supplied header and alignment row exactly as written. One row occupies one line, with outer pipes, unique identifiers such as `A17` and one reply per request. Spaces separate tokens. Additional prose, blank rows, escaped pipes and multiline cells are outside this format. Put explanations in the companion decision record.

This restriction keeps the reader small enough to study. It also means a Markdown formatter that pads the header can break the exercise. If a team needs free-form text, localization, embedded punctuation or richer fixtures, consider a maintained parser or an established specification tool before expanding this classroom reader.

## 3.6 Lab · Run the business examples

Allow 35 to 45 minutes. Extract the repository and open `code/chapter-03` as the workspace in VS Code. Use a PowerShell terminal in that folder and JDK 21. The Claude Code prompts are review and editing exercises. You can perform the same steps manually if you want to study the runner first.

### Step 1 · Review the rules without looking at the solution

In Claude Code, use Plan mode and supply the following instruction.

> Read only specifications/ADDR-03.md and specifications/examples.md. Tell the story of A06 and A07 in ordinary customer-service language. Identify the one input that changes the outcome. Explain why the receipt survives both cases. Name a warehouse situation for which the examples provide no answer. Leave all files unchanged.

Look for a response that mentions the version supplied by the caller, the distinction between a receipt and a label, and the point at which the warehouse might already have claimed the job. If an answer says the shipment was refunded, ask which observation in the table could establish settlement.

### Step 2 · Run the starter

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Both version commands should report 21. The starter reports four failures among sixteen examples and returns exit code 1. You can compare your run with the [saved output](../code/chapter-03/expected-output/starter.txt).

Read A07 carefully. The two replies agree. The order is cancelled at B, version 9. The only discrepancy is in the last field.

| A07 | Pending work |
| :--- | :--- |
| Expected | RECEIPT CONFIRM REFUND |
| Observed | CONFIRM REFUND |

Now examine A05, A12 and A14. A05 and A14 include no address correction at all. That is a useful clue. Before opening the source, decide which operation the four failing histories share.

### Step 3 · Ask for a diagnosis, then a narrow edit

Create a working copy once. If `work` already exists, keep your edits and skip the copy.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Ask Claude Code to diagnose the failures first.

> Read work/AddressOrder.java, the two specification files and expected-output/starter.txt. Group the four failures by the obligation that disappeared. Explain how A14 narrows the search even though it contains no move. Identify the smallest change that preserves unrelated jobs. Do not edit yet.

The cancellation branch calls `pending.clear()`. It removes the receipt along with any pending label. A14 reaches that branch with only the receipt, making the loss particularly easy to see.

Switch to an editing mode in which you can review the proposed change.

> Edit only work/AddressOrder.java. During an accepted cancellation, withdraw pending label work and preserve all unrelated entries. Reuse the existing label predicate. Keep the example table, runner, scripts, starter and reference solution untouched. Show the diff.

A patch that clears everything and recreates a receipt would happen to pass this fixture. It would also invent a new receipt if the previous one had already been sent. The review should insist on preserving the entries that actually exist.

### Step 4 · Verify the patch

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Each should report `Examples = 16, failures = 0` and exit code 0. The first run checks your change. The second checks the supplied solution. Compare the working file with the starter and confirm that the agreement and runner did not change.

### Step 5 · Add the customer's complete history

So far, we tested the stale and refreshed cancellations on separate copies. Let's follow the customer who tries both, one after the other. Predict the final version before you run anything.

| ID | Requests | Replies | Stage | Address | Version | Pending |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| A17 | MOVE_B@7 CANCEL@7 CANCEL@8 | APPLIED STALE APPLIED | CANCELLED | B | 9 | RECEIPT CONFIRM REFUND |

The companion script creates `trial.md` beside the lab folders. It copies the approved rows and appends A17. It refuses to overwrite an existing trial. You can also make the copy in VS Code and append the row yourself.

```powershell
.\scripts\experiment.ps1
.\scripts\verify.ps1 -Variant work -Examples .\trial.md
$LASTEXITCODE
```

Expect seventeen passes. Only two of the three requests were applied. The middle attempt consumed no version, so the refreshed request at version 8 succeeded.

You have just extended the behavior covered by the suite without writing a Java test method. That is the payoff for agreeing on a small vocabulary that both the reader and the runner understand.

### Step 6 · Make the agreement disagree

In `trial.md` only, edit A17's expected final version from 9 to 10. Leave its request tokens alone. Save and rerun the same verification command. A17 should fail with expected version 10 and observed version 9. The other sixteen examples should still pass.

Restore 9. Next, change A17's identifier to A07. The reader should reject the duplicate on line 19. This time no business example should run. Restore A17 and verify the file again.

| Runner exit | Interpretation | First place to look |
| :--- | :--- | :--- |
| 0 | Every supplied example matched. | Check the number and identity of examples. |
| 1 | At least one valid example disagreed with the implementation. | Compare expected and actual fields. |
| 2 | The runner could not read or validate the input. | Read the file or line diagnostic. |

These meanings apply after Java has compiled and the runner has started normally. A missing compiler or an unexpected exception needs separate diagnosis. The [lab guide](../code/chapter-03/README.md) includes a manual compilation route.

## 3.7 Read the reference implementation like a reviewer

Here is the complete [order model](../code/chapter-03/completed/AddressOrder.java). It uses one object per example and accepts sequential calls. The earlier chapter's competing writers have been reduced to explicit sequences of requests so that a reader can reason about each history without scheduling threads.

```java
import java.util.ArrayList;
import java.util.List;

/** One authorized order. Calls are sequential and no pending work has been delivered. */
public final class AddressOrder {
    public enum Action { MOVE_A, MOVE_B, MOVE_C, PACK, CANCEL }
    public enum Reply { APPLIED, STALE, TOO_LATE, ALREADY_CANCELLED, UNCHANGED }
    public enum Stage { PLACED, PACKING, CANCELLED }
    public enum Address { A, B, C }
    public enum Job {
        RECEIPT, LABEL_A, LABEL_B, LABEL_C, START_PACKING, CONFIRM, REFUND;

        boolean isLabel() {
            return this == LABEL_A || this == LABEL_B || this == LABEL_C;
        }
    }

    public record State(Stage stage, Address address, int version, List<Job> pending) {
        public State { pending = List.copyOf(pending); }
    }

    private State state = new State(Stage.PLACED, Address.A, 7, List.of(Job.RECEIPT));

    public State inspect() { return state; }

    public Reply apply(Action action, int expectedVersion) {
        if (state.stage() == Stage.CANCELLED) return Reply.ALREADY_CANCELLED;
        if (state.stage() == Stage.PACKING) return Reply.TOO_LATE;
        if (expectedVersion != state.version()) return Reply.STALE;

        var stage = state.stage();
        var address = state.address();
        var pending = new ArrayList<>(state.pending());
        switch (action) {
            case CANCEL -> {
                stage = Stage.CANCELLED;
                pending.removeIf(Job::isLabel);
                pending.add(Job.CONFIRM);
                pending.add(Job.REFUND);
            }
            case PACK -> {
                stage = Stage.PACKING;
                pending.add(Job.START_PACKING);
            }
            case MOVE_A, MOVE_B, MOVE_C -> {
                Address target = switch (action) {
                    case MOVE_A -> Address.A;
                    case MOVE_B -> Address.B;
                    case MOVE_C -> Address.C;
                    default -> throw new IllegalStateException("Expected a move");
                };
                if (target == address) return Reply.UNCHANGED;
                address = target;
                pending.removeIf(Job::isLabel);
                pending.add(switch (target) {
                    case A -> Job.LABEL_A;
                    case B -> Job.LABEL_B;
                    case C -> Job.LABEL_C;
                });
            }
        }
        state = new State(stage, address, Math.incrementExact(state.version()), pending);
        return Reply.APPLIED;
    }
}
```

### What the short rejection paths protect

The first three checks put the precedence rule where a reviewer can see it. Check the stage, then the version. The same-address test appears later, inside the move branch. That placement implements the difference between A09 and A10.

Notice the copy of the pending list. The method edits a local list while it decides what the next state should be. The record takes a defensive copy when the new state is created. A caller holding a snapshot cannot silently append another refund to the store's list.

The method makes one assignment to `state` on the successful path. With sequential calls this makes changes easy to follow. Nothing in this class coordinates competing threads or provides durability after a process stops. In particular, two callers could both read version 7 before either installs version 8. Use this model to explore decisions. Keep the concurrency controls from the preceding chapter in view when designing the actual service.

### Why the label predicate appears twice

Moving twice and cancelling after a move look like different customer journeys. Both make a prior label obsolete. The predicate `Job::isLabel` gives a reviewer one place to inspect the meaning of “label work.”

What happens next depends on the action. A move appends a replacement. Cancellation appends a confirmation and a refund request. Packing keeps the current label request and records the instruction to start packing. The warehouse remains responsible for using the correct label before dispatch.

A15 deserves attention here. The customer moves from A to B and then back to A. One implementation might reason that the customer is back where she started and discard the pending label request. North wants a fresh label for the latest accepted destination. The presence of `LABEL_A` in A15 captures that choice.

### What would change if there were ten thousand addresses?

Our three address constants keep the examples short. A real order would carry a validated reference or an address snapshot suitable for fulfillment. If a customer edits a saved address next week, should yesterday's order change as well? A mutable address-book reference can silently change the meaning of a previously accepted order.

Ask that question before choosing how to persist the destination. A useful follow-up scenario edits the customer's saved address after checkout and then inspects the address used to produce the label. The outcome should be a decision the business understands, even if the storage implementation changes completely.

## 3.8 Who checks the runner?

A colleague reviewing the suite asks, “If the file contains a spelling mistake, can the runner just skip that line and report success?”

You want an answer you can demonstrate. Open `tests/ExampleRunner.java` and follow one row through the following four operations.

| Operation | Responsibility | Failure to guard against |
| :--- | :--- | :--- |
| Read | Validate the header, row shape, IDs and typed values before execution. | An invalid row silently disappears. |
| Arrange | Create a fresh order for each row. | A previous cancellation changes the next example. |
| Apply | Pass only the requested actions and their supplied versions to the order. | The application sees the expected answer. |
| Compare | Check every reply and the final snapshot, including the pending list. | A correct reply hides a damaged order. |

Run the companion checks against the runner itself.

```powershell
.\scripts\check-runner.ps1
```

The script compiles the solution once, builds temporary input files and exercises eight cases. It deliberately submits a wrong expectation, a duplicate ID, an unknown action, a missing reply, a negative version, an empty table with only headers, and a malformed final row. The original approved table is the positive control.

You will see error diagnostics for the invalid files. Each `PASS` means the runner returned the exit code the experiment expected. A successful run ends with `PASS wrong column count`. The script removes its temporary files afterwards.

### A failure this guard cannot catch

Delete a whole valid row from a disposable copy and leave the rest intact. The remaining file is perfectly well formed. The runner can truthfully say that every example it was given passed. It cannot tell you that a reviewer once considered the missing case important.

This is where a review of the change itself earns its keep. Suppose a pull request removes A10 and changes the implementation to return `UNCHANGED` before checking the version. The remaining same-address example may still pass. Ask the author which business decision changed and how a client using an outdated copy should respond.

A large project can compare the IDs in a proposed change against those in the accepted revision and flag removals for review. Counting rows alone is insufficient. Removing A10 and adding a second copy of A09 under another ID keeps the count unchanged.

## 3.9 The danger of checking only the ending

Consider A17 again. Its replies and final snapshot are correct. Does that prove the label for B survived the rejected cancellation?

Suppose a faulty implementation removes label B while returning `STALE`. The subsequent successful cancellation removes any remaining labels. The final snapshot looks right. Every reply in A17 can be right as well.

A06 ends immediately after the rejected cancellation. The missing label is still visible as a discrepancy there. A06 therefore gives us evidence that the longer story cannot supply on its own.

We tried this experiment on a disposable copy of the reference implementation. We changed the stale-version branch to keep only the receipt before returning `STALE`. Of the seventeen examples, A06, A10, A13 and A16 failed. A17 passed. All four failures stopped at a stale request while a label was still needed.

A useful technique is to stop a sequence just after the behavior you care about and assert the state there. The following three histories illustrate the idea.

| History | Where the observation stops | What it can expose |
| :--- | :--- | :--- |
| A01 | After the move | Failure to schedule the new label |
| A06 | After the stale cancellation | Loss of the label on rejection |
| A17 | After the refreshed cancellation | Failure to withdraw the label when cancellation finally succeeds |

These are sometimes called *prefixes* of a longer sequence. They work particularly well for this model because each run starts from the same fixture and each action follows the same deterministic rules. In a live system with external actors, a separate replay may see different events. You may need an observation point inside the original execution.

### Review the examples in both directions

Start with a rule and find an example that would fail if someone broke it. Then start with a surprising example and find the decision that justifies its expected answer.

For example, D3 in ADDR-03 requires a fresh label when the customer returns to the original destination. A15 is the case to inspect. Conversely, a reviewer looking at A15 can find the rationale without reading Java.

A framework can help by asking for a rule identifier, a distinguishing example and an owner whenever a change introduces a new behavior. A simple review extension can flag a reference to an example that has been deleted. Establishing that the surviving example actually discriminates between two policies still calls for engineering judgment.

## 3.10 Where the warehouse changes the design

Return to the question the supervisor asked in the first meeting. Has anyone already picked up the label request?

Imagine this sequence. A worker claims the request for B. The customer changes the destination to C. The order service replaces label B with label C in its own list. The printer, which already has a copy, prints B.

Our entire suite could pass. The pending list used by the model has no way to describe the worker's copy. Adding twenty more addresses would leave the same gap.

Bring a small decision table to the next discussion.

| Label status at the time of correction | Proposed behavior for review | Evidence needed |
| :--- | :--- | :--- |
| Still pending and unclaimed | Replace it with the latest destination. | Only the latest label remains available to claim. |
| Claimed but printing status unknown | Hold the change for reconciliation or reject it according to the agreed policy. | The customer receives no unsupported promise of success. |
| Printed and attached | Route the request to an authorized warehouse process. | A named person or process resolves the physical parcel. |

Only the first row belongs to the accepted lab scope. The other two are proposals. A decision about who can stop a parcel has to involve someone who can actually stop it.

A production integration test should control the moment of the claim. Let the warehouse claim B, pause printing, attempt the correction to C and observe the result in both systems. Reverse the ordering in a companion test. If the warehouse can claim a request while a change is being accepted, the design needs a way to coordinate those operations. A version on the order alone cannot tell us what a separate printer has already done.

That is often the most valuable outcome of writing an executable specification. We discover the exact point at which the model runs out of facts.

## 3.11 Exercises and review notes

### Exercise 1 · Find a missing boundary

A customer changes the destination to B. The warehouse starts packing using the updated version. The customer then tries to change to C using the current version. Add an example to a separate copy of the table. What does this case establish that A04 leaves open?

**Review note.** A04 presents an old version after packing. This exercise isolates the stage check with a current version. Append the following data row beneath the existing header and rows. Use a different ID if A18 is already taken.

| ID | Requests | Replies | Stage | Address | Version | Pending |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| A18 | MOVE_B@7 PACK@8 MOVE_C@9 | APPLIED APPLIED TOO_LATE | PACKING | B | 9 | RECEIPT LABEL_B START_PACKING |

### Exercise 2 · Test the proposed fix to a missing receipt

A developer rewrites the cancellation branch to clear every job and then add a receipt, a confirmation and a refund request. Why do the approved cases struggle to distinguish this patch from the reference implementation?

**Review note.** Every fixture begins with exactly one receipt. The two algorithms can produce identical lists for every permitted history. Introduce a starting fixture in which the receipt has already been delivered, or add an unrelated obligation that must survive. Either change requires extending the input vocabulary and the fixture builder. Record that gap in the review before accepting a claim that all unrelated jobs are protected.

### Exercise 3 · Turn a policy discussion into a small experiment

Customer service suggests that a repeated move to the same destination should return `UNCHANGED` even if the request used an old version. Which row would you change first? Which row would you keep?

**Review note.** Modify the expected second reply in A10 on a trial copy. Keep A09 as the current-version comparison. Keep A16 as well. It protects the rejection of a stale request for a different destination. Run the unchanged solution against the trial file to expose the policy difference. A failing result here demonstrates a proposed change to the agreement. It is not, by itself, evidence of a defect in the accepted version.

### Exercise 4 · Connect a passing suite to the original intent

The examples pass in every build. Calls to customer support have increased. What would you investigate before rewriting the address policy?

**Review note.** Follow the customer journey. Can customers find the edit button? Do they see a clear message after a stale request? Can a customer recover without typing the address again? Are most callers trying to change orders after the cutoff? Separate these groups before deciding whether the problem lies in the policy, the interface or the warehouse process.

## 3.12 Back to the two tabs

The next time the customer opens her laptop, the application has something useful to tell her.

> Your delivery address changed after you opened this page. Review the updated order before cancelling.

After she confirms against the current version, the warehouse loses the obsolete label request. Finance keeps the original receipt obligation and gains a refund request. Each team can point to an example that explains its part of the result.

The most useful review question for this chapter is one you can carry into any project.

**If we implemented the wrong rule, which example would tell us, and what would we have to observe to notice?**

Chapter 4, *Anatomy of a Production-Grade Specification*, takes up the label that has already left the queue. We will examine what a specification needs when the answer depends on another system, a physical process and a person who may have to intervene.

[← Chapter 2](chapter-02.md) · [Contents](contents.md) · [Chapter 4 →](chapter-04.md)
