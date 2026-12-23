# Chapter 81 · Setting Up a Spring Boot Project with BMAD

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVII · Specification-Driven Development with Spring Boot

[← Chapter 80](chapter-80.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-81/README.md) · [Chapter 82 →](chapter-82.md)

## 81.1 The first order never reached the warehouse

Maya has spent much of this book working out when one person can safely hand a case to another. She brings a different problem to the team this morning. Two visitors to the storefront bought the last lamp. Both saw an order confirmation. Only one picking instruction reached North. At the desk, an operator has written an apology to each customer and is waiting for someone to tell her which one to send.

Ravi opens a terminal. Meera asks him to wait. What would he call the project? He suggests `inventory-api`. She asks what a client would have to do to buy a lamp and a shade. Reserve the lamp, reserve the shade, create an order and remember to undo the first reservation if the second failed? By the time he has finished answering, he changes the name to OrderFlow.

There is a surprisingly large design decision hidden in that exchange. The storefront needs a single answer about an order. An inventory operation may help to produce that answer. Exposing several independent operations would leave the storefront responsible for recovering from a partially completed purchase. Once three clients have implemented their own versions of recovery, even agreeing on what happened to one lamp becomes expensive.

We will set up a Spring Boot service in which that decision can be examined. BMAD will help us ask the questions and carry the answers from one working session to the next. Claude Code will host the conversations. Maven will give another engineer a way to check the result without needing the conversation. At the end of this chapter, you should be able to point to a working build, an initialized method installation and a short description of the work an assistant may undertake.

### Start with a promise small enough to break

Write this sentence where both the product owner and the developer can see it.

> If the customer cannot have the shade, the lamp must still be available for someone else.

This sentence leaves plenty undecided. It says nothing about substitution, delivery charges, payment or the time a reservation lasts. It gives the team an excellent first failure to look for. We can start with one lamp and no shades, attempt the order, then try to buy the lamp alone. The second request reveals something the response to the first request cannot tell us.

Keep this example handy when choosing dependencies. Every extra service in a demonstration creates another reason why the second request might fail. The fastest route to understanding the incident is a small system whose moving parts we can identify. The larger OrderFlow brief includes downstream events and a payment lifecycle. We will be explicit about which parts are proposals and which parts you can exercise in the supplied application.

### Choose a route through the workshop

The [course guide](../code/orderflow/COURSE-MAP.md) locates each exercise. We will use four familiar phases. Analysis uncovers the disputed purchase. Planning turns the interview into a PRD. Solution design assigns a transaction boundary and divides the roadmap into stories. Implementation proves a single decision with a failing example, a repair and an independent review. Reopen an earlier phase whenever a later experiment contradicts it.

For a small change with a settled contract, write a short specification and agree on one observable failure. For a new capability with several people making decisions, use the full sequence in Chapters 81 through 83. When a team must also prove isolation, deployment recovery or supplier commitments, name the extra security, operations and test owners before approving the design. These are choices about review depth. Check the installed workflow before interpreting a course track as a command or a configuration value.

## 81.2 Choose the workspace that owns the change

Start at the root of the extracted book. This is the folder containing `LABS.md`. Open it in VS Code if you want to read along, then use a separate window for the workshop. The book contains dozens of intentionally broken examples, historical versions of similar rules and complete solutions. A coding assistant allowed to search the whole book could find the answer before you have even described the assignment. The language server might also import several copies of the same module.

Use an ordinary local folder outside the book and outside any existing repository. On a managed workstation, choose an approved development location. Keep the path short and easy to recognize. The examples use a new directory in your home folder. Run the PowerShell blocks in the same terminal unless a step asks you to open a separate session.

```powershell
$ErrorActionPreference = 'Stop'
$book = (Get-Location).Path
$kit = Join-Path $book 'code/chapter-81'
$homeLab = Join-Path $HOME 'orderflow-workshop'
$service = Join-Path $homeLab 'orderflow'
$sample = Join-Path $homeLab 'initializr-sample'
if (!(Test-Path "$kit/README.md")) { throw 'Open the book root first' }
if (Test-Path $homeLab) { throw 'Choose a new workshop path' }
New-Item -ItemType Directory -Path $homeLab | Out-Null
Set-Location $homeLab
git rev-parse --show-toplevel 2>$null
if ($LASTEXITCODE -eq 0) { throw 'Choose a location outside an existing repository' }
```

A nonzero result from the last Git probe is expected in a fresh directory. Confirm that Git itself is installed before interpreting that result. If your shell promotes failed native commands to terminating errors, run the probe separately and read the message. A report that this directory belongs to no Git repository is what you want. A missing executable is a workstation problem.

### Take a small inventory

Appendix A covers general workstation preparation. For this workshop use PowerShell 7.4 or later, Git, JDK 21, a Maven installation compatible with the supplied build, VS Code with Java support, Node.js with npm and npx, uv and Claude Code. Match the [BMAD workshop record](../code/chapter-21/specifications/version-record.md) when reproducing the method exercises. The live installation needs access to trusted package sources. An authenticated assistant session is needed only for the conversational steps.

```powershell
Get-Command git, java, javac, mvn, node, npm, npx, uv, claude |
    Select-Object Name, Source
$PSVersionTable.PSVersion
git --version
java -version
javac -version
mvn --version
node --version
npm --version
uv --version
claude --version
```

Read the Java home reported by Maven. Many developers have more than one JDK installed. A terminal can find a Java 21 compiler while Maven runs under an older runtime. A build that rejects the requested release at compile time deserves this comparison before anyone changes the project configuration. In VS Code, also inspect the project runtime selected by the Java extension. Reload the project after changing it.

Save a short, sanitized inventory with your notes. An exact path can expose a user name or an internal server. The person reproducing your work generally needs the version and the fact that the compiler and Maven agreed. They can investigate their own file paths locally. Keep tokens, authentication output, repository credentials and verbose environment dumps out of the shared record.

## 81.3 Generate a small project once

There are two useful ways into this workshop. The first begins with a blank project at [Spring Initializr](https://start.spring.io/). The second begins with the frozen project in the book. We will do both in separate directories. A generator shows how a new service gets its shape. The frozen project gives everyone the same fault to diagnose in Chapter 83. If your organization restricts access to public generators, read this section and continue with the frozen copy.

In Initializr choose Maven, Java, a stable Spring Boot release compatible with Java 21, JAR packaging and Java 21. Enter the following values. Specify the package name explicitly so that a guessed default does not move your application class.

| Field | Value | Reason |
| :--- | :--- | :--- |
| Group | `com.example` | A fictional organization for the generator exercise |
| Artifact | `orderflow` | The module the build will produce |
| Name | `OrderFlow` | A recognizable application name |
| Package | `com.example.orderflow` | A common parent for the example types |
| Dependencies | Spring Web and Validation | Enough to explore an HTTP boundary without a database |

Choose Generate. Save the download as `initializr.zip` inside the new workshop directory. If a different Boot line is offered from the one in the supplied project, record the difference. You are examining the files produced today. You will use the supplied POM for the reproducible exercise. Avoid mixing starter names and imports across major release lines. The [Initializr reference](https://docs.spring.io/initializr/docs/current/reference/html/) explains how a generator advertises its capabilities.

```powershell
Expand-Archive -LiteralPath "$homeLab/initializr.zip" -DestinationPath $sample
$poms = @(Get-ChildItem -LiteralPath $sample -Recurse -Filter pom.xml)
if ($poms.Count -ne 1) { throw 'Inspect the archive layout before running it' }
Set-Location $poms[0].Directory.FullName
Get-Content ./pom.xml
Get-ChildItem ./src -File -Recurse | Select-Object FullName
Get-Content ./.mvn/wrapper/maven-wrapper.properties
```

Read the downloaded wrapper and build files before executing them. Check that the wrapper points to an approved distribution source. The wrapper can download Maven, and Maven can fetch build plugins and dependencies. These are executable inputs. Use your organization's approved mirror and validation practices where applicable. With those checks complete, run the wrapper from the generated project root.

```powershell
& ./mvnw.cmd clean verify
if ($LASTEXITCODE -ne 0) { throw 'Inspect the generated build' }
Get-ChildItem ./target/surefire-reports -Filter '*.txt' | Get-Content
Set-Location $homeLab
```

The Windows wrapper command belongs to the generated sample. Later commands use `mvn` so they also work with the supplied project without copying a wrapper across builds. Select one build launcher per working tree and record which version actually ran. If the first invocation appears to pause, look for a download or a repository authentication request before diagnosing a hung application.

### What the first green result tells you

Open the application class. Find its package declaration and the method that starts Spring Boot. Locate the generated test. In a typical minimal project the test asks Spring to load an application context. The method body may look empty because creating the context is the experiment. A missing bean, a configuration error or incompatible dependencies can prevent that experiment from completing.

Now ask which test would fail if two customers bought the last lamp. You should find none. The successful build tells you that the selected skeleton can be compiled and its current tests completed. It tells you very little about orders. Record that observation before opening the next project. An assistant asked to produce a working build can achieve that goal without implementing a single business rule.

Try predicting what will happen if you add database support. Spring may now need connection details to create components during startup. A test loading the full application may fail before it reaches any order logic. Supplying a different database simply to satisfy startup can conceal differences in constraints and locking. The right question is which database behavior the test needs to observe. We will return to that distinction when we choose our evidence.

## 81.4 Establish a reference you can reproduce

Switch to the book's shared [OrderFlow project](../code/orderflow/README.md). The completed and starter trees belong to different experiments. Use the completed tree first to prove the workstation can run the exercise. Keep it outside the assistant's working directory. Use the starter for all subsequent method work. The first time through, resist the temptation to compare the two source trees. In a real incident, the next correct version rarely arrives in the same envelope as the bug report.

The baseline uses Spring Boot 3.5.7, JDK 21 and Maven 3.9.11. These pins identify a teaching environment. For a deployment, check the supported release line and dependency advisories through your usual engineering process. Reproduce the example before attempting an upgrade. Changing a framework version and a business rule together makes a regression much harder to explain.

```powershell
$reference = Join-Path $homeLab 'known-good'
Copy-Item -LiteralPath "$book/code/orderflow/completed" -Destination $reference -Recurse
Copy-Item -LiteralPath "$book/code/orderflow/starter" -Destination $service -Recurse
Set-Location $reference
Get-Content ./pom.xml
mvn clean verify
if ($LASTEXITCODE -ne 0) { throw 'Resolve the reference failure first' }
Get-ChildItem ./target/surefire-reports -Filter '*.txt' | Get-Content
Set-Location $service
git init
if ($LASTEXITCODE -ne 0) { throw 'Could not initialize workshop' }
git status --short
```

Inspect the source and POM before running code from an unfamiliar archive. The default exercise uses a local PostgreSQL 16 process through the embedded database test support. This is a real database executable with temporary storage. Run as an ordinary user. Verify that the machine supports the native binary, allows the test process to start and has a writable temporary area. A machine that prohibits executing downloaded binaries can fail here even when every class compiled correctly.

For a workstation configured to use a compatible Docker environment, run the following alternative in the reference directory. It selects the supplied Testcontainers configuration. Allow for image downloads on the first run. Choose one route that works and use the same route when diagnosing the starter. If you change routes, run the reference again and record the second environment separately.

```powershell
Push-Location $reference
try {
    mvn -Pcontainers clean verify
    if ($LASTEXITCODE -ne 0) { throw 'Container reference failed' }
} finally {
    Pop-Location
}
```

### Find the test that should fail

Before building the starter, establish its provenance. The two named paths in the next block belong to the supplied project. Check the staged inventory. Include the project ignore file if one is supplied, and exclude any local secrets or generated directories. Commit only the reviewed inputs. You will need a Git identity configured for your own account. Use a local exercise identity if that is how your organization handles training repositories.

```powershell
Set-Location $service
git add -- pom.xml src
if (Test-Path .gitignore) { git add -- .gitignore }
git diff --cached --stat
git diff --cached --name-only
```

```powershell
git commit -m "Record OrderFlow starter before method setup"
if ($LASTEXITCODE -ne 0) { throw 'Resolve the baseline commit first' }
$baseline = git rev-parse HEAD
mvn clean verify
$starterExit = $LASTEXITCODE
Get-ChildItem ./target/surefire-reports -Filter '*.txt' | Get-Content
if ($starterExit -eq 0) { throw 'Expected a failing starter. Check the copy.' }
```

Find a failed assertion where insufficient stock should have produced a conflict. An unavailable line can slip through the starter, and the application may accept the order. A build failure caused by Maven being unable to download a dependency is an entirely different observation. The named assertion matters more than the compiler's final return code. Save the test name and expected and actual values outside the source tree.

Run the focused architecture check separately. It should pass on the defective program. That result is worth keeping beside the failed order test because the two checks answer different questions.

```powershell
mvn "-Dtest=ArchitectureTest" test
if ($LASTEXITCODE -ne 0) { throw 'Investigate the structural baseline' }
git diff --exit-code $baseline -- pom.xml src
if ($LASTEXITCODE -ne 0) { throw 'Inspect changed starter inputs' }
```

### Read the dependency list as a set of obligations

Find the web and validation dependencies. A request must be decoded and checked before the application can act on it. Look for Spring Data JPA and the PostgreSQL driver. They connect the order operation to durable inventory. Open the Flyway migration and locate the stock, order, line and outbox tables. Flyway establishes the schema. The first migration deliberately supplies no saleable stock. Tests must arrange the facts they depend on.

Look for the resource server dependency. An authenticated subject will own an order. A client cannot appoint itself the owner merely by adding a field to the request. The tests can supply an identity through Spring's test support. A deployed service must validate a real credential. That difference explains why a passing test suite does not give you a working storefront login.

Finally look for a message broker. The lab records an event in an outbox. A row awaiting delivery and a message received by another application are different observations. We have no reason to install a broker to demonstrate a local transaction. A future relay story will need evidence about publication, retries and consumption that this build cannot supply.

![A reference failure leads to environment diagnosis. A green reference and a failing stock assertion permit method setup.](images/chapter-81/decision.png)

*Figure 81.1 · Establish the expected failure before giving an assistant the project.* [Mermaid source](images/chapter-81/decision.mmd)

### Open the project as a teammate would

Imagine a colleague arriving with only the purchase complaint. If you point them at the whole book, they can find several applications called OrderFlow, several sets of tests and more than one proposed future for the service. Give them one root instead. Open the [assembled BMAD workshop](../code/orderflow/bmad-workshop/README.md) in VS Code. The folder containing `pom.xml` is the root. The initial Java sources match the starter. The surrounding files show what you will assemble by the end of Chapter 82.

Choose one route. For a guided build, continue with the disposable starter you created above and copy the reviewed artifacts in stages. For a shorter rehearsal, copy the assembled workshop outside the book and follow its README. Skip the later copy steps on that route. The patch and the reference review disclose the answer. Keep them outside a live assistant session when you want an independent investigation.

| Path from the Maven root | What you should find | Who relies on it |
| :--- | :--- | :--- |
| `pom.xml` and `src/main/java/com/example/orderflow/` | Build, application entry point, api, application, config, model and persistence | Engineer and compiler |
| `src/main/resources/db/migration/` | V1 schema for stock, purchases, lines and local events | Flyway and database reviewer |
| `src/test/java/com/example/orderflow/` | OrderFlowTest, ArchitectureTest and TestDatabase | Developer and independent reviewer |
| `_bmad/` and `.claude/skills/` | Method tooling and Claude Code skills after local installation | Live workshop only |
| `_bmad-output/project-context.md` | Reviewed coding and test rules | Every new session |
| `_bmad-output/planning-artifacts/` | Brief, PRD, architecture, ADR, epics and readiness decision | PM, architect and product owner |
| `_bmad-output/epic-placement/tickets/` | Local ticket entries and a refined story | The pinned ticket tool |
| `_bmad-output/implementation-artifacts/` | Sprint snapshot, acceptance examples and reference review | Developer and reviewer |
| `CLAUDE.md` and `docs/` | Optional context imports and the independent answer patch | Local workshop |

The two artifact folders preserve the teaching layout of the crash course. We supply them as reviewed examples. Installing BMAD does not establish that any of these business decisions have been made. In this release the product owner can work with a separate ticket tree. Chapter 82 shows exactly which files that tool reads.

The larger design groups behavior by order, inventory, outbox and shared concerns. The smaller runnable application groups classes by responsibility. Find the inventory decision in `persistence/Stock.java`, the order decision in `application/OrderService.java` and the local event write in `persistence/OrderStore.java`. Draw a line around the work that must commit together. Moving those classes into feature packages would leave that line in the same place. Splitting them into independently committed services would require a different design.

### A map you can draw without an assistant

Open the generated project and the canonical starter side by side in a plain file viewer. Follow one name across both trees. The generated application class gives Spring a starting point. In the canonical project that class is `OrderFlowApplication`. Trace the folders underneath its package. Walk through the following exercise before asking a model to describe the structure. It gives you a way to catch an appealing but inaccurate explanation.

Begin with `OrderController`. Write down its package and the class it relies on to place an order. Follow that dependency to `OrderService`. Find the method that has enough information to decide whether all requested lines belong to one purchase. Move to `StockRepository` and locate the operation that reads a stock row under a lock. Finally open `V1__schema.sql` and find the column the operation is meant to protect.

Now cover the screen and answer three questions. Where would you look for the accepted shape of an order? Where would you expect work on several lines to succeed or fail together? Where could a developer outside the application discover what the database actually stores? If all three answers name the controller, go back to the code and look at the different jobs the files perform.

Draw the reverse journey. A stock operation discovers that the shade is unavailable. How can that fact reach the person who sent the request? Find `OrderAdvice`. Read the error mapping without changing the starter. An error translation can be perfectly correct while the path that should invoke it silently continues. Write down what would have to happen for a particular mapping to run. We have turned a file inventory into a hypothesis we can test.

A package diagram alone would struggle to tell you that story. The missing decision can sit between two classes that already have the right names, locations and dependencies. This is why the exercise asks you to keep the passing structural result alongside the failing behavioral result. Later you can challenge an assistant that proposes a large reorganization as the first remedy for a skipped decision.

### Keep an environment failure out of the defect report

Consider three reports that arrive from the same onboarding session. Priya sees a compilation failure. Daniel sees the Spring banner followed by an exception. Maya sees a test summary with a failed comparison. All three say the starter is broken. Only one of them may have reproduced the purchasing problem.

Ask Priya for the first compiler diagnostic and the release identified by Maven. Compare it with the project setting. If Maven is using an unintended runtime, fix the workstation selection before inspecting order logic. A compiler that cannot understand the requested release never gets far enough to tell you whether a reservation can fail properly.

Ask Daniel for the earliest useful cause in the exception chain. The last message might concern an application context that could not start. The actionable error might mention a prohibited executable, a missing image, a database process that could not bind or a migration that failed. Repeat the same launch against the unmodified reference with the same profile. Two identical failures there shift attention toward a shared dependency or environment assumption.

Ask Maya to read out the request and the assertion. If the test expected a conflict but received a created response, she has an observation that is specific to the incident. Confirm that the same test succeeds in the reference. Preserve both pieces of evidence. If she saw a different assertion, keep that separate. Two failures that happen to mention an order can have unrelated causes.

There is one more possibility. Daniel runs the build again and it passes. Should he discard the first report? Record the changed conditions before drawing a conclusion. A second run may use a populated cache, an already downloaded image or a different schedule between concurrent transactions. Each explanation suggests a different follow-up. Repeating the command until it turns green can erase the best clue to a fragile setup.

| Observation | First comparison | Decision to postpone |
| :--- | :--- | :--- |
| Compiler rejects the requested release | JDK reported by Maven and the POM | Editing the Java source |
| Reference cannot start its database | Same profile on a known working machine | Replacing the database dialect |
| Starter unexpectedly passes | Source location, test discovery and invocation | Announcing a repair |
| Order assertion fails only in starter | Request, expected status and actual status | Changing the approved expectation |

Use this table as a first conversation, then follow the evidence. In particular, record the distinction between a test that ran and failed and a test that the build never discovered. A report containing zero tests may be an accurate description of a module that contains none. It cannot settle a question about an order test you expected to run in that module. Look for the named method in the report before accepting a count copied from a console.


## 81.5 Install BMAD beside the application

Maven has already built the service. That fact makes the next step easier to understand. BMAD runs in the developer's working environment. No dependency on BMAD belongs in the Spring Boot application. A release engineer should be able to build the service from the reviewed source, build configuration and test fixtures without signing into an assistant.

This chapter follows the BMAD 7.2.1 workshop in Chapter 21. A colleague following an older tutorial may look for a Scrum Master command, a pair of predefined output directories or a project context file with a particular name. Those are useful clues about the tutorial's generation. Check the installed skills and configuration before following command sequences from a different release. Use the [installation guide](https://docs.bmad-method.org/start/install-bmad/) to investigate differences.

Run the installer in the starter root after reviewing the requested packages and your organization's download policy. The command requests the Method module, Claude Code integration and project-local copies. It accepts installer defaults. Use a disposable project because the installer writes files. If you need to inspect interactive choices, read the installer help and perform that investigation in a second empty location.

```powershell
Set-Location $service
Get-Location
git rev-parse --show-toplevel
if (!(Test-Path ./pom.xml)) { throw 'Expected the OrderFlow module root' }
npx bmad-method@7.2.1 install -m method -t claude-code --copy --no-telemetry -y
if ($LASTEXITCODE -ne 0) { throw 'Inspect BMAD installation output' }
git status --short
git diff --exit-code $baseline -- pom.xml src
if ($LASTEXITCODE -ne 0) { throw 'Unexpected application change' }
claude
```

In Claude Code, enter `/bmad setup`. Select the single repository topology, name the project OrderFlow and leave the design system path empty. Use the project output location appropriate for the exercise. Record the selected location. Review any requested writes or executions. When setup completes, exit Claude Code and return to this same PowerShell session.

```powershell
& "$book/code/chapter-21/scripts/inspect.ps1" -Project $service
if ($LASTEXITCODE -ne 0) { throw 'Compare the installation with Chapter 21' }
Get-Content ./_bmad/config.toml
Get-ChildItem ./.claude/skills -Directory | Select-Object Name
Get-Content ./.claude/skills/bmad-project-context/SKILL.md -TotalCount 25
```

A dozen paths should be present in the layout used for the book. Inspect the effective configuration for the project name, output directory and repository topology. A configuration copied from the earlier North exercise may be perfectly valid TOML and still direct work to the wrong project. Check the values before creating a product brief. Save a sanitized inventory of installed modules with the installer version. A pinned command can retrieve additional inputs that change independently.

### Is the team reading the same instructions?

Use one installed diagnostic from the checked release. Read the local entry point and scripts first. Only run the following command if your installation has the corresponding helper and arguments. It renders instructions for inspection in the workshop. A later release may organize these files differently.

```powershell
$skill = Join-Path $service '.claude/skills/bmad-build'
Get-Content "$skill/SKILL.md"
uv run --no-cache "$service/_bmad/scripts/render_skill.py" --project-root $service --skill $skill --require-version 2
if ($LASTEXITCODE -ne 0) { throw 'Inspect the installed helper and version' }
```

Meera can now ask Ravi a precise question. Does his rendered build guidance mention an instruction that she cannot find? If so, compare the working directory, project configuration, team overrides and permitted personal settings before touching application code. Chapter 28 explains the layers. For this first run, record the difference and return to a clean exercise configuration. We will deliberately introduce an override in Chapter 84.

If installation is unavailable, use the [workshop packet](../code/chapter-81/README.md) to perform the context review manually. You can still read the requirements, repair the Java code and inspect the tests. Record the BMAD installation and assistant steps as unobserved. An authored packet makes an exercise possible on a restricted workstation. It cannot tell you which instructions a particular host session actually consumed.

## 81.6 Give the assistant a short, checkable memory

A new assistant session opens with no recollection of Maya's call. What should it learn in the first minute? Ask two developers to write a page each. One will usually produce a company coding standard. The other will summarize the entire product roadmap. Both can be useful elsewhere. The instruction we need today is much smaller. It should prevent a specific mistake the next developer is likely to make.

Look at [the proposed context](../code/orderflow/bmad-workshop/_bmad-output/project-context.md). It identifies the build, the protected examples, the allowed scope of the order change and the observations that distinguish a working repair from a misleading success. Copy it into a team-owned folder. Throughout these chapters, `_bmad-output` holds the reviewed teaching artifacts. It is a convention chosen by the team. BMAD can produce its own working files in the configured output directory.

```powershell
Set-Location $service
$docs = Join-Path $service '_bmad-output'
New-Item -ItemType Directory -Path $docs -Force | Out-Null
if (Test-Path "$docs/project-context.md") { throw 'Review the existing context first' }
Copy-Item "$book/code/orderflow/bmad-workshop/_bmad-output/project-context.md" "$docs/project-context.md"
Get-Content "$docs/project-context.md"
claude
```

In a fresh session invoke `/bmad-project-context setup` if supported by your checked installation. This skill in the workshop targets an instruction block in `AGENTS.md`. Inspect any existing instructions and preserve unrelated team guidance. Give the assistant the following request. You can also use the request as a review exercise with a human partner.

> Read _bmad-output/project-context.md, pom.xml and the order tests. For each proposed instruction, show one file that supports it or mark it as a team decision. Identify the deliberate conflict between the required behavior and the current implementation. Propose a concise instruction block. Ask before writing anything. Leave application sources, tests, migrations and the build unchanged.

Pay attention to how the assistant handles the known defect. A tool that infers conventions from the current code might conclude that accepting an unavailable order is legitimate. A useful answer reports that the test and implementation disagree, points to the product question and preserves the expected conflict. If the assistant proposes changing an assertion to match the existing behavior, stop and examine which material you provided as authoritative.

### Check that a fresh session can find the rule

Do not infer that a file is in the active conversation because it is present on disk. A host, a workflow and a project can each have their own conventions. For the exercise, pass the path to the reviewed context explicitly. If you also maintain a project `CLAUDE.md`, add a brief pointer through your normal review process. Avoid keeping three independently editable copies of the same business rule.

The [assembled CLAUDE.md](../code/orderflow/bmad-workshop/CLAUDE.md) imports the reviewed context and architecture. On the staged route wait until Chapter 82 supplies the architecture before using both imports. If your organization maintains an AGENTS.md block, review which rule owns each decision. Leave the full transaction explanation in the architecture and the everyday coding rule in the context.

End the session. From the service root, start another and request a read-only answer.

> Inspect _bmad-output/project-context.md and the test that covers unavailable stock. A teammate offers to fix the build by accepting a successful response whenever the first line can be supplied. Which customer outcome would change? Give the relevant file paths and a testable example. Do not edit files or run commands that change the project.

A good answer describes the customer who receives an order confirmation for an incomplete basket. It should predict a stock conflict and explain how to check the lamp balance afterwards. Compare the quoted paths with the actual files. An answer using the right vocabulary but citing a missing test is a useful failure. It tells you the next session could sound confident while working from an invented account of the repository.

## 81.7 Separate the build from a running service

Ravi wants to see the service start. That is a reasonable next step, provided he knows what is missing. Open the application configuration and locate the references to `ORDERFLOW_URL`, `ORDERFLOW_USER`, `ORDERFLOW_PASSWORD` and `ORDERFLOW_ISSUER`. A running instance needs access to a suitable disposable PostgreSQL database and a trusted test issuer. The command below checks for the presence of environment settings without printing their values. Use it only in a dedicated local environment where you have already reviewed the destinations and permissions.

```powershell
Set-Location $service
foreach ($key in 'ORDERFLOW_URL','ORDERFLOW_USER','ORDERFLOW_PASSWORD','ORDERFLOW_ISSUER') {
    if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($key))) {
        throw "Missing setting $key"
    }
}
mvn spring-boot:run
```

Stop the foreground process with Ctrl+C when you finish. This optional exercise can change the database through Flyway. Never aim it at an existing customer database. Avoid placing credentials in command history or a shared settings file. If the necessary infrastructure is unavailable, keep working with the test harness. It gives us controlled examples without weakening the security configuration for a demonstration.

A running server can still be unusable by the intended client. An unauthenticated request should be refused. A token accepted by a different service may have the wrong audience. A valid identity can ask for someone else's order. Each observation concerns a different part of the contract. In Chapter 83 we will use controlled identities to inspect ownership while retaining a separate obligation to test the real issuer integration.

## 81.8 Hand the workstation to another developer

Imagine that Maya's shift ends in ten minutes. She has no interest in how long a package download took. She wants to know whether the team can reproduce the wrong confirmation. Give a colleague the recorded starter revision, the Maven command, the expected failure and the short product sentence. Ask them to locate the same assertion and explain why the architecture check stays green.

Review the repository before committing setup work. Keep project instructions and approved configuration under the team's chosen source control policy. Review generated files for personal settings, third-party redistribution terms and machine-specific paths. Exclude credentials, temporary reports and build output. If your team regenerates method files, retain enough installation information to reconstruct the exact environment. Decide which files belong to the project by reading them. A blanket add of every generated file makes that decision by accident.

Use the [handover sheet](../code/chapter-81/handover.md) as a final exercise. Swap one observation with a partner. For example, let them report that the project configuration exists and the skill directory is empty. Which claim could they still defend? They may have a working Java build and a recorded project name. They cannot yet demonstrate the expected method installation. Ask for the smallest next check that would settle the question.

**Remember.** An environment is ready for this investigation when it can reproduce the right failure, preserve the evidence and tell a new contributor where to look. The most useful result of today's setup is a failing order test on a workstation that has already passed the same test against the reference.

Maya calls back. The storefront has offered to substitute a different shade whenever inventory runs short. That sounds helpful, and it would make the failure disappear. Who has authority to accept the substitute? There is no Maven switch for that question. In the next chapter we will give it to the product owner before anyone writes a line of repair code.

[← Chapter 80](chapter-80.md) · [Contents](contents.md) · [Chapter 82 →](chapter-82.md)
