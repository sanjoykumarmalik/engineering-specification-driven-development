# Chapter 83 · Implementing Spring Boot Features with Claude Code

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVII · Specification-Driven Development with Spring Boot

[← Chapter 82](chapter-82.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-83/README.md) · [Chapter 84 →](chapter-84.md)

## 83.1 What would persuade you to merge one line?

Ravi reads the failing test and finds the defect before his coffee cools. The stock operation returns a Boolean. Its caller ignores the answer. He could type the repair in less time than it takes to open Claude Code. Why involve an assistant?

Meera gives him the question she expects at the next review. “If the second item is unavailable, who puts the first one back?” Ravi starts to answer that Spring handles it. Then he notices that the application uses a JPA entity for stock and direct JDBC statements for order records. The first stock change might still be in memory. Some SQL statements might already have run. The person reviewing this change will need more than the name of a framework.

The useful assignment for the assistant is to trace the effect of that one line across several boundaries. The engineer will protect the examples, run independent checks and judge the explanation. By the time we finish, you should be able to explain how a returned value becomes an HTTP conflict, why a previous reservation does not survive, which facts the tests actually establish and which facts require a different experiment.

If you are following without an assistant account, perform the same investigation in VS Code. Write an answer to each prompt before reading the next section. The [review worksheet](../code/chapter-83/review.md) gives you a place to record evidence. The supplied repair is small enough to apply by hand. That is deliberate. It leaves room to examine the reasoning that should accompany it.

## 83.2 Establish a review boundary before the edit

Open the disposable starter from Chapter 81. The reviewed packet should now be under `_bmad-output`. Begin the following session in the extracted book root. Keep the reference copy outside the workspace opened for the assistant. In particular, never give the assistant a task that can be satisfied by copying an entire project over the starter.

```powershell
$ErrorActionPreference = 'Stop'
$book = (Get-Location).Path
$service = Join-Path $HOME 'orderflow-workshop/orderflow'
$docs = Join-Path $service '_bmad-output'
$path = 'src/main/java/com/example/orderflow/application/OrderService.java'
Set-Location $service
foreach ($leaf in 'project-context.md','planning-artifacts/brief.md','planning-artifacts/prd.md',
    'planning-artifacts/architecture.md','planning-artifacts/ADR-003.md','planning-artifacts/epics.md',
    'planning-artifacts/readiness.md','epic-placement/epic-placement.md','epic-placement/tickets/tickets.toml',
    'epic-placement/tickets/story-reserve-all.md','implementation-artifacts/sprint-status.yaml',
    'implementation-artifacts/2-2-atomic-stock-reservation.md') {
    if (!(Test-Path "$docs/$leaf")) { throw "Missing $leaf" }
}
Get-Content "$docs/implementation-artifacts/2-2-atomic-stock-reservation.md"
git status --short
git diff -- pom.xml src
git diff --cached --stat
```

Review any earlier setup changes first. Commit the reviewed context and planning files separately from the business repair. If you maintain method configuration in Git, settle those changes according to the project's policy. The next commands assume no unrelated staged work. Check that the filenames below are the documents you intend to record.

```powershell
git add -- _bmad-output/project-context.md _bmad-output/planning-artifacts _bmad-output/epic-placement _bmad-output/implementation-artifacts
git diff --cached --name-only
```

```powershell
git commit -m "Record the approved boundary for Story 2.2"
if ($LASTEXITCODE -ne 0) { throw 'Review the planning revision' }
$base = git rev-parse HEAD
git diff --exit-code $base -- pom.xml src _bmad-output
if ($LASTEXITCODE -ne 0) { throw 'Reconcile baseline changes first' }
git ls-files -- $path
git ls-files --others --exclude-standard
```

If the packet was already committed, skip the duplicate commit and set `$base` to the reviewed revision. Compare the tracked files and the untracked inventory. Git can show you changes to a tracked test. An additional untracked source file could also participate in the build. Review both. Keep the baseline revision outside the assistant's text response so that you can recover it after a new commit or a fresh conversation.

Why use a real revision for a classroom exercise? A developer can show a clean working tree after committing a broad change. A comparison with the earlier known revision exposes that change even when the latest status is empty. It also lets you identify which version of the story governed the experiment. The person reviewing tomorrow can begin with the same question you had today.

### Run a single witness

From the service root, ask Maven to run the method named `ac2RollsBack`. Quoting the property keeps PowerShell from interpreting characters that belong to Maven. Use the same database route that passed in the reference. If you selected the container profile, add `-Pcontainers` to each Maven invocation in this chapter.

```powershell
mvn "-Dtest=OrderFlowTest#ac2RollsBack" test
$before = $LASTEXITCODE
Get-ChildItem ./target/surefire-reports -Filter '*OrderFlowTest.txt' | Get-Content
if ($before -eq 0) { throw 'Expected the shortage case to fail on the starter' }
```

The request asks for one A and one B. The fixture gives A five available units and B none. Both are active. The test expects a conflict. The starter accepts the request. Find the assertion comparing the expected 409 with the observed 201. If you see a database startup failure or no selected tests, stop here. Neither observation reproduces the incident.

Pay attention to the order of assertions. The test asks for a conflict before it reads back the balance. A failure at that first expectation can prevent the later assertions from running. It would be misleading to claim that this particular failed test measured the resulting balance. You can predict the balance by inspecting the code. Keep that prediction separate from anything the test actually observed.

### From ready to in progress

The [story file](../code/orderflow/bmad-workshop/_bmad-output/implementation-artifacts/2-2-atomic-stock-reservation.md) is the working agreement. Open its task list beside the [test methods](../code/orderflow/bmad-workshop/src/test/java/com/example/orderflow/OrderFlowTest.java). The failure already exists in the starter. Reproduce it before asking the developer to write code. When working from an empty service, write the AC2 example first and ensure the failure describes the business defect before proceeding.

For a live ticket, ask the product owner to identify the selected entry and confirm its prerequisites. Separately authorize starting the ticket. Review the generated plan and commit any approved bookkeeping before capturing the implementation baseline. If that changed your revision, repeat the baseline check in Section 83.2. In the manual exercise keep progress notes outside the working tree. This separation lets the one-file check distinguish implementation work from tracker updates.

## 83.3 Ask Claude Code for an investigation

Launch Claude Code from the service directory after reviewing the workspace instructions and active permissions. For the first pass use a session restricted to inspection. Keep permission to execute build scripts, write files, access external services and make commits under your control. A request written in natural language expresses intent. Enforce the boundary using the tools and environment available to you.

```powershell
Set-Location $service
claude
```

Give the session a question with an observable stop point. Include the measured assertion. Ask the assistant to distinguish an inference from something it has observed.

> Read _bmad-output/project-context.md, _bmad-output/implementation-artifacts/2-2-atomic-stock-reservation.md and _bmad-output/planning-artifacts/ADR-003.md. The focused AC2 test expected 409 and received 201. Trace that request through the checked-in starter. Locate the earliest ignored result, show what happens to A before B is inspected, and identify the boundary that can undo the attempted reservation. Give file and method names. List a competing explanation and one observation that rules it out. Stop with a proposed change and verification plan. Make no edits.

A useful response should lead you to a handful of files. Open them independently. The following tour follows the supplied source. It is an explanation you can check, independent of the words an assistant happens to choose.

### Begin at the web boundary

Find [OrderController](../code/orderflow/starter/src/main/java/com/example/orderflow/api/OrderController.java). The incoming request has a list of lines. The request record requires a list of one through fifty entries. Its element annotations reject nulls and ask for validation of the line values. A test sending an invalid quantity takes a different path from the perfectly valid request for unavailable B.

The authenticated principal supplies a subject. A blank subject cannot identify the owner. The controller calls the application service with the owner and the validated list. On a normal return the creation method supplies the created status. This gives us a hypothesis about the unexpected 201. Perhaps the service completed normally in a situation that should have prevented a result.

An alternative is a mistaken error translation. Find [OrderAdvice](../code/orderflow/starter/src/main/java/com/example/orderflow/api/OrderAdvice.java) and read the mapping for `SHORTAGE`. It selects a conflict and adds the failing SKU to the problem details. Inspect the call site to discover whether that mapping has any opportunity to run. An otherwise correct exception handler cannot recover an error that nobody reported.

### Follow the sorted basket

Open [OrderService](../code/orderflow/starter/src/main/java/com/example/orderflow/application/OrderService.java). The placement method first builds a `TreeMap` keyed by SKU. Inserting a key that already had a line produces the previous value. The service rejects a duplicate before it begins the stock loop. This matters even if the repeated item has plenty of inventory. Duplicate detection is part of the request contract.

Iteration over the values follows key order. The service retrieves a locked stock record and requires an active item. Failure to obtain a usable record raises a catalog refusal. Find [Stock](../code/orderflow/starter/src/main/java/com/example/orderflow/persistence/Stock.java) and read the reservation method. A positive quantity greater than the available balance produces a false result. A successful reservation changes the balance and returns true.

Trace AC2 on paper. The first item has five units. Reserving one changes the managed value to four. The second item has none. Its reservation method leaves its value at zero and returns false. The starter discards that result. Execution falls through to order creation. It builds a pending order, appends all requested lines and records an event. The normal return makes the HTTP result entirely understandable.

Here is the key observation. The stock class already knows it could not supply B. The web layer already knows how to express a shortage. The missing connection is the decision in the service. Editing the stock decrement, creating a new response type or adding an exception handler would spread a local repair into unrelated components.

### Account for the two forms of persistence

Read [OrderStore](../code/orderflow/starter/src/main/java/com/example/orderflow/persistence/OrderStore.java). Its append operation writes the order, its individual lines and the local creation event through `JdbcTemplate`. The stock record, by contrast, is a managed JPA entity. Changes to it can be detected and flushed by the persistence provider. A call to an explicit save method is not required for every change to a managed object in this transaction.

A junior reviewer might ask why the service does not increment A manually when B fails. Imagine the application has already flushed the updated value to the database. Rolling back the transaction can undo the uncommitted change. If the update has yet to be flushed, rolling back prevents the successful commit that would have made it durable. In either case the reviewer's concern is the resulting database state. A Java object encountered inside a failed transaction is a poor witness for that state.

This explanation depends on the transaction manager and resource participation. In this project the JPA work and JDBC operations use the same configured database and participate in the application transaction. An independently opened connection in autocommit mode would invalidate the reasoning. A second data source could also change the answer. The AC4 experiment later in this chapter challenges exactly the kind of mistake that class names alone cannot reveal.

![The service decides whether to append an order or signal a refusal. Both shortage and persistence failure cross the transaction boundary.](images/chapter-83/decision.png)

*Figure 83.1 · Look for the point where the transaction learns that work must stop.* [Mermaid source](images/chapter-83/decision.mmd)

## 83.4 Turn the investigation into an authorized change

Before permitting edits, review the plan. It should name the placement method, preserve the ordering rule, reuse the existing refusal and list checks for the previously failing case and surrounding behavior. If the assistant asks to change the test, ask which approved requirement changed. If it asks to disable security for the exercise, show it the test's supplied identity. A smaller task often emerges once the assistant has read the right fixture.

In the checked BMAD installation the build workflow can be invoked with `/bmad-build`. Chapter 25 introduced the story handover. Read the installed workflow and its configured review and commit behavior before invoking it. Use the following brief with the workflow if its actions fit the agreed permissions. If the workflow requires additional writes, stop and review those operations or use a narrowly scoped Claude Code editing session instead.

> Implement only Story 2.2 in _bmad-output/implementation-artifacts/2-2-atomic-stock-reservation.md. Use the existing result of Stock.reserve in OrderService.place. Preserve the current sort order, existing error type and transaction boundary. The only permitted source change is src/main/java/com/example/orderflow/application/OrderService.java. Leave tests, build files, migrations, project instructions and the planning packet unchanged. Do not commit. Ask before executing commands. Report the exact edit, which criterion it addresses and anything you could not verify.

The file limit belongs to this particular repair. In a greenfield story without an approved test, you would first need to create the test and have someone review the expected outcome. Here the example already exists, and preserving it gives us a useful independent comparison. A workflow that normally updates a status document needs a separate decision about that write.

### Read the complete implementation

Here is the completed service. Compare it with your local candidate. The [complete Maven project](../code/orderflow/completed/pom.xml) contains the collaborators and tests. If you are working manually, use the full class below in the existing package or copy the corresponding reviewed file using the next block. Choose one approach.

```java
package com.example.orderflow.application;
import com.example.orderflow.model.*;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.orderflow.persistence.*;
import static com.example.orderflow.application.Refusal.Reason.*;

@Service
public class OrderService {
    private final StockRepository stock;
    private final OrderStore orders;

    public OrderService(StockRepository stock, OrderStore orders) {
        this.stock = stock;
        this.orders = orders;
    }

    @Transactional
    public OrderView place(String owner, List<Line> lines) {
        var sorted = new TreeMap<String, Line>();
        for (Line line : lines) {
            if (sorted.put(line.sku(), line) != null) throw new Refusal(DUPLICATE, line.sku());
        }
        for (Line line : sorted.values()) {
            String sku = line.sku();
            Stock item = stock.lockBySku(sku).filter(Stock::active)
                    .orElseThrow(() -> new Refusal(UNKNOWN, sku));
            if (!item.reserve(line.quantity())) throw new Refusal(SHORTAGE, sku);
        }
        OrderView order = new OrderView(UUID.randomUUID(), "PENDING_PAYMENT");
        orders.append(owner, order, lines);
        return order;
    }

    @Transactional(readOnly = true)
    public OrderView read(String owner, UUID id) {
        return orders.find(owner, id).orElseThrow(() -> new Refusal(MISSING, null));
    }
}
```

For the manual path only, the following operation guards against overwriting a pending edit. Use it in the disposable copy, with the recorded baseline still in scope. Skip it if Claude Code or a person has already edited the service.

```powershell
Set-Location $service
git diff --exit-code $base -- $path
if ($LASTEXITCODE -ne 0) { throw 'An edit exists. Review it instead of replacing it.' }
Copy-Item -LiteralPath "$book/code/orderflow/completed/$path" -Destination $path
git diff $base -- $path
```

The repaired branch throws an unchecked `Refusal` for a shortage. That exception leaves the transactional method. Under the standard rollback rules used here, the transaction rolls back before the web advice translates the refusal to a conflict. Read Spring's [transaction annotation guidance](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) and [rollback rules](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html) when adapting the pattern. Custom rollback rules or different exception types can change the outcome.

Imagine catching the refusal inside the service and returning a special value to the controller. The controller might still send a 409. The surrounding transaction could nevertheless see a normal return and commit the earlier change to A. This is why we inspect both the status and the persisted balance. Another tempting change is moving the transaction annotation onto a helper called from within the same object. In the usual proxy arrangement, an internal call does not pass back through the proxy to start the newly annotated transaction.

The controller in this application receives a Spring-managed service. Follow the injected collaboration rather than constructing a service with `new` in a test that claims to demonstrate rollback. A manually constructed instance may be perfectly useful for checking a branch. It will not acquire the transaction behavior simply because the annotation appears in the source.

## 83.5 Review the change before running it

Ravi asks Claude Code to summarize its work. The answer mentions one file, one corrected branch and three passing tests. Meera asks to see the diff. The discrepancy in this imagined review is subtle. The assistant has also set a local Maven option that changes how the build runs. The Java diff is exactly what she expected. The execution environment is no longer the one she recorded.

You can reduce that risk by reviewing changed files and executing the test from a known environment. The following commands compare tracked paths against the saved revision, check the expected source path and display additional files. Review untracked and ignored locations separately, especially build settings, scripts and generated resources. If there is unexplained configuration or execution history, reproduce the candidate in a clean disposable copy on an independently controlled runner.

```powershell
Set-Location $service
git status --short
git diff --check $base
if ($LASTEXITCODE -ne 0) { throw 'Inspect patch errors' }
$changed = @(git diff --name-only $base --)
if ($LASTEXITCODE -ne 0) { throw 'Could not enumerate tracked changes' }
if ($changed.Count -ne 1 -or $changed[0] -ne $path) {
    throw 'Candidate exceeds the single tracked path or is missing'
}
git diff $base -- $path
git ls-files --others --exclude-standard
git status --short --ignored
```

A single allowed path can contain an arbitrary number of changes. Read the entire diff. For this repair you should find a check around the existing reservation call. Look for a second reservation call, a fallback that drops an item, a new catch block or an alteration to the owner lookup. Any of those would warrant a conversation before running the candidate.

For a stronger comparison, copy the original starter from the book to a new directory and transfer only the reviewed service file. Make sure the book copy is the trusted baseline you started with. Run the checks there. The fresh copy excludes unrelated generated files in the working tree. The Maven installation, local cache, environment and machine are still shared. This is a classroom comparison. Production acceptance needs a separately controlled build environment.

```powershell
$audit = Join-Path $HOME ('orderflow-review-' + [guid]::NewGuid().ToString('N'))
Copy-Item -LiteralPath "$book/code/orderflow/starter" -Destination $audit -Recurse
Copy-Item -LiteralPath "$service/$path" -Destination "$audit/$path"
Set-Location $audit
mvn "-Dtest=OrderFlowTest#ac2RollsBack" test
if ($LASTEXITCODE -ne 0) { throw 'The original refusal still fails' }
mvn clean verify
if ($LASTEXITCODE -ne 0) { throw 'Review the complete suite' }
Get-ChildItem ./target/surefire-reports -Filter '*.txt' | Get-Content
```

Keep the test reports with the candidate under review until the reviewer records the outcome. The focused check was useful for quick feedback. The clean verification run recreates output, so record anything you need from the first run before cleaning. Inspect test names, failures, errors and skips in the project reports. A build summary alone makes poor evidence for a specific behavior.

## 83.6 Read the four tests as experiments

Open [OrderFlowTest](../code/orderflow/completed/src/test/java/com/example/orderflow/OrderFlowTest.java) in the reference. The fixture starts a test database and supplies connection properties to Spring. It uses MockMvc to exercise the application through Spring's web machinery. It supplies a test identity for a customer called Maya. The setup clears the relevant tables and inserts a small inventory before each test. The schema changes and cleanup belong exclusively in this disposable test database.

The test class mixes different kinds of evidence. Some assertions concern HTTP behavior, others inspect committed records and one intentionally breaks an insert. Read one method at a time. For each, ask what a broken implementation could do and still pass. That question will help you decide when another test is worth its maintenance cost.

### AC1 · Look beyond the response

The successful case places three units of A against an opening balance of five. It requires a created response and an order awaiting payment. It reads the identifier from that response, checks the remaining quantity and looks for matching records. A join links the order line and the outbox entry to the identifier the customer received.

Why bother with a join when we have already counted the rows? Row counts can be correct while the relationships are wrong. A service could accidentally return a newly generated identifier different from the one stored. The database could contain one internally consistent purchase and the buyer could still be unable to find it. Comparing the response identifier with the database connects those two observations.

There is a detail worth remembering when extending the test. The count helper uses the same expected number for orders, lines and events. That works for the single-line successes and complete refusals in this suite. A successful two-line basket needs one order, two lines and one event. Copying that helper blindly into a new test would turn a correct implementation into an apparent failure. Derive each count from the business situation.

### AC2 · Refuse late enough to reveal a leak

The second case arranges the first item so it can succeed. That looks trivial until you remove it. With only B in the request, even a service that commits each successful line separately might pass. The two-item example gives the incorrect design something to lose.

After the repair, check the conflict, the problem media type and the identity of B. The test then verifies five remaining units of A and no order, line or outbox record from the attempt. The test method does not wrap these statements in a transaction that would automatically undo the whole scenario at the end. That helps us examine what the service left behind when the request completed.

Now think like someone trying to disprove the result. Could the application always reject a two-line order and pass this particular test? It could, if it also identified B correctly in this example. The suite needs positive examples as well as refusals. Later in this chapter you will design a positive two-line case without changing the protected suite during the current repair.

### AC3 · Compete for the last unit

The third case changes A to one available unit. A fixed pool of twenty workers waits at a barrier. Each submits a separate request for one A. The barrier makes the workers eligible to proceed together. It cannot force the operating system, servlet machinery or connection pool to schedule every operation at the same instant. Read the assertion as a check on the resulting history.

The test gathers the responses and counts the statuses. Exactly one should be 201 and nineteen should be 409. It then checks the remaining balance and persisted counts. The winning worker's identity is immaterial. A particular execution can serialize most of the work and still produce the required result. The example is useful precisely because it is paired with an inspection of the lock acquisition and the transaction boundary.

All twenty attempts in this fixture use the same test subject. They represent twenty submissions. The service has no operation key telling it that two submissions represent the same intended purchase. If the starting balance were twenty, accepting all twenty could be correct under this contract. This distinction becomes important as soon as someone describes the exercise as a duplicate submission test.

A timeout in this test deserves investigation. The machine may lack capacity, a connection pool may constrain progress, a query may be waiting on a lock, or a worker may have failed before reaching the barrier. Inspect the first cause and collect thread or database evidence in a controlled environment. Extending the timeout without understanding the wait can hide a genuine problem. Counting a timeout as an ordinary stock refusal would change the contract.

### AC4 · Fail after the order has started to exist

The fourth test is my favorite demonstration to give a skeptical reviewer. It adds a temporary constraint to the disposable outbox table that rejects an insert. The order store attempts to write the purchase and its lines before the event. The last write now fails. A superficial implementation might already have committed the first two.

The test checks the exception chain and looks for the named injected constraint. This detail protects the experiment from passing because of an unrelated exception. It reads back the opening balance and verifies that no purchase, line or event survived. A cleanup block drops the temporary constraint. The exercise assumes exclusive control over that test database. Running unrelated tests concurrently against the same schema could produce misleading failures.

Notice what AC4 leaves undecided. The test observes an exception from the web test harness. It does not promise that a real gateway will produce a specific error body or that the client can retry safely. A production contract for infrastructure failures needs separate examples, including a failure after commit but before the client receives a response. We can approve the rollback behavior without claiming to have settled that client policy.

| Evidence | Strongest justified conclusion | Remaining question |
| :--- | :--- | :--- |
| AC1 | One accepted line connects to its creation record | What happens with two successful lines? |
| AC2 | An unavailable second item leaves no committed partial purchase in this case | Are other refusal paths covered? |
| AC3 | This contention run allocated the single unit once | What happens under sustained load or a different writer? |
| AC4 | The injected outbox failure undid earlier work | What does a remote caller see during infrastructure failure? |

## 83.7 Inspect the neighbors of the change

A developer asks why the full build needs to run after a one-line fix. Read the catalog test. The fixture includes inactive C and excludes Z. Each should produce an unprocessable response. A mixed request supplies Z before B. The sorted rule puts B first. The service must return a stock conflict for B even though the caller listed an unknown item first.

The starter could therefore fail in a test whose name mentions the catalog, although the defect concerns stock. In the broken branch the program ignores the shortage and continues to Z. The subsequent unknown-item refusal is reasonable in isolation. It is the wrong first answer to this basket. A failure list organized by class names can make a single missing decision look like several independent defects.

Read the ownership test next. Maya creates an order and retrieves it. Ravi uses the same identifier and receives the same status he would receive for an absent identifier. The repository query includes the owner in its predicate. That is a useful observation about the service path, especially when a code generator suggests replacing a specialized lookup with a generic identifier search.

The authentication setup deserves a separate note. The fixture supplies a JWT principal through test support and replaces the decoder with a test double. The unauthenticated examples demonstrate behavior for requests without credentials. These tests do not challenge a genuine signed token, issuer configuration or audience verification. Do not put “identity integration verified” in a release note based on them. Plan a controlled integration check against the intended test issuer.

Finally inspect the validation examples and the architecture test. The validation exercise includes malformed quantities, repeated identifiers and a list exceeding the size limit. The architecture check guards a package dependency. Those checks should continue to pass without any edits to their expectations. An assistant that reports all validation behavior as proven should be asked to name the positive boundary examples it actually ran.

## 83.8 Give a fresh reviewer a different job

Start a separate review session in the working copy. In the checked BMAD release you can inspect the installed `/bmad-code-review` workflow first. Give the reviewer read access to the approved story, the original revision, the diff and sanitized test results. Keep the implementer's explanation out of the first pass. Ask for a counterexample instead of a confidence score.

> Review the candidate against Story 2.2. Trace one successful basket, one late refusal and one failure during event recording. Look for a way to commit stock without an order or to accept an order without stock. Separate findings supported by source from gaps in test coverage. For every claim, identify a method or a concrete input. Do not edit files, commit changes or approve the release.

A good review can find an important missing example without identifying an actual defect. Treat those conclusions differently. If the reviewer demonstrates that the repair accepts an unavailable line, return it to development. If the reviewer observes that every successful fixture has one line, record a coverage improvement and assess whether it should block this change. The decision belongs to the accountable engineer.

### Exercise · Design the positive case

Give B two available units and keep A at five. Ask for both B units and three A units, listing B first. Predict the final records before writing code. You should expect A at two and B at zero. One pending order belongs to the authenticated subject. It contains two lines with the original quantities. Exactly one creation event belongs to that order. Reading the identifier as a different customer should reveal no order.

What mistake would the example expose? An implementation might reserve only the first item, record a single line, produce an event for every line or reject a quantity equal to the remaining supply. The example makes each mistake observable. The [follow-up exercise](../code/chapter-83/two-lines.md) supplies a complete additional test class for a separate review copy. Leave the original approval run untouched. Decide with the reviewer whether to adopt the new test permanently.

### Why three failures came from one omission

Run the supplied starter before editing. In the recorded native PostgreSQL run, ac2RollsBack returned 201 instead of 409. In ac3LastUnit all twenty purchases received a successful result, although only the first could subtract the last available unit. The third failure took longer to explain. The mixed catalog example returned 422. At first sight that sounds reasonable because the basket includes an unknown item.

Write the sorted keys on a piece of paper. B is already short when the service asks about it. The starter ignores that refusal and reaches Z, where the lookup throws a different exception. Fixing the first decision makes the second error disappear from the response. Z is still unknown. The customer now sees the first failure according to the agreed order of inspection.

Ask the reviewer whether the client could inadvertently depend on the old precedence. If so, put the change in the release notes and include an example with the request lines reversed. Your earlier diagnosis now explains a visible API change that might otherwise surprise the storefront team.

### Close the story, with limits

Return to Maya's question. Who puts the first item back? In the repaired path, the application lets the shortage escape the operation that owns the transaction. There is no later employee, scheduled job or compensating request responsible for returning a committed deduction. The first reservation never becomes a committed sale. The outbox failure experiment gives us a second reason to trust the boundary.

Record the baseline, changed file, profile, observed results and unresolved checks. A repair can be accepted for this exercise while live identity verification, performance, external delivery and retry behavior remain open. Preserve that distinction in the handover. The next engineer should be able to reconstruct the decision without asking Claude Code to remember it.

**Takeaway.** One line required a product decision, a transaction explanation and several observations. The most reusable part of the work is the review question that started it. In Chapter 84 we will teach BMAD to bring that question back when the next Spring Boot story arrives.

## 83.9 Close the story without closing the epic

Compare the independent result with the [reference review](../code/orderflow/bmad-workshop/_bmad-output/implementation-artifacts/review-2-2.md). The starter accepted a short basket, accepted twenty orders for the last unit and let a later missing SKU conceal an earlier shortage. The same missing decision caused all three failures. Restoring a single branch fixes them together. An engineer who changed only the HTTP status would still have to account for the missing stock.

| Handoff | Evidence required before moving on | Decision owner |
| :--- | :--- | :--- |
| Ready to start | Refined ticket, four criteria, known transaction and failing baseline | Product owner |
| In progress | One approved service path and a reproducible AC2 failure | Developer |
| Review | One-file diff, clean build, nine named results and limitations | Independent reviewer |
| Done for this exercise | Reviewer accepts the results and records the revision and remaining work | Team’s designated approver |

Ask `/bmad-code-review` to examine the proposed change against the story, especially AC4. Treat a finding as a question to investigate. If the reviewer cannot tie the result to the candidate revision, rebuild it. After the implementation comparison, record the accepted decision separately in the configured store. In a manual rehearsal copy the sprint snapshot to your notes and advance only the row for Story 2.2. The sample script never marks a ticket done.

A release manager asks whether the order epic can now close. Show the missing creation timestamp and the open paging decision in entry 3. The customer can fetch one purchase by identifier. They still cannot page through their history. A truthful answer is that the atomic reservation story is complete for this exercise and E2 still has work.

[← Chapter 82](chapter-82.md) · [Contents](contents.md) · [Chapter 84 →](chapter-84.md)
