# Chapter 29 · Sharing BMAD Rules Across Selected Roles

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part VI · Customizing and Extending BMAD

[← Chapter 28](chapter-28.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-29/README.md) · [Chapter 30 →](chapter-30.md)

## 29.1 A sentence with two owners

The product manager says a denied transfer preserves the original invitation. The architect says a denied transfer preserves the current owner. Both statements sound reassuring. They permit different software.

A developer implements the second statement literally. Anika cannot take the case, Meera remains responsible, and Ravi's invitation disappears. The team has rediscovered HAND-3's original defect through a new path.

The review team wants the same complete sentence in the PM's discussion and in the architect's design review. They also want to know where that sentence does *not* appear. A rule distributed to every skill could turn a warehouse-specific assumption into guidance for an unrelated task.

![A control role reveals an accidental match that two positive tests would miss.](images/chapter-29/decision.png)

*Figure 29.1 · A control role reveals an accidental match that two positive tests would miss.* [Mermaid source](images/chapter-29/decision.mmd)

## 29.2 Write the audience before the rule

Our target list is deliberately small. The PM needs to preserve the business consequence. The architect needs to ensure a rejected mutation cannot consume an offer. The developer still receives the rule through the approved story. We use that role as a control for this configuration experiment.

| Installed role | Expected copies from this rule | Question to ask |
| :--- | :--- | :--- |
| bmad-agent-pm | 1 | Can the original target accept after a denial? |
| bmad-agent-architect | 1 | Which persisted fields must stay unchanged? |
| bmad-agent-dev | 0 | Does this role receive an unintended standing fact? |

A zero for the third row says nothing about whether the developer is allowed to ignore the story. It means the cross-skill customization did not distribute this particular fact to the developer profile.

### Inspect the actual schema

Open `references/central-and-rules.md` under the installed `bmad-customize` skill. In the workshop snapshot, a cross-skill rule matches skill directory names. The rule may supply fields from the target's shipped schema. An unsupported field can be skipped with a diagnostic. That makes warning inspection a real part of the test.

[rules.toml](../code/chapter-29/workshop/rules.toml)

```toml
[[rules]]
id = "north-ownership"
match = ["bmad-agent-pm", "bmad-agent-architect"]

[rules.agent]
persistent_facts = ["A rejected transfer leaves the owner and pending recipient unchanged."]
```

The selected roles expose `agent.persistent_facts`. The `bmad-build` example used `workflow.persistent_facts`. The names look similar. Look at the parent table before deciding they are interchangeable.

## 29.3 Compare all three resolved profiles

Continue with Chapter 28's PowerShell variables. The following copy refuses to replace a rules file. Keep the workshop isolated from any existing team rules.

```powershell
[IO.File]::Copy("$book\code\chapter-29\workshop\rules.toml","$custom\rules.toml",$false)
foreach ($role in 'pm','architect','dev') {
    $skill = Join-Path $skills "bmad-agent-$role"
    uv run $resolve --project-root $project --skill $skill --check --no-workspace
    $raw = uv run $resolve --project-root $project --skill $skill --key agent --no-workspace
    if ($LASTEXITCODE -ne 0) { throw "Resolution failed for $role" }
    $facts = ($raw | ConvertFrom-Json).agent.persistent_facts
    Write-Output "$role"
    $facts
}
```

Read the output twice. First search for the exact shared sentence. Then read the surrounding facts. A matching sentence can coexist with an older fact that permits a manager to cancel all pending offers after a denial. Exact matching can establish delivery. It cannot reconcile conflicting business rules.

### Rehearse a real conversation

Start a fresh PM session using `/bmad-agent-pm`. Describe Anika's attempted acceptance and ask what Ravi can do next. Then start a separate `/bmad-agent-architect` session with the same scenario. Ask which records can change. Avoid showing either role the other's answer during the first pass.

The two answers should differ in useful ways. The PM might describe the uninterrupted opportunity for Ravi to accept. The architect might distinguish an append-only audit observation from the business revision of the offer. Both should preserve the pending target and owner.

If the architect proposes increasing the business revision to record the denial, replay C08 from Chapter 25. The well-intentioned audit change can invalidate Ravi's existing request. Give the audit record its own identity and make the business transition rule explicit.

## 29.4 Java workshop · RoleScope

**Working directory** · [code/chapter-29](../code/chapter-29/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each observation is a role name and the number of copies of the shared rule in its resolved facts. The inventory contains unique names. pm and architect require one copy each. Every other role requires zero.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | pm/1 architect/1 | OK | Both targets |
| C02 | pm/1 architect/1 dev/1 | CHECK dev | Overbroad match |
| C03 | pm/1 | CHECK architect | Missing target |
| C04 | pm/0 architect/0 | CHECK architect,pm | Neither receives rule |
| C05 | pm/1 architect/2 | CHECK architect | Duplicate fact |
| C06 | dev/0 pm/1 architect/1 | OK | Control unaffected |
| C07 | dev/1 pm/0 architect/1 | CHECK dev,pm | Two faults |
| C08 | pm/1 architect/1 po/1 qa/1 | CHECK po,qa | Two unintended targets |

**Claude Code review brief**

> Read the audience table as a contract. Construct one configuration that passes both positive assertions but fails a negative assertion. Explain how repeated inherited rules would appear.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-29/starter/RoleScope.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected CHECK dev, saw OK
PASS C03
PASS C04
PASS C05
PASS C06
FAIL C07 expected CHECK dev,pm, saw CHECK pm
FAIL C08 expected CHECK po,qa, saw OK
Cases = 8, failures = 3
```

The starter keeps track of missing targets and ignores unexpected additions. A rule that matches every role could therefore pass. Track both kinds of discrepancy. Initialize the error set with all required roles so an absent observation cannot pass silently.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/RoleScope.java`. Keep the [case table](../code/chapter-29/specifications/cases.md) and [test reader](../code/chapter-29/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class RoleScope {
    public static String run(String input) {
        var required = Set.of("pm", "architect");
        var errors = new TreeSet<>(required);
        for (String value : input.split(" ")) {
            var p = value.split("/");
            int observed = Integer.parseInt(p[1]);
            int wanted = required.contains(p[0]) ? 1 : 0;
            if (observed == wanted) errors.remove(p[0]);
            else errors.add(p[0]);
        }
        return errors.isEmpty() ? "OK" : "CHECK " + String.join(",", errors);
    }
}
```

## 29.5 What happens when the team adds a role?

Introduce unfamiliar role names as controls. A pattern that looks selective today can begin matching new roles after an upgrade. The check protects the declared scope only for the inventory you supply.

Run the [generated checks](../code/chapter-29/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for pm/1 architect/1 helper1/1
Expected CHECK helper1, saw OK
Checks = 36, failures = 18
```

The reference result is `Checks = 36, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = RoleScope.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 18; i++) {
            String role = "helper" + i;
            expect("pm/1 architect/1 " + role + "/0", "OK");
            expect("pm/1 architect/1 " + role + "/1", "CHECK " + role);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 29.6 A choice about future roles

A teammate proposes matching `bmad-agent-*` because it is shorter. Open a list of installed skill names and write down the extra people that pattern would reach. Now imagine a future role that reviews commercial proposals. Does that role need a standing rule about warehouse transfer state?

An explicit list requires deliberate maintenance when a new role arrives. A wildcard automatically expands the audience. Choose the maintenance cost you prefer. For North, missing a future audience prompts a visible decision. Unexpected distribution would be harder to notice.

**Exercise.** A developer adds the same sentence directly to the PM override. Both sources agree. Should the check fail? Under the local one-copy convention, yes. Duplication matters because a later edit can leave two different versions active. Remove the redundant declaration and run the resolver again.

**Exercise.** The control role reports no matching fact. What has been proved about an actual response? Only the inspected profile has been checked. The model may learn the rule from project instructions or a story. A conversation is a separate behavioral test.

The team now shares a rule. It still needs a dependable way to ask for the losing example when a new product document is written.

[← Chapter 28](chapter-28.md) · [Contents](contents.md) · [Chapter 30 →](chapter-30.md)
