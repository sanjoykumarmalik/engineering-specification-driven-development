# Chapter 51 · Project Context and Artifact Rules in OpenSpec

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part X · Customizing and Extending OpenSpec

[← Chapter 50](chapter-50.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-51/README.md) · [Chapter 52 →](chapter-52.md)

## 51.1 The review comment that kept coming back

“Please carry the other scenarios forward.”

Maya has written that sentence four times in a week. On Friday a developer adds it to every prompt. The next proposal opens with a long inventory of test cases before anyone has agreed why the change is needed.

A repeated comment is a good clue that a project needs customization. It tells you much less about where the customization belongs. Here we separate shared facts from instructions aimed at one artifact, then inspect the actual instructions delivered by OpenSpec.

![Select the smallest audience that can act on a rule and verify delivery before evaluating its effect.](images/chapter-51/decision.png)

*Figure 51.1 · Select the smallest audience that can act on a rule and verify delivery before evaluating its effect.* [Mermaid source](images/chapter-51/decision.mmd)

## 51.2 Three comments, three destinations

The desk team uses synthetic offers from one authorized desk. Everyone drafting a classroom change should know this. A person revising a requirement needs the instruction about retained scenarios. A person planning a task needs a command and a refusal they can observe.

Put the following in `openspec/config.yaml` in the disposable project. The integrated workshop copies it for you. The uppercase tokens make the routing experiment observable. Real projects can use concise stable policy names if those names help reviewers locate the underlying decision.

[config.yaml](../code/chapter-51/workshop/config.yaml)

```yaml
schema: spec-driven
context: |
  NORTH_SCOPE Use synthetic offers from one authorized desk only.
rules:
  specs:
    - NORTH_PRESERVE Carry forward every retained scenario in a modified block.
  tasks:
    - NORTH_REPLAY Include a command and its expected refusal.
```

The default stays `spec-driven`. We will opt one change into a fork explicitly. That distinction gives us a comparison path for ordinary work. It also lets us ask whether a custom artifact receives project context even without a dedicated rule.

| Artifact | Shared scope | Preserve scenarios | Replay refusal |
| :--- | :--- | :--- | :--- |
| proposal | Yes | No | No |
| design | Yes | No | No |
| specs | Yes | Yes | No |
| tasks | Yes | No | Yes |
| evidence | Yes | No | No |

The last row anticipates Chapter 52. If the project later creates an evidence file, instructions intended for task authors should stay with tasks. Otherwise an assistant may fill a small machine-readable register with shell commands.

## 51.3 Inspect what the author actually receives

Use the repository root, JDK 21, PowerShell 7, Node 24 and the absolute path to OpenSpec 2.4.1 in `$os` from Chapter 46. Start with a new project outside the repository. The [integrated runner](../code/chapter-55/scripts/rehearse.ps1) builds the extension through Chapter 54 and leaves its corrected example on disk. It verifies all five rows of the table.

```powershell
$guard = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
& pwsh -NoProfile -File .\code\chapter-55\scripts\rehearse.ps1 -Cli $os -Destination $guard
if ($LASTEXITCODE) { throw 'Review the retained project' }
Push-Location $guard
try {
    foreach ($id in 'proposal','design','specs','tasks','evidence') {
        $raw = & $os instructions $id --change guard-demo --json
        if ($LASTEXITCODE) { throw "No instructions for $id" }
        $item = $raw | ConvertFrom-Json
        [pscustomobject]@{
            Artifact = $id
            Scope = $item.context
            Rules = $item.rules -join ' '
        }
    }
} finally { Pop-Location }
```

Do this before opening Claude Code. If the specs rule is missing here, a better model cannot repair the routing configuration. Confirm the working directory, exact artifact ID and selected schema. If the correct rule appears and the authored delta still loses P2, look at the supplied baseline and the author’s output. Those are different investigations.

### A small controlled trial

Give Claude Code two isolated working copies with identical baseline and request. In the first, provide only the shared context. In the second, include the specs rule. Ask for a replacement that adds the site without changing actor relationships. Compare retained decisions using Chapter 47. Record the version, model, supplied files and whether a reviewer intervened.

One successful output demonstrates feasibility. To learn whether the rule helps consistently, repeat with several different edits, including a legitimate retirement. A rule that mechanically keeps every obsolete scenario can make a retirement harder to express. The word “retained” in this version leaves room for a decision to end.

## 51.4 Separate instruction from enforcement

A task rule can ask for the expected refusal. It cannot prove anyone ran the command. A short project context can describe an authorized scope. It cannot enforce access control. Choose an external check when an omission has a consequence that reviewers cannot safely absorb. Keep the routing test as a diagnostic even after the stronger check exists.

The [OpenSpec customization guide](https://github.com/Fission-AI/OpenSpec/blob/main/docs/customization.md) describes the project configuration and schema facilities. The experiment here uses the CLI responses from the pinned installations. Reinspect them when changing versions.

## 51.5 Java workshop · RuleAudience

**Working directory** · [code/chapter-51](../code/chapter-51/README.md) · JDK 21 and PowerShell 7

### Make a prediction

The first field names the artifact. Remaining comma-separated tokens are observed instruction labels. scope must reach every artifact, preserve must reach specs only and replay must reach tasks only. Unrelated instructions are allowed.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | proposal/scope | OK | Context only |
| C02 | specs/scope,preserve | OK | Spec rule present |
| C03 | tasks/scope,replay | OK | Task rule present |
| C04 | design/scope,preserve | SPEC_RULE | Rule leaked |
| C05 | tasks/scope,preserve,replay | SPEC_RULE | Too broad |
| C06 | specs/preserve | CONTEXT | Missing global |
| C07 | specs/scope | SPEC_RULE | Missing specific |
| C08 | proposal/scope,replay | TASK_RULE | Unexpected task rule |

**Claude Code review brief**

> Find one misrouted rule that a test checking only its intended recipient would miss. Explain what an artifact with no dedicated rule should receive. Keep unrelated instruction labels legal.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-51/starter/RuleAudience.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected SPEC_RULE, saw OK
FAIL C05 expected SPEC_RULE, saw OK
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

The starter checks whether specs receives preserve. It forgets to ask whether anybody else received it. Boolean inequality captures both missing and unexpected delivery. These are deliberate assertions about the North configuration, separate from the framework’s general capabilities.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/RuleAudience.java`. Keep the [case table](../code/chapter-51/specifications/cases.md) and [test reader](../code/chapter-51/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class RuleAudience {
    public static String run(String input) {
        var p = input.split("/");
        var labels = List.of(p[1].split(","));
        if (!labels.contains("scope")) return "CONTEXT";
        if (labels.contains("preserve") != p[0].equals("specs")) return "SPEC_RULE";
        if (labels.contains("replay") != p[0].equals("tasks")) return "TASK_RULE";
        return "OK";
    }
}
```

## 51.6 Does a future artifact inherit the wrong question?

Add new artifact names without changing the intended audience. Each gets the common context and neither specialized instruction. A wildcard delivering extra advice becomes visible even if every intended recipient still receives it.

Run the [generated checks](../code/chapter-51/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for extra1/scope,preserve
Expected SPEC_RULE, saw OK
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
        String actual = RuleAudience.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 20; n++) {
            String name = "extra" + n;
            expect(name + "/scope", "OK");
            expect(name + "/scope,preserve", "SPEC_RULE");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 51.7 Review practice

**Where should the reminder delay of 300 seconds live?** Keep the precise rule and boundary examples in the capability that owns eligibility. Mention that display work must preserve timing when it is relevant. Duplicating the numeric threshold in every instruction creates another value to maintain during a policy change.

**Should we add every exception to the global context?** Try reading a proposal for an unrelated documentation change. If an exception has no bearing on that author’s decision, move it closer to its consumer or link the authoritative policy. Recheck the audience matrix after each move.

The team can now influence the contents of an existing artifact. Chapter 52 changes which artifact must exist before task planning can begin.

[← Chapter 50](chapter-50.md) · [Contents](contents.md) · [Chapter 52 →](chapter-52.md)
