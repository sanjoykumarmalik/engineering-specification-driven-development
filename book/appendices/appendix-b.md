# Appendix B · Running and debugging Java 21 labs in VS Code

[Book contents](../contents.md) · [Previous appendix](appendix-a.md) · [Next appendix](appendix-c.md)

The program in [Chapter 48](../chapter-48.md) is short enough to read on one screen. Its defect is easy to miss because an ordinary pending offer produces exactly the expected reference. The revealing case needs two services to disagree.

## B.1 Understand the folder before opening the debugger

| Location inside a later chapter | Purpose | Editing guidance |
| :--- | :--- | :--- |
| `specifications/cases.md` | Named observations and expected results | Keep fixed during an implementation repair |
| `starter` | Deliberately faulty class | Preserve as a reproducible control |
| `work` | Your repair | Create this copy once |
| `completed` | Reference implementation | Compare after making a prediction |
| `tests/Checks.java` | Reads the approved case table | Review separately from the proposed fix |
| `tests/Explore.java` | Exercises additional combinations where supplied | Inspect the source of the expected answers |
| `expected-output` | Recorded runs | Use a mismatch as a diagnostic |

Some earlier chapters have a smaller layout. Their own lab guides govern the available commands. The classes in different variants have the same public name. Compiling every Java file under the repository together will create collisions.

Install the Java support described in the [VS Code Java tutorial](https://code.visualstudio.com/docs/java/java-tutorial). Use **Java: Configure Java Runtime** to inspect the selected JDK if the editor and the terminal disagree. The book's compilation commands are also usable without editor extensions.

## B.2 Run the negative control

From the repository root, inspect the original cases and run the starter. Read the exit status before another native command replaces it.

```powershell
Get-Content .\code\chapter-48\specifications\cases.md
pwsh -NoProfile -File .\code\chapter-48\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

C02 and C08 fail. C02 compares offer revision 4 with label revision 5. C08 compares 10 with 2. The starter asks whether the first string sorts after the second. Both comparisons fail that test. Moving to numeric ordering fixes neither the meaning of the contract nor both directions of disagreement. Only equal revisions authorize this display.

## B.3 Create a narrow debugging workspace

The following block copies the starter into a new work directory and creates a small independent driver beside the copy. It deliberately refuses to replace existing work. If you already have a repair, use the new-directory exercise in Appendix A or choose a new extraction.

```powershell
$work = Join-Path $PWD 'code/chapter-48/work'
if (Test-Path $work) { throw 'Keep the existing work directory intact' }
Copy-Item .\code\chapter-48\starter $work -Recurse -ErrorAction Stop
@'
public final class InspectSnapshot {
    public static void main(String[] args) {
        String[] inputs = {
            "N/N/4/4/pending/E41",
            "N/N/4/5/pending/E41",
            "N/N/5/4/accepted/E41",
            "N/S/5/5/withdrawn/E41"
        };
        for (String input : inputs) {
            System.out.println(input + " -> " + Snapshot.run(input));
        }
    }
}
'@ | Set-Content "$work/InspectSnapshot.java" -Encoding utf8NoBOM
Write-Output $work
```

Open the printed folder with **File → Open Folder**. This gives the language server one copy of Snapshot. Open InspectSnapshot.java, place a breakpoint on the print statement and choose **Debug** above the main method. Step into Snapshot.run. Compare the revision fields after the split operation. Keep the site and status fields visible as well.

| Input position | Expected decision | Why it takes that path |
| :--- | :--- | :--- |
| First | SHOW N/E41@4 | All required facts agree |
| Second | REFRESH | The label leads the offer |
| Third | HIDDEN | Closure makes a refresh unnecessary |
| Fourth | REJECT | Site mismatch takes precedence over withdrawal |

Change the revision condition in the work copy to `!p[2].equals(p[3])`. Keep it after the site and lifecycle checks. A test that verifies only the first two rows cannot establish the precedence of the last two.

## B.4 Recheck independently of the editor

Return to a terminal at the repository root. The runners compile the selected class into a temporary directory. The extra driver is unnecessary for either suite.

```powershell
foreach ($suite in 'verify','explore') {
    pwsh -NoProfile -File ".\code\chapter-48\scripts\$suite.ps1" -Variant work
    if ($LASTEXITCODE) { throw "Inspect $suite before proceeding" }
}
```

Expect eight named and one hundred generated checks to pass. The generated sweep compares every revision from 1 through 10 with every other revision in that range. Its fixed pending status and North site explain why the named cases still matter.

**One last experiment.** Change the work copy to return REFRESH on unequal revisions before evaluating the site. Construct an input with mismatched sites and mismatched revisions. It should be rejected. Save that observation separately and restore the correct order. This is a useful demonstration of how a test suite can pass while a nearby, meaningful condition remains untested.

[Book contents](../contents.md) · [Previous appendix](appendix-a.md) · [Next appendix](appendix-c.md)
