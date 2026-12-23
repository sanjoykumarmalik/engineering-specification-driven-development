# Chapter 94 · Phase-Based Spring Boot Implementation with GSD

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVIII · Greenfield Spring Boot Development with GSD

[← Chapter 93](chapter-93.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-94/README.md) · [Chapter 95 →](chapter-95.md)

## 94.1 The build failed exactly as planned

At the end of the first reservation wave, Maya sends Ravi a message. “I got a purchase for an item we don't have.” A minute later the developer running the workshop sends another. “The exercise passed.”

Ravi opens the Maven output. The build has failed. He wonders whether the developer saw a different run.

There are three perfectly compatible observations here. The service accepted a purchase it should have refused. A test identified the mistake and failed. A teaching script recognized the precise set of failures the team had chosen to introduce. If all you keep is the last line of the terminal, the next person may have a very different understanding of the state of the service.

Our task in this chapter is to turn the plans into working software and retain enough evidence to explain what happened at each boundary. You will observe a database being prepared from scratch, follow an incorrect stock decision through three tests and inspect a repair that changes one statement. The interesting part of the exercise is how many other things must stay the same for the comparison to mean anything.

### Choose which project you are touching

The live GSD route uses your project in Claude Code. The framework coordinates execution of the plans you approved, and the results depend on those plans, your environment and the choices made during implementation. The project may acquire new Java classes, task commits, summaries and verification records. Read them as you would review another engineer's work.

The replay performs a different job. It assembles known source files from the book in a separate directory and runs real Maven builds against them. Each step gives everyone in the workshop the same starting point. The script never asks a model to invent code. A replay result cannot tell us what your assistant would have generated. It can teach us what to look for in the implementation it actually produced.

Follow the replay all the way through Green even if your live project takes a different route. The offline exercise gives us a shared problem to diagnose. If you follow both routes, keep a separate record for each. A successful run against the reference source cannot establish that your independent implementation satisfies the same criteria.

![Migration evidence admits a failing baseline. Only the named failures justify the repair experiment, followed by an independent input comparison.](images/chapter-94/decision.png)

*Figure 94.1 · A failure has to be identified before it can teach us anything about the repair.* [Mermaid source](images/chapter-94/decision.mmd)

### Order Service workshop · Reconstruct the two milestones

The [workshop instructions](../code/gsd-order-service/README.md) include a reversible source patch. Use it on a disposable copy. The first version contains the domain, API and history query. The second adds the outbox, delivery adapter, request replay and documentation profile. Reversing the patch changes source files. It cannot undo a database migration. Start with an empty database and move forward once.

In the live project, run `/gsd-execute-phase 1 --wave 1` after reviewing the plan. Open a fresh context for dependent work. For each task inspect the actual commit with `git show --stat HEAD` and compare its files with the plan. A change to Money and a database migration deserve separate explanations. If two workers need to edit the same test class, order the tasks. Even independent workers must have separate build directories and databases. Two Maven clean operations can remove one another’s compiled files.

Use [the plan checker](../code/gsd-order-service/scripts/plans.ps1) against the completed example. It checks nine plan structures, the wave indexes and listed paths. The initial two phases each have two waves. Later phases each have one. Read the summaries critically. These are retrospective teaching records. A generated summary cannot establish which commit produced the current JAR.

Try an upgrade with one real row. Create a v1.0 order, keep its identifier, stop the process and apply the forward patch. Start v1.1 against the same disposable database. Compare the entire recovered receipt. V3 creates the local event table and V4 stores request receipts. A historical order remains available without inventing a new OrderPlaced event. A backfill would need its own decision about which consumers should see old purchases.

If you pause here, save the current source revision, database migration level and the next check. A fresh session that knows only the Java revision could mistakenly start the old application against a newer database.

## 94.2 Prepare the first handoff

Open a PowerShell 7.4 terminal at the extracted book root. Use the new replay location created by the Plan step in Chapter 92. The commands below assume the original directory choices. Edit the variables to match your actual workspace. Keep the terminal open to retain the locations of your evidence.

```powershell
$book = (Get-Location).Path
$live = Join-Path $HOME 'orderflow-live'
$trial = Join-Path $HOME 'orderflow-replay'
$runner = Join-Path $book 'code/gsd-orderflow/replay.ps1'
$record = Join-Path $book 'code/chapter-94/record.ps1'
$folder = Join-Path $HOME ("orderflow-observations-" + [guid]::NewGuid())
Get-Content -LiteralPath "$trial/.replay-state"
Get-Content -LiteralPath "$trial/.planning/phases/01-foundation/01-01-PLAN.md"
mvn -version
if ($LASTEXITCODE) { throw 'Check Maven and the Java installation' }
```

The state should say Plan. If it names a later stage, stop and establish what was already done. You can keep the existing workspace and run the Plan step in a new location to begin a second experiment. The old evidence may be exactly what you need to explain why a later run looks different.

The state file is a local teaching aid maintained by the [replay script](../code/gsd-orderflow/replay.ps1). GSD maintains its own planning records. Changing the teaching marker by hand would tell the script a story about your directory that might be untrue. Leave the marker, the planning files and the source tree under the control of the script. Put notes, screenshots and review documents outside the trial directory.

Choose the database profile now. The examples below use the native PostgreSQL fixture under a regular user account. If you need the Docker route, add `-Containers` to each build step, including Release later. The script checks the prior stage and profile. This keeps a repair from being compared against a baseline accidentally produced with different infrastructure.

### Check the live starting point separately

If you are running Claude Code, open the live project in a different VS Code window. Read the most recent decisions, inspect the approved phase and identify any unrelated changes. A clean project at the beginning makes it much easier to explain the first commit. Keep unrelated work safely in its own location before continuing.

```powershell
git -C $live status --short
if ($LASTEXITCODE) { throw 'Check the live repository' }
Get-Content "$live/.planning/STATE.md"
Get-ChildItem "$live/.planning/phases" -Filter '*-PLAN.md' -Recurse -File |
    Select-Object FullName
```

In the live session choose the eligible phase from this inventory. With the reference numbering, the first command is `/gsd-execute-phase 1`. Before authorizing work, confirm that the plan is the one you reviewed. Check how the workflow is configured to advance and keep a review point before reservation begins. If you still need the discussion or plan for this phase, return to Chapter 93 first.

What should an executor receive in a fresh session? Give it the plan, the approved decisions and the relevant project context. Ask it to identify the required proof and the boundary it must leave alone. A capable developer could probably invent an endpoint at this point. The foundation milestone can be reached without one. A fresh context is useful precisely because it makes missing instructions easier to spot.

## 94.3 Start with a database you can throw away

A brand-new service has no customers, so the team is tempted to put the database work aside until the first controller exists. Consider the cost of learning, after several hundred lines of Java, that the migration tool cannot locate the schema or that the workstation cannot start PostgreSQL. A small first build gives those failures a place to surface on their own.

From the book terminal, run Foundation.

```powershell
pwsh -NoProfile -File $runner -Destination $trial -Step Foundation
if ($LASTEXITCODE) { throw 'Inspect the foundation failure' }
Get-Content "$trial/.replay-state"
Get-Content "$trial/src/test/java/com/example/orderflow/FoundationTest.java"
Get-ChildItem "$trial/target/surefire-reports" -Filter 'TEST-*.xml'
```

The script introduces the Maven descriptor, application entry point, application settings, migration and the fixture support needed for the exercise. The temporary [foundation test](../code/gsd-orderflow/FoundationTest.java) uses Flyway and a JDBC connection directly. You have a Spring Boot project on disk, but this particular result does not depend on a controller, a repository or a running web server.

Read the method named emptyStoreCanBeMigratedTwice. It opens an isolated test database and configures Flyway with that database's connection information. The first migration operation must apply one migration. The second must apply zero. The test then validates the migration information and reads a count from stock, purchase_order, order_line and outbox. All four begin empty.

### Interpret zero correctly

There are two different zeroes here. When Flyway reports zero migrations on the second pass, it has found no pending migration to apply to the database it just prepared. When the stock query returns zero, no stock row exists in the new fixture. A query against a missing table would fail instead. Each observation removes a different possible explanation for a later problem.

A reviewer asks whether running the same migration twice proves the SQL script is safe to run repeatedly. Read the test again. The second call goes through Flyway, which knows the first application was recorded. It does not directly execute the raw CREATE TABLE statements a second time. This distinction can save you a confusing incident when someone tries to reproduce the deployment by pasting the original SQL into a console.

Now imagine a second migration that adds an index. The empty database would legitimately receive two changes on its first pass. The test would fail. In that project the expected migration inventory has changed and deserves a deliberate update. Here we keep a single baseline. A self-adjusting assertion that accepts any positive number would make it harder to notice an unexpected second migration.

### Inspect a boundary the test leaves open

Open the migration in VS Code. Find the constraint on the available stock balance. Which operation does it rule out? Which invalid purchase could still occur without breaking it? Keep your answer in the [handover sheet](../code/chapter-94/handover.md). We will revisit it when the last unit is sold.

The foundation does not populate the store. This is a convenient point to ask where product data comes from. The application tests will create synthetic rows. A real installation needs an agreed source of catalog data and inventory authority. Quietly seeding five units of A in the migration to make a demonstration work would place fictional stock in every fresh environment that uses that migration.

Record the migration observations while the report is available. Each later clean build replaces the evidence under target. If the live workflow reports success, compare its actual checks with the foundation question. A generated test that only starts an application context may leave the second migration and empty inventory questions unanswered.

## 94.4 Run the first reservation wave

In the live workspace, bring the reservation discussion and plan through review before choosing execution. Inspect the plan index and confirm the wave numbers. With the two-wave teaching design, use `/gsd-execute-phase 2 --wave 1` in Claude Code. The wave filter lets you review the first result before the second plan runs. Under the recorded command contract, outstanding plans still matter to phase completion.

Your live plan might implement correct reservation immediately. If it does, leave that implementation intact and use the supplied replay for the deliberate failure. There is no value in inserting a known bug into a real delivery branch simply to imitate a teaching exercise. The engineering question is whether the tests are capable of distinguishing the error.

### Watch the state change

In the book terminal run Red. Expect the underlying Maven test run to fail. Read the final status of the wrapper separately before deciding what to do next.

```powershell
pwsh -NoProfile -File $runner -Destination $trial -Step Red
if ($LASTEXITCODE) { throw 'The expected failing baseline was not established' }
Get-Content "$trial/.replay-state"
$reports = Join-Path $trial 'target/surefire-reports'
Get-Content "$reports/com.example.orderflow.OrderFlowTest.txt"
```

The full starter has arrived in the replay directory. The temporary foundation test is removed as the regular application suite takes its place. The database support and migration remain. You should now find eight application tests and one architecture test. The absence of a tenth test is part of this particular transition between fixtures.

Would you remove a useful migration test from a team service? I would ask which ongoing obligation would otherwise be lost. The regular tests exercise startup against a fresh database. They do not necessarily repeat the explicit second migration check. A team wishing to keep it can adopt the foundation test as a separate maintained check and update the inventory under review. The frozen exercise intentionally uses the same nine ordinary tests as the established OrderFlow project.

The test run returns a nonzero result because three assertions fail. The replay expects the Maven failure exit code, the named cases, the inventory of nine identities and the absence of skipped or broken cases. An unexpected compilation failure, a missing report or a test setup error cannot satisfy that requirement. The wrapper returns success when the planned failing experiment was observed.

That distinction is easy to lose in automation. A service delivery job must never promote this intermediate build because a teaching command succeeded. Keep the red demonstration in a controlled environment and name the result after the experiment. A useful label is “starter defect reproduced.” The simple word “passed” would put Ravi back where he started.

## 94.5 Diagnose the three failures before changing anything

Ravi asks the assistant for an explanation. It suggests adjusting the concurrency harness. Twenty requests may have overloaded the connection pool, it says. Another engineer wonders whether the error handler mapped an exception to the wrong status. Before following either suggestion, inspect the three assertions together.

| Case | Expected observation | Observation in the faulty run |
| :--- | :--- | :--- |
| ac2RollsBack | Conflict on the two-line basket | 201 Created |
| ac3LastUnit | One successful creation | Twenty successful creations |
| unavailableCatalog | Short B wins before missing Z | 422 for the later catalog problem |

A busy connection pool might affect how long a request waits. It is a poor explanation for twenty successful purchases against one available unit. A response translation mistake might explain one incorrect status. Why would it also cause the service to reach an entirely different catalog branch? The cheapest next investigation is to follow the decision all three examples have in common.

### Trace a single request

Read the two Java classes in the replay. The first makes a stock decision. The second decides whether the purchase can continue. Use a read-only inspection until you are ready to compare the reviewed repair.

```powershell
$java = Join-Path $trial 'src/main/java/com/example/orderflow'
$servicePath = Join-Path $java 'application/OrderService.java'
Get-Content -LiteralPath "$java/persistence/Stock.java"
Get-Content -LiteralPath $servicePath
Get-Content -LiteralPath "$java/api/OrderAdvice.java"
```

Start with the basket containing one A and one B. There are five available units of A and no B. The stock object accepts the first request, reducing its managed value. The next stock object cannot supply B. It returns false and leaves its own balance at zero. If you stop your investigation here, the stock object appears to be doing exactly what it should.

The service invokes reserve without using the answer. It can proceed to construct the purchase after a false result. The HTTP layer is quite capable of returning a successful response because the application has given it a successful order. Changing the error advice would do nothing to create a refusal that never occurred.

Be careful when describing what you observed. The first failed assertion in the two-line test is the status check. Later assertions in that method may never have executed. The source trace tells us what we expect to have happened to the earlier stock. If a reviewer needs direct evidence about the faulty database state, run a separate diagnostic example in a disposable copy that records the state before asserting the status. Do not present an assertion that was skipped by control flow as an observed result.

### Trace the other nineteen buyers

For the last-unit case, the fixture changes A to one available unit. Twenty workers wait for a common start and each sends a request for one. One buyer can consume the available unit. A later caller can obtain the row lock, read a balance of zero and receive false from reserve. The faulty service still authorizes the creation of a purchase.

Imagine slowing the experiment down until every request runs one after another. Would the defect go away? No. The first caller could reserve the unit. Each later call could encounter the refusal and ignore it. Concurrency makes the customer consequence vivid, but the simplest reproduction of this particular error needs only a single request for unavailable stock.

This is why the nonnegative constraint from Foundation looked reassuring. The stock object does not subtract a quantity it cannot supply. The balance can stay exactly zero while the application creates more purchases. A guard that watches only the sign of the balance misses the disagreement between inventory movement and obligations to customers.

When a teammate asks whether the locking strategy is broken, answer carefully. The observed problem has an explanation that requires no simultaneous access to an unlocked row. The repair we are about to make addresses the ignored refusal. We still need to review the lock behavior and run contention checks. A verified application decision and a correct concurrency design protect different parts of the promise.

### Explain the unexpected 422

Take the mixed basket from the planning meeting. The service reaches B before Z. B is active but short. The ignored refusal permits the loop to continue. When the next lookup finds no Z, the catalog branch raises a different refusal, which is translated to 422.

A developer inspecting only the last exception might try to change every missing product into a shortage. That would harm a basket containing only Z. The original catalog case is a useful control. Preserve the distinction between an absent item and an item that is available in the catalog but currently out of stock.

Ask a fresh Claude Code session for a diagnosis before giving it permission to edit. Provide the failing report and the reviewed service paths in your own disposable implementation workspace. A manual reviewer can answer the same prompt.

> Explain the three observed failures with one possible change. For each case, identify the first place where actual control flow differs from the required decision. State which assertions did not run after the first failure. Predict what would happen if we changed only the exception mapping. Leave the source and tests unchanged.

A persuasive answer connects a returned boolean to the next statement in the caller. It should also say why the ordinary successful purchase still works. If the proposed repair involves changing the lock mode, the fixture quantities and the HTTP advice together, ask which observation demands each extra change.

## 94.6 Preserve a before image

The green build will clean the target directory. Save the facts you need while the red evidence is still present. The [chapter recorder](../code/chapter-94/record.ps1) reads the POM and source tree, the named test results and the selected profile. It writes a small JSON record to the separate review directory chosen earlier. This is a book exercise, independent of GSD's own execution summary.

```powershell
pwsh -NoProfile -File $record -Trial $trial -Folder $folder -Stage Red
if ($LASTEXITCODE) { throw 'Review the baseline before the second wave' }
Get-Content "$folder/Red.json"
Copy-Item -LiteralPath $servicePath -Destination "$folder/OrderService.before.java"
```

The snapshot records file digests and case outcomes. It leaves out raw test logs, machine properties and assertion messages. Keep a sanitized note of the three actual discrepancies yourself. Knowing a case failed will never tell you whether it received a 201 or a 422. If you need to retain the original reports, follow your project's handling rules for diagnostic output.

Why copy the service file separately? A digest can tell you that two inputs differ. A code review needs to explain the difference. We want to see the exact decision that changed and connect it to each customer outcome. The saved source is also useful if the second implementation takes longer than expected and somebody else has to conduct the review.

### Make the first task commit useful

In live GSD work, examine the task commits and the plan summary before the next wave. An atomic task commit should represent a change another engineer can understand and review together. A test and the fixture it depends on may belong together. Splitting them by file type can create a revision that never had a chance to compile.

Read the history from the live project. The following commands assume it already has commits. Choose the task revision from the displayed list. The latest committed change might be a planning update rather than a change to the service.

```powershell
git -C $live log -8 --oneline
if ($LASTEXITCODE) { throw 'Inspect live history' }
$change = Read-Host 'Enter the task commit ID shown in the history'
if ($change -notmatch '^[0-9a-fA-F]{7,64}$') { throw 'Use a displayed commit ID' }
git -C $live show --stat $change
if ($LASTEXITCODE) { throw 'Check the selected revision' }
git -C $live show $change -- src pom.xml
if ($LASTEXITCODE) { throw 'Inspect the task changes' }
```

A concise summary should connect the task to its evidence and identify deviations. If a first-wave plan deliberately establishes a defect, the summary must distinguish completion of that experiment from acceptance of the service. A task that should have produced a working feature but encountered a real failure is still incomplete. Recording the failure accurately can save the next engineer an hour of investigation.

## 94.7 Execute the repair and compare the result

If your approved live phase has the same division of work, use `/gsd-execute-phase 2 --wave 2` after reviewing the first wave. The executor needs the agreed decision and the observed failures. It should be able to reconstruct both from project files and approved evidence. An earlier assistant's private reasoning is unnecessary.

For the replay, run Green from the book terminal. It replaces the reviewed application service file with its reference implementation. It then invokes a clean Maven verification, checks the inventory and exercises the report controls introduced in Chapter 89. Follow it with the second snapshot before moving to the release exercise.

```powershell
pwsh -NoProfile -File $runner -Destination $trial -Step Green
if ($LASTEXITCODE) { throw 'Inspect the new service and its reports' }
pwsh -NoProfile -File $record -Trial $trial -Folder $folder -Stage Green
if ($LASTEXITCODE) { throw 'Check scope, profile and test identity' }
Compare-Object (Get-Content "$folder/OrderService.before.java") (Get-Content $servicePath)
Get-Content "$trial/.replay-state"
```

The recorder expects the same profile, the same nine test identities and the same POM and source file names. Exactly one file digest may change, and that file must be OrderService.java. You should find the ignored call replaced by a condition that throws the shortage refusal when reserve returns false. Compare the line difference yourself. A rule allowing a change to one file still allows a great many possible edits inside it.

The Green result should show all nine checks passing. Six altered report sets should be detected. These are separate demonstrations. The application tests examine service behavior and a structural dependency rule. The altered reports exercise the evidence reader. Counting them together as fifteen order tests would misrepresent what the team learned.

### Read the successful cases again

Start with the two-line refusal. This time the status check should let the method reach the assertions for the reported SKU, the available quantity and the absence of unintended records. Trace the unchecked refusal out of the service operation. The HTTP advice supplies a conflict response after the transaction has encountered the failure.

Move to the last unit. One worker should receive a creation response and nineteen should receive conflicts. The test also reads the final stock value and counts the purchase, line and creation records. A controller that simply translated some successful purchases into conflicts after writing them would have trouble satisfying those observations.

The mixed catalog case should now stop at B. An isolated absent or inactive product must still produce its own catalog response. A good reviewer looks at both sides of that distinction. A corrected first failure is only useful if the remaining paths keep their earlier meanings.

Finally, look at ac4OutboxFailure. The database deliberately refuses an outbox insert. The test checks that the failure came from the expected constraint and that no earlier effects survived. It was already passing on the starter because its basket had sufficient stock. Keeping it green after the repair tells us something valuable about the unchanged path beyond reservation.

### A review that begins in a fresh context

Move to another terminal and close the tabs showing the implementation. Ask a colleague to act as the next plan executor. Give them the phase context, the second plan, the summary of the first wave and the current service revision. Withhold the original chat. How would they establish that order creation still depends on successful inventory admission?

A good place to begin is the call to append. Trace backwards through the loop and name each exit that prevents execution from reaching that call. An unavailable product stops the lookup path. An active product with insufficient quantity stops the reservation path. A duplicate SKU was already rejected when the sorted collection was assembled. The request still has to pass the HTTP boundary before any of these paths are possible.

Now introduce a plausible maintenance change. A new developer suggests moving the append call outside the service transaction to shorten the time spent holding stock locks. Ask your reviewer to predict which observation would become unreliable. If stock commits before the creation event can be recorded, the later failure may leave an inventory adjustment without a corresponding purchase. The outbox constraint experiment gives the reviewer a concrete example to demand before approving the change.

This is a useful way to assess the quality of an execution summary. If the summary only says that exception handling was fixed, the next engineer may see no reason to keep the append operation inside the boundary. A summary that names the late failure and its required effect gives the engineer a reason to challenge the proposal and a way to measure its consequences.

### Where the comparison ends

Two locally editable JSON files cannot prove who approved the change, where the original checkout came from or whether a deployed image contains the inspected code. The recorder is a way to teach careful comparison. The shared runner also checks the supplied files against the teaching sources. Neither replaces an independent build and an accountable release process.

A different machine may report a different elapsed time or a different order of test execution. Those differences do not disturb the comparison as long as the required outcomes and the agreed inputs hold. A change in the database route, an added class or a skipped method changes the question. Start another named experiment when you need to investigate one of those differences.

## 94.8 Recover a session that stopped halfway

Suppose the workstation restarts while the second wave is running. The developer remembers seeing a successful compile but cannot remember whether verification finished. Start by identifying which workspace was interrupted. The recovery procedure depends on that answer.

In the live project, compare the working tree, recent commits, planning state and any plan summary. A commit can exist before the summary that describes it. A summary can quote a command that the next reviewer cannot reproduce. If the earlier session was deliberately paused with `/gsd-pause-work`, use `/gsd-resume-work` and inspect its proposed starting point against those observations. After an abrupt stop, keep the surviving work and establish what actually completed before approving more changes.

In the replay, read the teaching marker and inspect the files. A step writes its marker after its checks succeed. The filesystem may already contain new inputs if a build stopped before completion. Preserve the directory for diagnosis. Use a new destination and repeat the approved sequence when the old state and files disagree. The script refuses unexpected edits so that your work remains available for inspection.

### A small interruption drill

Run this drill on paper first. The marker says Red, the service contains the new shortage condition and the reports directory is empty. Write down two explanations. The process may have reached the clean step and then stopped. Somebody may also have edited the service by hand and removed the reports. The available files do not establish which explanation is true.

What can you say with confidence? The current directory cannot serve as the original red specimen. It also lacks evidence of a successful green run. If you saved the first snapshot and the earlier source outside the replay, you can compare the surviving file with the original and describe what changed. Keep the distinction between recovering information and authorizing execution. Finding the expected line in a Java file does not tell you which program last ran.

Repeat the drill with a different observation. The live history contains a task commit and complete verification output, but no summary. Read the revision and reproduce the checks if necessary. Reconcile the missing execution record with the workflow before asking another agent to repeat the task. A second implementation can obscure a perfectly good first result. Explain why you chose to resume, rerun or restart, and keep that explanation with the evidence you recovered.

### Exercise · A report without a repair

An engineer brings you a clean nine-test report but has lost the earlier service file. Another brings a one-line diff and no verification result. Can you combine the two to accept the change? First ask whether the evidence came from the same revision, fixture and profile. If those facts cannot be established, repeat the verification against the exact candidate you intend to review.

Now imagine both engineers give you the same candidate revision. Their reports agree, but the failing baseline used an older version of the test class. You may have useful evidence that the current candidate meets today's tests. You have weaker evidence that the single service edit caused the difference. Run both versions against the same approved checks in isolated copies if that causal claim matters.

### Leave the next engineer a useful sentence

Try describing the outcome without naming a framework. “With five A and no B, a request for one of each now receives a conflict naming B, and the earlier balance of A remains five.” Follow it with the case that could have proved you wrong, the record of the tested change and the most important unresolved boundary.

The next reviewer can reconstruct that sentence from the test and the service. They can also see that an order creation row says nothing yet about a delivery to a broker. Keep the replay at Green and leave the review materials outside it. Chapter 95 will examine how to make a question like this part of the team's GSD practice. Chapter 96 will ask what else the operator needs before accepting a release.

[← Chapter 93](chapter-93.md) · [Contents](contents.md) · [Chapter 95 →](chapter-95.md)
