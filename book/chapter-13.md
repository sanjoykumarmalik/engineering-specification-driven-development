# Chapter 13 · Workflow State, Approval and Revision Binding

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part III · Internal Architecture of SDD Frameworks

[← Chapter 12](chapter-12.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-13/README.md) · [Chapter 14 →](chapter-14.md)

## 13.1 The approval that followed the branch

On Monday morning a reviewer approves North's change. At lunchtime a developer pushes a small correction to the same branch. The test suite runs again and passes. The release page shows a green test result beside a green approval.

The two green marks describe different versions of the code.

The reviewer may be happy to approve the correction. That is a decision she has not made yet. A framework needs a language for expressing exactly what the earlier approval covered.

![Readiness depends on evidence about one candidate.](images/chapter-13/decision.png)

*Figure 13.1 · Readiness depends on evidence about one candidate.* [Mermaid source](images/chapter-13/decision.mmd)

## 13.2 Bind decisions to an object the reviewer can identify

A branch is a moving reference. A story number can span several pull requests. A test run may refer to a merge candidate that differs from the developer's checkout. The release mechanism needs a stable description of the actual candidate.

For the exercise, every edit increments an integer. A real record might identify the source revision, packaged artifact, policy revision, build configuration and relevant dependency set. A review of source alone may not authorize deployment of an artifact assembled with a different configuration.

| Event | Effect in North's teaching policy |
| :--- | :--- |
| Successful test | Record the current candidate as tested. |
| Approval | Accept only after a current successful test. |
| Edit | Move to a new candidate. Earlier records remain historical. |
| Failure | Revoke test and approval evidence for readiness. |
| Readiness query | Require both records to match the current candidate. |

An approval that arrives before tests is ignored. That is a local policy, not a universal rule. Another organization could preserve the review while waiting for tests. Write a distinguishing history before adopting either approach.

## 13.3 Prepare for events arriving late

The model applies events synchronously. In a service, the successful result for revision 6 might arrive after revision 7 has become current. Never stamp an incoming test result with whatever revision happens to be on screen. Keep the tested subject in the evidence record and compare it with the candidate when evaluating readiness.

Consider two builds of the same revision. A failed run follows a successful one. North requires investigation and renewed approval. A rerun can be legitimate after an infrastructure outage. Preserve both results and the reason for superseding the earlier decision. Otherwise repeated attempts can eventually erase a real intermittent failure from the dashboard.

### When approval and publication race

A reviewer approves revision 17 at 14:03. The release worker checks readiness at 14:04. A developer pushes revision 18 at 14:05. At 14:06 the worker fetches the latest successful package from the branch.

Even a flawless readiness calculation at 14:04 cannot establish what the worker fetched two minutes later. The worker needs the exact package identity authorized by the decision. Depending on the team's policy, it may also need to confirm that the candidate is still eligible at the moment publication becomes effective.

Two reasonable policies lead to different answers.

| Release policy | What happens to approved revision 17 after revision 18 appears? |
| :--- | :--- |
| Release a selected immutable candidate | Revision 17 can proceed if its authorization remains valid. |
| Release only the current head | Stop and reassess the current candidate. |

Neither policy permits substituting revision 18 under the authority granted to revision 17. The Java model uses current-head readiness. A release train that deliberately promotes an older tested package would need to represent the selected candidate separately from the latest edit.

Ask the operator to retrieve the evidence for a release from last Thursday. If the only available view shows today's branch and today's successful checks, the system cannot explain Thursday's decision. Preserve the decision event, the identities it evaluated and the exact subject that was published. A later revocation can coexist with an accurate historical account.

## 13.4 Lab · Revoke approval without destroying history

Open `code/chapter-13` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-13/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

One ordered history ending in ASK. EDIT advances a local revision. TEST means a trusted success, FAIL revokes evidence, APPROVE represents a verified independent decision, and ASK queries readiness. Events are supplied by the fixture.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | ASK | BLOCK@0 | No evidence |
| C02 | TEST APPROVE ASK | READY@0 | Review covers current revision |
| C03 | TEST APPROVE EDIT TEST ASK | BLOCK@1 | Successful retest cannot carry approval |
| C04 | APPROVE TEST ASK | BLOCK@0 | Premature approval ignored |
| C05 | TEST APPROVE FAIL TEST ASK | BLOCK@0 | Revocation requires new approval |
| C06 | TEST APPROVE EDIT TEST APPROVE ASK | READY@1 | Reapproved candidate |
| C07 | TEST EDIT APPROVE ASK | BLOCK@1 | Old tests |
| C08 | EDIT EDIT TEST APPROVE ASK | READY@2 | Multiple edits |

### Review with Claude Code

> Predict C03 and C05 separately. Which one changes the revision? Which one revokes evidence without an edit? Identify the condition that would accidentally accept an old review.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-13/starter/Gate.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected BLOCK@1, saw READY@1
PASS C04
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

The starter checks that some approval exists. C03 passes the retest but still carries the earlier approval. Compare the approved revision with the current revision. Preserve the failure branch because C05 demonstrates a separate revocation path.

### Verify the change

Edit only `work/Gate.java` for the repair. Leave the approved cases and [runner](../code/chapter-13/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-13/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class Gate {
    public static String run(String input) {
        int revision = 0, tested = -1, approved = -1;
        String result = "NONE";
        for (String e : input.split(" ")) {
            switch (e) {
                case "EDIT" -> revision++;
                case "TEST" -> tested = revision;
                case "FAIL" -> { tested = -1; approved = -1; }
                case "APPROVE" -> { if (tested == revision) approved = revision; }
                case "ASK" -> result = (tested == revision && approved == revision)
                        ? "READY" : "BLOCK";
                default -> throw new IllegalArgumentException(e);
            }
        }
        return result + "@" + revision;
    }
}
```

### Additional experiment · Which approval did you actually reuse?

An editor corrects a typo after approval. The build reruns automatically and passes. A release operator sees a successful build and an approval badge. Do those two facts refer to the same revision?

Generate an approved baseline followed by one or more edits. Test three endings. A new test alone must block. Approval attempted before the new test must also block because it lacked current evidence. A new test followed by approval restores readiness. That final positive control catches a gate that simply refuses every edit.

A finer policy could allow selected documentation changes to preserve approval. Give that policy a scope, an owner and independent evidence that the released inputs are unchanged. Without those elements a seemingly harmless exception becomes a way to approve one candidate and ship another.

Run [the experiment](../code/chapter-13/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for TEST APPROVE EDIT TEST ASK
Expected BLOCK@1, saw READY@1
Checks = 60, failures = 40
```

**Reference observation**

```text
Checks = 60, failures = 0
```

The [PowerShell runner](../code/chapter-13/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Gate.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int edits = 1; edits <= 20; edits++) {
            String prefix = "TEST APPROVE " + "EDIT ".repeat(edits);
            expect(prefix + "TEST ASK", "BLOCK@" + edits);
            expect(prefix + "APPROVE TEST ASK", "BLOCK@" + edits);
            expect(prefix + "TEST APPROVE ASK", "READY@" + edits);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 13.5 From a Boolean to an explanation

The output says BLOCK. An operator also needs to know which evidence was missing. Return structured reasons for stale tests, absent review, failed policy and a changed candidate. A release dashboard can show the most actionable reason and link to the full decision.

The last query is a read. Another edit could land immediately afterwards. A deployment controller must tie the authorized action to the reviewed candidate, or recheck atomically at execution. A ticket with a green screenshot is insufficient.

## 13.6 Exercises and review notes

**1. Delay a test result.** Extend TEST to carry its subject. Run EDIT followed by a success for the old revision. Readiness must remain blocked.

**2. Replace the review policy.** If an additional reviewer becomes mandatory, record the policy revision that applied and decide which outstanding approvals survive.

**3. Add a reviewer identity.** The current event assumes authenticated approval. A production test should show how the controller rejects self-approval where independence is required.

Once a candidate becomes eligible, execution can still stop halfway through. Next we will give a workflow enough memory to recover from an ambiguous outcome.

[← Chapter 12](chapter-12.md) · [Contents](contents.md) · [Chapter 14 →](chapter-14.md)
