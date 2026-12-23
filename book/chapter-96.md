# Chapter 96 · Testing, Verification and Production Readiness with GSD

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVIII · Greenfield Spring Boot Development with GSD

[← Chapter 95](chapter-95.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-96/README.md) · [Chapter 97 →](chapter-97.md)

## 96.1 An invitation with a missing guest

At the start of the acceptance meeting, Meera hands Ravi three cards. On the first she has written, “Buy a basket.” On the second, “Buy it again deliberately.” The third asks whether someone carrying a valid identity token meant for another service can use it here.

The first two exercises go well. The identity engineer is waiting for access to a test issuer, so Ravi leaves the third card on the table. Later that afternoon the team moves to another room. Someone carries over the two completed cards. The third is left behind.

A day later the acceptance report says that every recorded check has passed.

There is a particular kind of silence in a meeting when someone finally asks how many checks there were supposed to be. The developer can show a passing application suite. The assistant can point to a completed checklist. The two people who participated in the demonstration can describe exactly what they saw. They have all reported honestly.

In this chapter we will recreate that missing card with the same GSD Core installation you have used throughout this part. You will see the result returned by the installed tool, challenge it with a second question and decide which result belongs in the release record. Before doing that, we need an application worth reviewing.

### Know which project is on the screen

There are two directories on the desk. The live project contains the work you and Claude Code have actually performed. Its phase numbers, decisions and outstanding questions belong to you. The trial directory contains a sequence we can reproduce using the supplied Spring Boot files. The trial is particularly useful when a colleague has a different assistant setup or no account at all.

A release rehearsal using the trial establishes something about the trial. If you plan to present the service your team created in the live project, repeat the relevant checks there against its own approved contract. Copying a passing report across directories is much like carrying those two cards to a new meeting. The file can be perfectly readable while the question it answered has changed.

By the time we finish, you should be able to hand a reviewer a small set of observations tied to one candidate. A second reader should be able to say which application behavior was observed, which GSD records describe it, which questions remain open and who can decide what happens next.

### Order Service workshop · Two correct answers for the same order

Run [the HTTP walkthrough](../code/gsd-order-service/scripts/uat.ps1) against the local second milestone. The clerk creates an order, cancels it twice and retries the original create with the original customer and key. The recovered receipt says PLACED. The history page says CANCELLED. Ask the reviewer to explain both before recording a defect. Replay recovers what the service originally acknowledged. Lookup describes the current purchase.

Change the quantity while retaining the key. Expect 422. Now submit an empty basket. The service should reject it with 400 and identify the lines field in a problem response. In our rehearsal PowerShell returned the problem body as bytes. The client had to decode UTF-8 before examining the field. Inspect the wire response before assigning a JSON failure to the service.

For a deliberate acceptance gap follow the [field-name drill](../code/gsd-order-service/docs/COURSE-MAP.md). Record what failed with `/gsd-verify-work 2`. Review the corrective plan and rerun the failed case alongside the earlier successful cases. Use `/gsd-code-review 2` to inspect the implementation. Confirm the destination and obtain release approval before any shipping command that publishes work.

The last checkpoint concerns the relay. The test captures a message, simulates a timeout and receives the same payload again. A second delivery can occur even when only one order exists. A consumer must record the event identifier atomically with its business effect. Keep the broker and consumer experiment open until observed.

Consult the [command guide](../code/gsd-order-service/docs/COMMANDS.md) for quick tasks, debugging, roadmap changes, pause and resume, upgrades and milestone closure. Audit each remaining obligation before completing v1.1. A passing HTTP script cannot close a missing broker trial or prove the generated OpenAPI document agrees with the reviewed contract.

## 96.2 Return to the promises made in the empty repository

Open the [requirements](../code/gsd-orderflow/blueprint/.planning/REQUIREMENTS.md) from Chapter 92. Read them in the order in which an operator might encounter a failed purchase. Start with the customer who has just seen a conflict. What could you inspect that would establish whether the warehouse can still sell the first item? Now imagine the customer saw a success. What would connect that reply to the event recorded for fulfillment?

The answer takes you across phase boundaries. A database migration supplies the place to keep a record. A transaction decides when that record becomes visible. A web adapter translates the outcome for the customer. An acceptance exercise follows one purchase through those decisions. A phase can be internally consistent while the join between two phases remains untested.

| Promise | Closest observation in this exercise | Question left for review |
| :--- | :--- | :--- |
| FOUND-01 | The first migration runs once and the second pass applies nothing | What happens to an existing installation with earlier data? |
| ORDER-01 | The tests refuse invalid lines and report the first catalog failure in SKU order | Do the clients explain the order of inspection? |
| ORDER-02 | The creation response and the stored purchase carry the same identifier | Can a buyer recover an identifier after losing the reply? |
| ORDER-03 | The last-unit race and a refused second basket preserve the expected balances | Do other writers follow the same inventory rules? |
| ACCESS-01 | One synthetic subject reads a purchase and another gets a missing result | Is a real token for another audience rejected? |
| EVENT-01 | The outbox insertion succeeds with the purchase or aborts it | How will an external consumer receive the event? |
| VERIFY-01 | The release exercise exposes two purchases after two submissions | Who can safely authorize the next environment? |

The middle column is where a software demonstration can begin. The last column is where a production readiness discussion often becomes useful. Resist the urge to convert every open question into an automatic failure of the current plan. A team might have explicitly agreed to build an isolated training service. A real identity provider could be outside that agreement while remaining essential before any public use.

### A phase can leave behind one important test

The first foundation check ran directly against a disposable PostgreSQL database. It verified the first application of the migration, the unchanged second application and the four empty tables. During the Red step the temporary foundation test was removed. You will not find it in the final twelve results.

This is an intentional weakness to investigate. A reader given only the final reports cannot verify the earlier second-pass observation. The later Spring tests create fresh databases and use the migration, but that alone does not exercise the same sequence. If your release policy requires proof from the final revision, rerun the foundation example in a separate copy and keep its report with the candidate. If you expect the property to hold indefinitely, consider retaining the test in the regular build and reviewing the inventory change.

The supplied [foundation class](../code/gsd-orderflow/FoundationTest.java) remains available. The following exercise runs that one test against a copy of the final source tree. Use it after completing the Release step below. It does not write into the original trial.

```powershell
$probe = Join-Path $HOME ("foundation-review-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $probe | Out-Null
Copy-Item "$trial/pom.xml" $probe
Copy-Item "$trial/src" $probe -Recurse
Copy-Item "$book/code/gsd-orderflow/FoundationTest.java" "$probe/src/test/java/com/example/orderflow/"
Push-Location $probe
try {
    mvn clean test "-Dtest=FoundationTest"
    if ($LASTEXITCODE) { throw 'Investigate the migration on the final source copy' }
} finally { Pop-Location }
```

Add the Maven containers profile if you used it for the original run. Keep the identity of the source copy and its database mode in your record. A single successful foundation test and twelve successful release tests are two related experiments. Reporting thirteen tests in the final JAR build would misdescribe both of them.

## 96.3 Finish the release rehearsal

Use the directory that reached Green in Chapter 94. The Chapter 95 extension rehearsal used a different temporary project and should have left these inputs alone. The commands below assume the default directories and native PostgreSQL profile. Begin at the root of the extracted book.

```powershell
$book = (Get-Location).Path
$trial = Join-Path $HOME 'orderflow-replay'
$runner = Join-Path $book 'code/gsd-orderflow/replay.ps1'
Get-Content -LiteralPath "$trial/.replay-state"
pwsh -NoProfile -File $runner -Destination $trial -Step Release
if ($LASTEXITCODE) { throw 'Preserve the trial and inspect the failed release observation' }
```

The native marker before this step should read `Green native`. If you selected the container route, expect `Green containers` and add `-Containers` to the script invocation. If the marker already says Release, inspect the existing results. For a completely fresh run follow the [replay guide](../code/gsd-orderflow/README.md) in another directory. Editing the marker to force a step would remove a useful check on the state you inherited.

The runner compares the recorded inputs with the reference tree. It adds the [release test class](../code/chapter-90/ReleaseTest.java) and runs the Maven build. You should see the digest of the application archive, a hold on public traffic and twelve observed tests. Locate the three reports yourself. You can do that without copying the full test output into a chat.

```powershell
$reports = Join-Path $trial 'target/surefire-reports'
Get-ChildItem $reports -Filter 'TEST-*.xml' -File | ForEach-Object {
    [xml]$report = Get-Content -LiteralPath $_.FullName -Raw
    $suite = $report.DocumentElement
    [pscustomobject]@{
        Class = $suite.GetAttribute('name')
        Observed = $suite.SelectNodes('./testcase').Count
        Errors = $suite.GetAttribute('errors')
        Failures = $suite.GetAttribute('failures')
        Skipped = $suite.GetAttribute('skipped')
    }
}
(Get-FileHash "$trial/target/orderflow-1.0.0.jar" -Algorithm SHA256).Hash
```

The architecture suite contributes one method. The application suite contributes eight. The release class adds three more. A second copy of a report can make a total look healthy, which is why the runner compares identities as well. The regular Chapter 89 gate expects nine identities and deliberately rejects unreviewed additions. The release runner knows about the three extra cases. Use the right inventory for the experiment.

### Interpret the HTTP results

The first new observation submits two lines in reverse SKU order. The client receives a successful pending purchase. The test reads PostgreSQL independently, follows the returned identifier into the order, lines and event, and compares the remaining stock. A second subject receives a missing result for that identifier. An anonymous request receives an authentication challenge.

The next case puts a successful purchase in the database before attempting a second basket. Between the two calls the fixture adjusts B to one available unit. The next request needs two. The response must identify the shortage, and the earlier purchase must still exist with its event and both line identities. This matters because a badly designed cleanup routine could appear to fix a partial purchase by removing good work from an earlier transaction.

The last observation is easy to misread. The test submits the same cart twice and checks that two distinct orders exist. There is enough stock for both. This is an accurate description of the present application. It is also a reason to ask the storefront owner to prevent blind resubmission after a lost reply. Someone expecting an implemented retry contract will be disappointed even though the test succeeded.

All three calls go through an actual loopback HTTP listener. The decoder is a test double. The web server can therefore exercise its routing, serialization and subject handling without access to a real issuer. The decoder cannot demonstrate issuer discovery, key rotation or enforcement of the intended production audience. That third card on the meeting table still matters.

## 96.4 Prepare a human acceptance session

The live GSD workflow starts from the work present in the project. Open the actual repository in VS Code and review the phase summaries with the person who will carry out the demonstration. Find the behaviors that are visible to that person. If your project uses a different phase number or a different route, substitute its real details. A copied test for an endpoint your team did not build will waste everybody's time.

In a live Claude Code session, start with `/gsd-progress`. Read the current position before choosing the phase to verify. When phase three is your completed release rehearsal, invoke the following command in Claude Code.

```text
/gsd-verify-work 3
```

The installed workflow gathers deliverables and conducts a conversation about the expected observations. It can create or update a UAT record and can make local commits. Read the proposed scope before approving actions. If the only material you have is the supplied blueprint, run the independent exercise in the next section instead. The blueprint intentionally contains no execution summaries for the assistant to treat as completed work.

### Ask one question that has an observable answer

“Does checkout work?” is a poor test. A training buyer can answer yes after seeing a pleasing confirmation page. A warehouse supervisor might answer no because the stock total is wrong. Give the buyer the initial basket, the expected result and the next thing to inspect. Give the supervisor a separate observation. One participant should never have to guess what the other saw.

For example, give Maya an isolated buyer identity and a known basket. Ask her to buy one A and two B. Record the returned identifier and status. Have the reviewer use the approved inventory view to compare the balances with the fixture. Ask another buyer to retrieve that identifier. Preserve the response status without sharing another customer's data. Write down which of those checks were performed by a person and which you inferred from the test suite.

The distinction becomes important when the customer interface changes. A passing API check can coexist with a screen that shows “Paid” after a pending creation. A human observer can notice that error immediately. The reference project has no storefront UI. A team demonstrating only the HTTP contract should describe exactly that and leave the screen behavior to an integrated exercise.

### Record an issue in the language of the observer

Suppose the agreed experience says a shortage identifies B, and a user says, “I got a conflict, but I couldn't tell which item to remove.” Preserve that sentence. A reviewer can now compare the response body, a gateway trace and the text shown by the client. A premature diagnosis such as “the inventory service lost the SKU” assigns work to a team before anyone has established where the detail disappeared.

If the response includes the sku property and the client displays a generic error, the required change may belong in the storefront. If the application itself omitted the property, reproduce the case with the same line order and inspect the HTTP advice. If the parties never agreed whether a buyer should see a stock code or a product description, the gap may be in the acceptance example. Record the finding beside the original words.

A blocked case is different. The identity engineer cannot issue a token for the alternate audience. No one has observed a wrong response yet. State which dependency is missing, who can provide it and what must be repeated. Closing that row simply to finish the meeting turns an honest unknown into a misleading success.

## 96.5 Recreate the meeting with the missing card

Open the [fictional acceptance record](../code/chapter-96/03-UAT.md). The phase name, source reference and times illustrate the format. The file belongs to a classroom exercise. Nothing in it certifies that you ran an identity test. Two cases have a passing result. The third is blocked by an external dependency. At the top of the document the status is partial.

Make a prediction before running the script. If someone changed the status at the top to complete, would the installed GSD tool still notice the blocked row? If someone removed that row and adjusted the totals to match the two remaining cases, which part of the document would tell the tool that a third case had been required?

The [comparison script](../code/chapter-96/compare-uat.ps1) creates a temporary Git project, puts a copy of the example in its phase directory and invokes the helper from the installed GSD Core distribution. It repeats the operation with three controlled variations. It removes the temporary project afterwards. Run it from the book root, using the project that contains your trusted local installation.

```powershell
$live = Join-Path $HOME 'orderflow-live'
pwsh -NoProfile -File ./code/chapter-96/compare-uat.ps1 -Project $live
if ($LASTEXITCODE) { throw 'Check the installation, version and comparison results' }
```

If you have no GSD installation, read the four cases below and inspect the script manually. It uses the version checked in Chapter 91. The results describe that installed version with a minimal project and the supplied files. A different project policy, additional verification documents or an upgraded helper could affect the result.

| Synthetic input | GSD phase check | Required cases present | Decision |
| :--- | :--- | :--- | :--- |
| Partial record with blocked identity case | False | True | Wait for the issuer |
| Header alone changed to complete | False | True | The row is still blocked |
| Three passing example rows | True | True | Accept the example as internally consistent |
| Two passing rows with the identity case removed | True | False | Investigate the missing case |

In the second row the helper still reads the individual result. This is an important safeguard. A human editing the header cannot make that blocked observation disappear from the check. In the fourth row the helper receives a coherent set of passing examples. The missing obligation exists only in the independent list. The two results are compatible because the questions are different.

The exercise uses the installed helper's `phase uat-passed 3` operation. Its exit code is nonzero for the two expected negative examples. The script checks both the exit code and the returned decision. A missing executable, a broken installation or a failed JSON conversion cannot count as a successfully detected blocked case. The script also examines the result on the third row so the intended reason remains visible.

### What the additional comparison buys us

The expected inventory contains three pairs of numbers and names. The script compares them against the cases the helper actually read. This is enough to reveal the missing card. It also makes a deliberate renaming visible. If the product owner changes the wording of an acceptance example, someone must reconcile the two inventories.

That sensitivity can become expensive. A team translating test names into several languages may wish to use stable case identifiers and keep the human wording separate. A team with dozens of phases may derive an expected set from approved requirements and an environment-specific acceptance plan. Keep a genuine decision about scope in that process. Regenerating the expected list from the very report being checked would produce a perfect match every time a row went missing.

Now change the thought experiment. Leave all three names intact and change the third expectation to “An identity token exists.” The inventory still matches. A person could truthfully satisfy the new words without ever sending a token with the wrong audience. This is where the example from Chapter 95 becomes useful. The capability can prompt a reviewer to ask for an adverse case. A separate check can require the agreed observation to appear in a plan. Neither can establish what a person actually tested.

![Reviewers check coverage before interpreting results, then decide whether the evidence supports the intended use.](images/chapter-96/decision.png)

*Figure 96.1 · An acceptance record needs both an agreed scope and observations that support the proposed decision.* [Mermaid source](images/chapter-96/decision.mmd)

### A useful exercise for two reviewers

Give the first reviewer the fictional record. Give the second reviewer only the first two user stories and ask them to prepare an acceptance list. Let each reviewer identify what is missing. The second reviewer may add a deliberate second buyer, a malformed quantity or a late shortage. Ask which requirement led them to each observation.

The point of the discussion is to locate the earlier decision that made an example necessary. The acceptance list is a compact record of those decisions. If a row cannot be connected to a promise or an operational risk, challenge its purpose. If a promise has no row, decide whether a lower-level automated test already provides sufficient evidence or whether a person still has to observe it in the intended environment.

## 96.6 Decide what kind of gap you found

The live acceptance session has just ended. A warehouse supervisor has reported a shortage with no useful item description. The identity engineer still needs a test issuer. The product owner has asked for cancellation. A developer proposes one catch-up phase called “Finish testing.” What work would you put inside it?

Start by giving the three items separate owners. The shortage report describes a possible defect against an existing promise. The issuer is an environmental dependency preventing an observation. Cancellation is a request to expand a product that currently stores one pending status. Each deserves a different next action.

In a live project, inspect outstanding verification and acceptance items with `/gsd-audit-uat`. Read the paths associated with the findings. A result from an archived phase may describe a condition that a later change has already addressed. Look for a test of the same behavior on the current revision before closing the old item. A new filename or a more recent commit can help locate evidence. Neither establishes that the original complaint has been resolved.

### From complaint to a small corrective plan

Suppose you reproduce the shortage problem against the agreed endpoint. The state is correct. The response status is 409, but the response omits B. An operator needs that identifier to tell the buyer which line to change. A focused plan could add a failing response assertion, restore the missing property in the HTTP mapping and rerun the example with both input orders. It should also retain the original stock check.

Before authorizing this plan, compare it with the reference. The supplied OrderFlow implementation already returns the failing SKU. If you are using the unmodified application, the reported omission is hypothetical. Keep that distinction clear in the record. Reproducing a symptom on a modified teaching copy is a way to practice diagnosis. It does not justify declaring a defect in a different team's release.

In a project where verification has produced a confirmed gap, inspect the installed plan command and the suggested next action. The gap workflow for this version can use `/gsd-plan-phase 3 --gaps` and `/gsd-execute-phase 3 --gaps-only` when phase three owns the work. Inspect the resulting plans before execution. A defect originating in an earlier phase may require a different scope, and workflow settings can change how much proceeds automatically. Repeat the failed observation in the same environment before resolving the issue.

### Resume after a delay

The identity engineer returns on Thursday. The team has rebuilt the application twice since Monday. The first question is which revision will be tested. A successful token check against Thursday's candidate cannot silently close a release record for Monday's bytes. Record whether the team is resuming the same decision or beginning a replacement review.

Prepare a positive control first. Use an approved test client to obtain a correctly scoped credential for the intended service and demonstrate that the authorized request succeeds. Then change the audience using the issuer's supported test facilities, leaving the subject and relevant environment unchanged. Ask the client to repeat the request. Verify that the wrong audience is refused and that no purchase was created in that attempt. Record the result without copying credentials into the planning workspace.

Why insist on a successful control? A server whose issuer configuration is broken can reject every request. An isolated negative test would celebrate that result as proof of audience enforcement. A working comparison makes the interpretation substantially stronger. If you cannot obtain the controlled pair of credentials, leave the question open and record what the integration team still needs.

## 96.7 Review the milestone before choosing the next one

In the live project use `/gsd-audit-milestone` to examine coverage and integration against the intended milestone. Compare its findings with the ledger you wrote at the start of this chapter. Follow at least one claim all the way from a requirement to a plan, a summary, a named check and a candidate artifact. Then perform the reverse exercise. Choose a surprising result in the reports and locate the decision that explains why the team expected it.

The repeated purchase makes a useful reverse exercise. Someone might reasonably read the second successful POST as a defect. The training contract deliberately leaves automatic retry safety outside the first milestone. The release case records that limitation. A customer rollout would require a separate decision about how clients behave after an uncertain result. You can accept the demonstration and still decline the proposed rollout.

The completion command has consequences for project history. Read the local definition of `/gsd-complete-milestone` before using it. The workflow can archive planning material and tag a version. Only invoke it for a milestone whose owners have reviewed the outstanding work and authorized that transition. You can finish this book without tagging a project or publishing an artifact.

### Place the next three requests on the roadmap

The storefront team brings a familiar list. It wants to show the total price, let a buyer cancel before shipment and send a placement event to a broker. A planning assistant can turn that list into three work packages in seconds. Spend a little longer on the assumptions that connect them.

**Pricing.** The current request carries SKU and quantity. Who establishes the price, and when does it become binding? A client-supplied value would require a decision about trust. A server-side lookup introduces a time at which the service must capture the agreed price. A future example should specify the currency, the smallest payable unit, rounding and the result when a catalog price changes between quote and purchase. A request to display a total has just introduced a historical record the application does not yet possess.

**Cancellation.** The current schema permits a pending purchase only. A new controller method cannot introduce a meaningful shipping boundary by itself. Choose the transition that closes cancellation and identify the authority for that fact. Write an example in which two cancellation requests arrive close together. If the buyer is allowed to repeat the operation, the warehouse must release each reserved unit exactly once. Then introduce a competing shipping transition. The first question from Chapter 1 has returned, this time as a concrete database and workflow decision.

**Publishing.** A row in the outbox currently records OrderCreated. Another team may ask for an event called OrderPlaced with a different payload. Agree whether those names denote the same fact. Decide which identifier remains stable through redelivery and what a consumer should do after processing the same event twice. Ask the integration team to demonstrate a crash after sending but before recording the acknowledgment. No amount of renaming a table can settle that delivery contract.

Use the new milestone discussion to compare these requests with the risk of duplicate checkout. A feature that makes the demonstration more impressive may be less urgent than a way to recover a lost receipt. Give the product owner the concrete consequences and let the team agree on sequence. Preserve the work that is deferred along with the reason and the condition for reconsidering it.

### Exercise · The candidate changed during the meeting

A colleague brings you the reports collected in Chapter 94. The Green record shows a passing service build, and the Release result shows that the socket tests succeeded. The JAR digest in the new output differs from a digest someone wrote on the board after Green. An engineer suggests dismissing the difference because Release added only a test class.

What could you establish in five minutes? Begin with the source comparison. In the supplied replay, Release verifies the Green inputs before adding the extra test. The application sources should still agree with the reviewed reference. The build created a new archive, however, and you cannot identify two archives as identical merely because their source lists look familiar.

Find the file that the proposed delivery process will actually consume. Compute its digest and compare that value with the record from the relevant build. If the delivery process expects the earlier file and no one retained it, record the loss. You may need to submit the new candidate for review. Renaming the new file to match the old one will do nothing to recover the earlier evidence.

Now assume that both files were retained. A colleague compares them and finds that a generated timestamp differs. This could explain a difference in archive bytes. It does not by itself establish that all other contents agree. Decide how far the comparison must go for your release policy and who is authorized to make that assessment. A team that needs identical repeat builds should make that property an explicit build requirement and test it separately.

The short answer to give the meeting is that the checks belong to identified runs, the delivery decision belongs to a particular artifact and the two must be connected before promotion. Note which file the next person should inspect. A well-written handover saves them from repeating the entire meeting.

## 96.8 Write the note the next engineer needs

A useful handover is short enough to read while the outgoing engineer is still available. Use the [review sheet](../code/chapter-96/review.md) as a starting point. Identify the tested revision and archive, the database mode, the most important positive and negative observations and the remaining decision. Put the next action next to the person who can perform it.

Here is a worked example for the local exercise.

> We completed the OrderFlow training build and observed twelve passing checks on the release copy. The mixed basket, refusal after an earlier purchase and two independent submissions were exercised through a local HTTP server. The decoder used synthetic identities. The third acceptance card still requires a real issuer. Keep public traffic disabled. The identity engineer owns the next comparison, and the product owner needs a recovery decision for repeated checkout before invitations are considered.

Give that note to a colleague who has never opened your Claude Code session. Ask them to identify which command they can safely repeat, where the unmodified evidence resides and what would justify changing the decision. If the answer depends on a message only you can see, move the relevant observation into the review packet.

One last detail matters. Keep the three cards together this time. A blocked card may be the most valuable item you hand over. It tells the next engineer exactly where the team's knowledge ends and where useful work can begin.

[← Chapter 95](chapter-95.md) · [Contents](contents.md) · [Chapter 97 →](chapter-97.md)
