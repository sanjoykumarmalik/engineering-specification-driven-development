# Chapter 10 · Specifying Reliability, Latency and Cost

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part II · Specification Engineering and Design

[← Chapter 9](chapter-09.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-10/README.md) · [Chapter 11 →](chapter-11.md)

## 10.1 The report that lost its failures

North's service report shows 100 percent timely delivery. The duty lead can name two alerts that never arrived. The engineer opens the query. It starts with the deliveries table.

Each recorded arrival has a timestamp. There is no row for an alert that never came. The query is completely accurate about the wrong population.

This chapter closes Part II by taking the same care with a service objective that we took with a single acceptance criterion. The important design choice happens before anyone calculates a percentage.

![A missing observation remains in the eligible population.](images/chapter-10/decision.png)

*Figure 10.1 · A missing observation remains in the eligible population.* [Mermaid source](images/chapter-10/decision.mmd)

## 10.2 Write a measurement contract

For an illustrative capacity exercise, North proposes that at least 95 percent of eligible episodes should receive a first delivery within 30 seconds of becoming due. This is a proposed measurement rule for the lab. The earlier chapters did not establish an approved delivery target.

An episode enters the cohort by its due instant, not by its delivery date. Include the lower edge of the reporting window and exclude the upper edge. Wait until all eligible observations have had a full 30 seconds and the agreed collection delay before publishing a final count. A hold becoming due just before midnight can be delivered after midnight and still belong to yesterday's cohort.

| Decision | Teaching rule | Alternative that changes the result |
| :--- | :--- | :--- |
| Unit | One logical episode | Count each retry. |
| Time origin | Due instant | Start at transport submission. |
| Endpoint | First observed delivery | Count a locally stored request. |
| Boundary | Include exactly 30 seconds | Require strictly less than 30 seconds. |
| Missing observation | Include in denominator, no timely credit | Drop the episode. |
| No eligible episodes | NO_DATA | Publish perfect compliance. |

A missing arrival and a broken collector are different operational incidents. The model assumes complete measurement infrastructure. If an exit feed is missing, qualify the evidence before attributing all missing observations to the delivery service.

### Count the right failure budget

With twenty eligible episodes, nineteen timely deliveries meet 95 percent exactly. With nineteen eligible episodes, eighteen timely deliveries fall short. Rounding a percentage for display before comparing it with a target can distort the boundary. Compare integer counts by cross multiplication.

Suppose a team has 950 timely results among a thousand eligible episodes. There is no remaining headroom at that exact population. A failed retry of an episode already counted as late does not create a second bad episode. It still consumes capacity and money.

## 10.3 Attach a cost to the outcome

For this lab, pool all allocated costs in the window, including work done for exempt cases, and divide by timely outcomes. The finance owner could instead choose direct cost for eligible episodes only. Decide that distinction before comparing teams.

Consider three episodes. The first costs three cents and arrives on time. A second consumes two cents and never arrives. The third costs four cents and arrives on time. The pooled spend is nine cents. Cost per timely outcome is four and a half cents. A calculation based only on successful work reports three and a half cents and hides the expense of failure.

A lower unit cost may reflect an improved service, a different cohort or a decision to shed hard work. Retain the eligible count, success count, exemptions and spend beside the derived ratio. Separate segments when eligibility or service obligations differ. A single weighted rate can conceal a failing night shift.

### Worked investigation · A fast service with a slow site

North and South submit an identical report format. North records 990 timely deliveries out of 1,000 eligible episodes. South records 10 out of 20. Management asks whether both sites met the proposed 95 percent objective.

The pooled result is 1,000 out of 1,020, roughly 98.04 percent. The simple average of the two site percentages is 74.5 percent. Both calculations use exactly the same observations. The first gives each episode equal weight. The second gives each site equal weight. Neither number answers whether *both* sites met the objective. South achieved 50 percent.

Now consider the cost. North spent 1,980 cents and South spent 100 cents. North's cost per timely episode was 2 cents. South's was 10 cents. The pooled cost was 2,080 divided by 1,000, or 2.08 cents. If the company cuts South's staffing to reduce total spend, the pooled figure might improve while the affected customers wait even longer.

Write the scope directly into the requirement. A promise made separately to every site needs a separate decision for each site. A pooled planning number may still help the capacity team. Label the two outputs so a dashboard owner cannot substitute one for the other.

The chapter's Java class evaluates one supplied cohort. To report per site, partition the eligible population before invoking it. Keep raw numerators, denominators and costs for aggregation. Combining rounded rates later loses information you may need to explain the result.

## 10.4 Lab · Find the denominator error

Open `code/chapter-10` as the workspace in VS Code on Windows. Use PowerShell and JDK 21. The [lab guide](../code/chapter-10/README.md) includes a manual compilation path. The local checks run independently of a model.

### Read the examples before the solution

Each token is delivery delay in whole seconds after due, MISS or EXEMPT, followed by total allocated cents for that episode. All observations are mature, one per episode. Illustrative pooled cost per timely episode in cents. Use bounded nonnegative teaching inputs.

| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | 30/4 | PASS 1/1 cents=4.00 | Threshold included |
| C02 | 31/4 | FAIL 0/1 cents=NA | Late request still costs money |
| C03 | MISS/2 | FAIL 0/1 cents=NA | No missing denominator |
| C04 | EXEMPT/3 | NO_DATA 0/0 cents=NA | No eligible episodes |
| C05 | 2/3 MISS/2 8/4 | FAIL 2/3 cents=4.50 | Count failed attempt spend |
| C06 | EXEMPT/3 2/1 | PASS 1/1 cents=4.00 | Shared spend retained |
| C07 | 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 MISS/1 | PASS 19/20 cents=1.05 | Exactly at 95 percent |
| C08 | 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 MISS/1 | FAIL 18/19 cents=1.06 | One fewer success |

### Review with Claude Code

> Read C03 through C08. Reconstruct the numerator, denominator and pooled spend without using Java. Identify a case where the displayed pass status stays the same while the reported count is wrong.

### Reproduce the discrepancy

```powershell
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The supplied [starter](../code/chapter-10/starter/ServiceWindow.java) compiles. Its first run should exit with code 1. Compare the decisions below with your predictions.

```text
PASS C01
PASS C02
FAIL C03 expected FAIL 0/1 cents=NA, saw NO_DATA 0/0 cents=NA
PASS C04
FAIL C05 expected FAIL 2/3 cents=4.50, saw PASS 2/2 cents=4.50
PASS C06
FAIL C07 expected PASS 19/20 cents=1.05, saw PASS 19/19 cents=1.05
FAIL C08 expected FAIL 18/19 cents=1.06, saw PASS 18/18 cents=1.06
Cases = 8, failures = 4
```

Keep the starter for later comparison. Create a working copy once.

```powershell
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
```

The starter skips MISS before incrementing the denominator. C07 still passes its percentage threshold but reports nineteen eligible episodes instead of twenty. Remove the skip for a missing delivery. Preserve the exemption rule and the short-circuit that guards integer parsing.

### Verify the change

Edit only `work/ServiceWindow.java` for the repair. Leave the approved cases and [runner](../code/chapter-10/tests/Checks.java) intact. Run the working copy before the supplied reference.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should return zero and end with `Cases = 8, failures = 0`. The [saved output](../code/chapter-10/expected-output/completed.txt) covers the supplied rows. Review the changed source separately.

### Reference implementation

```java
import java.util.*;

public final class ServiceWindow {
    public static String run(String input) {
        int due = 0, timely = 0, cents = 0;
        for (String row : input.split(" ")) {
            String[] f = row.split("/");
            cents += Integer.parseInt(f[1]);
            if (f[0].equals("EXEMPT")) continue;
            due++;
            if (!f[0].equals("MISS") && Integer.parseInt(f[0]) <= 30) timely++;
        }
        String quality = due == 0 ? "NO_DATA" : 100L * timely >= 95L * due ? "PASS" : "FAIL";
        String unit = timely == 0 ? "NA" : String.format(Locale.ROOT, "%.2f", (double)cents / timely);
        return quality + " " + timely + "/" + due + " cents=" + unit;
    }
}
```

### Additional experiment · Move a single miss across a reporting boundary

Nineteen timely deliveries and a miss meet the illustrative objective exactly. Eighteen timely deliveries and a miss fall just short. One useful test changes the position of the miss, keeping the membership of each cohort fixed. The percentages and the decision should be invariant under that move.

All costs are zero here so the experiment isolates the denominator. A record with zero allocated cost still represents a real obligation. If the report starts excluding free deliveries, the test should fail. Every success lands exactly on the latency boundary, so changing an inclusive comparison to a strict one also becomes visible.

A calendar window raises a different question. A case due at 23:59:55 may still succeed after midnight. Attribute it to a cohort using the specified time basis and wait until its observation period matures. A report finalized at midnight could count it as missing too early.

Run [the experiment](../code/chapter-10/tests/Explore.java) from the chapter lab in PowerShell. Compare the first discrepancy with the rule you intended to preserve.

```powershell
.\scripts\explore.ps1 -Variant starter
$LASTEXITCODE
.\scripts\explore.ps1 -Variant completed
$LASTEXITCODE
```

**Starter observation**

```text
First discrepancy for MISS/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0 30/0
Expected FAIL 18/19 cents=0.00, saw PASS 18/18 cents=0.00
Checks = 39, failures = 39
```

**Reference observation**

```text
Checks = 39, failures = 0
```

The [PowerShell runner](../code/chapter-10/scripts/explore.ps1) also accepts `-Variant work`. Use it to check your own repair.

```java
import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ServiceWindow.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int size : List.of(19, 20)) {
            for (int miss = 0; miss < size; miss++) {
                var rows = new ArrayList<>(Collections.nCopies(size, "30/0"));
                rows.set(miss, "MISS/0");
                String verdict = size == 19 ? "FAIL 18/19" : "PASS 19/20";
                expect(String.join(" ", rows), verdict + " cents=0.00");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
```

## 10.5 What the model leaves open

The program consumes already reconciled outcomes. It cannot detect a duplicate input episode, a late-arriving correction or a missing monitoring partition. An integration test must establish that the reporting job starts from the authoritative population and reconciles exactly one first delivery per episode.

The output rounds cost for presentation. Financial settlement would require a separate currency and rounding contract. The small integer counts and cents in the fixture are bounded for teaching.

## 10.6 Exercises and review notes

**1. Ten minutes late but eight seconds in transport.** The clock starts at the due instant. A fast transport cannot erase earlier queue delay. Attribute delay to stages while keeping the end-to-end measure intact.

**2. No eligible holds, five cents of shared spend.** Expect NO_DATA and an unavailable unit cost. Preserve the spend in the source ledger. The printed ratio cannot answer the accounting question.

**3. A late record corrects a previous report.** Retain the original publication, the correction time and the affected cohort. Make the revised status traceable rather than rewriting an old decision without explanation.

## 10.7 Part II retrospective

The address hold gave us a precise trigger, a scenario that challenged it, a contract for retries, a history for consumers and a way to measure outcomes. Pick one production metric and walk backwards through those five decisions. Where the path disappears, the next requirement is often waiting.

Part III asks how a framework can retain those decisions while several people and coding agents change the repository.

[← Chapter 9](chapter-09.md) · [Contents](contents.md) · [Chapter 11 →](chapter-11.md)
