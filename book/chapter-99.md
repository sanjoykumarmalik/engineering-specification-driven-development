# Chapter 99 · Implementing Spring Boot Features with OpenSpec and Claude Code

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIX · Greenfield Spring Boot Development with OpenSpec

[← Chapter 98](chapter-98.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-99/README.md) · [Chapter 100 →](chapter-100.md)

## 99.1 The first task ends with a failed build

“I can make the build pass before lunch,” Ravi says.

Meera looks at the first item on the OpenSpec checklist. She would like him to leave it broken until she gets back.

The request sounds odd until you read the task. The team has agreed to demonstrate a particular reservation defect. If Ravi fixes it immediately, Meera will return to a passing application and a plausible account of what went wrong. She wants to see the buyer receive a confirmation for a basket the warehouse cannot supply. She also wants to know whether the tests would notice.

Open the [implementation checklist](../code/openspec-orderflow/change/tasks.md). The first task asks for three specific failures in a set of nine tests. The second asks for a working transaction. The third asks the team to challenge the evidence it intends to pass to a reviewer. An assistant eager to finish the feature could race through all three in one session. We will interrupt the work at the point where another person can learn something from the failure.

The skill you are practicing is deciding what an assistant should be allowed to conclude after each step. At the first checkpoint it can say the defect is reproducible. At the second it can describe the effect of a repair. At the third it can identify a candidate for review. None of those decisions tells a customer that a parcel is on its way.

### Two routes through the exercise

Continue with the two workspaces from Chapters 97 and 98. In the live project you can work with Claude Code on a change you have reviewed. In the trial you can reproduce a known sequence with a local build and the installed OpenSpec CLI. The live session is optional. Read each proposed request to the assistant as a question you can also answer by inspecting the files yourself.

The trial should have reached Propose. It contains an active change named `add-order-placement`. There is no application yet. In a few minutes the Red step will introduce the entire teaching starter, including its deliberate error. The single line you will subsequently repair is a small part of a larger delivery. Someone still needs to review the application that arrived with it.

Keep the trial and the live project apart. The trial scripts expect the supplied documents, sources and test inventory. The live project may legitimately differ. A team that chose a different error policy during discovery must reconcile that decision before borrowing the supplied tests. Running the tests against a different promise can turn a useful disagreement into a misleading bug report.

## 99.2 Read what OpenSpec is asking you to do

Return to the extracted book root in PowerShell. Keep the absolute CLI path you recorded during setup in `$cli`. On Windows, use the reviewed local command file from your tooling installation. The following commands inspect the trial and return you to the book directory.

```powershell
$book = (Get-Location).Path
$trial = Join-Path $HOME 'orderflow-os-replay'
$runner = Join-Path $book 'code/openspec-orderflow/replay.ps1'
$change = 'add-order-placement'
if (!$cli -or !(Test-Path -LiteralPath $cli)) { throw 'Restore the local CLI path from setup' }
Push-Location $trial
try {
    $stateText = & $cli status --change $change --json
    if ($LASTEXITCODE) { throw 'Check the active change' }
    $state = $stateText | ConvertFrom-Json
    $state.artifacts | Select-Object id, status
    $applyText = & $cli instructions apply --change $change --json
    if ($LASTEXITCODE) { throw 'Check apply instructions' }
    $apply = $applyText | ConvertFrom-Json
    $apply.progress
    $apply.tasks | Select-Object description, done, sourcePath, line
} finally { Pop-Location }
```

Look at the two outputs together. OpenSpec can see a proposal, a design, a specification and a task list. The task list itself is a completed planning artifact. Inside that file are three pieces of unfinished work. A colleague who reads only the artifact table may tell you the change is done before a single line of Java exists.

Find the first task's source path and line. Imagine that an architect now inserts an extra review item above it. The line number you copied into your notes refers to a different piece of work. A safe implementation session retrieves the current instructions again and checks that the words still match the intended action before ticking a box. The generated apply skill in this version explicitly calls for that check. It is worth doing even in a one-person project where a formatter or another terminal might have changed the document.

### Give Claude Code a small first assignment

Open the live repository in a separate VS Code window. Read the generated `.claude/skills/openspec-apply-change/SKILL.md` and confirm that its project selection and task instructions suit your installation. Check which executable a command named openspec will resolve in the assistant's shell. An absolute path held in a PowerShell variable in another terminal is not automatically available to a tool running in that session.

Begin with an inspection request. Keep this first turn separate from the request to implement a feature.

> Inspect the active change add-order-placement in this repository. Read the proposal, design, delta specification and current apply instructions. Tell me which parts of the basket decision the HTTP layer can establish and which need a database observation. Identify the first task, its source location, the evidence required to close it and the observations we would lose if the implementation were repaired immediately. Leave the project unchanged.

A strong answer should mention the conflict response, the earlier stock balance and the absence of new order effects. It should identify at least one operation a test has to perform outside the response body. If the assistant immediately proposes adding a new retry system, ask it to find the approved requirement. A storefront might eventually need that work. Introducing it now would change what a second request means in the last-unit experiment.

### Resolve an ambiguity before granting write access

The classroom task says to build the teaching starter. The starter lives in the book. A blank live repository cannot conjure that artifact from its name. Decide how the team will obtain the initial implementation. If you want the same controlled defect, inspect and import the supplied sources. If you want an independently generated implementation, supply a suitable first task that describes the work you actually intend to perform.

For a controlled live exercise, start with a disposable project that has the reviewed change and no application files. Inspect the [starter build](../code/orderflow/starter/pom.xml) and its sources, then use the following copy operation from the book terminal. Do this only in the live project selected for that route. The trial obtains its own copy through the replay script.

```powershell
$live = Join-Path $HOME 'orderflow-os-live'
$seed = Join-Path $book 'code/orderflow/starter'
if (!(Test-Path "$live/openspec/changes/add-order-placement/tasks.md")) {
    throw 'Check the live change name and location'
}
foreach ($name in 'pom.xml','src','target') {
    if (Test-Path -LiteralPath "$live/$name") { throw "Review existing $name before importing" }
}
Copy-Item -LiteralPath "$seed/pom.xml","$seed/src" -Destination $live -Recurse
git -C $live status --short
if ($LASTEXITCODE) { throw 'Review the live working tree' }
```

Review the untracked files as well as the tracked changes. Git diff by itself can omit an entire new source tree. Review the POM, database migration and test setup before executing Maven. Once the team accepts this starting point, preserve it in your own development history according to your normal review practice. A subsequent one-line difference is persuasive only when the reviewer knows the starting version.

If you instead ask Claude Code to build from the specification, start with a question about testability. Ask it to prepare examples for one successful purchase, a late shortage, a contested unit and an outbox failure. Review those expectations separately from the implementation. A generated program that satisfies all four on the first run owes you a different demonstration. Introduce a known fault in an isolated copy to see whether the checks expose it. Do not invent a record of three failed tests just to make the generated project resemble this lab.

## 99.3 Establish a failure you can explain

Read the [shared runner](../code/openspec-orderflow/replay.ps1) before using it. For the native PostgreSQL exercise use an ordinary account with JDK 21, PowerShell 7.4 and Maven available. The first build may need to download dependencies. If you chose the Docker-backed test route, include `-Containers` on Red, Green and Archive. Keep the same selection across stages.

```powershell
pwsh -NoProfile -File $runner -Cli $cli -Destination $trial -Step Red
if ($LASTEXITCODE) { throw 'The starter did not reproduce the approved experiment' }
Get-Content "$trial/openspec/changes/add-order-placement/tasks.md"
Get-Content "$trial/target/surefire-reports/com.example.orderflow.OrderFlowTest.txt"
```

Maven should report a failed build. The enclosing exercise can still return success. It compares the nine expected method identities with the reported cases, rejects errors and skips, and checks the three expected names. Only then can it mark the first item complete. At this point one of the three OpenSpec tasks should be checked. The task says to establish an example, and the example has just been established.

The runner does not read the mind of the person who wrote an assertion. A failure at an unrelated line in the same test could satisfy a name comparison. Read the first failing assertion in each case and compare it with the observations below. Record the messages before the next clean build replaces the reports.

| Test | Observation in the teaching starter | What the failure suggests |
| :--- | :--- | :--- |
| ac2RollsBack | A conflict was expected, but the request returned 201 | The service carried on after encountering a shortage |
| ac3LastUnit | Twenty requests returned 201 when only one should succeed | A refusal may have been ignored even with correct locking |
| unavailableCatalog | A 409 was expected for B, but a later error produced 422 | The service reached a line it should never have examined |

### The clue hidden in the third result

Ravi looks at the second result and starts searching for a missing lock. The third result is a cheaper place to start. You can reproduce it with a single buyer. No scheduling accident is necessary.

The request lists Z before B. Z is missing. B is active and has no stock. The service builds a sorted map and inspects B first. The lookup succeeds because B exists and is active. Its reservation attempt returns false. The starter ignores that answer and moves on to Z. The missing catalog entry raises an exception, which the HTTP advice translates to 422.

The whole transaction can roll back and still tell the customer the wrong thing. A reviewer who checks only that no order was written will miss this problem. A reviewer who checks only the error category may blame the controller. Asking which item was examined first leads you to the control flow inside the application service.

The last-unit case now makes more sense. A lock can serialize access to a row, and the stock object can faithfully refuse every caller after the first. Neither of those facts obliges the caller to listen. The program can record twenty purchases without subtracting twenty units. A database constraint on negative quantities is valuable, yet this particular defect can leave an entirely respectable zero in the stock table.

### Preserve the observation while it is still available

Create an evidence directory outside both projects. For this exercise we will save a narrow summary of the individual outcomes. Inspect any raw logs before sharing them. Tool paths, environment details and captured output can appear in a test report.

```powershell
$notes = Join-Path $HOME ("placement-review-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $notes | Out-Null
function Save-PlacementResults([string]$Stage) {
    $rows = foreach ($file in Get-ChildItem "$trial/target/surefire-reports" -Filter 'TEST-*.xml') {
        [xml]$report = Get-Content -LiteralPath $file.FullName -Raw
        foreach ($case in $report.SelectNodes('/testsuite/testcase')) {
            $fault = $case.SelectSingleNode('failure|error|skipped')
            [pscustomobject]@{
                Class = $case.GetAttribute('classname')
                Method = $case.GetAttribute('name')
                Outcome = if ($fault) { $fault.LocalName } else { 'pass' }
            }
        }
    }
    if (@($rows).Count -ne 9) { throw 'Review the report inventory' }
    $rows | Sort-Object Class, Method |
        Export-Csv "$notes/$Stage.csv" -NoTypeInformation -NoClobber
}
Save-PlacementResults 'red'
```

Write the actual response differences in your own words beside the CSV. The summary preserves method identities and outcomes. It omits the reason a method failed. If you return tomorrow and cannot account for the discrepancy between 409 and 422, recover the underlying report or recreate the experiment before signing off on a repair.

## 99.4 Make the assistant finish one decision

Return to the live project if you are using Claude Code. Give the assistant the approved task boundary, the project location and the rule for stopping. The installed apply workflow ordinarily works through pending tasks, so an engineer who wants a review between tasks must make that intention clear. Keep permission to change the live repository separate from permission to run the example in the trial.

> Use the installed openspec-apply-change skill for add-order-placement. Work only on task 1.1. The reviewed starter is already in the live project. Run its native Maven test suite, identify all nine methods and report the first failed assertion in each failing case. If the expected failures are present, record completion of 1.1 in the tracked task file and refresh the apply instructions. Stop before repairing the service. If the inventory or failure reasons differ, leave the task open and explain the discrepancy. Do not commit or archive.

That request assumes you authorized the controlled import and selected the native profile. Change the wording if the setup differs. If the assistant stops because Maven returned a failure, ask it to explain which result the first task actually requires. A build tool's exit code has a precise meaning. The acceptance criterion of a demonstration can require that very exit code together with a set of observations.

Check the files after the response. Did the assistant change only the permitted checklist item? Did it interpret a failure to start PostgreSQL as evidence of a warehouse defect? Has another session changed the checklist since the first request? Inspect the current instructions again. A useful stopping point is one where another engineer could continue with the repository and the saved observations alone.

### Review the smallest useful repair

Open [Stock.java](../code/orderflow/starter/src/main/java/com/example/orderflow/persistence/Stock.java). The reserve method has a simple agreement. It returns false when it cannot satisfy a positive request. On success it changes the managed stock object and returns true. The method has no knowledge of an HTTP response or the other products in the basket. That knowledge belongs to its caller.

Now inspect [the completed service](../code/orderflow/completed/src/main/java/com/example/orderflow/application/OrderService.java) and [the original service](../code/orderflow/starter/src/main/java/com/example/orderflow/application/OrderService.java). In VS Code you can select the files for comparison, or ask Git to compare the paths directly. A difference gives this particular Git command an exit code of one.

```powershell
$relative = 'src/main/java/com/example/orderflow/application/OrderService.java'
$original = Join-Path "$book/code/orderflow/starter" $relative
$repaired = Join-Path "$book/code/orderflow/completed" $relative
git diff --no-index -- $original $repaired
if ($LASTEXITCODE -ne 1) { throw 'Expected the reviewed service difference' }
```

The repaired caller raises a shortage refusal immediately when reserve returns false. Inspect the type hierarchy of [Refusal](../code/orderflow/completed/src/main/java/com/example/orderflow/application/Refusal.java). It is an unchecked exception. In this implementation it escapes the transactional service call. The HTTP advice receives it after the transaction boundary has had the opportunity to roll back. The service never reaches the call that appends the purchase when a line has failed.

That order matters. Imagine an alternative that catches the exception inside the transactional method and returns an object with a rejected status. The application might then complete normally after decrementing the first product. A controller could display a beautifully formatted refusal while the warehouse loses a unit. Ask for the first product's balance after a failed request before accepting any such alternative.

Another tempting repair moves the test into the controller. The controller would have to read inventory and decide whether enough units remain. Between the check and the actual reservation another buyer could consume the last unit. The team would have introduced a second decision point with an uncertain view of stock. The existing service already receives the answer from the operation that holds the relevant lock.

### Put the change request in writing

Give the assistant the failing observations rather than the solution if you want to evaluate its reasoning. For the controlled live route, use a second instruction after reviewing the first task.

> Continue add-order-placement with task 2.1 only. Explain why unavailableCatalog can fail without concurrency. Repair the decision in OrderService.place using the existing stock method, refusal types and transaction boundary. Preserve the approved input order policy, response contract, tests, migration and build. Run Maven clean verify. Compare the reported methods with the reviewed nine. Show the change and stop before task 2.2. Leave that final item open for the independent reviewer.

A useful answer follows the missing item and the shortage through the same loop. Look for changes to the exception type, a reordered traversal or an edit to the tests. Any of those could produce a superficially convincing demonstration. If the proposed patch changes the public contract, pause implementation and reopen the design discussion. The task list does not give an engineer permission to redefine a buyer's rights.

![The team records the expected failure, repairs the service, challenges the evidence and reviews the decision before checking the archive.](images/chapter-99/decision.png)

*Figure 99.1 · Each task closes on a different observation.* [Mermaid source](images/chapter-99/decision.mmd)

## 99.5 Decide whether the last box deserves its mark

In the trial, use Green to replay the repair and exercise the report reader. This one script processes both remaining tasks in sequence. It records both checkmarks after the successful checks. Your live session can pause between them, which gives the second reviewer an opportunity to examine the proposed repair before evaluating the reports.

```powershell
pwsh -NoProfile -File $runner -Cli $cli -Destination $trial -Step Green
if ($LASTEXITCODE) { throw 'Keep the current reports and investigate the first failed check' }
Save-PlacementResults 'green'
Compare-Object (Import-Csv "$notes/red.csv") (Import-Csv "$notes/green.csv") `
    -Property Class, Method, Outcome
(Get-FileHash "$trial/target/orderflow-1.0.0.jar" -Algorithm SHA256).Hash
```

Expect six difference rows in the comparison. Each of three methods has an old failure row and a new pass row. The other six methods should agree. A diff containing a new method name calls for investigation. It could reflect a legitimate test rename in an independently developed application. The supplied trial keeps those names fixed.

### A review question for the next shift

Halfway through the afternoon, someone asks whether the repair also solved duplicate checkout. You have evidence of one purchase among twenty attempts. Why would that evidence be insufficient? Look at the starting balance. Even if those twenty calls represent twenty unrelated buyers, only one unit exists. A program with no concept of repeated intent could still produce exactly the agreed response distribution.

Change the initial balance to twenty and ask what identifies a second attempt at the same purchase. The current contract gives the server no such identifier. Keep the concurrency result beside the stock requirement. Put the retry question back with the storefront owner. Misfiling a good test under a different promise can be harder to notice than losing a test altogether.

### Read the six report controls separately

The six records from Compare-Object and the six deliberate controls from Chapter 89 are easy to confuse. The first six rows describe three changes in test outcomes. The six controls challenge a program that reads the reports. You could add a fourth failing example to a future starter, obtain eight difference rows and still run exactly six controls.

Review [challenge.ps1](../code/chapter-89/challenge.ps1). It starts with the original reports, checks their inventory and creates temporary variations. One lacks the architecture suite. Another calls a concurrency case by an unfamiliar name. A third duplicates an ordinary purchase name. The reader must recognize the discrepancies even if the number of visible cases happens to look right. The remaining controls exercise an empty directory, a skipped result and an inflated total.

For an independent check on the live controlled project, the reviewer can supply that project's report directory directly. This assumes a successful Maven verification of the same nine tests. A project with a deliberately different test inventory needs a separately reviewed mapping.

```powershell
$liveReports = Join-Path $live 'target/surefire-reports'
pwsh -NoProfile -File "$book/code/chapter-89/challenge.ps1" -Reports $liveReports
if ($LASTEXITCODE) { throw 'Withhold the final task until the evidence is understood' }
(Get-FileHash "$live/target/orderflow-1.0.0.jar" -Algorithm SHA256).Hash
```

Record the digest beside the live revision and the actual observations. Keep it separate from the trial digest. If a reviewer found a problem with the evidence, resolve it before marking task 2.2. If the check succeeds, have the reviewer confirm the current checklist wording and record the completion. Refresh the apply instructions and verify that all three items are complete. A record of three checkmarks cannot prove which JAR the reviewer inspected. Preserve that connection in the review notes.

### Trace ten scenarios to nine tests

There are ten scenario headings in the [delta specification](../code/openspec-orderflow/change/specs/order-placement/spec.md). A quick count of the Maven results reveals only nine test methods. Is a test missing? Put the behaviors next to the methods before drawing a conclusion.

| Scenario or pair | Starting point in the application tests | Detail worth checking |
| :--- | :--- | :--- |
| Three of five | ac1Reserves | The returned identifier appears in the stored line and event |
| Repeated SKU | validation | The duplicate request receives 400 and there are no order records |
| Later shortage | ac2RollsBack | A remains at five after the refusal |
| Earlier shortage before missing item and Inactive product | unavailableCatalog | The failing SKU and the status agree on each request |
| Last unit | ac3LastUnit | Every caller is counted and available stock falls to zero |
| Creation record refused | ac4OutboxFailure | The injected database failure is the cause being checked |
| Owner reads a known purchase and Another buyer | ownership | The owner can read the identifier while another buyer gets 404 |
| No credentials | unauthenticated | Both the read and the write require authentication |

Two methods each cover a pair of named scenarios. That leaves eight behavioral methods. The ninth method concerns the architecture of the Java packages. A requirement can also contain a promise that its named scenario illustrates only partially. The ownership method checks the identifier on the successful read. A reviewer who requires a specific returned status field should look for a direct assertion about that field on the read response. An assertion on the original creation response cannot substitute for it.

The next experiment tackles a different omission. The input rule gives a maximum of fifty lines. The ordinary validation test refuses fifty-one. Would it notice if the service also refused fifty?

## 99.6 Insist on the largest legal basket

Picture the developer who translates the input rule into a comparison. She remembers fifty and writes a condition that rejects any count greater than or equal to fifty. A buyer with one lamp is happy. The client sending fifty-one lines still receives the expected error. A buyer ordering supplies for fifty desks discovers the mistake.

A useful boundary example needs a fixture that removes competing explanations. Submit fifty copies of A and you are testing the duplicate rule. Submit fifty distinct products without stocking the shelves and you are testing the catalog. Seed each of fifty products with just one unit and the first purchase may leave no stock for your follow-up. You can still learn something from such a test, but isolating the cause of the next failure becomes harder.

Read [UpperBoundTest.java](../code/chapter-99/UpperBoundTest.java). It starts a new database and supplies fifty-one distinct active products, each with two available units. The first request buys one unit of each of the first fifty products. The second asks for the same quantities across all fifty-one. Even after the first purchase every product can satisfy that second request. The sole intended obstacle is the size of the basket.

Run the [boundary exercise](../code/chapter-99/boundary.ps1) after Green. The script uses a temporary copy of the trial POM and sources. It introduces one test and runs just that test. Add `-Containers` for the container profile.

```powershell
pwsh -NoProfile -File "$book/code/chapter-99/boundary.ps1" -Trial $trial
if ($LASTEXITCODE) { throw 'Investigate the boundary before considering archive' }
```

The successful response supplies an identifier. The test follows it into the purchase and creation record, looks for fifty lines with the expected quantity and remaining balance, and checks that the extra product still has two units. It repeats those observations after the oversized request returns 400. This last comparison is useful because the database already contains good work. An overly broad cleanup operation would have something valuable to destroy.

Why keep the extra test in a separate copy? The team approved a specific nine-method inventory for this change. The exercise demonstrates how a reviewer might challenge a candidate without rewriting its build or changing the agreement halfway through the review. If the team adopts the new case, give it a permanent home and update the approved inventory and controls together. Preserve the distinction between the original nine results and this independent observation.

### A second boundary to try

The quantity rule admits one thousand units per line. Design a pair of requests for one thousand and one thousand and one. How much stock would you make available? A fixture containing only five would make the first result depend on inventory. Use enough stock to support either request even after the first succeeds. For example, start with three thousand. After the valid purchase, two thousand should remain. After the invalid request, the same two thousand should remain.

Give that example to another engineer without specifying the HTTP response for the invalid request. If they predict 409, discuss the difference between a request that is outside the service contract and a valid one that the warehouse cannot supply. The distinction affects what the storefront should tell the buyer to do next.

## 99.7 Archive the decision and inspect the result

Meera returns to the desk. The tests have passed, the inventory reader has recognized six deliberately damaged reports and the largest valid basket has been accepted. She wants to know what the next team will read when it opens the repository after this change has disappeared from the active list.

The question has two answers. The historical change should explain what the team proposed, why it chose a particular design and which tasks it closed. The current capability specification should tell the next team what a buyer can expect now. A future proposal can refer to the accepted requirement by name. If the change disappears but nobody can find the current rule, the handover is incomplete.

### Inspect the live route without moving files

In the live project review the generated archive skill before deciding whether to use it. Check the selected change, pending work, the proposed synchronization with the current specification and any conflicting archive destination. For this new capability, an absent main specification is expected before the first synchronization. The ADDED section supplies the requirements from which to create it.

Ask Claude Code for a read-only review first.

> Compare add-order-placement with the current capability tree. List the requirements that synchronization would create, any existing requirement that could be overwritten and any uncertainty about the intended purpose. Show the current task counts, outstanding decisions and proposed archive destination. Leave all files in place. If the current tree differs from the assumed empty baseline, explain the difference.

Review the answer against the actual tree. If the team chooses to archive in its own repository, follow the installed archive workflow and the team's normal approval process. Keep the live archive outside this automated rehearsal. Editing a specification, merging a branch and allowing customer traffic are three different operations with different owners.

### Carry out the controlled archive

The training runner uses the deterministic archive command in OpenSpec 2.4.1. Its help describes that merge path as being in maintenance mode and directs agent users to the archive skill. The script pins the CLI behavior so you can examine a reproducible example. It confirms the trial inputs and task state before supplying confirmation to the CLI. Run this step only in the dedicated trial after reviewing the candidate.

```powershell
pwsh -NoProfile -File $runner -Cli $cli -Destination $trial -Step Archive
if ($LASTEXITCODE) { throw 'Inspect both the archive and current specification before retrying' }
Get-ChildItem "$trial/openspec/changes/archive" -Directory
Get-Content "$trial/openspec/specs/order-placement/spec.md"
```

The first archive creates a dated directory. The main specification contains four requirements. The CLI generates a purpose placeholder for this fixture. The runner checks for the expected marker and replaces it with a reviewed sentence about reserving a complete basket for an authenticated buyer. It compares the merged requirement text with the delta after accounting for the new heading and runs strict validation of the current specifications.

Suppose the runner stops after the directory moves. Look at the active path, the dated archive and the main specification before running another command. A rerun might encounter an already accepted capability. Preserve the observed state and diagnose the first failed comparison. Repeating the entire exercise in a fresh destination is a useful way to compare a clean run with an interrupted one. Deleting the main specification to make a precondition pass would remove precisely the evidence you need.

## 99.8 Read what the next developer will inherit

Run the [scenario comparison](../code/chapter-99/reconcile.ps1) from the book root. It reads the approved delta, the archived delta and the current capability. Its three controlled mistakes are introduced in memory.

```powershell
pwsh -NoProfile -File "$book/code/chapter-99/reconcile.ps1" -Trial $trial -Challenge
if ($LASTEXITCODE) { throw 'Review the archived scenario identities and outcomes' }
```

Expect ten matching pairs of requirement and scenario titles. The first control changes the remaining A balance from five to four. The second repeats the shortage heading. The third renames it. You should see CHANGED, REPEATED and ABSENT respectively. The last diagnosis means that a reviewer looking for the agreed name can no longer find it. A deliberate rename deserves a review of any references to that name.

This reader assumes the simple heading and bullet layout used in this exercise. It ignores blank lines and ordering. It also ignores the normative paragraph before the first scenario in each requirement. A change to the maximum basket size in that paragraph could escape this comparison entirely. Keep the broader text comparison and the independent boundary example. Each has an opportunity to catch a different mistake.

Meera finally asks Ravi to explain the repair without opening the chat. He shows her the original shortage scenario, the response that contradicted it, the decision in the service and the balance after the repaired request. He opens the accepted specification and finds the same expected balance. She can now take the work to another reviewer without having to repeat the conversation that produced it.

The next team would like that sequence of observations to be part of every reservation change. Chapter 100 examines how to make the expectation visible in OpenSpec itself and how to check whether a customization actually changes the work that reaches a reviewer.

[← Chapter 98](chapter-98.md) · [Contents](contents.md) · [Chapter 100 →](chapter-100.md)
