# Chapter 92 · Project Initialization, Requirements Discovery and Roadmap Creation

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVIII · Greenfield Spring Boot Development with GSD

[← Chapter 91](chapter-91.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-92/README.md) · [Chapter 93 →](chapter-93.md)

## 92.1 The customer asks for a pair

Maya has a lamp in her basket and has just found a shade that fits it. The storefront says the lamp is available. It says very little about the shade. She wants to know whether pressing the button will leave her with half a purchase.

Ravi asks the warehouse supervisor. “If we run out of shades, can we send the lamp now and the shade later?”

“We do that for wholesale buyers with a standing agreement. Does this customer have one?”

That second question is the beginning of requirements discovery. The warehouse knows how to deliver a partial order. The buyer has given no indication that she wants one. The distinction disappears easily when a project begins with the instruction to build an order service.

We will give GSD a compact brief, answer the questions needed to resolve this particular purchase, then examine what the workflow carries forward. The result should allow the next engineer to say what happens to the lamp, show which phase must deliver that behavior and describe an experiment that could prove the implementation wrong. An engineer should also be able to tell the wholesale team why its standing agreement has no effect on this release.

### Choose the first promise

Try writing the core value of OrderFlow without using the words API, database or framework. Keep the sentence short enough to read aloud. Here is Meera's first attempt.

> When we accept a basket we reserve all its items together. When we refuse it the buyer's attempt leaves no partial purchase behind.

Read the sentence as a warehouse operator. Does it allow two buyers to receive the same last unit? Somebody could accept both baskets and claim to have reserved every line in each. Add the accounting obligation. The number of units available for a product has to support the quantities the service has committed. This addition changes the evidence the team will need from a single example to an experiment involving competing buyers.

Read it again as a customer. Does it promise that the courier will arrive tomorrow? Does it promise to charge the right price or refund an earlier payment? The sentence supports none of those promises. You have identified a useful first demonstration. You have also established why an enthusiastic description of it as a working online shop would be misleading.

### Order Service workshop · Give a retry a precise meaning

Read the [interview brief](../code/gsd-order-service/docs/PRD.md). In a fresh project invoke `/gsd-new-project` and supply the brief during the interview. A human partner can play the same role. Start by asking which facts survive a lost response. The clerk has a customer identifier, a basket and perhaps a request key. The absence of an order ID is precisely the difficulty.

Write two examples before approving a roadmap. In the first, two deliberate purchases contain the same notebooks. Without a key both purchases should succeed independently. In the second, one response disappears and the storefront repeats the same keyed submission. The clerk must recover the original identifier. A rule that deduplicates every identical basket would fail the first example.

Open [PROJECT.md](../code/gsd-order-service/.planning/PROJECT.md), the [requirements](../code/gsd-order-service/.planning/REQUIREMENTS.md) and the [roadmap](../code/gsd-order-service/.planning/ROADMAP.md). Compare the decisions with your own. The first milestone assigns the aggregate and schema to phase 1, HTTP to phase 2 and customer history to phase 3. A customer can cancel a placed or confirmed order twice and receive 204 both times. Shipping closes the window. The second milestone introduces events and keyed replay. Make the limits of the first release visible to anyone handling timeouts.

Run a context-loss drill. Save the reviewed decisions, clear the conversation with `/clear` and ask another session to explain why a repeat cancellation returns 204 while a repeat creation may return 201. Require a file and an identifier for each answer. If the response relies on memory of the interview, improve the requirement. An accurate answer should mention ORD-03 and KEY-01, including which milestone supplies the latter.

Record the current blocker in [STATE.md](../code/gsd-order-service/.planning/STATE.md). Someone opening the project tomorrow should be able to decide whether to write code, run a missing experiment or ask the product owner a question.

## 92.2 Start an interactive project

For the live exercise use the Git root prepared in Chapter 91. You should have a reviewed installation of GSD Core 1.25.0 for Claude Code, with no application or planning files in this workspace. Start from the book root in a fresh PowerShell terminal if you have closed your previous session. If you already started the interview, read the recovery section later in this chapter before repeating initialization.

```powershell
$book = (Get-Location).Path
$live = Join-Path $HOME 'orderflow-live'
$trial = Join-Path $HOME 'orderflow-replay'
pwsh -NoProfile -File "$book/code/chapter-91/preflight.ps1" -Project $live
if ($LASTEXITCODE -ne 0) { throw 'Review the workspace before starting discovery' }
Set-Location -LiteralPath $live
claude
```

Inside the authorized Claude Code session, enter the following command. If you are taking the manual route, read the [discovery brief](../code/chapter-92/brief.md) and write your own answers as the workshop unfolds. The replay later in the chapter gives you a complete set of reference documents to inspect without an assistant.

```text
/gsd-new-project
```

We are choosing interactive initialization because the fulfillment question needs a decision. The installed command also advertises an automatic route using an idea document. In the pinned workflow the automatic path can proceed through requirements and roadmap creation without the same pauses for approval. Use it only when you understand which decisions it will make from the supplied material. A disputed customer promise is a poor candidate for a silent assumption.

### What to say first

When the workflow asks what you want to build, answer in terms of the buyer and the warehouse. The following example is a suggested opening for the conversation. The wording of the assistant's questions and their order can vary.

> We are building OrderFlow for a storefront. An authenticated buyer submits a basket. We accept every requested line together or refuse the purchase without tying up stock. Two buyers can compete for the last unit. An owner with an order identifier can check the result. Use Java 21, Maven, Spring Boot and PostgreSQL with Flyway. This is a supervised exercise with synthetic stock. Ask about partial fulfillment, validation, ownership and the first release boundary before settling the roadmap.

Why leave out the proposed lock strategy? A customer could describe exactly how much inventory she should see after a refusal without expressing an opinion about database isolation. If you make the technology the first thing the workflow sees, it may spend its most useful questions on the lock implementation. Give it the product uncertainty first. Keep hard constraints such as the approved database visible because they affect which experiments will be possible.

The workshop stages a conversation between several people. As a solo reader, play one role at a time. When acting as the product owner, write down what a buyer is entitled to receive. When acting as the engineer, ask what information would be needed to honor that entitlement. When acting as the operator, ask what you should do if the answer never reaches the buyer.

### Keep the first interview small

A broad order service brief often includes prices, taxes, cancellation before shipment, customer order history, publication to other systems and a checkout API. Those capabilities make a reasonable product backlog. They also compete for attention with the question about the lamp.

For this exercise we will adopt the existing book's reservation boundary. Use the order identifier to look up one purchase. Defer listing and pagination. Retain a local creation event and leave broker delivery for another decision. Defer pricing and payment. Cancellation, expiry and replay protection remain future work. Authentication and ownership stay inside the current exercise because a buyer's ability to look up an order depends on them.

That last point deserves emphasis. A company may configure a gateway to authenticate callers. It still needs an answer to the question of whether a particular authenticated buyer may see Maya's order. Silence on that question can lead a planner to treat everybody who passed the gateway as an authorized reader. Put the example in the conversation before a controller has a chance to make the decision accidentally.

## 92.3 Ask for examples that separate two plausible answers

A useful question often takes the form “Which of these two outcomes would you defend?” Give the product owner a choice between outcomes a competent engineer could reasonably implement. Record who made the decision and the condition under which it would have to change.

### The shortage occurs on the second line

Five lamps are available. There are no matching shades. Maya asks for one of each. The warehouse can set aside a lamp for her while she considers a substitute, or it can return the lamp to ordinary availability immediately. The supervisor likes the first approach. The storefront owner points out that Maya never asked for a hold. They agree to refuse the basket and leave all five lamps available.

Turn the example into an external observation and a persistent observation. The buyer receives a conflict identifying the unavailable shade. The operator sees the original balance and no committed purchase, line or creation record for the attempt. If you kept only the HTTP observation, a controller could report a conflict after a partial write. If you kept only the inventory observation, the service could refuse every purchase and look wonderfully conservative.

Add a positive example at the same time. With five lamps available, a request for three succeeds and leaves two. The service returns an identifier and PENDING_PAYMENT. That status describes the order at this point in the exercise. It supplies no evidence that a payment handler exists. Ask the team to identify the test that connects the returned identifier to the recorded quantity and creation event.

### Somebody submits a strange basket

An assistant may propose to “validate line items.” Ask the owner to give you the smallest allowed request, the largest and two that should fail. For OrderFlow we accept one through fifty distinct lines. A quantity is a JSON integer from one through one thousand. A product identifier uses one through thirty-two uppercase ASCII letters, digits or hyphens. The reference grammar is `[A-Z0-9-]{1,32}`. Keep identifiers case sensitive.

Now offer the product owner two lines for A, each asking for one unit. A reasonable implementation could combine them. Another could refuse the duplicate to expose a storefront defect. Our contract rejects duplicate identifiers with a bad request. This choice also prevents the application from guessing how repeated lines should be combined if a future version adds line-specific options.

Give the reviewer a diagnostic example with an otherwise valid basket. Product B is active but has no available units. Product Z is unknown. The request lists Z first. Which problem should the service identify? We choose ascending SKU order, so the first failure is the shortage on B. The missing item would become visible if B had enough stock. Reversing the input order leaves the answer unchanged.

The implementation will have to distinguish invalid input from an unavailable catalog entry and an inventory shortage. Keep the decisions visible in a table when reviewing the requirements. The detailed agreement in [Chapter 82's placement requirements](../code/orderflow/bmad-workshop/_bmad-output/planning-artifacts/prd.md) supplies the constraints behind the shorter reference identifiers in this chapter.

| Observation | Decision for this exercise | Useful counterexample |
| :--- | :--- | :--- |
| Invalid request shape or repeated SKU | 400 | Request the same active item twice |
| First failing SKU absent or inactive | 422 identifying that SKU | Use an existing but inactive product |
| First failing SKU active with insufficient stock | 409 identifying that SKU | Submit Z before the earlier shortage on B |
| Accepted purchase | 201 with ID and pending status | Ask for exactly the last available quantity |
| Lookup by the authenticated owner | 200 with ID and status | Repeat with a different authenticated buyer |
| Unknown ID or purchase belonging to another buyer | 404 | Compare the two cases from the same account |
| Missing authentication | 401 | Submit otherwise valid input anonymously |

### One more customer arrives

The supervisor now offers one remaining lamp to the storefront. Twenty successful responses would clearly be wrong. Twenty refusals might be wrong as well. Set up twenty eligible buyers or requests under controlled conditions, each asking for that single unit. The expected result is one accepted purchase, nineteen conflicts, a remaining balance of zero and only the winning purchase's line and creation record.

Ask why a nonnegative database constraint is insufficient. Imagine the code attempts a decrement, discovers the stock has already been consumed and simply continues to write an order. The quantity is still zero. The warehouse now owes an additional customer a product it does not have. The test has to count accepted purchases as well as units on the shelf.

The exact timing of the twenty callers is a test design question. It is possible for a concurrent test to pass without exercising every dangerous schedule. Keep the named trial as useful evidence and leave the design review of transaction boundaries and competing writers in place. A finite demonstration has limits even when it produces the right answer every time you run it.

## 92.4 Give the decisions a permanent address

As the interview proceeds, GSD records project context and moves through workflow preferences, optional research, requirements and a proposed roadmap. In the ordinary single-repository layout used here, look in .planning. If you work in a different scope, consult the paths returned by the project's initialization query. Avoid assuming that a familiar file at a higher directory belongs to the current work.

The project document should read like a conversation your colleague can join tomorrow. The buyer needs the whole basket. The warehouse must account for stock. The application will run first in a controlled environment. An accepted purchase has a stored identity. Look particularly closely at the distinction between an active requirement and a validated capability. No application has been built in the live project. There is very little you could honestly describe as validated product behavior.

| Document | Question to ask at the desk |
| :--- | :--- |
| PROJECT.md | What problem are we prepared to solve and which promises have we declined? |
| config.json | What will this workflow do without waiting for another decision? |
| REQUIREMENTS.md | How will we recognize the agreed outcomes? |
| ROADMAP.md | Which phase owns each outcome and what must already exist? |
| STATE.md | Where should a new session resume? |

### Choose preferences in the context of the experiment

For the live workshop, prefer interactive decisions and a moderate level of detail. Enable plan review and verification where the workflow offers them. Use your approved model profile. A balanced choice is a practical starting point when available. Keep local planning documents in Git for the single-repository exercise after confirming they contain only material appropriate for the repository. These are teaching choices. An organization working with restricted material may need a different storage arrangement.

Start with sequential application changes. Consider what two workers would share if one were adding a migration while another changed the database fixture. They might touch different files and still disagree about whether a table exists, whether the fixture begins empty or who owns the operation that cleans it up. A switch enabling parallel work cannot settle those dependencies.

If you later run independent builds, give each a separate workspace and database lifecycle. Use a dynamically allocated test port for a real HTTP test. Coordinate access to generated output and dependency caches. Before approving parallel execution, ask what happens if one worker starts a clean build just as the other reads a test report. A surprisingly large part of the discussion is about which files can disappear while somebody else is using them.

The assistant may offer domain research. Give that work a precise question such as how the approved Java stack can exercise an actual PostgreSQL migration in an isolated test. Ask for the versions examined, the source of the recommendation and an alternative when a container runtime is unavailable. A research summary proposing a stock policy needs a conversation with the person who owns inventory. The authority to choose the policy belongs to that person.

### Inspect the generated settings

When the live workflow has written the files, open a separate PowerShell terminal and inspect the actual output. The following block is for the ordinary live layout. The educational replay intentionally omits parts of the host configuration, including a generated configuration file. It would be misleading to read settings from the replay as if they described your account.

```powershell
$live = Join-Path $HOME 'orderflow-live'
Get-ChildItem -LiteralPath "$live/.planning" -Force
$config = Get-Content -LiteralPath "$live/.planning/config.json" -Raw | ConvertFrom-Json
$config | Select-Object mode, granularity, model_profile, commit_docs, parallelization
$config.workflow | Format-List
git -C $live status --short
git -C $live log -5 --oneline
```

The project workflow can commit documentation during initialization. A clean status alone will not show what was written. Examine the recorded changes and read the files. If you declined document tracking, inspect the local copies and record where the team expects to find the shared decisions. If no commits exist yet, Git's log command can report an empty history. Check whether that is what you intended.

### Keep instructions short enough to challenge

The installed workflow can generate or refresh project instructions near the end of initialization. In the local Claude Code exercise inspect the root CLAUDE.md when it is present. Compare it with the [proposed team conventions](../code/chapter-92/conventions.md). Keep any approved GSD workflow instructions intact when integrating your own decisions. Make a reviewed change and inspect the difference before asking an assistant to use it.

A useful project rule for OrderFlow is that an applied schema migration is preserved and a later schema change receives a new migration. The evidence is a versioned file and an inspection of what changed. A useful phase decision is that the reservation operation visits distinct SKUs in ascending order. The evidence is a pair of baskets with the same lines in opposite orders and a review of competing writers. The first convention follows the project through its lifetime. The second deserves its explanation alongside the phase that implements it.

Resist the urge to import every rule from an unrelated Java service. An instruction that every monetary field use exact decimal arithmetic is sensible in a pricing service. An assistant may read it here and add a price to every line. The present contract does not own a price. Record the constraint with the deferred pricing question and keep today's checklist focused on the decisions this service can exercise.

## 92.5 Make the roadmap earn approval

The live workflow may offer a choice between a vertical product increment and a structure organized by technical layers. Ask what a person can observe after each proposed phase. For this workshop we want a thin, independently testable foundation, then a complete reservation behavior, then a release rehearsal. A vertical approach to the customer behavior keeps validation, persistence and response handling together. Explain why the first database demonstration deserves a separate checkpoint if the generated roadmap folds it into the first feature.

Consider two roadmaps. The first ends its second phase with an endpoint that accepts an order and promises to add inventory protection later. The second ends its second phase only after a refused basket leaves the earlier balance intact. Both can have a controller, repository and database. Only the second has a coherent answer to Maya's question at that milestone.

![An obligation becomes part of the first milestone only after a counterexample and evidence owner can be identified.](images/chapter-92/decision.png)

*Figure 92.1 · A roadmap review follows a promise through an observable example to an accountable phase.* [Mermaid source](images/chapter-92/decision.mmd)

### Phase 1 · Foundation

FOUND-01 owns a small experiment. Start a disposable PostgreSQL database, apply the first migration and ask Flyway to migrate it again. The second pass should have no new migration to apply. This lets an engineer diagnose database access, version and migration issues before a complicated HTTP request becomes the first symptom.

The foundation is intentionally limited. A student who sees the table names can still ask whether a buyer can submit a request. The answer is that the checkpoint establishes the conditions for testing persistence. A working web operation is a later promise. Make the distinction visible in the demonstration invitation. Invite a database reviewer to inspect the schema instead of inviting a buyer to place an order.

### Phase 2 · Reservation

ORDER-01 owns validation and the first failure in SKU order. ORDER-02 owns the identity and pending status returned for a successful purchase. ORDER-03 owns the all-or-nothing effect and the final-unit case. ACCESS-01 owns authenticated use and owner-only lookup. EVENT-01 owns the local creation record and the consequence of its failure.

Ask the planner to explain why the event belongs here. A later integration phase could deliver the event to a shipping application. Creating the record is part of the purchase agreement because losing it would leave no durable indication for that future work. Cause the insert to fail and inspect the purchase. A committed purchase with a missing record violates the current promise even if the shipping application will arrive months later.

The teaching phase contains two plans in sequence. The first establishes a deliberately failing example. The second repairs the decision that allowed a shortage to pass unnoticed. A product team approving the phase should see a passing application suite. The temporary failing point is a supervised teaching observation. Never treat an unfinished plan's successful demonstration of a defect as permission to release the defect.

### Phase 3 · Release

VERIFY-01 asks the team to demonstrate the service over a local HTTP connection and explain what remains unsafe for real orders. Try the same basket twice with ample inventory. The current application can create two purchases. A person can see how this might happen when a connection drops before the first reply arrives. The release record must acknowledge it.

This phase deliberately ends with a hold on public traffic. It can be a successful exercise because the team has learned where a promise fails. If the roadmap describes the final phase as a production launch, ask for the operating decisions, live identity evidence, workload observations and lifecycle behavior that would justify the description. Move the launch out of this milestone if those answers are missing.

### A review request that leads to a better roadmap

In the interactive route, read the proposed phases before approving them. Use the workflow's opportunity to request changes. The following example gives the planner both a reason for revision and a way to recognize a satisfactory answer.

> Show where the roadmap requires a purchase to roll back when the local creation record cannot be written. Keep that observation with the reservation behavior. Leave event delivery and public launch outside this milestone. Show the first phase where we can demonstrate a migration on a new database, then identify the phase responsible for the repeated purchase example. Report anything that still lacks an owner.

Compare the revised proposal with the requirements again. Moving a requirement can remove it from the old phase without placing it in the new one. Ask for an explicit owner for each current obligation and the next decision for each deferred one. Approve only when you can explain the consequences of that assignment to the people who will carry it out.

## 92.6 Reproduce the planning checkpoint

Return to a PowerShell session at the book root. The next exercise is available whether or not you conducted an interview. We will ask the [replay script](../code/gsd-orderflow/replay.ps1) to create the separate project named in Chapter 91. The script uses authored examples and leaves the live repository alone. It needs a fresh path. Keep this directory for the following chapters.

```powershell
$book = (Get-Location).Path
$trial = Join-Path $HOME 'orderflow-replay'
pwsh -NoProfile -File "$book/code/gsd-orderflow/replay.ps1" -Destination $trial -Step Plan
if ($LASTEXITCODE -ne 0) { throw 'Inspect the replay setup' }
foreach ($name in 'PROJECT.md','REQUIREMENTS.md','ROADMAP.md','STATE.md') {
    Get-Content -LiteralPath "$trial/.planning/$name"
}
```

Begin with the state file. The replay is ready for a first plan review. Nobody has executed the plans in this example simply because the files are present. The supplied phase files let us inspect decisions that would normally appear later in a live project. They are deliberately kept together so that the class can compare the documents without waiting for multiple assistant sessions.

Read the [reference requirements](../code/gsd-orderflow/blueprint/.planning/REQUIREMENTS.md) beside the [reference roadmap](../code/gsd-orderflow/blueprint/.planning/ROADMAP.md). For each pending requirement, trace its row in the table to the list in the corresponding phase. Try covering the identifiers with your hand and explaining why the goal depends on that behavior. A perfect set of identifiers can still accompany a weak phase goal.

### Make a requirement disappear

The [assignment checker](../code/chapter-92/inspect.ps1) knows the seven identifiers and the teaching format. It compares the pending requirements, their trace rows and the roadmap assignments. The optional challenge removes the event assignment from an in-memory copy of the roadmap. The original files remain untouched.

```powershell
pwsh -NoProfile -File "$book/code/chapter-92/inspect.ps1" -Project $trial -Challenge
if ($LASTEXITCODE -ne 0) { throw 'Inspect the requirement mapping' }
```

The first message should confirm seven assignments across three phases. The second should confirm detection of the missing event assignment. Why simulate that particular omission? The local record is easy to lose when someone moves shipping work into a later milestone. A reader who sees EVENT-01 in the requirements file alone can assume the topic is covered while nobody has responsibility for its implementation.

Now invent a change the checker would miss. Replace the meaning of EVENT-01 in your own notes with a promise to write an informational log message. Leave its identifier and phase untouched. The mapping would still be consistent. The service could lose the message after an order commits, and the next application would have no durable creation record. This exercise explains why review needs both a mechanical check and a conversation about the consequence of failure.

Do not run this narrow format check against a live project and demand that the team rename its requirements until it passes. If your output uses different identifiers, create a small cross-reference. Record the live identifier, the equivalent teaching obligation and any difference in scope. If a phase combines two obligations, ask for a separate observation for each. Use the cross-reference to direct review, then protect your own format with its own tests.

### Review the two numbering systems

You may remember a different identifier for the all-or-nothing example. Story 2.2 in the earlier OrderFlow work referred to FR-3 and the stock obligation NFR-2. The new roadmap calls the corresponding reservation requirement ORDER-03. That change can interrupt a perfectly good review if the warehouse supervisor has been following the earlier record.

Keep a note that ORDER-03 carries forward both the failed basket observation and the last-unit challenge. Record that the outbox insertion failure, previously exercised alongside those examples, now has an explicit obligation under EVENT-01. Follow each back to the specific assertion before reusing an earlier test. A single line saying that the old story is covered by the new phase would conceal which part of the agreement moved.

Here is a practical way to check the note. Have the reviewer start with an old failure report and find its new owner. Then reverse the direction. Starting with EVENT-01, ask which older example would fail if the service quietly committed an order after losing its creation record. You should reach the fourth acceptance example from the earlier workshop. A cross-reference that works in both directions gives a team a useful migration aid when it changes development methods.

## 92.7 Recover an interrupted interview

Imagine that a Git signing prompt failed just after the workflow wrote the requirements. You come back the next morning to a planning directory with a project description and a requirements file. The roadmap is missing. Should you delete the directory and start over?

First inspect the files, Git status and recent commits. Preserve the answers the team has already reviewed. The command used for the greenfield preflight in Chapter 91 should now object that the project is no longer empty. For this situation ask the installed helper directly about the existing state. The following inspection belongs in the live repository.

```powershell
$live = Join-Path $HOME 'orderflow-live'
Push-Location -LiteralPath $live
try {
    git status --short
    Get-ChildItem ./.planning -Force
    $raw = node ./.claude/gsd-core/bin/gsd-tools.cjs query init.new-project
    if ($LASTEXITCODE -ne 0) { throw 'Check the installed helper' }
    $raw | ConvertFrom-Json | Select-Object project_exists, init_incomplete,
        requirements_exists, roadmap_path, state_path
} finally { Pop-Location }
```

The pinned workflow has a recovery branch for an existing project whose initialization is incomplete. After resolving the underlying Git problem, review the detected state before using `/gsd-new-project` to resume in that case. When initialization is already complete, inspect `/gsd-progress` instead. If the reported classification contradicts the files you see, check the worktree and active scope before issuing another write command.

A failed commit and an absent decision are different problems. If the requirements exist only in the working tree, review them before deciding whether to record them. If the interview stopped before the supervisor answered a question about customer ownership, resume the conversation. A Git repair cannot supply the missing answer.

## 92.8 The morning after approval

Give a colleague the project, requirements, roadmap and state. Ask them what happens when a buyer selects a lamp and an unavailable shade. Then ask what happens if the creation event cannot be recorded. A useful handover should reveal that neither attempt may leave a committed purchase, even though the buyer may observe different failures. The colleague should be able to locate the responsible phase without knowing which assistant produced the documents.

Finish with a deliberately awkward request. A wholesale customer wants partial delivery tomorrow. Would the team change a validation rule, extend the existing agreement or introduce a separate kind of order? Do not settle that question in a project instruction file. Ask how the customer expresses consent, what happens to the unfilled lines, how a buyer recognizes a partial result and whether downstream systems can handle it. Record the request outside the current reservation promise until those decisions have owners.

Maya can now be told what pressing the button is supposed to mean. The engineering team still owes her an explanation of how it will protect that meaning when requests overlap and a later write fails. [Chapter 93](chapter-93.md) takes the approved roadmap into architecture and technical planning. Keep the replay at the Plan checkpoint. The most useful next action is to challenge the proposed transaction before anybody writes it.

[← Chapter 91](chapter-91.md) · [Contents](contents.md) · [Chapter 93 →](chapter-93.md)
