# Chapter 100 · Customizing OpenSpec for Enterprise Java Development

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIX · Greenfield Spring Boot Development with OpenSpec

[← Chapter 99](chapter-99.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-100/README.md) · [Chapter 101 →](chapter-101.md)

## 100.1 A reviewer spots the wrong green test

Ravi is preparing a demonstration for the next team to adopt OrderFlow. He wants to show how a refusal protects an earlier reservation. He opens the change, finds the scenario called Later shortage and follows the suggested test. The output is encouraging. Twenty buyers competed for the last unit and exactly one succeeded.

Meera looks up from the printout. “Which buyer had a second item in the basket?”

None of them did.

The test is valuable. The name exists, the method ran, and the result is green. It answers a different question from the one Ravi put on the screen. Someone has linked the late shortage scenario to the last unit experiment. An engineer who knows the tests can see the mistake immediately. Imagine a team reviewing its first inventory change at the end of a busy week.

This is a good reason to consider a framework extension. We have a recurring decision, a failure we can describe precisely and an example that distinguishes the proposed improvement from the current workflow. We also know where the new check would become annoying. A change to the spelling of a storefront label should not require a discussion of database rollback.

In this chapter we will add an optional schema to OpenSpec. It introduces a small file between the design discussion and the implementation checklist. The file connects three warehouse risks to proposed scenarios, Java methods and expected observations. A separate PowerShell program checks those connections, first against a reviewed policy and later against the results from a real Spring Boot build.

At the end you will have two changes in one new project. One uses the extension. The other continues to use the original workflow. The difference is as important as the customization itself.

### Decide whether this is worth doing

Before opening the schema, consider three possible responses to Ravi's mistake. The team could improve the names of the test methods. It could add an observation to the pull request template. It could also require a structured mapping every time someone proposes a change to inventory reservation.

The first response is cheap. An engineer reading ac2RollsBack is less likely to mistake it for ac3LastUnit than if both methods had generic names. A project with one experienced maintainer and a handful of changes a year might stop there. The second response makes the question available to reviewers without affecting the rest of the development process. Try it when the team is still learning what to ask.

The third response has an ongoing cost. Somebody must maintain the names, account for new scenarios, investigate false alarms and rehearse upgrades. It becomes attractive when teams repeatedly lose the same distinction and the consequences matter. For the rest of this chapter, assume that three teams are preparing to change stock allocation independently. Each team can run the build. None wants to decipher the other teams' test reports at every handover.

## 100.2 Write the policy before editing the framework

Put the three most important risks on separate cards. Give each card a short name that identifies a decision. Then ask a reviewer to describe what a faulty service might do while appearing to work. Start with an incorrect implementation rather than a list of tools. The answer tells you what evidence the extension needs to request.

| Risk | Plausible mistake | Observation to retain |
| :--- | :--- | :--- |
| AC2 | Return a conflict after debiting A and failing on B | A still has five units after the refusal |
| AC3 | Accept a purchase even though the last unit went to another buyer | One of twenty attempts succeeds and nineteen receive conflicts |
| AC4 | Keep the purchase after the creation record fails | The injected failure leaves no committed purchase |

A quick glance might suggest combining the first and third cards under the word rollback. Try explaining how you would induce each failure. For AC2 you need a buyer, a valid cart and an unavailable second item. For AC4 you need sufficient stock and a controlled database failure that prevents the creation record from being stored. If you simulated only shortages, the code responsible for inserting the event might never be reached.

### Give each decision a stable point of reference

Open the [risk register](../code/chapter-100/policy.tsv). It contains four columns separated by literal tab characters. The following table presents the values in reading order. Use the supplied file when running the exercise. Copying a rendered table from an ebook can lose the separators.

| risk | scenario | method | observation |
| :--- | :--- | :--- | :--- |
| AC2 | Later shortage | ac2RollsBack | A remains five |
| AC3 | Last unit | ac3LastUnit | One accepted nineteen refused |
| AC4 | Creation record refused | ac4OutboxFailure | No committed purchase |

The first column comes from Story 2.2. The second uses the exact scenario headings in the proposed order capability. The third uses ordinary Java method names because all three methods live in the same class. The last column is a short reminder of the observation a human reviewer should find when reading the method. It cannot capture every assertion.

Why use a short observation when the full scenario already exists? Open the application test for AC4. There is a difference between proving that a database call threw an exception and proving that a purchase did not survive. The reminder makes it easier to notice a test that does the first and forgets the second. The scenario and the implementation still carry the detail.

The [proposed mapping](../code/chapter-100/proposed.tsv) begins with the same contents as the register. The two files have different owners in the exercise. A delivery team can propose a mapping. A reviewer is responsible for the agreed policy. In a real organization the separation only works if the person proposing a change cannot quietly replace the policy that judges it. Both copies are editable in the book so that you can experiment. The workshop makes no claim about repository permissions.

### Define what would count as an improvement

Write three predictions before running any code. First, the custom workflow should hold the task artifact back while its new input is missing. Second, a document containing the wrong method should be detected even if it has the expected name and columns. Third, a change that never requested this extension should still be able to use the ordinary workflow.

Add a fourth prediction for a later stage. If the report says the AC4 test was skipped, the fact that the mapping was approved yesterday should provide no comfort today. That is a different experiment and it takes place after the build. Keeping the predictions separate will help you explain what each part of the solution actually does.

## 100.3 Choose an extension point

In the earlier chapters, the ordinary change used a proposal, capability specifications, a design and a set of tasks. OpenSpec's schema describes the relationships between those artifacts. Its project configuration can provide context and instructions for particular artifacts. A template tells an author what a completed file should contain. These mechanisms can work together without assigning all of them the same responsibility.

Imagine adding just one sentence to the general project context. “Always include evidence for stock reservation.” The author of a proposal might repeat that sentence. The author of a design might describe the locking approach. The author of a task could reasonably write “Run tests.” You have encouraged discussion, but a reviewer still has to search for the actual relationship between an example and a test.

We want a file with a known path. We also want the planning workflow to recognize that the file should be prepared after the design and the proposed scenarios are available. This is the reason for choosing an additional artifact in a project schema. The checker can then read one predictable input, and the engineer can inspect the same input in a pull request.

![A proposal leads to design and specification work. A policy review connects the reservation artifact to tasks, the build and the final decision.](images/chapter-100/decision.png)

*Figure 100.1 · The diagram combines OpenSpec dependencies with the separate checks performed by the team.* [Mermaid source](images/chapter-100/decision.mmd)

Read the diagram in two passes. The lines into the reservation artifact describe information the author needs. The decision about matching policy rows belongs to the team's review process. OpenSpec will see a file become available before our independent program has inspected its contents. That small interval is where the most useful failure in this chapter occurs.

### Keep the default simple

Read the [project configuration](../code/chapter-100/config.yaml). The default remains spec-driven, and the skills are project scoped. The context contains the marker ORDERFLOW_LAB, which we can recognize in the effective instructions. A rule addressed only to reservation-checks contains the marker CONTROLLED_ROWS.

The marker words are there for the experiment. They let us distinguish the presence of a general instruction from the routing of a specific rule. An assistant might still produce an incorrect file even when it received the correct instruction. We will check routing independently of any assistant response.

A team preparing a permanent version should review the actual instructional prose. Keep rules short enough that someone reading the effective instructions can predict what the author is being asked to do. If a rule is relevant only to inventory changes, avoid sending it to the author of every proposal in the organization.

## 100.4 Run the extension in a clean project

The standard project from Chapter 99 contains an accepted order capability. Leave it alone. We are about to run a controlled comparison in which the same greenfield proposal is prepared under a different schema. Starting a second change against an already accepted capability would raise a separate question about how to modify an existing requirement.

Begin at the root of the extracted book. Use the project-local OpenSpec executable installed in Chapter 97, the complete Java 21 development kit, Maven and PowerShell 7.4 or later. The native PostgreSQL route needs an ordinary account and permission to start a temporary database. Follow the [workshop guide](../code/chapter-100/README.md) if you use the optional container profile.

```powershell
$book = (Get-Location).Path
$cli = (Resolve-Path "$HOME/orderflow-os-tools/node_modules/.bin/openspec.cmd").Path
$lab = Join-Path $HOME 'orderflow-os-policy'
$extension = Join-Path $book 'code/chapter-100'
$env:OPENSPEC_TELEMETRY = '0'
pwsh -NoProfile -File "$extension/rehearse.ps1" -Cli $cli -Destination $lab
if ($LASTEXITCODE) { throw 'Inspect the first unexpected result in the workshop output' }
```

The [complete runner](../code/chapter-100/rehearse.ps1) leaves the new project available for inspection. It initializes a local Git repository, configures the project for Claude Code, forks the schema, prepares a change, runs negative controls and builds the reviewed application. It finishes by creating another change under the ordinary schema. No deployment or remote Git operation is involved.

Look for the routing check, four planning discrepancies, the Maven test results and a deliberately skipped result in a copied report. The final line confirms that the custom schema remains isolated. If a dependency download or the database startup fails, keep that output. A build problem cannot serve as a successful demonstration that the evidence checker caught the wrong method.

### Find the actual change to the graph

Open the generated schema in the new project. Compare it with the [fragment](../code/chapter-100/controls.yaml) and the [template](../code/chapter-100/reservation-checks.md) shipped with the chapter. The complete additional artifact entry is small enough to read in one sitting.

```yaml
  - id: reservation-checks
    generates: reservation-checks.tsv
    description: Map three reservation risks to approved scenarios and test methods
    template: reservation-checks.md
    instruction: |
      Use literal tab characters. Include the three rows from the approved
      checkout policy. Each scenario must appear in the proposed delta.
      Name the intended observation. Do not claim a test has run.
    requires: [specs, design]
```

The identifier is how the configuration addresses the artifact. The generated path is the actual TSV file in the change directory. The Markdown template is guidance for the author. Its own filename does not determine the output format. Read the last line alongside the design and capability paths. By the time this artifact is ready to prepare, the two sources of information should be available.

Now find the tasks entry. Its prerequisites include specs, design and reservation-checks. Adding an artifact to a schema without connecting it to the next decision would leave the original task path open. That is a subtle mistake because the new artifact could appear in a status display and look like a successful customization.

The runner uses a narrow edit against the pinned upstream schema. It expects one tasks entry and one specific design dependency line at the recorded indentation. If those landmarks change, it stops for review. This is a teaching convenience for one measured upstream layout. A maintained implementation can instead use a reviewed YAML transformation with explicit checks on the resulting graph. In either case, inspect the actual output after an upgrade.

### Ask OpenSpec what the author receives

Read the effective instructions in the workshop directory. A common mistake is to inspect only the file you intended to install. An equally plausible configuration in a parent directory or another schema can make the results confusing. The following command reads the resolved instructions from the project itself.

```powershell
Push-Location $lab
try {
    $raw = & $cli instructions reservation-checks --change add-order-placement --json
    if ($LASTEXITCODE) { throw 'Cannot resolve the reservation instructions' }
    $resolved = $raw | ConvertFrom-Json
    $resolved | Select-Object schemaName, artifactId, outputPath, context, rules
    $resolved.dependencies | Select-Object id, done, path
} finally { Pop-Location }
```

Look for checkout-review, the requested artifact identifier and the TSV output path. Inspect the two prerequisites. Then compare the rules with the instructions for proposal and tasks. The runner repeats this comparison for all five artifacts. A rule received by every author would fail this test just as surely as a missing rule.

The generated project contains the installed Claude Code integration, but the workflow you just ran did not call a model. If you have an approved live session, ask for an explanation of the evidence file before asking for edits. A useful first prompt is short enough to read back to the team.

> Read the active checkout-review change, its resolved reservation instructions and the reviewed policy I provide. Identify the scenario and Java method for each of the three risks. If the proposed behavior is missing, explain the gap. Do not change task status, edit the approved policy or claim any test has executed.

Compare the reply with the instructions you inspected. A correct explanation is useful evidence about this interaction. The next author may use a different session or editor, which is why the file and the executable checks remain part of the process.

## 100.5 Watch a wrong file unlock the next step

The most interesting part of the run happens before Maven starts. Read the lines in the rehearsal that follow the first task readiness check. The script has supplied the proposal, design and proposed specification. It has held back both the new register and the task file. At this point the tasks artifact should be blocked.

The script now swaps two method names in a temporary version of the proposed register and places the result at the expected path. It asks about task readiness again. The answer changes to ready.

Stop here in your review. If you expected the answer to remain blocked, ask where OpenSpec would have learned which method exercises the last unit. The schema knows the file's name and the artifacts that precede it. It has no reason to know that two correct Java names have been assigned to the wrong warehouse risks. The default dependency check has done exactly the part of the job that we gave it.

### Read the other half of the extension

Open [check.ps1](../code/chapter-100/check.ps1). It treats the proposed mapping as a small input language. The register starts with the four agreed column names in order. There are three data rows. Each row has four fields. Embedded tabs and quoted values are outside this deliberately narrow format. These constraints keep a malformed row from shifting the name of a method into an adjacent column.

For each approved risk the reader selects the proposed row with that exact identifier. There must be one. It compares the scenario, method and observation individually, then looks for exactly one corresponding scenario heading in the proposed specification. The check uses case-sensitive comparisons. A change in capitalization can therefore trigger a review even when a person would recognize the same phrase.

This is a useful moment to read the diagnostic for the swapped methods. The reader stops at AC2 and reports the method mismatch. AC3 also has a problem. Fixing just the first row would leave the second row wrong. Run the check again after every repair, or adapt the reader to collect several independent findings before presenting them. In a short workshop the first discrepancy is easy to act on. In a migration involving hundreds of rows, one finding at a time can cost a team an afternoon.

| Alteration | Diagnostic | What would escape a weaker check? |
| :--- | :--- | :--- |
| Exchange the AC2 and AC3 methods | PAIR AC2 method | A set comparison still finds all three method names |
| Relabel AC3 as AC2 | CARDINALITY AC2 | A row counter still finds three entries |
| Change the surviving A balance to four | PAIR AC2 observation | Both the scenario name and the method remain correct |
| Rename the Last unit heading in the delta | HEADING AC3 | A reader inspecting only the register sees no change |

The fourth alteration is particularly useful during maintenance. A developer may improve the wording of a heading and forget that another file refers to it. A strict comparison forces the two changes into the same review. A larger deployment might put stable scenario identifiers in a separate catalog and allow the display text to evolve. Decide which cost you prefer before expanding the convention to more teams.

### Run the reader outside the rehearsal

The script restores the approved mapping and the original delta before the application build. You can inspect the restored documents and rerun the reader yourself. The following commands use the variables from the previous section and work from the book root.

```powershell
$change = Join-Path $lab 'openspec/changes/add-order-placement'
$reader = Join-Path $extension 'check.ps1'
Get-Content -LiteralPath "$change/reservation-checks.tsv"
pwsh -NoProfile -File $reader -Change $change
if ($LASTEXITCODE) { throw 'The proposed mapping needs review' }
```

Expect a message confirming three reviewed mappings. There is no statement here about executed tests. In a live greenfield project those methods might exist only as planned names. That is a legitimate use of this check. A designer can agree on an observation before writing the test that will make it executable.

Try explaining the current output to the product owner. “We have identified the examples we will use to detect an incorrect reservation” is accurate. “We have established that no reservation can be lost” goes well beyond anything the reader has seen.

## 100.6 Put the Java results beside the plan

The second half of the rehearsal uses the same completed service that the previous chapters examined. It copies the Maven descriptor and sources into the new project and runs a clean verification. It then calls the ordinary evidence reader from Chapter 89. That reader requires the full set of nine named tests. The custom reader adds a narrower comparison for the reservation policy.

There is a practical reason to keep both readers. An engineer focused on AC2, AC3 and AC4 might overlook the disappearance of the authorization test. A team verifying all nine names might never notice that the register links AC2 to the wrong one. Each reader is economical because it has one question to answer.

Run the narrower reader with the actual report directory. Read the additional success message before you look at the XML.

```powershell
$reports = Join-Path $lab 'target/surefire-reports'
pwsh -NoProfile -File $reader -Change $change -Reports $reports
if ($LASTEXITCODE) { throw 'The named reservation observations are incomplete' }
```

The script locates the application test suite by filename and checks its declared class. For each risk it looks for exactly one case with the expected class and method. A failure, error or skipped element prevents acceptance. This is intentionally specific to the report shape and ordinary methods in the supplied project. A future conversion to parameterized tests deserves a new comparison contract.

### The result that should never be promoted

The rehearsal has also left a directory called report-control. It contains a copy of the application report with a skipped element added to the AC4 case. The original report remains in the Maven output directory. Hold both names in mind before you run the next command. This time refusal is the outcome we want to observe.

```powershell
$control = Join-Path $lab 'report-control'
$observed = ''
try {
    & $reader -Change $change -Reports $control
} catch {
    $observed = $_.Exception.Message
}
if ($observed -cne 'RESULT AC4') { throw "Unexpected finding [$observed]" }
Write-Output 'PASS the omitted outbox observation is visible'
```

Why alter a copy when the test already passed? Imagine a future build configuration that marks a slow database example as temporarily disabled. The policy still points to the correct case. The XML can still contain its method name. A reader that searches only for that name could describe a check that nobody performed. The synthetic control isolates this failure without touching the approved test.

### Ask the question the checker cannot answer

Open ac4OutboxFailure in the application test. Find the line that introduces the database constraint, then find where the test identifies the expected failure and checks the surviving balances and records. Imagine that someone removed the final stock assertion while leaving the case name untouched. The case might still succeed and both readers might be satisfied.

For that reason, inspect the protected expectations whenever the behavior or tests change. Ask someone outside the implementation session to follow the same failure manually. If the team maintains a deliberately broken variant, show that the relevant observation distinguishes it from the repair. Keep the variant simple enough that its failure has one useful explanation.

There is a second limit. The reader looks for a specific Markdown heading in the delta. A sentence under that heading could be changed from one accepted order to two. The heading would survive. Chapter 98 demonstrated why checking a statement against an independent expected outcome matters. Keep that experiment in the team's review practice. A single script can be very useful without being a complete interpreter of business intent.

## 100.7 Introduce the workflow to one team

The last step of the rehearsal creates ordinary-check without naming a schema. Inspect both active changes. The commands below read their resolved state and list the artifacts the CLI associates with each one.

```powershell
Push-Location $lab
try {
    foreach ($name in 'add-order-placement','ordinary-check') {
        $raw = & $cli status --change $name --json
        if ($LASTEXITCODE) { throw "Cannot read $name" }
        $state = $raw | ConvertFrom-Json
        [pscustomobject]@{
            Change = $name
            Schema = $state.schemaName
            Default = $state.planningHome.defaultSchema
            Artifacts = $state.artifacts.id -join ', '
        }
    }
} finally { Pop-Location }
```

The order change should resolve to checkout-review. The other change should resolve to spec-driven. Only the former lists reservation-checks. Both changes can see the same project default. The custom selection belongs to the individual change. This makes it possible to pilot a new workflow without requiring an unrelated team to prepare material about stock.

The project context still applies to ordinary work. That is why the general text stays brief and the detailed instruction is scoped to the added artifact. If even the general context would be misleading in a repository shared by unrelated services, reconsider where the project boundary belongs. A directory layout can carry more organizational meaning than a paragraph of instructions.

### Give the pilot a fair comparison

Choose a small set of real changes that touch the same kinds of decisions. Ask reviewers to record the time spent locating the controlling example, the number of incorrect mappings found before implementation and the number of unnecessary interruptions. Keep a short account of each finding. An issue discovered while discussing the policy is different from a parser rejecting an extra space.

Suppose a trial covers six changes. On two of them a reviewer catches the wrong scenario. On another two the reader refuses a legitimate method rename until someone updates the policy. On one change the reader provides no additional information, and on the last a team avoids the custom workflow entirely. A single percentage would hide the most interesting observation. Why did the last team avoid it? Perhaps it worked on documentation. Perhaps it had a checkout change that the selection process failed to recognize.

Write an explicit adoption rule. For example, changes that can alter whether a buyer acquires inventory need the additional review, while changes to a product description usually do not. Test the rule with a performance improvement that changes how the repository acquires locks. A policy based only on the name of a controller could miss that change completely.

A project-scoped opt-in workflow is useful for experimentation. If the organization later makes it mandatory for a class of work, establish an independent mechanism to decide which changes require it. A contributor who is free to choose a lighter schema can accidentally omit a needed check. Describe who reviews exceptions and where that decision is recorded.

### Practice an upgrade and a withdrawal

Keep a record of the upstream version, the project fork, the template, the register and the independent reader. Before upgrading, generate a fresh upstream schema in another project. Compare the dependency graph and template names. Reapply the small change intentionally, then repeat the missing artifact, swapped methods, duplicate row, changed observation, renamed heading and skipped result experiments. End with an ordinary change to check that the new default still behaves as expected.

If the pilot causes more trouble than it prevents, stop selecting the custom schema for new work. Inventory the active changes that already depend on it. Finish them with the recorded version or agree on a reviewed migration for each. Removing the schema directory immediately can strand work whose instructions still depend on it. Keep the reviewed evidence with the historical change even after the workflow has been retired.

The supplied project demonstrates the first step of withdrawal without deleting anything. Ordinary-check already uses the standard workflow. The two changes remain active, and the teaching checklist is deliberately unchecked. The extension exercise borrowed the completed service to evaluate a policy. It did not execute the three implementation tasks in their original sequence. Marking those tasks complete would give the next reader a false account of what happened.

### Exercise · A fourth risk arrives

The next team proposes a requirement that allows one buyer to place a basket on behalf of another. The engineer wants to add AC5 to the reservation register and point it at the existing ownership test. Sketch a response before reading further. Which parts of the current review would you keep, and which parts would need a new decision?

Begin with the two people involved. The supplied placement service uses the authenticated subject as the buyer. It contains no independent recipient or delegation record. The existing ownership test distinguishes a buyer reading a known order from another person requesting the same identifier. It cannot establish whether the second person ever had authority to act for the first. Adding its name beside AC5 would recreate Ravi's original mistake.

Ask for an example with an authorized delegate and a second with an expired assignment. Decide whose subject is stored on the order, who can retrieve it after the assignment expires and what evidence the service must keep about the actor. The team may discover that the new risk belongs in a separate authorization review because it applies to several capabilities beyond stock reservation.

If the owners decide to extend this register, identify the current assumption about exactly three rows in the reader. Change the template, the policy, the proposed fixture and the negative controls together in a reviewed revision. Retain a historical example that answers whether a three-row change remains valid under its original policy. A new rule applied silently to every old change can make yesterday's correct evidence appear incomplete.

## 100.8 What to show in a design review

Imagine an interviewer asks you to describe a framework customization. Start with Ravi's mistake. Open the register and point to the two methods that could be exchanged without changing the set of test names. Show how the additional schema dependency changes task readiness. Then show the incorrect file that makes the tasks ready and the independent reader that refuses it. You can demonstrate all of that before asking anyone to trust an assistant's explanation.

Next show the copied report with the skipped case. Explain why the mapping could pass before implementation and why a release reviewer needs the later observation. End by displaying the two active changes and explaining how you would retire the extension. This sequence gives the reviewer a business reason, a working modification, a failure the modification alone cannot catch and a credible way to reverse the decision.

If you have only run the book exercise, describe it as a laboratory project. The next step toward an enterprise claim is a real adoption decision with named owners and measured outcomes. Keep your evidence honest. A small experiment you can reproduce in front of a colleague is worth a great deal more than an impressive list of features you have never had to support.

Ravi returns to the demonstration. This time he opens Later shortage and asks what A should contain after B is refused. Meera answers before he runs the command. Five units. The team finally has a reason to care about the green result on the screen.

### Further reading

Consult the [OpenSpec customization guide](https://github.com/Fission-AI/OpenSpec/blob/main/docs/customization.md) alongside the installed command help. The pinned CLI labels schema commands experimental. Review the upstream schema and the local tests together when moving to another version.

[← Chapter 99](chapter-99.md) · [Contents](contents.md) · [Chapter 101 →](chapter-101.md)
