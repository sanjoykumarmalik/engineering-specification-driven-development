# Chapter 85 · Specification-Driven Testing and Architecture Enforcement

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVII · Specification-Driven Development with Spring Boot

[← Chapter 84](chapter-84.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-85/README.md) · [Chapter 86 →](chapter-86.md)

## 85.1 Five units before, four units after

Ravi has a bug report and a screenshot. The screenshot shows a conflict response for a basket containing two products. The warehouse had no stock of the second product. Nobody objects to the response. The bug report asks a harder question. Where did the first product go?

The support engineer saw five units of A before submitting the basket and four after receiving the conflict. Ravi can imagine at least three histories that fit. The rejected request committed an early decrement. A different buyer placed a legitimate order while the support engineer refreshed the page. Or the page showed an old count and the request had nothing to do with the change.

A screenshot cannot distinguish those histories. A smaller experiment can. Give the request a database of its own, start from a committed quantity of five, allow no competing writes and read the quantity after the service returns. Repeat the same request with the second line available. A test that always sees five may be observing a disconnected database.

This chapter turns the questions from the reservation review into executable checks. You will examine a successful order, a rejection after an earlier line, twenty buyers competing for one unit and a failure at the final outbox write. Then you will deliberately introduce a forbidden Java dependency and require the architecture test to identify it. Those experiments protect different promises. A reliable review needs to know which promise each experiment can break.

### The question behind every assertion

When someone proposes a test, ask what an incorrect program would have to do to pass it. A test checking only a 201 response accepts a program that never saves an order. A test checking only a new row accepts a program that exposes another customer's order. A test checking only that stock never becomes negative accepts the starter from Chapter 83.

The most useful assertion is often the one that closes an alternative explanation. A result ID connects a response to a stored line. An independent stock read distinguishes a refused purchase from a partially accepted one. A deliberately induced failure distinguishes a real rollback test from a test that returned before any write was attempted.

### Turn risk into a test assignment

The test architect’s first question is which failure would hurt a buyer even if the API returned a perfectly formatted response. For OrderFlow the answer includes overselling, silently accepting a partial basket and losing a creation record. Pair each risk with an experiment. Use the [test map](../code/chapter-89/coverage.csv) to find the method and inspect its assertions before accepting the mapping.

| Risk | Test level and evidence | Remaining question |
| :--- | :--- | :--- |
| Two buyers receive the last unit | Concurrent requests with real PostgreSQL and a final stock count | How does the pool behave under sustained load? |
| The second line fails after the first was reserved | MockMvc plus committed database reads | Does the same error reach the external client through the gateway? |
| The final local event is lost | Force the insert to fail and inspect every table | Can a relay recover a crash after sending? |
| A controller bypasses the transaction | Introduce a forbidden dependency and run ArchUnit | Could the caller bypass the rule indirectly? |

For acceptance test driven development, review the example with the product owner, make the test fail for the intended reason, implement the smallest change and rerun it. Keep a separate decision for each risk. A passing stock experiment can coexist with an unresolved delivery assessment. A mock JWT lets you examine application decisions without proving the production issuer.

A team using an optional Test Architect module can request a risk-based design, acceptance tests, traceability and a nonfunctional assessment. Verify the module is installed before relying on its workflows. The pinned core workshop can be completed manually. Its `/bmad-qa-generate-e2e-tests` skill is useful for proposing additional tests around working behavior. Review any proposal against the independent buyer outcome. A generated test that simply copies a wrong response into an assertion would preserve the defect.

## 85.2 Draw the boundary of the experiment

Start at the repository root. Open the application test, its database fixture and the architecture rule in VS Code. The chapter uses Java 21 and Maven 3.9.11. Maven resolves the dependency versions recorded in the POM. Use a normal unprivileged account for the embedded PostgreSQL process.

```powershell
$book = (Get-Location).Path
$service = Join-Path $book 'code/orderflow/completed'
$test = Join-Path $service 'src/test/java/com/example/orderflow'
Get-Content "$test/OrderFlowTest.java"
Get-Content "$test/TestDatabase.java"
Get-Content "$test/ArchitectureTest.java"
mvn -version
```

Think of the suite as a set of instruments. Spring Boot creates the application context. MockMvc dispatches requests through the configured MVC machinery without opening a network listener. The test supplies an authenticated subject for most requests. A separate database process runs PostgreSQL. Flyway applies the schema. JdbcTemplate lets the test inspect the database directly.

The default database comes from the embedded PostgreSQL fixture. Here embedded describes who manages the native server process. You are still exercising PostgreSQL semantics. The containers profile starts a PostgreSQL container instead. Choose one environment for your first run. Keep the other as a second check when your workstation supports it. A missing container runtime or a blocked binary download is a setup problem and tells you little about FR-3.

```powershell
Push-Location $service
try {
    mvn -B -ntp clean test '-Dtest=OrderFlowTest#ac2RollsBack'
    if ($LASTEXITCODE -ne 0) { throw 'Inspect the first failure in the test report' }
    Get-Content './target/surefire-reports/com.example.orderflow.OrderFlowTest.txt'
} finally { Pop-Location }
```

Run the complete suite on the container route when Docker and the required image are available.

```powershell
Push-Location $service
try {
    mvn -B -ntp -Pcontainers clean verify
    if ($LASTEXITCODE -ne 0) { throw 'Container verification incomplete' }
} finally { Pop-Location }
```

The reference uses the Maven Surefire plugin for both test classes. The database-backed tests are in `OrderFlowTest`. An engineering team may prefer a separate integration phase with Failsafe. If you adopt that layout, bind the required goals and check the report inventory after the move. Renaming the class to end in IT without checking test discovery can remove your best evidence while leaving the build successful.

### When every request test fails at once

Imagine the first run reports a page of errors and no failed assertions. The first exception mentions initialization of a class. Several later ones say the class could not be initialized. A hurried engineer starts debugging the controller because every controller test is red. Look first at the earliest cause and the lifetime of the database fixture.

The test class creates its database before it can carry out the individual request examples. If the native server cannot start, many methods can report errors from that one initialization failure. Look for the earliest PostgreSQL process messages, the location of its temporary data directory, permission to execute the provisioned binary and the ability to connect to its local port. A missing platform library and an application validation failure need completely different remedies.

Try the architecture class alone. If it runs successfully, you have some evidence that Java compilation, test discovery and assertion execution work independently of the database. You still have no evidence about rollback. If an approved Docker environment is available, run the container profile and preserve its mode in your report. A successful container run answers a useful question about the application while leaving the original workstation failure open.

After repairing the fixture, run just the single shortage method again before running everything. This short cycle makes it easier to associate an environmental change with restored database access. Keep the first error and the repair in the lab notebook. A colleague who sees twenty lines of secondary failures tomorrow will appreciate knowing where to look first.

### A destructive fixture in a safe place

Look at the setup method before running a test on a service you inherit. Here it truncates four tables and inserts three stock rows. The failure experiment later changes a database constraint. These actions belong exclusively in the disposable database. Never substitute a shared development, staging or production URL. If the fixture cannot provision its own database, stop and repair the fixture.

The dynamic properties supply connection information for the test database. The test class owns that database for its lifetime. Before each example, A has five units and is active, B has zero and is active, and C has three but is inactive. Keep these distinctions visible. Missing, disabled and exhausted products represent different decisions even when the warehouse cannot supply any of them.

Run methods that reset these tables sequentially against their shared fixture. The race experiment introduces concurrency inside a single test after setup finishes. Enabling class-wide parallel execution against those same tables could let a setup method erase another test's observations. If your pipeline runs methods concurrently, isolate the databases or serialize this fixture explicitly.

![The same database can reveal a successful commit, an early refusal or a failure at the final insert.](images/chapter-85/decision.png)

*Figure 85.1 · Observe the response and the committed state after each failure point.* [Mermaid source](images/chapter-85/decision.mmd)

## 85.3 AC1 · Bind the response to a durable order

The simplest example starts with five units of A and asks for three. The response says 201 and PENDING_PAYMENT. The remaining quantity should be two. Expect one order, one line and one event. Before accepting that as sufficient, draw two order IDs on a piece of paper. What stops a service from returning one and saving the other?

Open `ac1Reserves`. The test obtains the returned ID, reads availability through JDBC and counts rows. Then it joins the line to the outbox by order ID, restricts the result to the returned identifier, and checks the SKU, quantity and event type. The association matters. A stale outbox row from an earlier run would be poor evidence even if the table count were exactly right.

For this single-line basket, a helper can use the same expected count for all three tables. Consider a successful basket containing two distinct SKUs. The expected counts become one order, two lines and one creation event. A test author who calls the existing helper with two would assert two orders and two creation events. Read helpers as small specifications. Their assumptions are sometimes narrower than their names suggest.

### A worked extension for two lines

Temporarily give B two units in a separate exercise. Submit B first with quantity two and A second with quantity three. The service checks the stock in sorted order, although the client sent the basket in a different order. What would you inspect after the response?

| Observation | Expected value | Defect exposed |
| :--- | :--- | :--- |
| Quantity of A | 2 | Wrong quantity paired with the first lock |
| Quantity of B | 0 | The second decrement was skipped |
| Stored line set | A with 3 and B with 2 | A sorted SKU was paired with a quantity from the original position |
| Purchase order | One row under the returned ID and authenticated owner | The service split the basket |
| Outbox | One OrderCreated row for that order | An event was generated per line |

There is a subtle testing lesson in the choice of quantities. If both lines request one unit, a program that swaps quantities looks correct. If the request order already matches the lock order, a program that loses the original association may pass. Choose input values that make the wrong implementation visibly different.

When adding this example, keep it separate from the fixture used by the shortage test. Raising B's default quantity to make the new case convenient would erase the very condition AC2 needs. An explicit update inside one new example documents the change and leaves all other examples readable.

### What the event check establishes

The outbox row is an intention to publish. The suite observes only its creation in PostgreSQL. A downstream consumer could be offline, a relay could fail, or a consumer could process a duplicate. OrderFlow has no relay in this exercise. Keep the corresponding delivery promise open until a real publishing and consuming path exists. A passing count of one is evidence for a row in one transaction.

## 85.4 AC2 · Lose the second line without losing the first

Now ask for one A and one B from the default fixture. The service places the lines in a TreeMap keyed by SKU. It locks A first, finds the row active and asks the managed stock entity to reserve one unit. B is active but exhausted. Its reservation method returns false. The service throws a shortage refusal. The advice produces a 409 response with B identified.

Pause at the first decrement. Has PostgreSQL already received an update for A? The answer can depend on flush timing. A managed JPA entity has changed in memory. A provider can flush pending changes before executing a query or at another point in the transaction. An SQL trace showing an update before the failure does not establish that it committed. Conversely, a trace with no early update does not make a rollback check unnecessary.

The important boundary is the service invocation through the Spring-managed transaction. The unchecked refusal leaves the transactional method. Under the default rollback rules used by this example, the failure causes rollback. The error mapping happens outside that method. A database read after completion should still see five units of A.

Read `ac2RollsBack` in that light. It checks the status, the problem response media type and the failed SKU. It then reads the remaining quantity and requires no durable order, line or outbox row. A conflict without a stock read leaves the first half of the bug report unresolved. A stock read without the failed SKU permits a program that rejected the wrong line.

### Why a convenient transaction can hide a defect

Suppose a developer annotates the entire test with a transaction to make cleanup automatic. Now a service using ordinary required propagation may join the test transaction. Assertions can execute before the outer transaction completes, and automatic rollback after the test can remove the evidence of a bad commit path. You have changed the boundary under observation.

The reference example sets up its own disposable state and lets the request own the application transaction. It uses the database after the request returns. No test transaction wraps the method. That makes the arrangement a better fit for a question about what survives a failed purchase. A repository mapping test might reasonably choose a different fixture.

Another tempting shortcut is to construct the service with mocks and call it directly. This makes it easy to prove that a false return from the stock entity causes a refusal. It cannot show that a call crossed a transactional proxy or that JDBC work joined the same transaction as a managed entity. Keep that faster test if it protects a useful decision. Preserve the database observation alongside it.

### Design a mixed failure

Send an unknown Z followed by an exhausted B. Both products are unusable. In this service the sorted evaluation reaches B first and reports its conflict. The test called `unavailableCatalog` records that decision. A future team could choose to validate the entire catalog before checking quantities. That would change the answer even if every individual check were still present.

A good review asks whether the order of reported failures is intentional. Here the choice gives clients predictable behavior for a valid basket regardless of request ordering. It also couples an externally visible outcome to the order used in stock processing. If a new repository implementation changes ordering, rerun the mixed failure and discuss any contract change explicitly.

## 85.5 AC3 · Make the last unit a contested decision

Set the quantity of A to one. Twenty independent requests each ask for one unit. In this controlled environment every buyer is eligible, the database is available and no other job changes stock. There should be one success and nineteen conflicts. The final quantity is zero, and only one order, one line and one creation event survive.

A common first attempt starts twenty threads, sleeps for a short time and hopes for a race. The delay guesses how long thread creation takes on today's machine. It can leave the first purchase completely finished before the last buyer even begins. The reference uses a CyclicBarrier instead. Each worker arrives at the barrier and waits for the others before calling the request helper.

The number of workers matters. A fixed pool of ten cannot satisfy a barrier requiring twenty arrivals if every active worker waits at the barrier and the remaining tasks are queued. You would have manufactured a timeout in the test harness. The reference allocates twenty workers for twenty participants. The fixture also allows enough database connections for the experiment, although it cannot force every request to hold a connection simultaneously.

A barrier aligns the start of the requests. Scheduling, connection acquisition and database execution still determine the actual order. You may see the same worker succeed repeatedly. Requiring a particular worker to win would introduce a fairness guarantee the service never offered.

### Two schedules worth drawing

Write the following alternatives next to each other. Assume two contenders for clarity and imagine a defective implementation that reads without a lock and later overwrites availability with a calculated value.

| Step | Defective read and overwrite | Serialized decision |
| :--- | :--- | :--- |
| First | Buyer one reads 1 | Buyer one locks the row and reads 1 |
| Second | Buyer two also reads 1 | Buyer two waits for the row |
| Third | Buyer one writes 0 and creates an order | Buyer one commits its order and quantity 0 |
| Fourth | Buyer two writes 0 and creates another order | Buyer two observes 0 and receives a refusal |
| Final | Stock 0 with two orders | Stock 0 with one order |

The counterexample assumes both updates are allowed and there is no separate version check to reject the stale operation. Its value is the identical final stock in both columns. A database constraint requiring a nonnegative quantity accepts either final quantity. Only the order count and outcomes distinguish the two histories.

On the reference path the service obtains a pessimistic write lock for each requested row within its transaction. A competing writer following the same protocol has to resolve contention on that row. Acquiring multiple rows in consistent SKU order removes an obvious cycle in which one buyer holds A while waiting for B and the other holds B while waiting for A. Other writers, related tables and operations outside this protocol can still introduce waits or deadlocks.

### Treat timeouts as observations

The worker barrier has a deadline, the futures have bounded waits and the JUnit method carries a timeout. These limits help diagnose a stuck exercise. They do not establish a service latency objective. A task that fails to reach the barrier, a future that reports a database error and an actual 409 from the application represent three different events.

Never turn a timeout into a conflict to make the totals agree. Inspect the cause, whether setup finished, the pool sizes and any available database wait information. Report an inconclusive run if the environment could not complete the experiment. A user whose connection expired does not know whether their purchase committed. That ambiguity becomes the starting point for Chapter 86.

## 85.6 AC4 · Break the last write on purpose

A customer asks for one unit of A. Stock is available. The order insert succeeds, the line insert succeeds, and the database refuses to store the creation event. Should the seller keep the order and ask an operator to repair the missing event? That is a legitimate design question. The OrderFlow slice chooses one transaction for the reservation, the order, the lines and the outbox record. If the last write fails, all of them must be abandoned together.

How do you know the last write was even attempted? You could mock the method responsible for appending an order and throw an exception before the first insert. That proves little about the fate of the earlier JDBC statements. You need a failure late enough to distinguish a genuinely shared transaction from a sequence of independent commits.

Open `ac4OutboxFailure`. The test introduces a named check constraint on the empty outbox table. Every attempted insert violates it. The service receives an ordinary valid request, passes the inventory decision and reaches the append operation. The fixture requires a failure whose cause identifies a data integrity problem and whose trace contains the constraint name. It then checks the inventory and the three table counts. A cleanup block removes the artificial constraint.

The constraint name is essential. If the service failed because a database connection was missing, the tables could also remain empty. If a JSON parse error prevented the request from reaching the service, the tables could still remain empty. The named failure ties the observation to a specific point in the operation.

The assertion expects an exception to propagate through this MockMvc call. It does not specify the exact body a production reverse proxy or error page would send. If your application later introduces a global error handler, adapt the failure observation thoughtfully. Keep an independent way to establish that the intended constraint fired. A generic assertion about a server error accepts too many unrelated failures.

### Why the fixture crosses persistence technologies

OrderFlow uses a JPA-managed stock entity and direct JDBC for order and outbox inserts. A team may choose this combination to keep a simple write path visible. The cost is an extra question about participation. Did those statements execute under the same transaction manager and data source as the managed stock change?

In the supplied configuration this question belongs in an integration test. A developer could introduce another data source in a later release and wire the append operation to it. A test that inspects only the stock entity might still pass when a previously committed order survives the outbox failure. Read the database rows that matter. If the design intentionally moves work across services, revisit the original promise and decide how recovery should work before adjusting the tests.

There is a finer distinction here. The experiment shows what survived one induced failure. It cannot force a process crash at every instruction or characterize every connection failure during commit. Keep the scope of the conclusion as precise as the injected fault.

## 85.7 Make a forbidden dependency visible

The four reservation tests could all pass while somebody adds a controller that talks directly to a repository. The new controller might even be unused. Why spend build time on it? Because the team has decided that inventory decisions belong behind application services. A second entry point into persistence increases the number of paths an engineer must inspect before changing that decision.

Open [ArchitectureTest.java](../code/orderflow/completed/src/test/java/com/example/orderflow/ArchitectureTest.java). It imports compiled classes in the application package, excludes test classes, selects classes in API packages and prohibits dependencies on the project persistence package and several Spring, JDBC and JPA packages. The class placement is part of the rule. Moving a controller to an unrelated package may move it outside the selection.

Think about what a dependency means here. An unused Java import alone may disappear from compiled output. A constructor parameter typed as StockRepository leaves a real type reference in the bytecode. Use that reference to challenge the architecture rule. The following class needs no Spring annotation and never serves a request.

```java
package com.example.orderflow.api;

import com.example.orderflow.persistence.StockRepository;

final class DependencyProbe {
    private final StockRepository stock;
    DependencyProbe(StockRepository stock) { this.stock = stock; }
}
```

The [architecture probe](../code/chapter-85/architecture-probe.ps1) inserts exactly this file in a temporary copy of the completed project's POM and sources. It leaves the original service untouched. Run the probe from the repository root. Its middle build is expected to fail. Wait for the outer script to finish before deciding whether the experiment worked.

```powershell
pwsh -NoProfile -File ./code/chapter-85/architecture-probe.ps1
if ($LASTEXITCODE -ne 0) { throw 'Architecture probe did not establish the intended violation' }
```

First the clean project must pass the selected architecture method. Next the copied project gains the class and runs a clean build of the same test. The script requires a failed Maven invocation and an assertion in the selected Surefire XML report naming both the probe and StockRepository. Finally it removes the class and runs the clean control again.

A compilation failure does not count. An unavailable Maven artifact does not count. Neither does a green run that silently excluded the rule. The report has to contain the expected method, and a skipped or errored method stops the experiment. Each invocation starts clean so that the negative control cannot accidentally use a previous report.

The final line should read as follows.

```text
PASS clean, forbidden dependency detected, clean again
```

### Where the architecture rule ends

Ask a colleague to name a defect the rule cannot see. Here are three. A controller could call an application service that ignores the authenticated owner. A newly named package could contain a second data access implementation outside the forbidden package list. A runtime lookup could hide the concrete class from a direct dependency check.

Each example calls for a different response. The first needs an authorization test. The second may justify a positive package rule that enumerates permitted dependencies or requires all controllers to live in the API package. The third deserves a design discussion about why runtime lookup was introduced and how it can be reviewed. Expanding one package pattern to include every Java library would be an expensive way to avoid that discussion.

A large legacy project may have many existing violations. Take an inventory before introducing a blanket rule. Separate approved adapters from accidental dependencies, give exceptions a named owner and identify which new violations must fail immediately. Review the exception list as part of architecture changes. An exemption for an entire package can outlive the single adapter it was intended to tolerate.

## 85.8 Read the suite the way an auditor would

Set aside the green build banner and open the individual test reports. Can you account for every requirement you intend to claim? Can you name a check that actually ran and would have failed for the wrong behavior? Can you identify the candidate revision and the database mode without relying on a colleague's memory?

From the book root, run a full clean verification. The following report inventory uses the case elements so that a skipped test is visible even when the overall Maven command succeeds. It is a way to read the reports. Chapter 89 treats the release decision separately.

```powershell
$service = Join-Path (Get-Location).Path 'code/orderflow/completed'
Push-Location $service
try {
    mvn -B -ntp clean verify
    if ($LASTEXITCODE -ne 0) { throw 'Verification failed' }
    $reports = @(Get-ChildItem './target/surefire-reports/TEST-*.xml')
    if (-not $reports.Count) { throw 'No Surefire evidence' }
    foreach ($report in $reports) {
        [xml]$doc = Get-Content -LiteralPath $report.FullName -Raw
        foreach ($case in $doc.SelectNodes('//testcase')) {
            $problem = $case.SelectSingleNode('failure|error|skipped')
            $result = if ($problem) { $problem.LocalName } else { 'passed' }
            [pscustomobject]@{
                Class = $case.GetAttribute('classname')
                Method = $case.GetAttribute('name')
                Outcome = $result
            }
        }
    }
} finally { Pop-Location }
```

Match the reports with the source and review the assertions. A method name that begins with AC3 can contain a single assertion that the response exists. A successful XML record tells you the method completed under the runner's rules. The meaning of that method still comes from the code and the fixture.

| Claim | Evidence to inspect | Limit to retain |
| :--- | :--- | :--- |
| A successful request reserves stock | ac1Reserves | One line and one subject in the example |
| Earlier stock survives rejection | ac2RollsBack | One order of evaluation with one exhausted product |
| Buyers cannot share the last unit | ac3LastUnit | A finite schedule on a particular service and database |
| The last write participates in the transaction | ac4OutboxFailure | A controlled outbox insert failure |
| A different subject cannot fetch the order | ownership | Mock credentials bypass real issuer processing |
| API dependencies follow the selected boundary | noPersistenceFromApi | Imported bytecode and named package patterns |

### Test security claims at the right boundary

The test helper supplies an authenticated subject through Spring Security's test integration. The decoder is replaced for this exercise. The ownership check creates an order for Maya, fetches it as Maya and then tries a different subject against the existing ID and a random one. The two latter attempts receive 404. The unauthenticated test examines requests without an authenticated identity.

Those observations support a decision about request handling under supplied identities. They do not establish that the deployed application validates signatures, checks the intended audience, handles key rotation or rejects a token from another issuer. Require a separate, controlled integration with the approved test identity provider before making those claims. Never use a customer's token as a test fixture.

## 85.9 Decide which experiment to run next

Your team can afford one additional test before a demonstration. The product owner worries about a double click. The database engineer worries about overlapping baskets in reverse order. The architect worries that a controller might be moved outside the API package. Which concern deserves the next hour?

Start by distinguishing promised behavior from an unanswered product question. The current service accepts separate valid POST requests as independent attempts. A customer who sends the same basket twice can receive two orders if enough stock exists. A test demanding exactly one order would propose a new contract. Record a characterization of today's behavior and take the proposed change to planning.

Reverse-order baskets exercise a current decision. Give A and B one unit each. Submit A then B in one request and B then A in another, starting together. Expect one complete order and one refusal, no stranded line, two units reserved in total and a single creation event. If a timeout occurs, obtain the wait information before describing a deadlock. An observed timeout alone cannot identify the cause.

The controller move is also testable today if the team actually requires controllers to reside in that package. Ask for the architecture decision. A package naming habit becomes a build obligation only after the team chooses the boundary and agrees how exceptions work. Introduce the positive rule and challenge it with a relocated controller in a disposable tree.

My choice for the demonstration would be the reverse-order basket if the demonstration involves multiple competing buyers. For a customer pilot in which clients retry after network loss, the unresolved double-click behavior may instead block the pilot itself. A test backlog should help a release owner see that distinction.

**Remember.** The strongest evidence in this chapter came from controlling the alternative explanations. We gave a failure a name, checked what survived, and made a forbidden dependency appear and disappear. The next chapter starts with an observation that no amount of rerunning these tests can settle. The order committed, the response disappeared, and the customer wants to try again.

### Further reading

The [Spring transaction reference](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) explains proxy boundaries. The [PostgreSQL locking chapter](https://www.postgresql.org/docs/16/explicit-locking.html) describes row conflicts and deadlocks. Compare the rules in the [ArchUnit user guide](https://www.archunit.org/userguide/html/000_Index.html) with the exact package selectors in this repository. Consult the [Maven Failsafe guide](https://maven.apache.org/surefire/maven-failsafe-plugin/) before moving tests to another lifecycle phase.

[← Chapter 84](chapter-84.md) · [Contents](contents.md) · [Chapter 86 →](chapter-86.md)
