# Chapter 104 · Extending Spec Kit for Order Cancellation

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XX · Greenfield Spring Boot Development with GitHub Spec Kit

[← Chapter 103](chapter-103.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-104/README.md) · [Appendix A →](appendices/appendix-a.md)

## Course workshop · Prove which decision survived

Continue with sessions 10–12 of the [workshop](../code/speckit-orders/order-service/docs/WORKSHOP.md). Read [the cancellation rules](../code/speckit-orders/order-service/specs/002-cancel-order/spec.md) before opening the implementation. Suppose support cancels the extra purchase and loses the connection. The next attempt carries a different explanation. Which words should appear on the receipt tomorrow?

In the B2B service, the first successful explanation and timestamp survive. The [acceptance script](../code/speckit-orders/order-service/scripts/uat.ps1) checks both through a running server. A repeat is a poor substitute for a concurrency test, however. The first transaction has already finished. To explore a collision, load a separate copy of the purchase before cancellation, cancel it through the API and attempt to save the old copy. Inspect staleWriter and staleConflict together. One establishes the database guard. The other checks how the web layer translates the exception.

Run these commands at the B2B project root on the default build.

```powershell
pwsh -NoProfile -File scripts/check.ps1 -PlanOnly
if ($LASTEXITCODE) { throw 'Review transition tasks' }
mvn clean verify
if ($LASTEXITCODE) { throw 'Tests failed' }
pwsh -NoProfile -File scripts/check.ps1
if ($LASTEXITCODE) { throw 'Evidence is incomplete' }
```

The extension connects six approved rules to six named assertions. Swap two entries in a disposable copy. Maven can still pass because the code has not changed. The evidence check should fail because a reviewer following the table would reach the wrong test. Restore the register and rerun the check before requesting review.

The numbered support exercise below uses its own report class and scripts. Keep those scripts with that snapshot. The full course workshop follows this chapter in the ebook.

## 104.1 Which of the two orders?

Priya has an answer to the question that opened Chapter 101. The customer has read out the identifier on the receipt they want to keep. The representative checks both identifiers, reads back the one to cancel and waits for confirmation. The customer agrees. The representative presses Cancel. The screen goes blank.

The first thing Priya wants to know is what the database says. The representative has a different question. “Can I press it again?”

Both questions deserve an answer before the team writes a controller. Knowing that a row changed can help diagnose yesterday's incident. Knowing what a second button press will do lets a representative finish today's call. The distinction matters whenever the service can commit a transaction and lose the response.

Open the [first feature](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/spec.md). Find the promise about repeated submissions. Each accepted submission creates a new order. Carry that rule over to cancellation without thinking and the second click could record a second reason, issue a second instruction or move a timestamp used to settle a dispute. The customer asked to cancel one specific purchase exactly once. The team needs to describe the effect of another attempt on that purchase.

This chapter follows a second change through GitHub Spec Kit. You will make a small, reversible change to the way the project generates tasks. You will also build an independent check that can reject an apparently complete change. The distinction between those two pieces of work is central to maintaining an engineering framework. A better template can help an author remember a condition. A reviewer still needs a way to notice when the resulting change omits it.

By the end you should be able to explain what happens after a lost response, demonstrate where a stale update fails, show which template Spec Kit selected and identify one release question that a green build leaves open. Keep a notebook nearby. The most useful observation in the exercise comes from a test that passed too early.

## 104.2 Reopen the contract before opening the editor

Start in the project you used for Chapter 103. Commit or otherwise preserve the reviewed first feature. For a short reading route open the [completed project](../code/speckit-orders/completed/) beside the [first snapshot](../code/speckit-orders/feature-001/). You can run Maven in either snapshot. Use your initialized working repository for the Spec Kit commands. The snapshots omit generated skills and scripts to keep the examples independent of a particular installation directory.

Look at the last few lines of the first OpenAPI document. The receipt schema constrains status to PLACED. A client generated from that contract may reject any other value. A developer could add an endpoint at a fresh path, leave every line of the list controller untouched and still break the representative's screen. The list now has a new kind of row to return.

This is why the first task in our second feature asks about readers. On paper cancellation looks like a write. At the desk it ends with a read. Which screen tells the representative that the order was cancelled? What will an older consumer do when the same order appears tomorrow? Where would you see an unknown status if a client library stopped before it rendered the page?

Ask a colleague to play the client maintainer. Give them three synthetic receipts with the three possible statuses. Ask them to predict what their parser will accept. If you have a real client test suite, run the fixtures through it. A common response to an unfamiliar status is a catchall label such as “Pending.” A screen that still loads can be more misleading than one that refuses the response. The clerk might promise dispatch on an order that has already been cancelled.

Record this compatibility decision in the plan. Our local project has no deployed consumers. The second snapshot includes a [contract delta](../code/speckit-orders/completed/specs/002-cancel-order/contracts/cancel.md) that changes the meaning of the list response. The earlier file remains a historical record of feature 001. For a published interface, issue a consolidated contract that consumers can validate and agree on an upgrade sequence before exposing new states. A repository containing two contradictory descriptions with no indication of precedence would leave every consumer to make that decision alone.

> **Remember** A feature can break an existing operation without editing its controller. Read the response schemas used by that operation whenever the set of possible stored values changes.

## 104.3 Ask the questions that change the outcome

Start a fresh Claude Code conversation in the working project. Check the active directory and Git status first. The previous feature's implementation notes can bias the next discussion. Give the agent a small problem with a named actor, a goal, a failure and some boundaries. Keep dispatch outside the implementation.

```text
/speckit-specify A support representative can cancel a confirmed order
before dispatch. Preserve the first reason and time. A caller may lose
the response and try again. The customer must be able to recover the
result from the order list. Explore the effects on existing readers.
Call this change cancel-order. Shipping is a fixture, not a new endpoint.
```

The reference directory is `specs/002-cancel-order`. Use the directory actually selected in your workspace. A project that has already created another feature may allocate a different number. Git branch naming and feature selection merit separate checks. A correct branch name on the terminal prompt does not demonstrate which directory a generated script resolved. We will inspect the resolved path before creating tasks.

Run `/speckit-clarify`. Resist the temptation to accept “make it idempotent” as a complete answer. Invite the representative to walk through three calls. In the first the customer says they placed the order twice. In the second the browser reconnects and submits the original form. In the third a colleague opens the record and enters “customer changed mind.” Which of those statements should appear in the receipt?

The decision here is that the first committed cancellation owns the reason. The colleague's valid request returns that receipt unchanged. Changing a recorded reason would require a correction process with its own permissions and history. That decision is easy to overlook when the model presents a neat update method that sets the two fields every time.

A second question concerns invalid retries. Suppose a client sends an empty reason for an order that is already cancelled. We require a valid request on every attempt. The empty submission receives 400 even when a valid earlier request succeeded. That lets the caller discover a broken form. It also means a client should retrieve the order through the list operation if it simply wants to learn its state.

A third question concerns the moment dispatch wins. For a shipped order the representative gets 409 and must review the current state. For an unknown identifier the response is 404. When two transactions originally saw PLACED, one may lose a version check. The losing cancellation can receive 409 even if a subsequent valid attempt would return a completed cancellation. That distinction between overlap and repetition is the heart of the exercise.

| Situation | Response | What the clerk should do |
| :--- | :--- | :--- |
| Invalid reason | 400 | Correct the form before submitting again |
| Valid request for an absent UUID | 404 | Confirm the identifier |
| PLACED and successful commit | 200 | Read the new cancellation receipt |
| Already CANCELLED with valid input | 200 | Use the existing receipt |
| SHIPPED or a conflicting write | 409 | Fetch the order list and inspect the matching UUID |

Check the [specification](../code/speckit-orders/completed/specs/002-cancel-order/spec.md) against the table. Two rows share an HTTP status yet imply different histories. If the only example for 200 starts with PLACED, the most important recovery behavior remains unspecified.

![Cancellation outcomes and the version check](images/chapter-104/decision.png)

[Mermaid source](images/chapter-104/decision.mmd)

Read the lower branch as a decision made by the database during a write. A Java comparison performed immediately after the initial read could succeed in both transactions. It cannot establish that the version will still match when either transaction writes.

## 104.4 Design a receipt that survives a round trip

Run the planning skill against the agreed behavior. The most useful constraint here is the need to reproduce the receipt from persistent state. If the service can only return it from memory, the second request may have nothing reliable to recover.

```text
/speckit-plan Keep the existing Java, Spring MVC, JPA, Flyway and
PostgreSQL stack. Compare the first GET schema with the new states.
Describe the transaction boundary, how a stale write is detected,
how a timestamp survives a database round trip and how a caller
recovers after a conflict. Identify the six tests in the reviewed
cancellation plan. Stop before task generation.
```

The [migration](../code/speckit-orders/completed/src/main/resources/db/migration/V2__cancellation.sql) adds two nullable columns. Existing PLACED rows have neither a reason nor a cancellation time. A database check requires both fields for CANCELLED and prohibits both for the other statuses. This catches a future writer that updates the status alone. It also gives us a useful question for the migration review. Could the old database already contain a cancelled row?

The first migration allowed CANCELLED as a stored value even though the first HTTP operation always created PLACED orders. An import, a maintenance script or a fixture could have inserted a cancelled row. Applying the constraint would then fail. A build against an empty database says little about this case. Ask the database owner to inspect an approved copy of the preceding schema before planning a rollout. The following read needs only the first migration.

```sql
select status, count(*) as order_count
from orders
group by status
order by status;
```

If the result contains CANCELLED, pause. Substituting the deployment time for an unknown cancellation time creates a plausible but false history. A migration may need an explicit representation for historical records or a reconciliation with an authoritative record. The local exercise starts from known synthetic data. We have no basis to invent a policy for missing historical evidence.

Now inspect the timestamp. Java can represent an instant with nanosecond precision. The database column in this project stores six fractional digits. Imagine a first response ending in .123456789 seconds. Even when the database stores the right business event, a reread cannot reproduce all nine digits. A literal comparison of the two receipts could fail. Some clients would interpret the difference as a new event.

The reference implementation truncates the instant to microseconds before assigning it. Both responses come from a value the column can represent. There is still a subtle boundary. That value indicates when the application recorded the cancellation inside its transaction. It does not establish the exact time of commit, the customer's click or the order of events across machines. If a dispute requires one of those other meanings, the specification needs to name it.

The reason field has its own boundary. “Five hundred characters” sounds clear until you paste in an emoji. The Java validation in this project counts UTF-16 code units. Many emoji occupy two units. A database limit expressed in characters can therefore accept text that the Java validator rejects. We define the limit in the contract, reject blank input and exclude the zero character, which PostgreSQL text cannot store. Accepted whitespace is preserved. A product team that wants to count user-perceived characters should choose a segmentation rule and test it with the actual client.

Ask `/speckit-checklist` to examine the meanings of time, length, retry and conflict. A useful checklist question is whether the specification states which reason survives a valid retry with different text. “Does the controller use validation?” belongs in a code review. At this stage a colleague should be able to answer the question without opening Java.

## 104.5 Make one project convention visible to Spec Kit

The team has six cancellation rules. Its reviews keep returning to the same practical difficulty. A task named “test cancellation” gives a reviewer no way to see whether the stale writer, invalid retry and absent order all have owners. An engineer has to open several files and reconstruct the intended tests before pointing out a gap.

You could add a reminder to every prompt. That would depend on each engineer remembering the reminder. In this project we instead customize the input used by the task generation skill. We want one short table in the task document. Each row associates a rule, a task and a test method. The team can inspect the intended coverage while the methods are still plans.

Open [install.ps1](../code/chapter-104/install.ps1). The script reads the bundled tasks template in the initialized repository, appends the project's instructions and writes the result under `.specify/templates/overrides/tasks-template.md`. It refuses to replace an existing override. If your team already maintains one, compare the files and agree on a single combined version. Treat the existing file as project code.

Why copy the whole template? In the PowerShell scripts supplied with Specify 1.5.1 the project override replaces the template at that priority. A file containing only a new paragraph can remove ordinary instructions about phases, task formatting and dependencies. Starting from the reviewed core preserves those instructions for the pinned version. The cost is responsibility for reviewing changes to the core on each upgrade.

The following exercise assumes you are in the initialized project with a second specification and plan. Set the lab path to the actual extracted directory. Check that the selected feature directory agrees with the one you intend to change. The code uses the exact reference name to make an accidental switch visible.

```powershell
$lab = Read-Host 'Absolute path to code/chapter-104'
$setup = '.specify/scripts/powershell/setup-tasks.ps1'
$raw = pwsh -NoProfile -File $setup -Json
if ($LASTEXITCODE) { throw 'Cannot resolve feature and task template' }
$before = $raw | ConvertFrom-Json
$expected = (Resolve-Path 'specs/002-cancel-order').Path
if ($before.FEATURE_DIR -ne $expected) { throw 'Review the active feature' }
$before.TASKS_TEMPLATE
pwsh -NoProfile -File (Join-Path $lab 'install.ps1')
if ($LASTEXITCODE) { throw 'Override installation failed' }
$raw = pwsh -NoProfile -File $setup -Json
if ($LASTEXITCODE) { throw 'Cannot resolve installed template' }
$after = $raw | ConvertFrom-Json
$override = (Resolve-Path '.specify/templates/overrides/tasks-template.md').Path
if ($after.FEATURE_DIR -ne $expected -or $after.TASKS_TEMPLATE -ne $override) {
    throw 'Unexpected feature or template'
}
if (!$after.TASKS_TEMPLATE_CONTENT.Contains('## Transition evidence')) {
    throw 'Missing project instructions'
}
$after.TASKS_TEMPLATE
```

Read the two paths. The first should normally point at the shared template in a fresh installation. The second must point at the local override. Inspect the content field as well. That field is what the generated tasks skill in this version tells the agent to use when it is available. Verifying only that a file exists could leave you demonstrating a customization that the workflow never reads.

Now ask Claude Code to run `/speckit-tasks`. Compare the result with [the completed register](../code/speckit-orders/completed/specs/002-cancel-order/tasks.md). Initially your boxes should be open. Review every association before authorizing implementation. Run `/speckit-analyze` and ask which behavior can survive a missing test. One useful finding would be that a persistence test alone cannot establish the status code returned to a losing HTTP caller.

The local convention reserves six consecutive task numbers for this particular exercise. Fixed numbers make a simple checker possible and deliberately expose its maintenance cost. If a colleague inserts an earlier task, the register may need review even though the product rules stayed constant. A wider rollout should keep stable rule identifiers, allow the task numbers to move and resolve the current associations from a separately reviewed policy.

> **Design decision** The template affects future task generation in the project. The companion checker targets one cancellation feature. Applying its six fixed rows to every subsequent feature would turn a useful review aid into a recurring source of false alarms.

## 104.6 A test that passes for the wrong reason

Return to the six planned methods. Before writing any cancellation code, run those methods against the first feature. The [chapter lab](../code/chapter-104/README.md) explains how to reproduce this with two snapshots. Copy the first feature into a new directory, then bring across only the completed OrdersTest file. It uses the existing entity and repository types, so the tests compile without a cancellation endpoint.

A successful compilation matters. If a test calls a Java method that has yet to be written, the compiler can only tell you that the method is missing. These tests speak through the existing web application and send a request to a new path. They can observe what a caller would experience before the feature exists.

The first time we ran this experiment, five new tests failed. Six had been added. The four original tests passed as expected. Which new test could possibly pass when no cancellation code existed?

The unknown order test sent a well-formed random identifier and expected 404 with a problem response. Spring MVC had no matching cancellation handler. The request reached resource handling, which also produced a problem response with status 404. A green test could therefore coexist with a completely absent operation.

Read the body before changing the assertion. In this run the detail referred to a missing static resource and included the request path. Our business contract says the service has looked for an order and found none. The two failures are indistinguishable to a client that sees only the status. They are quite different to the engineer deciding whether a feature has been delivered.

We required the documented detail `Order not found.` and reran the experiment. All six new tests failed. After implementation all ten passed. The change was small enough to miss in a review. It changed the meaning of the evidence considerably.

| Run | Existing tests passing | Cancellation tests passing | Observation |
| :--- | :--- | :--- | :--- |
| First attempt on feature 001 | 4 | 1 | The route was absent and the 404 assertion was too weak |
| Stronger assertion on feature 001 | 4 | 0 | All six new checks distinguished the missing behavior |
| Completed feature 002 | 4 | 6 | The reference implementation satisfied these checks |

Using an exact English sentence has a cost. A copy edit or translation would change the test. The small service explicitly promises this detail. A multilingual product would benefit from a stable problem type or application error code with separate localized text. If you make that change, revise the contract and test a machine-readable value that a generic routing error cannot accidentally satisfy.

There is a second lesson in the experiment. The independent checker would accept a successful XML entry called unknownOrder even if its assertions were weak. No amount of matching filenames or counting green cases can establish why a test passed. Running a test against a known missing behavior gives the reviewer a different kind of evidence.

## 104.7 Follow a cancellation through the transaction

Ask the implementation skill to work on the reviewed test tasks first. Stop to inspect failures. Then authorize the migration and implementation tasks. Give Claude Code the same boundaries that you applied to the reference exercise.

```text
/speckit-implement Work through T001 to T007 for feature 002 only.
Show the failure for each new test with the old service. Explain any
unexpected pass. Do not change the expected business outcomes or
implement T008 until I have reviewed those results.
```

Once the tests have earned your confidence, inspect the [order entity](../code/speckit-orders/completed/src/main/java/com/example/orders/PurchaseOrder.java). A valid request against a cancelled order returns immediately from the state change method. No new timestamp is assigned. An incompatible state raises a domain exception. A placed order receives the new state, reason and instant together.

The [service](../code/speckit-orders/completed/src/main/java/com/example/orders/OrderService.java) loads the order inside a transactional method. The loaded entity remains managed. Hibernate detects the changed fields when the repository flushes. No second call to save is necessary for this managed instance. The explicit flush brings a possible version conflict forward while execution is inside the repository call. The surrounding transaction still has to commit.

Follow the call back to the controller. The service constructs a response while the persistence context can still load the ordered lines. Spring's transaction interceptor finishes the transaction as control leaves the proxied service call. The controller receives the result if that succeeds. A failure can still occur later while writing the response to the network. That is exactly the gap the representative encountered.

Consider a retry after a new application process has started. There is no memory of the previous request in that process. The service loads the row, sees CANCELLED and constructs the same receipt from storage. This works because cancellation is terminal here. If the business later introduces reinstatement, an old retry may arrive after the order becomes eligible again. At that point the order identifier alone may be insufficient to distinguish an old intention from a fresh one.

Try to design that future change on paper. The representative cancels on Monday, a supervisor reinstates on Tuesday and a mobile application replays Monday's queued request on Wednesday. Would the second cancellation be legitimate? Which identifier could the client supply to distinguish the two intentions? Write the answers before deciding whether to retain request identifiers or require a precondition on the version. Reusing today's retry policy without those answers would quietly create a new business rule.

## 104.8 Force a collision without relying on a clock

Two people press different buttons. One cancels and one dispatches. A tempting integration test starts two threads, sleeps briefly and asserts that one failed. Such a test may run both operations sequentially on a slow machine. A pass might indicate that the second caller correctly saw the first caller's committed state. It would tell you very little about what happens when both read the old state.

Open `staleWriter` in [OrdersTest](../code/speckit-orders/completed/src/test/java/com/example/orders/OrdersTest.java). The test loads an order through the repository and holds on to the returned object after the read transaction ends. This is a detached copy containing the original version. It represents the state a dispatch writer might have seen before a representative cancelled the order.

Next the test performs a real cancellation through MockMvc. The service commits. The test changes the detached copy to SHIPPED and asks the repository to save and flush it. The copy carries an obsolete version. The test requires an optimistic locking failure and fetches the order once more to confirm that the original cancellation survived.

You can explain the critical property using a paper ledger. Write version zero next to PLACED. The first writer can change the row only if its expected version matches the stored version. After cancellation the stored version is one. The second writer still offers zero. Whether the provider detects the mismatch while merging the detached object or while issuing the update, the stale write must fail. The final read establishes that the winning state is intact.

Now reverse the question. Have we demonstrated that an HTTP cancellation which loses to dispatch receives 409? We have tested a previously shipped order through MVC. We have tested a stale dispatch writer through the repository. Neither test forces a cancellation request to read PLACED, wait for another writer to commit and then lose its own flush. The exception handler contains the intended mapping, but the two tests leave that precise route unexercised.

A stronger integration exercise would introduce a test-only coordination point after the cancellation read. Let an independent transaction commit the shipping update and increment the version. Then release the cancellation transaction and inspect its HTTP response. Use bounded waits, fail explicitly if either participant never reaches its checkpoint and reread the winning state from a fresh transaction. Keep the coordination mechanism outside the production interface. A public endpoint that pauses database transactions would create its own operational problem.

This is a useful finding to record at convergence. The project satisfies its teaching exercise and still has an outstanding release test. Anyone reviewing the work should be able to locate both statements without inferring one from the other.

## 104.9 Give the reviewer an independent check

From the completed project run the commands in the chapter lab. The first invocation uses `-PlanOnly`. It looks for the six expected identifiers in the specification, their precise rows in the register and the matching task descriptions. It permits open test tasks before implementation. A renamed method, a duplicated rule or a row assigned to the wrong test should lead to a conversation while the change is still cheap.

The full invocation requires the six test tasks to be checked and reads the Surefire XML file. It expects the four original methods and six new ones, each present exactly once under the expected class. A skipped method fails this check. That is a deliberate decision. A disabled stale writer test would otherwise make the report look reassuring while removing a key observation.

The [PowerShell checker](../code/chapter-104/check.ps1) is intentionally narrow. It compares a known Markdown layout and the output of one test class. Another team might use parameterized tests, distribute the methods across several classes or choose different task identifiers. A strict comparison should reject those changes until somebody reviews the new structure. A useful generalization would identify cases by stable scenario IDs and record exactly which test invocations covered each one.

Try three small faults in disposable copies. Change the CAN-01 row to point at rejectShipped. Leave T006 open. Add a skipped element to one test case in a copy of the report. Restore the original after each experiment. The reference checker rejected all three. Be careful about where you create the third fault. Never alter the evidence you intend to present for acceptance.

A fourth experiment is more revealing. Imagine keeping a successful report from yesterday, editing the service and running only the checker today. The checker has no independent knowledge of the commit that produced the XML. It could still accept the file. This is why the workflow starts with a fresh checkout, runs a clean build and stops on a nonzero exit before reading any report. In an organizational pipeline, retain the commit identifier, build environment and evidence together.

The [workflow example](../code/chapter-104/verify.yml) assumes a standalone service repository. Its paths differ from the surrounding book. The lab identifies the two files to place in that repository. Read the workflow before enabling it. The checks run code supplied by the proposed change, including Maven plugins. Keep the job isolated from deployment credentials and require independent review of changes to the workflow, checker and test expectations. A contributor able to change the rule and its proof in the same unreviewed patch could make a failing feature appear complete.

## 104.10 Review the extension as a product

In the first review, show the specification, reader compatibility decision, plan, transition register and intended tests. Ask a teammate to explain the lost response from the caller's perspective. In the implementation review, show the failure that originally slipped through, the revised assertion, the migration, the transaction boundary and the clean report. Two reviews can happen on one pull request or on separate changes. The important distinction is when the team can still change the intended outcome cheaply.

Run `/speckit-converge` in the active feature workspace after preserving the reviewed tasks. Inspect any proposed or appended work. The overlapping HTTP conflict scenario is a good candidate for a follow-up task. An agent that marks CAN-06 complete solely because it recognizes the method name staleWriter has missed the direction of the race. Ask which writer lost, where the exception appeared and which response the caller actually observed.

Before handing the customization to another team, demonstrate how to remove it. In a disposable project move only the local override outside the template directory and rerun the resolver. Check that the path returns to the original template and the added heading disappears. Existing task files should remain unchanged. Restore the override from the reviewed copy if you intend to continue using it. Reversing task generation policy does not reverse a database migration or rewrite a submitted order.

On the next Spec Kit upgrade, initialize a fresh project with the new version and compare its core tasks template with the previous core. Review the changes before reapplying the extra section. Repeat the resolver and fault exercises. If upstream now supplies an equivalent capability, consider retiring the local copy. An extension has earned its place only while its benefit exceeds the cost of keeping it accurate.

### Practice review

A teammate proposes removing the final database read from staleWriter because the exception is already asserted. What observation would be lost? The exception establishes that a particular operation failed. The reread establishes which state survived. Keeping both lets a reviewer detect an implementation that reports a failure after an unintended state change.

A second teammate wants to record a new timestamp on every retry to show that the customer called again. Where should that requirement go? Preserve the original receipt. If the business needs contact history, specify a separate record with an actor, purpose and retention decision. A second contact and a second cancellation are different events.

A third teammate wants to make the six-row register mandatory for a feature that changes only a display label. Ask which state transition needs protection. If there is none, document why the register does not apply. A rule that generates meaningless evidence teaches people to ignore the next meaningful exception.

## 104.11 Back at the support desk

Priya asks the representative to retrieve the customer's orders and match the confirmed identifier. The order is CANCELLED. Its receipt shows the first reason and the recorded time. The other order is still PLACED. The representative can explain what happened without guessing which row arrived first or relying on a browser that lost its response.

That answer brings together the work of four chapters. A reproducible project made it possible to investigate. A precise specification separated two similar purchases. A deliberately broken lookup showed why an exact match mattered. A project template made the recovery cases visible before coding began. The test that passed too early taught the team to check what a green result actually meant.

If you demonstrate this work to another engineer, start with the blank screen. Ask them what they would promise the customer. Then open the requirement, the task, the test and the implementation that support that promise. Finish with the remaining race and the experiment you would run next. That sequence gives a reviewer something far more useful than a list of commands you know how to type.

[← Chapter 103](chapter-103.md) · [Contents](contents.md) · [Appendix A →](appendices/appendix-a.md)
