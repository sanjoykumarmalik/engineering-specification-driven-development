# Chapter 103 · Implementing and Verifying the Order Service

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XX · Greenfield Spring Boot Development with GitHub Spec Kit

[← Chapter 102](chapter-102.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-103/README.md) · [Chapter 104 →](chapter-104.md)

## Course workshop · Follow one receipt across the package boundaries

Use session 9 and the testing section of session 10 in the [workshop](../code/speckit-orders/order-service/docs/WORKSHOP.md). Start the B2B service from order-service. Follow the [first purchase](../code/speckit-orders/order-service/specs/001-create-and-list-orders/quickstart.md) and keep its reference. Open a second terminal and run the following focused checks in the Java 21 build.

```powershell
mvn '-Dtest=OrderControllerTest,OrderServiceTest' test
if ($LASTEXITCODE) { throw 'Check request validation and arithmetic' }
mvn '-Dtest=OrderRepositoryTest,OrderApiTest' test
if ($LASTEXITCODE) { throw 'Inspect PostgreSQL and API assertions' }
```

Place a breakpoint in OrderController.create. The incoming record describes a purchase. It contains no trusted total. Step into OrderService.place and watch the duplicate check run before the repository save. Now examine OrderView.from. The service builds the response while the transaction can still read the lines. Once that method returns, the HTTP serializer needs no database connection.

A particularly revealing test creates two purchases at precisely the same instant. Asking for one item per page forces the query to distinguish the rows. Ordering by creation time alone leaves the database free to return either row first. The second sort key gives the customer a predictable answer for that fixed dataset. It cannot prevent page shifts when a new purchase arrives between requests.

Finally, observe the difference between a rejected input and a rejected purchase. Zero quantity fails validation before the service runs. Two individually valid lines carrying the same SKU reach the service and fail together. If the two requests produce the same response, use the web slice to isolate validation and the full application test to examine business rejection.

The remaining sections use the smaller support example, whose list order and endpoint differ. Run its tests from its own snapshot.

## 103.1 What the second customer changes

A support engineer types C1 into the order screen and finds two orders. One contains two pens, a bottle of ink and another seven pens. So does the other. She suspects a double click. The developer suggests disabling the button after the first submission. The tester asks to see the customer identifiers.

One order belongs to C1. The other belongs to C10.

The proposed button change would make a convincing demonstration. It would also leave the defect intact. Someone implemented a search box where the agreement called for an exact lookup. Users love incremental search when they are trying to remember a customer's name. The same convenience is disastrous when looking up one customer's orders.

We will deliberately create this defect in a disposable copy of the service. First we need a working service and a test that can tell these two orders apart. Follow the decisions in [Chapter 102](chapter-102.md) through the Java implementation. Then ask what GitHub Spec Kit can discover by reading the repository, what Maven can establish by running it and what still requires someone to question the design.

### Choose where to work

For the live route, continue in the separate Git repository you initialized with the Claude integration. Start with the reviewed first feature, its implementation plan and open tasks. In a second VS Code window, open the extracted book. The [first feature snapshot](../code/speckit-orders/feature-001/pom.xml) represents the end of this chapter. It gives you a complete application and a comparison point if your generated code makes different choices.

For the independent route, use that snapshot alone. You can run every application test and the experiment without a Claude account. Read the skill requests as prompts for your own code review. The snapshot omits the generated integration, and its tasks record completed work. Asking an assistant to implement those tasks from scratch in that directory would spoil the comparison. Use the earlier baseline if you want the experience of starting with a blank service.

Keep the final project in `completed` closed for now. A change in the next chapter extends the response and introduces another state transition. Reviewing both features together makes it surprisingly hard to notice when a field first becomes part of the public contract.

> **Remember** — The customer identifier here is a filter supplied by the caller. Anyone who can reach this teaching service can supply C10. Successful filtering establishes nothing about the caller's entitlement to see C10. Keep the exercise on loopback with synthetic data.

### Write your prediction

Before looking at Java, write down what should happen if you create one order each for C1 and C10 and then retrieve C1, C10 and C in turn. Keep both generated identifiers. Each of the first two results should contain exactly its own order. The last result should be an empty array. C is syntactically valid and has no matching order. A single query for C10 would pass under both exact and prefix matching. The choice of question matters.

## 103.2 Give the implementation skill a stopping point

The most useful file to open before invoking `/speckit-implement` is the installed skill itself. In the live project, run these commands in PowerShell. This example assumes the same feature directory name as the reference. If you deliberately chose a different one, reconcile it with your own documents before proceeding.

```powershell
Get-Content .claude/skills/speckit-implement/SKILL.md
git status --short
if ($LASTEXITCODE) { throw 'Check the live repository' }
$expected = (Resolve-Path ./specs/001-create-and-list-orders).Path
$info = pwsh -NoProfile -File ./.specify/scripts/powershell/check-prerequisites.ps1 -Json -RequireTasks -IncludeTasks
if ($LASTEXITCODE) { throw 'Resolve the prerequisites first' }
$active = ($info | ConvertFrom-Json).FEATURE_DIR
if ((Resolve-Path -LiteralPath $active).Path -ne $expected) { throw 'Unexpected active feature' }
Get-Content -LiteralPath "$active/tasks.md"
```

The generated PowerShell script locates the feature and checks for prerequisites. Read the task descriptions yourself. A file at the expected path can describe the wrong service. Look for the customer identifier rule, the two operations and the decisions about repeated lines. If the plan refers to a price calculator or a customer directory, find the decision that introduced it. A neighboring example can leave a remarkable amount of working but unwanted software in a project.

In the 1.5.1 Claude integration, the [implementation instructions](https://github.com/github/spec-kit/blob/v1.5.1/templates/commands/implement.md) distinguish two sets of marks. A reviewer may have checked an item about the clarity of the customer filter in a custom checklist. A developer still has to implement that filter in the repository. The skill should read the checklist without altering it, ask before proceeding with unresolved items and record completed implementation tasks in `tasks.md`. An incomplete checklist can prompt a decision. It provides no mechanical barrier to a mistaken approval.

Check for project extensions before letting the skill run. An implementation hook might invoke another operation even when your requested change is small. Inspect any registered hook with the same care as the build it invokes. Also expect the skill to consider ignore files as part of setup. Review changes there. An entry that hides a generated report might be appropriate. An entry that hides the only test fixture makes the next checkout less useful.

### Give the first instruction in Claude Code

```text
/speckit-implement Work on 001-create-and-list-orders only. Select the first
unfinished task whose dependencies are satisfied. Name its requirement or
plan decision and expected evidence. Complete only that task. Show changed
paths, the verification command and its result. Stop for review. If an
expected failing test is the deliverable, show the actual failure before
changing the implementation. Leave later tasks and reviewer checklists alone.
```

This is a request to limit a session. The implementation skill normally aims to finish the plan. Verify that your assistant observes the limit. If a command would run a migration against a shared database or rewrite the approved specification, stop and inspect its premise. Use local approval controls and an isolated workspace. A courteous instruction in a chat window grants no protection against an erroneous command.

Continue one reviewed task at a time, using the same instruction with the next task identified. When two tasks change `OrdersTest.java`, run them sequentially even if the separate behaviors look independent. Concurrent edits to shared setup can silently replace a fixture. In the Source Control view, check new files as well as modifications. An ordinary `git diff` omits untracked files, which in a greenfield project can include most of the implementation.

## 103.3 Establish a failure you can explain

Imagine that the first creation test sends a valid order and expects status 201. Maven exits unsuccessfully. Before approving work on the controller, find where the request stopped. An unavailable PostgreSQL executable can fail the application context before Spring MVC handles a single request. The remedy is to get the fixture running. Adding a controller in response to that failure makes the next result harder to interpret.

A useful early test can depend on the HTTP contract alone. Build the request from JSON and inspect the response with MockMvc. You can write this test before an order entity exists. With a running application and no matching route, you might observe a 404. Inspect the resolved handler and response. A typo in the test URL would produce a similar symptom and survive the addition of the intended endpoint.

| Observation | First check | Decision about the task |
| :--- | :--- | :--- |
| No test report | Compilation, test discovery and build configuration | Restore a runnable test |
| Context failed during startup | Earliest database or migration error | Repair the fixture or schema first |
| Valid POST reaches the wrong handler | Method, route and request media type | Confirm the example before adding behavior |
| Expected rejection returns 201 | Raw request and stored rows | Keep the validation defect visible |
| Expected exact list contains two customers | Both created IDs and the selected query | Investigate the filtering rule |

Treat an expected failure as a result with a precise description. Record the command, the example, the expected observation and the actual observation. The judgment changes when the observed failure changes. A test that once failed because no route existed and now fails on the returned status field has already told you something useful about the implementation.

### Work out which files must exist first

The [reference task list](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/tasks.md) exposes a practical complication. T003 and T004 introduce acceptance examples before T005 creates the tables. Look at the completed fixture's setup method. It truncates both tables before every example. Copying that setup into an empty database would stop the test long before it reached the controller. The count at the end of the rejection test would encounter a similar problem.

One approach is to start T003 with a fresh test database and a single creation example. Omit the reset until there is something to clear. At T004, write the invalid request examples and record the empty-storage assertion as dependent on T005. Keep the distinction between an example written and an outcome verified in the work log. Introduce the reset once Flyway can create both tables and rerun the cases against an empty fixture. Never direct this setup at a database shared with other developers.

There is a similar source dependency in T006. The purchase constructor consumes the request record, and its view method creates the response record. Agree the record definitions before implementing those methods. If each committed task must compile independently, move the records into an earlier, explicit contract task and update the dependency notes before coding. The original task identifiers can remain traceable. Recording this small adjustment is far more useful to the next engineer than claiming every intermediate state compiled when several files were actually built together.

### Run one example on the reference

Open a fresh PowerShell terminal at the extracted book root. Use the command below after inspecting the build and test sources. Maven uses the JDK reported by its version command. Compare that with the Java runtime selected in VS Code if an editor action and a terminal command disagree.

```powershell
$book = (Get-Location).Path
$project = Join-Path $book 'code/speckit-orders/feature-001'
Push-Location $project
try {
    mvn --version
    if ($LASTEXITCODE) { throw 'Check Maven and Java' }
    mvn -B -ntp clean test '-Dtest=OrdersTest#placeOrder'
    if ($LASTEXITCODE) { throw 'Inspect the creation test' }
} finally { Pop-Location }
```

The quoted argument keeps the selector together. The build exercises one named method, an excellent way to shorten the feedback cycle during a correction. It says nothing about the list operation. It can even pass when a subsequent read would fail because the order never reached durable storage. Read the actual assertions before describing what the example proves.

The test fixture starts PostgreSQL for the test process. Use an ordinary user account with permission to execute the native binaries in the test environment. If organizational policy prohibits executing binaries from a temporary directory, use an approved environment or the supplied `-Pcontainers` profile with a working Docker setup. Disabling the database checks would change the question the test asks.

## 103.4 Follow a slip through the write path

Put the following request beside [OrderController.java](../code/speckit-orders/feature-001/src/main/java/com/example/orders/OrderController.java). Imagine that a clerk writes one line per department and only the product and quantity survive transcription. Combining the two pen entries would leave the total correct and make it impossible to check the receipt against the slip line by line.

```json
{
  "customerId": "C1",
  "lines": [
    {"sku": "PEN", "quantity": 2},
    {"sku": "INK", "quantity": 1},
    {"sku": "PEN", "quantity": 7}
  ]
}
```

Spring MVC must first turn the JSON into a `CreateOrder`. That conversion can lose information before a validation annotation sees the request. Suppose a client sends 1.5 and the JSON reader turns it into the integer 1. Every range check on the resulting value succeeds. You can spend an afternoon improving a validator that never receives the offending number.

Inspect [application.properties](../code/speckit-orders/feature-001/src/main/resources/application.properties) and [OrdersApplication.java](../code/speckit-orders/feature-001/src/main/java/com/example/orders/OrdersApplication.java) together. The former disables floating point input for integer values and scalar coercion for cases such as a quoted quantity. The latter configures Jackson to refuse numeric and Boolean input for text. The distinction is easy to demonstrate. A product code written as the string `"123"` satisfies the pattern. The JSON number `123` should never be silently admitted as the same product code.

These choices affect the application's configured mapper beyond this controller. When you add a second operation, check whether it can accept the same conversion policy. If you are integrating with an older client that sends quantities as strings, deciding to admit them is a contract decision. Record examples of both forms and agree which client versions must work before changing a shared mapper.

### Read each constraint literally

The customer and product patterns allow one through thirty-two uppercase ASCII letters or digits. `@NotNull` supplies the missing-value rule. The collection itself must exist and have one through fifty entries. The element annotations make each entry mandatory and cascade validation into it. Removing just the element null check can let an array containing one null element satisfy the size constraint. A failure deep in the purchase constructor would then obscure a straightforward input problem.

The quantity uses a boxed integer with presence and range constraints. A missing value has a useful representation while binding. Once validation succeeds, the line constructor can use an ordinary integer. Inspect the difference between an empty array, an array containing null and an array containing a valid first line followed by a zero quantity. Those are three paths to the same broad rejection decision. One passing example says little about the other two.

Open [OrderErrors.java](../code/speckit-orders/feature-001/src/main/java/com/example/orders/OrderErrors.java). The small class inherits Spring MVC exception handling from `ResponseEntityExceptionHandler`. Verify the contract at the wire representation used by MockMvc. A failed assertion about `application/problem+json` deserves attention even when the status is 400. A client might select its error parser using that media type. Conversely, matching a media type cannot establish that the message is helpful. Read a sample body and check what it reveals.

### Put identity in the right place

The [migration](../code/speckit-orders/feature-001/src/main/resources/db/migration/V1__orders.sql) gives each order a UUID. Within an order, the combination of order identifier and position identifies a line. Try substituting product code for position in that key. The final PEN would collide with the first one. A schema that looks sensible in a product catalog would violate the very first story at the order desk.

[PurchaseOrder.java](../code/speckit-orders/feature-001/src/main/java/com/example/orders/PurchaseOrder.java) uses `@ElementCollection` to express that these lines belong to one order. They have no separate lifecycle in this feature. `@OrderColumn` connects the list to its stored positions. A Java list alone would describe an arrangement in memory. The position column gives the persistence provider enough information to reconstruct the arrangement on a later read.

There is a second detail worth tracing. The constructor assigns a UUID before the entity reaches `save`. Spring Data JPA's default [new entity detection](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html) first checks an eligible nonprimitive version property. Here the `Long` version starts null, allowing the entity to be recognized as new despite the assigned identifier. Replacing that field with a primitive changes the reasoning. Preserve the version design when refactoring and inspect the emitted SQL if you suspect an unexpected merge.

The service wraps placement in a transaction. It builds the view from the instance returned by `save`. Database work can still fail when the persistence provider flushes or commits, after the Java method has constructed that view. The transactional proxy completes its work before returning normally to the controller. In a debugger, reaching the line that constructs an order view gives you an intermediate observation. A successful response followed by an independent read gives you much stronger evidence.

## 103.5 Read the order after the first transaction ends

Open [OrderService.java](../code/speckit-orders/feature-001/src/main/java/com/example/orders/OrderService.java) and [OrderRepository.java](../code/speckit-orders/feature-001/src/main/java/com/example/orders/OrderRepository.java) side by side. The list operation has two ordering responsibilities. The query orders purchases by identifier. Each purchase reconstructs its own lines by position. Rearranging purchases should have no effect on the order of pens and ink within a purchase.

Read the repository method aloud. `findByCustomerIdOrderByIdAsc` asks for matches on the customer property and sorts by the order identifier. The index on customer and identifier gives PostgreSQL an access path consistent with that query. On a tiny fixture the planner may still select a sequential scan. Index existence and index selection are different observations, and the choice on four rows has little predictive power for a busy service.

### Beware of accidental chronology

An operator might expect the latest request first. Feature 001 promises a stable identifier ordering. The application generates random UUIDs, so the second submission can sort before the first. Write down the two identifiers as returned, order their canonical lowercase strings and compare the result with the list response. The [reference tests](../code/speckit-orders/feature-001/src/test/java/com/example/orders/OrdersTest.java) use this independent calculation.

There is a subtle testing consequence. An implementation that accidentally returns insertion order can pass a two-order example by chance when the identifiers happen to increase. Repeating the test makes the defect more likely to surface but leaves you with an intermittent failure. A stronger regression test would insert two known identifiers in descending order through a controlled database fixture. Assert ascending output and inspect the actual query for an explicit ordering clause. A favorable physical row order can still mask an omitted clause.

### Leave the session behind

The service calls `PurchaseOrder.view` inside a read-only transaction. Each view contains ordinary values and a materialized list. Jackson can serialize them without returning to the persistence provider. To understand why that matters, compare the order just constructed in memory with a purchase loaded during a later GET. The newly constructed object already has its lines. The reloaded instance might need another database round trip when the code traverses its collection.

With Open EntityManager in View disabled, returning entities to a controller for later traversal can produce a lazy initialization failure. A test that wraps an entire scenario in one outer transaction can hide this mistake by keeping a persistence context open across requests. Look for the absence of a test-wide transaction in `OrdersTest`. The two calls to MockMvc go through the service boundary separately. You can use breakpoints in `view` on each call to inspect the collection before and after traversal. Be aware that a debugger rendering a collection can itself cause a load.

Correct results can still be expensive. If reading a hundred purchases triggers a separate query for each collection, a single list request can generate a hundred extra queries. Measure statements for one order and again for a larger sample using the same configuration. Investigate batch fetching or a query designed for the view if the count grows with the sample. Check duplicates and line positions again after the optimization. Fetching more rows per statement can trade round trips for a much larger result.

This teaching API returns the whole matching collection. Before offering it to a large customer, establish realistic cardinalities and decide how to bound the response. Adding an arbitrary limit now would silently break the requirement to return every match. If you propose pagination, describe how the client obtains the next page and how a concurrent insertion affects traversal. That discussion belongs in a reviewed change.

## 103.6 Account for the tests Maven actually executed

Now return to the reference terminal at the book root and run the entire first feature. The clean build removes prior reports. The script checks the names of the scenarios in addition to the outcome of the build. It assumes this chapter's snapshot, where each of the four methods is an ordinary JUnit test.

```powershell
$book = (Get-Location).Path
Push-Location (Join-Path $book 'code/speckit-orders/feature-001')
try {
    mvn -B -ntp clean verify
    if ($LASTEXITCODE) { throw 'Resolve the build failure before reading results' }
    $path = 'target/surefire-reports/TEST-com.example.orders.OrdersTest.xml'
    [xml]$results = Get-Content -LiteralPath $path -Raw
    $cases = $results.SelectNodes('/testsuite/testcase')
    $expected = @('placeOrder','rejectInvalid','listOrders','isolateCustomers')
    if ($cases.Count -ne $expected.Count) { throw 'Unexpected number of examples' }
    foreach ($name in $expected) {
        $found = $results.SelectNodes("/testsuite/testcase[@name='$name']")
        if ($found.Count -ne 1 -or $found[0].SelectSingleNode('skipped|failure|error')) {
            throw "Missing or unsuccessful example $name"
        }
        "Passed $name"
    }
} finally { Pop-Location }
```

Read the implementation of each method while the observations are fresh. In the reference, `placeOrder` includes a later GET and an order with fifty lines. When you first wrote the creation portion in T003, the GET was still future work. T009 extended the example. This explains why copying the final test file into an early creation task can leave a perfectly good first implementation facing an unexpected failure.

`rejectInvalid` submits several bad requests inside one test method. Surefire counts one method even when all those requests run. The first failed assertion interrupts that loop. If the team needs each invalid input to appear separately in reports, convert the cases to named parameterized examples and update the report reader deliberately. Changing the expected count until a dashboard turns green destroys the very check that makes the dashboard useful.

The final database count in the rejection example is especially informative. A controller could return a well-formed problem after the service had already committed a partial request. Checking only the response would miss that state. The fixture starts each example with empty tables and queries the order count after the rejections. For a stronger variant, seed a valid order first and compare its full contents afterward. An implementation that deletes existing data during error recovery could pass the empty-table version.

`listOrders` checks the empty result and two successful submissions of the same payload. Separate identifiers matter. If a network interruption follows a successful commit, repeating the request can place a second order. Keep this limitation in the reviewer note. A client library that automatically retries a failed read might need a different policy for this write.

`isolateCustomers` combines two orders for C1 with one for C10. It checks both expected identifiers in order and the empty result for C2. Read that method alongside SC-002 in the [feature specification](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/spec.md). Look for the assertions that would fail if a programmer returned the correct number of rows but selected one wrong order.

### Interpret the scope of the build

The application context, MVC request handling, Flyway, JPA and a PostgreSQL process participate in these tests. MockMvc dispatches requests inside the process. The test does not establish whether a proxy forwards a query string correctly or whether an installed application can authenticate a real caller. It also does not exercise upgrading a populated database from a previous release. List those distinctions when someone asks whether integration testing is complete.

When recreating this project from individual files, include test resources. The supplied Mockito configuration selects the subclass mock maker. A missing resource can surface as an agent attachment problem during test setup, even when the scenario itself never declares a mock. Follow the first meaningful cause in the exception chain. An application that has failed to initialize its test infrastructure has yet to answer the question about C1.

## 103.7 Break exactly one rule

Take a minute to design the smallest change that would make the opening incident possible. It should leave valid creation, ascending order, duplicate lines and empty results for unrelated customers alone. The most revealing alteration fits inside a method name.

The [challenge script](../code/chapter-103/challenge.ps1) copies the reference POM and sources into a fresh temporary directory. It adds [ExactMatchTest.java](../code/chapter-103/ExactMatchTest.java), runs that example alone, then changes the repository declaration and its service call to `findByCustomerIdStartingWithOrderByIdAsc`. The declaration and call must agree so that the second version still compiles. The test file stays untouched throughout both builds.

From the extracted book root, run the following command. The second Maven run should print a build failure. Wait for the outer script's diagnosis before deciding what happened.

```powershell
pwsh -NoProfile -File ./code/chapter-103/challenge.ps1
if ($LASTEXITCODE) { throw 'Investigate the exact-match experiment' }
```

![Figure 103.1. Distinguish a detected customer leak from a broken experiment.](images/chapter-103/decision.png)

[Mermaid source](images/chapter-103/decision.mmd)

The first run should print `PASS exact match and line order`. Each customer has one order with the same three lines. The test first establishes that C10 retrieves its own order. Then it retrieves C1 and compares the count, identity, customer and line sequence. This extra example deliberately uses one order per customer so that you can account for every row in the failure message.

In the altered project the longer reference still works. No other customer begins with C10. The request for C1 now retrieves both orders. Look for `C1 must exclude C10` and the expected and actual counts of one and two. The script reads the Surefire report and accepts the second failure only when it finds that signature for the chosen method. Expect the final message `DETECTED C1 leaked C10 in the modified copy`. The script removes the temporary project when it finishes.

A compiler error, a skipped example or a dead database would also deprive you of a passing test. None demonstrates that the example noticed the changed query. This is why checking only a nonzero exit code makes such a poor experiment. The same discipline applies to a much larger fault injection exercise. Decide which consequence should be observed before introducing a fault.

### Try a second prediction

Suppose both customers were named with unrelated prefixes, C1 and D2. Would the modified query fail this example? Each requested prefix would happen to identify only one customer. This version of the test could pass with the exact defect you introduced. Selecting C1 and C10 gives the example its power. Keep the reason for the pair in the review notes so a future cleanup does not replace these identifiers with two random strings.

## 103.8 Use convergence to find work left behind

Return to the live project after you have run `/speckit-implement` against the complete task breakdown. Resolve known unfinished tasks first. In the generated [convergence instructions](https://github.com/github/spec-kit/blob/v1.5.1/templates/commands/converge.md), the skill examines current code against `spec.md`, `plan.md` and `tasks.md` under the constitution. It considers previously checked work. It can find a discrepancy in a file that has remained unchanged throughout the present branch. A conventional review of the branch diff might miss it.

Before invoking the skill, inspect the active feature and any before or after hooks again. Record the current task file and check the working tree. A clean checkpoint makes the next comparison simple. Invoke the following in Claude Code.

```text
/speckit-converge
```

Read the reported findings against actual files. The installed instructions call for a summary before appending work. They distinguish four kinds of finding. Here is how you might apply them to alternative versions of this service.

| Finding | Evidence in a hypothetical implementation | Review question |
| :--- | :--- | :--- |
| Missing | No list operation | Which part of FR-003 can a clerk exercise? |
| Partial | A query returns matches without an explicit order | What ensures the promised sequence? |
| Contradicts | Repeated products are combined before saving | Can the original slip be reconstructed? |
| Unrequested | Creation starts emailing receipts | Who approved the external effect? |

For actionable findings, expect a new numbered convergence phase at the bottom of the task file. Existing identifiers and descriptions should remain intact. New tasks should refer back to their source. For a clean result the file should remain byte for byte unchanged. Inspect the diff yourself, including any effects of extensions. A skill instructed to append only cannot protect files against every action available to an assistant.

Suppose a finding recommends rejecting repeated products. Before invoking implementation again, open FR-001 and the example slip. That recommendation contradicts the approved behavior. Correct the mistaken assessment through your review process and explain why the proposed task was declined. Blindly executing every new checkbox would turn an assessment error into an application defect.

For a real gap, use the new task identifier to limit the next implementation request. Preserve an example that fails for the right reason, inspect the correction and repeat the clean verification. Run convergence again against the updated project. If repeated passes keep generating the same issue, compare the precise language of the requirement with the code and the assertion. You may have an ambiguous requirement, an unresolved defect or an assessment that keeps overlooking existing evidence. A further pass without new information is unlikely to distinguish them.

## 103.9 Hand the work to another engineer

Start a fresh review conversation and provide the reviewed baseline revision, the current feature path and the evidence from the clean run. Ask for an independent explanation of the solution.

> Trace the original slip through conversion, validation, commit and a new read. Identify which lines of code preserve duplicate products. Explain how the C1 query excludes C10 and which assertion would detect a substituted order. Check for changes to tests, ignore rules and build settings that weaken the evidence. Cite paths and observed facts. Leave the repository unchanged.

Use the answer to focus your own inspection. A useful review can name an unresolved concern without blocking this local exercise. For instance, returning all matching orders is an accepted decision for the small fixture. Exposing the same endpoint to a customer portal would require decisions about authorization and workload limits. Keep those decisions visible where anyone proposing deployment will see them.

The support engineer can now explain why the second receipt appeared in the altered service. She can show both identifiers, reproduce the prefix mistake and point to the assertion that caught it. The double click still deserves a conversation because two successful submissions genuinely do create two orders. She has separated two problems that looked identical on the original screen.

Chapter 104 introduces a request to cancel an order. The distinction between a repeated action and a second business event will matter again. Carry forward the working first feature, its four tests and the reviewed contract. Begin the next conversation by asking what a second cancellation should mean.

[← Chapter 102](chapter-102.md) · [Contents](contents.md) · [Chapter 104 →](chapter-104.md)
