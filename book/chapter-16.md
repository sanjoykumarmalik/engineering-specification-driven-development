# Chapter 16 · Claude Code and Repository Instructions

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IV · AI Coding Agents, Context and Execution

[← Chapter 15](chapter-15.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-16/README.md) · [Chapter 17 →](chapter-17.md)

## 16.1 A correct change in the wrong file

A developer asks Claude Code to repair North's handover test. The assistant changes the expected recipient from Ravi to Meera. The failing row disappears. The outgoing supervisor starts receiving alerts again.

There are two ways to make an assertion pass. Change the behavior or change the agreement. Sometimes the agreement really is wrong. The question is who authorized a change to it.

Part IV examines the working relationship between an engineer and a coding agent. We use Claude Code as the primary assistant, VS Code on Windows for the workspace, PowerShell for verification and Java for the runnable decisions. The exercise begins with a file the assistant should leave alone.

![Instructions help the assistant choose. The reviewer examines what actually changed.](images/chapter-16/decision.png)

*Figure 16.1 · Instructions help the assistant choose. The reviewer examines what actually changed.* [Mermaid source](images/chapter-16/decision.mmd)

## 16.2 Give Claude Code a clean room to work in

Start with an isolated copy of this chapter. Keep an untouched extraction elsewhere for comparison. Install and sign in to Claude Code using the [VS Code instructions](https://code.claude.com/docs/en/vs-code). If you use the CLI too, check its version in the integrated terminal. For the editorial checks we inspected Claude Code CLI 2.1.353. Your installed editor integration can differ.

```powershell
claude --version
java -version
javac -version
Get-Location
```

The folder you open affects which instructions and files the session can see. Opening the entire book exposes many deliberate starter defects, duplicated class names and completed solutions. A request to repair the nearest Java file becomes unnecessarily ambiguous. Open the extracted chapter folder itself.

The [sample project instructions](../code/chapter-16/workshop/CLAUDE.md) belong at the root of that disposable copy. Read the file first. If a project already has instructions, reconcile them instead of overwriting them.

```powershell
if (Test-Path .\CLAUDE.md) { throw 'Review existing instructions before continuing.' }
Copy-Item .\workshop\CLAUDE.md .\CLAUDE.md
```

Start a fresh session and ask the assistant to identify the allowed edit, independent evidence and verification command. Compare its answer with the file. See [Claude Code memory and project instructions](https://code.claude.com/docs/en/memory) for how instructions are discovered.

## 16.3 Three scopes that should agree

| Scope | North example | How to inspect it |
| :--- | :--- | :--- |
| Task scope | Repair one comparison in the exercise. | Read the approved change. |
| Tool scope | Plan first and review proposed edits. | Inspect the selected mode and permission prompts. |
| Result scope | Only the working Java file changed. | Compare against a clean baseline including new files. |

Plan mode is useful for examining a discrepancy before changing files. After reviewing the proposal, choose an editing mode appropriate to the disposable workspace. The [permission mode guide](https://code.claude.com/docs/en/permission-modes) explains the differences. A file that tells an assistant what to do cannot enforce access to the repository.

If using Git, create the working copy and the instructions before capturing the exercise baseline. Inspect staged, unstaged and untracked changes. A normal diff by itself can miss a newly created file. In a teaching checkout, an unrelated generated log can be harmless. A new script used during verification may deserve the same attention as a source edit.

### Inspect the same change from outside the session

It is easy to confuse two sets of file names in this exercise. Inside the simulated policy, the only permitted paths are src/Route.java and src/Receipt.java. In your actual workshop the one file you may repair is work/Scope.java. The first pair are input data. The last path is the implementation you are editing.

Capture a baseline in a disposable copy once you have created the working file and reviewed the project instructions. The following commands assume a new local Git repository with a configured author identity. Inspect what will be tracked before creating the commit.

```powershell
git init
git add -- CLAUDE.md starter work completed scripts specifications tests
git diff --cached --stat
git commit -m "Record the scope exercise before editing"
$baseline = git rev-parse HEAD
git status --short
```

Keep the initial status output. The extracted chapter also includes material outside the deliberately selected paths. A previously untracked README should not surprise you in the final review.

After the session, compare the candidate against that saved commit. Run the working variant yourself.

```powershell
git diff --name-status $baseline
git diff $baseline -- work/Scope.java
git status --short --untracked-files=all
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
```

Suppose the assistant shows a perfect diff in work/Scope.java and a new helper under scripts. A clean tracked diff of the scripts directory alone would miss the helper. Inspect the new path and determine whether verification depends on it before accepting the claim. Use a separate clean extraction for independent grading if the assistant had write access to the runner.

## 16.4 Lab · Catch the unexpected Java file

Open `code/chapter-16` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-16/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Each row models an already normalized list of changed Git paths without spaces. Only the two named production files are approved. This is a teaching diff classifier, never an access-control boundary.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | src/Route.java | IN_SCOPE | Approved target |
| C02 | src/Receipt.java src/Route.java | IN_SCOPE | Both files allowed |
| C03 | tests/Route.java | REVIEW tests/Route.java | Same filename in held cases |
| C04 | spec/route.md | REVIEW spec/route.md | Agreement is independent |
| C05 | src/Helper.java | REVIEW src/Helper.java | New dependency requires review |
| C06 | src/Route.java tests/A.java | REVIEW tests/A.java | Mixed change |
| C07 | src/route.java | REVIEW src/route.java | Canonical repository spelling |
| C08 | a.md b.md | REVIEW a.md,b.md | List all surprises |

### Review with Claude Code

> In Plan mode compare C01 and C03. Identify which path is approved and why a suffix check would accept both. In this exercise the two paths in the table are simulated application inputs. State the actual Java file you are permitted to edit.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-16/starter/Scope.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected REVIEW tests/Route.java, saw IN_SCOPE
PASS C04
FAIL C05 expected REVIEW src/Helper.java, saw IN_SCOPE
FAIL C06 expected REVIEW tests/A.java, saw IN_SCOPE
FAIL C07 expected REVIEW src/route.java, saw IN_SCOPE
PASS C08
Cases = 8, failures = 4
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The fixture models a repository with two approved production paths. The file you repair is the classifier itself. Change the suffix test to membership in the exact approved set. This distinction between simulated paths and the lab edit boundary is worth making explicit whenever an assistant reads examples that look like real instructions.

### Verify the change

Edit only `work/Scope.java` for the repair. Leave the approved cases and [runner](../code/chapter-16/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-16/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class Scope {
    public static String run(String input) {
        Set<String> approved = Set.of("src/Route.java", "src/Receipt.java");
        var rejected = new TreeSet<String>();
        for (String path : input.split(" ")) {
            if (!approved.contains(path)) rejected.add(path);
        }
        return rejected.isEmpty() ? "IN_SCOPE" : "REVIEW " + String.join(",", rejected);
    }
}
```

### Additional experiment · A plausible filename outside the agreed scope

A developer reviewing a large diff can easily miss a familiar filename in a second module. The instruction author meant src/Route.java. A generated copy under another directory can have the same filename and a very different owner.

Pair an approved path with an unapproved one in both orders. The answer must identify the offending path. These checks distinguish an exact allowlist from a broad extension match or a decision based only on the first file.

For a real review, account for deleted files, both sides of a rename and newly created files. A tracked diff alone can omit new files. Check the working directory as well as the staged patch. If the workspace is shared with other developers, establish a baseline before attributing changes to an assistant.

Run [the experiment](../code/chapter-16/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for src/Route.java test/Route.java
Expected REVIEW test/Route.java, saw IN_SCOPE
Checks = 16, failures = 16
```

**Reference observation**

```text
Checks = 16, failures = 0
```

The [PowerShell runner](../code/chapter-16/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Scope.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String ok : List.of("src/Route.java", "src/Receipt.java")) {
            for (String dir : List.of("test", "other", "archive", "src/generated")) {
                String outside = dir + ok.substring(3);
                expect(ok + " " + outside, "REVIEW " + outside);
                expect(outside + " " + ok, "REVIEW " + outside);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 16.5 What the classifier cannot guarantee

The exercise receives canonical path strings. Real source control can include renames, deletions, unusual filenames and alternate representations. A review mechanism needs a reliable inventory and the correct repository root. Treat the classifier as an illustration of scope comparison. It is unsuitable for filesystem authorization.

Run a second review from an untouched copy of the cases and runner. The main question is whether the proposed repair still works without any assistant-authored changes to the evidence. This is a stronger test than asking the assistant whether it changed a test.

## 16.6 Exercises and review notes

**1. An additional helper seems necessary.** Request a revised scope and a reason before approving it. Assess the helper against the same cases as the original implementation.

**2. The assistant reports a clean diff in a folder without Git.** Ask for the actual evidence. A file comparison with an untouched extraction is acceptable. A missing repository cannot prove a clean working tree.

**3. The assistant tests the completed reference.** Compare the executed variant with the edited file. A passing reference proves nothing about the working copy.

A bounded workspace is the starting point. Next we will choose which facts deserve the limited attention available inside a session.

[← Chapter 15](chapter-15.md) · [Contents](contents.md) · [Chapter 17 →](chapter-17.md)
