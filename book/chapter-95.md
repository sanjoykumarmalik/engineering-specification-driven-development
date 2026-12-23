# Chapter 95 · Customizing GSD for Enterprise Spring Boot Development

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVIII · Greenfield Spring Boot Development with GSD

[← Chapter 94](chapter-94.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-95/README.md) · [Chapter 96 →](chapter-96.md)

## 95.1 A reviewer joins on Thursday

On Thursday afternoon a new engineer asks Maya for a favor. “Can you show me how you know the first item went back on the shelf?”

Maya shows her the successful build from Chapter 94. The engineer reads the summary, looks at the nine passing tests and asks where she can find the shelf count. Maya opens the test class, finds the right fixture and points to the assertion. A few minutes later they are talking about the difference between a refused order and a failed database write. It is a good review. It also requires Maya to be in the room.

Ravi has seen this happen twice. Once a reviewer accepted a screenshot of a conflict response. Another time a reviewer asked for a database export containing every order the test system had processed that morning. The first request missed the important observation. The second collected far more information than anyone needed.

Ravi wants the next reservation plan to give a new reviewer a useful starting point. When a customer asks for one unit each of A and B and B is unavailable, the reviewer should know that A started at five and must still be five. When twenty requests compete for a single unit, the reviewer should know how many successes and refusals to expect. The plan should tell her where to look.

Open the [repair plan](../code/gsd-orderflow/blueprint/.planning/phases/02-reservation/02-02-PLAN.md) from the preceding exercise. The action already calls attention to three acceptance criteria. Its verification section contains a sensible Maven command. Look at the distance between that command and the two observations Ravi has just described. That is where we will customize GSD.

### Choose one improvement you can demonstrate

At the end of this chapter you will be able to show a colleague four things on one screen. A GSD installation initially has no OrderFlow contribution. Installing a project capability adds instructions to the planner. A second version extends those instructions to cover an outbox failure. Removing the capability returns the planner to its earlier condition with respect to OrderFlow.

You will also show something less comfortable. A project can have precisely the right contribution installed and still contain a plan that omits the requested evidence. We will reproduce that condition on purpose. If an engineering standard matters enough to enforce, a reviewer needs a way to check the work that came back.

Use the completed reservation exercise as a specimen. The installation and plan experiments take place in a separate workspace. Leave the successful replay, including its reports and planning files, available for Chapter 96.

### Order Service workshop · Configure the work, then challenge the defaults

Inspect the supplied [configuration](../code/gsd-order-service/.planning/config.json). It uses interactive decisions, standard granularity and a balanced model profile. Review `planning.commit_docs`, the verifier, plan checking and Nyquist validation with the team. Parallel work is limited to two agents at plan level. Task-level parallelism and automatic advancement are disabled. Confirm the interpretation with the installed settings and the actual plan. A field in JSON cannot guarantee a clean build or a human decision.

Have an engineer explain where the team instructions are loaded. The example points to the root CLAUDE.md. Test discovery in a new session by asking where a new migration belongs and which test database is acceptable. Check the answer against the file. Avoid copying profile names or model aliases from a colleague’s installation without checking access, cost and runtime support.

Now take the [legacy returns exercise](../code/gsd-order-service/docs/legacy-returns.md). This repository runs Java 11 and Spring Boot 2.7. Capture the existing service lookup behavior before adding a returns package. Preserve its ApiError envelope and production Liquibase changelog. Applying the shop’s Java records and Flyway conventions indiscriminately would introduce a migration into a returns feature.

Use `/gsd-onboard` or start with `/gsd-map-codebase`. Ask for a focused concerns pass, then compare the map with actual code. Refresh it after shared interfaces change. Record unknowns about the refund provider. A mock that accepts the same refund twice teaches the wrong lesson.

Finally decide whether the change needs a phase at all. Correcting an example request can be a quick task. Renaming a public field and migrating stored data needs planning and compatibility review. For a typo that a maintainer can fix and check immediately, ordinary Git review is sufficient. Introduce a workflow when it helps someone make or preserve a consequential decision.

## 95.2 Decide where a team rule belongs

The architect suggests putting the two examples in CLAUDE.md. The developer maintaining the platform suggests changing the GSD planner. The warehouse supervisor wants to know why anyone is discussing tooling when the stock test already exists. Each person is trying to preserve something different.

The architect wants a reminder to survive a fresh session. The platform developer wants consistent treatment whenever a team makes a plan. The supervisor wants a trustworthy balance after a refusal. Ask each person to describe an actual failure. You can usually tell from their answers whether you need an instruction, a change to a workflow or a new observation of the service.

| Place to make a change | Suitable OrderFlow example | How to check it |
| :--- | :--- | :--- |
| Project instructions | Use new Flyway migrations for schema changes | Review the instruction and a proposed migration diff |
| Phase decisions | Reject a duplicate SKU before acquiring stock locks | Locate the decision and compare it with the implementation plan |
| GSD configuration | Choose how often the team pauses for discussion | Inspect the configuration and observe a short planning session |
| Planner contribution | Ask for named stock and concurrency observations | Render the contribution and examine a resulting plan |
| Independent plan check | Require the chosen observations in a selected repair plan | Try valid and deliberately damaged copies |
| Application test | Verify the balance that survived the refusal | Run against PostgreSQL and inspect the assertion |

### Keep the project instructions small enough to disagree with

Imagine someone gives you a CLAUDE.md from another Java service. It says to use the Maven wrapper, require a particular package prefix, run container tests for every edit and publish a Kafka message when a purchase is accepted. All four recommendations sound familiar. Look at the actual OrderFlow repository before adopting them.

The reference build uses an installed Maven executable. Its packages begin with com.example.orderflow. The default tests use a temporary PostgreSQL process and there is a separate container profile. The application writes a local creation record. A broker publisher would add a capability and a failure boundary the current team has yet to design.

A useful project instruction is short enough for another engineer to check. Here is a proposed paragraph for a disposable copy of the application. Merge it with your own reviewed instructions if it fits. Keeping it in a proposal until a colleague has checked the file paths saves a surprising amount of time.

> Use the existing Java 21 Maven build. Keep the HTTP layer separate from persistence. Use Flyway for schema evolution and keep Hibernate schema validation enabled. Run the agreed PostgreSQL profile and report which one ran. For an order change, describe the customer result and the durable state after failure. Distinguish an outbox insert from downstream delivery. Ask before changing approved examples.

There is no mention of a count of five in that paragraph. Five belongs to a particular test setup. If the stock fixture changes, the maintainers should be able to update a small, identifiable set of examples. Finding the old number embedded in instructions for every repository in the division is expensive.

### Check the configuration before promising a workflow

In the live project from Chapter 91, inspect the installed command definitions and the local planning settings. Read the files on your machine. Different releases of the tooling can expose different controls. A verified local installation is a better guide to this exercise than a configuration example copied from another team.

```powershell
$book = (Get-Location).Path
$live = Join-Path $HOME 'orderflow-live'
$lab = Join-Path $book 'code/chapter-95'
$core = Join-Path $live '.claude/gsd-core'
Get-Content "$core/VERSION"
Get-ChildItem "$live/.claude/commands" -Filter 'gsd-*settings*'
$config = Join-Path $live '.planning/config.json'
if (Test-Path -LiteralPath $config) {
    $settings = Get-Content -LiteralPath $config -Raw | ConvertFrom-Json
    $settings | Select-Object mode, granularity, model_profile, parallelization
}
```

If you chose the offline replay and have only installed GSD in an otherwise empty project, there may be no planning configuration yet. You can still run the capability rehearsal with a trusted project containing the local installation. Its temporary repository starts independently of your live roadmap.

Suppose two build tasks happen to write to different Java files. Should a team turn on more parallel execution? Check where both tasks run Maven. Two clean builds in the same directory can remove each other's output. Two workers can also compete for the same fixed port or use overlapping database fixtures. Separate working directories and isolated test databases answer different parts of that problem. A setting that lets tasks run together cannot create the isolation those tasks require.

Our two reservation plans have an additional dependency. The second needs the first plan's failing observation. Even with unlimited build capacity, running them independently would spoil the demonstration. Preserve that relationship in the plan. Configuration is a poor place to encode the meaning of an individual business example.

## 95.3 Follow a planner instruction through GSD

Chapter 40 used a refinement step to change a plan after drafting. This time we want the planner to know what to include before writing. GSD Core 1.25.0 has a place for a project to contribute an instruction to that activity. We will use the capability mechanism in the installed distribution and keep the vendor files untouched.

Start with the workflow that consumes the instruction. These commands are read-only. If your workshop uses another trusted copy of the local Claude Code installation, adjust the path before running them.

```powershell
$tool = Join-Path $core 'bin/gsd-tools.cjs'
$workflow = Join-Path $core 'workflows/plan-phase.md'
Select-String -LiteralPath $workflow -Pattern 'render-hooks plan:pre','into == "planner"' |
    Select-Object LineNumber, Line
Get-Content "$live/.claude/commands/gsd-plan-phase.md" -TotalCount 12
```

You should be able to trace two operations. The planning workflow resolves active entries at a point called `plan:pre`. When it constructs the planner's instructions it looks for entries of kind contribution whose destination is planner. In the pinned version the relevant text is held in `fragment.inline`. The distinction between timing and destination will save you a long debugging session if your first change appears to do nothing.

For example, you could write a perfectly clear instruction for an executor. Even if it reaches an executor, a reviewer inspecting the earlier plan will see no reason to expect it there. Or you could place the instruction after planning, when the first draft has already been written. Write down whose decision should change and when that person or agent needs the information. Then find the workflow that actually consumes it.

### Read a complete capability

Open the [first manifest](../code/chapter-95/v1/orderflow-review/capability.json) in VS Code. A capability is a package GSD can register. Here the package is a directory with one JSON document. There is no custom application code to load and no new agent to install. The useful payload is a short piece of text.

```powershell
$first = Join-Path $lab 'v1/orderflow-review/capability.json'
$spec = Get-Content -LiteralPath $first -Raw | ConvertFrom-Json
$spec | Select-Object id, version, role, tier
$spec.engines.gsd
$spec.contributions[0].point
$spec.contributions[0].into
$spec.contributions[0].fragment.inline
```

Read the last output aloud. The planner is asked to select the repair owning ORDER-03 and EVENT-01 where the only file authorized for change is OrderService.java. It must preserve the build command and add two standalone lines inside the verification section. Each line gives the reviewer a method name and expected observations. The last sentence tells the planner to distinguish a proposed experiment from an actual result.

The capability version is 1.0.0. Its host requirement is the particular GSD Core version used in this chapter. We will change the capability version while keeping the host constant. Record both when investigating a problem. Two workstations can display the same GSD version and still provide different instructions to the planner.

Look at the empty arrays as well. There are no added skills, agents, execution steps or gates. The package declares a contribution. A team member asking which command the new gate will block deserves an honest answer. The package alone blocks none. We will run an independent program against the selected plan.

### Who selects the repair?

There is a subtlety in this design. The contribution is available to the planner at the configured point in the project. The sentence about ORDER-03 and EVENT-01 is part of the instruction the planner receives. GSD has not evaluated that sentence as a predicate over the phase. A model could apply it too widely or overlook it entirely.

A strict review therefore needs a second decision. Someone selects the plan to which the team policy applies. The independent reader verifies that this file actually declares the two expected requirements and the permitted write location. If the file has changed ownership, the checker refuses to certify it. It never turns a missing identifier into a convenient exemption for the selected repair.

Consider a different plan that merely reads OrderService.java. It should receive no reservation checklist. During a live evaluation, keep that plan as a comparison and search it for the new lines. The reader checks a selected positive case. It cannot detect an overenthusiastic planner adding the same material to every other file unless you also inspect those files.

![A project contribution is checked for presence before a selected plan is inspected for scope and evidence. A plan that passes still requires application tests.](images/chapter-95/decision.png)

*Figure 95.1 · A missing instruction and a missing observation require different repairs.* [Mermaid source](images/chapter-95/decision.mmd)

## 95.4 Run a controlled installation

Read [rehearse.ps1](../code/chapter-95/rehearse.ps1) before running it. The script creates a fresh temporary Git repository, a separate temporary source directory and a temporary home for the GSD commands. It uses the tool from the trusted local installation you supply. The installation under test belongs to the temporary project. The script removes its workspace when it finishes.

The distinction between the location of the tool and the location of the work is important. You can call the tool by absolute path from a different working directory. The rehearsal deliberately changes into its temporary Git project before invoking the capability commands. That is where the project-scoped operation should take effect. A mistake in the working directory could otherwise change the very project you wanted to use as a reference.

Use a PowerShell session at the extracted book root. This exercise needs Git, Node and PowerShell 7.4 or later, together with the local GSD Core 1.25.0 installation. It needs neither a running service nor a model response.

```powershell
$book = (Get-Location).Path
$live = Join-Path $HOME 'orderflow-live'
$lab = Join-Path $book 'code/chapter-95'
pwsh -NoProfile -File "$lab/rehearse.ps1" -Project $live
if ($LASTEXITCODE -ne 0) { throw 'Investigate the first unexpected result' }
```

Expect sixteen PASS lines. The first records absence before installation. The last records absence after removal. Between them, some lines contain words such as MISSING, WRONG and DUPLICATE. A successful negative example means the experiment introduced a particular defect and observed the expected reason for rejecting it.

### Inspect the sequence before trusting the number

The rehearsal first asks GSD to resolve the planning contributions. It counts only entries with the OrderFlow identifier. Other first-party contributions may be present and useful. A test expecting the entire hook list to be empty would be measuring an unrelated property of the installation.

The next observation comes from the original plan. It already passes GSD's structural inspection. The new local check returns MISSING OF-AC2 because the plan has no explicit observation row. That is the first useful comparison. A colleague who tells you that GSD already verified the plan is telling the truth. You can show precisely which additional property the team wants to preserve.

The script then copies version one into the temporary source and installs it with explicit project scope. It reads the structured result, checks the installed version and asks GSD to render the active planning hooks. It requires one matching entry, the expected kind and destination, and the exact text from the reviewed manifest.

Why compare the text when the identifier already matches? A previous version of a package can carry the same identifier. A developer can also edit the source directory after installation and assume that an installed copy followed the change. Reading the resolved contribution distinguishes what is active from what the developer remembers editing.

### Distinguish a rehearsal from a live conversation

The script makes its own candidate plan by inserting known observation lines into a copy of the reference file. That operation is deliberately simple enough to inspect. It gives the reader a stable input so that a bad diagnostic cannot be explained away as a variation in model output.

Three observations are now available. The installed host rendered an instruction. An authored example shows what a compliant plan could contain. An independent reader recognized it. None of those observations tells you whether Claude Code will produce the same example in a particular session. A platform engineer should preserve this distinction when reporting results to a team adopting the extension.

When a first live attempt fails, begin with the render check. If the contribution is absent, spend your time on project scope, compatibility and installation state. If the text is present and the plan is incomplete, inspect the selected workflow, the rest of the context and the competing instructions the planner received. Reinstalling the package repeatedly is unlikely to help with an ambiguous business rule.

## 95.5 Make the verification section earn its place

Now play the role of a reviewer working without an assistant. Create a copy of the supplied plan and add the two observations. You will be able to run the same independent check used by the rehearsal. The following commands create a new folder in your home directory so that you can keep your annotated copy for a colleague.

```powershell
$original = Join-Path $book 'code/gsd-orderflow/blueprint/.planning/phases/02-reservation/02-02-PLAN.md'
$study = Join-Path $HOME ("plan-review-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $study | Out-Null
$copy = Join-Path $study '02-02-PLAN.md'
Copy-Item -LiteralPath $original -Destination $copy
code $copy
```

Replace only the verification section in the new copy with the following text. Keep each tag on a line of its own. Save the file before running the reader.

```text
<verification>
mvn clean verify
OF-AC2 | ac2RollsBack | HTTP 409 | A 5 to 5 | orders 0
OF-AC3 | ac3LastUnit | 20 requests | created 1 | conflicts 19
</verification>
```

```powershell
pwsh -NoProfile -File "$lab/review.ps1" -Project $live -Plan $copy -Policy 1
if ($LASTEXITCODE -ne 0) { throw 'Review the selected repair plan' }
```

A successful result reports two planned observations. The build line is the command to execute later. The lines starting with OF are data for review. Do not paste those lines into a shell. In a live planning session explain that distinction explicitly, especially if an executor may read the plan in a fresh context.

### Follow the reader through a damaged plan

Inspect [review.ps1](../code/chapter-95/review.ps1). It uses two operations from the installed tool. The first checks the structure of a GSD plan. The second returns the front matter so the script can inspect the declared requirements and file list. That avoids trying to parse general YAML with an improvised expression.

The remaining code reads a deliberately small language. It enters the verification section on the opening tag, leaves on the closing tag and rejects an extra section. It counts the standalone build command. For every observation it checks the identifier, uniqueness, position and complete text against an independent set of expected values. Leading and trailing whitespace are trimmed. Changing a number inside a line matters.

Try changing nineteen conflicts to eighteen in your study copy. A service could produce eighteen conflicts and still have one successful order. The twentieth request might have timed out or failed with an internal error. An engineer counting successes alone would miss that case. Restore the agreed count after observing the rejection.

Move the correct line below the closing tag. A reviewer scanning the verification section will now miss it, although a search over the whole document can still find the words. The reader reports MISPLACED. Copy the same line twice inside the section and it reports a duplicate. That protects the plan against an accidental second insertion during regeneration.

| Alteration to the selected copy | Expected finding | First question for the reviewer |
| :--- | :--- | :--- |
| Replace the build with compilation alone | BUILD_COMMAND | Who will run the agreed tests? |
| Repeat the first observation | DUPLICATE OF-AC2 | Did two sources supply the same instruction? |
| Expect eighteen conflicts | WRONG OF-AC3 | What happened to the twentieth request? |
| Put a row after the closing tag | MISPLACED | Where will the executor look for evidence? |
| Change the order requirement identifier | OWNERSHIP | Does this plan still own the repair? |
| Change the declared Java file | WRITE_SET | Has the authorized scope changed? |

The program is intentionally narrow. It can accept a correct observation placed inside a fenced example within the section. It can also accept an action elsewhere telling the executor to ignore the verification block. It checks declared files without inspecting an actual Git diff. Give a reviewer examples of these limits before anyone relies on the script in a shared pipeline.

### Why keep the expected answers in two places?

The contribution contains the desired numbers. The independent reader also contains them. A developer proposes reading the expected rows directly from the contribution to eliminate duplication. Imagine a maintainer accidentally changing nineteen to eighteen in the manifest. If the reader takes its expected result from the changed instruction, both sides can agree while the customer still has a missing request.

The classroom reader keeps its expectations separate from the contribution. A stronger organizational arrangement would require independent review of changes to the policy and the planner instruction. Both files here are in one repository. Someone allowed to change both can still weaken both. Record which team owns the acceptance examples and how a changed expectation receives approval.

## 95.6 Upgrade the rule when the failure changes

After a demonstration the integration engineer asks a different question. The two planned observations describe a refused basket and a competition for the last unit. What if the order is accepted as far as the application is concerned and the database refuses the creation event?

Go back to the method ac4OutboxFailure. It adds a constraint called inject_failure to the temporary outbox table. A valid basket travels far enough to attempt the event insert. The test identifies the intended error and inspects the database afterwards. A test that accepts any exception could pass when the application never reached the event write. The name of the failing constraint is an important piece of evidence.

Read the [second manifest](../code/chapter-95/v2/orderflow-review/capability.json). It retains the two earlier rows and adds a third. The team treats this as a new policy version because a plan that previously passed now needs another observation. An old report remains a record of what was examined under the earlier rule.

Use the study copy with the correct version one rows. First select policy two against the existing copy. Expect MISSING OF-AC4. Then add the following line immediately above the closing verification tag, save and run the same command again.

```text
OF-AC4 | ac4OutboxFailure | inject_failure | orders 0 | events 0
```

```powershell
pwsh -NoProfile -File "$lab/review.ps1" -Project $live -Plan $copy -Policy 2
if ($LASTEXITCODE -ne 0) { throw 'Version two still needs attention' }
```

The reader now expects three observations. Try policy one against the new copy and it will reject the unexpected third row. This is a deliberate compatibility choice. Old readers cannot silently claim to understand a new evidence obligation. Agree on a migration order before changing a shared planning workflow.

### Inspect a real lifecycle manually

If you want to see the installation state before the rehearsal removes it, use a new disposable Git project. This optional sequence uses your normal GSD environment with explicit project scope. Inspect the two trusted source documents and the current installation policy first. A global capability with the same identifier can interfere with the experiment. Prefer the isolated rehearsal if you have such an installation.

```powershell
$demo = Join-Path $HOME ("orderflow-extension-" + [guid]::NewGuid())
$repo = Join-Path $demo 'project'
$source = Join-Path $demo 'orderflow-review'
New-Item -ItemType Directory -Path $repo -Force | Out-Null
Copy-Item -LiteralPath "$lab/v1/orderflow-review" -Destination $source -Recurse
$tool = Join-Path $live '.claude/gsd-core/bin/gsd-tools.cjs'
function Show-OrderFlowContribution {
    $json = & node $tool loop render-hooks plan:pre --raw
    if ($LASTEXITCODE -ne 0) { throw 'Cannot inspect planning hooks' }
    $rows = @(($json | ConvertFrom-Json).activeHooks |
        Where-Object { $_.capId -ceq 'orderflow-review' })
    Write-Output "Matching entries $($rows.Count)"
    foreach ($item in $rows) { $item.fragment.inline }
}
Push-Location $repo
try {
    git init -q
    if ($LASTEXITCODE -ne 0) { throw 'Cannot create the disposable project' }
    Show-OrderFlowContribution
    node $tool capability install $source --scope project
    if ($LASTEXITCODE -ne 0) { throw 'Check the source and consent policy' }
    Show-OrderFlowContribution
    Copy-Item -LiteralPath "$lab/v2/orderflow-review/capability.json" -Destination $source -Force
    node $tool capability update orderflow-review --scope project
    if ($LASTEXITCODE -ne 0) { throw 'Inspect the update result' }
    Show-OrderFlowContribution
    node $tool capability remove orderflow-review --scope project
    if ($LASTEXITCODE -ne 0) { throw 'Inspect the removal result' }
    Show-OrderFlowContribution
} finally { Pop-Location }
```

The expected counts are zero, one, one and zero. Read the two middle results. The same count conceals a changed instruction. The update operation uses the recorded source location, which is why the exercise keeps one source directory and replaces its manifest. The original package directories in the book stay untouched.

If a command fails, the shell returns to its earlier location. The optional example leaves the disposable directory for inspection. To investigate a partial run, change into the exact project you created and inspect the rendered entry before deciding how to remove it. Avoid issuing a removal command from the book root or an unrelated checkout. In particular, retain explicit project scope.

## 95.7 Evaluate the human part of the extension

An enterprise team will want to know whether this addition saves review time or improves decisions. A count of installed copies cannot answer either question. Try a small comparison with two reviewers. Give one the original plan and the other the updated plan. Give both the same approved story, source revision and test reports. Ask each to identify the observation that would reveal a partial reservation.

Then hand both reviewers a copy of the test in which only the stock assertion has disappeared. Leave its method name intact. Can they identify what the passing result no longer establishes? Record the missed observation and the time each reviewer needed to locate it. Swap the assignments on a different example so one person's familiarity with the code does not dominate the comparison.

### Evaluate a live planner separately

For a live trial, prepare two disposable copies of an authorized GSD planning workspace at the same revision before the reservation phase is planned. Keep the installed host version, model selection, project instructions and phase decisions constant. Install the reviewed capability in only one project using the project-scoped sequence above, stopping after the intended version. Check the resolved hooks in each project before opening fresh Claude Code sessions.

Invoke the installed `/gsd-plan-phase` workflow for the actual reservation phase in each copy. Use the same request and respond consistently to any questions. If the planner divides the work differently, record that difference before judging the observation rows. A plan that includes an additional migration or owns more requirements no longer matches the single-file exercise. Ask whether the planning change itself is justified.

Keep one unrelated plan in the comparison. A foundation plan should have no OrderFlow observation rows. If those rows appear everywhere, the instruction has created work for reviewers who cannot possibly produce that evidence. Rewrite the scope or narrow the deployment. Record every trial, including those in which a plan needed a manual correction. A successful run selected from several attempts gives the next team a misleading expectation.

### Worked review · A green plan with an incomplete proof

Meera brings a plan that passes policy two and a build summary with nine successful tests. The note beside AC3 says the database had no stock left when the workers finished. She concludes that exactly one order was accepted. Give yourself a minute to find a counterexample before reading further.

Begin with one unit and twenty valid requests. Imagine a faulty implementation that decrements stock for the first request and creates the remaining nineteen orders even though their reservations fail. The final stock is zero. That is exactly the result Meera expected. You have already seen a program capable of making this mistake in the earlier starter. A final balance by itself cannot establish how many people received a promise.

Ask Meera to show the response counts and the number of durable purchases. If she can produce one creation and nineteen conflicts, ask how she knows those were the results of twenty distinct completed calls. Follow the futures in the test and look for an exception that could disappear inside a worker. Next inspect the purchase, line and outbox counts. An HTTP handler can return a conflict while a faulty service has already committed work.

Now reverse the exercise. Suppose you have the correct response counts and one purchase record, but the available balance is still one. A second buyer could reserve that same unit later. Each observation rules out a different mistake. The compact line in the plan points to the experiment. It cannot replace a careful reading of what that experiment establishes.

Meera changes her review note to distinguish the observations she has inspected from the ones still outstanding. She asks the developer to supply the missing report from the agreed build. The developer offers to regenerate the plan with a longer explanation instead. Would you accept?

A longer explanation would help if the intended behavior were unclear. Here the team agrees about the expected result. The missing item is a measurement from a particular execution. Keep the plan and ask for the measurement. If the original evidence was lost, run a new controlled build, identify it separately and record which conclusion rests on the new run.

This is a useful exercise for a platform team considering a fourth mandatory row. Before adding it, identify the decision that went wrong. If reviewers could already find the relevant test but did not inspect its result, another instruction may add little. A better investment might be a concise report linking that observation to the actual run, with a clear indication when the evidence is missing.

### Rehearse withdrawal before adoption

A rollback decision has three parts. Remove the planning contribution from the chosen project and confirm its absence in the resolved hooks. Decide which policy version applies to outstanding reviews. Finally inspect plans already generated under the removed instruction. Removing a package does not erase rows from those plans, undo application edits or change the database.

If a project still needs the first version, remove the newer installation in a disposable rehearsal, install the retained first package and verify its two rows again. Test a three-row plan against the earlier reader and decide whether to finish outstanding reviews under their original contract. Do not delete the additional observation just to make the older check pass. An outbox failure remains worth investigating after a tooling change.

Return to the engineer who joined on Thursday. She can now find the stock expectation without waiting for Maya. She can point to the relevant method and explain what a conflict response alone would miss. She can also tell you when the plan is weaker than it appears. That last ability is the reason to keep a small extension understandable to the engineers who depend on it.

In Chapter 96 the team will need to make a decision about the working service. Take the observations you have identified into that conversation. Leave the rehearsal's sixteen successful checks in the tooling record. The buyer still needs evidence from the application.

[← Chapter 94](chapter-94.md) · [Contents](contents.md) · [Chapter 96 →](chapter-96.md)
