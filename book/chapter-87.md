# Chapter 87 · Managing Spring Boot Changes with OpenSpec

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVII · Specification-Driven Development with Spring Boot

[← Chapter 86](chapter-86.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-87/README.md) · [Chapter 88 →](chapter-88.md)

## 87.1 The shelf behind the yellow tape

When a pipe bursts above shelf B, the warehouse has a peculiar inventory problem. The catalogue still describes the right item. A count from ten minutes ago is accurate. Four cartons sit exactly where the stock system says they should. Nobody may walk under that pipe to pick a carton until the facilities team has inspected the ceiling.

Maya rings the storefront team. Can they stop taking orders for B until three o’clock? A colleague offers to change the available quantity to zero and put the four units back later. Maya asks what happens if a truck arrives with six more units at half past two. Which number does the colleague plan to put back?

That small question saves the team a reconciliation job. The incident changes whether the warehouse can promise a unit. It says nothing about how many units physically exist. An inventory adjustment would mix those two facts. Even a perfect audit of the adjustments would leave someone trying to reconstruct which entries described real stock movements.

A second suggestion sounds better. Make B inactive. OrderFlow already refuses inactive stock with HTTP 422. But the storefront treats that response as a reason to take a line out of the basket and ask the customer to find another product. Customers should be able to keep B in a basket while the warehouse sorts out a temporary problem. The same refusal at the warehouse door can have quite different consequences on a phone.

The team settles on a small experiment. Add an optional suspension deadline to the decision about a stock line. Keep the existing quantity and catalogue state. Distinguish a suspension in the response. Find out exactly which orders would receive a different decision before asking anyone to change a database.

This chapter uses OpenSpec to put an executable proposal beside an accepted Spring Boot service. At the end you will have a strictly validated change, two versions of a line decision and a counterexample to an attractive implementation. Your running OrderFlow service will still know nothing about suspension. That boundary gives you something valuable in a design review. You can show a colleague what adopting the proposal would mean without asking them to approve a deployment.

## 87.2 Recover the agreement at the service boundary

Open the [completed service](../code/orderflow/completed/pom.xml) and follow a valid placement from OrderController into OrderService. Find the call that locks a stock row, the branch that refuses an inactive item and the exception used for insufficient quantity. Then follow the exceptions back through OrderAdvice. Trace the successful path far enough to identify the order, its lines and the single OrderCreated outbox entry.

Do this before reading the new proposal. You are looking for the obligations a small patch might disturb. The original story about stock is easy to remember as a promise that stock never goes negative. The controller makes several other commitments, including which error the caller sees when more than one line is wrong. A change can preserve the database invariant and still surprise every checkout client.

Write two lines on a card. A has no stock. B does not exist. Put B first in the request, then A. In the supplied service the lines are processed by ascending SKU. A fails first. The result is a shortage for A, even though a catalogue search over the entire request could have found the missing B before checking any quantities. Change the ordering rule and the customer might now be told to remove B instead.

Three details matter here. The order of checks within a line determines the reason that wins for one item. The order of lines determines which item the customer hears about. The transaction determines whether an earlier success survives a later refusal. A review that asks only for the new reason will miss the other two.

| Observation to preserve | Small discriminating input | Evidence to inspect |
| :--- | :--- | :--- |
| Validation precedes allocation | Duplicate A in a submitted basket | HTTP 400 and unchanged stock |
| Catalogue eligibility precedes quantity | Inactive A with zero available | HTTP 422 and SKU A |
| Sorted processing selects the first failure | Unknown B listed before short A | HTTP 409 and SKU A |
| Refusal releases earlier work | Eligible A followed by short B | No durable change attributable to the attempt |
| A successful placement still commits once | One eligible line for an authenticated owner | HTTP 201, one order and one outbox entry |

The companion [accepted specification](../code/chapter-87/accepted.md) deliberately covers the allocation part of that card. It begins after authorization and request validation. It records line evaluation and rollback as distinct requirements. It does not claim that every fact in the table belongs to stock allocation. Keeping scope explicit lets the controller team retain ownership of duplicate input handling and gives the transaction reviewer a recognizable obligation.

Read the file as a reconstruction for this exercise. A production team adopting OpenSpec in an existing repository would have to get that reconstruction reviewed. A passing application test establishes something about the current program. An accepted rule establishes what future versions owe their callers. Sometimes the review uncovers an accidental behavior. Decide whether to preserve or correct it before using it to judge a proposed change.

> **Remember.** A baseline is expensive to change quietly. Give the people who rely on its behavior a chance to say which details matter. In this example the storefront team knows why a particular status matters more than the warehouse engineer does.

## 87.3 Turn “until three” into a rule

The first draft reads, “Reject suspended stock until the suspension expires.” Ravi takes three slips of paper and writes 14:59:59.999999, 15:00:00.000000 and 15:00:00.000001. He hands the middle one to Maya. Can this order proceed? Maya says yes, assuming the item is active and the quantities work. The word until now has a testable meaning.

Use an instant on the UTC timeline. The exercise writes the deadline as 2026-12-23T15:00:00Z. A local workstation can display it in the operator’s preferred zone. Require the proposed administrative interface to resolve a local date and time into an unambiguous instant before accepting a change. A free text field containing “three” makes an excellent shorthand on the warehouse floor and a poor record for another site.

A null deadline means there is no suspension. A nonnull deadline blocks an otherwise active line only while the evaluation instant is strictly earlier. Once that deadline has passed, leaving it in the row gives the same allocation answer as clearing it. The warehouse may still want a history of when instructions were issued, extended or withdrawn. A single nullable column cannot tell that history.

Consider another wrinkle. A customer sends the request at 14:59:57. Another transaction holds the stock lock until 15:00:01. Should OrderFlow reject the customer because the request arrived early? The team chooses the instant after it acquires the relevant line lock. The decision concerns permission to reserve the unit while the service controls that row. The arrival time cannot establish which suspension instruction the service was able to observe.

This choice applies per line. In a basket with A and B, the service might evaluate A just before three and B just after. If A is suspended, processing ends there. If A qualifies and B has the deadline, B may qualify by the time its lock is available. There is no promise that every SKU was evaluated at one common instant. Write that down before someone optimizes the code by passing a single timestamp from the controller.

The product owner also chooses a precedence rule. Reject a missing or inactive item first. For active items, report a live suspension before checking quantity. Otherwise use the ordinary shortage decision. The new conflict uses HTTP 409 and a stable problem extension named `code` whose value is `STOCK_SUSPENDED`. Keep the existing `sku` property. Do not expose an internal incident number or promise a time at which stock will definitely be available.

![Line evaluation selects one refusal, rolls the entire placement back on failure and continues to the next sorted SKU on success.](images/chapter-87/decision.png)

*Figure 87.1 · An earlier successful decrement remains provisional until all lines qualify and the placement commits.* [Mermaid source](images/chapter-87/decision.mmd)

The two conflict reasons deserve separate examples. A shortage can lead a customer to order a smaller number. A suspension would make a smaller request just as futile. A status code alone cannot tell the checkout screen which suggestion to make. Conversely, a client that only understands generic conflicts should still be able to display its ordinary message. Ask the storefront team to test its existing deserializer with the added member.

One final decision belongs outside the comparator. A three o’clock deadline assumes an automatic return to eligibility is acceptable. If a supervisor must inspect the shelf and explicitly reopen it, a deadline alone is the wrong model. In that case three is a review time, and passing it should alert a person. The exercise assumes an operational pause approved to lapse automatically. A physical exclusion that depends on safety clearance requires a separate instruction and an authorized release.

## 87.4 Give the change a home in OpenSpec

OpenSpec lets the team keep the accepted rule available while it discusses a replacement. Use the training version from [Appendix F](appendices/appendix-f.md), Node 24, Git, PowerShell 7.4 or later and JDK 21. Follow the installation block there if you have not already created the local executable. In the same terminal, `$os` should contain the absolute path to the local OpenSpec 2.4.1 command. The following experiment starts in the book root.

```powershell
if (-not $os -or -not (Test-Path -LiteralPath $os)) {
    throw 'Set $os using Appendix F first'
}
$trial = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid())
pwsh -NoProfile -File ./code/chapter-87/rehearse.ps1 -Cli $os -Destination $trial
if ($LASTEXITCODE) { throw 'Inspect the retained rehearsal directory' }
Get-ChildItem "$trial/openspec/changes/suspend-stock" -Force
```

The [rehearsal](../code/chapter-87/rehearse.ps1) creates a new local Git project, initializes the Claude integration, installs the accepted capability and validates it. It then asks OpenSpec to create a change called `suspend-stock`. The script supplies the authored artifacts, validates the change, checks the task count, runs the Java exercise and compares the accepted file with its source. No conversation with Claude Code is needed for that sequence.

Treat the generated project as a desk on which to lay out the evidence. It contains a projection of the OrderFlow contract. It does not contain a second copy of the Spring Boot application. When you want to inspect the real method, use the completed service in the extracted book. This separation makes it harder to mistake an experiment on a decision for a successful migration of the running application.

| File to open | Question it must settle |
| :--- | :--- |
| [proposal.md](../code/chapter-87/proposal.md) | Why should a caller distinguish a pause from a shortage? |
| [design.md](../code/chapter-87/design.md) | Where is time sampled and how does a writer interact with placement? |
| [delta.md](../code/chapter-87/delta.md) | Which accepted line requirement changes and which examples must it preserve? |
| [tasks.md](../code/chapter-87/tasks.md) | Which two classroom observations should a reviewer reproduce? |

Inspect the copied delta in `openspec/changes/suspend-stock/specs/stock-allocation/spec.md`. The file uses a modified requirement named “Evaluate a line.” The matching name and capability let the reviewer identify its target. The replacement contains the entire new obligation, including the old sorting and catalogue commitments. Submitting only the sentence about the suspension would make it easy to lose the rest during consolidation.

The separate rollback requirement remains in `openspec/specs/stock-allocation/spec.md`. We did not restate it as a modified requirement because its obligation remains the same. Its scope has become more interesting. There is now another way for the second line to fail. The new late suspension scenario shows where the new line rule meets the existing rollback obligation. A transaction test belongs in the eventual implementation plan even though the rollback heading is absent from the delta.

The task inventory reports zero of two marked complete. We intentionally leave it that way. A script has produced evidence for the reviewer. Marking a task complete should mean someone has decided that the evidence satisfies the question attached to it. The script also leaves the change active. In this rehearsal there is no authority to replace the accepted OrderFlow contract.

### Read the proposed change as a client

Imagine that a mobile team receives only the proposal. It learns why stock may be paused and how a new refusal might affect checkout. It still needs to know what to deserialize. Give that team a sample of the additional fields as part of a response review. The following is a proposed response body for the case with two units requested and four physically available.

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "This item cannot currently be reserved.",
  "sku": "B",
  "code": "STOCK_SUSPENDED"
}
```

Use the HTTP status and stable extension in client logic. A human description may change when a writer improves the wording or a client switches language. A test that requires the exact English detail would make a copy edit look like an incompatible release. A test that checks only the status would allow a caller to advise reducing the quantity while the shelf remains closed.

Try a useful review trick. Hide the new field and ask the client engineer to explain what the older build will do. Then add the field and ask what the next build can do better. If the old client discards the basket or loops automatically, the server change needs a rollout decision. The syntactic ability to parse an additional property establishes very little about the customer experience.

## 87.5 Build an experiment that can disagree with you

The [Java decision model](../code/chapter-87/Decision.java) keeps a record for each input line. A record carries the SKU, eligibility, availability, requested quantity, deadline and evaluation instant. The fixture represents missing and inactive stock by the same false flag. The service has to distinguish a missing database row during lookup, but this particular decision gives both the same observable answer. Keep the simplification visible so nobody mistakes the model for a persistence adapter.

There are two evaluations for every case. With the proposal disabled the function skips the new check. With it enabled the function checks the deadline after catalogue eligibility and before quantity. Each evaluation is compared with a separate expectation written beside the example. Printing both results helps a reviewer see whether an apparently harmless input has changed.

Run the comparison by itself if you want to work without installing OpenSpec. All commands in this section start in the book root.

```powershell
pwsh -NoProfile -File ./code/chapter-87/compare.ps1
if ($LASTEXITCODE) { throw 'Inspect the first divergent pair' }
```

The output uses `ALLOW` to mean that the modeled lines qualify. `SHORT` is a shorthand used by the exercise for the existing shortage path. Neither is a new wire value. The program has no inventory store, authenticated request or order identifier. An allowed attempt could still fail when an outbox insert encounters a database fault.

| Case | Fact that decides the result | Accepted | Proposed |
| :--- | :--- | :--- | :--- |
| S1 | A has sufficient stock and no deadline | Allow | Allow |
| S2 | A is inactive, empty and suspended | 422 A | 422 A |
| S3 | Unknown B precedes short A in the request | Short A | Short A |
| S4 | A is empty with one microsecond of suspension left | Short A | Suspended A |
| S5 | Enough A is available at the exact deadline | Allow | Allow |
| S6 | A qualifies and B is suspended | Allow | Suspended B |
| S7 | Short A sorts ahead of suspended B | Short A | Short A |
| S8 | A is empty one microsecond after the deadline | Short A | Short A |

Stop at S4. A dashboard grouped by HTTP status would report perfect agreement between the two versions for this case. A report grouped by the reason shown to a customer would reveal a deliberate change. Now look at S6. A dashboard grouped only by the first SKU examined would miss the refusal on B. Choose observables that can distinguish the actual claim you intend to make.

S5 guards the most tempting mistake in the exercise. A developer writes a condition meaning “the evaluation time is no later than the deadline.” It sounds close enough when read quickly. At equality it suspends the line for one extra instant. The [comparison script](../code/chapter-87/compare.ps1) writes a disposable copy with that precise fault, runs it and expects an assertion naming S5. The original file stays untouched.

The negative control has a surprisingly strict success condition. A syntax error in the edited Java file would also make the process exit unsuccessfully. The script looks for the failed assertion associated with S5. If a future refactoring changes the expression and the replacement has no effect, the copy will pass and the script will report that the control failed. Update the fault injection with the refactoring. Never weaken it to accept any nonzero exit.

There is a limitation worth noticing before you trust the eight pairs. The two paths share sorting and eligibility code. If somebody wrote the same mistake into both, a comparison that looked only for differences would miss it. The fixed expected answers for S2 and S3 help. An independent reviewer should also work through an input neither author chose. A concrete exercise near the end of the chapter supplies one.

## 87.6 Carry the rule through a Spring transaction

Return to the completed service. You now know the precise place where the decision belongs in the processing order. Resist the urge to put a repository lookup into a controller validator. It would sample the deadline before OrderService acquires the lock. A writer could change the deadline while the request waits. The resulting controller answer might describe a row version that the placement never used.

For a future implementation, introduce a nullable deadline on stock through a new Flyway migration. Leave the supplied V1 schema intact. Existing rows should have a null value, so the old examples remain meaningful after migration. Map the column to an instant in the persistence model and establish the precision used at the database boundary. The proposal uses PostgreSQL timestamps with time zone and fixtures at microsecond resolution.

Discuss the clock with the database engineer. In PostgreSQL, a transaction timestamp remains fixed at transaction start. A statement timestamp describes the start of a statement. Either can be earlier than the end of a lock wait. The proposed design samples the database clock with a separate query after the locking lookup has completed. A direct call to the database time function in a select list deserves a careful execution study before you infer where it occurs relative to locking.

A separate round trip for each line is a real cost in a basket with fifty lines. If measurements show that cost matters, the team has a decision to make. It could move the evaluation closer to the data or change the policy to use an agreed common instant after acquiring a set of locks. The latter choice might change which rows the service locks before detecting a failure. Rerun the ordering and contention examples and record the changed semantics if you choose it.

A suspension writer must also cooperate. Suppose the administrator looks up stock, edits a detached copy and saves all its fields after another transaction has decremented availability. A careless update can restore a unit already promised to a customer. An implementation needs a write path that preserves unrelated changes and serializes appropriately with placement. Review the actual SQL and transaction boundaries. A method name that contains “lock” tells you little about unrelated writers.

### Rehearse the two lock orders

In the first rehearsal a warehouse action acquires the row for B and sets a deadline far enough in the future to remain live throughout the test. Hold the transaction open. Begin a placement on another connection and verify that it has reached the contested operation. Commit the warehouse action. The placement should see the active suspension, return the proposed conflict and leave the original quantity available.

In the second rehearsal placement locks B first and qualifies the line. The warehouse action requests the same row while placement is open. Let placement commit, then allow the operator change to finish. The completed reservation survives. The new suspension applies to subsequent attempts. If the business wants to recall orders already accepted, that is a different workflow involving customers, payment and warehouse reconciliation.

Use synchronization that can tell these histories apart. A fixed pause provides no proof that the second transaction reached the lock. On a busy build worker it may still be acquiring a connection. Record the transaction steps, enforce bounded waits and collect enough evidence to distinguish a test harness timeout from a service refusal. Keep the pool large enough for both participants and any separate observation connection.

For both histories, inspect durable state through a fresh transaction. A cached entity seen by the placement code can still carry a decremented value after the database rolls back. The API result and the committed rows answer different questions. For S6, record quantities for A and B, orders and their lines, and the outbox. Isolate the fixture from other tests or identify rows attributable to the specific attempt. An unrelated order arriving during the assertion would make a global row count misleading.

## 87.7 Use Claude Code to challenge the proposal

An assistant is useful when the next question has an observable answer. Open a session in a disposable copy of the book with read access to the service and the chapter folder. Start by asking for a map. In the pinned project the skills generated in the separate rehearsal are local to that project, so ordinary prompts in the book copy are sufficient for this review.

```text
Read code/chapter-87/accepted.md, delta.md and Decision.java in that folder.
Trace the allocation path in code/orderflow/completed. Make no edits.
For S2, S4 and S6, name the first decision that determines the result.
For each claim separate what the current service implements from what
only the proposed model does. Identify one durable-state assertion
that the Java decision model cannot make. Cite files and method names.
```

A strong answer recognizes that the service cannot produce the new suspension reason, even when the model predicts it. It should identify the rollback question for S6 and locate the service operation whose transaction must encompass the earlier decrement. If it claims to have observed a durable result, ask for the executed command, fixture and postcondition. Reading code supplies a hypothesis about a run.

For a second pass, open the isolated OpenSpec project in its own session. Ask for a critique of the delta against the accepted capability. The assistant can inspect those two files there. It cannot legitimately infer the contents of a service outside the supplied context. This distinction is worth making in a team that often switches terminals between a specification repository and a product repository.

```text
Read the active suspend-stock change and accepted stock-allocation spec.
Propose two histories where choosing the timestamp in the controller
would disagree with choosing it after the stock lock. State which
history needs a concurrent writer and which needs only a lock delay.
Leave every file and task marker untouched.
```

One candidate history needs only a delay across expiry. The other can involve an administrator setting a new deadline while the placement waits. A team member should check that the suggested histories actually lead to different outcomes. A newly set deadline far in the future might block under both candidate time samples if the systems read the same updated row. Merely saying “there was a concurrent writer” does not establish a distinction.

To make the second history decisive, specify which data each design reads. A controller checks the old null deadline without a lock, then the writer commits a live deadline before placement obtains its lock. If the controller design relies exclusively on its earlier answer it can accept the item. The proposed design reads the new deadline and refuses it. This example compares both sampling location and row visibility. Label those variables separately in the review.

## 87.8 Plan a reversible introduction

A release engineer now has enough information to ask a question the Java decision cannot answer. What happens while old and new service instances share the database? An old instance can read a row containing a new nullable column and continue accepting units without consulting a live deadline. The mere presence of the migration gives operators no reliable protection.

Sequence the rollout around the first moment an operator can rely on the new rule. Install the additive schema after checking compatibility with the actual application and migration tooling. Deploy capable readers with the administrative writer disabled. Verify all placement paths, including batch jobs and older integrations. Establish that every serving path observes the deadline before allowing the first active pause.

A rollback after that moment carries an obligation. First identify every active suspension and determine who depends on it. A fallback service that ignores deadlines might silently reopen a shelf. Keep an enforcement path in place, or stop accepting affected placements until an authorized person has reconciled the restrictions. A database column that remains after a binary rollback is a record of the obligation, not evidence that someone is enforcing it.

Prepare a monitoring question before the rollout. Of the conflicts issued for stock, how many correspond to suspension, how many to ordinary shortage and how many cannot be classified by the reporting path? Preserve an unknown category during migration. A chart with zero suspensions is inconclusive if an older response handler discards the new member. Use bounded dimensions for routine metrics and controlled diagnostic access for individual examples.

Treat reopening as a customer experience too. A customer who returns at three may still face a shortage because somebody else bought the last unit. The message should describe a temporary inability to reserve and avoid guaranteeing future supply. Maya can now explain why keeping a basket is useful even though no unit has been promised.

### Decide what may be archived

The classroom change is still active. To promote a production equivalent, reconcile the proposed requirement with the latest accepted capability, obtain decisions for the administrative writer and clearance policy, and gather implementation evidence. Match the candidate build, migration and service tests to the reviewed revision. The two classroom tasks cover a decision rehearsal only. Create implementation work explicitly before treating its completion as a release signal.

During review another team may add a rule for discontinued inventory under the same heading. Reopen the complete requirement and compare the changed lines and examples. A delta prepared against yesterday’s text might overwrite the new case. Run the discontinued example with and without a deadline. Where the instructions disagree, ask the two owners to choose a result and preserve it in the replacement. [Chapter 50](chapter-50.md) contains a disposable archive rehearsal for this kind of consolidation.

## 87.9 Exercises from the allocation desk

**Exercise 1 · Change the decisive line.** Give C a live suspension, let B qualify and make A inactive. Submit C, B, A. Predict the returned SKU, reason and committed effects. Then make A qualify and move B’s deadline to one microsecond after its evaluation. Keep C unchanged. Make your prediction before adding a ninth example to a private copy of the Java model.

**Worked answer.** The first attempt stops at A with 422. The second stops at B with a suspension conflict. C never decides either answer. Neither attempt may create a durable reservation. The Java exercise can verify the selected reason and SKU. A service test must establish that the earlier decrement of A in the second attempt disappeared with the transaction.

**Exercise 2 · Challenge the clock.** A stock transaction begins at 14:59:58. A locking statement starts one second later. The row becomes available at 15:00:02. The deadline is three o’clock and one unit remains. A colleague claims that moving the time call into SQL settles the matter. Identify three times the database might return and explain which one the proposal requires.

**Worked answer.** Transaction start and statement start both precede three. A fresh clock observation after acquiring the row is at or after 15:00:02 in this example. Only the latter observation permits the unit under the agreed rule. In a database integration test, hold the lock explicitly and verify that the intended query follows its acquisition. A unit test with an injected instant can establish equality behavior independently.

**Exercise 3 · Preserve a restriction through recovery.** At 14:52 the new deployment begins returning unexpected errors. Two active suspensions remain. The incident commander asks for the previous binary immediately. Draft the operational response in two sentences.

**Worked answer.** “The previous version ignores two active warehouse restrictions, so we will keep affected placements closed while we restore service. The duty manager will confirm that the restrictions remain enforced before we reopen traffic and will reconcile orders accepted during the incident.” The exact mechanism depends on the system. A credible response names an owner and an observable condition for resumption.

## 87.10 What survived the review

The team started with a request to change a number on a stock screen. It ended with a precise decision about the point at which a line can be promised, a reason a customer can use and an operational constraint that persists during rollback. The four cartons are still on the shelf. Nothing in the exercise has changed the stock count.

Keep S4 and S5 together in your review notes. One shows a change hidden by the same status code. The other preserves a boundary a developer could easily move. A useful change proposal should help a reader find both kinds of evidence.

The next discussion begins after placement succeeds. A customer walks away from checkout and a reserved unit remains tied to an unpaid order. The team must decide when that promise ends, who may release the stock and how to prove that a second worker cannot release it again. GitHub Spec Kit will help organize that work around a feature whose hardest decisions live between transactions.

### Further reading

Review the [PostgreSQL date and time functions](https://www.postgresql.org/docs/16/functions-datetime.html) alongside the proposed timestamp boundary. Compare the [OpenSpec project](https://github.com/Fission-AI/OpenSpec) with the pinned rehearsal here before adapting a newer toolchain.

[← Chapter 86](chapter-86.md) · [Contents](contents.md) · [Chapter 88 →](chapter-88.md)
