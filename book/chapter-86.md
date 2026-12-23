# Chapter 86 · Brownfield Spring Boot Development with GSD

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVII · Specification-Driven Development with Spring Boot

[← Chapter 85](chapter-85.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-86/README.md) · [Chapter 87 →](chapter-87.md)

## 86.1 A successful purchase with no receipt

Maya orders one item on a train. The connection drops as the train enters a tunnel. Her screen still says “Place order.” She presses the button again. A few minutes later she receives two order confirmations, both perfectly valid.

The warehouse has enough stock. Each purchase decremented availability by one. Both orders belong to Maya. Both have a corresponding creation event. Every reservation invariant we examined in Chapter 85 can hold while the customer has an experience she considers plainly wrong.

The customer support ticket arrives with a proposed remedy. “Add retries to checkout.” Imagine giving that sentence to an implementation agent. It might add a client retry loop, wrap the service invocation in a retry annotation or generate a new request identifier on every attempt. Any one of those changes could make Maya's problem worse.

This is a brownfield assignment. The code already has callers, assumptions and behavior worth keeping. We need to discover how a repeat purchase works today, agree on the difference between a repeat attempt and a second intention, and decide whether a service change is justified. GSD Core gives us a way to structure that investigation and preserve the decisions between working sessions.

We will finish with a repeatable characterization of the existing Spring Boot service, two inspectable GSD plans and a small Java model of a proposed contract. The model is deliberately separate from the service. The team has yet to agree on retention, concurrent callers and the rollout. Merging a partial solution would make it harder to tell customers when a retry is safe.

## 86.2 Decide which question you inherited

Ravi asks support for a timeline. The first request reached the service at 09:11:02. The client stopped waiting at 09:11:05. The second request arrived at 09:11:16. Support sees two orders for the same product from the same customer. No record says whether the customer wanted two items in separate orders.

You cannot infer intent reliably from identical payloads. A customer may place two identical purchases for two different recipients. In this simple service there is no recipient field. Even a more elaborate payload could be identical across two genuine purchases. A rule that silently combines matching orders for five minutes would create a new kind of support ticket.

A time limit cannot settle the question either. A user can repeat an intentional purchase immediately. A phone can retry an old command hours later after returning to coverage. Decide which party has enough information to say that two attempts represent the same operation. In this design the storefront knows when the customer starts a purchase. The service knows whether it has committed one.

Meera redraws the ticket as a set of questions.

| Question | Who can answer it | Evidence to request |
| :--- | :--- | :--- |
| Did the client reuse a command identity? | Storefront engineer | Synthetic trace from one checkout across reconnect |
| What did the server persist? | Service maintainer | Order, line and event associations for both calls |
| Was an earlier success visible to the customer? | Client and support teams | Acknowledgement and display timeline |
| May an identical basket represent a new purchase? | Product owner | Approved example of two intentional purchases |
| How long may the client retry? | Product and operations owners | Supported reconnect and retry policy |

Use synthetic data for the lab. In a real review, ask the responsible team to supply a minimal, authorized account of the events. A repository map should have no need for personal addresses, bearer tokens or full request logs. A timeline with fictional identifiers is usually enough to reason about the missing behavior.

### The distinction between duplicate purchase and oversell

An oversell occurs when the service accepts more stock than it can supply under the inventory agreement. A duplicate purchase occurs when one intention creates multiple purchases under the retry agreement. The two problems intersect, but solving one does not solve the other.

Give Maya five available units and submit the same one-unit request twice. Two accepted orders still fit the inventory constraint. Now repeat with just one unit. The first purchase can succeed and the second can receive a conflict. A developer who tests only the second arrangement might believe duplicate purchases are prevented. The service merely ran out of stock.

Use the first arrangement to establish today's behavior. Return to the second arrangement when discussing the answer a retry should receive. A caller asking about an earlier successful purchase may deserve the original confirmation even if the warehouse has since sold every remaining unit.

## 86.3 Reproduce the current behavior before mapping it

Begin at the extracted book root. You need JDK 21, Maven 3.9.11 and PowerShell 7.4 or later. The first experiment requires neither Claude Code nor GSD. It applies a characterization test to a fresh temporary copy of the completed service. You can preserve the console output in an external lab notebook. The temporary Maven project is removed on exit.

```powershell
$book = (Get-Location).Path
$lab = Join-Path $book 'code/chapter-86'
Get-Content "$lab/RetryBaselineTest.java"
pwsh -NoProfile -File "$lab/characterize.ps1"
if ($LASTEXITCODE -ne 0) { throw 'Investigate the baseline before proposing a change' }
```

Use the optional `-Containers` switch on the script if you have chosen the container database route from Chapter 85. Otherwise the native PostgreSQL fixture runs under the current unprivileged user. The [runner](../code/chapter-86/characterize.ps1) copies the source and POM, adds the new test to the application test package, selects the named class and checks that the expected method ran successfully.

Read the [complete characterization](../code/chapter-86/RetryBaselineTest.java). The test begins with five active units of A. It submits two requests through MockMvc. Both requests use the same authenticated subject, the same line and the same proposed Idempotency-Key value. Each call obtains an order identifier from a 201 response.

The test requires distinct identifiers. It then looks for a remaining quantity of three. For each identifier it joins the order, its line and the creation event and checks the owner, SKU and quantity. The final observation should read as follows.

```text
OBSERVED two orders, two stock decrements, two creation events
```

The test sends both requests successfully so that the observer can compare the identifiers. It models the customer's decision to send a second attempt. It does not disconnect a socket or establish what a particular mobile client would do after a real timeout. A transport experiment would require a running server and controlled interruption. Keep those claims separate.

### Why make a test pass on behavior we may change?

A characterization is a record of what the team currently has. If you run this case against a later implementation and it fails because the second request reuses the first identifier, the failure tells you that the behavior changed. It does not by itself say whether the change is correct.

Keep the characterization attached to the baseline revision. For an approved change, replace the applicable acceptance expectation in the new branch and preserve the no-key behavior as a separate compatibility test. Make the reason visible in the review. A silent reversal of the assertion looks exactly like an attempt to make a failing test go away.

The fixture makes another deliberate choice. It supplies a header that the current controller never reads. A reverse proxy in a deployed system might remove, rewrite or interpret the same header. The local result establishes what happens at the application's MVC boundary. Check the gateway and client separately before promising that the header will survive a real journey.

## 86.4 Onboard a service without copying its history into the answer

The book uses the local Claude Code distribution of GSD Core 1.25.0, introduced in [Chapter 34](chapter-34.md). Keep the same version for this workshop so that command names and helper behavior can be compared. Review the [GSD Core repository](https://github.com/open-gsd/gsd-core) before selecting a different release for your team.

There are two complementary routes. For live discovery, start an isolated Git repository containing the working service and its existing tests. Keep the proposed retry model and the sample plans outside the discovery directory. For the reproducible reference route, use the authored plans and a local GSD helper. The latter requires no assistant session.

The live route uses Git, Node with npm and npx, and an authorized Claude Code setup. Review downloaded tooling and the settings it installs. Use an ordinary local Git identity. Start from the extracted repository root and select a fresh location.

```powershell
$book = (Get-Location).Path
$baseline = Join-Path $book 'code/orderflow/completed'
$live = Join-Path $HOME 'orderflow-discovery'
if (Test-Path -LiteralPath $live) { throw 'Choose another workshop directory' }
New-Item -ItemType Directory -Path $live | Out-Null
Copy-Item -LiteralPath "$baseline/pom.xml","$baseline/src" -Destination $live -Recurse
Push-Location $live
try {
    git init -q
    if ($LASTEXITCODE) { throw 'Cannot initialize the project' }
    git add -- pom.xml src
    git diff --cached --stat
    git status --short
} finally { Pop-Location }
```

Inspect the selected files and ensure that no credentials or unrelated material have entered the copy. Commit only the reviewed baseline. Save the revision identifier. A commit made here identifies the classroom snapshot. It cannot reconstruct the production team's historical decisions.

```powershell
Push-Location $live
try {
    git commit -m 'Capture OrderFlow before the retry investigation'
    if ($LASTEXITCODE) { throw 'Review Git identity and staged files' }
    git rev-parse HEAD
    npx @opengsd/gsd-core@1.25.0 --claude --local
    if ($LASTEXITCODE) { throw 'Review the installer output' }
    Get-Content ./.claude/gsd-core/VERSION
    Get-Content ./.claude/commands/gsd-onboard.md -TotalCount 24
    git status --short
} finally { Pop-Location }
```

Open the new project in VS Code. Inspect the host configuration before launching Claude Code there. In the installed version, `/gsd-onboard` is the entry point for existing code. Let the onboarding workflow guide mapping and document intake. Pause before approving an execution plan. A useful opening instruction is short enough for a colleague to challenge.

> Map the existing POST /orders path and its transaction boundary. Show where a request first receives a durable order identity, what a repeated header does today and what the tests actually observe. Separate source findings, experimental results and unanswered product questions. Restrict this session to discovery. Keep application code, tests and migrations unchanged.

Notice the omission. We have not given the assistant the proposed key policy. A discovery agent primed with a desired answer may describe what a system ought to contain as if it already existed. Ask for the map first. Then bring the characterization result and product questions into the discussion.

### Review a map by following one request

A large service map can list hundreds of components and still fail to identify the point at which a customer acquires a second order. Review the actual paths in the generated planning material under `.planning/codebase`. Trace one request yourself and annotate each handoff.

| Location under the application package | What to verify in source | Implication for retries |
| :--- | :--- | :--- |
| api/OrderController.java | Reads the subject and passes the validated lines to the service | The proposed key is absent from the method contract |
| application/OrderService.java | Checks duplicates, orders the inventory work and allocates a UUID | A fresh successful invocation receives a fresh order identity |
| persistence/StockRepository.java | Locks by SKU | Inventory serialization does not identify a customer's intention |
| persistence/OrderStore.java | Appends order, lines and creation event | Repeated successes leave independent durable effects |
| config/SecurityConfig.java | Requires authenticated requests | Any future replay path must preserve the identity boundary |

Move to the Flyway migration. The existing UUID primary key distinguishes orders. The line key prevents duplicate SKU rows within one order. The outbox uniqueness rule concerns an event type for a particular order. None of those constraints can recognize that two different order identifiers came from the same customer intention. An architect who proposes reusing the outbox uniqueness constraint should demonstrate which values would collide.

One final check often surprises readers. The service reads an individual order by its ID and owner. If a customer never received the ID, that endpoint cannot recover the lost response on its own. A claim that “GET already solves it” assumes the very fact the customer lacks.

## 86.5 Turn uncertainty into a GSD phase

The project has enough information for a bounded discovery phase. Call it Retry. Its goal is to establish the current behavior and give the product owner an executable proposal to accept, change or reject. It has no permission to ship a new endpoint. This framing protects the team from a common trap in assisted development. The first plausible design can become a large implemented diff before anybody has decided which trade-off to accept.

In a live session use the phase number assigned by your actual roadmap. The authored exercise uses phase one. After onboarding and project setup, discuss the phase using the installed `/gsd-discuss-phase` command with the appropriate phase number. Bring the request timeline, observed behavior and unresolved questions. Have the product owner decide which assumptions may be explored and which require an explicit decision.

A useful phase context explains that optional keyed retries are under consideration, current unkeyed clients must retain independent purchases, and a customer may never receive another customer's order identifier. It also records that a retention period has yet to be chosen. That last sentence prevents a convenient value from turning up in a migration as if it were already approved.

Use `/gsd-plan-phase` for the agreed phase and compare the result with the two reference plans. The records in this chapter are authored teaching examples. A live planning session may choose different task names and file boundaries. Judge the sequence by whether the second decision depends on verified evidence from the first.

### Wave one · Observe the present

[Plan 01-01](../code/chapter-86/plans/01-01-PLAN.md) owns OBS-01. Run the current service characterization, record the revision and database mode, and describe the assertions that distinguish two accepted purchases. The proposed output is an observation note. A successful run does not entitle the author to deploy a change or describe the existing behavior as a bug.

The plan records a check that a reviewer can repeat. Its report should identify the test by name and explain why ample stock was chosen. The note can be brief. An engineer who reads it should know why simply changing the fixture to one unit would make the experiment less useful.

### Wave two · Compare a proposed decision

[Plan 01-02](../code/chapter-86/plans/01-02-PLAN.md) owns PROP-01. It consumes the observation note and evaluates an independent Java model. Its output is a proposal with outstanding questions. A later implementation phase could consume that proposal after approval. The second plan deliberately depends on the first even though they write different files.

This is an information dependency. Two engineers could physically edit the documents at the same time, but the second engineer cannot describe the intended change accurately until the first has established today's outcome. A plan that parallelizes all disjoint file edits would hide that dependency.

Run the structural check using the GSD installation in the discovery project. If you skipped the live route, use the trusted local installation from Chapter 34 by changing the project argument. The working directory below is the extracted book root.

```powershell
$book = (Get-Location).Path
$project = Join-Path $HOME 'orderflow-discovery'
pwsh -NoProfile -File "$book/code/chapter-86/check-plans.ps1" -Project $project
if ($LASTEXITCODE) { throw 'Resolve the plan inspection failure' }
```

The [checker](../code/chapter-86/check-plans.ps1) puts only the two sample plans in a disposable Git project. It calls the installed Node helper to validate both structures, reads the wave index and asks for phase completeness. The expected result includes an incomplete phase with no summaries. Keep that observation. A structural check has no basis for inventing the execution record or a product owner's approval.

If you carry out the plan tasks yourself, use a disposable copy of the full chapter folder with its sibling OrderFlow directory. The temporary structural project does not contain the application or the teaching model. For a live GSD project, adjust paths and artifact ownership to match the actual workspace before approving execution.

## 86.6 Give the proposal a small executable vocabulary

Maya and Ravi sit down with the product owner. Maya says she should get her first order back. Ravi points out that yesterday he bought exactly the same set of supplies for two desks. If the service remembered only his basket, his second desk might wait indefinitely. The product owner asks whether a second purchase and a second attempt could be given separate names.

Use the word *key* for the label assigned to one purchase intention. A storefront could create a key when the customer confirms a new purchase, keep it through uncertain attempts and retire it when that interaction is resolved. A second deliberate purchase gets a new key. The customer should never have to invent one. A key is useful only when the caller understands which actions represent a continuation of the earlier command.

Open [RetryDecision.java](../code/chapter-86/RetryDecision.java). It is a plain Java program with no Spring context. From the book root, run the following command and keep the output beside your observation note.

```powershell
java ./code/chapter-86/RetryDecision.java
if ($LASTEXITCODE -ne 0) { throw 'The proposed retry examples disagree' }
```

There are eleven comparisons in a single run. They share memory deliberately. The second comparison depends on a purchase remembered by the first one. Restarting the program between these calls would erase the very relationship the model is meant to describe. Conversely, starting the whole run again must reproduce the same answers. Make the lifetime of the state explicit whenever you give these examples to an assistant.

![An accepted key replays an equivalent basket or rejects a mismatch. A fresh request can still encounter a shortage.](images/chapter-86/decision.png)

*Figure 86.1 · The proposed lookup happens before a second reservation decision.* [Mermaid source](images/chapter-86/decision.mmd)

The scope in the program is a pair of values, the authenticated subject and the key. The teaching service assumes one issuer and one order operation. A platform with several issuers, tenants or related operations needs a fresh decision about scope. Never take the subject from the basket simply because the client can provide a convenient field. Read the identity established for this request before considering a saved result.

### Follow the remembered purchase

Maya uses k1 for two units of A and one of B. The first attempt succeeds and stores purchase number one. She repeats the request, listing the products in the opposite order. Available stock is now insufficient. The model returns the first purchase anyway. Why is it legitimate to return a successful result when the warehouse cannot fill the basket?

The warehouse already allocated those units. A fresh availability check would answer whether a second purchase could be made. Maya asked whether the earlier one succeeded. A service that checks current stock first can turn a successful first attempt into a confusing refusal immediately after it consumed the last unit.

Now change the quantities while keeping k1. The model reports MISMATCH. It preserves the earlier record. The following comparison asks for the original quantities again and receives the original answer. Without this last probe, an implementation could report the conflict and silently overwrite the stored request. An unhappy path often deserves a second assertion about what the next customer action will see.

| Situation | Proposed result | What the reviewer should challenge |
| :--- | :--- | :--- |
| Maya repeats k1 with equivalent lines | REPLAY 1 | Did a second inventory decision occur? |
| Maya changes quantities under k1 | MISMATCH | Can the original still be recovered? |
| Ravi uses k1 independently | CREATED 2 | Could he see Maya's purchase? |
| Maya deliberately chooses k2 | CREATED 3 | Has a legitimate new purchase been blocked? |
| Maya tries k3 during shortage, then after replenishment | SHORTAGE followed by CREATED 4 | Should an unsuccessful request bind a key? |
| Maya makes two unkeyed requests | CREATED 5 and CREATED 6 | Is this acceptable for legacy callers? |

That last line is a compatibility decision. A user of an older client would still be exposed to the original problem. State this plainly in the proposal. The product owner may decide that a new endpoint should require a key and that old clients need a migration period. Record both the decision and the population it covers.

### Equality is a business rule

The model represents a valid basket as a map from SKU to quantity. Java map equality compares the entries regardless of the order in which they were supplied. The two construction calls in the example reverse the arguments. The map implementation makes no promise that its iteration order will differ. The claim is that the entries represent equal baskets. Testing the actual HTTP parser with two different line orders is a separate exercise.

This representation discards repeated keys. That is acceptable here because the boundary rejects duplicate SKUs before comparison. In a future product, two lines for the same SKU might carry different gift messages, warehouses or delivery dates. Combining them could change the purchase. Write down which distinctions the customer pays for before choosing how to compare requests.

Imagine introducing a delivery address in a later version. Maya submits a valid command, moves to another desk and changes the address on a repeated attempt. Should that command retrieve the old order, update it or produce a conflict? Each answer places a different obligation on fulfillment. A comparison policy needs a version and a transition story for old records. The current map cannot settle the question.

## 86.7 Take the model to the database review

The product owner likes the demonstration. The database engineer has two concerns. There is a single Java object remembering purchases, and the examples run one after another. What happens when two application instances both receive Maya's first request while the first transaction is still working?

Draw two columns on a whiteboard. Put the first lookup in each column before either write. Both lookups can see no committed result. If both proceed straight to inventory, there may be enough stock to fulfill both. Sorted inventory locks still protect the quantities. The second writer can acquire its lock after the first commits, see adequate stock and complete a second valid reservation. An unchanged inventory test would miss the defect.

### Specify the losing request

Begin a design review with the invariant that at most one purchase may commit for a given retained scope and key. One candidate design gives the database responsibility for admitting a single writer through a unique constraint on the chosen scope. The winning purchase, its lines, inventory effects, event and remembered result must agree at commit. A loser needs a defined way to observe an accepted result, report a mismatch or ask the caller to return later.

Do not ask the implementation team simply to catch an insertion error and read the existing record in the failed transaction. Work out how a conflict is detected, which transaction remains usable and when a fresh read can observe the winner. Ask the team to demonstrate both the winning commit and a winning attempt that rolls back. The second case reveals what happens to the waiting caller when there is no durable result to replay.

A useful test harness will coordinate two independent calls and expose the order of significant observations. Keep at least two units available when both callers want one. Count the purchases, event rows and net stock movement after both requests finish. Compare the identifiers in the replies. If the API permits a temporary in-progress response, define a bounded follow-up and record what ultimately becomes visible. A test that accepts any pair of successful HTTP responses has learned very little.

Repeat the experiment with two different subjects and the same textual key. Both should be able to buy under the proposed scope. Give them enough stock. A global uniqueness rule can appear to prevent duplicates beautifully while denying a legitimate order to another customer. The second subject is the negative control for a rule that has grown too broad.

### Ask how long memory must last

A late retry can arrive after a mobile application reconnects. How long may that take? A service that forgets accepted commands after an hour and a client that retries for a day have made incompatible promises. Ask support for examples of the longest interruption the team actually wants to cover. Include the delay introduced by intermediaries and human intervention.

Choose a retention proposal and describe both sides of its boundary. At the last covered instant the buyer must still be able to recover an accepted result. After the boundary the system needs a stated policy for a stale command. Silently treating a late attempt as a new purchase may be unacceptable. Consider how the caller could discover that it needs human help, and whether the system will retain enough information to distinguish an expired key from one it has never seen.

Keep command retention separate from order retention. An order may live for years while a replay record exists for a much shorter period. Removing the latter must never cancel the former. Include a test in which cleanup runs while a caller is retrieving an accepted result. Ask who owns the operational alert if cleanup stalls or removes records too early.

## 86.8 Hand off a decision that survives a fresh session

Return to the two GSD plans and write the missing outputs in your disposable working directory. The observation note should survive unchanged if the team votes against the proposal. The proposal should be readable by a colleague who has never seen the Java model. Give each an owner and make the scope of the review visible at the top.

A short observation might read as follows.

> On the recorded OrderFlow reference, an authenticated buyer submitted two identical requests with the same header. Both attempts created an order. The identifiers differed. Available A moved from five to three and each order had its own creation event. The exercise used an isolated PostgreSQL fixture. It did not simulate the lost connection reported by the buyer.

Compare that with a proposal.

> For a validated basket and a retained key belonging to the current subject, retrieve the first accepted purchase when the basket is equivalent. Reject changed intent under that key. Leave unkeyed callers on their existing behavior during discovery. Product must decide the lifetime and handling of unsuccessful requests. Engineering must demonstrate concurrent admission and restart recovery before rollout.

The two notes serve different readers. Support can use the first to understand why two orders exist. A product owner can reject part of the second without disputing the evidence. Attach each to the corresponding phase summary when its actual work is complete. Keep the open implementation questions on the roadmap even if both discovery tasks are accepted.

### Exercise · Test a fresh handover

Give a colleague only the two plans and the outputs you wrote. Ask them whether it is safe to enable automatic checkout retries today. Then ask them what would happen if a buyer changes the basket after a shortage. The first answer should be no. The current service has no remembered purchase for the supplied key. The second answer depends on the proposed choice to remember only accepted purchases. The model would allow the changed attempt if inventory permits it, but the team still owes an explicit decision.

Next ask where to place a test for recovery after an application restart. If your colleague points to the Java map, ask what survives process termination. The exercise needs a service implementation with durable state and a harness that restarts the application while preserving the database. That belongs in a later implementation phase. Move the requirement there with its concrete example and the person who will evaluate it.

A final check is to ask a fresh Claude Code session to identify the smallest change it would make now. Restrict it to the two discovery outputs. If it proposes adding a header to the controller immediately, ask which accepted task authorizes a service edit. A good answer may be a documentation correction, an unresolved question or a request for a decision. In a brownfield project the ability to stop at the right boundary is a practical engineering skill.

Maya's support case still needs a person to settle the two existing orders. Even a perfect future implementation cannot infer which historical purchase she intended to keep. Give support the observation, preserve both identifiers and obtain the customer's decision through the approved channel. A change to tomorrow's purchase contract and a remedy for yesterday's purchase are separate pieces of work.

The next chapter uses OpenSpec to consider another apparently small change. A warehouse wishes to stop selling an item temporarily without losing its inventory record. Keep the habit you established here. Find the current behavior, make the proposed difference visible and check that your evidence belongs to the system you are discussing.

[← Chapter 85](chapter-85.md) · [Contents](contents.md) · [Chapter 87 →](chapter-87.md)
