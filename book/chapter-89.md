# Chapter 89 · CI/CD, Specification Validation and Automated Quality Gates

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVII · Specification-Driven Development with Spring Boot

[← Chapter 88](chapter-88.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-89/README.md) · [Chapter 90 →](chapter-90.md)

## 89.1 The successful build with one missing test

At 9:15 on Monday, Ravi opens a pull request that moves several classes. The change is small. A developer has reorganized the order package so that new colleagues can find the HTTP handlers more easily. The build has passed. The reviewer scrolls past the green summary and stops at a line she remembers from Friday.

Eight tests ran.

She remembers nine. A colleague points out that eight successful tests still give a success rate of one hundred percent. They are both right. The person approving the change would like to know what happened to the ninth test.

There are several innocent explanations. A slow test may have moved to a separate job. Two redundant examples may have been consolidated. A naming change may have placed a class outside the test runner's discovery conventions. Each explanation calls for a different response. None of them can be resolved by inspecting the percentage.

In this chapter you will build and challenge an evidence check for OrderFlow. You will follow an approved example into a Java test, read the XML produced by Maven, remove a result from a copy of that report and watch a script refuse it. You will also see how a perfectly plausible report can pass the same check even when an important assertion has disappeared.

### Choose a decision narrow enough to automate

The team would like CI to answer a specific question before a candidate goes to release review. Did the ordinary OrderFlow build succeed, and did every agreed test report one successful execution under its expected name? You can make that question precise. You can also construct examples where the correct answer is no.

A broader question comes up immediately. Does this mean the team can take real orders? Think of the unpaid order model from Chapter 88. You can run every history in that exercise without installing a scheduler in Spring Boot. A green result tells you how the proposed model behaves. It cannot make the reference application release stock at a deadline. Put that difference in the job names and in the review record.

For this workshop, continuous integration ends with a tested application archive whose identity the reviewer can record. The delivery exercise prepares a candidate and hands it to the next decision maker. An authorized deployment would need an environment, operating controls and a recovery agreement. We will rehearse that handoff in Chapter 90.

## 89.2 Start with a claim someone would miss

Open the [coverage inventory](../code/chapter-89/coverage.csv). The first four entries refer to the order story and the last five name supporting checks. They are short enough for the product owner, developer and reviewer to discuss together. Keep the inventory on screen while you examine [OrderFlowTest.java](../code/orderflow/completed/src/test/java/com/example/orderflow/OrderFlowTest.java) and [ArchitectureTest.java](../code/orderflow/completed/src/test/java/com/example/orderflow/ArchitectureTest.java).

| Claim | Method | What the reviewer should find |
| :--- | :--- | :--- |
| AC1 | ac1Reserves | A purchase linked to the correct quantity and creation event |
| AC2 | ac2RollsBack | A shortage response and an intact earlier balance |
| AC3 | ac3LastUnit | One accepted cart, nineteen conflicts and one committed purchase |
| AC4 | ac4OutboxFailure | A specific injected failure and no partial database effects |
| OWNER | ownership | Known owner lookup and equivalent missing results for another buyer |
| INPUT | validation | Invalid line counts, repeated SKUs and invalid quantities refused |
| AUTH | unauthenticated | Anonymous requests cannot create or retrieve an order |
| CATALOG | unavailableCatalog | Unknown and inactive products refused, with sorted failure precedence |
| LAYER | noPersistenceFromApi | Compiled API classes avoid the listed persistence dependencies |

Read the last row carefully. It refers to a rule over compiled classes. An HTTP scenario might pass even if the controller reached directly into a stock repository. If the team agreed to keep transaction decisions behind an application service, losing this structural check would matter even when the eight behavioral checks still passed.

Now take AC2. A reviewer following the CSV learns where the team expects to find evidence. The file contains no information about the initial A balance, the shortage on B or the expected response body. To establish that the mapping is meaningful, follow it to the Java method and then back to the story. Which observation would disappear if the assertion about remaining A were removed?

An answer such as “the rollback check” is too broad. The test would still observe a conflict and check for unexpected order records. What disappears is the direct comparison of a stock balance that should have survived. That distinction matters when you later review an assistant's proposal to simplify the test.

### Keep three different inventories straight

The chapter assumes nine ordinary test methods in the shared reference project. Chapter 83 gave you an extra two-line exercise. Chapter 86 supplied a characterization that demonstrates how the service behaves when a key is repeated. The next chapter adds three more observations over a socket. These tests are intentionally introduced into disposable copies. They have different purposes and may have different lifetimes.

If you previously copied an exercise directly into your main working tree, make a fresh reference copy now. Keep your own work intact. You are about to run a policy that rejects additional test names until someone has reviewed their place in the inventory. Watching it reject useful additional coverage may feel strange. It is a deliberate teaching choice that exposes the difference between a fixed evidence contract and a growing test suite.

A large repository will usually need a different rule. It might require a named subset of critical checks while allowing ordinary test additions to be discovered freely. A separate job might inventory parameterized test families or expensive environment checks. The discipline worth retaining is to say which evidence must exist and who can change that requirement.

## 89.3 Run the whole path once

Start in the book root with Java 21, Maven 3.9.11 and PowerShell 7.4 or later. Use the completed OrderFlow project. The command below cleans its Maven output, so keep any previous reports you need in a separate location first. The source files and supplied case expectations should remain unchanged.

```powershell
$book = (Get-Location).Path
$gate = Join-Path $book 'code/chapter-89'
$service = Join-Path $book 'code/orderflow/completed'
pwsh -NoProfile -File "$gate/verify.ps1"
if ($LASTEXITCODE -ne 0) { throw 'OrderFlow candidate withheld' }
$reports = Join-Path $service 'target/surefire-reports'
Get-ChildItem $reports -Filter 'TEST-*.xml' | Select-Object Name, Length
```

For the Docker-backed route add `-Containers` to the script invocation. Keep a record of the selected route with the tool versions. A reader who cannot start the temporary PostgreSQL process needs different help from one whose stock assertion returned the wrong number. Preserve the first relevant failure in the build output, particularly if a failed application context causes several later tests to stop.

Open [verify.ps1](../code/chapter-89/verify.ps1). It resolves the application path relative to its own location and saves the caller's working directory. It invokes Maven with the clean and verify phases, checks the native exit code and hands the generated reports to another script. Only after the report challenges succeed does it look up the archive and print its SHA256 value.

![The service build checks the agreed evidence and challenges altered reports. Separate design examples reach the same review with their own status.](images/chapter-89/decision.png)

*Figure 89.1 · The service and the design exercises answer separate questions at release review.* [Mermaid source](images/chapter-89/decision.mmd)

### Why clean is part of the experiment

Imagine that Friday's build left a passing architecture report on disk. On Monday the team accidentally moves the test out of discovery. A script that reads whatever files are present might combine the fresh application report with Friday's architecture result. Those two reports agree with the inventory, even though the current build never examined the new package layout.

A clean build in a fresh workspace removes this simple source of confusion. It does not establish the origin of every file. A build plugin can write arbitrary output. Another job sharing the same writable directory can replace reports between steps. A developer can mistakenly point the script at a different module. Treat the workspace, revision and runner as part of the experiment when interpreting the result.

### Look at the actual XML

The following reader prints each suite and method without printing test logs or JVM properties. Use it after the successful run. Keep the output nearby for the first fault injection.

```powershell
Get-ChildItem -LiteralPath $reports -Filter 'TEST-*.xml' -File | ForEach-Object {
    [xml]$doc = Get-Content -LiteralPath $_.FullName -Raw
    foreach ($case in $doc.SelectNodes('/testsuite/testcase')) {
        [pscustomobject]@{
            Suite = $case.GetAttribute('classname')
            Method = $case.GetAttribute('name')
            Seconds = $case.GetAttribute('time')
        }
    }
} | Sort-Object Suite, Method | Format-Table -AutoSize
```

You should find one architecture method and eight application methods. Their order and execution times may vary. In this project the method name and fully qualified class form the identity. Another test provider might append arguments, display names or invocation indices. Inspect a real report before adapting the convention to another framework.

Read one log line from the outbox failure case. PostgreSQL may report a violation of the injected constraint. A monitor searching the console for the word ERROR might flag this as a failed build. The case deliberately causes the violation, identifies it and checks what remained. The structured result and the purpose of the experiment explain why a frightening line can appear in a successful run.

## 89.4 Read the verifier as a small specification

Set aside the pipeline for a moment. The [evidence reader](../code/chapter-89/evidence.ps1) is a program with its own inputs, assumptions and failure modes. It accepts a directory of local Surefire XML files and an inventory stored beside the script. It produces a success message or terminates with a diagnostic. A missed discrepancy here could make every future build look more convincing than it deserves.

### First, validate the expectation

The script reads each row of the CSV. It requires values for the claim, suite and method, then uses a set to reject repeated claims. It builds a dictionary using the complete test identity as its key. Adding the same identity twice fails as well. Finally, the script requires nine entries. These checks guard against accidents such as dropping a row or copying a neighboring method while editing the file.

There is a cost to the one-to-one mapping. In the real order story, AC2 contributes to a wider inventory conservation rule, and AC4 reinforces that same rule at a later failure point. A traceability model that forced every business requirement to depend on exactly one test would lose valuable information. The chapter inventory names individual evidence obligations. Keep richer relationships in the story or a separate trace table.

Suppose you remove AC3 and replace it with a new label that still points to ac3LastUnit. The dictionary has nine keys and the report still matches. The program has no independent knowledge of the agreed requirement labels. A reviewer must examine changes to the CSV. If you need a fixed approved list, obtain it from an independently controlled source and compare against that list as a separate check.

### Second, inspect each suite

The reader finds files matching the project's TEST naming convention. An empty collection fails immediately. Each file must contain a testsuite root, and the advertised errors, failures and skipped counts must each be recorded as zero. The number of direct testcase elements must be positive and equal the declared test count.

Why insist on both totals and detail? Imagine an exporter that writes the correct summary and truncates the list of cases. Reading only the summary would overlook the lost identities. Conversely, an exporter could leave a skipped element in a child while presenting a clean total. Independently checking the two views gives the reader an opportunity to detect disagreement.

This is a reader for one known report shape. It expects a flat suite with direct children and the attributes produced by the supplied build. Consolidated reports containing nested suites need their own documented interpretation. If a tool upgrade changes the shape, save a small sanitized example and update the reader and its failure cases together. A vague search for the word passed will make the transition harder to investigate.

### Third, compare identities in both directions

For each case the reader rejects a direct failure, error or skipped element. It checks the class against the suite name, combines the class and method, and asks two questions. Was this identity expected? Have we already seen it? The final pass then walks the expected identities to find any that never appeared.

These comparisons catch different mistakes. An unknown case may be a deliberate addition. A repeated case may signal that the same report was collected twice. A missing case may have stopped running entirely. Keeping those diagnoses separate helps the engineer choose a useful next step.

Try an ordinary code review exercise. Ask a colleague to simplify the reader by replacing both collections with one integer incremented for each successful case. You can now explain why the change is wrong using just two names. Remove the last-unit example and count the ordinary success case twice. The total is unchanged. One of the most important concurrency observations in the project is gone.

## 89.5 Challenge the check with six small lies

Ask yourself a question about the verifier. “When it says yes, how do I know it knows how to say no?” We can answer that question here without changing a single application class. The [challenge runner](../code/chapter-89/challenge.ps1) starts with a passing report set and creates temporary copies. For each copy it introduces one discrepancy and expects a particular diagnosis.

Reuse the reports you generated earlier. This command checks their contents without rebuilding the service. If your shell is new, set the paths again from the book root.

```powershell
$gate = (Resolve-Path './code/chapter-89').Path
$reports = (Resolve-Path './code/orderflow/completed/target/surefire-reports').Path
pwsh -NoProfile -File "$gate/challenge.ps1" -Reports $reports
if ($LASTEXITCODE -ne 0) { throw 'The evidence reader missed a control' }
```

Read each DETECTED line. The runner also prints a count of the successful controls. The temporary files are removed even if the check fails, while the original build reports remain available. If you need to examine a mutation in detail, use the separate reproduction later in this section.

| Control | Deliberate change | Expected diagnosis |
| :--- | :--- | :--- |
| empty | Supply an empty directory | NO_REPORTS |
| absent | Remove the architecture suite | MISSING with the architecture identity |
| renamed | Change the concurrency method to replacement | UNMAPPED with the new identity |
| repeated | Give the concurrency result the ordinary purchase name | DUPLICATE with the ordinary identity |
| skipped | Add a skipped child while leaving suite totals unchanged | CASE_STATUS |
| inflated | Set the displayed test count to 99 | COUNT_MISMATCH |

A good control fails for the intended reason. Suppose the repeated case produced a file the XML parser could not read. The gate would still stop, yet the exercise would tell you nothing about duplicate detection. The runner compares the diagnostic with an expected value. An unexpected failure needs investigation even when the build would have been blocked.

### Reproduce the missing architecture test

Start with the incident from Monday morning. In a temporary directory, copy just the passing application report. Ask the verifier to inspect that directory. The following experiment treats the precise missing identity as the expected finding and propagates every other error.

```powershell
$trial = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -ItemType Directory $trial | Out-Null
try {
    Copy-Item "$reports/TEST-com.example.orderflow.OrderFlowTest.xml" $trial
    $diagnosis = ''
    try {
        & "$gate/evidence.ps1" -Reports $trial
    } catch {
        $diagnosis = $_.Exception.Message
    }
    $wanted = 'MISSING com.example.orderflow.ArchitectureTest#noPersistenceFromApi'
    if ($diagnosis -cne $wanted) { throw "Unexpected finding [$diagnosis]" }
    Write-Output 'PASS missing architecture evidence detected'
} finally {
    Remove-Item -LiteralPath $trial -Recurse -Force
}
```

Notice what the diagnosis leaves open. Perhaps the architecture test never ran. Perhaps the report was misplaced in transit. Perhaps a module was renamed and the collector is still pointing to the old path. All three are plausible. The gate is entitled to withhold a candidate until the evidence appears. It has no basis for accusing a developer of removing a safeguard.

The fastest investigation starts near the disputed boundary. Check the test sources at the candidate revision. Inspect the command that launched Maven, including any filters and activated profiles. Compare the reports in the build workspace with the files received by the collector. If they differ, fix collection before touching the Java rule. If the source is present but no report exists, run the named class explicitly and inspect discovery. Keep the original failure record.

### Design a seventh control

The six controls do not exercise every branch. For homework, start with a clean copy of both reports. Change the classname attribute of one testcase while leaving its suite name intact. Write down the expected diagnosis. Would it be UNMAPPED or CLASS_MISMATCH?

The implementation checks the class against the suite before looking up the combined identity. CLASS_MISMATCH should occur first. If an upgrade reverses those comparisons, the gate could still refuse exactly the same input with a different message. Decide whether the diagnostic order matters to your users. If the support runbook dispatches problems to different owners using that message, you have discovered an interface worth protecting.

## 89.6 Find the false assurance that still passes

A build assistant proposes to shorten ac2RollsBack. The method already checks the conflict status, the problem body and the absence of new order records. It suggests removing the line that checks the original A balance. Assume you accept that edit. Keep the class name, method name and every other example unchanged. Which of the six controls would notice?

None. They challenge the way test execution is reported. They know nothing about the meaning of a particular assertion. An application can still produce a clean report under the right name after a test has become weaker. This distinction is important when the same assistant can change both implementation and tests.

### Give the reviewer an independent example

Go back to the original story. Write a separate expectation in the language of the packing desk. A refused basket must leave the earlier available quantity unchanged. Ask the reviewer to find an observation that could reveal a decrement even if the service returned the right status and created no purchase record. If the proposed cleanup removed the only such observation, the reviewer has a concrete reason to reject the edit.

For a high-consequence rule, keep a small independent suite under separate review. Run it against the candidate using an agreed harness. Show that it fails against a known faulty implementation before trusting it to detect regressions. Chapter 85 used a forbidden dependency to challenge a structural rule. The starter project challenges the reservation behavior. Those experiments operate on the code being evaluated. The six controls in this chapter operate on the evidence reader. Preserve both kinds of experiment.

Consider the difference between a test that sends two requests in succession and one that starts twenty callers together. Both might be named ac3LastUnit. Only one deliberately creates contention. A reviewer should look at the barrier, the number of workers and how each result is collected. If a helper swallows a failed future or stops at the first success, a plausible name can conceal an incomplete experiment.

### Separate the authority to change expectations

A team needs to evolve tests. An approval process that makes them impossible to change eventually encourages people to work around it. Make the path visible instead. A change to a customer promise should identify the old example, the reason it no longer applies, the replacement and the person entitled to approve the difference. A test refactoring should preserve the observations and explain how that preservation was checked.

Use the following request when asking Claude Code to review a change to this repository. Supply a reviewed revision comparison and the story. Restrict the session to reading the relevant material.

> Compare the original and proposed tests by observable behavior. For each claim in coverage.csv, identify an assertion that could fail on an incorrect implementation. List any observations removed or weakened, including fixture values and concurrency conditions. Identify changes to Maven discovery, report checks and inventory policy separately. Mark uncertainty when the supplied material is insufficient. Leave files unchanged.

A useful response might point out that the test still checks the quantity after a refusal but now seeds A with zero. That would cause the command to fail on A before reaching B. The assertion could be present and still miss exactly the behavior the story intended to demonstrate. This is why fixtures belong in a serious review of a specification.

## 89.7 Put the local check into a pull request

The [workflow example](../code/chapter-89/orderflow.yml) is stored with the chapter so that extracting the book does not activate automation. Read it first. Its assumed checkout has the code directory at the repository root. If you put the entire book inside a subdirectory of a larger repository, adjust the paths and working directories before trying the example.

The service job records the checked-out revision, Maven and PowerShell details, then invokes the same verification script used locally. The design job runs the stock decision comparison from Chapter 87 and the expiry model from Chapter 88. They have separate time limits. Keeping these results separate allows a reviewer to distinguish a broken application build from a changed design example.

To stage the example in an authorized disposable repository, open PowerShell at that repository's root. Verify that the candidate contains the expected code directory. The following commands create a new workflow file and stop before committing anything.

```powershell
if (-not (Test-Path './code/chapter-89/verify.ps1')) { throw 'Check the repository root' }
$directory = Join-Path (Get-Location).Path '.github/workflows'
New-Item -ItemType Directory -Path $directory -Force | Out-Null
$destination = Join-Path $directory 'orderflow-review.yml'
if (Test-Path $destination) { throw 'Review the existing workflow before making changes' }
Copy-Item './code/chapter-89/orderflow.yml' $destination
Get-Content $destination
git status --short
if ($LASTEXITCODE -ne 0) { throw 'Inspect the Git working tree' }
```

Review action references and choose approved immutable revisions for a controlled environment. The sample identifies major versions for readability. The hosted runner supplies Maven and PowerShell, which may differ from the versions you used locally. Record those versions and pin the toolchain where your reproducibility requirements depend on it. A build that uses a different JDK distribution or database profile deserves an explicit note.

### Treat a workflow change as executable code

An application build can execute plugins and test code supplied by the candidate. A reviewer should ask what credentials, network destinations and writable resources the job can access. The sample requests read access to repository contents and tells checkout to avoid persisting its credentials. It includes no deployment operation. Keep unreviewed changes away from production secrets and privileged deployment environments.

Those settings cannot make an untrusted workspace an independent judge of its own output. A pull request could also change the verification script or the coverage inventory. Require review of those locations by people who understand their purpose. When independent enforcement matters, use an approved copy of the policy and evidence reader from outside the candidate change. Document how the platform selects that copy and who can update it.

### Decide how to handle a flaky result

Imagine the concurrency case fails on the hosted runner and passes when someone presses rerun. The second result is useful evidence about variability. Preserve the first. Record the failing revision, profile, runner resources, elapsed time and the first meaningful exception. Ask whether the workers reached the barrier, whether the database started and whether the response counts were wrong.

A barrier timeout and twenty successful purchases are different defects. The first could reflect a starved environment or a test coordination problem. The second violates the agreed outcome if only one unit was available. Repeatedly rerunning until a pass appears conceals both. If you quarantine an unreliable check, identify the missing claim, an owner, a review date and the independent evidence required in the meantime.

## 89.8 Hand over one identifiable candidate

At the end of a successful service run, find the line beginning with CANDIDATE. Compare the printed value with a fresh digest of the archive in the same workspace. The following command also lists the location and size so another engineer can find the artifact you examined.

```powershell
$jar = Get-Item './code/orderflow/completed/target/orderflow-1.0.0.jar'
$jar | Select-Object FullName, Length
(Get-FileHash -LiteralPath $jar.FullName -Algorithm SHA256).Hash
```

A colleague rebuilding the application later may produce a different archive. Release review should identify the exact artifact under consideration. Record the revision, run identifier, selected profile and archive digest together. A digest printed in an ordinary log does not establish who produced the file or who approved it. Use your release system's controlled storage and provenance mechanisms when you move from this workshop to shared distribution.

The workflow example ends after verification. It does not upload the JAR or the raw XML files. Plan retention before attempting a hosted release. Reports can include system properties, workspace paths and captured output. Decide what must be retained for diagnosis and what should be excluded or redacted. Share the minimum useful evidence with reviewers and keep sensitive diagnostics in an appropriately restricted location.

### Exercise · Admit one new test deliberately

A colleague wants to adopt the extra two-line case from Chapter 83 permanently. Predict what will happen if you copy the class into the reference project and run the existing gate. Maven can succeed. The identity check should report an unmapped method. Adding a CSV row alone will then challenge the hard-coded inventory size.

Prepare a separate change that names the new claim, maps the class and method, updates the inventory size and explains the additional promise. Extend the controls so that dropping the new report fails for the right reason. Verify that all previous controls still have the intended result. Finally, review the extra case itself. Does it connect the correct quantities to the same order and event? Does it cover a basket that exhausts one SKU exactly? Keep the workshop baseline intact for the next chapter.

This exercise shows a practical reason to distinguish policy revisions from ordinary code edits. A team can adopt additional checks without pretending the earlier candidate satisfied requirements introduced later. Keep the inventory version beside the release record. An old successful build should be interpreted against the expectations in force when it ran.

### Exercise · Reconcile two honest reports

The service job has passed on the revision you reviewed. A pull request author sends you a screenshot showing that the expiry model passed as well. You are about to record both observations when you notice that the design job finished before the last change to the pull request. What should go into the release record?

Start by asking for the two revision identifiers. A timestamp alone tells you very little about the code that ran. A developer may have pushed a documentation correction, or the second job may have evaluated a merge result that included an intervening change to the baseline. Compare the exact inputs before combining the observations. If those inputs cannot be established, rerun the required jobs on the candidate revision.

Now suppose both reports refer to the same revision but the expiry example used a different version of the supporting policy. Inspect the command that located the policy. A job might have fetched an external file or used a locally cached copy. Record its identity and determine whether the candidate was supposed to use it. A repository revision identifies the files in the checkout. It cannot describe an unrecorded dependency chosen at execution time.

Finally, imagine that both jobs ran on the intended revision and all recorded inputs agree. A manager asks you to mark automatic expiry as ready. Write a two-sentence reply before continuing. A useful reply would explain that the isolated model produced the expected decisions and that the service archive still contains no mechanism for executing those decisions against unpaid orders. Ask for an integrated example involving a real deadline, a competing payment and a single release of stock.

Keep that reply in the review record. A future reader can see exactly why the team accepted the design evidence while leaving delivery open. The distinction also helps the next engineer locate the missing work. They can start with the database transition and its operational trigger instead of spending another afternoon demonstrating the same model.

### Monday's answer

Ravi returns to the pull request. The architecture class had been moved to a directory Maven did not compile as test source. Restoring the source location brings the ninth result back. The reviewer then introduces the temporary forbidden dependency from Chapter 85 in a disposable copy. The rule catches it again. She has evidence that the check was discovered and that it can still recognize the example it was designed to reject.

She sends the archive identity and the evidence record to the training desk. The operator asks what happens when a customer receives no confirmation and presses the button again. No amount of report checking will answer that question by itself. In the next chapter we will take the candidate through an HTTP rehearsal and decide exactly where the team can let someone use it.

### Further reading

Consult the [Maven Surefire documentation](https://maven.apache.org/surefire/maven-surefire-plugin/) for report generation, the [checkout action](https://github.com/actions/checkout) and the [Java setup action](https://github.com/actions/setup-java) for workflow inputs. Compare their current requirements with your approved runner before activating automation.

[← Chapter 88](chapter-88.md) · [Contents](contents.md) · [Chapter 90 →](chapter-90.md)
