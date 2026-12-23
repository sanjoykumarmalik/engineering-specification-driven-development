# Chapter 98 · Designing Specifications, Proposals and Implementation Tasks

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIX · Greenfield Spring Boot Development with OpenSpec

[← Chapter 97](chapter-97.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-98/README.md) · [Chapter 99 →](chapter-99.md)

## 98.1 A question about the second line

A support engineer brings two screenshots to the first OrderFlow design review. Both show the same basket. In one, a missing product is at the top. In the other, the storefront has sorted the products by name and moved the missing one to the bottom.

“Which item should I ask the customer to remove?” she asks.

Ravi has a ready answer. Ask them to remove the missing product. Then she explains that another product in the basket has just sold out. Removing either item will leave an order the service still cannot accept. She needs to know which problem the service will report first and whether trying the purchase will consume anything along the way.

There is no Java application in our new repository yet. There is no exception handler to consult and no SQL query to trace. We have the freedom to settle this question while the cost of changing our minds is a few sentences. We also have the responsibility to leave the next engineer something more precise than the memory of this conversation.

In this chapter we will prepare the first OpenSpec change for OrderFlow. We will give the application a small public contract, decide where an order becomes durable and design a set of tasks that can reveal a mistake in the transaction. Then we will deliberately weaken the specification in two different ways. Both weakened versions will pass strict validation. Seeing exactly how that happens will help you decide what another reviewer needs to check.

### Choose an answer before opening the files

Call the missing product Z and the sold-out product B. The basket requests one of each. The customer is authenticated and both lines are well formed. The warehouse knows B, and B is active. Z has no catalog entry. The storefront sends Z first.

There are at least three defensible answers. The service could inspect lines in submission order. It could collect every problem and return a list. It could choose a stable order of its own and stop at the first problem. Each choice gives support a different explanation to offer the customer. Choose one now and write down a consequence you are willing to accept.

The teaching team chooses a stable order based on SKU. It will report the shortage of B, even when Z arrives first. If a team member later proposes returning a list, we should have a place to discuss the additional reads, the response format and what happens when the stock changes during those reads. That decision deserves its own review. A loop that happens to continue after the first error should never make it for us.

## 98.2 Give the change a name and a boundary

Look at the two names we will use throughout the workshop. The change is called `add-order-placement`. The capability is called `order-placement`. The first describes a piece of work that will eventually end. The second describes behavior the team will continue to maintain.

Imagine that six months from now a colleague wants to add a minimum order quantity. She will look for the current rules about placing orders. She may have no idea which original proposal introduced them. A name like `phase-one` or `spring-boot-setup` would give her little help. The capability name should make sense after the people who remember the project kickoff have moved on.

The [reference proposal](../code/openspec-orderflow/change/proposal.md) begins with the lamp and its matching shade. That small detail does useful work. A lamp by itself might be acceptable to some customers. In this example the buyer requires the pair. An implementation that accepts one line and politely reports the other as unavailable fails the proposal, however helpful the message sounds.

### Write the first paragraph for the person who can say no

Suppose a draft says, “Build the order microservice with a controller, service layer and persistence.” A team can deliver all three classes without settling whether a partial basket may be sold. The proposal should help a product owner decide whether the effort is worth pursuing. Ask the writer to describe the loss the buyer or operator would experience if the team made the wrong choice.

A useful review exercise is to read only the paragraph explaining why the change matters, then ask what an attractive but unacceptable solution might look like. In our case the warehouse might reserve the lamp, leave the shade on back order and promise to call later. Can you point to the words that rule out this solution? If you cannot, the proposal needs another sentence before it needs another diagram.

The impact section also names a client that must treat a lost reply as uncertain. That sounds like an implementation detail until you follow a real request. An order can commit just before the connection drops. The buyer may press the button again. Unless we implement a way to distinguish a retry from a second purchase, the service can accept both. A proposal that promises a safe retry would quietly double the scope of this change.

### Keep the footprint small enough to explain

The service will create a pending purchase and let its owner retrieve it by a known identifier. These operations belong together in the teaching change. Without the read operation the customer cannot confirm the state of a purchase whose identifier they have received. Without the ownership rule, anyone who learned that identifier could try to inspect it.

Why leave listing out? A list needs a definition of whose orders it contains, how they are sorted, how a buyer moves between pages and what to do when a new purchase arrives between reads. It might also give support a way to find an order after an uncertain response. Those are worthwhile questions. They deserve deliberate answers before the team promises recovery through a listing endpoint.

| Review question | Current agreement | Consequence for this change |
| :--- | :--- | :--- |
| Can the warehouse substitute a different shade? | The buyer must receive the requested basket together. | A shortage refuses the attempt. |
| Does successful placement mean the buyer has paid? | The new order awaits payment. | The response reports PENDING_PAYMENT. |
| Can another customer use an order identifier? | Only the owner may retrieve the purchase. | A foreign identifier gives the same missing outcome as an unknown one. |
| Will shipping receive a message? | The service stores a local record for a future publisher. | Broker delivery remains open. |
| May the storefront repeat a timed-out purchase automatically? | The service has no agreed retry identity. | The client must handle uncertainty explicitly. |

Keep a copy of this table outside the replay directory if you want to annotate it. Each row suggests a question for the next review. It is perfectly reasonable for a real team's answers to differ. Put the consequences into its live change before asking anyone to implement them.

## 98.3 Open the change in the right workspace

Chapter 97 established two ways of working. The live workspace is where you make decisions with Claude Code or create the artifacts manually. The trial workspace is where you can reconstruct the book's decisions and obtain the same test setup as another reader. The commands in this section are alternatives for separate directories. Do not create a second proposal under the same name in an existing change directory.

If you are returning in a new terminal, start at the extracted book root. Define the paths you need. These examples follow the Windows layout established in the previous chapter.

```powershell
$book = (Get-Location).Path
$live = Join-Path $HOME 'orderflow-os-live'
$trial = Join-Path $HOME 'orderflow-os-replay'
$cli = Join-Path $HOME 'orderflow-os-tools/node_modules/.bin/openspec.cmd'
$runner = Join-Path $book 'code/openspec-orderflow/replay.ps1'
$change = 'add-order-placement'
$env:OPENSPEC_TELEMETRY = '0'
$env:Path = "$(Split-Path $cli -Parent);$env:Path"
& $cli --version
if ($LASTEXITCODE) { throw 'Resolve the local OpenSpec installation first' }
```

Check that the version is 2.4.1 before comparing output with this book. The absolute path selects the CLI for the PowerShell examples. A Claude Code session also needs to resolve the intended executable from its own environment. If you launched the editor before preparing the command path, confirm the version from the actual session. Two open terminals can easily disagree about which tool is installed.

### Live route with Claude Code

Open the live project created in Chapter 97. First inspect the proposal skill installed under `.claude/skills/openspec-propose/SKILL.md`. Read its planning boundary and check the active workspace. In the core profile used here the proposal skill prepares planning artifacts. Implementation is a separate action. If the session offers to start writing Java immediately, stop and check which instruction and workspace it is following.

Use the following request in an authorized Claude Code session. The compact wording leaves room for questions while fixing the outcomes our reviewers have already agreed.

```text
/openspec-propose Create add-order-placement for the new order-placement capability.
The buyer needs one complete basket. Reserve every requested line together
or leave stock unchanged. Accept one to fifty distinct lines. Inspect valid
lines in ascending SKU order. An active shortage returns 409 and names the SKU.
An absent or inactive product returns 422. A successful purchase returns 201
and a pending order identifier. Only the authenticated owner can read it.
Record one creation event in the same PostgreSQL transaction. Use Java 21,
Spring Boot and Maven. Ask about unresolved behavior before drafting.
Keep payment, listing, cancellation, retries and event transport outside
the change. Prepare the planning files and stop before source changes.
```

What should the assistant ask? The minimum and maximum quantity matter. So do the legal characters in a SKU, the response for a duplicate line and what the owner sees when a purchase cannot be found. Decide these before accepting a draft. If the assistant silently chooses reasonable defaults, write those choices down and ask the product owner to confirm them. A plausible answer is still a decision someone has to own.

The files from your session may differ from the supplied examples. Keep them. Compare the proposed outcomes and the tests they would require. A task list for a live project built from an empty directory will normally contain more construction work than the three teaching tasks we will inspect later.

### Live route without an assistant

If you prefer to author the files yourself and have no active change yet, use the following block in place of the Claude Code request. It checks the local root, asks for creation guidance, creates the change and prints the proposal instructions. It leaves the actual writing to you. Use the project initialized in Chapter 97.

```powershell
Push-Location $live
try {
    $list = & $cli list --json
    if ($LASTEXITCODE) { throw 'Read the list diagnostic before proceeding' }
    $project = $list | ConvertFrom-Json
    if (!$project.root.path) { throw 'No OpenSpec root found' }
    $expectedRoot = (Resolve-Path '.').Path
    if ((Resolve-Path -LiteralPath $project.root.path).Path -ne $expectedRoot) {
        throw 'The active OpenSpec root differs from this project'
    }
    if (Test-Path "openspec/changes/$change") { throw 'Review the existing change first' }
    & $cli instructions create --json
    if ($LASTEXITCODE) { throw 'Inspect the project configuration' }
    & $cli new change $change
    if ($LASTEXITCODE) { throw 'Creation failed' }
    & $cli instructions proposal --change $change --json
    if ($LASTEXITCODE) { throw 'Cannot retrieve proposal instructions' }
} finally { Pop-Location }
```

Read the supplied proposal alongside the generated instructions and write your own file at the indicated output path. Inspect the status after saving. Request the instructions for specs and design as each becomes available, then do the same for tasks. OpenSpec can tell you what an artifact should contain and where it belongs. The command that prints those instructions does not write your team's answer.

### Reproducible route with the teaching packet

For the rest of the worked exercise we use the trial initialized in Chapter 97. If you completed only the live route, create the separate trial with the Init step in the [replay guide](../code/openspec-orderflow/README.md) before continuing. Run the following step once. If the trial already reached Propose, move straight to inspection.

```powershell
pwsh -NoProfile -File $runner -Cli $cli -Destination $trial -Step Propose
if ($LASTEXITCODE) { throw 'Preserve the trial and inspect the proposal step' }
Get-ChildItem "$trial/openspec/changes/$change" -Recurse -File -Force |
    Select-Object FullName
```

The runner places the reviewed teaching artifacts into a new change and checks their structure. At this point there is no Maven application to run in the trial. A teammate who says the change is complete could be looking at an entirely accurate tool response. The next exercise explains how to interpret that response.

## 98.4 Read three different answers from the same change

Run the following commands in the trial. We want to know whether the planning artifacts exist, which requirements the tool recognized and how much of the implementation checklist has been marked complete. Save the output in your review notes if you wish to compare it with the next chapter.

```powershell
Push-Location $trial
try {
    $statusJson = & $cli status --change $change --json
    if ($LASTEXITCODE) { throw 'Status failed' }
    $state = $statusJson | ConvertFrom-Json
    $state.artifacts | Select-Object id, status, requires | Format-Table -AutoSize
    $state.isPlanningComplete

    $showJson = & $cli show $change --type change --json
    if ($LASTEXITCODE) { throw 'Change inspection failed' }
    $parsed = $showJson | ConvertFrom-Json
    $parsed.deltas | ForEach-Object {
        [pscustomobject]@{
            Operation = $_.operation
            Requirement = $_.requirement.name
            Examples = $_.requirement.scenarios.Count
        }
    } | Format-Table -AutoSize

    $applyJson = & $cli instructions apply --change $change --json
    if ($LASTEXITCODE) { throw 'Task inspection failed' }
    ($applyJson | ConvertFrom-Json).progress | Format-List total, complete, remaining
} finally { Pop-Location }
```

The reference run reports four completed planning artifacts. The proposal opens the way for the specification and design. The tasks depend on both. The tool recognizes four added requirements with ten scenarios between them. Implementation progress is zero completed tasks out of three.

The last observation can surprise someone who has worked with ticket systems where the word complete usually means the feature is finished. Here the planning status describes the artifacts that the workflow requires. The progress object describes marks in a checklist. Neither command starts an application. A user who needs to know whether the purchase really survives a database failure should ask to see a different kind of evidence.

### Compare the two sides of the change

Open the [specification delta](../code/openspec-orderflow/change/specs/order-placement/spec.md). In the trial its path runs through `openspec/changes/add-order-placement/specs/order-placement/spec.md`. The proposed requirements appear under ADDED Requirements. Compare that with the eventual destination, `openspec/specs/order-placement/spec.md`. In this fresh exercise the destination has no accepted rules yet.

Why bother with a delta for a capability that has never existed? The team can now review its entire first contract before incorporating it into the maintained specification. If the first design review uncovers a disagreement, the disagreement stays in the change. Another engineer inspecting the maintained specifications will have no reason to assume a feature has already been accepted.

In a real repository, stop and investigate if the destination already contains an order-placement specification. Perhaps a colleague created it as part of an earlier change. Perhaps you opened the wrong workspace. Compare the proposed requirement headings and intended outcomes with the existing ones before deciding whether the change adds a rule, revises one or introduces a different capability. Chapter 46 showed why two change directories can still compete for the same destination.

## 98.5 Make the failure examples earn their space

The first requirement accepts a complete basket. Read the legal shape of a line before looking at the successful purchase. There may be one through fifty distinct lines. A SKU contains uppercase letters, digits and the permitted hyphen character. Its length is limited to thirty-two characters. Quantity is an integer between one and one thousand inclusive. A duplicate SKU is invalid.

A colleague suggests merging duplicate lines before validation. Consider two submitted lines each asking for six hundred units of A. Both quantities are individually valid. The merged quantity exceeds the agreed maximum. What should the buyer see? The published rule for this exercise avoids the ambiguity by refusing the duplicate. A team choosing to merge must decide whether bounds apply before or after aggregation. It may also have to explain where validation errors appear on the buyer's two original lines.

### Separate a malformed request from a refused purchase

Use the following four examples to rehearse the boundary. Assume the caller is authenticated and the request body is valid JSON. The second row uses a lowercase letter deliberately. The third and fourth rows use a syntactically valid product code.

| Submitted line | Catalog state | Expected result | Reason |
| :--- | :--- | :--- | :--- |
| A, quantity zero | Active, five available | 400 | Quantity is outside the allowed range. |
| a, quantity one | A is active | 400 | The supplied character is outside the SKU grammar. |
| C, quantity one | Inactive, five available | 422 with C | A valid code cannot be sold. |
| B, quantity one | Active, zero available | 409 with B | The requested quantity cannot be reserved. |

An employee may reasonably describe all four cases as “the order failed.” A storefront developer has four different decisions to make. A quantity editor might highlight its input. An inactive item might be removed from the current offer. A temporary shortage might lead the buyer to try a smaller quantity or return later. If the service silently changes lowercase input to uppercase, the buyer could end up purchasing a product under a rule the catalog team never approved.

For our original screenshot, the most useful example is the pair Z and B. We could have illustrated the two errors separately and still left a substantial ambiguity. A service that stops on the first submitted line and a service that sorts by SKU would pass both single-item examples. They disagree when the two failures occur together.

Now ask a stronger question. Does seeing B in the response prove that the service sorts the basket? Imagine a developer who collects all shortages first and considers missing products only if no shortage exists. That implementation also reports B. Give the developer a missing A and a short B. The agreed order now requires 422 for A. The developer's shortcut still reports B. This is a useful candidate for a second mixed case in a future review.

### Examine the other side of a refusal

In the later-shortage example A begins with five available units. The buyer requests one A and one B. B has none available. Write down the final balance for A. If your answer is four, describe the purchase that owns the fifth unit. The team has promised to create no purchase on refusal. Nobody has a claim to that missing unit.

Our requirement therefore names effects that must be absent. The warehouse needs to know the earlier balance was preserved. The buyer must have no partial purchase. The event consumer must have no record suggesting that a new purchase exists. These observations belong together because a programmer can easily satisfy one while violating another.

A test that checks only for a conflict can miss a stock leak. A test that inspects only the order table can miss an outbox record written in another transaction. A test that looks only for a nonnegative balance can miss a purchase that was accepted without reserving anything. The point of a detailed refusal example is to give a reviewer several independent ways to disprove success.

### Use an exact count for competition

Twenty buyers ask for one unit each when only one unit remains. An earlier draft said the service should prevent overselling. Ravi asks whether a service that rejects all twenty requests would satisfy that sentence. It would certainly avoid selling too many.

The scenario now expects one success and nineteen conflicts. It also names the committed result, including the purchase, its line and the local creation record. The identities of the successful callers may vary between test runs. The counts must stay the same under the exercise conditions.

Keep the scope of this example clear. We assume a functioning database and a fixture in which all twenty requests are otherwise valid. A production incident involving timeouts deserves its own investigation. The controlled experiment gives the reviewer a particular failure to recognize. It cannot establish how frequently the problem might arise under a completely different workload.

## 98.6 Make the design explain the examples

The [design document](../code/openspec-orderflow/change/design.md) describes a service transaction, ordered inventory locks and an outbox write. Put a finger on each decision and find the example it protects. If you cannot find one, ask whether the decision addresses an operational constraint the team has yet to make explicit.

Consider the ordering rule. Two customers submit the same products in opposite orders. One begins with A and the other with B. If each transaction takes the first lock in the order it receives the lines, the two transactions can acquire one lock apiece and then wait for each other. Acquiring locks in the same ascending order removes that particular cycle. A separate inventory writer following another convention can reintroduce contention. The design records the assumption about other writers because it is easy to forget once the demonstration passes.

The public agreement about which SKU the service reports and the internal decision about which lock it takes first happen to use the same ordering. They answer different questions. An implementation could acquire locks in a safe order and still report errors in submission order. Another implementation could report the correct error after taking locks inconsistently. Review the diagnostic example and the concurrency reasoning separately.

### Follow a failed insert

Ask the database engineer to choose the latest operation in the proposed transaction that could fail. In the example, order and line inserts have already been attempted when the database rejects the creation record. If the service has committed the purchase in a separate step, an exception in the outbox writer cannot undo that earlier commit.

The design keeps both persistence mechanisms on the same data source and inside the service transaction. The Java implementation will use JPA for stock and JDBC for the purchase records. Those names alone cannot establish that the operations share a transaction. The acceptance example asks the test to induce the late failure and inspect what survived. Look for that evidence when you review the implementation.

A tempting alternative is to publish a message immediately when the first insert succeeds. Imagine a downstream warehouse process receiving that message just before the database transaction fails. Who tells the warehouse that the purchase vanished? A durable local creation record avoids making an external commitment during this transaction. A future relay will still need its own design, including handling repeated delivery.

The last section of the design leaves three questions open. Who investigates a lost confirmation? What will release unpaid inventory? Which system consumes the local events? A team may approve a training exercise with these questions unresolved. An operational owner reading the same file should be able to see why a successful demo alone cannot justify opening the storefront.

## 98.7 Design tasks that can stop a bad change

The [reference checklist](../code/openspec-orderflow/change/tasks.md) contains three tasks. The first asks for the deliberately defective starter and the three failing assertions. The second asks for the repair and nine passing checks. The third challenges the inventory of reported tests and records the identity of the packaged application.

It would be a poor plan to give a new engineer those three sentences in an empty project without any supporting files. The replay comes with a build descriptor, a migration, a complete starter and a set of protected examples. The first task introduces that material as one unit. Its purpose is to establish that the engineer can reproduce the defect. The reference exercise concentrates on a specific decision inside an already prepared transaction.

### Expand the first task for a live project

Imagine you have only the planning files and your own team in the room. You still want a small first change, but now somebody has to build the foundation. A useful way to split the work is to give each task a result a second person could inspect before the next task begins.

| Work in a fresh implementation | Observation before proceeding |
| :--- | :--- |
| Create the Maven project and database fixture | A clean test run applies the migration to an isolated database and verifies the expected tables. |
| Define request and identity boundaries | Invalid quantities, duplicate lines and missing credentials are refused without creating purchase records. |
| Add stock access and the service transaction | A valid basket stores matching quantities, and a late shortage leaves the earlier balance intact. |
| Add purchase lookup | The owner can retrieve a known purchase. A foreign identifier is handled like a missing one. |
| Add the local creation record | A failed event insert rolls back purchase and stock changes together. |
| Exercise contention and review the reports | One of twenty callers acquires the last unit and every required test result is accounted for. |

Some of these tasks can be designed together. The implementation sequence should still respect what each test needs. For instance, a successful purchase test written before the outbox is introduced may describe an intermediate state. Keep the full acceptance example visible. Mark the end-to-end requirement complete only after the creation record has joined the same transaction.

Before assigning the work, ask each engineer to say what would make them stop. The person implementing the service might discover an unreviewed writer that changes stock in another transaction. The engineer responsible for authentication might discover that the identity provider cannot supply a stable buyer subject. Those findings belong in the design review, even when the Java class would take only a few minutes to finish.

### A prompt for the second reviewer

Give a fresh Claude Code session read access to the four planning files or ask a colleague to perform the review. Keep the implementation outside the discussion for the first pass.

> Trace the requirement about the first unavailable SKU to a scenario, a design choice and an implementation task. Give me two different algorithms that could satisfy the supplied single-line examples. Find a basket on which they disagree. Point out any missing setup work if the project contains no starter. Leave the files unchanged.

Compare the response with your own Z and B example. If the reviewer proposes an alternative with two missing products, ask which distinction the test would actually expose. A well-chosen example produces different predictions from the competing implementations. Merely adding another line to the basket gives no such guarantee.

## 98.8 Break the specification before anyone implements it

The most instructive moment in the review comes when we change one number. The mixed basket originally requires a 409 for B. Change that answer to 422 while retaining B, the scenario heading and the requirement text above it. Someone reading only the paragraph still sees the agreed rule. Someone implementing only the scenario now has a different instruction.

Run the [companion experiment](../code/chapter-98/README.md) from the book root. It uses the local OpenSpec CLI and a temporary Git project. The live workspace and the trial remain untouched. Read [check.ps1](../code/chapter-98/check.ps1) first if you want to predict which variation will fail strict validation.

```powershell
pwsh -NoProfile -File "$book/code/chapter-98/check.ps1" -Cli $cli
if ($LASTEXITCODE) { throw 'Review the version and the first unexpected observation' }
```

| Copy examined | Strict validation | Separate observation |
| :--- | :--- | :--- |
| Original | Pass | The selected outcome matches. |
| All examples removed from the protection requirement | Fail | The requirement has no scenario. |
| Mixed basket removed from the refusal requirement | Pass | The expected example is missing. |
| Mixed basket result changed to 422 | Pass | The selected answer has changed. |
| Original restored | Pass | The selected outcome matches again. |

![After structural validation, the reviewer separately checks the scenario inventory and the outcome before accepting the task list.](images/chapter-98/decision.png)

*Figure 98.1 · A review can discover a lost example or a changed answer in a structurally valid proposal.* [Mermaid source](images/chapter-98/decision.mmd)

The experiment first removes all three scenarios belonging to the purchase protection requirement. The pinned validator identifies that requirement and reports the missing example. The runner looks for that particular error. A missing CLI, an unreadable file or a failed command cannot earn a passing result for the negative case.

Next the runner restores the complete text and removes just the mixed basket. Other examples remain under the refusal requirement. Strict validation succeeds. The separate reader inspects the parsed requirements and counts their scenarios. It knows the teaching packet contains ten and that the mixed basket has a specific name. It can therefore report what was lost.

Finally the runner keeps the heading and the count intact while changing the status code. The additional comparison expects one exact outcome line in the parsed scenario. The changed answer fails that comparison. The last run restores the original so you can see the same check accept its intended input again.

### Exercise · Fool the extra check

Suppose the line describing the outcome stays intact, but the scenario now describes an inactive B. What will the independent comparison do? The heading still exists. The number of examples remains ten. The line with the 409 result has not changed. The comparison can report a match even though the precondition now requires a different answer.

This is a good point to stop adding string comparisons. Ask a reviewer to reproduce the precondition in a fixture and observe the response. If the example is important enough to encode repeatedly, consider giving the team a structured decision table with explicit inputs and outcomes. Decide who can approve a change to that table. A checker that simply learns each new answer from the proposed document will follow the mistake wherever it goes.

## 98.9 Return to the support desk

The support engineer can now answer the first question without reading Java. Both screenshots should produce a shortage for B. She also knows that removing B may expose the missing Z on the next attempt. The service reports the first problem it finds under the agreed order. It has never promised that correcting one problem will make the whole basket purchasable.

Leave the trial at Propose with all three tasks open. Keep the proposal and design beside the four requirements and ten examples. In Chapter 99 the first real application build will fail. Your job will be to decide whether it failed in the way these artifacts led you to expect.

[← Chapter 97](chapter-97.md) · [Contents](contents.md) · [Chapter 99 →](chapter-99.md)
