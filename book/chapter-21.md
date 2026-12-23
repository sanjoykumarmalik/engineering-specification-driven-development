# Chapter 21 · BMAD Method Architecture and Installation

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part V · BMAD Method

[← Chapter 20](chapter-20.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-21/README.md) · [Chapter 22 →](chapter-22.md)

## 21.1 The two laptops

Meera types `/bmad` and gets help. Ravi opens the same repository, types the same command, and gets nothing. Both remember watching the installer finish. Before either developer repeats the installation, ask them to show you the directory where they started Claude Code.

On Meera's laptop the skills live inside the project. Ravi installed a copy in a different checkout. Their Git histories agree. Their working environments differ.

This chapter takes the first step toward a repeatable BMAD workshop. You will locate the installed instructions, identify the project answers they depend on, and run a small diagnostic. Keep a record of which layer you actually observed. That habit will save you hours when you start customizing the method.

### What you are installing

In the version used here, BMAD packages guidance and workflows as skills. Core Tools provides shared capabilities. Method adds roles and workflows for planning and delivery. Claude Code discovers instructions and mediates access to local tools. A Java process outside that conversation will decide whether the example behavior matches the case table.

Those responsibilities explain a common surprise. You can read a perfectly good product manager skill on disk while the current host session cannot invoke it. You can also invoke a skill while the project still lacks the answers needed to run it well.

![A file check, a configured project and a successful invocation establish different facts.](images/chapter-21/decision.png)

*Figure 21.1 · A file check, a configured project and a successful invocation establish different facts.* [Mermaid source](images/chapter-21/decision.mmd)

## 21.2 Build a disposable workshop

Use a new local folder with no customer data. The installation downloads executable tooling. Review the [installation guide](https://docs.bmad-method.org/start/install-bmad/) and use a trusted package source. These commands assume Git, Node with npm and npx, uv, Claude Code and JDK 21 are available on your PowerShell path. The [version record](../code/chapter-21/specifications/version-record.md) lists the versions exercised for this edition. Begin in the extracted repository root.

```powershell
$book = (Get-Location).Path
$desk = Join-Path $HOME 'north-desk-bmad'
if (Test-Path $desk) { throw 'Select a fresh workshop directory' }
New-Item -ItemType Directory -Path $desk | Out-Null
Set-Location $desk
git init
git --version
node --version
npm --version
uv --version
claude --version
javac -version
npx bmad-method@7.2.1 install -m method -t claude-code --copy --no-telemetry -y
if ($LASTEXITCODE -ne 0) { throw 'Inspect installer output before continuing' }
git status --short
claude
```

In Claude Code enter `/bmad setup`. Choose a single repository for the exercise. Leave the design-system path empty. Record your project name, language and output choices. Review the requested operations before allowing them. Once setup ends, exit the host and run the following in the same PowerShell session.

```powershell
& "$book\code\chapter-21\scripts\inspect.ps1" -Project $desk
$LASTEXITCODE
Get-Content .\_bmad\config.toml
Get-ChildItem .\.claude\skills -Directory | Select-Object Name
```

The [probe](../code/chapter-21/scripts/inspect.ps1) checks twelve paths for the project-local copy layout. Compare your output with the [observed inventory](../code/chapter-21/expected-output/installation.txt). Read the project configuration locally before sharing any part of it. A valid installation using another layout could fail this probe.

### Read one skill from the inside

Open `.claude/skills/bmad-agent-pm/SKILL.md`. Find the instructions for resolving the active agent. Compare them with `.claude/skills/bmad-build/SKILL.md`. One question concerns the role and its instructions. The other concerns the steps of a workflow. In this snapshot you can examine both without asking a model to implement anything.

```powershell
$project = (Get-Location).Path
uv run _bmad/scripts/resolve_customization.py --project-root $project --skill "$project/.claude/skills/bmad-agent-pm" --key agent --key workflow
uv run --no-cache _bmad/scripts/render_skill.py --project-root $project --skill "$project/.claude/skills/bmad-build" --require-version 2
```

Treat these as diagnostics for the checked snapshot. A future release can change its helper scripts. Read the installed entry point before reusing the command. A rendered workflow lets you inspect what will guide the conversation. Only a host session can show how the assistant interprets it.

### When the installer fails

The network clone in the preparation environment failed certificate validation. We used an upstream archive at the recorded revision to exercise both modules and initialization separately. Keep certificate checks enabled. If your organization requires a proxy or an approved mirror, resolve that with the environment owner before resuming. The Java exercise below remains available offline.

Pinning an installer package identifies the CLI. If that CLI retrieves modules separately, recording the source revision also matters. Save the resolved module inventory with your first passing example. It gives the next developer something concrete to compare after an upgrade.

### A support call that can be reproduced

Ravi's second attempt gets further. The terminal shows the PM skill and a configuration file. The host recognizes the command. The answers still mention another project's conventions. Reinstalling the package would discard useful clues.

Ask Ravi to record the active folder, the local skill path, the project configuration path and any team or personal settings that apply. Compare the following observations before launching another session.

```powershell
Get-Location
git rev-parse --show-toplevel
Resolve-Path .\.claude\skills\bmad-agent-pm\SKILL.md
Resolve-Path .\_bmad\config.toml
Get-ChildItem .\_bmad\custom -Force | Select-Object Name
```

A project root and a Git root may differ in a larger workspace. For this one-repository exercise, an unexpected difference is worth investigating. Inspect the resolved PM configuration using the earlier command. If the unexpected convention appears there, trace it to its source. If it does not, inspect the instructions loaded by the host and the inputs provided in the current conversation.

Finally start a fresh session with the same project and one fixed question. Record the observed output separately from your explanation of it. If the issue disappears, you have narrowed the investigation. You have yet to establish whether prior conversation context, a changed file or a different active project caused the discrepancy.

A good support record lets the next maintainer repeat the observations without access to the original chat. Exclude credentials, personal paths and customer data from any shared copy.

## 21.3 Lab · Diagnose a partial installation

Open `code/chapter-21` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-21/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Space-separated observations from a hypothetical installation. The decision tree is a teaching checklist for this two-module workshop. It does not query BMAD or replace its status command.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | empty | MISSING_CORE | Clean repository |
| C02 | core | MISSING_METHOD | Partial installation |
| C03 | core method | SETUP | Copied skills alone |
| C04 | core method mixed config scripts visible | CHECK_SCOPE | Investigate competing roots |
| C05 | core method config | REPAIR | No scripts |
| C06 | core method config scripts | RELOAD | Session cannot see skills |
| C07 | core method config scripts visible | PROBE | Try the controlled task |
| C08 | core method scripts visible | SETUP | Missing project answers |

### Review with Claude Code

> List the observations in C08 and identify the first missing prerequisite. Describe which files you would inspect. Do not install software, change configuration or invoke a workflow.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-21/starter/Readiness.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected SETUP, saw REPAIR
PASS C04
PASS C05
PASS C06
PASS C07
FAIL C08 expected SETUP, saw PROBE
Cases = 8, failures = 2
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

C08 is a useful trap. A host can see instructions while the project answers are missing. Restore the configuration check after the scope check and before inspecting shared scripts. In C03 both configuration and scripts are absent. Setup is the first useful action because it may create both.

### Verify the change

Edit only `work/Readiness.java` for the repair. Leave the approved cases and [runner](../code/chapter-21/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-21/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class Readiness {
    public static String run(String input) {
        var state = new HashSet<>(List.of(input.split(" ")));
        if (!state.contains("core")) return "MISSING_CORE";
        if (!state.contains("method")) return "MISSING_METHOD";
        if (state.contains("mixed")) return "CHECK_SCOPE";
        if (!state.contains("config")) return "SETUP";
        if (!state.contains("scripts")) return "REPAIR";
        if (!state.contains("visible")) return "RELOAD";
        return "PROBE";
    }
}
```

### Additional experiment · Do old shared files make a new checkout ready?

A developer restores the shared scripts from a cache. Another starts a host session that already displays the commands. Neither action supplies the missing project answers. We can vary both observations independently while holding the configuration absent.

The second assertion adds the mixed-scope warning. Resolving the active project comes first because running setup against the wrong directory would compound the error. The final assertion adds the configuration alone so that we can check the next diagnostic.

This ordering is a local support decision. If your team uses a different installation topology, record its expected paths and replace the observations deliberately. Do not treat a green checklist as evidence of the model's ability to finish a story.

Run [the experiment](../code/chapter-21/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for core method
Expected SETUP, saw REPAIR
Checks = 12, failures = 4
```

**Reference observation**

```text
Checks = 12, failures = 0
```

The [PowerShell runner](../code/chapter-21/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Readiness.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String scripts : List.of("", " scripts")) {
            for (String visible : List.of("", " visible")) {
                String state = "core method" + scripts + visible;
                expect(state, "SETUP");
                expect(state + " mixed", "CHECK_SCOPE");
                String next = scripts.isEmpty() ? "REPAIR"
                        : visible.isEmpty() ? "RELOAD" : "PROBE";
                expect(state + " config", next);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 21.4 A five-minute acceptance exercise

Reopen Claude Code at the workshop root. Invoke `/bmad` and ask which installed capability would help describe an existing codebase. Ask for a local path and a short explanation. Open the named file. Record whether discovery, resolution and the answer all succeeded. Do not score the answer on how confident it sounds.

**Question.** A teammate copies only `.claude/skills` to a clean checkout. What evidence has transferred?

**Answer.** You can compare skill files. You still need to establish the active project answers, shared scripts, host discovery and permissions. If a global copy also exists, identify the active source before diagnosing a disagreement.

**Question.** Is it safe to edit a copied upstream skill as your first customization?

**Answer.** You can experiment in a throwaway checkout. For a maintained project, first identify the supported customization mechanism and test the resolved output before and after an upgrade. A direct edit can vanish on reinstall.

Ravi's next task is to describe the code he has inherited. That sounds easy until the code and the approved examples disagree.

[← Chapter 20](chapter-20.md) · [Contents](contents.md) · [Chapter 22 →](chapter-22.md)
