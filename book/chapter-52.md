# Chapter 52 · Forking an OpenSpec Schema and Adding an Evidence Artifact

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part X · Customizing and Extending OpenSpec

[← Chapter 51](chapter-51.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-52/README.md) · [Chapter 53 →](chapter-53.md)

## 52.1 The missing step between design and tasks

At a planning meeting Maya asks which observation would convince Ravi that a withdrawn offer stays hidden. The task author says the tests will cover it. The tester says the plan will tell her what to cover.

Both have a reasonable expectation. Each is waiting for the other to make the first decision.

North wants a short register pairing each selected decision with a positive observation and a counterexample. The register must be available when someone writes the tasks. This is a change to the order of work. A reminder inside the task template arrives too late to be a prerequisite.

![The fork adds a join before tasks and preserves the existing direct prerequisites.](images/chapter-52/decision.png)

*Figure 52.1 · The fork adds a join before tasks and preserves the existing direct prerequisites.* [Mermaid source](images/chapter-52/decision.mmd)

## 52.2 Design the extension on paper

A register written before implementation cannot contain observed results from that future implementation. Its job is to name the witnesses the team intends to run. Call it an evidence plan during review. Later a separate report records what actually happened. Confusing these two allows a proposed example to masquerade as a passing test.

The proposal establishes scope. Specs define the observable obligation. Design identifies where the team can observe it. With both available, an author can bind a decision to a pair of fixtures. The task author then knows which fixtures to exercise.

| Item | Selected contract | Reason |
| :--- | :--- | :--- |
| Schema | north-guard | Opt in a single change |
| Artifact ID | evidence | Stable dependency name |
| Generated file | evidence.txt | One predictable location |
| Template | templates/evidence.md | Human guidance for the author |
| Prerequisites | specs and design | Both meaning and observation point are needed |
| Consumer | tasks | Planning must see the register |

## 52.3 Fork in an isolated project

The following commands are an inspection path in a **second** fresh project. Use the `$os` variable from Chapter 46. Keep the fully rehearsed `$guard` project intact for comparison. OpenSpec labels the schema command family experimental in these runs. Pin the tool and observe the fork before automating edits.

```powershell
$study = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -ItemType Directory $study | Out-Null
Push-Location $study
try {
    & $os init --scope project --tools claude --no-animation .
    if ($LASTEXITCODE) { throw 'Initialization failed' }
    & $os schema fork spec-driven north-guard --json
    if ($LASTEXITCODE) { throw 'Fork failed' }
    Get-Content .\openspec\schemas\north-guard\schema.yaml
} finally { Pop-Location }
```

The fork belongs to the project. Editing a package installation would make the extension disappear during reinstall and potentially affect other projects. Keep the upstream version, the unmodified fork and the small local change available for the next upgrade.

## 52.4 Add the node and the edge

This is the complete list item inserted immediately before tasks in the artifacts sequence. It is a YAML insertion, with indentation preserved in the companion file. The full runnable installer appears in Chapter 55.

[evidence.yaml](../code/chapter-52/workshop/evidence.yaml)

```yaml
  - id: evidence
    generates: evidence.txt
    description: Bind each decision to a positive and a counterexample.
    template: evidence.md
    instruction: Write a single line of requirement/positive/negative tokens.
    requires: [specs, design]
```

The accompanying template is deliberately short.

[evidence.md](../code/chapter-52/workshop/evidence.md)

```markdown
Replace each question mark with the approved fixture ID. Emit only R1/?/? R2/?/? with the chosen IDs.
```

Adding the list item alone creates an available activity. To make it a prerequisite, add `evidence` to the existing tasks `requires` list alongside `specs` and `design`. Leave the apply requirement on tasks. The original direct edges make the original expectations visible, even though the new node also depends on them. Resist adding a reverse edge from evidence to tasks. Each would wait for the other.

The integrated installer checks for one expected task marker and one expected design edge in the pinned source. It refuses ambiguous locations. It changes the fork description, copies the template, validates the schema, then creates `guard-demo` with `--schema north-guard`. This tightly scoped edit is a teaching device. A general migration tool needs to inspect the parsed structure, preserve block scalars and check actual graph relationships.

## 52.5 Inspect a blocked transition

From Chapter 51’s completed project, temporarily move the classroom register outside the change and read the status twice. Avoid concurrent writers. The script restores the file even if the first read fails.

```powershell
Push-Location $guard
try {
    $file = 'openspec/changes/guard-demo/evidence.txt'
    $park = [guid]::NewGuid().ToString()
    Move-Item $file $park -ErrorAction Stop
    try {
        & $os status --change guard-demo --json
    } finally { Move-Item $park $file -ErrorAction Stop }
    & $os status --change guard-demo --json
} finally { Pop-Location }
```

Find the artifact whose ID is tasks. Its status moves from blocked to ready. It remains unwritten. The CLI has found the required path. Try predicting what happens if the file contains two convincing but reversed examples. Chapter 53 tests that question.

## 52.6 Java workshop · NextArtifact

**Working directory** · [code/chapter-52](../code/chapter-52/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Tokens describe artifacts already present in a consistent partial workflow. A dash means none. Proposal precedes specs and design. Both feed evidence, then tasks. Output lists the next available artifact IDs.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | - | proposal | Start |
| C02 | proposal | design,specs | Parallel branches |
| C03 | proposal design | specs | Missing delta |
| C04 | proposal specs | design | Missing design |
| C05 | proposal specs design | evidence | New artifact |
| C06 | proposal design specs evidence | tasks | Ready to plan work |
| C07 | proposal specs design evidence tasks | APPLY | Complete plan |
| C08 | design specs proposal | evidence | Order irrelevant |

**Claude Code review brief**

> Derive the eligible set after each artifact arrives. Supply the two independent branches in opposite orders. Identify exactly when the starter exposes tasks, and explain why the apply step should stay unchanged.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-52/starter/NextArtifact.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
PASS C03
PASS C04
FAIL C05 expected evidence, saw tasks
PASS C06
PASS C07
FAIL C08 expected evidence, saw tasks
Cases = 8, failures = 2
```

The starter goes directly from the completed branches to tasks. Insert the missing evidence decision after both branches have finished. This model assumes a consistent partial history. A file copied out of order is a separate migration problem.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/NextArtifact.java`. Keep the [case table](../code/chapter-52/specifications/cases.md) and [test reader](../code/chapter-52/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class NextArtifact {
    public static String run(String input) {
        var done = new HashSet<>(List.of(input.split(" ")));
        if (!done.contains("proposal")) return "proposal";
        var available = new TreeSet<String>();
        for (var name : List.of("design", "specs")) {
            if (!done.contains(name)) available.add(name);
        }
        if (!available.isEmpty()) return String.join(",", available);
        if (!done.contains("evidence")) return "evidence";
        return done.contains("tasks") ? "APPLY" : "tasks";
    }
}
```

## 52.7 Does file discovery order influence which step is next?

Try every ordering of the first three artifacts, then append evidence. A directory listing can change order across machines. Eligibility should depend only on which prerequisites exist.

Run the [generated checks](../code/chapter-52/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for proposal specs design
Expected evidence, saw tasks
Checks = 12, failures = 6
```

The reference result is `Checks = 12, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = NextArtifact.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var names = List.of("proposal","specs","design");
        for (String a : names) for (String b : names) for (String c : names) {
            if (new HashSet<>(List.of(a,b,c)).size() < 3) continue;
            var state = a + " " + b + " " + c;
            expect(state, "evidence");
            expect(state + " evidence", "tasks");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 52.8 Design alternatives

**Could we put the register into design instead?** Yes, when one designer owns it and all consumers reliably inspect the same section. A distinct file earns its cost when it has a separate author, consumer or validation rule. Here the task planner and an external checker both consume it.

**What if one change has three capabilities?** Finding a specs artifact may mean at least one matching file exists. Compare the proposal’s declared inventory with actual capability directories before assuming coverage. Expand the register’s key to include capability identity if two capabilities both use R1.

We have made absence visible. The next chapter deals with a file that exists, looks reasonable and assigns the wrong test to a requirement.

[← Chapter 51](chapter-51.md) · [Contents](contents.md) · [Chapter 53 →](chapter-53.md)
