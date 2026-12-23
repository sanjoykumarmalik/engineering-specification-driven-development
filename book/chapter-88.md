# Chapter 88 · Spring Boot Development with GitHub Spec Kit

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVII · Specification-Driven Development with Spring Boot

[← Chapter 87](chapter-87.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-88/README.md) · [Chapter 89 →](chapter-89.md)

## 88.1 The unit that came back twice

At 15:16 the stock screen says there are seven units of A available. Ravi walks to the shelf and counts five. He checks the morning delivery, the customer orders and the returns desk. Every movement makes sense until he finds two entries for the same unpaid order. Each entry says two units were returned. Each entry has a different job identifier. Both jobs say they succeeded.

This is a failure story for a proposed OrderFlow feature. The completed Spring Boot application in this book places an order in PENDING_PAYMENT and reserves its lines. It lacks a payment processor and an expiry worker. We can use that fact to our advantage. Before a team writes either component, we can put its proposed behavior on trial.

The product request sounds pleasantly short. Cancel an unpaid order after fifteen minutes and put the units back. The operations team imagines a regular scan. The payment team imagines an incoming receipt. A shopper imagines that a successful card payment secures the goods. Ask these three people what should happen at exactly fifteen minutes and you may need a longer meeting.

We will use GitHub Spec Kit to prepare a feature in an isolated project, add a question to the template that creates the feature, divide the review between two people and run a Java model over every short history in a specified set. We will also identify the work required to turn that model into a Spring implementation. The distinction matters. Seven units on a screen can result from a perfectly sensible function applied twice against stale state.

Your first task is to account for five physical units. The shop has already promised two to an order. Three remain available. If payment wins, availability stays at three. If the reservation expires, availability returns to five. There is no delivery or damage in this example. Any proposal that reaches seven needs an explanation before we discuss its performance.

## 88.2 Read the existing service before drafting a feature

Locate `V1__schema.sql` under the completed application’s resources. Follow the foreign keys from order lines back to the purchase order and read the fields on the order itself. Find the status, the owner and the identifier. Then look for the instant at which this reservation is due to expire. It is missing.

That omission changes the first implementation meeting. A scheduler can select records in PENDING_PAYMENT, but it has no verified way to tell which of the existing records are old enough. File modification times, order identifiers and the time a migration happened to run do not establish an individual customer’s original deadline. An engineer who promises to release all old rows on installation has made a product decision.

Create two populations in your notes. New reservations will record a deadline derived from a trusted placement instant. Legacy reservations without a verified deadline will go to manual review. If an approved, complete record of the original placement becomes available, a separate backfill can assign deadlines under a reviewed rule. Until then the worker must leave those units alone. Make the size and age of the manual queue visible so that a cautious migration cannot silently strand stock indefinitely.

The existing order line stores the quantity promised to a particular order. A future release must use that recorded quantity. Looking at the current basket would allow a customer edit after placement to change the amount returned. Looking at current catalogue eligibility would make a discontinued item disappear from the accounting. Restoring a quantity and deciding whether a new customer may reserve it answer different questions, as the shelf incident in [Chapter 87](chapter-87.md) illustrated.

The order response also creates a compatibility obligation. A caller that has learned only PENDING_PAYMENT may have an exhaustive switch over the values it has seen. Introducing PAID and CANCELLED requires client review even if the endpoint path and JSON fields remain unchanged. The team must decide how the owner learns why an order was cancelled and whether the status alone is sufficient. The current exercise limits itself to the allocation consequences.

### Choose one authoritative instant

For a new reservation the proposal records a placement instant and sets its deadline exactly fifteen minutes later. The teaching example starts at 15:00 UTC and uses a deadline of 15:15 UTC on the same day. The implementation plan must settle where in the placement transaction that first instant is recorded. If it is recorded well before a lengthy commit, a shopper may receive much less than fifteen minutes after the HTTP response. Surface that tradeoff before changing the checkout message.

For the race, evaluate the decision using authoritative time after obtaining exclusive access to the order. A pending order accepts an eligible payment strictly before the deadline. At equality, a new payment must go to reconciliation. A successful expiry scan may now cancel the order and return the stock. The next scan might happen a minute later. A late receipt cannot use that delay to become an on-time acceptance.

This is one proposed commercial policy. A different company might honor a provider authorization recorded before the deadline even if its notification arrives later. That policy needs a reliable source for provider time, rules for conflicting timestamps and a way to handle a notification after units have already been sold again. The operations desk should see those costs before the team adopts the apparently kinder rule.

## 88.3 Establish a small constitution

In the Spec Kit workshop, a constitution holds principles that should survive the next feature. The [OrderFlow version](../code/chapter-88/constitution.md) contains three. Read them as questions a reviewer can ask about any later lifecycle transition. Can this operation return a unit twice? Which clock and boundary decide the result? What observation would expose an unsafe retry?

The first principle ties the order, stock and cancellation event together. A paid order retains its allocation. A release changes the order and the available quantity and records the event in one commit. A later feature for partial cancellation would need a more detailed allocation identity. The existing principle gives the reviewer a place to challenge that feature before the code assumes the whole order can be released together.

The second principle gives an owner to time. A deadline belongs to a reservation. A worker can run often or rarely without changing that deadline. The worker’s schedule affects the delay before inventory becomes available again. An incident that stops the worker for ten minutes may leave many overdue reservations pending. It cannot legitimately extend the period in which payment can be accepted under this policy.

The third principle asks for a competitor, a failed commit and a retry in any automated lifecycle change. A straightforward example with one unpaid order and one successful job describes the desired outcome. Those three extra observations reveal whether the team has designed the recovery path. They also make a good starting point for a reviewer who did not attend the planning meeting.

| Decision | Suitable home | Who should challenge it |
| :--- | :--- | :--- |
| A held unit may be returned at most once | Constitution | Inventory owner |
| Paying at equality sends the receipt to reconciliation | Feature clarification | Payment owner |
| A worker acquires the order lock before stock locks | Technical plan | Database reviewer |
| A failed attempt leaves three available and zero cancellations | Acceptance fixture | Test engineer |
| A particular queue is staffed during the pilot | Operational readiness record | Duty manager |

A useful constitution can be surprisingly short. Specify the obligation and how changes to it will be reviewed. Putting every timeout and table name into the constitution would make a routine tuning exercise look like an amendment to the operating rules. Conversely, leaving conservation only in a developer’s task list would let the next feature start without it.

The sample assigns changes affecting payment priority to the operations lead and the payment owner. That arrangement is illustrative. Use the actual decision owners in your organization. An engineer can explain how to serialize a callback and a worker. Someone with authority over customer promises must decide which outcome to honor when those actions conflict.

## 88.4 Create the feature through the actual template path

Start from the book root with Java 21, Git, PowerShell 7.4 or later and the isolated Specify CLI from [Appendix G](appendices/appendix-g.md). The rehearsal checks for version 1.5.1. The selected integration uses Claude and PowerShell helpers. A generated skill can be inspected without signing in to a model. An interactive assistant session is optional.

```powershell
$trial = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid())
pwsh -NoProfile -File ./code/chapter-88/rehearse.ps1 -Destination $trial
if ($LASTEXITCODE) { throw 'Inspect the isolated feature project' }
$feature = Join-Path $trial 'orders/specs/001-unpaid-stock'
Get-ChildItem $feature
Select-String -Path "$trial/generated.md","$feature/spec.md" -Pattern 'Reservation conservation review'
```

The [rehearsal script](../code/chapter-88/rehearse.ps1) creates a project called orders under the new directory. It installs the classroom constitution and asks the pinned helper to resolve the current specification template. The script appends the [conservation question](../code/chapter-88/section.md) to the complete resolved template and writes the result to `.specify/templates/overrides/spec-template.md`. Read the full replacement before reusing this approach in another checkout. A local override can hide later improvements in the upstream template.

Next the script invokes the feature creation helper with number one and the short name unpaid-stock. It checks the generated file for the extra heading and preserves the unfilled document as `generated.md` beside the project. Only then does it install the authored [feature specification](../code/chapter-88/spec.md). The order of these actions is important. Copying the completed answer over the generated file first would make a broken template look effective.

Compare the two hits reported by Select-String. One document asks the question. The other supplies concrete numbers and an owner. A review that checks only the heading would accept a feature whose author left the entire prompt unanswered. A review that reads only the answer cannot tell whether another author would have seen the question. Testing a customization means following its effect from installation to consumption.

The helper for plan setup prepares a place for the plan. The rehearsal installs the authored [technical plan](../code/chapter-88/plan.md) there. The task helper returns template material. In this pinned exercise a call to that helper alone should not leave a completed tasks file. The script checks this observation and then supplies the reviewed task list. The prerequisite check asks for the feature and tasks and the script runs the model in the selected feature folder.

Inspect the environment selection when troubleshooting. The rehearsal clears an inherited `SPECIFY_FEATURE` value, selects the new feature and restores the original value on exit. Use a fresh terminal without other feature directory overrides. An IDE terminal left open from another branch may carry a value that makes a helper read the wrong project. Begin by printing the resolved path and comparing it to the feature you intended to change.

### What an interactive session should add

In a disposable session opened in the initialized project, inspect the skills installed under `.claude/skills`. The pinned integration includes commands for specification, clarification, planning, task breakdown and analysis. You already have a complete authored example. Preserve it and use another trial when experimenting with commands that may rewrite it.

An especially productive conversation comes just before planning. Ask the assistant to find two cases that lead to the same visible order status but leave the stock controller with a different obligation. A pending order one second before its deadline and a pending order one minute after show why a status alone cannot decide payment eligibility. A pending legacy order adds a third case that cannot safely enter the automated path.

```text
Read .specify/memory/constitution.md and specs/001-unpaid-stock/spec.md.
Do not change files. Give three histories ending in PENDING_PAYMENT
that require different next actions. For each history name the missing
fact or clock comparison, the decision owner and one observable result.
Identify any assumption the current feature does not settle.
```

This prompt deliberately asks for a gap. If the answer confidently invents a payment provider, reconciliation API or authorization workflow, underline the invented detail and ask where an engineer could verify it. The feature file assigns responsibility for late receipts. That sentence alone supplies no working queue, acknowledgment protocol or staffing guarantee.

## 88.5 Separate eligibility from execution

Draw the decision as a set of transitions. A scan before the deadline does nothing. A payment accepted before it consumes the pending state. A late receipt calls for a separate action while the order may still appear pending. A due scan that commits changes the state and returns the held units. A failed transaction leaves the original state available for another attempt.

![Legacy orders go to manual review. A pending order can become paid or expire, while early scans, late payment referrals and aborted releases leave it pending.](images/chapter-88/decision.png)

*Figure 88.1 · The arrows describe committed order states. The expiry label represents the CANCELLED outcome for an unpaid reservation.* [Mermaid source](images/chapter-88/decision.mmd)

The diagram compresses one awkward fact. A late payment can require real work while leaving the order unchanged. The customer may already see a debit. A message saying “no change” is accurate only about the order. The operational response must include the payment reference, an owner, a way to avoid processing the same referral twice and a record of the final resolution. The classroom model returns a reconciliation decision and stops there.

Similarly, an early payment in the exercise represents a payment already authorized for the order under the assumed policy. The model does not authenticate a callback or verify its amount. A real payment service has to establish those facts before the order transition can be considered. A public callback capable of turning a pending order into PAID merely by naming its identifier would violate the trust boundary of the design.

Consider the order of two events. At 15:14:59.999999 an eligible payment commits its decision under the order lock. A scanner later sees PAID and leaves all quantities alone. In a second history the receipt reaches the service before the deadline but waits for the lock. The service evaluates it at 15:15:00.000000. Under the selected rule it now belongs to reconciliation. That single microsecond is where an implementation and a customer promise can disagree most sharply.

A third history illustrates why a scheduled scan time cannot be the authoritative clock. A job selects a pending record at 15:14:58 and is delayed before obtaining its lock. When it finally enters the transaction, an on-time payment has already committed. A cached copy of the candidate would instruct the worker to cancel. A fresh decision under the lock sees the paid state. Every candidate must be reevaluated against the current order before stock is touched.

## 88.6 Divide the review without dividing the invariant

Open [tasks.md](../code/chapter-88/tasks.md). T001 prepares a shared fixture with a deadline and known stock. T002 and T003 are marked for parallel review. One person owns [payment.md](../code/chapter-88/payment.md) and another owns [release.md](../code/chapter-88/release.md). They can work independently because their outputs are separate and their starting assumptions are already fixed. A final review depends on both.

Suppose the payment reviewer changes the rule to honor an earlier provider time. The release reviewer, working under the existing assumption, allows the scanner to release stock at the deadline. Each document may read beautifully. Together they allow the company to recognize payment for an order whose units have already been sold. T004 must bring the two histories into one decision before either author signs off.

Give each reviewer a copy of the same small ledger. Record order state, available units and the count of new cancellation events. Ask the payment reviewer to work forward from an accepted payment. Ask the release reviewer to work backward from five available units and one cancellation. Then ask whether both final states can be true for a single order. If the answer depends on a separate compensation process, that process belongs in the specification.

| Task | Dependency | Evidence the reviewer should return |
| :--- | :--- | :--- |
| T001 | Agreed clock policy | Three available, two held, zero cancellations |
| T002 | T001 | A paid order remains allocated after a due scan |
| T003 | T001 | A rolled back release followed by a successful retry restores exactly two units |
| T004 | T002 and T003 | A combined history cannot produce both a paid allocation and returned units |
| T005 | T004 | Remaining integration and operational obligations with decision owners |

The task file is intentionally small. An implementation backlog would add migration, persistence, transaction wiring, payment verification, monitoring and recovery drills. The current prerequisites can pass with all five boxes open. Filing an acceptance record on that basis would confuse document availability with completed engineering work.

A useful exercise for a team adopting Spec Kit is to remove the final dependency in a private copy. Ask an assistant to analyze the plan for omissions. If it detects the gap, inspect its reasoning and add an explicit check where appropriate. If it misses the gap, retain the two conflicting histories as review fixtures. A model’s agreement with a task list carries less weight than a short history showing a lost unit.

## 88.7 Explore every four-step history in the model

Open [Expiry.java](../code/chapter-88/Expiry.java). It runs directly as a Java 21 source file. The simulation uses an immutable snapshot so that a failed write can return the prior value without leaving a partially updated object for the next step. Its result contains the next snapshot and a separate outcome. This makes the difference between a silent early scan and a late payment referral visible even when the stored fields are identical.

```powershell
java ./code/chapter-88/Expiry.java
if ($LASTEXITCODE) { throw 'Inspect the printed counterexample' }
```

The expected message is `PASS five explicit decisions and 211 four-step schedules`. To understand that number, first identify the alphabet. Two actions occur before the deadline. Three actions occur at the deadline in the enumerated histories. The examples use one microsecond before and exact equality as representatives of the two regions. An explicit late scan also tests a time sixty seconds after the deadline.

| Action | Region | Meaning in this experiment |
| :--- | :--- | :--- |
| EARLY_PAY | Before | Evaluate an eligible payment |
| EARLY_SCAN | Before | Inspect an order that has not reached its deadline |
| LATE_PAY | Due | Evaluate a receipt at the boundary |
| DUE_SCAN | Due | Attempt a successful expiry decision |
| ABORT | Due | Attempt a release with a failure before commit if the order still qualifies |

The generator refuses histories that return to the early region after entering the due region. For four actions there can be zero, one, two, three or four early actions at the front. With no early actions there are three choices at each of four positions, giving 81 histories. With one early action there are two choices followed by three choices at each remaining position, giving 54. Continue with 36, 24 and 16. The sum is 211.

This count is also a check on the generator. A programmer who allows the clock to move backward will introduce additional histories. One who accidentally forbids a second due scan will lose the most direct duplicate release example. A matching count is useful but insufficient, since two mistakes could cancel. Manually trace at least one history from each side of the deadline as a separate check.

The transition function decides one step from the current snapshot. The checker derives its expectation from the entire prefix another way. Any early payment in this monotonic history must precede the first due scan. If one occurred, the expected state is PAID with three available and no cancellations. Otherwise the first successful due scan ends the reservation with five available and one cancellation. Without either event the initial snapshot remains valid.

That shortcut works because of the narrow model. Each early payment is eligible. All payment evaluations before the deadline precede every due action. No operator cancels the order early. No new order consumes a returned unit. If you introduce those actions, the checker needs another way to compute the expected ledger. A test harness can outlive the assumptions under which its cleverest line was written.

### Follow the failing history by hand

Take EARLY_SCAN, ABORT, DUE_SCAN, DUE_SCAN. The first action leaves three available. The aborted action computes a tentative state with five available and one cancellation, then returns the original snapshot. The third action commits the release. The fourth finds a terminal order. At the end there are five units, one cancellation and exactly one change from pending to cancelled.

Now imagine the terminal state check is removed for a scan of a cancelled order. The last action increments availability to seven and records another cancellation. The original warehouse discrepancy appears in four short steps. In fact a two-step prefix containing two due scans already detects the problem because the checker examines every prefix. This is why a test that inspects the final state only after a much longer run can be harder to debug.

The five explicit observations cover facts a count of final states could hide. A legacy record is referred, a first late payment goes to reconciliation, an early scan waits, an aborted release reports rollback and a scan after the deadline releases. A function could preserve all stock counts while incorrectly telling a payment caller that a late receipt was accepted. The explicit outcome assertion gives that error somewhere to fail.

> **Takeaway.** Enumerating a small state space is useful when the boundaries, actions and expected effects can be stated independently. The number of histories has meaning only alongside that definition. These 211 schedules contain serialized decisions. They do not simulate a PostgreSQL transaction manager or concurrent network delivery.

## 88.8 What a Spring Boot implementation would still owe

Start with an additive migration for the recorded deadline and a reviewed strategy for the legacy population. Plan how the placement operation will record the deadline with the order and lines. Add a query for eligible candidates whose ordering allows progress under sustained load. A common investigation begins with pending orders ordered by deadline and a stable identifier. Check the actual query plan against the distribution of pending, paid and historical orders before choosing an index.

A scheduler can request a bounded batch of candidate identifiers. Keep the authority to decide inside a transaction for each order or another explicitly reviewed unit of work. A separate Spring service with a transactional entry point gives the scheduler a clear call boundary. Verify actual transaction behavior in a test. A method annotation on a call path that never enters the expected Spring proxy can leave the team believing several independent writes are protected together.

Acquire the order lock, read its current status and verified deadline, and sample the agreed time. For a due pending order, acquire the associated stock locks in ascending SKU order, restore each recorded quantity, mark the order cancelled and add the cancellation event. Commit those effects together. Check the lock order against other workflows, especially paths that already hold stock rows before requesting an existing order. Sorting stock alone cannot resolve a cycle between two different kinds of resource.

The current application writes an OrderCreated outbox entry. A cancellation adds a different event. Review constraints on the existing outbox before assuming that multiple events for one order are permitted. Decide how to identify the single cancellation event and how a consumer recognizes a duplicate delivery. A single committed row is compatible with multiple downstream deliveries. The model counts committed cancellation records and makes no guarantee about an eventual broker.

The payment path must participate in the same order decision. An eligible receipt should not rely on an earlier unlocked read of PENDING_PAYMENT. A late receipt requires a durable means of referral even if the service fails before returning a response. The exercise has deliberately left payment identity and duplicate callback handling outside the model. Do not interpret RECONCILE on any later payment input as a complete design for handling repeated delivery of a payment already accepted.

### Test the transaction that the model assumes

Use a real PostgreSQL fixture like the one in [Chapter 85](chapter-85.md). Arrange an order holding two units and record the initial stock and existing creation event. Give two worker transactions the same order identifier. Ensure each has discovered the candidate before either tries to commit. Let one take the order lock and hold it while the other reaches the competing operation. After both finish, read committed state on another connection.

The expected inventory is five available. The order is CANCELLED, the creation event survives and exactly one cancellation event was added. Inspect both workers’ outcomes and capture which one obtained authority to release. If the first worker times out acquiring a connection, the test has not established the intended competition. Use bounded waits and diagnostics that identify the failed stage.

In another run make the cancellation event write fail after a tentative stock increase. Verify the pending order, original quantities and absence of a new cancellation event. Remove the injected fault and rerun the worker. One successful release should bring the ledger to five. An implementation that prematurely marks a work item complete outside the transaction may strand the order after the first failure even if the stock rollback itself works.

Finally, rehearse an interruption after the database commits but before the scheduler records success. The next scan may encounter the same identifier. A terminal order must prevent another release. Give the duty engineer a way to distinguish a failed attempt from a committed attempt whose acknowledgment was lost. A new invocation identifier answers how many times the job ran. Only the order and its durable effects tell you how many times stock returned.

## 88.9 Write an operating agreement for late orders

At a pilot review Maya asks how long a customer might wait for stock to reappear. The fifteen minute boundary says when a reservation becomes eligible for release. The observed delay depends on scan frequency, queue length, database contention and failures. Measure the age of the oldest overdue pending reservation with a verified deadline. Track unknown deadlines separately so a queue of older orders cannot disappear from the report.

Add a reconciliation view for late payments. Count unresolved referrals, track their age and assign a person to investigate mismatches between the order ledger and the payment provider. Decide what the customer support team may say while investigation is open. A customer who has paid needs a route to resolution even if the inventory arithmetic is perfect.

When a scanner must be paused, record what happens to new placements and late payments. Halting release while continuing to accept reservations can deplete available inventory. Automatically extending payment eligibility during an outage would change the customer contract. Make that decision explicit and communicate it independently of the incident command to stop the job.

Before resuming, sample orders across the interruption. Compare the original deadline, stored status, payment evidence, line quantities and events. Start with a bounded batch and observe how many candidates fail reevaluation because another actor has already handled them. A high rate may be normal after recovery. An increase in returned units without matching order transitions deserves immediate investigation.

## 88.10 Three decisions to take to a review

**A receipt arrives at 15:14:59 and waits until 15:15:01.** What should the application record? Under the selected rule the authoritative evaluation occurs after the deadline. Refer the receipt for reconciliation. A successful due scan may still cancel the pending order. If the team considers this unacceptable, change the commercial rule and address the consequences of late delivery before implementing the worker.

**The original feature file lacks the new question.** A platform engineer says the override has already been installed. Which file would you inspect first? Open a feature generated after installation and compare it with the resolved template and the saved unfilled sample. Older artifacts may remain unchanged. Add a reviewed answer to an existing feature deliberately. Regenerating it wholesale can erase decisions that were made after its creation.

**The order table contains eight hundred pending rows with no deadline.** The product owner suggests giving every one of them another fifteen minutes starting now. What evidence would you request? Ask how many carry unresolved payment claims, whether verified placement records exist, what customers were promised and who approves the backfill policy. A new deadline is an amendment to an obligation. The model routes these records to review because it lacks the facts needed to make that amendment.

The feature is now precise enough to provoke disagreement at the right places. A reviewer can oppose the payment rule, challenge the legacy treatment or show that a proposed transaction leaves a unit unaccounted for. The specification, plan, task dependencies and Java histories give that discussion a common vocabulary.

In the next chapter the same care moves into the build. A release engineer will need to distinguish an executed test from a missing report, a passing proposed model from an implemented capability and a failed negative control from a genuine defect. The first question will be deceptively simple. What exactly ran?

### Further reading

The [GitHub Spec Kit repository](https://github.com/github/spec-kit) provides the upstream project. Consult [PostgreSQL explicit locking](https://www.postgresql.org/docs/16/explicit-locking.html) when designing the two-worker experiment. Keep the pinned local setup for reproducing this chapter.

[← Chapter 87](chapter-87.md) · [Contents](contents.md) · [Chapter 89 →](chapter-89.md)
