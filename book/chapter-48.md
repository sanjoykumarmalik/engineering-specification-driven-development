# Chapter 48 · Designing Cross-Capability Changes in OpenSpec

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part IX · OpenSpec

[← Chapter 47](chapter-47.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-48/README.md) · [Chapter 49 →](chapter-49.md)

## 48.1 When the newer value is wrong

At 16:59 the offer service returns E41 at revision 4. The desk asks a second service for its label. Between those reads, the invitation changes. The second service returns revision 5.

Everything arrived on time. Each service answered correctly. The screen is about to attach the names from one invitation to the reference of another.

In this chapter we divide a change across two capabilities, decide which one owns disagreement and make the ordering of decisions observable. We will also find the limit of a revision check. A coherent old pair can still be out of date.

![The order of checks determines what a caller learns when several conditions fail together.](images/chapter-48/decision.png)

*Figure 48.1 · The order of checks determines what a caller learns when several conditions fail together.* [Mermaid source](images/chapter-48/decision.mmd)

## 48.2 Put the decision where the facts meet

A formatter that receives only a name and a string has no basis for judging whether they belong together. The service that holds the offer and the label can make that decision. Give it one responsibility with four observable outcomes. The formatter receives a qualified reference only after the decision succeeds.

| Outcome | What the caller does | What the caller must avoid |
| :--- | :--- | :--- |
| SHOW | Format one reference with the matching actors | Fetch names again from another revision |
| HIDDEN | Clear an existing reminder | Leave the earlier message on screen |
| REFRESH | Withhold the reference and obtain a coherent pair | Show either value as a temporary answer |
| REJECT | Stop processing this pair and investigate the correlation | Try the other site until a pair happens to match |

The example assumes a single tenant and one known episode. It accepts only the fixture vocabulary of pending, accepted and withdrawn. Inputs arrive after authorization and eligibility checks. That narrow boundary keeps the example readable. Chapter 60 will make several of these assumptions explicit and test them.

## 48.3 Write one change with two destinations

Use the Chapter 47 modification under `specs/owner-reminder/spec.md` and the following addition under `specs/snapshot-check/spec.md` inside the same change. The [joint proposal](../code/chapter-50/workshop/proposal.md) names both. The proposal explains why the work travels together. The capability files describe what each reader can rely on.

[snapshot.md](../code/chapter-48/workshop/snapshot.md)

```markdown
## Purpose

Prevent a supervisor from seeing a pending label drawn from another site or revision.

## ADDED Requirements

### Requirement: Check the reminder snapshot

For an authorized and correlated episode the snapshot reader SHALL reject a site mismatch first, suppress a closed offer next, and release a pending label only on equal revisions. It SHALL request a refresh for unequal pending revisions.

#### Scenario: A second site reuses an episode

- **WHEN** the offer belongs to N and the proposed label belongs to S
- **THEN** reject the pair without disclosing a label

#### Scenario: Withdrawal wins

- **WHEN** a same-site offer is withdrawn and its label is stale
- **THEN** hide the reminder

#### Scenario: Coherent pending view

- **WHEN** N and N both refer to pending E41 at revision 4
- **THEN** release N/E41@4 to the authorized formatter

#### Scenario: Projection leads the offer

- **WHEN** the pending offer at N is at revision 4 and its label at N is at 5
- **THEN** request a refresh without displaying either version

#### Scenario: Projection trails the offer

- **WHEN** the pending offer at N is at revision 5 and its label at N is at 4
- **THEN** request a refresh without displaying either version
```

A useful question during design review is which change you would reverse if a desk reported the wrong name. A faulty formatter might misplace a perfectly valid token. A faulty reader might return incompatible facts. Preserve separate tests at these two boundaries even if the changes travel through the same review.

## 48.4 Walk a disagreement by hand

Run the completed check from this lab and inspect the rows containing E41.

```powershell
.\scripts\verify.ps1 -Variant completed
Get-Content .\specifications\cases.md | Select-String 'E41'
```

Take C02 and C03 together. For the former the label leads. For the latter it trails. A rule accepting “at least as new” can pass one and fail the other. Revision equality expresses correlation. It says nothing about whether a larger number represents a later wall-clock instant. Even the strings 10 and 2 can be ordered incorrectly if compared as text.

C05 combines a stale label and acceptance. Retrying cannot make the invitation pending again. Clear it. C06 combines a site mismatch and withdrawal. A mismatched pair cannot establish the state of the intended case. Reject it before applying the withdrawal decision. These two tests pin down precedence. A suite with one fault per example would leave that policy open.

## 48.5 What equality cannot establish

Suppose both services read revision 4 from replicas after the authoritative offer advanced to 5. The pair agrees. The Java function returns SHOW. If the product promises immediate disappearance after acceptance, this design alone cannot meet it. The team needs to decide where a read can be considered current, whether it can be served from a replica and what bound on staleness is acceptable.

For the training desk, make a refresh one additional read of the pair. If that read still disagrees, leave the reference blank and present an unavailable state through the surrounding UI. The Java function returns a decision for one read. A separate caller owns that budget. Test the caller with a fake reader that returns two disagreements and throws on a third call. A loop that eventually gets lucky in development otherwise has an alarming failure mode during a lag spike.

### Coordinate the rollout

First deploy a reader that can supply the new token without requiring the existing display to consume it. Compare its decisions privately on synthetic inputs. Then enable a compatible display for one desk. Exercise rejection and withdrawal while an old message is already visible. Keep a way to switch back to a safe blank view if the old formatter cannot represent a qualified reference. A repository archive cannot coordinate two running versions by itself.

## 48.6 Java workshop · Snapshot

**Working directory** · [code/chapter-48](../code/chapter-48/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Fields are offer-site, label-site, offer-revision, label-revision, status and case ID, separated by slashes. This is one trusted tenant and one correlated case. A terminal state hides the view. A mismatched site is never displayed.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | N/N/4/4/pending/E41 | SHOW N/E41@4 | Consistent |
| C02 | N/N/4/5/pending/E41 | REFRESH | Newer label |
| C03 | N/N/5/4/pending/E41 | REFRESH | Older label |
| C04 | N/S/4/4/pending/E41 | REJECT | Different site |
| C05 | N/N/5/4/accepted/E41 | HIDDEN | No refresh for terminal |
| C06 | N/S/5/5/withdrawn/E41 | REJECT | Scope first |
| C07 | S/S/10/10/pending/E41 | SHOW S/E41@10 | Second site |
| C08 | N/N/10/2/pending/E41 | REFRESH | Opaque revision |

**Claude Code review brief**

> Trace two cases with more than one failing condition. Then find a revision pair where comparing the strings as ordered values changes the answer. Explain why choosing a numeric comparator alone would still leave a policy defect.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-48/starter/Snapshot.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected REFRESH, saw SHOW N/E41@4
PASS C03
PASS C04
PASS C05
PASS C06
PASS C07
FAIL C08 expected REFRESH, saw SHOW N/E41@10
Cases = 8, failures = 2
```

The starter asks whether the first token sorts after the second. The proposed contract asks whether the tokens differ. Keep the site and lifecycle checks ahead of that comparison. Do not accept a leading projection simply because it might contain fresher information.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Snapshot.java`. Keep the [case table](../code/chapter-48/specifications/cases.md) and [test reader](../code/chapter-48/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Snapshot {
    public static String run(String input) {
        var p = input.split("/");
        if (!p[0].equals(p[1])) return "REJECT";
        if (!p[4].equals("pending")) return "HIDDEN";
        if (!p[2].equals(p[3])) return "REFRESH";
        return "SHOW " + p[0] + "/" + p[5] + "@" + p[2];
    }
}
```

## 48.7 Can a newer projection be too new?

Enumerate all revision pairs. Only the diagonal contains coherent snapshots. The lexical ordering of a revision token and the numerical age of a record are both irrelevant to an equality contract.

Run the [generated checks](../code/chapter-48/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for N/N/1/2/pending/E41
Expected REFRESH, saw SHOW N/E41@1
Checks = 100, failures = 45
```

The reference result is `Checks = 100, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Snapshot.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int a = 1; a <= 10; a++) for (int b = 1; b <= 10; b++) {
            expect("N/N/" + a + "/" + b + "/pending/E41",
                   a == b ? "SHOW N/E41@" + a : "REFRESH");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 48.8 Design review with answers

**Can the viewer infer the site from the first letter of a person’s name?** No. Site is a property of the authorized resource. A person may cover two sites, and the alias problem already appeared in Chapter 45.

**How would you test a refresh that crosses withdrawal?** Start with N at revisions 4 and 5. Expect REFRESH and no visible label. Return a withdrawn offer on the second read with the old label still present. Expect HIDDEN and no third read. Record the absence of a display event between the reads.

**What would make the revision unsafe to reuse?** Resetting a counter when an episode is recreated can allow a new offer to match a retained label. Include an immutable generation in the correlation key or use a revision identity unique for the intended lifetime. Equality only has meaning inside a defined namespace.

The change now has observable decisions on both sides of the boundary. Chapter 49 assigns evidence to the tasks that claim those decisions are ready.

[← Chapter 47](chapter-47.md) · [Contents](contents.md) · [Chapter 49 →](chapter-49.md)
