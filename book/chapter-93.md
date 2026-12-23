# Chapter 93 · Architecture Decisions and Technical Planning with GSD

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVIII · Greenfield Spring Boot Development with GSD

[← Chapter 92](chapter-92.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-93/README.md) · [Chapter 94 →](chapter-94.md)

## 93.1 Which mistake should the buyer see?

Ravi walks into the planning meeting with a basket containing two products. The first, Z, has disappeared from the catalog. The second, B, still appears on the storefront but the last unit was sold this morning. He asks the product owner to write down the error she expects the buyer to see.

“Tell them Z no longer exists,” she says. “We cannot sell a product we do not carry.”

The warehouse supervisor chooses B. He can name the next truck carrying B and would like to offer the customer a later pickup. The storefront developer asks whether changing the order of the two lines would change the answer. She sorts the display by description on a laptop and by the time each item was added on a phone.

Before we have created a controller, three people have made three reasonable decisions on its behalf.

The planning packet from Chapter 92 gives us a way to settle this disagreement. For a valid basket, inspect the distinct SKUs in ascending order and report the first failure encountered. Under this agreement the answer is B, even if Z arrives first. If B becomes available while Z remains absent, the customer should hear about Z and still be able to buy the available B later.

That last sentence makes the example interesting. By the time we learn that Z is missing, we may already have reserved B. Who gives it back? How does a second buyer experience that interval? Which part of the application gets to decide that the whole operation failed? A short rule about an error message has led us directly into architecture.

### What this chapter should leave behind

You will take the roadmap into a GSD phase discussion, settle a small set of implementation decisions, inspect the shape of a technical plan and challenge its dependencies. The main deliverable is a plan that another engineer could follow without guessing how an unsuccessful purchase affects an earlier line. We will use a small executable model to test one of the design arguments before building the service.

Keep the two working locations from Chapter 92 distinct. The live project contains the decisions generated in your own Claude Code session. The replay project contains an authored planning example. A useful comparison requires both to retain their original meaning. Copying a convenient answer into the live project before discussion can conceal a question that your own team would have answered differently.

Here is a good test of your preparation. Close the chat window and ask a colleague which part of the system should choose the first error, where stock becomes unavailable to other buyers and what a successful result promises about delivery. If the colleague needs the entire conversation, revise the decision record before generating a task list.

### Order Service workshop · The missing cent

Ask two colleagues to compute the price of two units at EUR 10.015. One rounds the line total to EUR 20.03. The other rounds each unit to EUR 10.02 and obtains EUR 20.04. Both can show perfectly sensible arithmetic. The choice belongs in `/gsd-discuss-phase 1`.

Read [the phase decision](../code/gsd-order-service/.planning/phases/01-order-domain/01-CONTEXT.md) and [Money.java](../code/gsd-order-service/src/main/java/com/example/orders/domain/Money.java). This shop rounds each unit to two places with HALF_EVEN before multiplying. EUR 10.005 becomes EUR 10.00. Reject a basket containing both EUR and USD. The lab accepts synthetic quotes and computes totals on the server. A commercial storefront would also need an authoritative price source. A uniform two-place exercise cannot establish a universal currency policy.

When the decision is settled, run `/gsd-plan-phase 1`. Compare the result with [the first task](../code/gsd-order-service/.planning/phases/01-order-domain/01-01-PLAN.md) and [the persistence task](../code/gsd-order-service/.planning/phases/01-order-domain/01-02-PLAN.md). Read the XML elements as questions. Which paths may change? What decision must the executor read? Which executable check could fail? What observation justifies stopping?

The second wave uses the first wave’s value type. It maps an ordered collection of embedded lines, a UUID and a version field. Its repository test flushes and clears the persistence context before rereading. Without that step an assertion might inspect the managed object the test just created. A successful reload provides evidence about the mapping.

Before approving the plan, require a migration name, an actual PostgreSQL test, a failed boundary example and a stated exclusion. Check that each class compiles at the proposed checkpoint. When writing from scratch keep the first Money test independent of the later Order class. The assembled suite also includes the later aggregate assertions.

## 93.2 Give each decision a home

Open the project description, requirements and roadmap in separate editor tabs. Add the current state file as a fourth tab. Start with the product question about B and Z. Which document could settle it? Then ask which mechanism prevents two buyers from spending the same last unit. Should that answer come from the same document?

The distinction is useful because different people can change these answers. The product owner might agree to show all failures in a future client. The database engineer might discover that a conditional write gives better throughput under heavy contention. The team needs to be able to consider either change without silently accepting the other.

| Decision | Record to consult first | Who should challenge it |
| :--- | :--- | :--- |
| What a failed basket may change | Requirements and approved examples | Warehouse supervisor |
| Which work belongs in this increment | Roadmap and phase boundary | Product owner |
| How to order conflicting writes | Architecture decision and phase context | Database engineer |
| Which files may change together | Plan and dependency review | Implementer and reviewer |
| Whether the planned work happened | Actual execution and verification evidence | Independent reviewer |

A team can certainly use other titles or combine roles. What matters is the path for correcting a disagreement. If the implementation plan conflicts with the signed example, do not let the most recently written paragraph quietly become the new requirement. Bring the two records together and ask the person entitled to decide.

### Read the reference phase map

The replay divides the first increment into foundation, reservation and release. A foundation check establishes that the chosen build and database can work together. Reservation introduces the customer operation, its supporting persistence, ownership and evidence. Release examines the result from a different boundary. There is a good reason the middle phase contains more than inventory arithmetic.

Suppose a planner proposes a fourth phase for ownership after the customer operation is delivered. A developer accepts orders in the meantime using an identity field in the body. Somebody has to decide whether those records will ever count as legitimate customer purchases. A seemingly tidy division of work has created a second identity policy and a migration problem. Keep ownership in the first phase that handles customer orders.

The same reasoning applies to the creation event. There is a narrow obligation to record the event with the purchase. A future team may publish that record to a broker. The local record participates in the decision to commit, so creating it later would change the meaning of a successful placement. The relay belongs to a different conversation.

### Inspect the working documents

Start PowerShell at the book root. Use the replay directory created by the Plan step in Chapter 92. If you chose a different destination, supply it below. This inspection reads the authored files without invoking a coding assistant.

```powershell
$book = (Get-Location).Path
$trial = Join-Path $HOME 'orderflow-replay'
$planning = Join-Path $trial '.planning'
foreach ($name in 'PROJECT.md','REQUIREMENTS.md','ROADMAP.md','STATE.md') {
    $path = Join-Path $planning $name
    if (!(Test-Path -LiteralPath $path -PathType Leaf)) { throw "Missing $path" }
    Get-Content -LiteralPath $path
}
Get-ChildItem "$planning/phases" -Filter '*-PLAN.md' -Recurse -File |
    Select-Object FullName
```

You should be able to point to one foundation plan, two reservation plans and one release plan. Pick out ORDER-01, ORDER-02, ORDER-03, ACCESS-01 and EVENT-01 in the requirements and follow them into the reservation phase. Read the words beside each identifier. A plan can list every identifier correctly and still propose an implementation that changes the contract.

On a blank sheet, write the first failing example for each obligation. A malformed quantity tests a different branch from a shortage. A successful lookup as Maya offers little evidence about what Ravi can see. An outbox insert that always succeeds tells you nothing about how the purchase responds when that insert fails. The sheet becomes your private reference during discussion.

## 93.3 Conduct the phase discussion in Claude Code

In your live project, examine the installed GSD Core distribution and the actual roadmap before choosing a phase. The examples here use the local Claude Code installation of GSD Core 1.25.0. The command files describe what this installation expects. Reading the short headers is especially useful if a teammate has been following a tutorial written for a different distribution.

```powershell
$live = Join-Path $HOME 'orderflow-live'
Get-Content "$live/.claude/gsd-core/VERSION"
Get-Content "$live/.planning/ROADMAP.md"
foreach ($command in 'discuss-phase','plan-phase','execute-phase') {
    Get-Content "$live/.claude/commands/gsd-$command.md" -TotalCount 14
}
```

If you are following the offline route, read the discussion questions below as a workshop agenda. Leave the replay project alone. In a live session with automatic progression disabled, start with the first eligible phase. For the reference numbering that is `/gsd-discuss-phase 1`. Use the number assigned by your own roadmap when it differs. Work through discussion and planning for the current phase before considering execution.

The discussion workflow reads earlier planning context, examines what exists in the project and asks about unresolved choices. A new project has very little code to examine. You can help by identifying the smallest observation that would justify moving on. Give the foundation discussion a specific direction.

> We want to establish the Java and database setup before taking a purchase. Identify which observation proves the migration ran against a fresh PostgreSQL database and which checks would still be missing for a customer request. Keep the first phase free of order behavior. Ask before introducing another runtime component.

What would you reject? A plan that stops at a successful dependency download leaves the database question unanswered. A plan that introduces a temporary public purchase endpoint broadens the phase. A plan that builds an entire payment integration so that the project feels realistic will distract everybody from the first uncertainty.

For the reservation phase, prepare the following discussion in advance. In a live workflow use `/gsd-discuss-phase 2` once that phase is eligible and the roadmap identifies it as the order operation. Return here after the foundation step in Chapter 94 if your workflow requires that sequence. We can review the authored design for all three phases now without claiming to have executed any of them.

> We have one order operation and one owner lookup. Consider B short and Z missing, in both request orders. Then give B enough stock and keep Z missing. Explain which observations must agree across those cases. Ask me about transaction ownership, stock writers and what the stored creation record promises. Leave pricing, payment, expiry and broker delivery outside the phase.

### Listen for the question the agent skipped

An assistant may readily propose a database transaction. Ask where it begins and what can cause it to end successfully. An implementation that catches a shortage, constructs an error result and returns normally from the transactional method may leave an earlier stock change eligible to commit. The same HTTP response can come from two quite different histories.

Another common answer is that a database constraint will prevent overselling. Ask whether a writer could create a purchase without subtracting any quantity. The constraint on a nonnegative balance would never object. A useful discussion produces both the proposed safeguard and a case it cannot protect by itself.

Finally, ask which callers can act for the buyer. The answer in this exercise comes from the authenticated subject in a single issuer context. The request body carries the basket. If the design adds a customer identifier to that body, ask who supplied it and why it should participate in ownership. A small convenience for a test fixture can become an unintended permission in the application.

### Review the resulting context

Look for the phase context created by discussion in the live planning tree. The GSD context template separates the phase boundary, implementation decisions, discretion, references and deferred ideas. Read the actual generated file. Different sessions may choose different headings and examples. Keep a decision precise enough that a planner can recognize when a proposed task contradicts it.

A useful entry for this phase would specify one transaction around placement, name the order in which stock rows are requested and state that a failed reservation must stop the purchase. Leave private method names and local variable names to the implementer. Refer to the agreed examples and the decision record by their paths in the live project. A path that exists only in the instructor's copy of the book will be useless to a fresh session.

Do not silently promote every sentence in a discussion to an approved decision. Mark the proposed delivery mechanism as deferred. Record the owner of any genuine open question and whether answering it is necessary to proceed. A planner reading the context tomorrow should have a reasonable way of knowing which choices remain available.

## 93.4 Give the architecture a counterexample

Read the [transaction record](../code/chapter-93/transaction.md) alongside the replay's [reservation context](../code/gsd-orderflow/blueprint/.planning/phases/02-reservation/02-CONTEXT.md). Imagine the database engineer asks why the service needs to sort the basket. You have already explained consistent error reporting. There is a second reason, and you can demonstrate it with two people and two sticky notes.

Write A on one note and B on the other. Each represents a stock row. Ravi wants A and B. Maya wants B and A. A person can hold a note until the purchase completes or is abandoned. Neither person may finish a successful purchase without first holding both notes. Hand A to Ravi and B to Maya. Ask them to take their next note.

They stop. Ravi cannot proceed until Maya hands back B. Maya cannot proceed until Ravi hands back A. At a real desk they might settle the matter with a glance. A database has to recognize and break that kind of cycle or a participant needs some other way to stop waiting. Either outcome can cost work that has already been attempted.

Repeat the exercise with everyone requesting A first. Give it to Maya. Ravi waits, but Maya can obtain B, finish the purchase and release both notes. Ravi gets a turn. He must inspect the stock that is available at that time. Waiting for someone else to finish does not guarantee that any quantity remains.

![Opposite first choices can produce a cycle. A shared order lets one writer complete before the other rechecks stock.](images/chapter-93/decision.png)

*Figure 93.1 · Both writers must follow the same convention for this argument to work.* [Mermaid source](images/chapter-93/decision.mmd)

### Explore every next move in the small example

The [lock schedule model](../code/chapter-93/LockOrder.java) follows both writers through each possible next acquisition or commit. It has no dependency on the application and uses only Java 21. Run it directly from the book root.

```powershell
java ./code/chapter-93/LockOrder.java
if ($LASTEXITCODE -ne 0) { throw 'Review the schedule model before proceeding' }
```

Read the model from its starting state. Each writer has a list of two distinct products. A counter records how far it has progressed. Zero means it has acquired nothing. One means it holds the first row. Two means it holds both and can commit. Three means it has committed and released its locks. The routine called waits examines the other writer's acquired prefix before allowing a next step.

At an intermediate state the search follows each legal move. When both writers can move, it explores two possibilities. Each branch increases one counter. Neither counter decreases, and neither can pass three. That gives the search a small, definite stopping point. A state in which neither writer can move before both have committed is counted as a stalled history.

Why does the program report two stalled histories for an opposite pair? The first writer may take A before the other takes B, or the other may take B first. Both paths finish with the same ownership of the two rows. Counting distinct end states would give a different answer. We chose to count histories because the participants are explaining the order of events.

| First basket | Second basket | Stalled histories with caller order | Stalled histories after sorting |
| :--- | :--- | :--- | :--- |
| A, B | A, B | 0 | 0 |
| A, B | B, A | 2 | 0 |
| B, A | A, B | 2 | 0 |
| B, A | B, A | 0 | 0 |

The result does not give a probability. A scheduler might favor one writer repeatedly or switch at different points under load. We simply asked whether a bad ordering was possible in the stated model. Finding one is enough to challenge the proposal to use client order.

### State the assumptions before accepting the argument

The program treats the two resources as exclusive, takes each at most once per writer and releases them together on completion. There are no foreign key checks, triggers, secondary resources, cancellation paths or competing jobs. PostgreSQL does more work than this model. A successful run cannot certify that every production transaction is free of deadlocks.

Ask the warehouse team how a stock adjustment works. If an adjustment locks B first and later needs A, the original cycle is possible again. If it needs only one row, it may delay a writer without introducing that particular cycle. Keep a list of the other writers to examine when the project grows. The decision has consequences outside the method that happens to implement it today.

The reasoning also depends on stable identity. An identifier containing leading zeroes is a string under our agreement. A buyer may expect A2 to come before A10. Java's natural string order puts A10 first. A different service that parses the numeric suffix could choose the opposite order. Include those identifiers in a cross-service review before splitting ownership of stock.

## 93.5 Choose what the transaction actually covers

The team agrees to protect the inventory rows. Ravi proposes a separate service call for each product, each with its own short transaction. It would reduce the time the first row stays locked. Would you accept the proposal?

Walk through the basket with B available and Z absent. The first call reserves B and commits. The next call discovers the missing Z. The application now needs another operation to restore B. During the interval a different customer might have been refused B. A failure between the rejection and the restoring call can leave the discrepancy open. We have changed a short database decision into a recovery process visible to other people.

For this increment the order belongs to one service and all the relevant records can live in one PostgreSQL database. We can keep the whole attempt in a single transaction. A later design that genuinely requires independent services will need to specify the intermediate states, the possible time spent there and the recovery obligation. A framework should never invent those states as a side effect of organizing packages.

### Compare three implementation choices

A conditional update can reduce stock only when enough remains. It is an attractive choice for a simple counter because the condition and update can be expressed together. In this service a zero update count would still need an explanation. The product may be missing, inactive or short. Decide how the service would classify the failure consistently while other writers are working. A later query can observe a different situation.

An optimistic approach can let two buyers make progress before detecting that one worked from an obsolete version. We would need to define the behavior of the losing operation. What is safe to repeat? Which observations must be refreshed? How many attempts are allowed before reporting that the operation could not finish? A retry inside an application is a new source of work during contention, even when the customer sees one request.

The reference chooses a pessimistic write lock on the stock row for each ordered SKU. The service obtains the row and makes the stock decision inside the same transaction. This puts the waiting at a place we can describe and preserves the classification the team agreed on. It may also put many callers in line behind a popular product. Record what would persuade you to reopen this decision. Start with a representative workload, measures of waiting time and the available connection budget.

The [architecture worksheet](../code/chapter-93/review.md) asks for a reason to revisit the choice. A decision without such a reason tends to become permanent through familiarity. A decision that names the relevant signal can survive a new team and still be challenged intelligently.

### Follow a failure across the layers

The HTTP layer validates the shape of the incoming request and obtains the buyer's identity. The application operation is responsible for accepting or refusing the order. A stock object may report that it could not subtract the requested quantity. Somebody must act on that answer. The reference design requires an unchecked refusal to escape the transactional service operation in that situation.

At the web boundary the refusal can become a conflict response with the product identifier. The order of these actions matters. Returning a polite conflict from inside the method before the transaction manager has seen a reason to roll back may accidentally commit earlier work. The planner should specify where the refusal is translated as carefully as it specifies the response status.

An accepted purchase creates its lines and a local creation record. If that last insert fails, the earlier writes must disappear with it. A reviewer should ask for a test that reaches that late failure deliberately. A long series of shortages exercises an earlier path and cannot answer the same question.

## 93.6 Convert decisions into GSD plans

Return to the live Claude Code project when the relevant discussion has been accepted. For the reference foundation phase, use `/gsd-plan-phase 1`. Later, after the foundation is ready and reservation decisions are agreed, use `/gsd-plan-phase 2`. Keep the command tied to the phase number in your own roadmap. In the installed workflow, research where applicable, planning and a plan check can all take place before execution. Give yourself an opportunity to read the result before moving on.

A planner might return a beautifully organized list of packages. Give it a more demanding assignment. Ask it to show which observation becomes possible after each unit of work, which earlier artifact that observation depends on and what the implementer is allowed to change if the check fails.

> Review each proposed plan against the phase context. Identify the files it owns, the exact verification command, the expected observation and a plausible incorrect implementation that the observation catches. For each dependency, name the event or artifact that must already exist. Flag any task that can change the evidence used to approve its own result.

Read the [first reservation plan](../code/gsd-orderflow/blueprint/.planning/phases/02-reservation/02-01-PLAN.md) and the [second reservation plan](../code/gsd-orderflow/blueprint/.planning/phases/02-reservation/02-02-PLAN.md) as examples. The teaching sequence uses an intentionally faulty baseline to establish the sensitivity of the tests. Your live planner may reasonably propose writing the correct code immediately. You can still rehearse a known defect in a separate disposable copy without introducing a broken path into a customer branch.

### Read the plan in two passes

In the first pass, inspect the metadata. The plan number identifies work inside a phase. The wave records when it may run relative to its peers. The dependency list identifies the earlier plans it needs. The file list gives a reviewer an initial estimate of the change surface. Compare it with what the tasks actually need to accomplish.

The second pass follows the tasks. Locate the files to read, the action, the means of verification and the condition for completion. A command such as a Maven test invocation needs an expected outcome. If the intent is to demonstrate a fault, a failure to download the compiler plugin cannot count. If the intent is to fix that fault, the test should run again without altering what it expects.

Check the connections among artifacts. A stock repository can contain a correct locking query while the purchase path calls a different, unlocked method. An HTTP handler can return the agreed response while a service silently commits an earlier deduction. Ask where the plan checks the path connecting those components. This is a productive use of the truths, artifacts and key links in GSD's plan structure.

### Decide which tasks may share a wave

Plan 02-01 provides the application and establishes the three expected failures. Plan 02-02 changes the decision in OrderService. The second plan needs both a file and a demonstrated observation from the first. Starting them together would create two plausible explanations for a clean result. Perhaps the first implementation was correct. Perhaps the repair landed before anyone could observe the promised failure.

Treat test infrastructure as a resource too. Two agents can each modify a separate Java file while both invoke a clean build in the same directory. One can remove the other's classes or reports. Separate working directories help isolate files. A shared database schema or a fixed port can still tie those jobs together. List the resources used during verification before approving a parallel wave.

There is a legitimate opportunity for parallel work in this review. One person can analyze the possible lock schedules while another reviews error classification with the product owner. Neither needs to overwrite the other's source files. Bring their conclusions together before approving the transaction plan. Parallel investigation can save time without creating competing implementations of the same rule.

## 93.7 Inspect the structure and challenge the meaning

If you have the local GSD installation from Chapter 91, run the book's [plan inspection](../code/gsd-orderflow/check-plans.ps1) from the book root. It uses the installed helper against the authored planning exercise. Check the path argument before running it. The live project supplies the tools. The reference plans supply the examples.

```powershell
$book = (Get-Location).Path
$live = Join-Path $HOME 'orderflow-live'
pwsh -NoProfile -File "$book/code/gsd-orderflow/check-plans.ps1" -Project $live
if ($LASTEXITCODE -ne 0) { throw 'Resolve the plan inspection result before replay' }
```

If you are working without the installation, inspect the same plans manually and mark the helper check unobserved. A person can still identify an invalid assumption about stock, a missing dependency or a task that approves itself. A machine can identify a missing structural field quickly. Neither kind of review substitutes for the other.

### Reconcile one plan against its context

Read decision D-02 in the reference reservation context. It includes validation of stock state, the order of inspection and the distinction between shortage and an unavailable catalog item. Now read the action in plan 02-02. It asks the implementer to handle a false result from reserve. Why does the action say so little about the rest of D-02?

The preceding plan already supplied the ordered traversal and the catalog lookup in the rehearsal. The repair depends on that work. Review the actual service at the end of the first wave before accepting this explanation. If the live implementation uses different traversal or never distinguishes inactive stock, adding a single condition will be insufficient. The prescribed size of a change is a conclusion drawn from an inspected baseline.

There is a second improvement worth discussing. The short plan draws on the requirements and roadmap. When you prepare a live handoff, include the reservation context and the exact failing observation in the material the implementer receives. Write their project-relative locations explicitly. Ask a fresh reviewer to locate the relevant decision without searching the earlier chat. A plan can satisfy a structural convention while still leaving a new reader to reconstruct important context.

Finally, look at the output instruction. The second plan describes a summary that should exist after the work has been reviewed. Its absence in the teaching blueprint is deliberate. If a colleague created that file during planning to make a dashboard look complete, a subsequent session might reasonably assume that the stock repair had happened. Keep the proposed observation in the plan and the actual observation in the execution record.

### Exercise · Repair an attractive plan

Imagine that a candidate plan proposes the following action. Reserve all products, return an error if any operation fails and save the event when the order completes. Its verification step checks for a conflict when a product is short. Its completion condition says that the buyer receives a helpful answer.

Identify three ways an implementation could meet those words while violating the architecture. Start with a basket that has enough A but no B. An implementation might commit A separately. It might return the correct conflict and still create a purchase row. It might report whichever unavailable product happens to appear first in the body. Each mistake deserves a specific observation.

Rewrite the verification condition using an initial balance, a reversed request, the expected SKU and the absence of committed order effects. Add a mixed failure where the second SKU is missing. Then identify a separate case for the late creation record failure. You now have an explanation for why a single conflict example is inadequate, and a smaller set of checks than testing every possible basket.

### The handoff

Before closing the planning session, ask the next engineer to open the second plan alone and explain which evidence must arrive first. Ask them to find the decision that permits a single service edit and the reason the test inventory must stay fixed. If either answer depends on remembering the conversation, add a precise reference to the live plan.

Ravi can now tell the storefront developer why both devices should display B first. He can also explain what must happen to B if the missing Z becomes the first failure, and why a second writer cannot be allowed to rely on the original balance. Those answers give the next chapter a clear starting point. We are ready to run a build and discover whether our evidence can actually distinguish a working reservation from a convincing imitation.

[← Chapter 92](chapter-92.md) · [Contents](contents.md) · [Chapter 94 →](chapter-94.md)
