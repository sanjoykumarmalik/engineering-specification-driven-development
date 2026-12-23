# Chapter 82 · Requirements Engineering and Architecture with BMAD

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVII · Specification-Driven Development with Spring Boot

[← Chapter 81](chapter-81.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-82/README.md) · [Chapter 83 →](chapter-83.md)

## 82.1 A perfectly reasonable substitute

The buyer ordered a lamp and a blue shade. The shelf holds a lamp and a white shade. The storefront team proposes a simple solution. Substitute white and give the buyer a chance to change it before dispatch. The warehouse likes the idea because it can keep the order moving. Customer support asks a question that ends the discussion for today. Who told us the buyer would accept white?

Meera writes “accept a substitute” and “accept an order” on separate cards. She gives the first to the storefront product owner and keeps the second for OrderFlow. The buyer might eventually be offered alternatives before checkout. For now the service can accept only the items actually requested. If any one of them is unavailable, the customer must be free to try again without the first attempt having consumed stock.

Before the meeting, Ravi thought his assignment was to fix a condition in a loop. It may still turn out to be a small edit. The meeting has changed the question the edit must answer. Could the new behavior commit an order for a different basket from the one the customer submitted? A substitute, a missing line and a partially accepted order would all violate the same promise.

This chapter works backwards from that promise. We will give a BMAD product manager a brief, ask an architect to defend the transaction boundary and ask a product owner to turn the result into a story. At each handover we will deliberately introduce an example that the preceding document might have missed. The [planning packet](../code/chapter-82/README.md) contains an authored set of answers. Try the questions before reading it.

### Why plan a service that already has source code?

The starter from Chapter 81 is a small inherited service. It compiles. It exposes an interface. Its behavior conflicts with at least one expectation. In a real takeover you may also have support tickets, inaccurate diagrams and recent tests written to explain defects. If you derive the new specification solely by reading the program, you can preserve the very error you were asked to remove.

Assign a different role to each source of evidence. The product owner can authorize the outcome for an unavailable shade. The running starter can reveal what actually happens. A database constraint can tell us which states are rejected in storage. An example can show whether a particular execution agrees with the intended outcome. Write disagreements down in those terms. It becomes much easier to invite the right person to settle them.

### A working guide for the four handoffs

Use a fresh conversation for each role when practical. Place the reviewed inputs in the working repository or supply explicit paths the session has permission to read. During independent drafting, save proposed files separately. Copy the reference packet in Section 82.7 only after comparing decisions. If you already have the assembled workshop, use it for read-only comparison.

| Decision | Workshop entry point | Required output or stop condition |
| :--- | :--- | :--- |
| Understand a disputed sale | Interview the storefront team, optionally with `/bmad-agent-analyst` | A brief with the failed customer outcome |
| Define the promise | `/bmad-agent-pm` | PRD with refusal precedence and explicit exclusions |
| Choose the boundary | `/bmad-agent-architect` | Architecture and ADR with an alternative and a failure example |
| Split and prioritize | `/bmad-agent-po` | Epic, story, dependencies and a readiness decision |
| Implement one ticket | `/bmad-build` | Reviewed plan and scoped candidate, subject to the configured checkpoints |
| Review and learn | `/bmad-code-review` and `/bmad-retrospective` | Reproducible finding and one improvement to the next story |

Older examples may name separate epic creation, sprint planning, story creation and development commands. In the pinned workshop, inspect the product owner’s ticket instructions and Build’s routing options. When a familiar command is absent, preserve the decision and the handoff. Do not add an unverified command to a team runbook.

## 82.2 Conduct the interview before drafting the requirement

Return to the disposable starter repository. Open Claude Code there and invoke `/bmad-agent-pm` in the workshop release. Ask the product manager to use the PRD workflow described in Chapter 23. Give the role the [brief](../code/orderflow/bmad-workshop/_bmad-output/planning-artifacts/brief.md) or paste its reviewed contents. Use the project context from the previous chapter. Keep the implementation out of the first conversation long enough to capture what the storefront needs.

> Interview me about the customer outcome when a basket contains more than one item. Ask one question at a time. For each answer, propose a concrete counterexample. Keep a list of decisions I can make, questions for the warehouse and assumptions that still need evidence. Stop before drafting technical choices or editing the project.

This is a request for an interview. Resist the urge to accept a generated specification on the first turn. The most valuable part of the conversation may be an uncomfortable minute in which nobody knows what “available” means.

### The answer that needs a unit

**Product manager.** How many items can the buyer request?

**Storefront lead.** Fifty.

**Product manager.** Could I buy fifty boxes containing a hundred lamps each?

The lead has been thinking about how many rows fit in a screen. The warehouse has been thinking about how many units it can pick. One number was doing two jobs. The team settles on one through fifty distinct lines. Each line carries an integer quantity between one and a thousand inclusive. One quantity represents units of the named stock keeping unit, abbreviated SKU. A seller offering boxes needs a separate identifier for each sellable pack size.

Now give the role a basket containing two lines for A. The first asks for six hundred and the second asks for five hundred. Merging the lines produces a quantity above the agreed limit. Processing them independently lets the caller evade that limit. The team chooses a simpler rule. Reject repeated SKUs within an order. Record a validation failure even if the store happens to have eleven hundred units available.

Ask who owns normalization. A mobile client might send lowercase letters while another sends uppercase. Silently converting both to uppercase looks helpful until a supplier uses case to distinguish items. The workshop accepts identifiers one through thirty-two characters long, using uppercase ASCII letters, digits and the hyphen. It performs no case folding. Lowercase input violates the request format. A perfectly formed identifier absent from the catalog presents a different problem.

### A shortage and a missing item walk into the same request

The product manager asks which problem the buyer should see if A has no units and Z is unknown. The storefront proposes reporting the first failing line. The warehouse replies that the order of lines can change when a saved basket moves between devices. Two customers could see different messages after submitting the same contents.

Try writing both requests on index cards. Put Z first on one card and A first on the other. Ask the product owner to point to the answer that must be the same. She chooses the lowest failing identifier in the service's agreed order. On these inputs A is checked first, so both requests return a stock conflict for A. Correct A and submit again. The service can now report Z as unknown. We have chosen a single diagnostic per attempt.

This choice has a cost. A user with several bad lines may have to try more than once. The storefront could offer a separate advisory availability preview for convenience. Any later purchase would still need its own definitive check. Stock can change after the preview. Keeping those two observations distinct avoids promising a reservation during product browsing.

### Draw a boundary around the brief

At the end of the interview, ask for a paragraph that the warehouse can sign off. Here is the version Meera brings back.

> A customer submits a basket of distinct sellable items to one storefront. A successful placement records the complete order in a pending payment state and reduces each requested balance by the requested units. An unsuccessful placement caused by invalid or unavailable items leaves no effects from that attempt. The customer can look up an accepted order using its identifier. The service never substitutes another item.

Read the paragraph aloud. Nothing in it gives the storefront permission to retry an order after a lost reply. Nothing says who captures payment. Both questions deserve owners. They do not have to be answered by inventing new runtime behavior during the reservation repair. Record them alongside the brief so that people can see where its authority ends.

## 82.3 Turn the brief into a reviewable PRD

Ask the product manager to draft the functional requirements using the agreed examples. Keep the identifier of a requirement stable even when its wording changes. A reference such as FR-3 is most useful when a reviewer can look up the decision in the revision that governed an earlier change. If the team replaces a requirement with two independent obligations, retain the historical link and explain which new identifiers succeed it.

The following table deliberately includes the wider OrderFlow proposal. An engineer joining in a month should be able to tell which promises are part of this exercise. A roadmap item mentioned on the same page as an implemented rule is remarkably easy to mistake for a capability.

| Identifier | Product obligation | Boundary for the workshop |
| :--- | :--- | :--- |
| FR-1 | Receive one through fifty valid, distinct lines | Quantity and identifier rules apply before reservation |
| FR-2 | Reject absent or inactive items | Treat both as unprocessable when encountered |
| FR-3 | Reserve every requested unit together or decline the order | Central repair in Story 2.2 |
| FR-4 | Move orders through a controlled lifecycle | Only creation in `PENDING_PAYMENT` is supplied |
| FR-5 | Release stock for expired unpaid orders | Future decision, including the race with payment |
| FR-6 | Notify downstream consumers of state changes | Record `OrderCreated` locally, delivery remains open |
| FR-7 | Let customers retrieve their orders | Owner lookup by identifier only, no listing |

A requirement marked partial needs a sentence about the missing part. For FR-6 we can test whether a durable record exists in the same database as the order. We cannot infer that the finance system has seen the event. A downstream team estimating its own release from this table can now ask for the relay and consumer contract instead of treating the local record as a promise of delivery.

### Type the request before choosing an exception

Here is a complete request body for one of the cases. The client supplies quantities and identifiers. It has no say over the available balance or the subject that owns the order.

```json
{
  "lines": [
    {"sku": "B", "quantity": 1},
    {"sku": "A", "quantity": 1}
  ]
}
```

Assume a valid authenticated caller. If A has five and B has zero, both are active and the request has the proper content type, the response is HTTP 409. The problem document identifies B using the `sku` extension. The order of properties in the JSON response is immaterial. The customer should not have to parse a sentence in a particular language to discover the failed item.

Now distinguish the cases that can reach that decision. The following is a working agreement for the service. HTTP supplies a language for expressing outcomes. The mapping from catalog decisions to particular statuses belongs to this contract.

| Request or observation | Expected answer | What a client can reasonably try |
| :--- | :--- | :--- |
| Valid basket with sufficient stock | 201 with identifier and pending status | Save the identifier for lookup |
| Repeated SKU or quantity outside the range | 400 | Correct the request |
| Well-formed SKU absent or inactive | 422 when reached first | Revisit the catalog selection |
| Active SKU with insufficient stock | 409 when reached first | Reconsider quantity or availability |
| Owner reads an existing order | 200 with identifier and status | Present the order state |
| Another customer reads that identifier | 404, as for a missing order | Do not infer whether it exists |

The table assumes a caller that has passed the authentication boundary. An authentication failure belongs to a separate set of examples. The order service should never rely on a caller-supplied owner identifier to decide whose history to search. In the workshop one trusted issuer supplies the subject. A future design accepting several issuers would have to revisit how principals are distinguished. Two issuers can use the same subject text for different people.

### Ask about an ambiguous response

Suppose the server accepts a basket, commits the transaction and then loses the connection before the customer receives the identifier. A customer support agent sees a timeout. Was this a failed placement? The PRD must make room for an unknown outcome from the caller's point of view. An application refusal and a missing response have different meanings.

Avoid writing a blanket statement that every unsuccessful response leaves stock unchanged. An interrupt between commit and delivery defeats that promise. Restrict the guarantee to a refused operation or work rolled back before commit. Capture the unanswered retry question for the brownfield exercise in Chapter 86. Until a mechanism for recognizing a repeated operation exists, a new submission can create another order.

## 82.4 Make the quality requirements earn their place

A reviewer reads “zero oversell” and nods. Meera covers the phrase with her hand and asks the reviewer to draw the final contents of four tables. The difference between a slogan and an invariant becomes clear when the reviewer reaches the second table.

Start with one available unit of A. Twenty independent requests each ask for one. In a controlled test with valid requests, no infrastructure failures, no replenishment and no earlier orders, exactly one order should succeed. Nineteen should receive a stock conflict. The remaining balance should be zero. The winning order should have one line for one unit, and the outbox should contain one creation record. Any accepted order lacking a line is also a failure.

A database constraint preventing negative balances is useful. It cannot establish the whole invariant. Imagine an implementation that writes twenty accepted orders and sets the stock balance to zero once. The number stored in the stock table is legal. Nineteen buyers have still received promises the warehouse cannot keep. Compare the sum of accepted quantities and the ending balance with the starting supply for each SKU.

For a closed experiment in which placement is the only operation, this gives us a simple accounting check. Opening availability equals closing availability plus the quantity on successful orders created during the interval. Apply the check separately to every SKU. Adding different goods together could hide a missing lamp behind a surplus shade. Once restocking, cancellation or expiry enters the system, the accounting equation needs a term for every additional movement.

### A performance target needs a workload

The product proposal includes NFR-1, a target of a 95th percentile placement latency below three hundred milliseconds at two hundred requests per second. Before accepting the target, ask the team to describe the workload. Two hundred independent purchases across a million SKUs and two hundred purchases of the same lamp exercise different queues.

Specify where timing starts and ends, whether the rate describes offered or completed work, how long the run lasts, what happens during warmup, what hardware is available and which background tasks are active. Capture counts of accepted orders, conflicts, invalid requests, timeouts and unexpected failures. A service that refuses almost every request very quickly can look excellent on an aggregate latency graph.

Use two named workloads for planning. In the first, distribute valid baskets across a large catalog with enough inventory for the duration. In the second, deliberately concentrate demand on a small group of items. Choose starting balances that allow some contention to end in acceptance and some in conflict. Measure the response distribution for each class separately. Report any requests that exceeded the observation window. Do not discard them merely because they lack a completed response.

The twenty-client test is a useful challenge to NFR-2, the no-oversell requirement. It cannot verify the performance target. It runs in a test environment with a particular connection pool, schedule and data set. Its value comes from the outcome we inspect after the clients finish. Leave NFR-1 unverified until a representative load experiment exists.

### Keep the rest of the quality register honest

NFR-3 concerns reliable downstream delivery and consumer tolerance of duplicates. Record an example in which a relay sends an event and crashes before recording success. The same event may arrive twice. A local outbox can supply an event identity for a future consumer. Demonstrating the consumer's reaction requires that consumer or an agreed contract test. We have neither in the reservation story.

NFR-4 concerns authenticated access and ownership. Keep one test for customer visibility and another for the issuer integration. An injected test principal is highly useful for the former. It does not demonstrate that an invalid external credential will be refused. NFR-5 concerns exact money and currency handling. Our request does not carry a price. Leave that requirement with the future pricing decision. There is no need to invent currency rounding rules for a quantity of lamps.

## 82.5 Hand the architect a failure history

Start a fresh conversation with `/bmad-agent-architect`. Supply the reviewed PRD, the test context and a short history of the disputed purchase. Ask for alternatives before naming a lock. The [architecture workshop](chapter-24.md) introduced the habit of recording consequences. Here we need one consequence a database engineer can recognize and one a product owner can understand.

> Two transactions can observe the last unit before either records its purchase. Trace the effects on stock, orders, lines and pending events. Compare at least two ways to prevent that outcome in one PostgreSQL database. Include what each approach does when the second item in a basket fails. State any assumptions about competing writers, transaction boundaries and retries. Stop before proposing source edits.

Try the exercise by hand. T1 reads A at one. T2 also reads A at one. T1 calculates zero and creates an order. T2 independently calculates zero and creates a second order. Under a design using unguarded writes of the calculated value, the last write leaves zero. There is no visibly impossible balance. The error emerges only when someone compares promises with supply.

One possible strategy issues a conditional update that decrements a balance only if it is large enough. The application checks how many rows changed. If no row changed, it must establish the appropriate refusal. A missing item, an inactive item and insufficient quantity can otherwise look alike. A basket still needs a transaction around all of its updates. This can be a good design, particularly when the application can express the rule directly in SQL.

A second strategy uses a version on each stock record. A conflicting writer discovers that the observed version is stale. The program must then decide whether to abort or to repeat the operation after obtaining a current view. In a busy sale, repeated work can become expensive. An optimistic conflict also does not by itself establish that the item is out of stock. Someone might have changed the balance in the buyer's favor.

The workshop chooses a third strategy. For each SKU in a deterministic order the service acquires a pessimistic write lock through its repository, checks the item and reserves the requested quantity. The surrounding transaction owns the whole basket. Other writers following the protocol must wait to change a locked row. A later failure can undo work already attempted on earlier items. PostgreSQL's [locking reference](https://www.postgresql.org/docs/16/explicit-locking.html) explains the behavior behind the database side of this choice.

![Two customers compete for the same stock row. One commits and the waiting transaction evaluates the remaining balance.](images/chapter-82/decision.png)

*Figure 82.1 · One possible history under the chosen locking policy. Swapping the customers preserves the business outcome.* [Mermaid source](images/chapter-82/decision.mmd)

### Two baskets in opposite order

Ravi has a question. If the database protects the rows, why bother sorting? Give him two baskets. One contains B followed by A. The other contains A followed by B. If the first transaction locks B and the second locks A, both can reach a point where they hold a lock the other needs. The database may have to abort a participant to break the cycle.

With both baskets processed in ascending identifier order, the first lock requested by each is A. One transaction can proceed to B while the other waits at A. This removes the particular cycle we drew. Other code may acquire different resources before it reaches stock. A maintenance process might lock the same rows in another order. Keep the scope of the claim precise. Every writer touching these items needs to participate in the ordering convention, and operational failures still need handling.

The same sort now performs two jobs. It reduces a class of deadlocks and establishes which failure the buyer sees. Suppose an engineer later replaces the loop with a bulk query. Even if the database continues to lock safely, the application could report failures in another sequence. Preserve a mixed-failure test that submits the same items in reversed input order. Treat the user-visible priority as a product rule, independent of the internal query plan.

### Write the decision record for a future disagreement

Open [ADR-003](../code/orderflow/bmad-workshop/_bmad-output/planning-artifacts/ADR-003.md). The record names the resource, the transaction owner, the order of acquisition and the prevented failure. It also tells the next engineer when to question the design. If buyers routinely wait on a small number of rows, measure lock waits alongside client latency and pool utilization. A queue of waiting transactions can occupy connections that unrelated requests need.

Consider a tempting optimization. Reserve A, release its lock and then try to reserve B in a separate transaction. It shortens the time spent holding the first lock. It also creates a moment when the buyer has consumed A without a completed order. If the program crashes before restoring the balance, a repair process must discover and correct the discrepancy. The original all-or-nothing contract bought us a much simpler explanation of failure. Changing that explanation deserves a new decision record.

Record the limits of the accepted design. It assumes one database with stock and order writes under the same transaction manager. Calls to a payment provider or a remote warehouse cannot join that local transaction merely because Java invokes them inside the method. The service records a delivery intent in the same database. A future delivery process needs a separate agreement about retries and acknowledgments.

### What belongs in architecture.md?

Open the [complete architecture](../code/orderflow/bmad-workshop/_bmad-output/planning-artifacts/architecture.md) beside [ADR-003](../code/orderflow/bmad-workshop/_bmad-output/planning-artifacts/ADR-003.md). Ask two different questions. Where does a new controller belong? Why do we lock stock in sorted order? The first answer lives in the package map. The second needs the alternatives and consequences recorded in the decision. A collection of decisions can leave a new engineer guessing how the system fits together.

Try tracing a particular refusal. A customer requests A and B. A can be supplied. B cannot. Find the stock row lock, the caller that must interpret the result, the transaction interceptor and the advice that returns 409. Ask the architect which of those steps would change if a second transaction manager were introduced. Inspect the actual source for each answer. In this service JPA and JDBC cooperate on one data source. Two independent transactions could turn a correct HTTP refusal into a permanently missing unit of A.

Read the operations section equally carefully. The event table proves that a record can be written locally. A delivery promise needs an external consumer and a recovery experiment. The same separation matters for latency, issuer validation and scheduling. The architecture records what remains to be designed so that a later story cannot inherit a promise by accident.

## 82.6 Give the product owner a story small enough to review

In a fresh session invoke `/bmad-agent-po`. Pass the brief, PRD and architecture decision by explicit path. Ask for an epic map first. The first grouping establishes the service foundation, including schema and identity. The second covers placement and retrieval. The third concerns payment and expiry. The fourth covers delivery to downstream consumers. Keep the latter two in the planning register. The only implementation assignment for the next session is Story 2.2.

> Draft Story 2.2 for a service that already has the placement endpoint, a stock repository, a failing shortage test and a pending event record. Trace it to FR-3, NFR-2 and ADR-003. Include one example that fails after an earlier line was processed and one example in which two or more requests compete. Identify what a reviewer must observe outside the HTTP response.

The [worked story](../code/orderflow/bmad-workshop/_bmad-output/implementation-artifacts/2-2-atomic-stock-reservation.md) uses four criteria. Read each criterion as a claim with a witness. If you cannot name the witness, the developer will have to invent one during implementation.

| Criterion | Controlled situation | Observation that settles the question |
| :--- | :--- | :--- |
| AC1 | A starts at five, customer requests three | One successful order and a closing balance of two |
| AC2 | A starts at five, B at zero, both requested | Conflict for B, A remains five and no partial purchase survives |
| AC3 | Twenty attempts compete for one unit | One acceptance and nineteen stock conflicts, with one unit accounted for |
| AC4 | Persistence fails during creation | No committed reservation, incomplete order or creation event from the attempt |

Ask the product owner why AC4 belongs in a customer story. The buyer cannot inspect an outbox row. A warehouse worker may nevertheless receive a picking instruction after a failed sale if event creation is independent. The persistence assertion gives us an early way to detect that failure before there is a downstream system to observe. It is an engineering witness for a customer obligation.

### Rehearse the evidence before the implementation

Take AC2 and change the starting balance of A from five to zero. The response will still be a conflict. Have we preserved the test? We have lost the reason for choosing the original numbers. A failure at the first item does not exercise recovery after an earlier reservation. Keep both cases if useful, but give each its own name and retain the late refusal.

Now take AC3 and allow any number of successes up to one. A service that refuses everyone passes that version. The controlled case asks for a winner as well as a limit on winners. In a system experiencing database failures a different availability policy might apply. The worksheet assumes a functioning store. Say so, so the reviewer can tell an environmental failure from an oversell.

Finally force a storage failure after some work has occurred. If a test throws before the first database operation, it demonstrates very little about rollback. Locate the point of failure in the fixture and ask which earlier writes would have survived without a shared transaction. Chapter 83 will make that inspection concrete.

## 82.7 Build a handover that survives a fresh session

Use the authored packet below if you are following the book's exact repair. Keep any independent drafts in a separate working area and compare their decisions with these files. Start in the book root and set the destination to the disposable starter from Chapter 81. If your context already points to an approved packet, inspect it before creating another copy.

```powershell
$book = (Get-Location).Path
$service = Join-Path $HOME 'orderflow-workshop/orderflow'
$packet = Join-Path $book 'code/orderflow/bmad-workshop/_bmad-output'
$docs = Join-Path $service '_bmad-output'
if (!(Test-Path "$docs/project-context.md")) { throw 'Complete the context review first' }
$folders = 'planning-artifacts','epic-placement','implementation-artifacts'
foreach ($folder in $folders) {
    if (!(Test-Path "$packet/$folder")) { throw "Missing input $folder" }
    if (Test-Path "$docs/$folder") { throw "Review existing $folder before continuing" }
}
foreach ($folder in $folders) {
    Copy-Item -LiteralPath "$packet/$folder" -Destination "$docs/$folder" -Recurse -ErrorAction Stop
}
Set-Location $service
Get-ChildItem $docs -File -Recurse | Select-Object FullName, Length
git status --short
```

Read the packet as a reviewer who was absent from the interview. Check that the single diagnostic rule agrees with the architecture and that the story asks for the right conflict. Confirm that existing tests and the initial migration remain protected. If a draft promises stock release after fifteen minutes, find the corresponding implementation assignment. An absent assignment is acceptable only when the draft clearly identifies the behavior as future work.

A useful readiness decision can fit on a small card. Name the story, revision, open questions, evidence expected and person authorized to accept the change. For this exercise a reasonable decision is to proceed with the reservation repair, defer the performance claim and block any announcement of reliable external delivery. Different outcomes for those decisions prevent the team from interpreting a single green label as approval for the whole roadmap.

### Walk one epic through the product owner’s queue

Read the [four-epic map](../code/orderflow/bmad-workshop/_bmad-output/planning-artifacts/epics.md). E1 gives the team a foundation. E2 makes a basket purchasable. E3 deals with payment, dispatch and expiry. E4 records and eventually delivers events. The thirteen stories describe the wider product. Only the reservation repair is the assignment in this workshop. Notice that part of 4.1 already exists. We need a real last write to demonstrate that an outbox failure cannot leave a committed purchase behind.

In a fresh Claude Code session invoke `/bmad-agent-po`. Ask for a read-only comparison before agreeing to any ticket changes.

> Inspect _bmad-output/planning-artifacts/prd.md, architecture.md and epics.md in that folder. Read _bmad-output/epic-placement/epic-placement.md and its tickets directory. Which two entries remain in E2? Map each requirement to its owner. Explain why the listing story needs a decision about time. Leave files and status unchanged.

The [local ticket file](../code/orderflow/bmad-workshop/_bmad-output/epic-placement/tickets/tickets.toml) starts at entry 2. Story 2.1 is already supplied in the starter. The number 2 within the placement epic is our Story 2.2. Its [refined ticket](../code/orderflow/bmad-workshop/_bmad-output/epic-placement/tickets/story-reserve-all.md) points to the approved architecture and four worked examples. Entry 3 depends on entry 2. It also asks how to sort purchases when two timestamps tie. Open V1 and look for the creation time. The missing column explains why a list query would exceed the repair boundary.

For the live route use the reviewed BMAD 7.2.1 installation and Python 3.11 or later. From the extracted book root run the following initial-state check. In the standalone workshop use the command in its README instead. Skip this tool check if you are reviewing the documents without an installation.

```powershell
$book = (Get-Location).Path
$service = Join-Path $HOME 'orderflow-workshop/orderflow'
$tool = Join-Path $service '_bmad/method/scripts/tickets.py'
$check = Join-Path $book 'code/orderflow/bmad-workshop/inspect-epic.ps1'
pwsh -NoProfile -File $check -Tool $tool -Project $service
if ($LASTEXITCODE) { throw 'Inspect ticket coverage and dependencies' }
```

The [checker](../code/orderflow/bmad-workshop/inspect-epic.ps1) asks the installed ticket tool for `trace` and `next`. It requires exactly REQ-01 through REQ-04, a clean mapping, entry 2 ready to start and entry 3 waiting for it. During development an earlier draft returned a clean trace with an empty list of declared requirements. The headings looked fine to a human. The tool had missed the identifiers. Checking the actual list caught the mistake.

Compare the [readiness decision](../code/orderflow/bmad-workshop/_bmad-output/planning-artifacts/readiness.md) with the [opening sprint snapshot](../code/orderflow/bmad-workshop/_bmad-output/implementation-artifacts/sprint-status.yaml). The snapshot uses the course vocabulary. The ticket tool can show a backlog item in its ready-to-start list. The two descriptions answer different questions. Use the configured store for live state. Treat the YAML as a dated classroom view and avoid editing it in parallel with an active tracker.

### The question to ask before signing

Ravi offers a shorter criterion. “When creation fails, restore the stock.” Ask him what happens if another buyer attempts a purchase between the decrement and the restoration. A separate compensating action could satisfy the sentence eventually and still refuse a buyer during the gap. A process failure might leave the compensating action waiting indefinitely.

Meera changes the wording. “The failed request must leave no committed deduction and no committed purchase records from that attempt.” Other transactions may have to wait while the decision is in progress. They should never have to interpret a committed partial purchase or a temporary deduction awaiting a later business repair. That wording gives the architect a reason to keep the transaction intact. It also gives the reviewer a reason to challenge a proposed second transaction even if the final balances happen to agree by the time a slow test reads them.

### Exercise · A second storefront joins

A second storefront wants to send identifiers in lowercase and asks the service to fold them to uppercase automatically. It promises never to mix cases in a basket. Which files in the reviewed packet would you reopen?

Start with the request grammar and duplicate rule. Decide whether `a` and `A` identify the same sellable item, and whether two such lines should be merged or rejected. Check the catalog for existing collisions before promising a conversion. Decide which form appears in diagnostics and whether the sort happens before or after normalization. Then revisit the architecture record, since the locking convention depends on every writer agreeing about the identity and order of the affected rows.

One plausible response is to retain the existing contract and require the new storefront to translate its own identifiers using a reviewed mapping. Another is to version the API and accept a broader identifier set after a catalog migration. Either choice is larger than the current repair. Write a refusal to expand Story 2.2 that explains which decision would have to change. This is a useful test of whether the team understands why it drew the boundary.

**Takeaway.** The most consequential result of the interview is easy to overlook. We know that a failed attempt to buy a lamp and a shade must leave the lamp available, even if the service processed it first. We can identify the transaction that should protect it and the observation that would expose a violation. A developer entering the next session can now make a very small edit and still carry a substantial piece of reasoning into review.

[← Chapter 81](chapter-81.md) · [Contents](contents.md) · [Chapter 83 →](chapter-83.md)
