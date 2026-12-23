# Chapter 60 · Turning Enterprise Architecture Decisions into Executable Boundaries

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XII · Enterprise Architecture, Governance and Security

[← Chapter 59](chapter-59.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-60/README.md) · [Chapter 61 →](chapter-61.md)

## 60.1 Two North warehouses

On Monday the platform team onboards a second customer. The import looks uneventful. The customer has a site called N, an episode called E41 and an offer at revision 4.

Maya reads the familiar sentence on the demonstration screen. “Which company owns that warehouse?”

Every comparison in the Chapter 48 reader can succeed across those two customers. The site agrees. The case identifier agrees. The revisions agree. The difference that matters most is absent from the function’s input.

This chapter opens the enterprise architecture part of the book by revisiting a working specification. We will identify the assumption that expired, record the architectural decision, turn it into executable examples and draw a careful boundary around what those examples establish.

![Only an authorized, correlated pair may reach a lifecycle or revision decision visible to the caller.](images/chapter-60/decision.png)

*Figure 60.1 · Only an authorized, correlated pair may reach a lifecycle or revision decision visible to the caller.* [Mermaid source](images/chapter-60/decision.mmd)

## 60.2 Find the assumption before changing the code

The original reader was deliberately scoped to one authorized tenant. Inside that boundary a site code could be enough to distinguish two desks. Expanding the boundary changes the meaning of identity. Locally unique values remain useful, but now they require a namespace.

Write the two facts side by side.

| Fact | Original offer | Unrelated offer |
| :--- | :--- | :--- |
| Tenant | T | U |
| Site | N | N |
| Episode | E41 | E41 |
| Revision | 4 | 4 |
| Current owner | Meera | Maya |

The local reference N/E41@4 identifies both rows equally well. Adding the tenant to an internal lookup key distinguishes the resources. It still leaves a different question. Is this caller allowed to read the selected resource right now? A globally unique key could settle identity without settling authority.

The [OWASP Authorization Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html) is a useful reference for default denial, permissions on each request and authorization testing. The policy below is a simplified North decision for a synthetic application. A deployed system needs a trustworthy source for the session, current permissions and resource scope.

## 60.3 Capture a decision somebody can revisit

[ADR-060.md](../code/chapter-60/workshop/ADR-060.md)

```markdown
# ADR 060 · Tenant-scoped reminder reads

Status · proposed for a classroom pilot. Decision owner · desk platform architect. Business owner · North operations lead.

## Context

Tenants T and U each operate a site called N. Both can have episode E41 and revision 4. A valid local reference is ambiguous across the platform.

## Decision

Obtain the current tenant, assigned site and effective permission from trusted services. Read the offer within that scope. Correlate its label by tenant, site and episode. Deny missing or mismatched scope. For an authorized pair suppress closed offers before testing revision equality. Withhold pending references on disagreement. Release only a coherent pending reference to the formatter.

## Consequences

Every read path needs a current access decision, including cache hits and refreshes. A failed decision may temporarily hide a legitimate reminder. Provide an approved recovery path for operators who still own an unresolved case.

## Alternatives considered

A site-only check fails when tenants reuse site codes. Globally unique episode IDs reduce accidental collisions but cannot authorize a caller. A centralized policy service can share evaluations, provided callers enforce the decision and handle unavailability.

## Reconsider when

A supervisor receives multiple site assignments, a shared support role is introduced, an offer is replicated across regions or an offline client retains names. Each requires a new decision about authority, freshness and revocation.

## Release evidence

Require the Java boundary suite, composed display examples, scoped data-access tests, cache isolation, session revocation, UI clearing and an independent authorization review. Only the first two are included in this classroom run.
```

An architecture decision record is valuable here because it preserves the rejected alternative. Six months from now someone will quite reasonably ask why the site index cannot serve both customers. The two-row example answers faster than a general statement about enterprise standards.

Translate the record into obligations at specific boundaries.

| Boundary | Obligation | Evidence a reviewer should demand |
| :--- | :--- | :--- |
| Identity and membership | Determine current tenant, site assignment and permission from trusted state | Revoke membership between two reads |
| Data access | Restrict selection to the authorized resource scope | Populate identical local IDs in two tenants |
| Projection | Bind label to tenant, site and episode before using its revision | Supply a valid revision from a different episode |
| Application | Withhold output on unknown state or missing scope | Supply an unfamiliar lifecycle value |
| Presentation | Clear prior content when access changes | Begin with an already visible label |
| Operations | Distinguish a denied read from a stale projection internally | Inspect restricted diagnostics without exposing names |

The service needs to enforce scope before fetching or displaying protected fields. The in-memory classroom adapter is handed synthetic records so it can test mismatches directly. It demonstrates decision logic after records are available. It cannot demonstrate that a database query was constrained before a row was read.

## 60.4 Work through the order of decisions

A supervisor in T asks for a withdrawn offer in U. Returning HIDDEN for this case and REFRESH for a pending offer in U would reveal a difference in another customer’s state. The internal decision for either should be DENY. A caller without access should never reach a branch that explains the resource’s lifecycle.

For an authorized supervisor, withdrawal outranks a stale projection. There is no reason to fetch another pending label for a closed offer. For a pending authorized pair, unequal revisions request a refresh. A refresh is a new read. If the supervisor lost access in the meantime, the next request must be evaluated using the current membership.

The distinction between a stale projection and an unauthorized caller is useful to an internal operator. It does not require returning those details through a public interface. Review status codes, body content, cache behavior, timing and diagnostics separately. Equal Java return values establish only one part of the desired behavior.

## 60.5 Connect the boundary to the earlier reader

The following adapter uses records to keep the three sources recognizable. A label from the wrong episode is rejected even when its revision matches. The adapter performs a defensive correlation check before calling the policy. Both mismatch and lack of authority produce DENY. The conceptual diagram starts with a scoped lookup because a real application must restrict data access before constructing these records.

[Desk.java](../code/chapter-60/workshop/Desk.java)

```java
import java.util.Objects;

public final class Desk {
    record Session(String tenant, String site, String role) {}
    record Offer(String tenant, String site, String episode, String status,
                 String revision, String owner, String target) {}
    record Label(String tenant, String site, String episode, String revision) {}

    static String view(Session s, Offer o, Label l) {
        // The classroom adapter accepts validated, non-null, slash-free fields.
        if (!o.tenant().equals(l.tenant()) || !o.site().equals(l.site()) ||
            !o.episode().equals(l.episode())) return "DENY";
        var outcome = Boundary.run(String.join("/", s.tenant(), s.site(), s.role(),
            o.tenant(), o.site(), o.status(), o.revision(), l.revision()));
        if (!outcome.equals("SHOW")) return outcome;
        String result = Snapshot.run(String.join("/", o.site(), l.site(),
            o.revision(), l.revision(), o.status(), o.episode()));
        if (!result.startsWith("SHOW ")) return "DENY";
        return o.owner()+" still owns "+result.substring(5)+". "+
               o.target()+" has not accepted.";
    }

    static void check(String expected, String actual) {
        if (!Objects.equals(expected,actual)) throw new AssertionError(expected);
    }
    public static void main(String[] args) {
        var s = new Session("T","N","supervisor");
        var o = new Offer("T","N","E41","pending","4","Meera","Ravi");
        var l = new Label("T","N","E41","4");
        check("Meera still owns N/E41@4. Ravi has not accepted.",view(s,o,l));
        check("DENY",view(new Session("U","N","supervisor"),o,l));
        check("DENY",view(s,o,new Label("U","N","E41","4")));
        check("DENY",view(s,o,new Label("T","N","E42","4")));
        check("REFRESH",view(s,o,new Label("T","N","E41","5")));
        check("HIDDEN",view(s,new Offer("T","N","E41","withdrawn","5","Meera","Ravi"),l));
        check("DENY",view(new Session("T","N","observer"),o,l));
        System.out.println("PASS 7 desk decisions");
    }
}
```

Run this integration from the Chapter 60 lab. It compiles the adjacent Chapter 48 class, the boundary decision and the adapter in a temporary class directory.

```powershell
& pwsh -NoProfile -File .\scripts\compose.ps1
if ($LASTEXITCODE) { throw 'Composed desk behavior changed' }
```

Expect `PASS 7 desk decisions`. Read the first expected sentence carefully. The Chapter 45 formatter used a slash as a field delimiter. Sending it N/E41@4 as a single field would shift every following value. This adapter constructs the sentence from separate record components and an accepted display token. A production interface should carry a typed result and explicit fields all the way to the presenter. The slash encoding in the Java labs is restricted to reviewed, nonempty classroom values.

### A failure the earlier suite could never detect

Pass a session for U while retaining the offer and label from T. Every local field still agrees. The Chapter 48 reader has no tenant input and can produce its normal token. The composed adapter denies the request. This is an example of a useful architecture test. It exercises a relationship across multiple components that no single original component was asked to understand.

Now run a thought experiment with the defective Chapter 48 reader. The new boundary already suppresses an unequal revision, so the earlier bug can be masked by the outer check. Keep the independent Chapter 48 suite. A green composed test cannot tell you that each participating component would behave correctly if reused elsewhere.

## 60.6 Plan for a cache hit and a revoked session

Imagine a cache indexed only by site, episode and revision. A read from T fills that key. The next read comes from U. A valid session in U does not make the object cached for T safe to serve. Partition by the appropriate resource scope, verify the scope of the retrieved object, and apply the current permission decision before returning protected content. If the output varies by viewer or policy, account for those dimensions or avoid sharing the rendered result.

For a revocation drill, start with a visible reminder. Change the membership while the screen remains open. Force a refresh, reconnect a second client and test the cached path. Check that the old message is cleared according to the agreed revocation requirement. Define how a disconnected client behaves. Immediate revocation of information already seen by a human is impossible. Be precise about which future reads and which retained displays the system can control.

A failed permission lookup also needs a product response. Suppressing the reminder protects the record, but Meera may still be responsible for the case. The desk needs a separate authorized recovery procedure. Assign an operations owner and rehearse it before rollout. An access-control decision can be correct while the business process still fails.

## 60.7 Java workshop · Boundary

**Working directory** · [code/chapter-60](../code/chapter-60/README.md) · JDK 21 and PowerShell 7

### Make a prediction

Fields are trusted tenant, assigned site, current role, resource tenant, resource site, status, authoritative revision and projection revision. Dash indicates missing data. Tokens are case sensitive. The lookup is already bound to one episode.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | T/N/supervisor/T/N/pending/4/4 | SHOW | Authorized snapshot |
| C02 | T/N/supervisor/U/N/pending/4/4 | DENY | Shared site name |
| C03 | T/N/supervisor/T/S/accepted/4/4 | DENY | Wrong site |
| C04 | T/N/observer/T/N/pending/4/4 | DENY | Role changed |
| C05 | T/N/supervisor/T/N/pending/4/5 | REFRESH | Projection mismatch |
| C06 | T/N/supervisor/T/N/withdrawn/4/5 | HIDDEN | Withdrawal wins |
| C07 | T/N/supervisor/T/N/paused/4/4 | DENY | Unknown lifecycle |
| C08 | -/-/supervisor/-/-/pending/4/4 | DENY | Missing scope |

**Claude Code review brief**

> Hold site, episode and revision constant while changing only tenant identity. Then vary lifecycle across the tenant boundary. Explain which distinctions must disappear, which evidence is still missing and why label correlation needs a separate test.

### Reproduce the starter defect

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Compare the [starter](../code/chapter-60/starter/Boundary.java) with the observed history. Look for completed checks and exit 1.

```text
PASS C01
FAIL C02 expected DENY, saw SHOW
PASS C03
PASS C04
PASS C05
PASS C06
PASS C07
PASS C08
Cases = 8, failures = 1
```

The starter leaves a literal false where the tenant mismatch belongs. Restore the equality check between trusted and resource tenant before interpreting the status. Keep the negative matrix even after the simplest example passes. It catches implementations that hide only pending offers across the boundary.

### Repair and verify

Create `work` once. Keep any edits from an earlier attempt.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

Edit `work/Boundary.java`. Keep the [case table](../code/chapter-60/specifications/cases.md) and [test reader](../code/chapter-60/tests/Checks.java) unchanged. Run these commands after the repair.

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

public final class Boundary {
    public static String run(String input) {
        var p = input.split("/",-1);
        if (p.length!=8) return "DENY";
        for (var field : p) if (field.isBlank() || field.equals("-")) return "DENY";
        if (!p[2].equals("supervisor") || !p[0].equals(p[3]) ||
            !p[1].equals(p[4])) return "DENY";
        return switch (p[5]) {
            case "accepted", "withdrawn" -> "HIDDEN";
            case "pending" -> p[6].equals(p[7]) ? "SHOW" : "REFRESH";
            default -> "DENY";
        };
    }
}
```

## 60.8 What can a caller learn across a tenant boundary?

Keep the same site code and vary lifecycle and both revisions. Every out-of-tenant request must return the same decision in this model. Response timing, cache behavior and log exposure require separate integration tests.

Run the [generated checks](../code/chapter-60/tests/Explore.java) against the original and your repair. The completed variant supplies a separate reference.

```powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant work
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter output**

```text
First discrepancy for T/N/supervisor/U/N/accepted/1/1
Expected DENY, saw HIDDEN
Checks = 100, failures = 75
```

The reference result is `Checks = 100, failures = 0`. Inspect how the expected values are constructed before trusting the count.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Boundary.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (var status : List.of("accepted","withdrawn","pending","unknown"))
            for (int a=1;a<=5;a++) for (int b=1;b<=5;b++)
                expect("T/N/supervisor/U/N/"+status+"/"+a+"/"+b,"DENY");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 60.9 Lead an architecture review

Ask three people to take different positions. The product owner describes what the desk should see during an outage. The platform engineer identifies where scope is enforced before data access. The test engineer supplies an example capable of distinguishing a tenant-aware reader from a site-only reader.

A credible release packet includes the decision record, scoped read tests, the seven composed observations, tests of revocation and cache hits, a UI clearing demonstration and a recovery procedure. In this chapter the decision record and Java observations are available. The service, cache and browser exercises are proposed integration work. Do not sign them off from a simulated role string.

**Challenge.** A regional supervisor now covers N and S within T. Should the team remove the site check? Replace the single assignment with a reviewed set of authorized sites for the active tenant and requested operation. Keep the label and offer bound to the same site. Add an allowed second site, a denied third site and a same-named site in U. A broader assignment changes the permission test. It does not relax correlation.

**Transfer the decision to a framework.** In OpenSpec, name the affected read capability and preserve the old same-tenant scenarios. In Spec Kit, classify the change as display and add an explicit cross-tenant refusal. In BMAD, request the two-company example during story review. In GSD, bind the phase verification to the new fixture revision. In every case retain an independent execution result and a named decision owner.

The most valuable artifact in this review may be the smallest one. Two rows agree on every local identifier and belong to different customers. The next governance question is who can approve an exception to an architectural rule, for how long, and with what evidence.

[← Chapter 59](chapter-59.md) · [Contents](contents.md) · [Chapter 61 →](chapter-61.md)
