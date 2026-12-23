# Chapter 102 · From Constitution to Implementation Tasks with Spec Kit

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XX · Greenfield Spring Boot Development with GitHub Spec Kit

[← Chapter 101](chapter-101.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-102/README.md) · [Chapter 103 →](chapter-103.md)

## Course workshop · Decide what a repeated product means

Open [feature 001](../code/speckit-orders/order-service/specs/001-create-and-list-orders/spec.md) and follow sessions 6–8 of the [workshop](../code/speckit-orders/order-service/docs/WORKSHOP.md). A purchasing clerk quotes two cartons at €10 each and another product at €5.50. The customer expects €25.50. Now change only the second product code to match the first. Should a clerk be allowed to submit one product at two different prices?

For the B2B service, reject the purchase and leave the customer's order count unchanged. Capture that decision as FR-006. The following support exercise preserves separate lines. Carrying its rule into this service would silently change what the buyer approved.

| Decision | Expected observation |
| :--- | :--- |
| Customer register | C-100 and C-200 exist. C-999 receives 422 |
| Currency | EUR throughout. The server computes €25.50 |
| History | Newest first, with descending identifier for equal times. Default 20, maximum 100 |
| Duplicate product | A repeated SKU rejects the whole purchase |
| Order size | Fifty distinct lines succeed. The fifty-first triggers 400 |

Review the [constitution](../code/speckit-orders/order-service/.specify/memory/constitution.md) beside the [work list](../code/speckit-orders/order-service/specs/001-create-and-list-orders/tasks.md). Ask a colleague to find the test that would detect a change from rejection to merging. Then ask which task measures the latency target. One answer is a runnable assertion. The other is an open measurement task. Treating both as finished because a checklist exists would give a release reviewer false confidence.

On an extracted project, verify the selected feature before running a writing skill. A matching branch alone may leave the helper without its local pointer. The workshop preflight shows how to select the directory explicitly and check what the helper actually resolved.

## 102.1 Where did the third line go?

Mira works at a supply desk. At the end of a shift she lays a paper slip alongside a receipt and reads each line aloud. Two pens. One pad. Three pens. Her colleague checks the screen and reads back five pens and one pad.

The arithmetic is impeccable. The receipt is useless to Mira.

The pens on the first line belong in an induction pack. The last three go to the reception desk. The slip has handwritten notes in the margin. The order system never sees those notes. When someone telephones about the third line, Mira needs to locate it without reconstructing what the person at the desk might have combined.

A programmer had a perfectly reasonable motive for grouping the lines. Another screen in the same office shows how many units of each product the storekeeper should pick. Five pens is precisely the right answer on that screen. The two people looking at the same transaction have different jobs. Asking them both whether the order should be “correct” would have settled very little.

In this chapter we will use GitHub Spec Kit to take a request for a small order service through seven decisions. We will settle which rules survive across features, describe the first feature, ask about its ambiguities, design it, review its requirements, divide the work and look for contradictions. Keep the slip in view. At each stage ask what would happen to that third line.

By the end you should be able to take a proposed engineering task, find the promise that justifies it and explain what observation would expose a faulty implementation. You should also be able to send a proposal back for a small correction without asking Claude Code to regenerate every document.

### Pick a way to work

For a live session, open the separate project initialized in Chapter 101. Use the PowerShell terminal in VS Code for shell commands. Enter the slash commands in Claude Code. Each prompt is an instruction for a new run. Your output will vary. Review proposed writes and grant the permissions needed for the step you chose. A session restricted to planning can discuss the wording. Writing the approved files requires an editing session.

For a desk review, open the [first feature snapshot](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/spec.md) in a second window. Leave it unchanged. You can do every reasoning exercise in this chapter with those documents and a pencil. The snapshot includes completed tasks so you can compare the destination with your plan. Your own task list will begin with empty boxes.

Do not initialize the book repository itself. It contains many projects, several generations of examples and more than one plausible place for an assistant to find instructions. In the live workspace, check the starting point before you invite an agent to write.

```powershell
git rev-parse --show-toplevel
git status --short
Get-Content -Raw .specify/init-options.json
Get-ChildItem .claude/skills -Directory -Filter 'speckit-*' |
    Select-Object -ExpandProperty Name
```

Read the first line carefully. If it points to the publication directory, stop. If the status includes someone else's edits, sort out their ownership first. Find the installed skills you intend to invoke. The examples here follow Specify CLI 1.5.1 with the Claude integration and PowerShell scripts. The [versioned source](https://github.com/github/spec-kit/tree/v1.5.1) and the installed skill files let you check what this combination asks the agent to do.

## 102.2 Decide what should survive a change of feature

Imagine a colleague taking over next week. The first feature is complete and a new request arrives to cancel an order. Which of today's decisions should the colleague inherit without asking Mira again?

She should inherit the rule that a change to an order succeeds or fails as a unit. She should inherit the expectation that an empty database can be brought up to date by the project itself. She should inherit the obligation to demonstrate the behavior with a test. She will need a fresh conversation about the circumstances in which cancellation is allowed.

That distinction gives us a practical way to write a constitution. Propose a principle, try it against a second feature and see whether it still imposes a useful obligation. “Orders begin in PLACED” describes our first operation. “Every change to an order must commit as one transaction” can guide someone designing an operation we have yet to specify.

The project already has a `CLAUDE.md` file. It helps Claude Code navigate this particular repository. It can direct an assistant to the correct Maven command or warn it about the local database settings. A constitution gives reviewers a basis for accepting or refusing a design. The documents can refer to each other. Copying every instruction into both makes it easy for an obsolete command to survive a tool change.

### Give the principles a consequence

Try this request in the initialized project.

```text
/speckit-constitution Draft the first constitution for our local Order Service.
Require observable interface examples, one transaction per order change,
reproducible PostgreSQL migrations, acceptance tests before each story's
behavior, and local synthetic data only. Explain why each principle matters,
what evidence a reviewer should inspect and how amendments are approved.
Keep the work inside the constitution. Report unresolved decisions.
```

Open `.specify/memory/constitution.md`. Compare it with the [reference constitution](../code/speckit-orders/feature-001/.specify/memory/constitution.md). In this release the constitution skill limits its own edits to the constitution. Dependent templates and commands can read the rules when they run. If the assistant proposes to install a new testing library as part of ratification, separate that proposal and ask for the design reason later.

Suppose you find the sentence “We value data integrity.” Ask the author to describe a change that would violate it. One developer might mention duplicate identifiers, another a partially saved order, a third a failed migration. All three concerns are sensible. A reviewer needs to know which one the rule intends to prevent and where to look for evidence.

Take the migration rule. A developer adds a field to a local table with a database console, then writes code that reads the new field. Everything works on that laptop. A colleague starting from an empty database encounters a missing column. Requiring a versioned Flyway migration gives the second developer a path to the same schema. Starting the test database empty makes the omission visible. Hibernate validation provides another check on the mapping. It cannot tell us that every business constraint has been encoded correctly.

Now take the test rule. A clean verification run on Friday can establish that the tests passed on Friday. It tells us little about whether anyone saw the proposed behavior fail on Wednesday. If the team cares about test order, ask the developer to record the first observed failure, its cause and the change that corrected it. A missing Java installation is a poor substitute for an assertion showing that an invalid slip was accepted.

> **Remember**  
> Every time you add the word “must,” identify the evidence a reviewer can reasonably collect. If the evidence requires an unavailable environment, decide how the team will handle that limitation before work begins.

### Ratify a real document

Look for places where the draft assumes a production identity provider, an operations team or a remote service. The exercise runs on loopback with synthetic data. Assigning a customer reference to a slip establishes no right to read it. We will return to this limitation when a test called `isolateCustomers` appears to promise more than it checks.

Read the governance section as if someone had asked to skip a failing test to meet a deadline. Who can approve a change? What happens to plans already in progress? The example assigns amendments to product and engineering reviewers together. It distinguishes an incompatible change from a new obligation and a correction of wording. That is a local choice you can defend or replace.

After review, capture the agreement. Check the staged diff even if the working tree was clean before the session.

```powershell
git add -- .specify/memory/constitution.md
git diff --cached --name-only
git diff --cached
```

If the staged change contains just the intended document, record it.

```powershell
git commit -m "Ratify the local Order Service constitution"
```

## 102.3 Give the first feature a precise address

Before opening the next skill, decide where the feature will live. There are two names to think about. A Git branch names a line of development. A directory under `specs` holds the feature documents. The two names may resemble each other. They are separate decisions in the pinned release.

Our exercise uses the directory `specs/001-create-and-list-orders`. In a fresh repository with no branch automation, create a working branch yourself after confirming that it does not already exist. If your team installed a Git extension with a branch creation hook, agree which mechanism owns this step and omit the manual command when the hook will do it.

```powershell
git branch --show-current
git branch --list 001-create-and-list-orders
git switch -c 001-create-and-list-orders
```

A failed switch deserves attention. Do not continue on the previous branch by accident. Check the current branch again. If a feature directory with the proposed name already contains work, inspect that work before deciding whether to resume or start elsewhere. Explicitly naming a directory is useful for a shared exercise. It will not reserve a unique number across several developers' laptops.

### Describe the operator's work

Give Claude enough detail to discover the business problem. Let it show you which decisions it regards as obvious.

```text
/speckit-specify Use SPECIFY_FEATURE_DIRECTORY=specs/001-create-and-list-orders.
A supply desk operator records a slip for a customer and receives an order
identifier, the initial status PLACED and the submitted lines. A colleague
later reconciles the customer's receipts against the original slips.
Each slip has one to fifty lines. Each line has a product code and an integer
quantity from one through 999. Reject an invalid slip in full. Use synthetic
customers. Exclude payment, prices, stock and cancellation. Surface decisions
that could change the colleague's reconciliation result.
```

The most interesting part of the resulting specification may be a sentence you never asked for. “The system validates the customer” is a likely candidate. Does that mean inspecting the characters in the reference? Looking up an account in another system? Asking whether the operator is allowed to serve that customer? Each reading implies different dependencies and a different reason for refusing an order.

In our small service a valid reference has one through thirty-two uppercase ASCII letters or digits. There is no directory. C1 and C10 are distinct. An unused but well-formed reference is acceptable on a new slip. Searching for it before any submission should yield an empty collection. Write those statements together and a reader can distinguish a new customer from a malformed query.

### Check the active feature before investing in a plan

The specify skill writes the chosen directory to `.specify/feature.json`. Inspect the pointer and ask the installed prerequisite script which paths it resolves. This check is useful again after changing branches or returning from another feature.

```powershell
$pointer = Get-Content -Raw .specify/feature.json | ConvertFrom-Json
$pointer.feature_directory
$paths = & ./.specify/scripts/powershell/check-prerequisites.ps1 -Json -PathsOnly |
    ConvertFrom-Json
$paths.FEATURE_DIR
$expected = (Resolve-Path ./specs/001-create-and-list-orders).Path
if ((Resolve-Path -LiteralPath $paths.FEATURE_DIR).Path -ne $expected) {
    throw 'Inspect the active feature before planning'
}
Get-Content -Raw (Join-Path $expected 'spec.md')
```

The paths-only option resolves names without checking that the complete set of prerequisites exists. Reading the file at the end gives you a second, human check. Its opening paragraph should describe the supply desk. Seeing a coherent specification for the wrong feature is a surprisingly expensive way to begin planning.

When a path is unexpected, examine the feature pointer, any explicit feature selection in the session and the workspace root. Restarting the assistant with a more emphatic prompt leaves the same conflicting inputs in place. Restore the intended selection and confirm the result with the script.

## 102.4 Spend the clarification questions on expensive mistakes

The first draft may already have answered every question you intended to ask. Read those answers as proposals. A confident sentence deserves as much scrutiny as a visible request for clarification.

The specify skill in this edition limits explicit clarification markers. The clarification skill has its own budget of up to five questions in a session. Neither limit establishes that only a handful of decisions remain. A useful preparation exercise is to sort uncertainties by the cost of finding the wrong answer after implementation.

```text
/speckit-clarify Focus on the cases where two operators could obtain different
receipts from the same slip. Ask about repeated codes, customer identity,
a lost reply and the ordering of results. Keep the agreed answers in the
requirements and examples that depend on them.
```

Here is how I would conduct the review with Mira. These are worked examples of the decisions we want to reach. Your conversation may take another route.

### First decision · Separate lines with the same code

Write PEN twice on separate pieces of paper. Put PAD between them. Ask Mira to remove the second PEN from the receipt. If she has to subtract three from five, the software has discarded information she needs. If she can point to the third entry, we have a useful example of success.

There are two distinct obligations here. The service must preserve repeated product codes. It must also preserve their positions. A collection containing two PEN entries and one PAD entry could still fail if a well-meaning developer sorted the lines alphabetically. The acceptance example should list all three entries in order with quantities that let you recognize them individually.

The decision also resolves a boundary question. Fifty lines containing identical codes count as fifty lines. A fifty-first copy makes the slip invalid. Counting distinct codes would let an arbitrarily large slip through a limit the operator expects to apply to rows.

### Second decision · The reply that never arrived

Mira submits the slip and the screen goes blank. The server may have committed the order before the reply was lost. A colleague suggests checking whether an identical order exists. Mira points to two identical induction packs on the desk. Both were legitimately ordered that morning.

The team agrees that each successful submission receives a distinct identifier. Matching content cannot tell us whether two requests represent one intention. A missing response leaves an uncertain outcome. The operator should investigate before trying again. Listing receipts can help, although even a perfect content match may be inconclusive.

If the business needs safe automated retries, take that requirement back to design. A client would need some way to preserve the identity of the original intention across attempts. The service would need rules for reuse with different content, simultaneous submissions and how long it remembers the original result. Calling this a minor controller improvement would hide several product decisions.

### Third decision · Two kinds of order

Mira wants the entries inside a receipt to match the slip. When she retrieves several receipts for a customer, she wants a consistent way to compare two runs. For the small exercise we choose ascending order of the canonical lowercase UUID text. This gives us an unambiguous comparison for a fixed set of receipts. It tells the operator nothing about when a purchase occurred.

If the desk actually needs recent purchases first, ask what timestamp represents the purchase and what should break ties. You might also have to explain what happens to a page of results while another operator submits a new order. Our fixture fits on one screen. Returning the complete collection keeps those questions outside this exercise.

### Fourth decision · The customer with a similar reference

Ask a colleague to review an empty C1 result against a database containing only C10. Many people will accept the correct empty list without asking how the query works. Now add two orders for C1. A prefix match returns three receipts. A query that accidentally selects just the first result returns one. Both mistakes become visible in the same fixture.

Record the expected identifiers as well as the count. A result containing the first C1 receipt twice has the right length. So does a collection containing one C1 receipt and one C10 receipt. An exact comparison catches substitution, duplication and loss.

Read the [agreed specification](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/spec.md) again. It includes a clarifications section and four numbered requirements. Cover the clarifications with your hand. Can you still predict the response to each example from the stories and requirements? If an important decision survives only in the conversation log, move it into the promise an implementer will actually follow.

### Preserve the business review

After the operator agrees with the examples, stage just the intended feature documents. Inspect the built-in requirements checklist alongside the specification. Treat changes to local feature selection according to your repository's tracking policy.

```powershell
git add -- specs/001-create-and-list-orders/spec.md specs/001-create-and-list-orders/checklists/requirements.md
git diff --cached
```

Commit after review. Keeping this decision separate lets a colleague explain why the third line matters even when every implementation class changes later.

```powershell
git commit -m "Agree receipt and reconciliation examples for feature 001"
```

## 102.5 Make the design earn the agreement

Bring the project constraints into the conversation now. The [plan](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/plan.md) uses the Java and Spring Boot versions already present in the project. Keeping them fixed lets us concentrate on the decisions that change what Mira receives.

```text
/speckit-plan Use the existing Java 21, Spring Boot 3.5.7 and Maven project.
Choose Spring MVC, Bean Validation, Spring Data JPA and PostgreSQL with Flyway.
Use an ordered collection for lines. Describe how it round-trips repeated codes.
Document POST /orders and GET /orders?customerId=C1 in OpenAPI 3.1.
Return a problem document for invalid input. Use MockMvc with PostgreSQL
and the existing test dependencies. Include a fresh-database verification
guide. Check the constitution before and after design. Stop before coding.
```

The planning skill prepares a plan and works through research and design. Inspect the files it actually produced. The shape of a contract depends on the interface a project exposes. Asking for OpenAPI makes sense for our HTTP service. A file importer would need a different description of its boundary.

### Review across documents

Open the [design decisions](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/research.md), [model](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/data-model.md) and [HTTP contract](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/contracts/orders.yaml) side by side. Pick a requirement and follow it across the windows. You are looking for a place where the next representation loses something the previous one could express.

| Promise | Design evidence | A plausible mistake |
| :--- | :--- | :--- |
| FR-001 preserves the slip | Ordered array and collection with a position per entry | Unique pair of order and product |
| FR-002 rejects a bad slip | Required fields, bounds and input failure response | Silently converting a fractional quantity to an integer |
| FR-003 returns a predictable collection | Explicit identifier ordering and empty array | Relying on the database's incidental row order |
| FR-004 excludes other references | Equality on the complete customer reference | Using a prefix search designed for suggestions |

Try the first row on paper. Assign an order identifier to the slip. Write the identifier and PEN on the first row. Write the same pair on the third. A uniqueness rule on those two columns makes it impossible to store a valid request. You have found a defect before choosing a Java annotation.

Give each entry a position within its order instead. Positions zero and two can carry the same product. The position has meaning only in the context of its parent. If a future feature lets another system refer to one line after someone rearranges the slip, revisit that choice. A position that changes when a row moves would make a poor permanent reference.

Now look at the upper bound of fifty. A constraint on an individual quantity has all the information it needs in one row. A rule about how many rows belong to an order needs a wider view. Our request validation sees the entire collection. A second writer that imports directly into the tables would bypass that check. Record this assumption before a future batch project adopts the schema.

### Look for meaning lost at the HTTP boundary

A request containing a quantity of 1.5 should fail. A deserializer that turns it into one before validation hands the validator a perfectly acceptable integer. The validator can no longer recover the original token. Ask the plan to distinguish malformed input from an otherwise valid integer outside the accepted range.

There is a subtler case. The OpenAPI schema for an integer describes a mathematical value. A client may represent two as 2.0. Our exercise requires a plain integer token, and the configured reader rejects a floating-point token. The contract spells out that additional restriction in the field description. A schema checker alone may consider the mathematical value valid. Send the actual representation when you need evidence about binding.

Check both operations. A successful creation returns 201 and one receipt. A successful search returns 200 and an array, even when there are no receipts. Missing the customer parameter is a different event from asking about an unused customer. The former produces a 400 problem response. An application that returns every order when the parameter is absent would be especially dangerous to carry into a larger system.

### Design a comparison that can disagree with the implementation

The database orders UUIDs by their bytes. Java's natural UUID comparison uses signed components. Consider two otherwise identical identifiers beginning with 7 and 8 respectively. In canonical text the one beginning with 7 sorts first. Interpreting the high component as a signed long puts the one beginning with 8 on the negative side of zero.

An engineer writing the expected result in Java might sort UUID objects and report an intermittent database defect whenever randomly assigned identifiers cross that boundary. Sort their canonical lowercase strings for the expectation in this exercise. The agreed comparison gives you a way to decide which participant in a disagreement needs correcting.

Read the [quickstart](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/quickstart.md) last. It distinguishes the isolated test database from the separate local database used for an optional HTTP walkthrough. At the design stage, trace each command to the result it expects. Save execution for the implementation chapter. A document containing a command is evidence that someone described a procedure. You still need to see it run.

## 102.6 Ask the checklist to review the writing

A colleague sends you a checklist item reading “Test that the endpoint rejects an empty slip.” This is sensible work for the implementation team. You have a different job today. Turn the item into a question you can answer while the controller is still absent. “Do the requirements distinguish a missing collection, an empty collection and a collection with a null entry?”

```text
/speckit-checklist Prepare an API requirements review for a product owner
and a Java reviewer. Concentrate on line sequence, partial rejection, missing
versus unused customer references and integer representation. Ask questions
answerable from the documents. Leave the custom checklist for human review.
```

The pinned skills distinguish the built-in `checklists/requirements.md` maintained during specification and clarification from a custom review such as [our API checklist](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/checklists/api.md). The latter belongs to the reviewer. The checked examples in the snapshot illustrate a completed document review. They cannot certify that an endpoint works.

For each question, ask the reviewer to point to the passage supporting the answer. When two passages disagree, record the contradiction before resolving it. A change from fifty to forty lines needs a product decision if both limits are still being considered. A generated schema that accidentally says forty when everyone agreed on fifty needs a correction to the schema. Knowing the difference saves an unnecessary meeting.

![A slip passes through separate reviews of meaning, representation and evidence.](images/chapter-102/decision.png)

*Figure 102.1 · Send a defect back to the decision that introduced it.* [Mermaid source](images/chapter-102/decision.mmd)

### A short review with a colleague

Give one reader the specification and the other the model. Ask each to draw a valid order that the other reader might reject. A reader with the specification might draw fifty identical lines. The reader with the model might draw a parent with no children because an ordinary foreign key allows it. Exchange drawings and explain where each rule is enforced.

That second drawing reveals why a design review benefits from people who understand different parts of the system. The database can represent a state that a public operation should never create. The transaction and the permitted writers now deserve explicit attention. Simply adding another checked item about foreign keys would miss the point.

## 102.7 Turn the stories into work someone can finish

The installed tasks skill treats test generation as optional unless requested or required by the specification. Make the request explicit. We also want an unambiguous connection between each implementing task and the constrained fields in the model.

```text
/speckit-tasks Use a test-first sequence for both stories. Name the failing
observations for creation, rejection, listing and customer selection.
Cite data-model.md and the exact Entity.field names for constrained fields
in implementing tasks. Include concrete file paths and identify dependencies.
Keep implementation tasks open. Finish with a clean verification and a
review of the named test results.
```

Compare your list with the [thirteen reference tasks](../code/speckit-orders/feature-001/specs/001-create-and-list-orders/tasks.md). A difference in task count is rarely a useful finding by itself. Look instead at where a developer could stop, run something and learn whether the work so far is sound.

The first two tasks establish the baseline and the test database. T003 and T004 introduce the creation and rejection observations. A developer looking at the completed `placeOrder` test will also see a lookup. That assertion enters during T009, after listing becomes the subject of the second story. Requiring the final test in full at the first checkpoint would make creation depend on an endpoint the team has deliberately postponed.

T005 and T006 describe migration and mapping work. The parallel marker means two contributors can draft them after agreeing on table names, field types and position semantics. It carries no promise that either change compiles in isolation. Our mapping refers to request and response records introduced with the web code. Coordinate the integration point. If independent green commits are important to your team, extract those records into an earlier task and adjust the paths before assigning work.

Contrast that pair with T009 and T010. Both touch `OrdersTest.java` and use the same fixture helpers. A programmer could split the file, but there is little reason to pay that coordination cost here. A generous scattering of parallel markers can make a tidy plan while leaving two contributors editing the same setup method.

### Keep one source for a constraint

Suppose T008 repeats every field limit in prose. Someone later changes the maximum quantity in the specification and the model. The old value survives in the task, and an assistant faithfully implements the stale instruction. Citing `data-model.md` and `Line.quantity` directs the developer to the actual definition. The task still has to say what to do with it.

This benefit depends on the model being correct. If the specification says 999 and the model says 99, every task could cite the right field and still lead to the wrong program. A reviewer must compare the definitions before rewarding the references.

## 102.8 Run analysis and challenge its answer

Now the feature contains enough material for a useful consistency review. Check the prerequisites in the live repository.

```powershell
& ./.specify/scripts/powershell/check-prerequisites.ps1 -Json -RequireSpec -RequireTasks -IncludeTasks
if ($LASTEXITCODE -ne 0) { throw 'Review the missing prerequisites' }
git status --short
```

Read the selected directory and available documents. Then ask for analysis in Claude Code.

```text
/speckit-analyze Trace FR-001 through FR-004 and both success criteria to
specific observations. Identify contradictions with the constitution,
uncited constrained fields and omissions in the task sequence. Report
findings with locations and suggested remedies. Leave the files unchanged.
```

The analysis skill is read-only in its own work. Its findings are proposals for judgment. Review the diff separately, including any project hooks you configured. A conflict with the constitution deserves immediate attention. If a proposed shortcut bypasses the service transaction, repair the plan or take the rule through the agreed amendment process.

### Exercise · Give a bad plan every identifier it needs

In a disposable copy, change T011 to select customer references beginning with the supplied text. Leave FR-004 in the task. Ask a colleague to trace the identifier. The link is intact. Now ask the colleague to predict the result for C1 when a C10 order exists. The task instructs the developer to violate the very requirement it cites.

Restore exact selection. Change T010 to assert only that two receipts came back. Show the reviewer a result containing one C1 receipt twice. Ask whether the proposed observation would fail. It would pass. Strengthen the comparison to include the expected identities and their order. The [chapter lab](../code/chapter-102/README.md) provides a second exercise on the storage design.

Record the defect even if the assistant misses it. A valuable review result explains the input that exposes the fault, the expected outcome and the smallest change that corrects the instruction. The number of findings matters much less than whether a colleague can act on them.

### Work through a disputed finding

Suppose the report complains that no task makes repeated submissions safe. The word “safe” is doing too much work here. Ask the reviewer to write two timelines. In the first, Mira intentionally places two identical orders. In the second, the first response disappears and she sends the slip again. From the service's perspective both histories contain the same two valid requests.

A proposed fix that deduplicates identical content would make the first timeline wrong. Ignoring the issue completely would leave the operator exposed in the second. A reasonable disposition for this exercise is to retain the two distinct orders, explicitly warn the operator about uncertain outcomes and record a potential future requirement for identifying a retry. Point to the clarification supporting that choice. Do not quietly add a content comparison to the repository task.

Now consider a second finding. The quickstart asks the reader to compare the quantities after retrieval, but the only proposed test compares product names. Here the service could swap the two PEN quantities and still satisfy every proposed assertion. The requirement is already adequate. The correction belongs in the observation. Add the expected quantities in sequence to the test task and confirm that the quickstart makes the same comparison.

These two findings could arrive with identical severity labels. One requires a product boundary to be defended and the other needs an engineering change. Assign each to the person who can make that decision.

## 102.9 Leave a clear starting point

Return to the original workspace. Inspect the staged documents before committing them. Keep the implementation tasks open. If the analysis led to a changed business decision, have the operator review the revised examples first.

```powershell
git add -- specs/001-create-and-list-orders
git diff --cached --stat
git diff --cached
```

When the staged material is ready, save the plan.

```powershell
git commit -m "Plan order storage and reconciliation checks"
git status --short
```

Mira can now point to a promise about her third line. The database designer can show how it survives storage. The test author can name a result that would reveal its loss. All three can still be wrong about the running application.

Chapter 103 gives them something to inspect. Begin with the smallest executable observation that could prove the plan wrong.

[← Chapter 101](chapter-101.md) · [Contents](contents.md) · [Chapter 103 →](chapter-103.md)
