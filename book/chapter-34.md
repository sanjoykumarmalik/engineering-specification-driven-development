# Chapter 34 · GSD Core and the Existing Codebase

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VII · GSD Core

[← Chapter 33](chapter-33.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-34/README.md) · [Chapter 35 →](chapter-35.md)

## 34.1 A new team inherits the desk

Anika arrives with a simple request. When an invitation sits unanswered for five minutes, remind the outgoing supervisor. She already knows what she does not want. A reminder must never transfer the case.

The new team uses GSD Core. The earlier team used BMAD. Which parts of the existing work should travel with the feature?

The answer becomes clearer when Ravi tries to demonstrate the current behavior. He can show an offer, a refusal and a successful acceptance. He cannot point to a stored creation time. The new feature depends on a fact that was unnecessary for the earlier story. Copying the old task list into a different tool would not supply it.

We will onboard a small existing system, identify the missing decision and carry one change through a phase. Keep the original requirements and examples available. They are valuable precisely because they make sense outside the workflow that produced them.

![An existing repository supplies observations and questions before a new plan is approved.](images/chapter-34/decision.png)

*Figure 34.1 · An existing repository supplies observations and questions before a new plan is approved.* [Mermaid source](images/chapter-34/decision.mmd)

## 34.2 Choose the correct distribution

The [former GSD repository](https://github.com/gsd-build/get-shit-done) directs readers to [Open GSD's GSD Core](https://github.com/open-gsd/gsd-core). The earlier npm package was marked as unsupported when this workshop was prepared. The exercises use `@opengsd/gsd-core@1.25.0`, a local Claude Code installation and Node 24.24.0 in the verification environment. Treat this as a reproducible classroom version. Check the upstream project when selecting a version for your team.

A tutorial for an older release may show another package name, a different command directory or a different helper executable. The installation examined here provides `.claude/commands/gsd-onboard.md` and `.claude/gsd-core/bin/gsd-tools.cjs`. Read the installed commands before combining instructions from different releases.

## 34.3 Two projects for two kinds of learning

The live project starts with a brief, a request, a map, two defective Java classes and an observer. You will ask GSD to create its own planning material. The reference project has authored plans and a configuration sample so you can repeat the technical checks without an authenticated session. Neither project includes the other team's BMAD configuration.

| Project | Purpose | What it deliberately lacks |
| :--- | :--- | :--- |
| north-live | Practice discovery, discussion, planning and execution | A prewritten GSD plan and completed repairs |
| north-reference | Inspect known artifacts and run the command-line checks | Genuine model history, completed summaries and human acceptance |

Begin at the extracted repository root in PowerShell 7. You need Git, Node with npm and npx, JDK 21, VS Code and Claude Code for the live route. The extension chapter also uses Git Bash. Ensure `bash` resolves to the intended shell on Windows.

```powershell
$book = (Get-Location).Path
$live = Join-Path $HOME 'north-live'
$reference = Join-Path $HOME 'north-reference'
& "$book\code\chapter-34\scripts\prepare-live.ps1" -Destination $live
& "$book\code\chapter-34\scripts\prepare.ps1" -Destination $reference
Set-Location $live
git init
git add -- *.java *.ps1 *.md checks-1 checks-2
git diff --cached --stat
git commit -m "Capture North before reminder work"
```

Review the selected files before the local commit. Use a configured Git identity. Neither setup script overwrites an existing directory.

### Install the pinned release locally

Run the installer in each disposable project. Review the upstream package before allowing installation. It writes command instructions, supporting code and host settings. Inspect those settings before starting a session.

```powershell
foreach ($folder in $live,$reference) {
    Push-Location $folder
    try {
        if (-not (Test-Path .git)) { git init }
        npx @opengsd/gsd-core@1.25.0 --claude --local
        if ($LASTEXITCODE -ne 0) { throw 'Installation failed' }
        Get-Content .\.claude\gsd-core\VERSION
        Get-Content .\.claude\commands\gsd-onboard.md -TotalCount 35
        Get-ChildItem .\.claude -Filter 'settings*.json'
        git status --short
    } finally { Pop-Location }
}
```

The editorial run exercised the package's local installer with the same target options. It did not invoke an authenticated assistant. The reference scripts in this part call the installed Node helper directly. A reader who wants only the Java examples can skip the framework installation.

## 34.4 Establish the baseline before discovery

In `north-live` run `.\test-1.ps1` and `.\test-2.ps1`. The first starter fails two cases and the second fails three. Capture the failing IDs. The files are synthetic baselines for a repair exercise. Do not ask an assistant to accept the current outputs as requirements.

Open VS Code on that folder and start Claude Code. Invoke `/gsd-onboard`. For an existing repository this workflow routes through mapping, document intake and project setup. In a new empty project the entry point would be `/gsd-new-project`. Avoid launching both independently on the same prepopulated planning directory.

> Inspect brief.md, request.md, MAP.md and the two case tables. Separate present behavior from intended behavior. Tell me which data a real service would need to supply. Keep planning local and pause before implementation. Preserve the failing cases.

Review the map under `.planning/codebase`, the onboarding summary and any proposed project artifacts. The [supplied map](../code/chapter-34/workshop/MAP.md) states where the classroom examples came from. A real codebase map should lead you to the relevant local files. Compare those paths with what actually exists.

## 34.5 Java workshop · Inventory

**Working directory** · [code/chapter-34](../code/chapter-34/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each fact is area/source-revision/map-revision. A dash denotes a missing map. All area names are unique and revisions are opaque strings. Return stale or missing areas in lexical order.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | api/a/a | CURRENT | Matched source |
| C02 | api/a/- | REFRESH api | Missing map |
| C03 | desk/b/a | REFRESH desk | Old observation |
| C04 | desk/b/a api/c/- | REFRESH api,desk | Two stale areas |
| C05 | api/a/a desk/b/b | CURRENT | Independent revisions |
| C06 | queue/v10/v1 | REFRESH queue | Prefix differs |
| C07 | desk/a/b | REFRESH desk | A map from another branch |
| C08 | api/a/a desk/b/- | REFRESH desk | Selective refresh |

**Claude Code review brief**

> Use C03 and C07 to explain why the map must match the exact source identity. State one condition in which a current file map still gives misleading advice about product intent.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-34/starter/Inventory.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
FAIL C03 expected REFRESH desk, saw CURRENT
FAIL C04 expected REFRESH api,desk, saw REFRESH api
PASS C05
FAIL C06 expected REFRESH queue, saw CURRENT
FAIL C07 expected REFRESH desk, saw CURRENT
PASS C08
Cases = 8, failures = 4
```

The starter flags only absent observations. A well-written description of an old version can be more persuasive than an empty file. Compare the source identity and mapped identity directly. The trusted inventory still has to tell us which areas exist.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Inventory.java`. Keep the [case table](../code/chapter-34/specifications/cases.md) and [test reader](../code/chapter-34/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Inventory {
    public static String run(String input) {
        var refresh = new TreeSet<String>();
        for (String item : input.split(" ")) {
            String[] p = item.split("/");
            if (!p[1].equals(p[2])) refresh.add(p[0]);
        }
        return refresh.isEmpty() ? "CURRENT" : "REFRESH " + String.join(",", refresh);
    }
}
```

## 34.6 What if the old and new names share a prefix?

Treat identities as opaque. An observation for version 1 is no evidence about version 10. A real project can decide which paths belong to each area and include relevant build inputs in the comparison.

Run the [generated checks](../code/chapter-34/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for queue/v10/v1
Expected REFRESH queue, saw CURRENT
Checks = 40, failures = 20
```

The reference result is `Checks = 40, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Inventory.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 20; i++) {
            String rev = "v" + i;
            expect("queue/" + rev + "/" + rev, "CURRENT");
            expect("queue/" + rev + "0/" + rev, "REFRESH queue");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 34.7 Review the onboarding result

**Question.** The map says the ledger suppresses later reminders for the same case. Should that become a project convention? No. Record the existing key and link the conflicting reoffer example. The purpose of the next change is to alter precisely that behavior.

**Question.** If the mapping process finds no database, should the planner add one? The requested pilot explicitly uses an in-memory observer. Record restart behavior as a future decision. A database would introduce migration, ownership and operating questions that the demonstration cannot settle.

**Question.** How can we reproduce this exercise without a model? Use the reference directory for the phase artifacts, the two local scripts for the underlying behavior and the Chapter 40 rehearsal for the installed tool checks. Keep any conclusion about an interactive session separate.

The desk is mapped. We can now write a roadmap whose scope a supervisor can recognize.

[← Chapter 33](chapter-33.md) · [Contents](contents.md) · [Chapter 35 →](chapter-35.md)
