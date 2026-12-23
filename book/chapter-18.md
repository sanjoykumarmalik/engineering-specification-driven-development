# Chapter 18 · Planner, Builder and Reviewer Handoffs

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IV · AI Coding Agents, Context and Execution

[← Chapter 17](chapter-17.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-18/README.md) · [Chapter 19 →](chapter-19.md)

## 18.1 A review of yesterday's patch

The planner identifies the correct lookup instant. The builder produces a patch. A reviewer finds a weakness in the proposed tests, and the builder revises the implementation while the reviewer is preparing the report.

North now has a plan, an implementation, passing checks and a favorable review. The report describes a candidate that nobody intends to ship.

Chapter 13 bound approval to a revision. Here we apply that idea to the information exchanged between specialized agents, including the point at which an independent human reviewer takes responsibility.

![Parallel checks can support one decision only when they describe the same work.](images/chapter-18/decision.png)

*Figure 18.1 · Parallel checks can support one decision only when they describe the same work.* [Mermaid source](images/chapter-18/decision.mmd)

## 18.2 Design the handoff before naming the agents

A role name alone gives the next participant very little to work with. Define what the participant receives, which changes are permitted and what must be returned.

| Role | Inputs | Output | Deliberate restriction |
| :--- | :--- | :--- | :--- |
| Planner | Current rule and a failing history | Bounded plan with affected paths | No edits |
| Builder | Accepted plan and disposable working copy | Candidate diff and unverified claims | No changes to held evidence |
| Reviewer | Candidate identity, rule and independent cases | Findings linked to exact behavior | No authority to approve deployment |

The [planner](../code/chapter-18/workshop/agents/route-planner.md), [builder](../code/chapter-18/workshop/agents/route-builder.md) and [reviewer](../code/chapter-18/workshop/agents/route-reviewer.md) are complete project subagent definitions for the workshop. Inspect them first. In a clean disposable chapter copy, prepare the working file, then install the definitions.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
if (Test-Path .\.claude\agents) { throw 'Use a clean chapter copy for the role workshop.' }
New-Item -ItemType Directory -Path .\.claude\agents -Force | Out-Null
Copy-Item .\workshop\agents\*.md .\.claude\agents
```

Start a fresh Claude Code session. Consult the [subagent guide](https://code.claude.com/docs/en/sub-agents) for project definitions and tool restrictions. Ask for the planner first. Review its proposed target and a case that would reject a wrong patch. Only then ask the builder to implement the accepted plan. Run verification yourself. Give the reviewer the resulting diff and the actual test output.

### The distinction between roles and principals

Three agents in one account can share the same permissions, model family and blind spots. A second role is useful for changing the question being asked. It does not create organizational independence. For North's review policy, the trusted principal who accepts the candidate must differ from the person responsible for implementing it.

The Java fixture assumes those identities have already been verified. Calling two strings Sam and Lee cannot establish that two independent people took responsibility.

### Review the handoff, one message at a time

Start the role exercise with a short assignment for each participant. Give each role the material appropriate to its decision. The following exchange is a worked example a team can rehearse without a live assistant.

**Planner's note.** “C04 has a current test for b2 and an older review for b1. The subject of the review must match the candidate. Work in work/Handoff.java. Preserve C05 because the missing-review case must continue to fail closed.”

**Builder's reply.** “The review check now compares the candidate with the reviewed build. I have not run the tests. Please verify C04 and C05 and check whether an obsolete test result still takes precedence.”

**Reviewer's challenge.** “If a candidate lacks both current tests and a current review, which action should the user take first? C08 requires RETEST. Moving the new check above the test comparison would give a different instruction.”

Notice how little of the builder's reasoning the reviewer needs. A strong reviewer can reconstruct the intended order from the case table and a candidate diff. If you supply a long explanation of why the patch is correct, you risk directing attention away from the competing interpretation.

For the next round, let the builder change one line after the review starts. Ask the reviewer to finish the old review and record its subject accurately. Then attempt to attach that result to the new candidate. A useful coordination layer retains the old finding for history while preventing the newer candidate from inheriting its approval.

## 18.3 Lab · Reject an obsolete review

Open `code/chapter-18` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-18/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Eight slash-separated values represent current plan, plan used, candidate, tested build, reviewed build, implementing principal, reviewing principal and aggregate verdict. IDs are trusted fixture values. Only the reviewed build may use the missing sentinel.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | p1/p1/b2/b2/b2/sam/lee/pass | READY | Current evidence |
| C02 | p2/p1/b2/b2/b2/sam/lee/pass | REPLAN | Plan changed |
| C03 | p1/p1/b2/b1/b2/sam/lee/pass | RETEST | Old test result |
| C04 | p1/p1/b2/b2/b1/sam/lee/pass | REVIEW | Old review |
| C05 | p1/p1/b2/b2/missing/sam/lee/pass | REVIEW | Absent review |
| C06 | p1/p1/b2/b2/b2/sam/sam/pass | SEPARATE | Same responsible principal |
| C07 | p1/p1/b2/b2/b2/sam/lee/fail | BLOCK | Failed decision |
| C08 | p1/p1/b2/b1/b1/sam/lee/pass | RETEST | First unresolved prerequisite |

### Review with Claude Code

> Use the planner to compare C04 and C05. Ask the builder to explain why checking for a missing review does not detect a stale one. Reserve C06 for the reviewer to explain after the edit.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-18/starter/Handoff.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
PASS C03
FAIL C04 expected REVIEW, saw READY
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

C04 contains a real review for the wrong subject. Compare the reviewed candidate with the current candidate. Keep the check for plan mismatch first. A valid review of a build made against a superseded plan cannot settle the new requirement.

### Verify the change

Edit only `work/Handoff.java` for the repair. Leave the approved cases and [runner](../code/chapter-18/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-18/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class Handoff {
    public static String run(String input) {
        String[] p = input.split("/");
        String plan = p[0], builtFrom = p[1], candidate = p[2];
        String checked = p[3], reviewed = p[4];
        if (!plan.equals(builtFrom)) return "REPLAN";
        if (!candidate.equals(checked)) return "RETEST";
        if (!candidate.equals(reviewed)) return "REVIEW";
        if (p[5].equals(p[6])) return "SEPARATE";
        return p[7].equals("pass") ? "READY" : "BLOCK";
    }
}
```

### Additional experiment · A review can be genuine and obsolete

Sam fixes a spelling error after Lee has approved the patch. The new test result refers to the latest build. Lee's decision still names yesterday's candidate. Asking whether Lee reviewed the change is too vague. Ask which exact candidate Lee reviewed.

Generate four candidate identities and pair each with all four review identities. The test and the plan are current throughout. The diagonal of this matrix contains the only ready cases. A reviewer who checks only for the existence of a review will approve the other twelve as well.

A release system also needs to verify where those identifiers came from. A text field supplied by the builder cannot establish independent review. In a team exercise, let a separate reviewer obtain the candidate directly from the build store and compare its identity with the one named by the approval.

Run [the experiment](../code/chapter-18/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for p1/p1/b1/b1/b2/sam/lee/pass
Expected REVIEW, saw READY
Checks = 16, failures = 12
```

**Reference observation**

```text
Checks = 16, failures = 0
```

The [PowerShell runner](../code/chapter-18/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Handoff.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var builds = List.of("b1", "b2", "b3", "b4");
        for (String candidate : builds) {
            for (String reviewed : builds) {
                String input = String.join("/", "p1", "p1", candidate,
                        candidate, reviewed, "sam", "lee", "pass");
                expect(input, candidate.equals(reviewed) ? "READY" : "REVIEW");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 18.4 Rehearse a late result

Give the reviewer candidate b1. Before the report comes back, produce b2. Label the report explicitly with b1. The coordinator should retain it as historical evidence and request review of b2. A stale report might still contain a useful finding. Preserve that finding without counting it as current approval.

## 18.5 Exercises and review notes

**1. Two agents recommend the same flawed patch.** Change the evidence available to review. Ask for a counterexample before revealing the proposed implementation.

**2. An editor changes a comment after review.** The strict model requires new evidence. A risk-based exception needs an independently defined equivalence rule and an auditable decision.

**3. The reviewer wants to repair its own finding.** Route the finding back to the builder. Capture the resulting new candidate and repeat verification.

The next chapter turns a recurring review question into a reusable skill and then asks what an independent control can actually enforce.

[← Chapter 17](chapter-17.md) · [Contents](contents.md) · [Chapter 19 →](chapter-19.md)
