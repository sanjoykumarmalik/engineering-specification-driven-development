# Chapter 26 · Reviewing a BMAD Change Under Competing Commands

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part V · BMAD Method

[← Chapter 25](chapter-25.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-26/README.md) · [Chapter 27 →](chapter-27.md)

## 26.1 The offer that should no longer exist

Meera offers a case to Ravi. A minute later she discovers that he is about to leave the building. She clicks Withdraw just as Ravi clicks Accept. The desk refreshes. Both buttons disappear.

“Fine,” says the developer. “It looks as though the offer is gone.”

“Who owns the case?” asks Meera.

That second question is the review. The same empty offer field is consistent with two entirely different outcomes. If withdrawal won, Meera still has the case. If acceptance won, Ravi does. A test that checks only whether the button disappeared would happily approve either implementation.

We will add one operation to HAND-3, examine a misleading repair and give the BMAD reviewer a concrete way to challenge it. By the end, you should be able to distinguish the behavior a sequential model proves from the concurrency guarantee a service must provide.

![Two valid histories clear the offer but leave different owners.](images/chapter-26/decision.png)

*Figure 26.1 · Two valid histories clear the offer but leave different owners.* [Mermaid source](images/chapter-26/decision.mmd)

## 26.2 Write the smallest change that settles the dispute

Read [HAND-3](../code/chapter-25/specifications/story.md) again. AC5 prevents the incumbent from silently replacing the recipient while an offer exists. North could let the lead replace it directly. The operations team instead asks for a visible withdrawal, followed by a separately authorized offer. That choice gives an investigator an explanation for the interval between the two invitations.

Here is the change request. The runnable model starts after the successful offer from the previous chapter. We isolate that state so a failure in offer creation cannot obscure the command under review.

[HAND-4.md](../code/chapter-26/workshop/HAND-4.md)

```markdown
# HAND-4 · Withdraw an outstanding offer

The current owner can withdraw a pending handover before acceptance. Both commands use the same expected revision. Only the named recipient can accept. An old revision yields STALE before any actor decision. A refusal leaves the entire business state unchanged. A successful withdrawal clears the target, retains the owner and increments the revision exactly once.

| Clause | Positive observation | Negative observation |
| :--- | :--- | :--- |
| AC1 · Owner can withdraw | C01 | C02 |
| AC2 · Recipient can accept only a current offer | C03 | C04 |
| AC3 · A completed transfer closes the prior offer | C05 | C08 |

The instructor's starting state is M/R/4. Identity, site and active-case eligibility are trusted prerequisites. Operation replay and real concurrent storage are separate work.
```

There is a subtlety in the last pair of witnesses. C05 shows that the earlier owner cannot withdraw at the stale revision after a successful transfer. C08 shows that even the current owner cannot withdraw a nonexistent offer at the new revision. If the team needs a direct witness for a fresh command by Ravi after acceptance, try `accept/R/4 withdraw/R/5`. Expect `ACCEPTED,DENIED R/-/5`. That would strengthen the evidence beyond the supplied table.

### Draw the authorization table before reading the patch

| Command on a live offer | Meera, current owner | Ravi, target | Anika, colleague |
| :--- | :--- | :--- | :--- |
| Accept at revision 4 | Deny | Transfer | Deny |
| Withdraw at revision 4 | Clear offer | Deny | Deny |
| Either command at revision 3 | Stale | Stale | Stale |

All three people are assumed to have passed the outer access check. A service that has yet to establish the caller's right to see the case must do that first. Even a seemingly harmless status message can disclose information about another site's case.

## 26.3 Conduct the BMAD review

Use a disposable, initialized project from Chapter 21. In a local Git baseline include the story, the working Java class, cases and runner. Exclude the supplied solution. After making a candidate repair, inspect the diff and start `/bmad-code-review` in Claude Code. Identify the story and the exact working change. The [BMAD documentation](https://docs.bmad-method.org/) and the installed skill's `SKILL.md` describe the version you have.

> Review the HAND-4 candidate against the authority table. Treat both possible winners as valid serial histories. Report the first transition that differs, the owner and revision after it, and the smallest example that would expose the defect. Present findings for triage before proposing edits. Leave the cases unchanged.

The standalone review workflow has its own configuration. Later we will extend the review inside `bmad-build`. Changing one does not configure the other. If the reviewer offers to fix a finding, keep a copy of the original diff and decide first whether the issue belongs to the story, the implementation or the evidence.

### Triage a plausible finding

Imagine a reviewer reports, “A withdrawal should succeed when the target presses the button because the target is declining the offer.” That describes a useful operation called Decline. The pilot has no such command. Record it for product discussion. Admitting the behavior under Withdraw would make the audit record say that the owner reversed a decision they never touched.

Now compare a second finding. “C02 succeeds for Ravi. Immediately afterward Meera is still responsible but her offer is gone.” This one contradicts the approved actor table. It gives a reproducible trace and identifies a lost obligation. Repair it within HAND-4.

## 26.4 Java workshop · Withdraw

**Working directory** · [code/chapter-26](../code/chapter-26/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Each history begins with Meera owning an open case and an offer to Ravi at revision 4. A token is action/actor/revision. M, R and A represent verified actors. Only accept and withdraw are admitted. The final fields record owner, target and revision.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | withdraw/M/4 | WITHDRAWN M/-/5 | Owner can withdraw |
| C02 | withdraw/R/4 | DENIED M/R/4 | Target cannot withdraw |
| C03 | accept/R/4 | ACCEPTED R/-/5 | Target accepts |
| C04 | withdraw/M/4 accept/R/4 | WITHDRAWN,STALE M/-/5 | Withdrawal first |
| C05 | accept/R/4 withdraw/M/4 | ACCEPTED,STALE R/-/5 | Acceptance first |
| C06 | withdraw/A/4 accept/R/4 | DENIED,ACCEPTED R/-/5 | Anika preserves the offer |
| C07 | withdraw/M/3 | STALE M/R/4 | Old view |
| C08 | withdraw/M/4 withdraw/M/5 | WITHDRAWN,DENIED M/-/5 | No offer remains |

**Claude Code review brief**

> A developer suggests that the same actor should be allowed to accept and withdraw. Use C01, C02 and C03 to test that proposal. Predict C04 and C05 before inspecting the starter. Return a finding with the exact state fields.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-26/starter/Withdraw.java) with the observed history. Look for completed checks and exit 1.

```text
FAIL C01 expected WITHDRAWN M/-/5, saw DENIED M/R/4
FAIL C02 expected DENIED M/R/4, saw WITHDRAWN M/-/5
PASS C03
FAIL C04 expected WITHDRAWN,STALE M/-/5, saw DENIED,ACCEPTED R/-/5
PASS C05
PASS C06
PASS C07
FAIL C08 expected WITHDRAWN,DENIED M/-/5, saw DENIED,STALE M/R/4
Cases = 8, failures = 4
```

The starter chooses the pending actor for both operations. The acceptance path therefore looks healthy. Select the permitted actor from the action before evaluating it. Keep the missing-offer guard because a current owner can still exist after the offer has been cleared. Keep revision precedence because the losing command was submitted against an earlier state.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Withdraw.java`. Keep the [case table](../code/chapter-26/specifications/cases.md) and [test reader](../code/chapter-26/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Withdraw {
    public static String run(String input) {
        String owner = "M", pending = "R";
        int version = 4;
        var log = new StringJoiner(",");
        for (String token : input.split(" ")) {
            String[] p = token.split("/");
            boolean take = p[0].equals("accept");
            String permitted = take ? pending : owner;
            if (Integer.parseInt(p[2]) != version) log.add("STALE");
            else if (pending.equals("-") || !p[1].equals(permitted)) log.add("DENIED");
            else {
                if (take) owner = pending;
                pending = "-";
                version++;
                log.add(take ? "ACCEPTED" : "WITHDRAWN");
            }
        }
        return log + " " + owner + "/" + pending + "/" + version;
    }
}
```

## 26.5 Can a rejected command spend a revision?

Insert a growing number of attempts by Anika before the race. Both endings should remain available. A test that checks only the eventual owner can miss an erroneous revision change or an extra successful command.

Run the [generated checks](../code/chapter-26/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for withdraw/M/4 accept/R/4
Expected WITHDRAWN,STALE M/-/5, saw DENIED,ACCEPTED R/-/5
Checks = 42, failures = 21
```

The reference result is `Checks = 42, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Withdraw.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int count = 0; count <= 20; count++) {
            String prefix = "withdraw/A/4 ".repeat(count);
            String replies = "DENIED,".repeat(count);
            expect(prefix + "withdraw/M/4 accept/R/4", replies + "WITHDRAWN,STALE M/-/5");
            expect(prefix + "accept/R/4 withdraw/M/4", replies + "ACCEPTED,STALE R/-/5");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 26.6 Take the review one level deeper

Suppose two clients reach the database together. Each reads revision 4. Both compute a locally valid result and each writes its state unconditionally. The last writer determines the final owner. Both users may have received success. Neither serial history permits that pair of responses.

A meaningful integration test starts two clients against the same persisted case. Hold them after the first read. Release both and correlate responses with the committed state. Require one successful transition, one stale result under the stated policy, no remaining target and one revision increment. Repeat with both orders forced. Inspect receipts as well as the final row.

**Exercise.** Can a reviewer infer the winner from revision 5? No. Both histories advance exactly once. The investigator needs the decision record and resulting owner. A revision indicates change, and the decision record explains it.

**Exercise.** A caller loses the withdrawal response and sends a request at revision 4 again. Is STALE sufficient? For a new command it is consistent with the exercise. Replaying the original operation requires its identity and recorded result. Refer to Chapter 8 before promising an idempotent client contract.

The next morning the team has a repaired command. The epic review still has to establish which stories were tested, which evidence belongs to the current work and which risks remain open.

[← Chapter 25](chapter-25.md) · [Contents](contents.md) · [Chapter 27 →](chapter-27.md)
