# Part XX workshop · From an empty folder to a cancelled order

## 1. Set a decision before opening the editor

A purchase clerk enters SKU-1 twice, once at €10 and once at €9. A generator could merge the quantities, keep both prices or reject the submission. All three programs can compile. Only the buyer can explain whether the second price represents a negotiated discount. For this exercise the buyer wants the discrepancy surfaced immediately. Write “Reject the entire order, identify the repeated SKU rule and leave history unchanged.” Keep that sentence beside you during review.

VS Code shows the working tree, debugger and tests. Claude Code can draft changes. Specify installs the workflow. Its skills help capture decisions and generate plans. Maven and PostgreSQL supply independently observable results. Git records the review boundary. A green build cannot tell you whether the buyer agreed.

There are two ways through this workshop. To inspect a completed example, extract order-service and follow the [run instructions](../README.md). To learn generation, create a separate repository and use the completed files as answers after each step. Never initialize over the supplied solution to simulate a first run.

## 2. Prepare a Windows workstation

In PowerShell 7, install missing tools through your approved software source. The following package IDs illustrate a Java 25 workstation. For the supplied default use the Temurin 21 JDK and install Apache Maven 3.9 separately. Ensure JAVA_HOME names the JDK root and its bin directory is on PATH. Restart the editor after environment changes.

```powershell
winget install --id EclipseAdoptium.Temurin.25.JDK -e
winget install --id Git.Git -e
winget install --id Python.Python.3.13 -e
winget install --id astral-sh.uv -e
winget install --id Microsoft.VisualStudioCode -e
winget install --id Docker.DockerDesktop -e
```

Start Docker Desktop with Linux containers for the Docker exercises. Confirm both client and server versions. Check organizational licensing and virtualization requirements first. Install the Java and Spring Boot extension packs and Claude Code in VS Code.

```powershell
code --install-extension vscjava.vscode-java-pack
code --install-extension vmware.vscode-boot-dev-pack
code --install-extension anthropic.claude-code
java -version
javac -version
git --version
python --version
uv --version
code --version
docker version
```

Run **Java: Configure Java Runtime** from the Command Palette. Compare the project runtime with `mvn -v` or the generated wrapper's version output. The editor's language server can use another JDK. Keep local absolute JDK paths in user settings. Review [.vscode/settings.json](../.vscode/settings.json) for automatic Maven updates and formatting. If the package explorer remains empty, open the directory containing pom.xml and wait for Java import to finish.

## 3. Generate the application and run it three ways

Choose **Spring Initializr: Create a Maven Project** in VS Code. Select a stable Boot 4 release, Java, group com.example, artifact order-service, Jar and Java 25. Choose Spring Web, Validation, Spring Data JPA, PostgreSQL Driver, Flyway Migration, Actuator, DevTools and Testcontainers. Use com.example.orders for the base package. If the wizard infers a different package, adjust the sources and tests together, or use this alternative in an empty parent directory.

```powershell
if ((Test-Path starter) -or (Test-Path starter.zip)) { throw 'Use a clean directory' }
$url = 'https://start.spring.io/starter.zip?type=maven-project&language=java&groupId=com.example&artifactId=order-service&name=order-service&packageName=com.example.orders&javaVersion=25&dependencies=web,validation,data-jpa,postgresql,flyway,actuator,devtools,testcontainers'
Invoke-WebRequest $url -OutFile starter.zip
Expand-Archive starter.zip -DestinationPath starter
Get-Content starter/pom.xml
```

Check the parent and generated dependency names. If the default version has changed, select an offered stable 4.x version at [Initializr](https://start.spring.io/) and download that project. The POM owns dependency versions. The Maven Wrapper pins Maven. The application class anchors component scanning. Production resources belong under src/main/resources. Test launchers and containers belong under src/test. Review the wrapper scripts and distribution URL before execution.

**For the finished Java 25 exercise**, place starter beside the supplied order-service folder. Run the following from order-service. The helper takes only the wrapper and parent version from the generated project. It builds a fresh sibling from the course sources, replaces the embedded database helper with Testcontainers 2, changes test imports and adds the modular MVC, JPA test and Flyway starters. Inspect the generated POM and source diff. The resulting exercise has its own build note. It omits the Java 21 CI workflow.

```powershell
pwsh -NoProfile -File scripts/boot4.ps1 -Starter ../starter -Destination ../orders-boot4
if ($LASTEXITCODE) { throw 'Conversion stopped' }
Set-Location ../orders-boot4
.\mvnw.cmd -v
.\mvnw.cmd -Pops clean verify
if ($LASTEXITCODE) { throw 'Review the first failing test' }
pwsh -NoProfile -File scripts/check.ps1
```

**For greenfield work**, keep the original starter instead. Move properties into [application.yml](../src/main/resources/application.yml) and remove conflicting duplicate properties. Set open-in-view to false so an HTTP serializer cannot unexpectedly query PostgreSQL. Flyway creates tables, Hibernate validates them. The default address is loopback. A missing datasource during the first dashboard launch is a useful diagnostic. A generated project may already have a Testcontainers configuration. Keep just one database provider when adopting the course launcher.

After implementing the features, pick one of these launch methods.

1. In Spring Boot Dashboard run OrderServiceApplication with DB_URL, DB_USER and DB_PASSWORD set in the process environment for an isolated local PostgreSQL database. Use a JDBC URL such as `jdbc:postgresql://127.0.0.1:5432/orders_lab`. Provision the database and a schema owner first. Restart VS Code if it was opened before the variables were set.
2. Open TestOrderServiceApplication and select **Run** or **Debug** above main. This selects a temporary database. The converted build starts Docker containers. The default Java 21 launcher uses embedded PostgreSQL unless the JVM receives `-DuseContainers=true`.
3. Use `.\mvnw.cmd -Pops spring-boot:test-run` in the converted copy or `mvn spring-boot:test-run` in the default project. With ops enabled, inspect `http://127.0.0.1:8080/actuator/health` and `/actuator/info`. An empty info object is acceptable. Check structured console logs for accidental payloads. Stop before starting another launcher.

In your new starter repository run `git init -b main` if Git is absent. Review `git status --short` and the ignore rules, stage the generated files with `git add -- .`, inspect `git diff --cached` and commit with `git commit -m "chore: establish Spring Boot baseline"`. Never stage local passwords.

## 4. Give Claude Code a small first assignment

Install the CLI from the [official setup guide](https://code.claude.com/docs/en/setup) or use `winget install --id Anthropic.ClaudeCode -e` where available. Restart the terminal. Run `claude --version` and `claude doctor`. Open the project with `code .`, choose Claude Code in the editor, sign in through the approved account and confirm the workspace. Run `claude` at the same root to use the terminal interface.

Use Plan mode for inspection. Return to normal approvals when a skill must write a document, run a script or create a branch. Accept edits only after agreeing on scope. Review terminal commands separately. Avoid permission bypass. Open [shared settings](../.claude/settings.json). They allow two narrow Git reads. Maven plugins execute code, so inspect the build before approving it. Deny patterns cannot protect credentials against every possible shell command. Keep secrets out of the workspace.

Use `/init` only in the new repository and review the draft against [CLAUDE.md](../CLAUDE.md). Ask “Read @pom.xml and @src/main/resources/application.yml. Without edits, which database would the dashboard use, and why might startup fail?” A useful answer identifies the three environment variables and distinguishes the test launcher.

| Terminal control | Use during the lab |
| :--- | :--- |
| /help and /status | Inspect available commands, account and project context |
| /permissions and /model | Review capabilities and selected model |
| /clear and /compact | Start a different feature or condense a long discussion after saving decisions |
| /diff and /review | Inspect changes or request review where available. Check Git independently |
| @path and !git status | Supply a file or deliberately execute a shell command |
| Esc and Esc twice | Interrupt or inspect rewind options. Inspect Git and external effects separately |

## 5. Wire Spec Kit into the new repository

Run these commands only on the greenfield path. The supplied solution already contains the integration.

```powershell
uv tool install --python 3.12 'specify-cli==1.5.1'
uv tool update-shell
```

Reopen PowerShell at the repository root. Check the selected executable and review the initialization prompt about a nonempty directory.

```powershell
Get-Command specify
specify version
specify check
specify init --here --integration claude --script ps
Get-ChildItem -Directory .claude/skills
Get-ChildItem .specify/scripts/powershell
git status --short
```

Look for memory, templates, scripts, integration metadata and nine speckit skills. Restart Claude Code in this directory and type `/speckit-` to inspect completions. Use the installed names. Older examples may use dots. Check each generated diff before committing. Never force an upgrade across local changes.

## 6. Ratify a rule that can fail

In the new repository ask Claude Code to run the following skill. Review each rule for an obligation, a reason and evidence.

```text
/speckit-constitution Write a versioned constitution for this order service.
Require test-first stories, feature packages, contract review before endpoints,
Flyway-only schema changes, exact money, UTC time, problem details,
justified dependencies, safe observability and validated input.
Describe amendment approval and how a reviewer verifies each rule.
```

Compare the result with [the ratified example](../.specify/memory/constitution.md). CLAUDE.md tells an assistant how to build. The constitution tells any reviewer what must remain true. A plan should expose a deviation even if the assistant never reads its instructions.

In a disposable copy of the finished service open OrderController.java and temporarily add this field inside its class.

```java
private com.example.orders.order.persistence.OrderRepository shortcut;
```

Run `mvn '-Dtest=LayeringRulesTest' test`. A useful failure names the forbidden dependency. Delete the field and rerun. The rule checks bytecode. An unused import would disappear during compilation. Read [LayeringRulesTest](../src/test/java/com/example/orders/LayeringRulesTest.java) and explain why moving the same query to a helper in api still fails.

## 7. Specify a buying decision

Begin from the reviewed baseline. Save outstanding decisions before using /clear. In the generation repository run these skills separately, reviewing the results between steps.

```text
/speckit-specify Purchasing clerks place orders for known customers and
receive the calculated total. Support staff need to find the newest
purchase for a customer and retrieve one exact receipt. Keep payment out.
```

Check `git branch --show-current`, recent changes and the new spec directory. Use the actual directory reported by your installation. In this workshop the two branch names are 001-create-and-list-orders and 002-cancel-order. A numbering convention helps navigation. It does not prove that a tool selected the same feature.

Run `/speckit-clarify`. Answer one decision at a time. Our five answers are the local customer register, EUR only, 20 results by default with 100 maximum, duplicate rejection and 50 lines per order. Ask the product owner what should happen when a customer exists but has never ordered. An empty history says something different from an unknown identifier. Compare the revised [spec](../specs/001-create-and-list-orders/spec.md) and [requirements checklist](../specs/001-create-and-list-orders/checklists/requirements.md). Keep annotations and database choices in the plan.

Review the staged feature independently. In a clean generation repository, stage only the new specification and its checklist. Review `git diff --cached` and use a subject such as `spec(001): agree on duplicate and paging rules`.

**Opening an exported solution.** Extract the service outside the book tree. Initialize Git with `git init -b main` if necessary, review and commit the supplied baseline, then create the matching branch with `git switch -c 001-create-and-list-orders`. On an existing branch use `git switch` without -c. In the same shell run this preflight on the completed files.

```powershell
$env:SPECIFY_FEATURE_DIRECTORY = 'specs/001-create-and-list-orders'
pwsh -NoProfile -File .specify/scripts/powershell/check-prerequisites.ps1 -Json -RequireTasks -IncludeTasks
if ($LASTEXITCODE) { throw 'Check selected feature' }
Remove-Item Env:SPECIFY_FEATURE_DIRECTORY
```

Check FEATURE_DIR in the result. Specify can retain the selection in the ignored .specify/feature.json. Repeat with the 002 directory after switching branches. Clear stale overrides before generating a new feature. Do not require tasks during initial specification.

## 8. Read the plan in both directions

Choose the actual stack before using the following prompt. For the default build replace Java 25, Boot 4 and the wrapper with Java 21, Boot 3.5.7 and Maven 3.9.

```text
/speckit-plan Use Java 25, Boot 4, Maven Wrapper, MVC, validation,
PostgreSQL, Flyway, JPA and Testcontainers. Use records and manual
mapping, no Lombok. Include a constitution check, money precision,
customer-scoped paging, an OpenAPI contract and an executable quickstart.
```

Read [research](../specs/001-create-and-list-orders/research.md) for rejected alternatives. Compare [storage](../specs/001-create-and-list-orders/data-model.md) with the [contract](../specs/001-create-and-list-orders/contracts/orders.json). Start at total and follow the value back to its calculation. Then start at the foreign key and find the rejection a client receives. A missing link in either direction is a review finding.

Run `/speckit-checklist Review error semantics and pagination boundaries`. Ask whether “maximum 100” means reject or clamp. A checklist tests the clarity of the requirement. The automated test later checks whether the code rejects 101.

Run `/speckit-tasks`. Compare identifiers and story phases against [the task record](../specs/001-create-and-list-orders/tasks.md). Tasks bearing [P] may run independently only after their prerequisites exist and when edits do not overlap. Run `/speckit-analyze` before implementation. Treat it as an inspection. For example, if the spec demands sub-300 ms p95 and the plan contains no measurement, either add a workload and measurement task or explicitly defer the claim. Our T015 stays open. Correct the documents and repeat the analysis.

## 9. Implement one slice and reconcile it

Start with T001–T005. Inspect the [first migration](../src/main/resources/db/migration/V1__create_customer_and_orders.sql). Find the customer key, uniqueness constraint and index. An index can support the history query while the SQL ordering still decides presentation. Confirm that the server owns the total. This lab accepts submitted prices, so a real procurement system would need an authoritative price source.

Now request only T006 and T007. Let the smallest compilable stub return the wrong outcome. Capture a failure tied to the rule. If a test for an unknown order passes because the route is missing, assert the problem detail as well. Ask for T008 and T009 only after you can explain the failure. Use T010 to read back a committed order. This is the moment to check whether persistence changed scale, precision or line position.

Read [the controller](../src/main/java/com/example/orders/order/api/OrderController.java) and follow place into [OrderService](../src/main/java/com/example/orders/order/domain/OrderService.java). It verifies the customer, rejects repeated products, computes using BigDecimal and maps a response inside the transaction. An assigned UUID already exists before save. The nullable version lets Spring Data identify the new aggregate. Mapping before transaction completion keeps lazy line access inside a valid persistence context.

T011–T013 add customer history and lookup. Run [the quickstart](../specs/001-create-and-list-orders/quickstart.md). Repeat it for C-200, then inspect C-100. An accidental global sort followed by in-memory customer filtering can hide valid results. Check the repository predicate and page count as well as the first row.

Finish T014 with the full build. Run `/speckit-converge` in a clean working tree with approval for task edits. Review proposed gaps against the specification and actual test reports. Convergence can add work to tasks.md. It cannot supply missing latency data or approve a product change. Repeat the affected task and test until the discrepancy is resolved or recorded.

## 10. Review the tests, then add cancellation

| Test | Question it answers | What it leaves open |
| :--- | :--- | :--- |
| OrderControllerTest | Does malformed input stop before the service, and does a stale exception become 409? | Actual database locking |
| OrderServiceTest | Are three items at €0.10 exactly €0.30 using a fixed clock? | HTTP and SQL wiring |
| OrderRepositoryTest | Can two orders share a timestamp and occupy distinct, deterministic pages? | Changes between successive reads |
| OrderApiTest | Do routing, validation, migrations, persistence and receipt mapping work together? | Real sockets and simultaneous requests |
| LayeringRulesTest | Does compiled code respect both dependency directions? | Whether the business policy is right |

Select a class in VS Code Test Explorer or run `mvn '-Dtest=OrderApiTest#customerHistory' test`. Running the full Maven test phase includes database tests. Use the containers profile for Docker. To cross a real socket run the PowerShell acceptance script against the listening app. Inspect SQL statement counts locally on a populated page when reviewing N+1 reads. Batch fetching reduces extra queries but does not guarantee one statement. Avoid enabling parameter logging on real orders.

Return to main after feature 001 merges. Start a fresh session and repeat the workflow.

```text
/speckit-specify Support can cancel an unshipped order and record when
and why. Retrying after a lost response must keep the first receipt.
```

Clarify whether an empty reason is valid, which transitions exist and what wins a race. Review [the six answers](../specs/002-cancel-order/spec.md). Plan a new migration, a version predicate and a POST cancellation action. Compare [the design](../specs/002-cancel-order/plan.md) with [V2](../src/main/resources/db/migration/V2__order_cancellation.sql). Never edit an applied V1. Review the checklist and use the local extension before generating tasks.

In a disposable copy on the matching branch run the following once.

```powershell
$env:SPECIFY_FEATURE_DIRECTORY = 'specs/002-cancel-order'
pwsh -NoProfile -File scripts/install.ps1
if ($LASTEXITCODE) { throw 'Review existing override' }
$result = pwsh -NoProfile -File .specify/scripts/powershell/setup-tasks.ps1 -Json | ConvertFrom-Json
if ($result.TASKS_TEMPLATE -notmatch 'overrides' -or $result.TASKS_TEMPLATE_CONTENT -notmatch 'Transition evidence') { throw 'Override was not selected' }
Remove-Item Env:SPECIFY_FEATURE_DIRECTORY
```

The extension copies the installed tasks template into overrides and adds a transition register. It leaves the original intact. Inspect the resulting file. Move just that override outside the repository and rerun setup-tasks to confirm the core template is selected again. Restore it before generating tasks. When upgrading, compare the new base and reapply the small addition.

Run tasks, analyze, implement one phase and converge as before. In the finished solution run `pwsh -File scripts/check.ps1 -PlanOnly`, the clean build and `pwsh -File scripts/check.ps1`. In a scratch copy swap two method names in the [register](../specs/002-cancel-order/tasks.md). The checker must reject the mismatched mapping even if the Java tests are green. Restore the original. A stale repository test and a simulated HTTP conflict provide complementary evidence. Neither runs a simultaneous shipping process.

## 11. Use two review stages

A small team can use a single draft pull request with two review stages. First commit spec and plan separately. Ask the buyer to approve the examples and an engineer to review contracts, migrations and open questions. Record the reviewed commit. Next submit bounded implementation commits such as `feat(002): preserve first cancellation receipt` and `test(002): reject stale writes`. Require another review if the business example changes. A team using two separate pull requests should merge the design first and branch implementation from the approved revision. Document how the implementation branch selects its spec.

The [workflow](../.github/workflows/verify.yml) belongs at the root of a standalone order-service repository. A nested example inside the book does not run it. It checks unresolved markers in specs, validates the register, runs the Docker and ops build and checks fresh Surefire results. The fixed register assumes both features exist. For a new repository introduce the feature 002 gate when its tasks exist. Protect main in repository settings and require review. For the converted build select Java 25 and use its wrapper and ops profile in a reviewed workflow.

Optional Claude review can run locally against a reviewed diff. Ask it to cite changed lines for missing tests, data exposure and migration hazards. For hosted automation review the [Claude Code Action](https://github.com/anthropics/claude-code-action), pin a reviewed revision, restrict triggers and permissions, and keep secrets away from untrusted pull request code. Keep the human merge decision. Commit the shared instructions and reviewed skills. Ignore personal settings, feature pointers and credentials.

## 12. Diagnose the first broken boundary

| Symptom | First check and recovery |
| :--- | :--- |
| Java reports the wrong release | Compare the editor project JDK, JAVA_HOME and Maven runtime. Reopen the terminal after correcting them |
| Database connection fails | Check the launch class and isolated database. Start Docker for containers. Embedded PostgreSQL must run as an ordinary user |
| Specify is missing | Reopen after uv tool update-shell, use Get-Command specify and confirm the pinned release before changing flags |
| Skills are missing or the wrong feature changes | Check workspace trust, root, installed skill names, feature pointer and environment override. Restart Claude Code after installation |
| A PowerShell helper cannot run | Check PowerShell 7, script provenance and organizational policy. Select the PowerShell integration in a fresh copy |
| Boot 4 tests cannot import MVC or JPA | Check modular test starters, webmvc.test.autoconfigure and data.jpa.test.autoconfigure. Use MockitoBean from Spring Test. Inspect Jackson 3 tools.jackson imports where code directly uses a mapper |
| Schema validation fails | Compare Flyway history, selected schema and PostgreSQL support module. Correct with a new migration |
| The agent invents a library or edits unrelated files | Stop, inspect the diff, restate one task and require the design rationale before resuming |
| The assistant keeps fixing a failing test by weakening it | Reproduce manually and ask the owner to decide the disputed requirement. Keep the failing example |

## Daily reference

Once per repository, review the baseline, CLAUDE.md and `/speckit-constitution`. For each feature use `/speckit-specify`, `/speckit-clarify`, `/speckit-plan`, `/speckit-checklist`, `/speckit-tasks`, `/speckit-analyze`, `/speckit-implement` and `/speckit-converge`. Clarification, checklists and analysis are optional in the method. Use them when a decision is costly to reverse.

Try “Show only the first failing assertion for T006.” Then “Implement T008 only and report changed files.” For review ask “Which customer could leak onto this page, and which test would notice?” Stop generating when the missing input is a business decision, actual production evidence or permission to change a shared system.

Consult [Spec Kit](https://github.com/github/spec-kit), [Claude permissions](https://code.claude.com/docs/en/permissions), [VS Code Java](https://code.visualstudio.com/docs/java/java-tutorial), [Spring Boot testing](https://docs.spring.io/spring-boot/4.0/reference/testing/spring-boot-applications.html), [Testcontainers PostgreSQL](https://java.testcontainers.org/modules/databases/postgres/) and [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html) when changing versions.
