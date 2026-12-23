# Chapter 91 · Setting Up a Spring Boot Project with GSD and Claude Code

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVIII · Greenfield Spring Boot Development with GSD

[← Chapter 90](chapter-90.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-91/README.md) · [Chapter 92 →](chapter-92.md)

## 91.1 The first file in the repository

“Could we start again with a clean sheet?”

Meera has been watching the demonstration of OrderFlow. She has seen the reference application refuse a basket, protect the last available item and record a successful purchase. The demonstration settles an argument about the software. It leaves her with another question. If her own team walked into an empty repository on Monday morning, how would they know which of those things to build first?

Ravi opens Spring Initializr. He checks Spring Web, persistence, validation and the PostgreSQL driver. His cursor pauses over the messaging choices. Are they publishing a message to the shipping department in the first delivery? He remembers an event being written somewhere. He also remembers a release decision that left several things on hold. He looks up from the screen.

“Can I leave this one out?”

That is an excellent first question for a greenfield project. A service can record a fact locally without connecting to a broker. It can also appear to offer a complete checkout while the buyer has no way to pay. The choices you make in a generator are cheaper to reverse than a promise to another team. Begin by making room to discuss the promise.

In this part we will build the reservation service again, this time using GSD Core with Claude Code. We will start with a new Git repository, inspect the workflow available to the assistant, and let a product conversation precede the first application change. We will use a second workspace to reproduce the sequence from a supplied plan to a runnable Spring Boot application. Both routes lead to a question about release readiness. You can follow the technical route even if your organization has yet to approve an assistant account.

### What counts as setup?

Think about the last time you helped a colleague install a development tool. You probably asked them to run a version command. It answered, the two of you smiled, and the colleague went back to their desk. An hour later they called to say the project was using a different copy.

Our definition of a successful setup is intentionally local. We want a particular directory under its own Git root. Inside it we want the Claude Code definitions and the GSD runtime that agree with the instructions we are about to follow. We want to know which command will start the project interview and where the resulting documents will go. We also need a Java build environment capable of taking over when the project has earned its first line of code.

By the end of the chapter you should be able to sit down at this machine tomorrow, identify the right workspace without consulting your chat history, and explain why there is no service class in it yet. The first working database exercise arrives in [Chapter 94](chapter-94.md). The next few decisions will determine what that exercise has to establish.

### Order Service workshop · Open the right root

A clerk calls about a receipt for two notebooks priced at EUR 9.99 each. The customer has seen a timeout. Can the clerk find the purchase, cancel it and recover the original receipt without placing a second order? You will answer this question across six chapters. Follow the Order Service workshop in each chapter for the shop case. The existing OrderFlow exercise explores a different risk, overselling stock. Keep separate working directories and databases.

Open the [assembled Order Service](../code/gsd-order-service/README.md) in VS Code. Its root is `code/gsd-order-service` in the extracted book. If hidden directories are filtered, enable them before looking for `.planning`. Follow the [course guide](../code/gsd-order-service/docs/COURSE-MAP.md) for the complete sequence.

- `pom.xml` selects the build. [CLAUDE.md](../code/gsd-order-service/CLAUDE.md) explains the team’s standing rules.
- `.planning/` holds PROJECT.md, REQUIREMENTS.md, ROADMAP.md, STATE.md, config.json and MILESTONES.md.
  - `research/` records alternatives. `codebase/` maps the implementation.
  - `phases/` holds the seven numbered folders with context, research, plans, summaries, verification and user acceptance sheets.
  - `quick/`, `debug/`, `todos/` and `spikes/` keep smaller work visible.
- `src/main/java/com/example/orders/` contains domain, persistence, application, api, api/dto and config.
- `src/main/resources/db/migration/` holds versioned SQL. `src/test/java/com/example/orders/` contains the test suite.
- `docs/` contains the interview, contract and milestone patch. `scripts/` contains independent checks.

For a live build, open an empty Git repository instead. Generate a Java 21 Maven skeleton with Spring Web, validation, Data JPA, Flyway and PostgreSQL. Verify it against an isolated database, inspect the first commit and install the pinned local GSD package described later in this chapter. Keep the assembled solution outside that session. Copying its summaries into the live project can cause a planner to treat unfinished work as complete.

## 91.2 Give each workspace one job

If you came through the BMAD workshops, you already have an OrderFlow project. Leave it alone. It contains decisions from a different route through the problem. You may want to compare the two routes later. That comparison is much more informative when one project has not quietly inherited the other's instructions.

There is another reason for a clean start. In [Chapter 86](chapter-86.md) we showed GSD an existing service and asked what it did under repeated submission. The service was the primary evidence for that investigation. Here a generated controller, a migration or a copied requirements file could turn an open question into an apparent fact. Even an empty table called payments suggests that somebody decided to own payment data.

Use the following names in PowerShell. The book is the extracted folder that contains README.md, book and code. The other locations sit outside it.

| Variable | Purpose | What belongs there today |
| :--- | :--- | :--- |
| `$book` | Source material and laboratories | The unchanged book and companion projects |
| `$live` | Your own GSD and Claude Code work | A fresh Git root and a reviewed local installation |
| `$trial` | A controlled replay of the book's decisions | An unused path until Chapter 92 |
| `$sample` | An optional Spring Initializr experiment | One separate download and its extracted project |

The distinction between the middle two rows will save you considerable effort. A live discussion can produce four phases where our example uses three. It can adopt a different numbering system or notice a constraint we missed. The replay must still know which file represents the second plan of the reservation phase. You can preserve that reproducibility without asking an assistant to reproduce our conversation word for word.

![Choosing a clean Git root and checking the installation prevents an existing application from silently entering greenfield discovery.](images/chapter-91/decision.png)

*Figure 91.1 · A project that already has an owner deserves a different starting conversation.* [Mermaid source](images/chapter-91/decision.mmd)

### Establish the paths before creating anything

Open a PowerShell 7.4 or later terminal at the extracted book root. Use an ordinary account. The following block checks the location and reserves names in your session. It creates no directories. If you have a managed development drive, substitute an approved parent outside any existing repository. Keep the same names in subsequent blocks or carry your choices forward explicitly.

```powershell
$ErrorActionPreference = 'Stop'
$book = (Get-Location).Path
$live = Join-Path $HOME 'orderflow-live'
$trial = Join-Path $HOME 'orderflow-replay'
$sample = Join-Path $HOME 'orderflow-generator'
if (!(Test-Path -LiteralPath "$book/code/chapter-91/preflight.ps1")) {
    throw 'Start in the directory containing the extracted book and code folders'
}
foreach ($path in $live, $trial, $sample) {
    if (Test-Path -LiteralPath $path) { throw "Choose a fresh name for $path" }
    Write-Output "Available $path"
}
```

If a location is occupied, inspect it. You may find a useful attempt from yesterday. Rename the proposed workspace in the session rather than clearing a directory whose contents you have yet to understand. The replay will deliberately refuse to start over an existing project. You can keep several attempts beside one another for comparison.

A variable lives only as long as its shell session. The integrated terminal in a new VS Code window may have a different working directory and none of these variables. Get into the habit of checking both facts before running a block copied from a book. A missing variable that expands into a shorter path can make an otherwise correct command surprisingly confusing.

### A small rehearsal for the review partner

Give another engineer the table without showing them the commands. Ask where they would look for yesterday's roadmap, the known failing implementation, and a fresh skeleton generated with a more recent Spring Boot release. The first answer depends on whether they mean the live team's decisions or the book's reference plan. The known defect belongs to the teaching materials and later to one controlled step of the replay. The recent skeleton belongs in the isolated sample.

If your answer to all three questions is the same directory, separate those responsibilities now. A clean comparison is easiest to arrange while there is still very little to move.

## 91.3 Check the tools that will do the work

We will use Windows, VS Code, Git for Windows, PowerShell 7.4 or later, a Java 21 development kit and Maven 3.9.11. For the local installation you also need Node.js, npm and npx. The workshop in [Chapter 34](chapter-34.md) recorded Node 24.24.0. The live route uses an authorized Claude Code installation with its own account and permissions. Follow the [Claude Code setup instructions](https://code.claude.com/docs/en/setup) for your environment. Review the installed extensions in VS Code before opening a project containing executable tasks.

If you only plan to use the replay, you can study the local installation steps without running them. Check the Java and Maven tools now. You will need them when you reach the foundation. Do not record a successful Claude Code or GSD installation for a machine where you skipped those tests.

```powershell
$PSVersionTable.PSVersion
Get-Command git, java, javac, mvn, code | Select-Object Name, Source
git --version
java -version
javac -version
mvn -version
```

Look at the Java version and Java home printed by Maven. One colleague can have a Java 21 terminal, an older JDK selected in VS Code and a different installation used by Maven. In that situation the editor may happily offer a language feature while the command that will build the application rejects it. Fix the project runtime selection and the terminal environment, reopen the relevant terminal and repeat the checks. Keep the output that describes the actual build.

A runtime capable of starting a JAR does not necessarily provide the development tools required to compile this project. Check for the compiler. In a managed environment the build may also need an approved Maven mirror, proxy and certificate trust configuration. Resolve access through your normal repository setup. Avoid copying credentials into a planning document or turning a certificate failure into an instruction to weaken validation.

For the live route, inspect the commands that resolve in your current terminal. If PowerShell selects an npm script your policy does not permit, use the approved command shim from the installation or consult your workstation administrator. There is no reason to change a machine-wide execution policy to get through this exercise.

```powershell
Get-Command node, npm, npx, claude, bash -All |
    Select-Object Name, CommandType, Source
node --version
npm --version
npx --version
claude --version
bash --version
git config --get user.name
git config --get user.email
```

### Why look for Bash in a PowerShell book?

The commands you enter here use PowerShell. Some of the installed workflow instructions invoke shell helpers written for Bash. If a Windows workstation resolves a Linux subsystem launcher when you meant the Bash supplied by Git for Windows, the helper can see different paths and a different set of tools. The symptom may look like a missing project even when everything is visible in the editor.

Check the path reported by Get-Command. Verify the shell selected by your Claude Code installation using the host's documented configuration. For a simple diagnostic, ask the intended Bash to report its working directory and Node version. It may display a Windows drive using a different spelling. What matters is whether the shell reaches the same files. Do not paste Bash assignments into a PowerShell prompt and treat the result as a failed installation.

```powershell
bash -lc 'pwd && node --version && git --version'
if ($LASTEXITCODE -ne 0) { throw 'Check the selected Bash and its tool paths' }
```

The last two Git queries in the earlier block identify the author for local commits where configured. If you use different identities for different projects, check again in the actual project. The initialization workflow can create planning commits. An unset author or an unavailable signing tool can interrupt the work after the first document has appeared. Diagnose that problem at the Git boundary before asking the assistant to regenerate your requirements.

### The cost of accepting a convenient default

Suppose the workstation offers a new Node release and the project owner wants to use it. There is no need to pretend the recorded version is a universal requirement. Run the preflight and the later plan checks against the proposed combination in a disposable workspace. Compare the observed behavior with the baseline. Record which version you tested. If those checks differ, you can investigate the toolchain before introducing business code.

This is also a good moment to decide what you will keep out of the experiment. Use synthetic orders, invented subjects and an isolated database. An empty repository can still inherit user-level credentials and assistant integrations. Review the environment in which commands will run. A project does not have to contain sensitive files for a process started inside it to have access to sensitive resources.

## 91.4 Create the live Git root

The next commands belong to the live route. Start with the variables established earlier. We will create an empty repository that has no remote and no relationship to the book's Git history. If the parent directory already belongs to another repository, stop and choose a different location.

```powershell
$parent = Split-Path -Parent $live
$outer = & git -C $parent rev-parse --show-toplevel 2>$null
if ($LASTEXITCODE -eq 0) { throw "Parent already inside $outer" }
if (!(Test-Path -LiteralPath $parent -PathType Container)) { throw 'Check the parent path' }
if (Test-Path -LiteralPath $live) { throw 'Use a new destination' }
New-Item -ItemType Directory -Path $live | Out-Null
Set-Location -LiteralPath $live
git init
if ($LASTEXITCODE -ne 0) { throw 'Git initialization failed' }
git rev-parse --show-toplevel
git status --short --branch
Get-ChildItem -Force
```

A failure of the first Git query is expected when the parent is outside a repository. If your PowerShell configuration treats nonzero native exits as exceptions, inspect that query separately and continue only after confirming that Git can read the location and reports no worktree. A permissions problem deserves investigation. Do not assume every unsuccessful query has the same meaning.

Compare the path reported after initialization with your chosen directory. You should see the Git metadata and a branch without any commits. Its default name depends on your Git configuration. The name is immaterial for the local exercises. A repository that already shows tracked Java files, an unrelated remote or yesterday's planning history is the wrong place to proceed.

### Give local tooling a place to live

GSD's local Claude Code installation will write files below .claude. Some can refer to paths on this particular machine. We want to inspect them, and we also want to avoid sending workstation state to a colleague as project source. In this disposable workshop, keep the generated local installation outside the initial set of tracked files. Use a local Git exclusion so another clone is free to make its own decision.

```powershell
$localExclude = Join-Path $live '.git/info/exclude'
Add-Content -LiteralPath $localExclude -Value @('','/.claude/','/target/') -Encoding utf8
git check-ignore -v -- .claude/commands/gsd-new-project.md target/example.txt
if ($LASTEXITCODE -ne 0) { throw 'Review the local excludes' }
```

The slash before each name anchors the pattern to the project root. The planning directory remains eligible for review and version control. A root instruction file called CLAUDE.md also remains eligible. In a real repository you might intentionally track selected team definitions under .claude. Discuss that policy before adopting a blanket exclusion. Locally ignored files still exist and can still influence an assistant. Git's idea of a clean tree is a poor substitute for examining those files.

Meera asks how a colleague will obtain the same installation if the project excludes it. Keep a small setup record with the package name, version, runtime, scope and checks. Reinstall into the colleague's project and compare the results. That practice also exposes assumptions about a previous machine's absolute paths. A copied command file can look perfectly legible while pointing its workflow instructions at a directory that only exists on Ravi's computer.

## 91.5 Install GSD Core in the project

If your team has an older GSD tutorial, you may see a package named get-shit-done-cc or commands with a colon between the prefix and the operation. The [original project](https://github.com/gsd-build/get-shit-done) and [Open GSD's GSD Core](https://github.com/open-gsd/gsd-core) supply useful background. The exercises in this book use the scoped npm package `@opengsd/gsd-core`, version 1.25.0, and the hyphenated command definitions installed for Claude Code. Keep that distribution consistent with Parts VII and VIII.

If you already have a global installation, inspect the command names and locations before continuing. A familiar name in the assistant's command menu does not establish which definition you are about to invoke. For an organizational migration, inventory existing settings, hooks and local instructions, retain a recoverable copy and test the change separately. We have the luxury of a fresh project here.

### Inspect before running

The installer runs code obtained from a package source and can write settings and hooks that affect subsequent sessions. Follow your team's package approval process. Check the registry your npm installation resolves and review the metadata for the exact version. A metadata query can help identify an unexpected package or registry. It cannot tell you whether the implementation is appropriate for your workstation.

```powershell
Set-Location -LiteralPath $live
npm config get registry
npm view '@opengsd/gsd-core@1.25.0' name version repository.url
if ($LASTEXITCODE -ne 0) { throw 'Check approved package access' }
git rev-parse --show-toplevel
```

Once you have checked the source and destination, install into the local project. Review any prompt about additional packages or scope. If the host or installation location differs from what you intended, stop before accepting the selection.

```powershell
npx '@opengsd/gsd-core@1.25.0' --claude --local
if ($LASTEXITCODE -ne 0) { throw 'Inspect the GSD installer output' }
Get-Content ./.claude/gsd-core/VERSION
Get-ChildItem ./.claude -Force
Get-ChildItem ./.claude/commands -Filter 'gsd-*.md' |
    Select-Object -ExpandProperty Name | Sort-Object
Get-ChildItem ./.claude -Filter 'settings*.json' -File | ForEach-Object {
    Get-Content -LiteralPath $_.FullName
}
git status --short --ignored
```

Inspect the settings locally. If they reference a hook, read its target before authorizing the host to run it. Check where it gets its inputs, which files it touches and whether it invokes anything outside the project. Do not paste an entire settings file into a support ticket. The useful parts of a diagnosis are often a path with personal details removed, a version and a single error message.

### Trace the command to the workflow

Find the definition of the new project command. Read its declared objective and the files it expects to use. Then open the new project workflow in the runtime. The command is short enough to recognize quickly. The workflow contains many more choices, including what to do about an existing project or an interrupted initialization.

```powershell
Get-Content ./.claude/commands/gsd-new-project.md
Select-String -Path ./.claude/gsd-core/workflows/new-project.md `
    -Pattern '^## ', 'init_incomplete', 'generate-claude-md' |
    Select-Object LineNumber, Line
```

You can now explain three things that are easy to confuse. The command definition tells the host how to enter a workflow. The workflow guides the conversation, decisions and file operations. The Node helper performs specific operations on project state. Running a query through the helper does not conduct the conversation. Reading the command definition does not create a roadmap. Each component answers a different question when the setup misbehaves.

For example, imagine Claude Code shows the command but reports that its supporting workflow cannot be opened. Check the path recorded in the command definition. Did somebody copy a previous installation into a new directory? Inspect the current working tree and the location the host opened. Reinstall at the intended root after preserving any team customizations. Rewriting an absolute path in one generated file may leave other references pointing to yesterday's project.

## 91.6 Ask the installed helper what it sees

An installer can finish successfully while the project is in an unexpected state. The most valuable check at this point is to ask the installed runtime how it classifies the workspace. Do this before launching the project interview. The following commands use the same local helper whose path appears in the workflow.

```powershell
$tool = Join-Path $live '.claude/gsd-core/bin/gsd-tools.cjs'
Set-Location -LiteralPath $live
node $tool runtime-identity --raw
if ($LASTEXITCODE -ne 0) { throw 'Check the local runtime' }
$raw = node $tool query init.new-project
if ($LASTEXITCODE -ne 0) { throw 'Inspect the initialization query' }
$view = $raw | ConvertFrom-Json
$view | Select-Object project_root, agent_runtime, agents_installed,
    has_git, in_nested_subdir, project_exists, planning_exists,
    has_existing_code, is_brownfield, needs_codebase_map, project_path
```

Read the identity and the project information together. The first should identify the scoped package and 1.25.0. The second should identify this project root and the Claude host. The helper should find Git and the installed agent definitions. It should report no existing project, no planning workspace and no business code to map. Look at the proposed project path. You have learned where the first planning document belongs before the assistant has written a sentence.

The result is a useful classification of the files visible to this version. A detector can miss an unusual build layout or mistake a sample file for working software. Always compare the answer with your own inspection of the folder. The [workstation probe](../code/chapter-91/preflight.ps1) combines a few explicit path checks with the runtime answers. It rejects a root POM or source directory even when a particular detector would overlook it.

```powershell
pwsh -NoProfile -File "$book/code/chapter-91/preflight.ps1" -Project $live
if ($LASTEXITCODE -ne 0) { throw 'Resolve the first failed preflight check' }
```

The two expected messages confirm local GSD Core and Claude definitions, then workspace readiness for greenfield questions. The script assumes the reviewed local installation. It does not authenticate you with Claude Code or establish the provenance of the downloaded package. It deliberately stops working as a readiness check once you begin to initialize the project. A planning folder is evidence of progress at that later stage.

### Rehearse a wrong assumption

What would happen if somebody quietly created a Maven project before handing you the computer? Test one part of that question in the fresh, disposable live directory before discovery. Use a new, empty placeholder as a marker. The following block creates it only when the path is free and removes the marker only if this exercise created it and it is still empty. Do not run it while a colleague or a generator is writing the same folder.

```powershell
$marker = Join-Path $live 'pom.xml'
if (Test-Path -LiteralPath $marker) { throw 'An existing POM needs review' }
$owned = $false
try {
    New-Item -ItemType File -Path $marker | Out-Null
    $owned = $true
    $finding = ''
    try {
        & "$book/code/chapter-91/preflight.ps1" -Project $live
    } catch { $finding = $_.Exception.Message }
    if ($finding -ne 'NOT_FRESH pom.xml') { throw "Unexpected finding $finding" }
    Write-Output 'PASS previous Maven work detected'
} finally {
    if ($owned -and (Get-Item -LiteralPath $marker).Length -eq 0) {
        Remove-Item -LiteralPath $marker
    }
}
& "$book/code/chapter-91/preflight.ps1" -Project $live
```

This experiment establishes a property of our script. Its explicit file check runs before the helper query. It would be inaccurate to report that GSD itself identified a Spring Boot project from an empty file. Keep that distinction in mind when you begin adding your own checks to a framework. A good demonstration names the part of the system responsible for the decision.

## 91.7 Try Spring Initializr without deciding the product

Some teams want a compiling project before the first planning session. There are good reasons for that preference. A short build can expose a missing compiler or an inaccessible dependency repository while the project owner is still available. We can obtain that information in a sibling directory and preserve the clean starting point for the service.

This optional exercise uses [Spring Initializr](https://start.spring.io/). Choose Maven, Java, JAR packaging and Java 21 with an available stable Spring Boot version that supports it. Set the group to `com.example`, the artifact to `orderflow` and the package name to `com.example.orderflow`. Select Spring Web and Validation. You can deliberately leave the database out of this generator experiment. We want to know whether a small generated application builds before introducing a database connection.

Save the archive as orderflow-sample.zip under your Downloads folder, or adjust the source path below. Inspect the source of the archive, the build descriptor and the wrapper configuration before executing build code. We use the installed Maven for consistency with the rest of this part.

```powershell
$download = Join-Path $HOME 'Downloads/orderflow-sample.zip'
if (Test-Path -LiteralPath $sample) { throw 'Use a new sample directory' }
Expand-Archive -LiteralPath $download -DestinationPath $sample
$descriptors = @(Get-ChildItem $sample -Filter pom.xml -Recurse -File)
if ($descriptors.Count -ne 1) { throw 'Inspect the archive layout' }
Get-Content -LiteralPath $descriptors[0].FullName
Get-ChildItem -LiteralPath $sample -Recurse -Force | Select-Object FullName
```

After your review, run the generated build and return to the previous terminal directory even if the build fails.

```powershell
Push-Location -LiteralPath $descriptors[0].Directory.FullName
try {
    mvn clean verify
    if ($LASTEXITCODE -ne 0) { throw 'Inspect the generated project build' }
} finally { Pop-Location }
```

Compare the result with the [reference Maven descriptor](../code/orderflow/completed/pom.xml). The book uses Spring Boot 3.5.7 for a controlled comparison across the workshops. A generator offering a newer major release can produce different dependency names and test imports. Keep that experiment separate. You can choose a supported baseline for a real project after checking its compatibility and advisories.

### Interpret what compiled

If the sample passes, you have evidence that this workstation can build the selected generated project. You have yet to show that a Flyway migration works on PostgreSQL, a failed order rolls back or a buyer cannot read another buyer's order. The reference foundation will add its own migration and database observation. The reservation phase will then add the application behavior.

If the sample fails while resolving its build parent, capture the exact coordinate and repository it tried to reach. If compilation fails because the requested release is unsupported, revisit the JDK Maven reported. If a context test attempts to find a database you never intended to use, inspect the generated dependencies. You can learn more from these three distinct outcomes than from an undifferentiated note saying setup failed.

### Read the gaps in the sample

Make a copy of the following table in your own working notes. For each proposed addition, ask the engineer who wants it to name an observation the team will gain and an operating responsibility that comes with it. One purpose of the generator exercise is to make the cost of choosing a dependency visible.

| Potential addition | A useful observation | A responsibility to discuss |
| :--- | :--- | :--- |
| Flyway and PostgreSQL | A new database can be initialized to the agreed schema | Decide who owns changes to an applied migration |
| Spring Data JPA | The stock operation participates in the intended transaction | Verify the query and lock behavior on the actual database |
| OAuth2 resource server | A request without suitable authentication is refused | Define the accepted issuer, audience and subject |
| Messaging client | A test consumer can receive a particular publication | Own retries, repeated deliveries and recovery after interruption |

The first row teaches a valuable lesson about seemingly technical defaults. If the project relies on a migration to supply a particular uniqueness constraint, a test that lets an ORM invent the schema may succeed on a different structure. Ask a colleague to find the exact point at which a new training database acquires that constraint. Let the question guide your choice of an initialization test.

Now consider the last row. The service only needs to record a creation event in the same transaction as a successful order for the current exercise. A messaging dependency alone could never tell you what to do after a downstream timeout. That is the missing answer Ravi noticed while looking at the generator. We will put the question in the project record instead of guessing the policy in the dependency selection screen.

### When a skeleton is already mandatory

An enterprise platform team may issue an approved skeleton with a build parent, conventions for API errors and predefined deployment files. There is no benefit in deleting those files to make a tool classify the assignment as new. Treat the existing material as evidence about the platform. Inspect its build, record the approved revision and review which decisions it actually settles.

For instance, the skeleton might require a particular library for handling problem details. It still cannot tell you whether the customer should see a stock shortage or an unknown product when the basket contains both. Preserve the platform constraint and carry the business question into discovery. If the codebase is already established, use the onboarding approach from Chapter 86. You can continue the clean workspace exercise separately to learn the difference.

## 91.8 Invite the assistant into the right directory

Open only the live project in VS Code. Read the trust prompt and review any settings you have yet to inspect. Once you are comfortable with the installation, open a terminal in that project and verify the Git root again. Start Claude Code there using your approved account. The command prompt inside Claude Code and the PowerShell prompt serve different purposes.

```powershell
Set-Location -LiteralPath $live
code --new-window .
git rev-parse --show-toplevel
claude
```

Check whether the host offers `/gsd-new-project`. Leave it unsubmitted until the next chapter. If the command is absent, confirm which directory the session opened and whether it began before installation. Start a fresh session after reviewing the installed local definitions. A successful Node query alongside a missing command narrows your investigation to the host and command discovery. Reinstalling Java would have very little bearing on that symptom.

Ask the assistant a small question before giving it the product brief. The manual equivalent is to answer the question from the command file and your own observations.

> Read the local new-project definition and identify the first planning files this workflow expects. Describe what evidence would indicate an existing application. Do not initialize the project, create files, install tools or run the phase workflow. State which facts you could establish from the files alone.

A sound answer distinguishes paths the workflow expects from documents that actually exist. If the assistant says your application already reserves products, ask for the source file inside this project. You have given it no such evidence. A familiar project name can be a surprisingly strong invitation to fill in missing details.

### A practical handover exercise

Ravi finishes the sample build and hands the workstation to Meera. The visible editor contains a Java application class. The terminal's Git query points to orderflow-live. The assistant answers questions about a sample project at a third location. Is the setup ready for a new project interview?

Stop and locate the source of each observation. The editor can show a file opened from outside its workspace. A terminal can change directories after it opens. The assistant may still be attached to an earlier session. Close the unrelated windows, open the intended root, verify the paths and repeat the question in a fresh session. Ask Meera to show you the local definition the assistant will use. The drill is complete when both of you can agree on the project without relying on a window title.

### Leave one decision open on purpose

Imagine the assistant offers to save you time by adding a root CLAUDE.md with a list of Java conventions. Would you accept the offer? Read the initialization workflow first. This version can generate or refresh project instructions as it completes the roadmap. A carefully crafted file written too early could conflict with those instructions or with decisions the team has yet to make.

Write down two candidate conventions outside the project. A good first choice is to require a new migration for a schema change once the earlier version has been applied. A second is to keep generated build output outside source control. Each has an observation a reviewer can make. A vague instruction to follow best practices gives the reviewer very little to inspect. In the next chapter we will decide where these conventions belong and how to keep them consistent with phase decisions.

End the session with a short handover. Record which Git root you checked, the runtime identity, the Java version selected by Maven, any unobserved checks and the exact next operation. Keep this note outside the fresh project until discovery begins. [Chapter 92](chapter-92.md) will supply the opening question. Ravi can leave the messaging option unchecked for now. The team has a much better way to decide whether it belongs.

[← Chapter 90](chapter-90.md) · [Contents](contents.md) · [Chapter 92 →](chapter-92.md)
