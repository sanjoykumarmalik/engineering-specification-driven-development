# Chapter 28 · BMAD Customization Layers and Effective Settings

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VI · Customizing and Extending BMAD

[← Chapter 27](chapter-27.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-28/README.md) · [Chapter 29 →](chapter-29.md)

## 28.1 The same project with two different routes

Ravi and Meera open the same checkout. Ravi's build workflow proposes a plan and a separate implementation handoff. Meera's workflow proposes a direct edit. The team compares the story, the commit and the model. All three match.

Meera finally remembers a local setting she used for a one-file demonstration. The team has since decided that changes to ownership need an explicit plan. Her personal setting still wins.

Before adding an extension, learn to answer a quieter question. What instructions does this particular run actually receive? A clean Git comparison can miss an ignored file. A fresh conversation can still read that file. Asking an assistant to explain its behavior can produce a plausible account that leaves the real cause untouched.

![The effective workflow includes contributions that may be absent from version control.](images/chapter-28/decision.png)

*Figure 28.1 · The effective workflow includes contributions that may be absent from version control.* [Mermaid source](images/chapter-28/decision.mmd)

## 28.2 Inspect an installation before editing it

Use the [Chapter 21 version record](../code/chapter-21/specifications/version-record.md). This part targets the recorded BMAD 7.2.1 workshop and the recorded upstream source snapshot. Read the installed `.claude/skills/bmad-customize/SKILL.md` and the Build skill's `customize.toml` alongside the [BMAD documentation](https://docs.bmad-method.org/). They identify the extension surfaces available in this installation.

Start in the extracted book root. Set `$project` to the clean project you initialized earlier. These variables are reused through Chapter 33. Keep a clean project available for the automated rehearsal. Run the manual edits in a separate disposable project without existing overrides.

```powershell
$book = (Get-Location).Path
$project = Join-Path $HOME 'north-desk-bmad'
$custom = Join-Path $project '_bmad\custom'
$skills = Join-Path $project '.claude\skills'
$resolve = Join-Path $project '_bmad\scripts\resolve_customization.py'
Get-Content "$skills\bmad-build\customize.toml"
Get-ChildItem $custom -Force
uv run $resolve --project-root $project --skill "$skills\bmad-build" --key workflow --no-workspace
```

If the resolver cannot find a setup script, return to Chapter 21. If it reports unexpected files in the customization directory, find out who owns them. The following experiment assumes a clean project. The `--no-workspace` option isolates the local project for this comparison. A real outer workspace can add context. Repeat without that flag when diagnosing a real discrepancy.

## 28.3 Two files, two different merge behaviors

The team's proposed file contains a scalar route and one persistent fact.

[bmad-build.toml](../code/chapter-28/workshop/bmad-build.toml)

```toml
[workflow]
route = "full"
persistent_facts = ["North keeps approved cases separate from working code."]
```

A personal file contributes a different route and one more fact.

[bmad-build.user.toml](../code/chapter-28/workshop/bmad-build.user.toml)

```toml
[workflow]
route = "oneshot"
persistent_facts = ["Explain the losing command first."]
```

Read those two files as if you were the resolver. The personal route replaces the team route. The personal fact joins the team fact. In the reference installation the initial route is `auto` with no persistent facts. The effective route should be `oneshot` and the facts should remain in team-then-personal order.

```powershell
$sample = "$book\code\chapter-28\workshop"
foreach ($name in 'bmad-build.toml','bmad-build.user.toml') {
    [IO.File]::Copy("$sample\$name","$custom\$name",$false)
}
uv run $resolve --project-root $project --skill "$skills\bmad-build" --check --no-workspace
uv run $resolve --project-root $project --skill "$skills\bmad-build" --key workflow --no-workspace
```

Inspect the JSON. Check for warnings even when the command succeeds. Rename the personal file you just created and resolve once more.

```powershell
Rename-Item "$custom\bmad-build.user.toml" 'north-personal.disabled'
uv run $resolve --project-root $project --skill "$skills\bmad-build" --key workflow --no-workspace
```

Expect `full` and one fact. Keep the team file for Chapter 31. The disabled file remains in the disposable folder. Keep it out of shared commits.

### Choose a layer according to the decision

| Decision | Candidate home | Reason |
| :--- | :--- | :--- |
| Explain the losing command first | Personal skill override | A presentation preference |
| Use a planned route for team work | Team skill override | A visible team default |
| Preserve an ownership fact across two roles | Scoped rule | Two consumers share one decision |
| Require a missing witness to block a merge | Independent check in the delivery process | A preference can be overridden |

The difference between default and enforcement matters here. A team may discover that a direct route bypasses a review it considers essential. The remedy includes checking the actual evidence at the integration boundary. Repeating a team setting in more files does not change its authority.

In Claude Code, try `/bmad-customize` with a request to explain the effective Build route and identify the responsible layer without making edits. Compare its explanation with both resolver runs. Look particularly for the difference between replacing a scalar and appending a list.

## 28.4 Java workshop · LayerMerge

**Working directory** · [code/chapter-28](../code/chapter-28/README.md) · JDK 21 and PowerShell 7

### Make a prediction

One token per supplied layer in ascending precedence. Each contains scalar/fact where dash means omitted. Scalars replace. Facts append in order, including repeated entries. This small model illustrates two field types, independent of TOML parsing.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | -/- | default: | Empty contribution |
| C02 | auto/base full/team | full:base,team | Retain earlier fact |
| C03 | full/- oneshot/- | oneshot: | Personal scalar wins |
| C04 | -/a -/a | default:a,a | Append retains duplicates |
| C05 | auto/a -/b -/c | auto:a,b,c | Facts independent of scalar |
| C06 | auto/- -/team full/- | full:team | Omission preserves fact |
| C07 | auto/base -/- | auto:base | Absent override |
| C08 | auto/a full/b oneshot/c | oneshot:a,b,c | Three contributions |

**Claude Code review brief**

> Predict the effective scalar and complete fact list in C02, C04 and C08. Explain how an untracked personal file can change only part of the result. Do not propose deleting someone else's settings.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-28/starter/LayerMerge.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected full:base,team, saw full:team
PASS C03
FAIL C04 expected default:a,a, saw default:a
FAIL C05 expected auto:a,b,c, saw auto:c
PASS C06
PASS C07
FAIL C08 expected oneshot:a,b,c, saw oneshot:c
Cases = 8, failures = 4
```

The starter clears the list on every contribution. A developer reading only the last fact might think the team instruction was deliberately withdrawn. Preserve all nonempty contributions and keep the scalar path independent. A dash represents omission in the teaching grammar. A literal empty TOML value has its own semantics.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/LayerMerge.java`. Keep the [case table](../code/chapter-28/specifications/cases.md) and [test reader](../code/chapter-28/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class LayerMerge {
    public static String run(String input) {
        String scalar = "default";
        var facts = new ArrayList<String>();
        for (String token : input.split(" ")) {
            String[] p = token.split("/");
            if (!p[0].equals("-")) scalar = p[0];
            if (!p[1].equals("-")) facts.add(p[1]);
        }
        return scalar + ":" + String.join(",", facts);
    }
}
```

## 28.5 Can a scalar edit erase a team fact?

Enumerate every subset of five contributors. The final scalar names the last layer while facts retain the entire sequence. Even two correct instructions can conflict after a merge, so read the result aloud before adopting it.

Run the [generated checks](../code/chapter-28/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for s0/f0 s1/f1 s2/- s3/- s4/-
Expected s4:f0,f1, saw s4:f1
Checks = 32, failures = 26
```

The reference result is `Checks = 32, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = LayerMerge.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int mask = 0; mask < 32; mask++) {
            var tokens = new StringJoiner(" ");
            var facts = new StringJoiner(",");
            for (int i = 0; i < 5; i++) {
                boolean add = (mask & (1 << i)) != 0;
                tokens.add("s" + i + "/" + (add ? "f" + i : "-"));
                if (add) facts.add("f" + i);
            }
            expect(tokens.toString(), "s4:" + facts);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 28.6 A review of the proposed customization

**One fact says to summarize briefly. Another asks for full evidence. Which wins?** The list operation has no idea whether the two statements conflict. Both survive. Decide whether the human-facing summary can remain brief while a separate evidence file records details. If that is the decision, write it as one coherent instruction and remove the conflicting copies.

**Should the whole team commit the personal file so everyone sees the problem?** Preserve a sanitized reproducer in a workshop or test directory. A personal override can contain unrelated preferences. Shipping it as team configuration obscures the ownership question.

**How do we detect a regression?** Save the expected route and ordered facts for a clean team profile and a deliberate personal override. Check both after updating the installation. Include the case where the personal file is removed. Recovery deserves the same attention as activation.

The next customization needs to reach two roles. Copying the same sentence into two files seems harmless until the business revises only one copy.

[← Chapter 27](chapter-27.md) · [Contents](contents.md) · [Chapter 29 →](chapter-29.md)
