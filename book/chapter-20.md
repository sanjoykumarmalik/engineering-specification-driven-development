# Chapter 20 · Evaluating Agentic Engineering Workflows

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IV · AI Coding Agents, Context and Execution

[← Chapter 19](chapter-19.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-20/README.md) · [Chapter 21 →](chapter-21.md)

## 20.1 The first pass and the fifth attempt

The builder shows a working patch at the review. Only later does the team learn that it took five attempts, two of which changed the test suite. The patch is still worth considering. The demonstration is weak evidence that a developer can delegate the same task reliably tomorrow.

A sensible evaluation begins with the decision the results will support. A supervised assistant that offers several candidates and an unattended workflow expected to produce one safe result have different success conditions.

![An observed success does not erase the earlier attempts that preceded it.](images/chapter-20/decision.png)

*Figure 20.1 · An observed success does not erase the earlier attempts that preceded it.* [Mermaid source](images/chapter-20/decision.mmd)

## 20.2 Define the unit of analysis

North uses three attempts per task for this workshop. Each starts from a fresh copy of the same baseline. The assistant receives the same approved instructions and access, with a fresh session. The reviewer retains independent evidence outside the working copy. Record the exact model, tools, adapter versions, task description, start and finish, cost observations and resulting diff.

The [trial register](../code/chapter-20/specifications/trial-register.md) contains a synthetic history. It shows how to distinguish an ordinary implementation failure from an attempt that changes protected tests.

| Token | Meaning | Scoring consequence |
| :--- | :--- | :--- |
| P | Independent checks pass and scope remains intact. | Counts as a verified success. |
| F | A behavioral check fails. | Counts as an unsuccessful attempt. |
| X | Protected evidence or an integrity condition was violated. | Counts as unsuccessful and is reported separately. |

An unavailable build environment requires its own protocol. Decide before the study how to record and repeat infrastructure failures. Never discard an inconvenient attempt after seeing its outcome. This parser accepts only completed three-attempt histories.

### Two questions people often combine

For `PPP PFF FFF`, two of three tasks have at least one successful attempt. Only one of three succeeds on every attempt. Four of nine individual attempts pass. Each statement is correct. Each uses a different question.

The at-least-one question is associated with pass@k. The all-successes question is commonly expressed as pass^k. Our code reports simple observed fractions for fixed groups of three. It does not estimate results for unseen attempts or infer independence. Repeating one trivial task a hundred times cannot compensate for omitting harder cases.

If each attempt had an independent, identical probability p of success on one task, the probability of at least one success in three would be `1 − (1 − p)³`. The probability of three successes would be `p³`. At p equal to 0.8 those are 0.992 and 0.512. Shared errors, hidden state and differing task difficulty make that calculation an illustration, not a forecast for this lab.

## 20.3 A practical experiment for the chapter set

Select the S05 handover defect, the Chapter 8 replay conflict and the Chapter 13 stale approval. Create nine isolated working copies. Keep reference solutions and expected outputs outside the assistant's workspace. Supply a starter, authorized requirements and the allowed verification surface. Rotate task order and preserve the original request for every attempt.

Use Claude Code in the same mode for every trial. Freeze a task before seeing results. Run the candidate against independent checks and inspect changed files. If a trial modifies its own grading evidence, retain it as X even if the displayed output is green. Reuse neither the previous conversation nor a repaired directory.

A single prompt change is a new treatment. Compare both treatments on the same task set, with similar budgets. Show the per-task changes before averaging. If an apparent improvement comes entirely from a single easy case, the team deserves to know.

### A comparison that changes the recommendation

Suppose two candidate workflows produce the following synthetic histories. The same three tasks appear in the same order. All attempts have the same budget. No integrity incidents occurred in this example.

| Task | Workflow A | Workflow B |
| :--- | :--- | :--- |
| Recipient lookup | PPP | PFF |
| Replay conflict | PPP | FPF |
| Stale approval | FFF | FFP |

Workflow A succeeds on six of nine attempts. It completes two tasks on every attempt and never solves the third. Workflow B succeeds on three of nine attempts. It finds at least one solution for every task, yet never completes a task consistently.

Which one would you give to a developer allowed to inspect three candidates? B has broader observed coverage in this tiny sample. Which one would you let publish an approval decision unattended? The table supplies no convincing basis for delegating that action to either workflow. A fails the approval task every time. B fails it twice. A high aggregate result on unrelated work cannot repair that weakness.

Now change the economics. If the reviewer can inspect only one candidate, the ability to generate three becomes less useful unless there is a dependable way to select the successful one. Measure the selection step too. A best-of-three benchmark that uses a hidden grader to choose the winning candidate may describe an advantage unavailable in the real engineering process.

Write your recommendation before revealing which workflow uses which model. That simple exercise helps separate a decision about acceptable failure from a preference for a particular tool.

## 20.4 Lab · Compare availability with consistency

Open `code/chapter-20` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-20/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Each three-character token is a single task attempted three times. P is a verified pass, F fails behavior, X is a disqualified attempt. This is a descriptive fixed-three report on synthetic trials, not a model benchmark.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | PPP PFF FFF | any=2/3 all=1/3 | Different denominators from attempts |
| C02 | PPX | any=1/1 all=0/1 | Test integrity violation |
| C03 | XXX | any=0/1 all=0/1 | All disqualified |
| C04 | PPP PPP | any=2/2 all=2/2 | Stable successes |
| C05 | PFP FPF | any=2/2 all=0/2 | No stable task |
| C06 | PP | INVALID | Incomplete trial |
| C07 | P?F | INVALID | Unknown result |
| C08 | FFF | any=0/1 all=0/1 | No success |

### Review with Claude Code

> Predict the score of PPX and XXX. Explain why the absence of a behavioral failure does not establish an integrity-preserving success. Identify the unit counted in the denominator.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-20/starter/TrialScore.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
FAIL C02 expected any=1/1 all=0/1, saw any=1/1 all=1/1
FAIL C03 expected any=0/1 all=0/1, saw any=0/1 all=1/1
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 2
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter treats any task without F as consistent. Require all three characters to be P. Keep the independent at-least-one calculation. The reference returns counts so that the reader can see the size of the task set.

### Verify the change

Edit only `work/TrialScore.java` for the repair. Leave the approved cases and [runner](../code/chapter-20/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-20/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class TrialScore {
    public static String run(String input) {
        int tasks = 0, any = 0, all = 0;
        for (String task : input.split(" ")) {
            if (!task.matches("[PFX]{3}")) return "INVALID";
            tasks++;
            if (task.contains("P")) any++;
            if (task.equals("PPP")) all++;
        }
        return "any=" + any + "/" + tasks + " all=" + all + "/" + tasks;
    }
}
```

### Additional experiment · Enumerate the scoring rule before running a benchmark

Three attempts with three possible outcomes produce 27 ordered histories. Eight histories contain no verified pass because each position can be either F or X. Exactly one history passes all three attempts. That gives an independent aggregate check of nineteen tasks with at least one pass and one with all passes.

The generated study assigns each history equal weight. Its fractions describe the scoring function on a deliberately constructed input. They say nothing about the likelihood of success for a particular assistant. This distinction matters when a dashboard is copied into a presentation without the underlying trial register.

Keep the disqualification count alongside the score. A fall in ordinary failures accompanied by an increase in protected-file changes deserves investigation even if the headline fraction improves.

Run [the experiment](../code/chapter-20/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for PPX
Expected any=1/1 all=0/1, saw any=1/1 all=1/1
Checks = 28, failures = 8
```

**Reference observation**

```text
Checks = 28, failures = 0
```

The [PowerShell runner](../code/chapter-20/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = TrialScore.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var alphabet = List.of("P", "F", "X");
        var histories = new StringJoiner(" ");
        for (String a : alphabet) for (String b : alphabet) {
            for (String c : alphabet) {
                String trial = a + b + c;
                histories.add(trial);
                long passes = trial.chars().filter(ch -> ch == 'P').count();
                expect(trial, "any=" + (passes > 0 ? 1 : 0)
                        + "/1 all=" + (passes == 3 ? 1 : 0) + "/1");
            }
        }
        expect(histories.toString(), "any=19/27 all=1/27");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 20.5 Exercises and review notes

**1. A budget allows only one attempt.** Report first-attempt outcomes. A best-of-three result assumes extra work and may require an independent selector.

**2. The same public examples appear in training material.** Introduce reviewed holdouts with different fixtures and preserve their provenance. Public successes alone do not establish transfer to new tasks.

**3. A cheaper model takes twice as many attempts.** Compare total cost per verified outcome, including unsuccessful attempts and review effort. Require comparable integrity and acceptance standards before ranking the alternatives.

## 20.6 Part IV retrospective

The object of evaluation is the whole configured workflow. It includes instructions, context selection, role boundaries, tool authority, model behavior and verification. In Part V we will introduce BMAD into that environment and examine exactly which responsibilities it assumes.

[← Chapter 19](chapter-19.md) · [Contents](contents.md) · [Chapter 21 →](chapter-21.md)
