# Chapter 40 · Extending GSD Core with a Repeatable Plan Review

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VIII · Customizing and Extending GSD Core

[← Chapter 39](chapter-39.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-40/README.md) · [Chapter 41 →](chapter-41.md)

## 40.1 The line that kept disappearing

Anika adds a short reminder to the verification section of the phase plan. “Check ages 299 and 300, then acceptance at the boundary.” The next planning run replaces the file. The reminder disappears.

She adds it again. A colleague copies the same note into the template for every plan. The timer task now asks the right question, but a plan for changing the warehouse address format asks it too.

This is a small enough problem to make a good first extension. There is a clear trigger, an observable change and an obvious negative control. There is also a trap. If the extension runs twice, the review note must still appear only once.

Part VIII starts with an actual GSD Core integration point. We will implement an external plan refinement, run it against two real plan files, verify the result with the installed GSD tool and exercise its failure paths.

![The adapter changes only the intended plan and treats ambiguous edits as failures.](images/chapter-40/decision.png)

*Figure 40.1 · The adapter changes only the intended plan and treats ambiguous edits as failures.* [Mermaid source](images/chapter-40/decision.mmd)

## 40.2 Choose an extension point that fits the requirement

The timer behavior already has executable tests. The remaining problem concerns what the reviewer sees when a plan is generated. Modifying the application would be the wrong place to address it. A project instruction could ask the assistant to remember the note, but a small deterministic transformation can give us repeatable evidence.

In the [GSD Core](https://github.com/open-gsd/gsd-core) release installed in Chapter 34, inspect `.claude/gsd-core/workflows/plan-phase.md` and `workflows/plan-phase/detail/elaboration.md` under the same core directory. Search for `plan_bounce_script`. The planning workflow calls this optional refinement step *bounce*. We use the framework's term when referring to its settings.

The workflow describes a script receiving a plan filename and a pass count. It expects an in-place refinement. The installed instructions describe backing up each plan, checking the front matter, restoring failed changes and running the plan checker again. These are instructions for the live workflow. Calling our script directly does not provide those surrounding services.

| Contract decision | North's classroom adapter |
| :--- | :--- |
| Input | One local phase plan and an integer from 1 through 5 |
| Trigger | Exact REM-01 in the supported inline requirement array |
| Output | One versioned note in the verification section |
| Unrelated plan | Leave every byte unchanged |
| Repeated run | Preserve the existing managed note |
| Conflicting edit | Return a nonzero result before writing |
| Forbidden side effects | No publication, network request or Git commit |

The trigger belongs to the requirement, not to the title of the phase. The second plan mentions the timer as a dependency. It owns REM-02 and REM-03. A text search through the body could mistakenly select that plan.

## 40.3 Configure a disposable project

The reference preparation script from Chapter 34 already installs this small sample as `.planning/config.json` in the rehearsal folder. In a live project inspect the existing configuration and merge only the intended fields. Do not replace an existing configuration with this minimal example.

[config.json](../code/chapter-40/workshop/config.json)

```json
{
  "mode": "interactive",
  "workflow": {
    "plan_check": true,
    "verifier": true,
    "auto_advance": false,
    "plan_bounce": true,
    "plan_bounce_script": "./north-review.sh",
    "plan_bounce_passes": 2
  }
}
```

The sample enables refinement with two passes. The remaining fields keep the exercise interactive and retain plan checking. The workflow in this release also documents `--bounce`, `--skip-bounce` and the exclusion of gap planning. Check the installed command before relying on these switches in another version.

The workflow expects an executable path. The small entry point below assumes Bash with Node on its path. Use Git Bash for the Windows exercise. Keep the shell file in LF format. An extracted archive may lose executable permissions. For a direct test, invoking `bash` explicitly avoids dependence on the executable bit. For host invocation, inspect the file mode and verify the direct path works in the actual shell.

[north-review.sh](../code/chapter-40/workshop/north-review.sh)

```bash
#!/usr/bin/env bash
set -eu
exec node "$(dirname "$0")/north-review.cjs" "$1" "$2"
```

### Keep the transformation small enough to audit

The adapter uses Node because it is already available to the installed GSD tooling. The independent Java lab below isolates the repeatability rule. No third-party parsing library is required for this controlled sample.

[north-review.cjs](../code/chapter-40/workshop/north-review.cjs)

```javascript
'use strict';
const fs = require('node:fs');
const path = require('node:path');
const [file, passes] = process.argv.slice(2);
if (!file || !/^[1-5]$/.test(passes)) throw Error('Expected a plan and 1 to 5 passes');
const root = fs.realpathSync('.planning/phases');
const target = fs.realpathSync(file);
const rel = path.relative(root, target);
if (rel.startsWith('..') || path.isAbsolute(rel) || !target.endsWith('-PLAN.md'))
  throw Error('Expected a local phase plan');
const original = fs.readFileSync(target, 'utf8');
const header = /^---\r?\n([\s\S]*?)\r?\n---\r?\n/.exec(original);
if (!header) throw Error('Missing front matter');
const rows = header[1].split(/\r?\n/).filter(x => /^requirements:/.test(x));
if (rows.length !== 1 || !/^requirements: \[[A-Z0-9,-]+(?: [A-Z0-9,-]+)*\]$/.test(rows[0]))
  throw Error('Use the workshop inline requirement list');
const ids = rows[0].slice(15, -1).split(',').map(x => x.trim());
if (ids.some(id => !/^[A-Z]+-[0-9]+$/.test(id))) throw Error('Invalid requirement ID');
const mark = '<!-- north-review:v1 -->';
const note = mark + ' Check ages 299 and 300, then acceptance at the boundary.';
function refine(text) {
  if (!ids.includes('REM-01')) return text;
  const nl = text.includes('\r\n') ? '\r\n' : '\n';
  const section = /^<verification>\r?\n([\s\S]*?)^<\/verification>\r?$/m.exec(text);
  if (!section || text.split('</verification>').length !== 2 ||
      text.split('<verification>').length !== 2)
    throw Error('Expected one verification section');
  const hits = text.split('<!-- north-review:').length - 1;
  if (hits > 1 || (hits === 1 && !section[1].split(/\r?\n/).includes(note)))
    throw Error('Conflicting or misplaced review note');
  if (hits) return text;
  return text.replace('</verification>', note + nl + '</verification>');
}
let result = original;
for (let i = 0; i < Number(passes); i++) result = refine(result);
if (result !== original) fs.writeFileSync(target, result, 'utf8');
console.log(result === original ? 'UNCHANGED' : 'REFINED');
```

Read the implementation in three passes. First follow the path and argument checks. Then read the header contract. Finally trace the two consecutive calls to `refine`. All transformations occur in memory before the final write. A conflicting note fails before that write.

The parser intentionally accepts one narrow form of YAML front matter. A multiline list, a quoted ID or a different project convention can be perfectly valid YAML and still fall outside this adapter. It expects UTF-8, one inline requirement list, conventional line endings and the specific verification delimiters used by the workshop. It will reject unsupported requirement syntax rather than guessing. A maintained general-purpose extension should use an appropriate YAML parser and retain the source representation when editing.

The file write itself is a local teaching implementation. It does not offer atomic replacement, concurrency coordination or crash recovery. Work in a disposable checkout with one writer. Keep a baseline outside the working directory before experimenting with unrelated files.

## 40.4 Run the adapter without a model

Start in the extracted repository root. Point the rehearsal at the installed Chapter 34 reference project. The [complete runner](../code/chapter-40/scripts/check-adapter.ps1) creates its own temporary project, initializes local Git, calls the installed helper and removes the temporary project afterward.

```powershell
$book = (Get-Location).Path
$reference = Join-Path $HOME 'north-reference'
& "$book\code\chapter-40\scripts\check-adapter.ps1" -Project $reference
```

The observed run produced the following results.

[adapter.txt](../code/chapter-40/expected-output/adapter.txt)

```text
PASS configured script
PASS two waves
PASS baseline .planning/phases/01-reminder/01-01-PLAN.md
PASS baseline .planning/phases/01-reminder/01-02-PLAN.md
PASS first change
PASS repeat is byte stable
PASS unchanged front matter
PASS refined plan structure
PASS unrelated plan preserved
PASS conflict rejected without edit
PASS misplaced note
PASS missing section
PASS unsupported format
PASS missing summaries detected
PASS time model
PASS ledger and pilot
```

The missing-summary test is supposed to pass. It establishes that the rehearsal cannot accidentally turn an edited plan into proof that the work ran. The final two checks use the completed Java variants to make sure the assembled example remains executable.

### Inspect the changed file yourself

Use the unmodified reference plans from Chapter 37. The commands below write to the disposable reference project. Keep your own planning work in the live project.

```powershell
Set-Location $reference
$one = '.planning/phases/01-reminder/01-01-PLAN.md'
$two = '.planning/phases/01-reminder/01-02-PLAN.md'
$tool = '.claude/gsd-core/bin/gsd-tools.cjs'
node $tool config-get workflow.plan_bounce_script --raw
bash ./north-review.sh $one 2
if ($LASTEXITCODE -ne 0) { throw 'First refinement failed' }
$first = (Get-FileHash $one).Hash
bash ./north-review.sh $one 2
if ($LASTEXITCODE -ne 0 -or (Get-FileHash $one).Hash -ne $first) { throw 'Repeat changed the plan' }
bash ./north-review.sh $two 2
Select-String -Path $one -Pattern 'north-review' -Context 2,1
node $tool verify plan-structure $one
```

A fresh first plan prints REFINED. The repeated call prints UNCHANGED. The second plan also prints UNCHANGED. Inspect the exact note and the validator's `valid` field. The note is a reviewer instruction, not a test result.

### Rehearse live integration separately

In an independent copy of the live project with an approved phase awaiting planning, copy the two adapter files into its root. Review and merge the three `plan_bounce` settings. From the project root verify the wrapper's executable path in the host's Bash shell. Then start `/gsd-plan-phase 1 --bounce` for the intended phase.

Keep a record of the command, changed plan, backup behavior and final checker result. The installed workflow can create local commits. Inspect the actual history as well as the working tree. If the live planner writes another supported GSD representation outside the teaching grammar, expect the adapter to reject it. Inspect the backup and restore behavior. Do not weaken the reader simply to obtain a green banner.

A successful manual script run and a successful GSD structural check establish the adapter's local behavior. They leave orchestration by an authenticated coding assistant to this separate exercise.

## 40.5 Java workshop · PlanNotes

**Working directory** · [code/chapter-40](../code/chapter-40/README.md) · JDK 21 and PowerShell 7

### Make a prediction

The compact exercise represents a plan as space-separated tokens. REM-01 triggers a managed note named NORTH. Preserve the plan order. Refuse duplicate notes. The companion adapter operates on actual Markdown with a reserved marker.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | REM-01 | REM-01 NORTH | First run |
| C02 | REM-01 NORTH | REM-01 NORTH | Repeat |
| C03 | REM-02 | REM-02 | Unrelated |
| C04 | REM-01 NORTH NORTH | CONFLICT | Duplicate marker |
| C05 | REM-010 | REM-010 | Similar ID |
| C06 | X REM-01 Y | X REM-01 Y NORTH | Preserve order |
| C07 | REM-02 NORTH | REM-02 NORTH | Outside scope |
| C08 | NORTH REM-01 | NORTH REM-01 | Managed item already present |

**Claude Code review brief**

> Compare a first run, a repeated run, a different requirement and a conflicting version marker. Identify which cases need byte preservation and which need an explicit failure. Explain why checking for REM-01 as a substring would select REM-010.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-40/starter/PlanNotes.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected REM-01 NORTH, saw REM-01 NORTH NORTH
PASS C03
PASS C04
PASS C05
PASS C06
PASS C07
FAIL C08 expected NORTH REM-01, saw NORTH REM-01 NORTH
Cases = 8, failures = 2
```

The starter appends a note even when one already exists. Recognize the single existing marker and return the original text. Preserve the explicit conflict for multiple notes. The simplified Java model counts tokens. The Markdown implementation also checks version, text and placement.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/PlanNotes.java`. Keep the [case table](../code/chapter-40/specifications/cases.md) and [test reader](../code/chapter-40/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class PlanNotes {
    public static String run(String input) {
        var tokens = List.of(input.split(" "));
        if (!tokens.contains("REM-01")) return input;
        int count = Collections.frequency(tokens, "NORTH");
        if (count > 1) return "CONFLICT";
        if (count == 1) return input;
        return input + " NORTH";
    }
}
```

## 40.6 What survives a second pass?

Keep the intended text fixed and rerun the transformation. A second application should yield the very same output. Repeat with several surrounding tokens to rule out a check that only inspects the first character.

Run the [generated checks](../code/chapter-40/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for task1 REM-01 NORTH
Expected task1 REM-01 NORTH, saw task1 REM-01 NORTH NORTH
Checks = 50, failures = 25
```

The reference result is `Checks = 50, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = PlanNotes.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 25; i++) {
            String plan = "task" + i + " REM-01";
            expect(plan, plan + " NORTH");
            expect(PlanNotes.run(plan), plan + " NORTH");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 40.7 Make the rollback a product decision

Disable `workflow.plan_bounce` and remove the configured script path when retiring the adapter. Check for an explicit invocation flag in any saved command. Keep existing review notes unless the team decides to remove them. A configuration rollback changes future generation. It does not rewrite plans that were already reviewed.

**Exercise.** The product owner changes the threshold to ten minutes. Is replacing 300 with 600 sufficient? Revise the approved requirement, decision record, neighboring observations, Java fixture and managed note together. Give the new note a distinct version and decide how old plans will be migrated. The current adapter intentionally refuses unfamiliar versions.

**Exercise.** A reviewer manually improves the managed sentence. What should the next run do? Preserve the author's text and report the conflict. Compare the proposed improvement with the maintained extension before adopting it. Silently overwriting the improvement would make the tool an unreliable collaborator.

**Exercise.** How would you demonstrate that the extension helps? Retain a set of comparable timer plans, some with missing boundary checks. Have reviewers inspect plans with and without the note. Record actual missed cases and review time. A byte-stable transformation demonstrates repeatability. Its value to reviewers remains an empirical question.

By the end of Chapter 40, the North team can show two kinds of customization. BMAD now brings a business question into a product interview and a specialist review. GSD Core can reapply a narrowly scoped verification note whenever an eligible plan is refined. Both changes have a failing example, a working implementation and a way to check what changed. Those are the first artifacts to bring to a conversation about maintaining a framework.

[← Chapter 39](chapter-39.md) · [Contents](contents.md) · [Chapter 41 →](chapter-41.md)
