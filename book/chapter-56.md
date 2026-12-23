# Chapter 56 · Starting GitHub Spec Kit with an Executable Constitution

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XI · GitHub Spec Kit and Comparative Framework Engineering

[← Chapter 55](chapter-55.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-56/README.md) · [Chapter 57 →](chapter-57.md)

## 56.1 A principle should change a decision

“We test everything important.”

It sounds sensible at the kickoff. It helps very little on Friday afternoon when the display change passes every happy-path example and the team wants to ship. Does important include an offer that was withdrawn while the screen was open? Who can answer? What would count as proof?

North is going to try GitHub Spec Kit on the same decision it explored in OpenSpec. Keeping the product question stable makes the workflow differences easier to see. We will establish a project, inspect the Claude Code integration and write a short constitution whose clauses have observable consequences.

![Classify a proposed change by its effects before deciding which evidence the constitution requires.](images/chapter-56/decision.png)

*Figure 56.1 · Classify a proposed change by its effects before deciding which evidence the constitution requires.* [Mermaid source](images/chapter-56/decision.mmd)

## 56.2 Start a clean Spec Kit project

The lab targets the [GitHub Spec Kit repository](https://github.com/github/spec-kit) at tag `v1.5.1`. Its Python distribution is `specify-cli` and its executable is `specify`. We used Python 3.12 and PowerShell 7.4. The package declares Python 3.11 or later. Use Git, uv and a fresh PowerShell 7 terminal on Windows. Install into a private environment to avoid changing an unrelated project’s tools.

```powershell
$kit = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -Type Directory $kit | Out-Null
$venv = Join-Path $kit env
uv venv --python 3.12 $venv
if ($LASTEXITCODE) { throw 'Python environment failed' }
$python = Join-Path $venv 'Scripts\python.exe'
uv pip install --python $python 'git+https://github.com/github/spec-kit.git@v1.5.1'
if ($LASTEXITCODE) { throw 'Spec Kit installation failed' }
$env:PATH = "$venv\Scripts;$env:PATH"
$version = specify version --json | ConvertFrom-Json
if ($version.cli_version -ne '1.5.1') { throw 'Unexpected CLI' }
Push-Location $kit
try {
    specify init desk --integration claude --script ps --ignore-agent-tools --non-interactive
    if ($LASTEXITCODE) { throw 'Initialization failed' }
} finally { Pop-Location }
```

This is the Windows installation path. The recorded exercise used the same tagged source installed from an extracted archive on Linux. The ignore flag lets the scaffolding exercise proceed without requiring Claude Code to be installed. Running an actual assisted session still requires the separate client, access and any organizational approvals. Use the deterministic path if those are unavailable.

Open the new desk directory in VS Code. Before typing a slash command, inspect what the integration placed in this specific project.

```powershell
$workspace = Join-Path $kit desk
Get-ChildItem "$workspace/.claude/skills" -Directory | Select-Object Name
Get-Content "$workspace/.claude/skills/speckit-constitution/SKILL.md" -TotalCount 12
Get-ChildItem "$workspace/.specify/scripts/powershell" -Filter *.ps1
```

Look for the constitution, specify, clarify, plan, tasks and analyze skills. The generated names in this integration use hyphens. The installed helpers under `.specify` perform specific operations such as resolving templates and locating feature directories. The skill gives the assistant a procedure for using those operations. Listing the files establishes that scaffolding succeeded. It says nothing about the quality of a future model response.

## 56.3 Write the smallest useful constitution

[constitution.md](../code/chapter-56/workshop/constitution.md)

```markdown
# North desk constitution

Version 1.0.0 · Classroom baseline

## I. Accountable changes

Every change identifies a decision owner. The owner describes the observable outcome and reviews the evidence before acceptance.

## II. Refusals are behavior

Display changes and writes include a case that must refuse disclosure or action. Specify the forbidden effect and observe its absence. A write must also rehearse recovery.

## III. Amendments

Classify work by its most consequential effect. Text-only edits are docs. Read-only behavior is display. Persistent mutation is write. Escalate unknown classes. A change of meaning needs a version decision, an impact list, owner approval and a replay of affected examples. Preserve the previous version.
```

Notice the deliberate absence of episode formats, example names, numeric thresholds and Java class names. A constitution changes slowly because it addresses recurring decisions. An exact message for E41 belongs in a feature. A requirement to demonstrate at least one prohibited outcome can travel across many features.

For the assisted route, open Claude Code in the fresh project. Invoke `/speckit-constitution` with the following brief.

> Draft a project constitution for North desk software. Identify an accountable reviewer for every change. Require a concrete refusal for display work and writes. Require a recovery rehearsal for writes. Classify by observable effect. Show how amendments affect existing plans. Identify any project templates that would need alignment. Stop for my review before changing feature files.

Review the proposed changes and compare them with the supplied baseline. For a repeatable manual route, from the extracted book root copy the reviewed classroom document into the **newly initialized** workspace. Save the initial template first. Skip this copy if you want to retain the assisted draft.

```powershell
$memory = Join-Path $workspace '.specify/memory/constitution.md'
Copy-Item $memory (Join-Path $kit 'original-constitution.md') -ErrorAction Stop
Copy-Item .\code\chapter-56\workshop\constitution.md $memory -Force
```

## 56.4 Classify three changes together

Correcting a spelling mistake in a guide is docs. Altering the rendering of an existing message changes the observable display, even if the patch consists entirely of text. Recording who acknowledged that message writes persistent state. The file extension is a poor classifier.

A useful review asks what happens after the user refreshes the page. If the change has created an acknowledgment record, explain who may write it, how a duplicate submission behaves and what recovery means after an erroneous acknowledgment. The evidence needed for that work has expanded, even if the screen barely changed.

The Java model checks declared evidence labels. It does not interpret Markdown or verify the authenticity of an approval. Use it to test the logic of the policy. For example, ask whether a write supplying recovery proof can bypass a refusal that would have been mandatory for a simpler display change.

## 56.5 Java workshop · Principle

**Working directory** · [code/chapter-56](../code/chapter-56/README.md) · JDK 21 and PowerShell 7

### Make a prediction

The first token names the change class. Other tokens are reviewed evidence labels. All work requires an owner. Display work requires a refusal test. Writes require that test and a recovery rehearsal.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | docs owner | REVIEW | Text only |
| C02 | docs | OWNER | Unassigned |
| C03 | display owner | REFUSAL | Positive example only |
| C04 | display owner refusal | REVIEW | Counterexample |
| C05 | write owner recovery | REFUSAL | Unproven refusal |
| C06 | write owner refusal | RECOVERY | Missing restoration |
| C07 | write recovery refusal owner | REVIEW | Complete |
| C08 | unknown owner | CLASSIFY | New class |

**Claude Code review brief**

> Construct a write that passes the starter despite missing a display obligation. Test an unknown change class separately. Explain why a named owner label alone cannot establish that a person approved the change.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-56/starter/Principle.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
PASS C03
PASS C04
FAIL C05 expected REFUSAL, saw REVIEW
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

The starter checks refusal only for display. Once the class has been validated, apply the refusal requirement to both non-document classes. Keep recovery specific to writes. Revisit the branching logic when a new class is added.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Principle.java`. Keep the [case table](../code/chapter-56/specifications/cases.md) and [test reader](../code/chapter-56/tests/Checks.java) unchanged. Run these commands after the repair.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

**Expected for each variant** · `Cases = 8, failures = 0` · exit 0

### Complete reference implementation

```java
import java.util.*;

public final class Principle {
    public static String run(String input) {
        var p = input.split(" ");
        var labels = new HashSet<>(Arrays.asList(p).subList(1,p.length));
        if (!Set.of("docs","display","write").contains(p[0])) return "CLASSIFY";
        if (!labels.contains("owner")) return "OWNER";
        if (!p[0].equals("docs") && !labels.contains("refusal")) return "REFUSAL";
        if (p[0].equals("write") && !labels.contains("recovery")) return "RECOVERY";
        return "REVIEW";
    }
}
```

## 56.6 Does the more consequential change inherit the display rule?

Use the same evidence for both classes. Recovery alone must never cover the missing refusal. Supplying the owner late must have the same effect as supplying it first.

Run the [generated checks](../code/chapter-56/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for write owner
Expected REFUSAL, saw RECOVERY
Checks = 9, failures = 3
```

The reference result is `Checks = 9, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Principle.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String suffix : List.of(""," recovery"," recovery recovery")) {
            expect("write owner"+suffix,"REFUSAL");
            expect("display"+suffix+" owner","REFUSAL");
            expect("write refusal"+suffix+" owner",suffix.isEmpty()?"RECOVERY":"REVIEW");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 56.7 Amendment workshop

Maya proposes that every future write include a duplicate-submission test. Draft an amendment note. Name the new decision, find every open write feature, assign a reviewer, decide whether in-flight changes must comply and preserve the old constitution. Update the executable policy and add at least one case showing the newly prohibited state.

A weak answer changes a sentence and calls the migration complete. A stronger answer identifies a write that previously passed with owner, refusal and recovery evidence and now lacks the new duplicate check. That concrete transition lets a release owner understand the operational cost of the amendment.

The principles have done their job when they change what the team asks for. Chapter 57 follows those questions through a feature, a plan and a set of executable tasks.

[← Chapter 55](chapter-55.md) · [Contents](contents.md) · [Chapter 57 →](chapter-57.md)
