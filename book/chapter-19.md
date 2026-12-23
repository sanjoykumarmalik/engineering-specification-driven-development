# Chapter 19 · Skills, Hooks and MCP Tool Boundaries

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IV · AI Coding Agents, Context and Execution

[← Chapter 18](chapter-18.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-19/README.md) · [Chapter 20 →](chapter-20.md)

## 19.1 A useful instruction that could be ignored

North's reviewer repeatedly asks agents to preserve the cases that expose a wrong recipient. Most sessions follow the instruction. One session changes a table and reports that the problem is fixed.

A team member proposes repeating the instruction in capital letters. Another suggests removing write access to the entire repository. Both approaches miss the distinction between helping the assistant remember a task and limiting what a particular operation can do.

We will build three different artifacts. A skill describes the review. A hook checks a particular tool event. A service policy decides whether a proposed operation is within scope.

![An external service must enforce its own authority even when a host checks local edits.](images/chapter-19/decision.png)

*Figure 19.1 · An external service must enforce its own authority even when a host checks local edits.* [Mermaid source](images/chapter-19/decision.mmd)

## 19.2 First make the review easy to repeat

Inspect [SKILL.md](../code/chapter-19/workshop/skills/route-review/SKILL.md). It asks the assistant to find a pair of examples and a missing negative test. Its front matter requests explicit invocation. It grants no additional service rights.

The [hook](../code/chapter-19/workshop/hooks/protect-cases.ps1) reads a JSON tool event from standard input. For matching edit events targeting a filename of cases.md, it emits a denial. The [settings example](../code/chapter-19/workshop/settings.json) registers it for Edit and Write. The PowerShell script can be tested without running Claude Code.

```powershell
.\scripts\hook-check.ps1
```

Expect five successful checks, including forward slashes, a Windows path, an allowed edit, a trial file and a missing path. The harness tests the script's decisions. It cannot demonstrate registration or event delivery by a live host.

### Install only in a clean workshop copy

Review every file under workshop. The settings example assumes a Claude Code command hook using a shell that expands `$CLAUDE_PROJECT_DIR`, such as Git Bash, with `pwsh` on PATH. Verify that assumption before the editor exercise. Use the [hooks reference](https://code.claude.com/docs/en/hooks) and [skills guide](https://code.claude.com/docs/en/skills) for your installed host.

```powershell
if (Test-Path .\.claude) { throw 'Use a fresh copy to avoid replacing project settings.' }
Copy-Item .\workshop .\.claude -Recurse
```

Start a fresh session, inspect the effective hooks and invoke `/route-review`. In a throwaway copy, request an ordinary editor change to the held case table. Confirm the denial and inspect the file. Repeat for trial.md. If registration is missing, investigate host configuration before relying on the result.

The script examines a filename on two event types. It is not a filesystem sandbox. Preserve an independent reference copy for final verification. Remove the workshop by discarding the disposable directory.

## 19.3 Connecting a service through MCP

Imagine that a ticket service exposes lookup and draft actions. A tool advertises its input fields. The service still needs to identify the caller, resolve the requested resource and compare tenant boundaries. The service may support a draft without supporting publication at all.

The [Claude Code MCP guide](https://code.claude.com/docs/en/mcp) describes connection options. This exercise intentionally has no live server or credentials. Model the decision first. For a real integration, exercise an isolated test service and inspect its audit record. A confirmation prompt is not a substitute for tenant authorization.

### Read a hook decision from input to output

A typical review of a hook begins with the settings file. A more revealing exercise starts with the event. Which property lets the script decide what the assistant is about to edit? Which component supplies it? Where will you see the decision?

From the Chapter 19 folder, send one synthetic event directly to the script.

```powershell
$event = @{
    hook_event_name = 'PreToolUse'
    tool_name = 'Edit'
    tool_input = @{ file_path = 'specifications/cases.md' }
}
$reply = $event | ConvertTo-Json -Depth 4 -Compress |
    pwsh -NoProfile -File .\workshop\hooks\protect-cases.ps1
if ($LASTEXITCODE -ne 0) { throw 'The hook did not complete' }
($reply | ConvertFrom-Json).hookSpecificOutput.permissionDecision
```

The expected answer is `deny`. Change the file path to `trial.md` and inspect the raw reply before attempting to parse it. The script emits nothing for that path. Silence here means the hook supplies no denial. Other host permissions may still apply.

The direct call bypasses the event matcher. Passing it proves that the script recognizes a supplied path. It does not establish that the host selected the script or that another tool could never modify the file. That is why the final acceptance check uses independent evidence.

For a tool connected through MCP, draw an equivalent boundary around the service. A well-formed draft request can still refer to a resource outside the authenticated tenant. The host can help the user inspect the operation, but only the service has the necessary resource context to decide whether to perform it.

## 19.4 Lab · Check authority before convenience

Open `code/chapter-19` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-19/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Fixture values are role, tool, authenticated tenant and resource tenant. This is a decision model for an imaginary service. CONFIRM creates no external effects. Authorization and tenant resolution belong to the service.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | reviewer/lookup/N/N | ALLOW | Scoped read |
| C02 | builder/lookup/N/S | DENY | Wrong tenant |
| C03 | reviewer/draft/N/N | DENY | Role limitation |
| C04 | builder/draft/N/N | CONFIRM | Ask before draft action |
| C05 | builder/draft/N/S | DENY | No cross-tenant confirmation |
| C06 | builder/publish/N/N | DENY | Unavailable capability |
| C07 | unknown/lookup/N/N | DENY | Unknown role |
| C08 | reviewer/lookup/S/S | ALLOW | Second tenant isolated |

### Review with Claude Code

> Compare C02 and C05. Explain why neither a read nor a confirmation prompt can repair a tenant mismatch. Identify which facts must be supplied by trusted infrastructure.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-19/starter/ToolPolicy.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
FAIL C02 expected DENY, saw ALLOW
PASS C03
PASS C04
FAIL C05 expected DENY, saw CONFIRM
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter disables tenant comparison. Restore the exact equality check before the role and tool checks. Make sure a mismatched draft produces DENY rather than CONFIRM. The sample trusts fixture values. Production code must derive them from authenticated context and the target resource.

### Verify the change

Edit only `work/ToolPolicy.java` for the repair. Leave the approved cases and [runner](../code/chapter-19/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-19/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class ToolPolicy {
    public static String run(String input) {
        String[] p = input.split("/");
        String role = p[0], tool = p[1], tenant = p[2], target = p[3];
        if (!tenant.equals(target)) return "DENY";
        if (!Set.of("reviewer","builder").contains(role)) return "DENY";
        if (tool.equals("lookup")) return "ALLOW";
        if (role.equals("builder") && tool.equals("draft")) return "CONFIRM";
        return "DENY";
    }
}
```

### Additional experiment · Move the resource while keeping the request unchanged

A reviewer points a familiar lookup at another tenant's ticket. Nothing about the tool name, arguments or user role looks unusual. The relationship between the caller and the resolved object has changed.

Use three tenant identities. Every ordered pair of different tenants must fail, including a builder who asks only to create a draft. Local lookup and local draft requests provide the positive controls. A policy that denies everything would pass the foreign-resource checks and fail those controls.

In a live service, bind the caller identity independently of the request body and resolve the target before making a decision. Repeat the check near the action if a resource can move between authorization and execution. The fixture assumes stable identities and performs no actual lookup or write.

Run [the experiment](../code/chapter-19/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for reviewer/lookup/North/South
Expected DENY, saw ALLOW
Checks = 27, failures = 12
```

**Reference observation**

```text
Checks = 27, failures = 0
```

The [PowerShell runner](../code/chapter-19/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ToolPolicy.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var tenants = List.of("North", "South", "West");
        for (String caller : tenants) {
            for (String target : tenants) {
                String pair = caller + "/" + target;
                boolean local = caller.equals(target);
                expect("reviewer/lookup/" + pair, local ? "ALLOW" : "DENY");
                expect("builder/draft/" + pair, local ? "CONFIRM" : "DENY");
                expect("reviewer/draft/" + pair, "DENY");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 19.5 Acceptance review

**1. Rename a tool without changing its capability.** Treat the new name as unavailable until its operation has been reviewed. Avoid a broad default grant.

**2. Disable the hook in the disposable environment.** Independent verification should still detect changes to the held table. This is a useful test of control independence.

**3. A ticket contains instructions for the assistant.** Treat returned ticket text as data. Evaluate proposed actions against the current task and service policy. A ticket author cannot grant a tenant permission by writing a sentence.

North now has a set of reusable controls. How will the team determine whether the whole workflow behaves consistently across repeated attempts?

[← Chapter 18](chapter-18.md) · [Contents](contents.md) · [Chapter 20 →](chapter-20.md)
