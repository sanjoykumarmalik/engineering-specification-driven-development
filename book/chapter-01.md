# Chapter 1 · The Evolution of AI-Assisted Software Engineering

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part I · Foundations of Specification-Driven Development

[← Preface](preface.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-01/README.md) · [Chapter 2 →](chapter-02.md)

## 1.1 The order that could still be cancelled

At 10:14 on Monday morning, a customer opens an order, notices an old delivery address and selects **Cancel**. The parcel is still in the warehouse. The carrier will arrive at four.

Would you let the customer cancel?

Before you read on, write down your answer and the one fact that would make you change it.

Here is the ticket the engineering team received.

> Let customers cancel an order any time before it ships.

The developer who picked up the ticket checked the carrier integration. It reported whether the parcel had been dispatched. That looked promising. The developer added a check, wrote a test for a new order and another for a dispatched order, and opened a pull request. Both tests passed.

At the review, someone from the warehouse asked a question.

> Once we start packing, who goes down to the loading area to find the box?

For this warehouse, packing begins when a worker scans the order into a batch. After the scan, the cancellation service has no reliable way to pull one parcel out of the batch. A supervisor can sometimes intervene. That is a separate operation with a separate owner.

At 10:14, the answer depends on whether the scan has been recorded.

This fictional warehouse will be our first customer. Its cancellation rule is a local business decision. A different warehouse, with different equipment, could reasonably choose a later cutoff. Keep that distinction in mind when a coding assistant offers what sounds like an obvious answer.

By the end of this chapter, you will have turned a disputed word into a decision table, reproduced a faulty implementation, and checked a correction against nine examples. You will also be able to explain why all nine can pass while the customer still receives the wrong promise.

## 1.2 What changes when the assistant can complete the ticket?

Consider three ways of working on the same cancellation request. You may use all three in a single afternoon.

### Completing an expression

You are inside a Java method. You have already decided which stage matters. Your editor offers to finish a comparison against `DISPATCHED`. You read the suggestion, accept it and move on.

The cost of reviewing the suggestion is small. Its most important assumption is in plain sight. You can point to the word `DISPATCHED` and ask whether it belongs there.

### Generating a method and its tests

Now ask an assistant to implement the ticket and cover it with tests. It may use the same cutoff in both places. A test called `canCancelWhilePacking` looks reassuringly specific. Yet who decided that packing was eligible?

Two files now agree. Their agreement has a common origin. If both came from an ambiguous ticket, neither supplies independent evidence about the warehouse's policy.

There is a useful review habit here. When a test name makes a business claim, ask the author to show where the team agreed to that claim. The answer might be a row in a decision table, an approved example, or a comment from the person responsible for the operation. A second generated test adds little if it repeats the same assumption.

### Delegating a change across a repository

Give a coding agent access to the application and it may find a dispatch event, a cancellation endpoint, an order page and an existing test suite. With permission, it can make a coherent change across those files. The button remains visible during packing, the endpoint accepts the request, and the tests confirm both behaviors.

Where would you leave a review comment now? On the button? On the endpoint? On every test?

One comment on the proposed rule, before the implementation spreads across the repository, would have reached every one of those decisions. This is the practical reason to spend a few minutes on a specification.

| Work delegated | An easy mistake to miss | Useful review question |
| :--- | :--- | :--- |
| Complete a comparison | The wrong stage constant | Which event ends eligibility? |
| Generate a method and tests | The same assumption appears in both | Who supplied the expected result? |
| Change a feature across files | Several components implement the wrong rule consistently | Where is the shared decision recorded? |

The amount of detail you need depends on the cost of disagreement. A spelling correction rarely deserves a decision table. An operation that makes a promise to a customer and changes what a warehouse must do usually does.

## 1.3 Finding the example that settles the question

In this book, **specification-driven development** means recording the behavior a change must deliver, using that agreement to guide implementation, and checking the result against it. When the agreement changes, the specification changes with it.

Start small. Imagine asking Order Operations whether customers should be able to cancel a newly placed order. Everyone says yes. Ask about an order already dispatched. Everyone says no. Both answers are useful, but neither helps us choose between the two interpretations of “ships.”

Now put one parcel on the table. It has entered packing. The carrier has yet to collect it.

| State of the parcel | Cutoff at dispatch | Cutoff at start of packing |
| :--- | :--- | :--- |
| Placed, awaiting packing | Allow | Allow |
| Packing, awaiting dispatch | Allow | Decline |
| Dispatched | Decline | Decline |

The middle row is the one to take to the warehouse. It is a **distinguishing example**. The candidate rules predict different answers for exactly the same input.

A productive conversation might go like this.

> **Engineer** — The scan has been recorded, but the box is still open. Can the customer cancel online?
>
> **Operations lead** — No. They can call us. We may be able to help.
>
> **Engineer** — A label has been printed, but nobody has scanned the order into packing. What then?
>
> **Operations lead** — They can still cancel. We print labels in advance.

The second question earns its place. Without it, an engineer might replace one convenient signal, dispatch, with another convenient signal, label creation. We now know which recorded event carries business meaning.

Write down the decision while everyone still remembers why it was made.

> **CAN-01** — A customer with cancellation permission may attempt self-service cancellation while the order is in `PLACED`. Once the order store records `PACKING`, the self-service window has closed. Printing a label does not change eligibility.

A good decision record preserves the reason, too. If the warehouse later gains a reliable parcel retrieval system, the team will know which constraint to revisit.

## 1.4 Giving the rule a boundary

Our order platform serves multiple retailers. We call each retailer a *tenant*. North and South share the application. A North employee who supplies a South order number should learn as little from the decision as someone who supplies an unknown number.

The exercise begins after authentication and a permission check. The application supplies the caller's trusted tenant identifier. We assume one shipment per order and four known stages. The policy reads an immutable snapshot, a small value describing the order at one instant.

Here is the complete decision table for that boundary.

| Case | Order relative to caller | Stage | Result |
| :--- | :--- | :--- | :--- |
| C01 | Missing | — | `NOT_FOUND` |
| C02 | Another tenant | Any | `NOT_FOUND` |
| C03 | Same tenant | `PLACED` | `ALLOW` |
| C04 | Same tenant | `PACKING` | `TOO_LATE` |
| C05 | Same tenant | `DISPATCHED` | `TOO_LATE` |
| C06 | Same tenant | `CANCELLED` | `ALREADY_CANCELLED` |

Read C02 and C06 together. Suppose a North employee asks about a cancelled South order. Returning `ALREADY_CANCELLED` would disclose both its existence and its state. That is why visibility comes first.

![Visibility is checked before the order stage. Only a visible placed order is eligible.](images/chapter-01/decision.png)

*Figure 1.1 · The order of the checks is part of the agreement.* [Mermaid source](images/chapter-01/decision.mmd)

Six rows give us nine concrete checks. C02 stands for four cases, one per stage. Each other row contributes one. The completed exercise covers every combination of visibility and stage in this small model, plus the missing order.

A reviewer might ask why we distinguish an already cancelled order from one that has gone too far. Think of a customer whose screen froze after they clicked Cancel. “Too late” would be a troubling answer if the first request had succeeded. The distinct result gives the application a way to explain what happened. It says nothing yet about how refunds are issued.

The [versioned specification](../code/chapter-01/specifications/cancellation.md) records these choices separately from the Java implementation. A warehouse lead can review it without learning Java.

## 1.5 Lab · Ask Claude Code to find the disagreement

Allow about 25 minutes. You need Windows 11, VS Code, PowerShell and a JDK 21 installation with `java` and `javac` on your path. For the assisted steps, install and sign in to Claude Code in VS Code. The Java checks run locally without a model, a build server or a database.

The example deliberately keeps Spring Boot out of the way. If a check fails, there is only one business method to inspect. Later, the same method can sit behind an HTTP endpoint.

### Step 1 · Establish a baseline

Extract the repository. In VS Code, open `code/chapter-01` as the workspace folder. Open a PowerShell terminal there and run the following commands.

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Confirm that both commands report version 21. The starter compiles. Eight checks pass. Look for these two lines among the results.

```text
FAIL C04-packing expected TOO_LATE, got ALLOW
Checks = 9, failures = 1
```

The exit code is `1`. A compiler error or a missing command is a different failure. Fix the environment before continuing. The [lab guide](../code/chapter-01/README.md) includes a manual compilation path.

### Step 2 · Ask for an explanation before an edit

In the Claude Code panel, select Plan mode. Give the assistant a narrow reading task.

> Read specifications/cancellation.md and starter/CancellationPolicy.java. Use only these two files. Compare every case with the implementation. Identify the smallest input that distinguishes the two cutoff rules. Explain which decision should win for a cancelled order owned by another tenant. Do not edit files or run commands.

A useful response mentions a same-tenant order in `PACKING` and explains why a foreign cancelled order returns `NOT_FOUND`. If the answer proposes to check a carrier API, ask which input in the agreed contract requires that call.

Treat this as a review exercise. The precise wording of a model response will vary. The two decisions should survive changes in wording.

### Step 3 · Make one small change

Make a working copy so that you can repeat the initial failure later. Run this once in a clean chapter folder.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Leave Plan mode and choose a mode that prompts you to approve edits. Use this instruction.

> Modify only work/CancellationPolicy.java so that it satisfies CAN-01. Preserve the public API and the visibility check. Keep the method free of side effects. Leave the specification, tests, completed solution and scripts untouched. Show the proposed change and explain which case requires it.

Review the diff. Moving `PACKING` from one branch to the other is sufficient. If you are doing the exercise manually, make that change yourself before looking at the reference solution.

### Step 4 · Verify the working copy

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
```

Expect `Checks = 9, failures = 0` and exit code `0`. Confirm that only the intended file changed. Run the supplied solution separately if you want a baseline for comparison.

```powershell
.\scripts\verify.ps1 -Variant completed
```

A passing run for `completed` tells you nothing about your working copy. This is surprisingly easy to overlook when several versions of an example sit side by side.

### Step 5 · Make the test earn your trust

In `work`, temporarily move `PACKING` back beside `PLACED`. Run the working-copy check again. C04 should fail on its own. Restore the correction and rerun the checks.

This small experiment is a form of *mutation testing*. You introduced a specific fault to see whether the suite would notice. If everything still passed, you would have a reason to inspect the tests, the compilation path and the selected variant before trusting the result.

## 1.6 Reading the reference solution

Here is the entire [reference implementation](../code/chapter-01/completed/CancellationPolicy.java). The file has no external dependencies.

```java
import java.util.Objects;

/** A decision for one order snapshot. No state changes or external calls. */
public final class CancellationPolicy {
    private CancellationPolicy() {}

    public enum Stage { PLACED, PACKING, DISPATCHED, CANCELLED }
    public enum Decision { ALLOW, TOO_LATE, ALREADY_CANCELLED, NOT_FOUND }

    public record Order(String tenant, Stage stage) {
        public Order {
            Objects.requireNonNull(tenant);
            Objects.requireNonNull(stage);
        }
    }

    public static Decision decide(String callerTenant, Order order) {
        Objects.requireNonNull(callerTenant);
        if (order == null || !callerTenant.equals(order.tenant())) {
            return Decision.NOT_FOUND;
        }

        return switch (order.stage()) {
            case PLACED -> Decision.ALLOW;
            case PACKING, DISPATCHED -> Decision.TOO_LATE;
            case CANCELLED -> Decision.ALREADY_CANCELLED;
        };
    }
}
```

Three details deserve a second look.

**The method returns a decision.** A boolean would collapse a missing order, a late request and a previous cancellation into the same value. The next developer would probably have to reconstruct the reason somewhere else.

**The method treats two kinds of absence differently.** An absent order is an ordinary lookup result. A missing caller identity means that the application broke its agreement with the policy. The method rejects that programming error immediately. The surrounding service remains responsible for validating identity and permissions, including rejecting blank tenant identifiers.

**The switch has no default branch.** Suppose the warehouse adds `READY_FOR_COLLECTION`. When the team recompiles this switch expression against the expanded enum, the compiler will ask for the missing case. That is a useful interruption. Someone needs to decide what collection means for cancellation. The compiler can point out the missing answer. Order Operations must supply it.

One more distinction matters in a multi-tenant application. A real storage query should be scoped to the authenticated tenant. The lab supplies a foreign order directly to exercise a defensive check. Identical results in this method alone cannot establish that an entire API isolates its tenants.

## 1.7 The bug that survives nine passing checks

Return to the customer at 10:14. The cancellation service reads a placed order. Our method correctly returns `ALLOW`. Before the service saves anything, the warehouse records the scan.

What should the customer see?

If the service blindly writes `CANCELLED`, the customer may see a confirmation while the warehouse continues packing. Every check in the lab can pass and this failure can still occur. The checks cover one snapshot. The failure involves two writers and the passage of time.

![Packing commits first. The cancellation write fails its condition and the service reads the order again.](images/chapter-01/race.png)

*Figure 1.2 · The warehouse wins this particular race.* [Mermaid source](images/chapter-01/race.mmd)

In the design shown, each successful state change increases a version number. A cancellation write must match the tenant, order identifier, expected version and eligible stage in one atomic operation. The warehouse follows the same discipline. When the warehouse moves version 7 to version 8, the cancellation write for version 7 affects no rows.

Zero affected rows tells us that the conditions failed. It cannot tell us which condition changed. The service must look again within the caller's tenant before it can explain the outcome. In the figure, the fresh read shows `PACKING`. Another possible result is that a different cancellation request succeeded first.

Here is the next specification example I would bring to the team.

> **CAN-02 · Packing wins the race.** Given a placed order at version 7, when packing commits version 8 before cancellation attempts its conditional write, the order must remain in packing. The cancellation attempt must produce no success confirmation and no refund request.

That last sentence changes our testing strategy. To verify CAN-02 we need to observe the stored state and the outgoing work. A pure Java method has access to neither. A later integration test should pause the cancellation path after its read, commit the warehouse update, then resume cancellation. Controlling the order of events makes the failure reproducible. Sleeping for a second and hoping the warehouse finishes first leaves the outcome to the scheduler.

CAN-02 is a proposed integration scenario. The companion project implements CAN-01 only. Keeping their evidence separate lets us say exactly what we have proved.

## 1.8 What belongs in a framework?

Imagine reviewing the next ten changes to this platform. How often would you want the author to answer the warehouse question again?

Only when the operating rule changes. But you would probably ask a more general question on every state-changing feature. *What event closes the window for this action, and what happens if another actor gets there first?*

That recurring question is a candidate for framework customization. Here is how the team could introduce it in stages.

| Team action | Result | Evidence to request |
| :--- | :--- | :--- |
| Use an existing specification workflow | A cancellation specification | Reviewed examples for CAN-01 |
| Customize its change template | A place to identify the cutoff event and competing actor | A second feature specification produced with those fields |
| Extend the review workflow | A check that flags missing race scenarios on state-changing features | A failing example, a passing example and a repeatable verification command |

A template can remind the author to describe a race. A validator can detect an omitted section. A concurrency test can show what the service actually does under a particular ordering of events. Each gives us different evidence.

Try the question on a second feature before adding it to every template. For an address change, the cutoff might be label printing, even though printing was irrelevant to cancellation. This is the distinction that makes a customization reusable. Preserve the question in the framework. Keep each answer with the business capability it governs.

## 1.9 Exercises and review notes

### Exercise 1 · Change the customer's options

The warehouse introduces a recall desk. During packing, customers may now *request* a recall. The desk sometimes declines. A colleague suggests changing C04 to `ALLOW`. What would the customer reasonably expect from that answer?

**Review note.** An accepted recall request promises a review. A successful cancellation promises an outcome. Model the request separately or introduce a distinct decision such as `RECALL_AVAILABLE`. Specify what the customer sees while a request is pending and who can resolve it. Revisit C02 to preserve visibility rules.

### Exercise 2 · Challenge the visibility check

A developer suggests handling `CANCELLED` first to avoid repeating work. Which existing check would catch a disclosure? Predict the actual result before modifying your working copy.

**Review note.** `C02-foreign-CANCELLED` should return `NOT_FOUND`. If the implementation returns `ALREADY_CANCELLED` before checking the tenant, this check fails. A missing-order test alone would miss the disclosure.

### Exercise 3 · Reverse the race

Write a matching scenario for Figure 1.2 in which cancellation commits first. Include one observable effect outside the order store.

**Review note.** With both actors starting from version 7, cancellation records version 8 as `CANCELLED`. A conditional packing update for version 7 must fail. The warehouse must receive no instruction to pack that order as a consequence of the failed update. The team still needs to explain how workers learn that a previously printed label is obsolete.

## 1.10 Back at the review

The shortest useful comment on the original pull request might have been this one.

> Please add an example for a parcel that is already being packed but has yet to leave the warehouse. What should the customer see?

That question would have exposed the disagreement before anyone discussed Java, agents or workflow engines. It also gives us a practical measure of specification quality. Can two people who disagree about the feature point to one example, predict different outcomes and find out who can settle it?

In Chapter 2, we will follow that example through a change request and examine how a team keeps a specification useful after the first release.

### Further reading

- [Claude Code in VS Code](https://code.claude.com/docs/en/vs-code) covers installation and the editor workflow.
- [Claude Code permission modes](https://code.claude.com/docs/en/permission-modes) explains planning and edit permissions.
- [Java Language Specification, Java SE 21, section 15.28 — Switch Expressions](https://docs.oracle.com/javase/specs/jls/se21/html/jls-15.html#jls-15.28) gives the language rules behind the exhaustive switch.

[← Preface](preface.md) · [Contents](contents.md) · [Chapter 2 →](chapter-02.md)
