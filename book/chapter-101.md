# Chapter 101 · Setting Up Spring Boot and GitHub Spec Kit with Claude Code

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XX · Greenfield Spring Boot Development with GitHub Spec Kit

[← Chapter 100](chapter-100.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-101/README.md) · [Chapter 102 →](chapter-102.md)

## Course workshop · Build the workspace first

Open [order-service](../code/speckit-orders/order-service/README.md) as a separate VS Code workspace. This is the B2B service used throughout the [twelve workshop sessions](../code/speckit-orders/order-service/docs/WORKSHOP.md). In the ebook, the complete workshop follows Chapter 104. Start with sessions 1–5. If you want to practise generation, keep this finished example open in a second window and generate your own project in a new directory.

Imagine you need to change the number of lines a buyer can submit. You should be able to locate the input record, the rule, the boundary test and the customer agreement before asking Claude Code to edit anything. Here is the project map. Both feature directories contain the same set of planning documents.

```text
order-service/
  pom.xml
  CLAUDE.md
  .vscode/
    settings.json
    extensions.json
  .claude/
    settings.json
    skills/speckit-*/SKILL.md
  .specify/
    memory/constitution.md
    scripts/powershell/
    templates/
  specs/
    001-create-and-list-orders/
      spec.md
      plan.md
      research.md
      data-model.md
      contracts/orders.json
      checklists/
      tasks.md
      quickstart.md
    002-cancel-order/
      contracts/cancellation.json
      checklists/
      spec.md
      plan.md
      research.md
      data-model.md
      tasks.md
      quickstart.md
  src/main/java/com/example/orders/
    OrderServiceApplication.java
    ClockConfig.java
    order/
      api/
      domain/
      persistence/
  src/main/resources/
    application.yml
    db/migration/
      V1__create_customer_and_orders.sql
      V2__order_cancellation.sql
  src/test/java/com/example/orders/
    TestOrderServiceApplication.java
    TestDatabase.java
    LayeringRulesTest.java
    OrderControllerTest.java
    OrderServiceTest.java
    OrderRepositoryTest.java
    OrderApiTest.java
  scripts/
  .github/workflows/verify.yml
```

The completed build uses Java 21 and Spring Boot 3.5.7. Session 3 also walks through Java 25, Spring Boot 4, Initializr, a generated Maven Wrapper and Testcontainers. The conversion helper creates a sibling directory so that the working build remains available. Check the wrapper's Java version before comparing a compilation error between the two windows.

For a first pass, start the application with the test launcher and retrieve the history for C-100. An empty page proves that the known customer exists and that no purchase has yet been recorded. A connection error calls for a different investigation. Look at the chosen launch class and the database configuration before asking for a controller change.

**Keep the examples separate.** The remaining numbered sections follow Priya through a smaller support exercise in the baseline, feature-001 and completed folders. Its identifier ordering and treatment of repeated products are intentional. Return to order-service for each course workshop.

## 101.1 The customer with two orders

There are two orders on the screen. Both belong to customer C1. Both contain two pens. The identifiers differ. The support representative wants to cancel one and asks Priya, the engineer beside her, which one the customer placed first.

Priya opens the specification. The list is sorted by identifier. She opens the example response and finds no creation time. She reads the customer's message again. “I pressed the button twice because nothing happened the first time.”

What would you tell the representative?

You can guess that the second row arrived later. You can guess that the two requests represent one intention. You can even guess that the button was responsible for both requests. Each of those guesses would be a poor basis for cancelling a customer's order. Priya asks the representative to confirm the identifier with the customer before doing anything else.

We will spend four chapters building the little service behind that screen. The team will have to decide what the software can promise about submitting an order, finding it again and cancelling it. It will also have to leave a record of questions that remain unanswered. The next engineer should be able to discover why a second submission might create another order without reconstructing a conversation that took place weeks earlier.

### A clean start with familiar tools

Keep the Java development environment from the preceding parts. Give this service a new home. OrderFlow reserved inventory and carried assumptions about identity. Our Order Service is a separate teaching application. It has no stock ledger, authenticated principal or payment integration. A short customer code lets us demonstrate a filter. Anyone who can reach the service could supply that code. Use invented orders on an isolated development machine.

The smaller scope buys us room to study a question that gets surprisingly little attention when a team adopts an assistant. How does the engineer at the next desk reproduce the conditions under which you asked Claude Code to work? Even a perfect transcript omits what was on disk, which build was selected and which instructions the assistant could discover.

GitHub Spec Kit gives us a practical starting point. Its Specify command line program installs a workflow in our working directory. The Claude Code integration supplies skills for the work we will ask the assistant to do. Spring Boot gives us an application against which we can test the results. Git lets a reviewer distinguish installing the workflow from changing the product.

By the end of this chapter you will have a buildable Java project, a reviewed set of local skills, two small commits and a way to detect some common setup mistakes. There will still be no endpoint for creating an order. We want to agree on what that endpoint should do while changing our minds costs a few lines of text.

### Follow one decision through the four chapters

Keep Priya's question beside you as you work. Ask which artifact would have to change before a representative could safely treat the last row as the newest order.

| Stage | Decision or observation | Where to look |
| :--- | :--- | :--- |
| Chapter 101 | Which application and instructions are we using? | Git root, Maven build and installed skills |
| Chapter 102 | Does the buyer need chronological ordering? | Feature specification and recorded clarifications |
| Chapter 103 | Which query and example establish the agreed ordering? | Implementation plan, code and test results |
| Chapter 104 | Which order can a representative cancel and what happens on retry? | Second feature and review evidence |

You can follow this path with Claude Code or examine the supplied snapshots alongside the exercises. With the snapshots, take a moment to predict the next decision before you open the next directory. Finding the answer in a completed controller is much easier than deciding whether the team should have written that controller.

## 101.2 Choose a reproducible starting point

The [companion directory](../code/speckit-orders/README.md) contains three Maven projects. Start with `baseline`. The `feature-001` directory shows a completed first feature. The `completed` directory adds cancellation. The reference projects omit generated assistant infrastructure that you will install in your working copy. This keeps a search of the examples focused on the decisions made for the service.

Imagine opening the whole book in an editor and asking an assistant to find the order controller. It could find several correct answers. Even within this part it could bring back a controller that already knows how to cancel an order. You would then have the peculiar experience of specifying a feature that your assistant believes is finished.

Open just the isolated copy for live development. Keep the reference material in a separate window. When you actually want a comparison, select the two files deliberately. This gives you a fairer test of your instructions and keeps unrelated material out of the immediate project context. A directory choice alone provides no access control. Review any additional directories, user instructions and tool permissions available to your session.

### Decide which versions you are comparing

A greenfield team might choose Java 25 and Spring Boot 4. Those choices deserve their own dependency and compatibility review. For this exercise we retain Java 21 and Spring Boot 3.5.7 from the earlier examples. You can focus on what changes when you introduce Spec Kit without also debugging a framework migration. These are laboratory versions. Before using any baseline for a deployed service, select supported releases under your organization's maintenance policy and rerun the relevant tests.

The difference becomes concrete when you ask an assistant for a web test. An example written for another major release might use a testing module or an import that this project cannot resolve. If you paste the error into a new conversation without the build file, the assistant might propose adding another dependency. You could spend an afternoon producing a hybrid build when the original problem was an example copied from the wrong reference manual.

Record the versions that actually ran. A Maven project can request Java 21 while the terminal resolves a newer Java executable and the editor uses yet another runtime to host its language server. The version printed by Maven identifies the Java runtime hosting that invocation. Additional toolchains can select a different compiler. Our supplied build keeps this simple. If your environment supplies a toolchain, inspect its selection before diagnosing a compiler error.

### Which tools belong on the machine?

Use a normal Windows account and PowerShell 7.4 or later. The examples use one PowerShell session so that named paths remain available. Begin in the extracted repository directory containing `book` and `code`. Use a local path where your account can create a sibling project outside the book. If your home directory belongs to another repository, choose a different parent in the copy step.

| Tool | Workshop choice | What it does here |
| :--- | :--- | :--- |
| JDK and Maven | Java 21 and Maven 3.9.11 | Compile, package and run the verification lifecycle |
| Git | Git for Windows | Preserve the starting point and review changes |
| Python and uv | Python 3.12 and uv for the installation below | Isolate the Specify command line program |
| Specify | specify-cli 1.5.1 | Install the project workflow and Claude integration |
| VS Code | Java and Spring extensions | Import the project and inspect code and tests |
| Claude Code | Standalone CLI for the live exercise | Read project instructions and invoke installed skills |

The default tests introduced later start a PostgreSQL process through Zonky. Use an account allowed to launch that process and write temporary files. The alternative Maven profile uses Testcontainers and needs a compatible container environment. You can finish this chapter before choosing that alternative. The baseline has no database tests.

For a new Windows machine, obtain the JDK from an approved distribution and unpack the Maven binary distribution into a stable directory. Point `JAVA_HOME` at the JDK directory containing `bin`. Add the JDK and Maven binary directories to your user path. Install Git for Windows, VS Code and uv through your approved package source. The [Maven installation guide](https://maven.apache.org/install.html) and [uv installation guide](https://docs.astral.sh/uv/getting-started/installation/) give platform instructions. Reopen the editor after changing its environment.

Run the following checks from the integrated terminal. Read the versions even when the commands succeed.

```powershell
$PSVersionTable.PSVersion
Get-Command java,javac,mvn,git,uv,code -All |
    Select-Object Name,Source
java -version
javac -version
mvn -version
git --version
uv --version
code --version
```

If Maven reports a different Java home from the one you intended, examine `$env:JAVA_HOME` and the paths above. A terminal launched by an editor that was already running can inherit an earlier environment. Close the entire editor process, reopen it and repeat the check before editing the POM. Changing the project's Java version to match a stale terminal would give every teammate a new build to investigate.

### Install the two command line programs separately

Use [Claude Code setup](https://code.claude.com/docs/en/setup) for the standalone installation and your approved sign-in method. Confirm that the terminal you intend to use resolves `claude`. An editor panel that can answer questions tells you little about the command that a separate process will find. If you are taking the local rehearsal route, skip the Claude checks and use the [chapter lab](../code/chapter-101/README.md) for initialization.

```powershell
Get-Command claude -All | Select-Object Name,Source
claude --version
```

Specify is distributed separately. In a fresh tool environment use uv to install the pinned package. If your workstation already has a shared installation, first inspect `uv tool list` and coordinate any replacement. A tool installation belongs to the user environment and can affect other projects.

```powershell
uv python install 3.12
uv tool install --python 3.12 'specify-cli==1.5.1'
uv tool list
uv tool dir --bin
```

If uv reports that the executable directory is absent from your path, use `uv tool update-shell` if permitted, then restart the terminal and editor. Compare the directory reported above with the executable actually selected below.

```powershell
Get-Command specify -All | Select-Object Name,Source
specify version
specify init --help
```

Look for version 1.5.1, the integration option and the PowerShell script choice. If your shell resolves an earlier installation first, fix the path or invoke the intended executable by its full path consistently. Installing a package and selecting an executable are separate events. Keep the [pinned release](https://github.com/github/spec-kit/releases/tag/v1.5.1) handy when an online example assumes a different set of switches.

## 101.3 Build a project you can recognize

In a new service the first piece of design advice often comes from the generator. It offers databases, messaging systems, security libraries and test tools before you have met a customer. The list is useful if you treat each selection as a decision you will have to explain.

For a separate experiment, follow the [Spring Boot guide for VS Code](https://code.visualstudio.com/docs/java/java-spring-boot). Install the Extension Pack for Java and Spring Boot Extension Pack. In the Command Palette choose Spring Initializr's Maven project command. Choose Java, a supported Spring Boot version offered by the generator, group `com.example`, artifact `orders`, package `com.example.orders` and JAR packaging. Select Spring Web, Spring Data JPA, Validation, PostgreSQL Driver and Flyway Migration where available. Generate into an empty directory outside the live exercise.

Compare the generated POM with the supplied one. Check the parent, Java property, starters, database support, testing libraries and build plugin. Look for a Maven wrapper and any generated context test. The generator's menu changes, and an older patch may no longer be offered. Keep this experiment separate. Use the supplied baseline for the remainder so that the commands and comparisons have a common starting point.

### Copy all five files

Start from the book root. The destination below must be unused. A recursive copy into an existing directory can put the project one level lower than you expect. The guard makes this easy to catch before Git or the editor sees the wrong path.

```powershell
$book = (Get-Location).Path
$source = Join-Path $book 'code/speckit-orders/baseline'
$check = Join-Path $book 'code/chapter-101/check.ps1'
$project = Join-Path $HOME 'orders-speckit'
if (!(Test-Path -LiteralPath (Join-Path $source 'pom.xml'))) {
    throw 'Start in the extracted book root.'
}
if (Test-Path -LiteralPath $project) { throw 'Choose an unused project path.' }
Copy-Item -LiteralPath $source -Destination $project -Recurse -Force -ErrorAction Stop
Set-Location -LiteralPath $project
Get-ChildItem -Force -Recurse -File | Select-Object FullName
```

The copy includes `.gitignore`. Open it and identify where Maven writes build output. Open `CLAUDE.md` and find the build instruction. In `pom.xml` locate the Spring Boot parent and the Java version. In `src/main/java/com/example/orders/OrdersApplication.java` find the package declaration. In `src/main/resources/application.properties` find the database settings and the address to which the web server binds.

Those five observations are more useful than a screenshot of a folder tree. They predict what will change on the first build, how the assistant will try to run it, which classes Spring will discover by convention and what is missing for a live server start.

### Make the first commit

Check that you are in the intended directory and outside another worktree. On a fresh ordinary directory the first command below should report that it cannot find a Git repository. If it prints a root, stop and choose a location outside that repository. Investigate any other error before continuing.

```powershell
git rev-parse --show-toplevel
```

Initialize the repository and check your author identity. Supply your own approved repository identity through Git configuration if either value is absent. Keep these details out of shared exercise logs.

```powershell
git init -b main
git rev-parse --show-toplevel
git config --get user.name
git config --get user.email
mvn clean verify
if ($LASTEXITCODE -ne 0) { throw 'Resolve the baseline build failure.' }
git status --short --untracked-files=all
```

This project uses the Maven executable you checked earlier. It has no wrapper. Maven resolves dependencies, compiles the application and packages it. The first invocation may spend most of its time downloading artifacts. A failed parent POM download calls for checking repository access, proxy settings and local Maven configuration. Changing application code cannot repair a connection to an artifact repository.

Expect a successful build with no application tests. This last detail is the first useful result of the workshop. A service with no tested behavior can produce a green build. Save that observation beside the command so that nobody later interprets the first successful build as evidence of a working endpoint.

```powershell
git add -- .gitignore CLAUDE.md pom.xml src
git diff --cached --name-only
git diff --cached
```

Read the staged files before committing. If your environment created extra files under `src`, investigate them. If the list is the five files you inspected, record the baseline.

```powershell
git commit -m "Start the Order Service with a verified Maven baseline"
if ($LASTEXITCODE -ne 0) { throw 'Baseline commit failed.' }
$baseCommit = git rev-parse HEAD
git status --short
code --new-window .
```

Keep the original terminal available. Opening a new window does not transfer its PowerShell variables. In the new window let the Java extension import the Maven project. Check that the package explorer shows the application under the expected source directory. If indexing continues after the terminal build succeeds, give the extension time to resolve its own model before accepting suggested changes to the build.

## 101.4 Separate the build from the running service

In the new editor window, find the Run action above the application entry point. Before using it, predict what will happen if your environment contains no database settings. Why would an application that packaged successfully need something else now?

The build compiled calls into libraries. Starting Spring asks those libraries to configure working components. The application properties refer to `DB_URL`, `DB_USER` and `DB_PASSWORD`. Spring needs to resolve them for a normal launch. The PostgreSQL driver then needs a valid connection. Flyway needs a database where it can inspect migration history and, when migrations exist, apply them. Hibernate is configured to validate the mapped schema. Each step makes a stronger demand on the environment.

A database URL left over from yesterday's project is more worrying than a missing URL. A connection might succeed against a real shared database. Before starting this or any later snapshot, use a fresh terminal with access only to an approved disposable database. Check the presence of settings without printing their contents.

```powershell
'DB_URL','DB_USER','DB_PASSWORD' | ForEach-Object {
    [pscustomobject]@{
        Setting = $_
        Present = -not [string]::IsNullOrWhiteSpace(
            [Environment]::GetEnvironmentVariable($_)
        )
    }
}
```

If you already have a dedicated local PostgreSQL database and have supplied those values securely for that process, you can run `mvn spring-boot:run` in the project root. Inspect the startup log for the server address and assigned port. Stop with Ctrl+C. Skip this experiment if the destination is uncertain. The subsequent tests supply their own database configuration. You need no permanent credentials in the repository to follow them.

### Read the settings as questions

Two additional settings concern conversion of JSON values. Imagine a quantity of `2.7` arriving at a field declared as an integer. If a conversion silently turned it into two before validation, even a perfectly written minimum quantity rule could miss the error. The baseline restricts floating point conversion to integers and scalar coercion. Record a question for the specification review. Which representations of a quantity should the service accept?

This is a good moment to challenge a decision embedded in a baseline. Someone chose those properties before the team reviewed the feature. You can retain them as a hypothesis and design an example that will expose the result. A property by itself tells you neither which request bodies will reach a particular controller nor which response a customer will see.

Another setting disables keeping the persistence context open throughout the web request. Later we will need to think about when the application reads an order's lines. A member of the team who notices this now can ask for a test that retrieves a saved order from a fresh request. That question is much more useful than a blanket request to “add integration tests.”

## 101.5 Install Spec Kit in the directory that owns the build

Return to the original terminal. Check the directory again, particularly if you explored the generator. The following block is for the live route with Claude Code installed. The local exercise in the lab uses a separate disposable directory and explicitly skips the agent executable check. Choose one route for each directory.

```powershell
Set-Location -LiteralPath $project
git rev-parse --show-toplevel
git status --short
Get-Item -LiteralPath .\pom.xml
```

Expect the project root, an empty status and the POM you just committed. If anything else appears, investigate before continuing. The directory contains application files. Specify can ask whether you intend to initialize a populated directory. Read the question and confirm only after verifying the location.

```powershell
specify init --here --integration claude --script ps
if ($LASTEXITCODE -ne 0) { throw 'Inspect the initialization output.' }
git status --short --untracked-files=all
git diff $baseCommit -- .gitignore CLAUDE.md pom.xml src
```

The first option keeps the workflow beside the existing build. The second selects the Claude integration. The third installs PowerShell helpers. We have deliberately left out the Git extension so that the reader can see exactly when a branch is created. The fact that we use Git for source control does not imply that a skill will create our feature branch.

In the reference setup the final command prints nothing. That observation needs the status listing beside it. Git's ordinary diff can be quiet while dozens of newly generated files are waiting for review. A reviewer who sees only a clean diff could conclude the installation did nothing.

### Walk from an invocation to a file

Open `.claude/skills/speckit-specify/SKILL.md`. The name in its header gives you the spelling of the Claude Code invocation, `/speckit-specify`. You will find examples elsewhere that use a dot between the two words. The installed integration settings and the actual skill names settle the question for this release. PowerShell will not interpret that slash command as a request to the assistant.

Read the section concerned with determining a feature directory. A directory such as `specs/001-create-and-list-orders` can be chosen independently of the branch name. The local pointer under `.specify/feature.json` helps subsequent operations locate the selected work. Read `.specify/.gitignore` to see why that pointer is local to a checkout. No such pointer should be needed for our fresh installation.

This distinction matters on a second machine. A colleague who checks out a branch may have the specification on disk while their local selection still needs attention. Ask them to confirm the resolved feature directory before editing a plan. You would do the same thing before running a database migration with more than one available connection.

| File or directory | Question to ask during review |
| :--- | :--- |
| `.specify/init-options.json` | Which release, integration, script type and numbering scheme were selected? |
| `.specify/integration.json` | How does the Claude integration spell its invocations? |
| `.specify/memory/constitution.md` | Are we looking at real principles or unfilled template fields? |
| `.specify/templates/spec-template.md` | Which questions should the first feature answer? |
| `.specify/scripts/powershell` | Which operations could an authorized helper perform? |
| `.claude/skills` | Which instructions can the assistant discover in this project? |

Read the constitution file now. If you find bracketed placeholders for a project name and principles, leave them for Chapter 102. A comment offering an example about testing can look remarkably like a rule when an editor shows it out of context. Ask a teammate to identify which text the team has actually approved. The correct answer at this point is that the principles still need discussion.

### Give the skills distinct jobs

The installation includes nine skills in our selected profile. They are easier to remember in groups. Use the constitution skill when a principle should outlive one feature. Use specify and clarify to describe an outcome and work through its ambiguities. A clarification that changes the first feature can be valuable even if it produces no Java.

Plan and tasks translate that agreement into a technical approach and a sequence of work. Checklist can help examine the requirements themselves. Analyze can compare the resulting documents before implementation. A missing decision about ordering might surface here even if every sentence in each document is individually sensible.

Implement directs work against the tasks. Converge can identify remaining work and append tasks. Because the latter can change a file, inspect the resulting diff and decide whether each addition belongs in the feature. A suggestion to add chronological ordering might be a new request from support. Treating it as an implementation defect would quietly enlarge the agreement.

## 101.6 Make the installation answer a difficult question

Suppose two engineers both report a successful initialization. One installed the skills beside the application. The other initialized the parent directory containing several projects. What evidence would distinguish them before either spends time talking to Claude?

Run the companion check from the original terminal. Read the script first. It uses Git and local files and makes no request to a model.

```powershell
& $check -Project $project -Baseline $source
```

Expect `READY_FOR_CONSTITUTION`, a count of five matching baseline files and nine skill names. The script compares the Git root with the directory you supplied, compares the five files byte for byte with the source, checks the recorded profile and inspects the skill headers. It checks for three expected nonempty files and objects to evidence of an existing feature.

![Find the Git root, compare the baseline and inspect the skill profile before deciding whether existing feature work needs protection.](images/chapter-101/decision.png)

*Figure 101.1 · A diagnostic for an untouched installation.* [Mermaid source](images/chapter-101/decision.mmd)

The comparison has deliberate limits. A change to line endings can fail the byte comparison even when the Java compiler would accept either copy. A skill with the right name can contain incorrect instructions. An extra Java file can be present beside the five expected files. The script says nothing about the identity of a signed-in user. Understanding these limits helps you decide which evidence to collect next.

Try the exercise at the end of the lab in its disposable directory. Add a sentence recommending a Maven wrapper to its copy of `CLAUDE.md`. The build could still succeed, yet the check reports `BASELINE_CHANGED CLAUDE.md`. The important difference is visible to the assistant. Your colleague may spend the next hour trying to run a command that the project never supplied.

If you run the check after starting a feature, expect it to object to the feature directory or local pointer. Preserve your work. This diagnostic answers a question about first installation. It would make a terrible permanent build gate because it would reject the very progress we installed the tool to make.

## 101.7 Give Claude Code a bounded first assignment

Read `CLAUDE.md` once more. It names the build, the test environment, when to seek a decision and how to report work. Contrast that with a possible future requirement that a successful cancellation preserve its original reason. Moving the cancellation rule into a general instruction file would give a reviewer two places to maintain a customer promise. Keep project operating advice here and review behavior with the relevant feature.

Start Claude Code from the project root using your organization's approved account. Review the workspace trust prompt and available permissions. For this first discussion select [Plan mode](https://code.claude.com/docs/en/permission-modes) and ask for inspection only. Later tasks that write a constitution or specification need permission to change files, even though a developer might call the activity planning.

```powershell
Set-Location -LiteralPath $project
claude
```

Give the assistant a question with an answer you already know. This lets you test what it can see before you need to rely on its judgment.

```text
Read CLAUDE.md, pom.xml, the application properties and the installed
speckit-specify skill. Do not edit files, start the server or run a build.
Tell me which Java version the build requests, how to verify it, and what
evidence exists that a buyer can already place an order. Identify the
file supporting each answer. Explain who will create our feature branch.
```

Look for Java 21, Maven verification, the absence of demonstrated order behavior and the need for deliberate branch management in this setup. If the assistant promises that the Git extension will take care of branching, ask it to identify that extension in this installation. The ability to describe an optional hook is different from evidence that the hook is active.

Before leaving the session, inspect the available skill names. If a name is missing, compare the session's working directory with the Git root and reopen the session after installation. Check organization restrictions and whether the skill is available to users. Avoid changing permissions just to make a menu item appear. You have enough local evidence to describe the problem precisely.

### Exercise · Investigate a convincing wrong answer

Suppose the assistant answers the warm-up by saying that a customer can place an order because the project includes Spring Web, JPA and a PostgreSQL driver. Ask your partner to argue the case as strongly as possible. The application has an entry point. It can accept a connection once configured. The project contains the machinery needed to read JSON and to store data. Which observation would you ask for next?

A useful first request is a mapping from an incoming order request to a method. Search the Java sources for the method that would handle it. Then ask for the code that turns a successful write into a response. Finally ask for the test that sends an order and reads the result back. At this checkpoint you can inspect the entire application source without a search tool. There is only the application class.

An experienced developer may object that Spring supports other ways to register routes. That objection is worth taking seriously. A search that finds no controller annotation could miss a functional route or a dependency that contributes endpoints. Our conclusion is deliberately modest. We have no evidence that this application fulfills a buyer's request. We can move forward without pretending to have proved the absence of every possible route.

Now reverse the exercise. Suppose an engineer says the service cannot possibly be started because your terminal has no database password. A colleague may have an isolated database configured in a different launch environment. The statement you can defend concerns your own terminal and this project's expected settings. Write down what you checked, where you checked it and what additional evidence would change your mind.

These two answers make a useful pair for an onboarding interview. The first draws an ambitious conclusion from the presence of dependencies. The second draws an equally ambitious conclusion from an absent setting. A good engineering review narrows both claims until another person can reproduce the observation.

### Commit the installation separately

Exit the session. Review the status listing for newly created local settings or private material. Stage only reviewed project files. The following commands assume the generated directories contain only the intended infrastructure.

```powershell
git status --short --untracked-files=all
git add -- .specify .claude/skills
git diff --cached --stat
git diff --cached
```

Inspect scripts and assistant instructions with the same care you would give a build plugin. If the staged changes are exactly what you intend to share, record the second checkpoint.

```powershell
git commit -m "Install Spec Kit 1.5.1 with Claude skills and PowerShell helpers"
if ($LASTEXITCODE -ne 0) { throw 'Installation commit failed.' }
git log -2 --oneline
git status --short
```

## 101.8 Hand the project to a colleague

Ask your colleague to identify the commit they would examine if Maven stopped resolving the Spring Boot parent. Then ask which commit they would inspect if the specify skill disappeared. A useful history lets them start with different diffs. Give them the two revision identifiers, the verification command and the observation that the baseline ran no behavior tests.

Return to the two identical orders. If someone asks which one came first, you now have a precise answer about the work ahead. The team needs to decide whether chronological ordering matters, what event would define that order and how a customer could identify the intended purchase. The installation settled none of those questions.

**Takeaway.** A good first session leaves the next person able to reproduce the setup and name the decisions still open. In Chapter 102 we will decide which obligations belong to every feature and which answers belong specifically to creating and listing orders.

[← Chapter 100](chapter-100.md) · [Contents](contents.md) · [Chapter 102 →](chapter-102.md)
