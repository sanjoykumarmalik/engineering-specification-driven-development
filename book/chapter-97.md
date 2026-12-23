# Chapter 97 · Setting Up a Spring Boot Project with OpenSpec

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XIX · Greenfield Spring Boot Development with OpenSpec

[← Chapter 96](chapter-96.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-97/README.md) · [Chapter 98 →](chapter-98.md)

## 97.1 The specification that arrived too early

On her first morning with the storefront team, Anika finds a file that appears to answer a difficult question. It says a buyer can place an order, lose the response, submit the same basket again and receive the original order identifier. She forwards the file to a colleague who is about to add a retry button.

Ravi asks her to send the path.

The document is called spec.md. It sits inside a directory named after a proposed change. Somebody had written an excellent description of a feature the team wanted. Nobody had established that the running application could do it. The distinction was visible in the folders above the file. Anika had been reading a single page in a search result.

If you ran the rehearsal in Chapter 90, you know what a second submission can do when there is enough stock. The reference application can create a second purchase. Anika's discovery would have been a particularly expensive way to learn that fact.

We are going to build OrderFlow again, starting in a new repository. Our first task is to give an engineer arriving on a Monday morning a way to distinguish an idea, a proposed obligation, an accepted specification and an observed result. OpenSpec gives us useful places to keep the first three. We must still obtain the fourth from the software.

### The first design decision

The warehouse sells lamps and matching shades. Maya wants to order them together. If a shade is unavailable, she wants the lamp to stay on the shelf for another buyer. She would also like to look up the order if it succeeds. The person designing the web page would like a confirmation number, a useful explanation for a refused purchase and some advice about what to do when no reply arrives.

You could start by typing the name of a controller. Try a smaller exercise first. Imagine that a developer searches the repository for the words “unavailable shade.” Where would you like them to find the behavior that the team currently agrees to support? Where would you like them to find an alternative that someone has proposed? Which file would you open to establish what happened during yesterday's test run?

These questions determine how we will set up the project. They also give us a practical definition of a successful first session. We should be able to identify the repository and the OpenSpec workspace, explain the empty lists that the tool reports, locate the instructions Claude Code would use and describe how a Spring Boot application will fit into the same working tree. The first actual proposal belongs to Chapter 98.

### Three states that are easy to confuse

OpenSpec uses a capability to name a coherent area of behavior. We will use `order-placement` for the ability to submit a whole basket and read the resulting purchase. A change is a bounded piece of work that introduces or revises behavior. Our first change will be `add-order-placement`. The two names are deliberately similar. They have different lifetimes.

| Question | Where to look in this project | What an answer establishes |
| :--- | :--- | :--- |
| What is the team proposing? | `openspec/changes/add-order-placement/specs/order-placement/spec.md` | The proposed difference for this change |
| What does the main specification say? | `openspec/specs/order-placement/spec.md` | The behavior recorded in the main specification on this revision |
| What did a particular build do? | The reviewed tests, their reports and the identity of the tested build | Observations under the conditions actually exercised |

At the end of this chapter neither of the two spec files should exist. A fresh project has no accepted order behavior to inherit. That absence is useful. In Chapter 98 we can introduce the capability explicitly and watch which paths change. In Chapter 99 we can compare the application with the agreement before folding the change into the main specification.

Even an accurate main specification can be ahead of a deployment. A production incident requires the revision and configuration of the running service. The operator may also need to know which clients, feature switches and gateways were involved. Remember Anika when you send a link to a colleague. Give them the path, revision and the question you believe the file answers.

## 97.2 Choose how you will build OrderFlow

You can do this workshop with a live assistant, with a reproducible sequence of local commands or with both. There is just one business problem. The two routes let us separate decisions you make in your own project from observations that another reader can reproduce using the supplied files.

On the live route you initialize Git and OpenSpec yourself. You can work through the product questions with Claude Code or write the change documents manually. You decide what belongs in your application and can compare your decisions with the teaching example. This route is worth taking if you want to know what it feels like to reach agreement with a colleague about a new service.

On the replay route a PowerShell script creates a fresh project, invokes the installed OpenSpec CLI and introduces reviewed artifacts and Java sources at specific checkpoints. You can stop between them and inspect the differences. The script uses the same business rules even when two readers have different assistant accounts. It also gives us a reliable way to reproduce a deliberate reservation defect later.

The replay does no generative work. If its output matches the book exactly, you have learned something about the supplied exercise and your toolchain. You have yet to learn how your assistant handles an ambiguous request. Write down which route you used before you compare results with someone else.

### Give the directories permanent names for the workshop

Open PowerShell 7.4 or later in the extracted book root. You should see the directories book and code beside the README. The following block defines the names used throughout this part. Keep this session open. If you return another day, run the definitions again from the same book root.

```powershell
$ErrorActionPreference = 'Stop'
$book = (Get-Location).Path
$tools = Join-Path $HOME 'orderflow-os-tools'
$live = Join-Path $HOME 'orderflow-os-live'
$trial = Join-Path $HOME 'orderflow-os-replay'
$sample = Join-Path $HOME 'orderflow-os-sample'
$runner = Join-Path $book 'code/openspec-orderflow/replay.ps1'
$probe = Join-Path $book 'code/chapter-97/preflight.ps1'
foreach ($file in $runner,$probe) {
    if (!(Test-Path -LiteralPath $file -PathType Leaf)) { throw "Missing $file" }
}
$book,$tools,$live,$trial,$sample
```

If your home directory contains an existing repository or your organization provides an approved development volume, choose a suitable parent for the four work areas. Keep them outside the book and outside one another. Adapt the variable definitions once. A path containing a space is fine when you pass it as a single argument. Avoid opening a common parent directory as the project in your editor.

| Variable | Owner | What belongs there |
| :--- | :--- | :--- |
| `$book` | Reader | The unmodified reference material and chapter scripts |
| `$tools` | Toolchain maintainer | The pinned npm installation and its lockfile |
| `$live` | Your project team | Your own OpenSpec work and, later, your Java implementation |
| `$trial` | The replay runner | A fresh project at a known step |
| `$sample` | Optional investigation | A disposable Spring Initializr experiment |

Anika asks why we need a tools directory when npm can install a command globally. Imagine a second assignment arriving tomorrow with a project pinned to another release. Both projects should remain usable without a change to a workstation default. A separate installation also keeps package metadata from making an otherwise empty Java repository look like a Node application.

There is a second benefit. When a colleague asks which executable produced the configuration, you can answer with a path and an installed version. That becomes important when Claude Code and your PowerShell terminal appear to disagree. Each process resolves commands using its own environment, and a terminal that has been open since yesterday can retain an older search path.

## 97.3 Establish a working toolchain

For the Windows workshop use Git for Windows, VS Code, a Java 21 development kit, Maven 3.9.11, Node.js 24 with npm and PowerShell 7.4 or later. The live assistant exercises assume an approved Claude Code installation and access to your chosen account. The local replay and CLI inspections do not require a model session. If you need a general workstation checklist, begin with [Appendix A](appendices/appendix-a.md).

We will install the npm distribution of OpenSpec 2.4.1. Its package metadata declares a minimum Node version of 22.20.0. We use Node 24 to match the other OpenSpec exercises in the book. Take a moment to check the runtime that will actually execute the installation.

```powershell
$PSVersionTable.PSVersion
Get-Command git,java,javac,mvn,node,npm.cmd,code |
    Select-Object Name, Source
git --version
java -version
javac -version
mvn -v
node --version
npm.cmd --version
Get-Command openspec -All -ErrorAction SilentlyContinue |
    Select-Object Name, Source
```

The last query may return nothing. That is entirely reasonable on a new machine. If it finds several candidates, keep the paths for later comparison. The commands before it should identify working tools. Read the output rather than treating the final status of a series of native programs as the result of every command in the block.

### Resolve mismatches before they become project problems

Compare the JDK printed by Maven with the one selected in your editor. A machine can run the Java command successfully while Maven uses a different installation through its environment settings. A missing compiler can remain invisible until the first build. If your editor and Maven disagree, run a command-line build in an isolated project, inspect the exact failure and correct the toolchain before asking an assistant to rewrite the POM.

Check Git's configured author identity before the first commit. Follow your team's normal identity and signing policy. The replay initializes Git without creating a commit. A live project can eventually contain commits you and your colleagues intend to keep. Those choices deserve your attention before a tool offers to make a commit on your behalf.

For the live route, check the shell that Claude Code will use for project tools. The installed OpenSpec instructions include commands that run in a shell. PowerShell can locate a Windows launcher that a different shell cannot find. We will test that distinction after installation. If your team permits only the local replay, you can leave the assistant checks for a later session.

### Install the exact workshop release

Review the [OpenSpec project](https://github.com/Fission-AI/OpenSpec) and the package source your organization approves. An npm installation can download and execute code. Use a suitable account and registry. The following commands use npm.cmd on Windows to select the Windows command launcher explicitly. If the tools directory already exists, inspect it before deciding whether to reuse it.

```powershell
if (Test-Path -LiteralPath $tools) { throw 'Choose a fresh tools directory' }
New-Item -ItemType Directory -Path $tools | Out-Null
Push-Location -LiteralPath $tools
try {
    npm.cmd init -y
    if ($LASTEXITCODE) { throw 'Cannot initialize the tools directory' }
    npm.cmd config get registry
    if ($LASTEXITCODE) { throw 'Cannot read the npm registry' }
    npm.cmd view '@fission-ai/openspec@2.4.1' name version engines repository.url
    if ($LASTEXITCODE) { throw 'Check the approved package source' }
} finally { Pop-Location }
```

Pause here. The command that reads package information gives you a chance to notice a misspelled name or an unexpected source. It cannot assess the contents of a dependency for you. Follow your normal package review procedure. Once the source and release are acceptable, install them.

```powershell
Push-Location -LiteralPath $tools
try {
    npm.cmd install --save-exact '@fission-ai/openspec@2.4.1'
    if ($LASTEXITCODE) { throw 'OpenSpec installation failed' }
    npm.cmd ls '@fission-ai/openspec' --depth=0
    if ($LASTEXITCODE) { throw 'Inspect the installed package tree' }
    Get-Item ./package.json,./package-lock.json
} finally { Pop-Location }
```

The exact release in the package manifest identifies the top-level dependency. The lockfile records the resolved dependency tree. For a team installation, retain the approved pair together and use the team's clean installation process to reproduce it. Copying an existing node_modules directory from a colleague's laptop can give you different platform launchers and an unrecorded history of local changes.

### Give children of this terminal the same executable

Run this block now and when reopening a later session. The process-scoped path change lasts for the current PowerShell session and is inherited by processes you start from it. It leaves your permanent workstation search path alone.

```powershell
$bin = Join-Path $tools 'node_modules/.bin'
$cli = (Resolve-Path -LiteralPath "$bin/openspec.cmd").Path
$env:OPENSPEC_TELEMETRY = '0'
$env:Path = $bin + [IO.Path]::PathSeparator + $env:Path
$installed = & $cli --version
if ($LASTEXITCODE -or $installed.Trim() -ne '2.4.1') {
    throw 'Expected OpenSpec 2.4.1'
}
& $cli init --help
if ($LASTEXITCODE) { throw 'Cannot inspect the init command' }
Get-Command openspec.cmd -All | Select-Object Source
```

The ampersand tells PowerShell to invoke the path in the variable. This avoids guessing which global package, shell alias or earlier launcher a short command might select. The environment setting disables OpenSpec telemetry for this exercise. Review the data-handling policies of any separate assistant or package registry independently.

An existing VS Code window may keep the environment with which it started. If a command works in this session but fails in its integrated terminal, repeat the version probe there. Compare paths in both places. Avoid installing another copy while you are still trying to identify the one that worked.

## 97.4 Create a project that owns its own decisions

If you are following only the replay, skip to the replay block further down this section. For a live project, create an empty directory outside any existing Git worktree. This short probe examines the parent directory before writing the new project. If Git reports an enclosing worktree, choose another location. Check an unexpected Git error separately before proceeding.

```powershell
$parent = Split-Path $live -Parent
git -C $parent rev-parse --show-toplevel 2>$null
if ($LASTEXITCODE -eq 0) { throw 'Choose a location outside this Git worktree' }
if (Test-Path -LiteralPath $live) { throw 'Preserve the existing project' }
New-Item -ItemType Directory -Path $live | Out-Null
Push-Location -LiteralPath $live
try {
    git init
    if ($LASTEXITCODE) { throw 'Could not create the live Git repository' }
    git rev-parse --show-toplevel
    git status --short --branch
    Get-ChildItem -Force
} finally { Pop-Location }
```

An empty Git repository still has a history to begin and a root to identify. In this workshop Git and OpenSpec should agree on the project directory. That agreement is a deliberate simplification. An organization may keep many applications in a single repository or use a separate store for specifications. We will avoid those additional choices until we can explain one local service clearly.

### Initialize the live project

Read the command before you run it. The dot selects the current directory. The block changes directory temporarily because an accidental invocation at the root of the book would install project instructions in the wrong place. If the installer asks about a previous installation or offers to replace work, stop and inspect the directory you selected.

```powershell
Push-Location -LiteralPath $live
try {
    & $cli init --scope project --profile core --tools claude --no-animation .
    if ($LASTEXITCODE) { throw 'Inspect the OpenSpec installation output' }
    git status --short --untracked-files=all
    Get-Content ./openspec/config.yaml
} finally { Pop-Location }
```

The scope selects project-level skills. The profile asks for the core set, avoiding a surprise from a customized profile on the machine. The tool choice requests the Claude Code integration. The last switch makes console output easier to capture. Some workstations have an older installation or a separate user-level skill with a similar name. Choosing the project scope for this installation does not remove such material.

In the generated configuration, look for `schema: spec-driven` and `skillsScope: project`. The former names the workflow schema the project starts with. The latter records where the skills belong. A colleague sometimes calls the schema “the database schema” during a Spring workshop. Change the subject gently by asking which file creates the stock table. OpenSpec's schema organizes authoring. A Flyway migration will create the table.

### Initialize the replay

Use this block if you are following the replay alongside the live project or on its own. The script creates the destination. If you already created it by hand, give the variable another fresh name. Protect any previous work and record the new path for the remaining chapters.

```powershell
pwsh -NoProfile -File $runner -Cli $cli -Destination $trial -Step Init
if ($LASTEXITCODE) { throw 'Read the first failed initialization check' }
git -C $trial status --short --untracked-files=all
Get-Content -LiteralPath "$trial/openspec/config.yaml"
```

Read the [replay guide](../code/openspec-orderflow/README.md) and [runner](../code/openspec-orderflow/replay.ps1) before proceeding. The runner owns the trial. In particular, leave the generated configuration and review artifacts as they are. Put your notes outside it. Use the live directory or a separate experiment for anything you want to edit.

The project now has a place for accepted specifications and a place for changes. Empty directories can be visible on disk and absent from Git's list of untracked files. A later clone of your live project may need the documented initialization procedure to reconstruct the working environment. Check the visible files and the actual behavior of the CLI before drawing conclusions from Git status.

## 97.5 Ask the tool which project it can see

Here is where Anika's experience becomes especially useful. Suppose you have two terminals, one in the live project and one in the replay. Both use the correct version of the CLI. Both show empty lists. If you record only the counts, tomorrow you will have no idea which project the observation belongs to.

Choose one directory that you initialized. The next block uses the trial. Substitute `$live` for `$trial` on the first line if you selected only the live project. If you initialized both, repeat the experiment for the other directory and compare the reported roots.

```powershell
$inspect = $trial
Push-Location -LiteralPath $inspect
try {
    git rev-parse --show-toplevel
    if ($LASTEXITCODE) { throw 'Cannot locate Git root' }
    $active = & $cli list --json
    if ($LASTEXITCODE) { throw 'Inspect the change listing failure' }
    $current = & $cli list --specs --json
    if ($LASTEXITCODE) { throw 'Inspect the specification listing failure' }
    $active | ConvertFrom-Json | ConvertTo-Json -Depth 6
    $current | ConvertFrom-Json | ConvertTo-Json -Depth 6
    & $cli schemas --json
    if ($LASTEXITCODE) { throw 'Cannot inspect available schemas' }
} finally { Pop-Location }
```

The change list should contain an empty changes array. The specification list should contain an empty specs array. In this release the root object reports the resolved project path. For our local arrangement its source should be nearest. Compare the path with the value returned by Git, allowing for ordinary Windows path separators. Inspect the actual directory if you see a mismatch.

Read the schema listing as a separate result. Find the packaged spec-driven entry and the artifact identifiers proposal, specs, design and tasks. Their presence means you can locate the authoring instructions for this workflow. It does not mean you have produced a proposal, settled a design or implemented a requirement. The first change will give these names content.

### Inspect what Claude Code can read

Look under .agents and .claude in the initialized project. On the recorded installation the same OpenSpec skills were visible in both places. The Claude entries on the test machine linked to the shared definitions. A Windows workstation may present the files differently. Check what each path resolves to before deciding whether anything is missing.

```powershell
Get-ChildItem -LiteralPath "$inspect/.claude/skills" -Force |
    Select-Object Name, LinkType, Target
Get-Content -LiteralPath "$inspect/.claude/skills/openspec-propose/SKILL.md" -TotalCount 26
Get-Content -LiteralPath "$inspect/.claude/skills/openspec-apply-change/SKILL.md" -TotalCount 22
```

Read the first paragraphs of the proposal skill. At this version the skill directs the assistant to create the planning material and stop before implementation. This is an excellent point at which to bring in the warehouse supervisor. If the assistant has already written a controller by the time she sees the proposal, a decision about customer behavior may have become an argument about throwing away code.

The core profile also provides exploration, change updates, synchronization and archiving. You may encounter examples written for a different release or profile. If you cannot find a workflow named in a tutorial, inspect what was installed before typing an alternative from memory. We will rely on the CLI for reproducible checks and keep the live assistant steps visible as separate choices.

### Run a deliberately narrow diagnostic

The [preflight script](../code/chapter-97/preflight.ps1) checks the conditions expected at this particular moment. Use it before anyone starts the proposal. It compares the seven pairs of skill files, checks the literal workshop settings in the generated configuration and reads the two lists and the packaged schema. Inspect the script if you have a different organizational installation.

```powershell
pwsh -NoProfile -File $probe -Cli $cli -Project $inspect
if ($LASTEXITCODE) { throw 'Resolve the reported setup difference' }
```

The expected positive result contains two lines.

```text
PASS local tool, Git root and seven skill pairs
PASS local root, empty lists and packaged spec-driven schema
```

This is a teaching diagnostic for a fresh project. It intentionally rejects a root containing an existing Maven build or an active proposal. It also expects the configuration spelling used by the pinned installer. A team that quotes a value in YAML could have a perfectly usable project and fail this check. Read the reason before changing a valid project merely to satisfy the exercise.

![A mismatched Git root or CLI root calls for investigation. Existing behavior must be preserved. Only an empty agreed workspace proceeds to the interview.](images/chapter-97/decision.png)

*Figure 97.1 · Work out which project you are looking at before diagnosing what it contains.* [Mermaid source](images/chapter-97/decision.mmd)

### Exercise · Make a good diagnostic fail

When Chapter 98 introduces the change, run the same preflight again in that workspace. Expect the second part to stop with WORK_ALREADY_PRESENT. What changed? You installed no new package, used the same Git root and kept the same configuration. The directory now contains a decision in progress.

Imagine putting this diagnostic in a mandatory build job that ran throughout the project. Its first useful change would break the build. A check designed to establish the starting condition can become harmful if it outlives that condition. Write “before first change” beside the command in your team notes. Later stages need a different question about which artifacts exist and whether they agree.

## 97.6 Prepare the Spring Boot build without preempting the proposal

The project window still contains no Java sources. That can feel uncomfortable in a Spring Boot workshop. Use the time to settle a practical issue that often interrupts the first implementation session. Can your workstation build a minimal service with a Java 21 toolchain, and do you understand what the actual OrderFlow build will add?

If the answer is already yes, inspect the [reference POM](../code/orderflow/completed/pom.xml) and continue with the mapping below. If you would like to exercise Spring Initializr, use the separate sample directory. Neither the sample nor its build files belong in the two OpenSpec projects.

### An optional generator experiment

At [Spring Initializr](https://start.spring.io/) choose Maven, Java, JAR packaging and Java 21. Select a stable Boot version compatible with that JDK. Specify group com.example, artifact orderflow and package com.example.orderflow. Choose Spring Web and Validation for this small experiment. Save the generated archive to the path you select in the following block. Keep it separate from earlier downloads.

```powershell
if (Test-Path -LiteralPath $sample) { throw 'Choose a new sample directory' }
New-Item -ItemType Directory -Path $sample | Out-Null
$archive = Join-Path $sample 'orderflow.zip'
Write-Output $archive
```

After saving the download, expand the archive and locate its project root. Review the build configuration and wrapper before running them. If the selected release differs from the book, note the version in your workstation record. The generated experiment answers a toolchain question and does not set the dependency versions for the reference project.

```powershell
$expanded = Join-Path $sample 'generated'
Expand-Archive -LiteralPath $archive -DestinationPath $expanded
$matchesFound = @(Get-ChildItem $expanded -Recurse -File -Filter 'pom.xml')
if ($matchesFound.Count -ne 1) { throw 'Check the generated project layout' }
$project = $matchesFound[0].Directory.FullName
Get-Content "$project/pom.xml"
Get-ChildItem "$project/src" -File -Recurse | Select-Object FullName
```

Use the same approved Maven installation that will build OrderFlow. If the generator selected a release outside your supported toolchain, select a suitable release or end the optional experiment. Treat any dependency or plugin download as part of the environment check.

```powershell
Push-Location -LiteralPath $project
try {
    mvn clean verify
    if ($LASTEXITCODE) { throw 'Preserve the generator output for diagnosis' }
    Get-ChildItem ./target/surefire-reports -File -Filter '*.txt' | Get-Content
} finally { Pop-Location }
```

Read the generated application test. How many of its assertions could distinguish a reserved lamp from an available one? Loading an application context can confirm a great deal about your installation and almost nothing about that particular sale. This distinction will help you interpret the first failure in the richer service.

### Connect each application choice to a promise

The supplied project uses Spring Boot 3.5.7 and a PostgreSQL 16 test environment. Its purpose is to give you a fixed application against which you can compare several development methods. Treat those pins as workshop inputs. Review your organization's supported versions before adopting the example elsewhere.

| What Maya needs | What the project will introduce | What to ask during review |
| :--- | :--- | :--- |
| A useful refusal when the basket is invalid | Spring Web and request validation | Can the service reject an invalid quantity before touching stock? |
| A whole purchase or an intact shelf | A transactional service, JPA stock locking and JDBC writes | What happens if the last write fails? |
| A database whose rules are repeatable | PostgreSQL and a versioned Flyway migration | Will a new environment receive the same constraints? |
| A purchase visible only to its buyer | Spring Security resource server and a scoped lookup | What will another authenticated buyer see? |
| A record for later fulfillment | A local creation event in the purchase transaction | Which observation would establish actual delivery? |

Return to the first row. The client sends a basket with one quantity expressed as a decimal. Should the service reject it even if a library could convert it into a whole number? A dependency called Validation cannot answer that. Discuss the input contract, then ask which example will demonstrate the decision. Choosing a library has given the team a place to implement the answer.

Now read the final row. Anika suggests adding a messaging dependency while the team has the POM open. Ask her who will accept the message, how they recognize a repeat and which failure the buyer should see if the broker is unavailable. Those questions lead to a valuable design discussion. The first service commits an outbox record locally. The example deliberately leaves transport and consumption for a separate agreement.

## 97.7 Start a conversation without starting the change

If you are using Claude Code, return to the live project. Open that directory alone in VS Code. Inspect project instructions and any settings that affect what a session can read, execute or send to external services. Keep the book, the worked example and the optional generator experiment outside this window. A narrow working directory helps you see which materials influenced the discussion. It does not by itself enforce an access policy.

```powershell
Push-Location -LiteralPath $live
try {
    code --new-window .
    if ($LASTEXITCODE) { throw 'Open the live directory manually in VS Code' }
    Get-Command claude | Select-Object Name, Source
    claude --version
    if ($LASTEXITCODE) { throw 'Review the Claude Code installation' }
} finally { Pop-Location }
```

If your approved environment uses Git Bash, check command resolution in that shell too. A fresh terminal with the default environment may need the same tools directory added to its session path. Run the following check from your configured PowerShell session. Quoting the shell command prevents PowerShell from interpreting its contents.

```powershell
Push-Location -LiteralPath $live
try {
    bash -c 'pwd && command -v openspec && openspec --version'
    if ($LASTEXITCODE) { throw 'Inspect the shell and its command path' }
} finally { Pop-Location }
```

Read the printed location. A Windows machine can have more than one executable named bash. Confirm that you are inspecting the shell used for the project and that the launcher leads to the intended tools directory. If you use a different shell, ask it the same questions through its own command lookup. Avoid changing a globally shared installation just to silence a mismatch in one terminal.

After reviewing the workspace, start your authorized Claude Code session from the live directory. Keep the initial request small. You want evidence that the assistant understands which workspace it sees before it begins to propose anything.

```powershell
Push-Location -LiteralPath $live
try {
    claude
} finally { Pop-Location }
```

Use the following request inside the session. You can also give it to a colleague who is reviewing the setup manually.

> Inspect the local OpenSpec configuration and the installed proposal instructions. Tell me which workflow this project uses, where a proposed capability would appear and where its accepted specification would live. Describe what you can establish about order placement today. Identify any assumptions you had to make. Leave all files unchanged and stop before starting a change.

A useful answer can cite the configuration and the installed instructions. It should distinguish a proposed file from a main specification. If it describes a functioning order endpoint, ask which project file established that fact. Perhaps the assistant inferred a conventional endpoint from the phrase “order placement.” Perhaps it was given context from another directory. Either way, your first review has uncovered a claim that needs evidence.

### Read the working tree after the conversation

Run the following checks from PowerShell when the session ends. Compare the file list with the one you recorded after initialization. A new session may leave local settings or other state. Review the actual changes before deciding what to preserve. A read-only request to an assistant is an instruction to inspect, and its outcome still deserves a check.

```powershell
git -C $live status --short --untracked-files=all
if ($LASTEXITCODE) { throw 'Cannot inspect the working tree' }
pwsh -NoProfile -File $probe -Cli $cli -Project $live
if ($LASTEXITCODE) { throw 'Investigate the changed starting condition' }
```

If all you have done is inspect the installation, the preflight should still pass. Remember that it checks selected paths and fields. It cannot detect every addition or tell you whether the skill text was sensible. Matching skill files in two locations can even refer to the same underlying file. Review what those files ask the assistant to do.

## 97.8 Give the next person a starting point

Before handing over the keyboard, write a short setup record outside the replay. Include the project root, the selected route, the OpenSpec executable and version, the schema source, the two list results and the Java version Maven reported. If you ran the optional Spring project, identify its separate location. If you skipped the assistant session, say so. A colleague should be able to reproduce the observations without inheriting your shell history.

Try the handover by switching roles. Give the next developer the following three statements and ask which ones the team can defend today.

1. OpenSpec can locate the project, and the core proposal instructions are available in the expected directory.
2. The service reserves stock for a complete basket.
3. The customer may safely submit a second order after a lost confirmation.

The first statement has a direct local check. The second describes the behavior we intend to specify. The third would give the storefront permission to take a risk that the team has yet to address. Anika now knows which question to ask before forwarding a document. Where does this claim live, and what has actually happened to it?

### A final rehearsal before the interview

Ask the warehouse supervisor to draw two boxes on a sheet of paper. In one box write what she expects to find on the shelf after a failed purchase. In the other write what she expects to see on the customer’s screen. Give her the case of a lamp in stock and a matching shade with none available. Let the storefront developer write an answer independently.

You may discover that both agree about the shelf but disagree about the message. One expects a list of every unavailable item. The other expects the first item that prevented the purchase. Each can explain why a buyer would find that response helpful. Preserve both answers. A disagreement discovered before the first change is a useful result of setup.

Leave the replay at Init. Keep the live project free of proposals until the interview starts. In [Chapter 98](chapter-98.md) we will turn those two boxes into an OpenSpec change and discover just how much engineering can hide behind the word “first.”

[← Chapter 96](chapter-96.md) · [Contents](contents.md) · [Chapter 98 →](chapter-98.md)
