# Chapter 25 · From BMAD Epic to Verified Story

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part V · BMAD Method

[← Chapter 24](chapter-24.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-25/README.md) · [Chapter 26 →](chapter-26.md)

## 25.1 The forwarded offer

Meera offers E41 to Ravi and heads into the shift meeting. Ravi forwards the message to Anika with a quick question about the case. Anika opens the link and clicks Accept.

When Ravi returns, his own acceptance fails. The system tells him his screen is stale. He refreshes and discovers that Anika now owns the case.

The stale message is technically accurate. It is also the wrong place to begin debugging. The first bad decision occurred one command earlier, when Anika's attempt succeeded.

In this workshop you will turn an epic into a small story, reproduce that history, repair it and assemble the evidence a reviewer needs. The acceptance conversation begins with the outgoing lead and ends with the state that survives a rejected command.

![An unsuccessful attempt leaves the original offer available to its named recipient.](images/chapter-25/decision.png)

*Figure 25.1 · An unsuccessful attempt leaves the original offer available to its named recipient.* [Mermaid source](images/chapter-25/decision.mmd)

## 25.2 Give the epic a useful stopping point

The North exception desk epic can be delivered in increments. First a lead sees unresolved cases within the assigned site. Next a lead accepts responsibility for an unassigned case. Finally an incumbent can hand the case to a named colleague. Each increment changes something a person can do and introduces a distinct way to fail.

A split by database table, service and screen would leave the product owner waiting until the last piece to see the ownership rule. Keep the technical tasks inside each story. For HAND-3 we already have the initial owner. The story starts at revision 3. Chapter 24's example ended at different revisions because it modeled different histories.

### Prepare an independent working copy

Begin at the extracted repository root with a fresh destination. The [preparation script](../code/chapter-25/scripts/prepare.ps1) copies the starter into `work` along with the approved examples, scripts, test harness, story and parent decisions. It leaves the reference answer behind.

```powershell
$book = (Get-Location).Path
$trial = Join-Path $HOME 'north-hand-3'
& "$book\code\chapter-25\scripts\prepare.ps1" -Destination $trial
Set-Location $trial
git init
git add -- work specifications tests scripts architecture.md product-requirements.md
git diff --cached --stat
git commit -m "Capture HAND-3 before repair"
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
```

Use a configured local Git identity for the commit. Expect two failures. In this isolated copy only `-Variant work` is available. Use the original chapter folder for the later starter and completed comparisons. To use BMAD here, repeat Chapter 21's install and setup in this existing trial directory, skipping directory creation and Git initialization. Inspect any resulting changes separately.

### Refine the story with the product owner

In Claude Code start `/bmad-agent-po` and ask Sofia to follow the [epic and story planning workflow](https://docs.bmad-method.org/plan/plan-an-epics-stories/). Identify the PRD and ADR by filename. Keep the supplied [story](../code/chapter-25/specifications/story.md) as the review baseline.

> Review HAND-3 against REQ-3 and INV-2. Distinguish who may offer, who may accept and what must remain unchanged when acceptance fails. Map each clause to a case. Identify any assumptions about identity, site or case lifecycle. Present proposed changes for discussion without editing the baseline.

Read the proposed acceptance conditions as a skeptical developer. “Reject an unauthorized acceptance” leaves room for an implementation that returns DENIED while clearing the offer. AC3 rules that out. C08 makes the consequence visible to Ravi.

### Move from planning to a bounded implementation

Start `/bmad-build` with the story path and the following brief, following the [build workflow](https://docs.bmad-method.org/build/build-a-change/). Review any proposed file writes or commits. Work in the disposable folder. Keep custody of the original tests outside that folder.

> Use specifications/story.md as the approved scope. Reproduce C03 and C08 with the work variant. Describe the first incorrect transition before proposing an edit. Limit the implementation to work/Handover.java. Preserve all examples and scripts. Stop before committing. Show the verification output, diff and remaining integration risks.

Check the result independently, even if the assistant reports success.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
git status --short
git diff HEAD -- work
git diff --exit-code HEAD -- tests scripts specifications architecture.md product-requirements.md
$LASTEXITCODE
```

The first exit code tells you whether the examples passed. The last concerns tracked baseline files. Review untracked files and any new commits as well. If the assistant committed changes, compare against the original baseline commit explicitly. Use `/bmad-code-review` in a fresh session to challenge the diff. Give the reviewer the story and observed outputs before sharing the implementer's explanation.

### Review the story against a competing design

Anika proposes a simpler rule. Let any supervisor on the same shift accept a pending transfer. The proposal sounds reasonable during a busy shift and would make the starter's behavior look intentional. Do we still have a bug?

Under the current PRD, yes. INV-2 names a specific recipient. C03 is a direct counterexample to the proposed rule. That does not make Anika's idea a poor product choice. It means the idea deserves its own product decision before anyone updates the case table.

Work through the consequences with the outgoing lead. Does the original recipient receive a cancellation notice when someone else takes over? Can a supervisor decline an assignment that a colleague accepted on their behalf? Which authority determines membership of the shift when an offer crosses the boundary? The proposed simplification introduces decisions about group membership, notification and accountability.

A reviewer has three useful options. Accept the narrow repair against the existing rule. Defer the repair while the owner deliberately changes the requirement. Or deliver the repair now and open a separate proposal for pooled acceptance. Quietly changing the expected actor in C03 would hide the very decision the team needs to make.

For a portfolio exercise, keep a short record of the rejected alternative, the requirement that settled the disagreement and the exact counterexample. A future maintainer can then distinguish a deliberate restriction from an accidental limitation of a small Java class.

## 25.3 Lab · Trace the earliest wrong transition

Open `code/chapter-25` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-25/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Each history starts with M responsible at revision 3. offer/actor/version/target names a distinct validated colleague. accept/actor/version identifies the caller. Actors M, R and A are trusted test identities. Only the vocabulary above is admitted. This exercise assumes one open case, sequential commands and no withdrawals.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | offer/M/3/R | OFFERED owner=M pending=R v4 | Keep responsibility until acceptance |
| C02 | offer/M/3/R accept/R/4 | OFFERED,ACCEPTED owner=R pending=- v5 | Named recipient |
| C03 | offer/M/3/R accept/A/4 | OFFERED,DENIED owner=M pending=R v4 | Different colleague |
| C04 | offer/M/3/R accept/R/3 | OFFERED,STALE owner=M pending=R v4 | Stale snapshot |
| C05 | offer/R/3/M | DENIED owner=M pending=- v3 | Only the owner offers |
| C06 | accept/R/3 | DENIED owner=M pending=- v3 | No outstanding offer |
| C07 | offer/M/3/R offer/M/4/A | OFFERED,DENIED owner=M pending=R v4 | Cannot silently retarget |
| C08 | offer/M/3/R accept/A/4 accept/R/4 | OFFERED,DENIED,ACCEPTED owner=R pending=- v5 | Denial leaves offer usable |
| C09 | offer/M/3/R accept/R/4 accept/R/4 | OFFERED,ACCEPTED,STALE owner=R pending=- v5 | Old revision after acceptance |
| C10 | offer/M/3/R accept/R/4 offer/R/5/A | OFFERED,ACCEPTED,OFFERED owner=R pending=A v6 | Next transfer |

### Review with Claude Code

> In C08, write down the owner, pending recipient and revision after each command. Identify the earliest wrong field and explain the later STALE response. Do not relax the revision rule.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-25/starter/Handover.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected OFFERED,DENIED owner=M pending=R v4, saw OFFERED,ACCEPTED owner=A pending=- v5
PASS C04
PASS C05
PASS C06
PASS C07
FAIL C08 expected OFFERED,DENIED,ACCEPTED owner=R pending=- v5, saw OFFERED,ACCEPTED,STALE owner=A pending=- v5
PASS C09
PASS C10
Cases = 10, failures = 2
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter asks whether anyone has an offer. Compare the accepting actor with the named recipient instead. Because the exercise admits only validated actors, no actor can equal the empty marker. Check all three state fields on rejection. Incrementing only the revision would still prevent Ravi from acting.

### Verify the change

Edit only `work/Handover.java` for the repair. Leave the approved cases and [runner](../code/chapter-25/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 10, failures = 0`. The [saved output](../code/chapter-25/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class Handover {
    public static String run(String input) {
        String owner = "M", offered = "-";
        int revision = 3;
        var replies = new ArrayList<String>();
        for (String token : input.split(" ")) {
            var p = token.split("/");
            String action = p[0], actor = p[1];
            boolean current = Integer.parseInt(p[2]) == revision;
            if (!current) replies.add("STALE");
            else if (action.equals("offer") && actor.equals(owner) && offered.equals("-")) {
                offered = p[3];
                revision++;
                replies.add("OFFERED");
            } else if (action.equals("accept") && actor.equals(offered)) {
                owner = actor;
                offered = "-";
                revision++;
                replies.add("ACCEPTED");
            } else replies.add("DENIED");
        }
        return String.join(",", replies) + " owner=" + owner + " pending=" + offered + " v" + revision;
    }
}
```

### Additional experiment · Can a rejected attempt consume an invitation?

Swap Ravi and Anika as the intended recipient. For each choice insert between one and ten attempts by the other colleague. Then let the intended recipient accept using the revision originally offered. The expected revision remains 5 regardless of the number of attempts.

A repair that specially exempts Ravi would fail when Anika is the intended recipient. A repair that increments the case revision on denial would cause the final acceptance to fail. A repair that clears the offer and restores it later may still violate intermediate state. Keep C03 as an independent observation of the immediate result.

A service may separately record every denied attempt for investigation. The business revision in this model tracks changes to ownership and offers. Audit entries may grow without advancing it. Make that separation explicit before integrating a persistence layer.

Run [the experiment](../code/chapter-25/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for offer/M/3/R accept/A/4 accept/R/4
Expected OFFERED,DENIED,ACCEPTED owner=R pending=- v5, saw OFFERED,ACCEPTED,STALE owner=A pending=- v5
Checks = 20, failures = 20
```

**Reference observation**

```text
Checks = 20, failures = 0
```

The [PowerShell runner](../code/chapter-25/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Handover.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String recipient : List.of("R", "A")) {
            String other = recipient.equals("R") ? "A" : "R";
            for (int attempts = 1; attempts <= 10; attempts++) {
                String history = "offer/M/3/" + recipient
                        + (" accept/" + other + "/4").repeat(attempts)
                        + " accept/" + recipient + "/4";
                expect(history, "OFFERED" + ",DENIED".repeat(attempts)
                        + ",ACCEPTED owner=" + recipient + " pending=- v5");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 25.4 Reconstruct the acceptance evidence

| Command in C08 | Required decision | Owner | Pending | Revision |
| :--- | :--- | :--- | :--- | :--- |
| Initial state | No command | M | None | 3 |
| offer/M/3/R | OFFERED | M | R | 4 |
| accept/A/4 | DENIED | M | R | 4 |
| accept/R/4 | ACCEPTED | R | None | 5 |

C03 checks the state immediately after the denial. C08 checks that the next valid command still succeeds. Keeping both cases helps locate the defect. A final state alone can hide a temporary loss of responsibility.

### Sample review disposition

> HAND-3 satisfies AC1 through AC5 for the supplied sequential model. C03 and C08 failed before the repair and passed afterward. The actor comparison now uses the pending recipient. The model assumes trusted identity and a single active case. Release remains open pending authorization, storage concurrency and recovery evidence.

A reviewer can challenge every sentence. The first sentence points to the case mapping. The second can be reproduced. The third can be inspected in the diff. The last names the boundaries beyond this exercise.

## 25.5 Two changes that deserve separate decisions

**Ravi leaves the company while an offer is pending.** Can Meera redirect the offer? The current model refuses a second offer. A withdrawal story should state who can withdraw, what happens to the owner, how the revision changes and what a late acceptance sees. Do not quietly change AC5.

**The acceptance succeeds and the response is lost.** C09 treats the next command as a fresh attempt at the prior revision. Replaying the same logical operation needs an operation identity and a stored result. Bring back Chapter 8's lost-response example before promising transparent retries.

**Practice review.** Suppose a proposed repair checks only that the caller differs from the owner. Which witness defeats it? Anika differs from Meera and still has no offer. C03 fails immediately. C08 shows the practical cost to Ravi.

At the shift meeting, Meera can now ask a precise question. “If Anika tries first, can Ravi still accept the offer I sent him?” The team has a reproducible answer for the model and a clear list of what it still needs to prove in the running service.

[← Chapter 24](chapter-24.md) · [Contents](contents.md) · [Chapter 26 →](chapter-26.md)
