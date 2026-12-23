# Chapter 7 · Designing Scenarios and Acceptance Criteria

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part II · Specification Engineering and Design

[← Chapter 6](chapter-06.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-07/README.md) · [Chapter 8 →](chapter-08.md)

## 7.1 A delivery receipt with the wrong name

Ravi has been on duty for three minutes when Meera calls him from the staff parking area.

“Have you seen the message about 407?”

He checks his phone. His inbox is empty. A parcel with two possible delivery addresses is still on the packing bench. Meera reads him the message and waits while he finds the case.

The next morning, the engineer investigating the incident brings four records to the warehouse.

| Record | Observation |
| :--- | :--- |
| Hold monitor | The address hold reached its ten-minute threshold at 17:59:55. |
| Request log | One escalation was recorded at 17:59:58. |
| Duty roster | Meera covered the desk until 18:00. Ravi took over at 18:00. |
| Notification service | One message was delivered at 18:00:03. |

The operations manager asks to see the delivery receipt. The engineer opens the detail view. The name on the receipt is Meera's.

“What time did you ask the roster about?” she asks.

The engineer had been looking for a missing message. It takes him a moment to see why the question matters.

In Chapter 6, we settled when an address hold becomes eligible for escalation. We deliberately left the recipient decision open. North now has to choose between several reasonable interpretations of *the person on duty*. That decision will change which evidence the team needs before it can accept the feature.

The incident is fictional. The exercise is practical. By the end of the lab, you will have a set of Java components whose individual checks all pass, a reproducible failure when they work together, and a one-line correction whose significance is easy to miss in a code review.

Before reading further, write the acceptance criterion you would give the engineer. Keep it to two sentences. We will come back to it.

## 7.2 Decide which promise the example is testing

The team starts with an ordinary acceptance criterion.

> When an address hold becomes overdue, the system sends one notification to the duty lead.

Three members of the review group agree. Then each writes the expected recipient for order 407.

| Reviewer | Interpretation of duty lead | Expected recipient |
| :--- | :--- | :--- |
| Customer service representative | The person responsible when the hold became due | Meera |
| Engineer maintaining the request log | The person responsible when the request was recorded | Meera |
| Warehouse supervisor | The person responsible when the application first attempts delivery | Ravi |

The first two interpretations happen to produce the same answer. That coincidence can survive an entire acceptance review if everybody discusses only this incident.

The supervisor explains her preference. The outgoing lead can leave the site once the handover is complete. A delayed request sent for the first time after handover should reach someone still able to act. The incoming lead can inspect the parcel, call the packing desk and arrange an intervention.

For this teaching case, North Warehouse Operations chooses the **first delivery attempt** as the point at which the recipient is selected. The choice is local to North. A different organization might assign responsibility when a case is opened and require an explicit transfer before anyone else can take it over.

There is a practical consequence. If Meera already received a message before six, the application will not send Ravi another copy merely because the shift changed. Who takes over *unacknowledged work* is a different question. North still needs an operational process for it.

An acceptance criterion becomes more useful when it says which question it settles and leaves the others visible.

### Four artifacts that are easy to confuse

In this book, we use the following distinctions when reviewing a change.

| Artifact | Job it performs | Example for North |
| :--- | :--- | :--- |
| Requirement | States the behavior or outcome someone needs. | Delayed first escalations must reach the lead responsible when delivery is attempted. |
| Acceptance criterion | Defines a condition a reviewer can use to accept or reject the behavior. | With exactly one matching shift, one arrival belongs to that lead and none to another lead. |
| Scenario | Supplies a particular history in which the condition matters. | A request is recorded two seconds before handover and sent three seconds after it. |
| Test | Arranges that history, exercises a system and compares observations with the expected outcome. | Java replays S05 and compares the request count, hold state, routing status and recipient list. |

One criterion may need several scenarios. A single scenario can exercise several criteria. Forcing a one-to-one relationship between the two can leave gaps or produce a stack of repetitive tests that no one wants to review.

For example, the rule about one arrival must survive delayed processing, repeated delivery attempts and a shift change. An example that reaches Ravi once under ordinary conditions gives us very little evidence about what happens when the same request is picked up twice.

### Read a criterion as a possible rejection

Try to finish this sentence.

> We would reject the feature if ...

For North, the team can now finish it several ways.

- Ravi receives nothing because the application chose Meera from an old roster instant.
- Ravi receives the message, but Meera receives an unnecessary copy.
- The request disappears because two shift records overlap.
- A late retry sends a message for a hold that closed before the first attempt.
- The routing service marks the parcel resolved merely because it delivered an escalation.

Each sentence suggests an observation. The second requires visibility into more than Ravi's inbox. The third requires an inspection of retained work. The fifth requires a view of the hold independent of the delivery result.

If you cannot explain what evidence would lead you to reject a feature, the criterion may still be expressing an aspiration.

## 7.3 Build a pair of histories that settles the argument

The order 407 incident distinguishes delivery time from both earlier choices. It does not distinguish the deadline from the recording time.

Keep the handover at six. Keep the deadline at 17:59:55. Keep the first attempt at 18:00:03. Change only the recording time.

| History | Due | Recorded | First attempt |
| :--- | :--- | :--- | :--- |
| S05 | 17:59:55 | 17:59:58 | 18:00:03 |
| S06 | 17:59:55 | 18:00:01 | 18:00:03 |

Ask each reviewer to predict both answers using the same interpretation throughout.

| Selection rule | S05 | S06 |
| :--- | :--- | :--- |
| Use the deadline. | Meera | Meera |
| Use the recording instant. | Meera | Ravi |
| Use the delivery attempt. | Ravi | Ravi |

Now each interpretation produces a distinct pair of answers. The team can settle the policy in a two-minute discussion without inspecting a line of Java.

There is a second benefit. Suppose the software fails S05 and passes S06. Before opening the implementation, you already have a plausible explanation. The application may be using the recording instant. If both cases deliver to Meera, investigate the deadline or a fixed assignment. These patterns guide the investigation. Other bugs can produce the same symptoms.

![The same request can go to Meera or Ravi depending on the instant supplied to the roster.](images/chapter-07/handover.png)

*Figure 7.1 · The roster can answer both questions correctly. The caller has to ask the right one.* [Mermaid source](images/chapter-07/handover.mmd)

### Change one fact and predict what must stay the same

S05 and S06 demonstrate a useful form of reasoning. Under North's policy, moving the recording time across the handover should leave the recipient unchanged, provided the request is still pending at the same delivery attempt.

Write this expectation down before constructing a larger suite. It gives you a property that can be checked across many generated histories.

Now change the delivery time instead.

| History | Recorded | First attempt | Expected recipient |
| :--- | :--- | :--- | :--- |
| S03 | 17:59:55 | 17:59:59 | Meera |
| S04 | 17:59:55 | 18:00:00 | Ravi |

The request identity, count and hold state should remain the same. The recipient should change. Those are different predictions about different parts of the result.

A particularly weak test would assert only that a message arrived. It would pass under all three selection rules. A stronger test identifies the intended recipient, records the number of arrivals and checks the unaffected business state.

### Define the boundary at six

North represents a duty interval as **start inclusive, end exclusive**. A shift starting at 18:00 includes an attempt at 18:00. A shift ending at 18:00 excludes it.

Mathematically, a shift covers an instant *t* when

$$
\text{start} \leq t < \text{end}.
$$

With adjacent shifts, exactly one row covers the handover instant. If both intervals included their ends, two leads would appear eligible. If both excluded their starts and ends, the application could find nobody at the precise instant a shift changed.

This convention settles the ordinary boundary. It does not repair an actual gap or overlap in the stored roster. Those need their own outcomes.

## 7.4 Write a scenario someone can challenge

Here is the first version of S05 that the engineer brings to the review.

> **Given** an overdue hold and a valid roster  
> **When** the escalation is processed  
> **Then** the correct supervisor receives it.

The three keywords give the sentence a familiar shape. They do very little to help the warehouse supervisor disagree with it. *Overdue*, *valid*, *processed* and *correct* hide most of the choices that caused the incident.

Try the following version.

> **Given** North order 407 has one open hold episode, due at 17:59:55, and a first request recorded at 17:59:58  
> **And** Meera's shift ends at 18:00:00 and Ravi's begins at that instant  
> **And** no notification has been delivered for this episode  
> **When** the first delivery attempt occurs at 18:00:03  
> **Then** Ravi's test inbox contains exactly one arrival for this episode  
> **And** no other inbox contains an arrival for it  
> **And** the original request remains recorded once and the hold remains open.

A reviewer can disagree with this version. That is a mark in its favor. The customer service representative can point to the exact choice that sends the message to Ravi. The warehouse supervisor can check that the hold stays in force. The engineer can identify which observations the test harness must collect.

### Given · Supply the facts that matter

A useful starting condition tells the reader what already exists, what the actors know and what obligations remain outstanding.

For S05, the supervisor's name matters because it lets us identify the wrong recipient. The printer manufacturer does not matter. The earlier history of the address conflict matters only to the extent that it left an open hold with a known deadline.

If you find yourself writing twelve lines of setup before the action, ask whether you are describing infrastructure or business state. A reviewer needs to know that the request exists. They rarely need the sequence of database inserts used to create it.

There are exceptions. If the defect concerns a lost event between two writes, the order of those writes belongs in the scenario. Relevance comes from the disputed behavior.

### When · Name the decision point

“Process the escalation” could refer to creating a request, picking it up, sending it, accepting it at a gateway or presenting it to a human. North chooses the instant the application starts the first delivery attempt and resolves the roster for that attempt.

The teaching model treats selection and a successful test delivery as one sequential operation. A real application can spend time between selection and transport acceptance. If a shift changes during that interval, the recipient still comes from the chosen decision point unless the business explicitly adopts a different rule.

### Then · Observe the outcome and its cost

The final lines of S05 protect three obligations that are easy to lose during implementation.

First, the person who can act must be the recipient. Second, sending the right message must not generate extra copies. Third, notification must leave the physical hold intact.

A test that verifies a call to a method named `sendToCurrentLead` cannot establish those facts. The method could use the wrong timestamp internally. A fake mail service that always reports success might conceal the same mistake.

The lab therefore records the recipient at a separate test endpoint and inspects the resulting list. The reader can see whether the wrong name was supplied even when the application reports a successful delivery.

### Be explicit about the observer

For the exercise, each scenario has a dedicated test inbox that records every arrival across recipients. There are no unrelated orders, retries in flight or background deliveries. An empty list at the end is a meaningful observation within this model.

In a live system, “Meera receives nothing” needs a scope. Which episode? Which channel? For how long? What if the delivery feed is disconnected? We will return to those questions after the lab. They determine whether an absence is evidence or merely a lack of information.

## 7.5 Design the cases that change the outcome

The warehouse team has agreed on the ordinary handover. It is tempting to instruct a coding assistant to generate twenty more examples. Before doing that, ask which business decisions still lack a difficult case.

### A gap in the roster

Meera's shift ends at 18:00. Ravi's begins at 18:01. The notification is attempted at 18:00:03.

Should it go to Meera because she was the last lead on duty? Should it wait 57 seconds for Ravi? Should the system call an area manager?

For this exercise, North chooses a visible review disposition. Preserve the request, keep the hold open and make no automatic delivery. A later scheduler invocation cannot quietly convert the request into an ordinary delivery. An authorized recovery process must take responsibility for the exception.

This choice has a cost. Someone must watch the review queue. The lab proves only that the request reaches REVIEW. It does not establish that anybody sees the case or that the escalation has reached a responsible person.

### Two people appear eligible

An early handover creates an overlap. Ravi begins at 17:59 and Meera stays rostered until 18:01. Both appear eligible at 18:00:03.

An engineer proposes taking the first match. Ask what happens if the roster service returns the same rows in reverse order. An answer that changes solely because the rows arrived differently is unlikely to reflect a deliberate assignment rule.

North sends the overlap to REVIEW as well. The rule counts shift rows. Even two records carrying the same person's name are treated as an ambiguity in this exercise. A future roster-cleaning rule could distinguish duplicate entries from genuinely conflicting assignments. It should bring its own examples.

### Closure before delivery

A request was valid when recorded. A supervisor then resolved the address conflict before anyone attempted delivery. Chapter 6 left this choice open.

North decides to suppress the pending notification. Preserve the request as historical evidence. A later audit must still be able to explain why the monitor created it.

Compare three final views.

| History | Recorded requests | Routing status | Arrivals |
| :--- | :--- | :--- | :--- |
| Hold closes before the monitor records anything. | 0 | EMPTY | None |
| Hold closes after recording and before delivery. | 1 | SUPPRESSED | None |
| Hold closes after delivery. | 1 | DELIVERED | One |

An assertion that checks only an empty inbox cannot tell the first two cases apart. An assertion that checks only whether the hold is closed cannot tell any of them apart.

### Two events with the same visible time

In S13 and S14, the record shows both closure and the delivery attempt at 18:00:00. The example supplies their order separately.

| History | First event at six | Second event at six | Expected result |
| :--- | :--- | :--- | :--- |
| S13 | Close | Send | Preserve one suppressed request. |
| S14 | Send | Close | Preserve one delivery to Ravi. |

These examples use the order written in the scenario as the order in which the operations take effect. Equal timestamps do not establish that order in a distributed service. If the real system cannot say whether an action became irreversible before closure, the acceptance review has uncovered a design problem.

![A pending escalation either closes before sending or reaches roster selection. A unique match permits one arrival, while a gap or overlap retains the request for review.](images/chapter-07/routing.png)

*Figure 7.2 · The first decisive event determines the routing history. Closure after delivery cannot erase the arrival.* [Mermaid source](images/chapter-07/routing.mmd)

### Put the decisions where the next team can find them

The companion [ROUTE-01 specification](../code/chapter-07/specifications/ROUTE-01.md) records six acceptance criteria, the roster fixtures and the remaining integration work. The following summary shows why each cluster of scenarios exists.

| Criterion | Observation | Particularly useful cases |
| :--- | :--- | :--- |
| A1 · Record once when eligible | An early poll creates no request. Later polls preserve the first. | S01, S02, S07 |
| A2 · Route at the first attempt | The recipient follows the attempt time, including equality. | S03–S06 |
| A3 · Preserve ambiguous work | A gap or overlap produces review without automatic delivery. | S08, S09, S15 |
| A4 · Respect a prior closure | A pending request is suppressed. An absent one stays absent. | S10, S11, S13 |
| A5 · Preserve a delivery | Later closure and repeated sends do not erase or duplicate it. | S07, S12, S14, S16 |
| A6 · Avoid unrelated effects | Sending without pending work does nothing. Sending does not resolve the hold. | S01, S03, S07, S11 |

This table doubles as a review agenda. Start with the row whose failure would be hardest to detect in production. In North's case, a supervisor can report an unwanted alert. A request silently stranded during a roster gap may have nobody to report it.

## 7.6 Build a test that can see the disagreement

Our lab connects four small pieces of Java. Each has a job that a reader can inspect.

| Component | Responsibility | What it cannot decide alone |
| :--- | :--- | :--- |
| [HoldPolicy](../code/chapter-07/HoldPolicy.java) | Decide whether a first request is due. | Who should receive it |
| [Roster](../code/chapter-07/Roster.java) | Return all the shifts covering a supplied instant. | Which instant the application should supply |
| [Inbox](../code/chapter-07/Inbox.java) | Record the name on every simulated delivery. | Whether that name belongs to the right person |
| [Escalation](../code/chapter-07/completed/Escalation.java) | Coordinate recording, roster lookup, delivery and closure for one episode. | Whether a real phone displayed the message |

The first component is the unchanged Chapter 6 implementation. We could have replaced it with a stub that always says REQUEST. Had we done that, the early poll in S01 would have told us little about the contract between eligibility and recording.

### Make the test endpoint deliberately unsophisticated

Here is the entire inbox used by the lab.

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Test endpoint. Preserve duplicates so that a test can detect them. */
public final class Inbox {
    private final List<String> arrivals = new ArrayList<>();

    public void deliver(String lead) { arrivals.add(Objects.requireNonNull(lead)); }
    public List<String> arrivals() { return List.copyOf(arrivals); }
}
```

The list preserves duplicates. This matters. If the inbox stored only the most recent recipient, a second message to Ravi would overwrite the first. If it used a set, two arrivals for Ravi would appear as one. Either design could make a broken implementation look correct.

The inbox also accepts whatever name the caller supplies. It never consults the roster. If it silently rerouted every delivery to the current lead, our observation would conceal the application's mistake.

The test has an important limitation. A dedicated inbox per episode gives us perfect isolation by construction. We cannot use this suite to claim that two tenants sharing a broker receive the right messages. That needs a shared fixture with distinct identities and observable correlation.

### Separate input facts from expected answers

A common way to weaken S05 is to calculate the expected recipient with the application's own lookup.

Imagine that the test asks the roster for the person covering the request time. The coordinator accidentally asks the same question. Expected and observed values agree. Ravi is still waiting.

The scenario table names Ravi independently. A warehouse reviewer can dispute the cell without reading Java. The generated checks use a second approach. They derive their answers from simple regions of a fixed timeline. Neither set of expectations is taken from the coordinator under test.

There is still room for a shared misunderstanding. If the entire team incorrectly believes the outgoing lead should receive every late alert, both code and tests may faithfully encode the wrong decision. That is why the two-history discussion with the duty lead belongs before automation.

## 7.7 Lab · Six component checks pass, six scenarios fail

Allow about 50 minutes. Extract the repository and open `code/chapter-07` in VS Code on Windows 11. Use PowerShell and JDK 21. The lab runs locally with no network, broker, spreadsheet application or real notification service.

### Step 1 · Predict the recipients before inspecting the coordinator

Use Claude Code in Plan mode.

> Read specifications/ROUTE-01.md and specifications/scenarios.md only. Predict S05 and S06 under three policies, selecting at the deadline, at request recording and at the first delivery attempt. Explain why S03 and S04 are both necessary. Identify a case in which seeing DELIVERED would be insufficient evidence. Leave the files unchanged.

Check the predicted recipients against Section 7.3. If the assistant answers with one name per row and no alternatives, ask for the three policies side by side. The aim is to expose the decision the implementation has to make.

### Step 2 · Read the miniature event language

The handover instant is 18:00:00 UTC on 15 April 2030. We call it zero. Negative offsets precede handover. Positive offsets follow it. One offset unit is one second.

The episode opens at −605 seconds, or 17:49:55. The ten-minute threshold therefore lands at −5 seconds, or 17:59:55. In this exercise, an eligible poll records its request at the same instant. That simplification keeps the lab focused on the gap between recording and delivery.

| Token | Meaning |
| :--- | :--- |
| `POLL@-2` | Evaluate the hold and, if eligible, record a request at 17:59:58. |
| `SEND@3` | Attempt delivery of pending work at 18:00:03. |
| `CLOSE@0` | Resolve the episode at exactly 18:00:00. |

Each row begins with a fresh, open episode and an empty inbox. Read tokens left to right. The runner accepts equal consecutive times and rejects a clock that goes backwards. A dash in Arrivals represents an empty list.

Here is the complete [executable scenario table](../code/chapter-07/specifications/scenarios.md).

| ID | Roster | Events | Open | Requests | Status | Arrivals |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| S01 | NORMAL | POLL@-6 SEND@-5 | yes | 0 | EMPTY | - |
| S02 | NORMAL | POLL@-5 | yes | 1 | PENDING | - |
| S03 | NORMAL | POLL@-5 SEND@-1 | yes | 1 | DELIVERED | Meera |
| S04 | NORMAL | POLL@-5 SEND@0 | yes | 1 | DELIVERED | Ravi |
| S05 | NORMAL | POLL@-2 SEND@3 | yes | 1 | DELIVERED | Ravi |
| S06 | NORMAL | POLL@1 SEND@3 | yes | 1 | DELIVERED | Ravi |
| S07 | NORMAL | POLL@-2 POLL@1 SEND@3 SEND@4 | yes | 1 | DELIVERED | Ravi |
| S08 | GAP | POLL@-2 SEND@3 | yes | 1 | REVIEW | - |
| S09 | OVERLAP | POLL@-2 SEND@3 | yes | 1 | REVIEW | - |
| S10 | NORMAL | POLL@-2 CLOSE@0 SEND@3 | no | 1 | SUPPRESSED | - |
| S11 | NORMAL | CLOSE@-5 POLL@-5 SEND@0 | no | 0 | EMPTY | - |
| S12 | NORMAL | POLL@-5 SEND@-1 CLOSE@0 SEND@3 | no | 1 | DELIVERED | Meera |
| S13 | NORMAL | POLL@-2 CLOSE@0 SEND@0 | no | 1 | SUPPRESSED | - |
| S14 | NORMAL | POLL@-2 SEND@0 CLOSE@0 | no | 1 | DELIVERED | Ravi |
| S15 | GAP | POLL@-2 SEND@3 SEND@61 | yes | 1 | REVIEW | - |
| S16 | NORMAL | POLL@-2 SEND@-1 SEND@3 | yes | 1 | DELIVERED | Meera |

The NORMAL roster hands over at zero. GAP delays Ravi's start until second 60. OVERLAP starts Ravi at second −60 and keeps Meera on duty until second 60. The detailed intervals appear in ROUTE-01.

Choose S15 and read it aloud. The first attempt falls in the gap. By the second attempt Ravi is available. The expected result is still REVIEW. This row distinguishes North's decision to retain ambiguous work from a policy that quietly retries until the roster becomes convenient.

### Step 3 · Run the starter

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

The [starter output](../code/chapter-07/expected-output/starter.txt) begins with six passing component checks. These check the outgoing and incoming roster boundaries, gap and overlap detection, hold eligibility and the inbox's ability to expose duplicate arrivals.

The scenario runner then reports six failures among sixteen histories. The script exits with code 1. Focus on S05 first.

| Field | Expected | Observed |
| :--- | :--- | :--- |
| Hold remains open | Yes | Yes |
| First request count | 1 | 1 |
| Status | DELIVERED | DELIVERED |
| Arrivals | Ravi | Meera |

Every field except the name agrees. A dashboard built from the other three fields could congratulate the team on a successful escalation.

Next compare S08 with S09. The starter fails the gap case and passes the overlap case. How can one wrong timestamp make the results look so different?

At second −2, the GAP roster still contains Meera. At second 3, it contains nobody. Selecting early hides the gap. In the OVERLAP fixture both instants have two matching shifts. Either selection time produces REVIEW. S09 passes even though the coordinator asks about the wrong instant.

A passing example does not certify every decision made along its path. It tells you that the particular observation agreed for those inputs.

### Step 4 · Locate the first divergence

Ask Claude Code for an explanation before an edit.

> Read starter/Escalation.java, Roster.java and expected-output/starter.txt. For S05, identify the first method call whose argument differs from the agreed history. Explain why S06 and S09 pass under the same defect. Do not change the roster, policy, tests or implementation.

The important line supplies `recordedAt` to `roster.matches`. The roster correctly returns the lead covering that instant. The coordinator has the attempt time available as `at`.

Changing the comparison inside the roster would damage the ordinary interval rule. Delaying request creation would distort the Chapter 6 record. The narrow repair belongs in the call connecting the two components.

### Step 5 · Correct a working copy

Create the work folder once. Preserve any existing edits if you have already started the lab.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Choose an editing mode in Claude Code that allows you to inspect the proposed diff.

> Modify only work/Escalation.java. Select the roster at the first delivery attempt as required by A2. Preserve when the request was recorded, the existing shift interval logic, the handling of zero or multiple matches, and the rules for closure and repeated sends. Show the smallest change and explain which failing histories it repairs.

For a manual repair, replace `roster.matches(recordedAt)` with `roster.matches(at)` in the attempt method.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both should report six passing component checks and sixteen passing scenarios. The first run verifies your edit. The second uses the supplied reference implementation.

### Step 6 · Add a history that tests an assumption

The approved overlap example attempts delivery inside the overlap. Suppose a request was recorded during the overlap but is first sent at the exact instant Meera's extended shift ends. Should the application still send it to review?

Create a separate trial file.

```powershell
Copy-Item .\specifications\scenarios.md .\trial.md
```

Append only the S17 data row beneath the existing rows. Preserve the header and save as UTF-8 without a byte order mark.

| ID | Roster | Events | Open | Requests | Status | Arrivals |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| S17 | OVERLAP | POLL@-2 SEND@60 | yes | 1 | DELIVERED | Ravi |

```powershell
.\scripts\verify.ps1 -Variant work -Examples .\trial.md
$LASTEXITCODE
.\scripts\verify.ps1 -Variant starter -Examples .\trial.md
$LASTEXITCODE
```

The corrected copy should pass seventeen scenarios. The starter should fail seven. S17 exposes the opposite effect from S08. Looking up the roster too early can send work to review unnecessarily as well as deliver an alert to a person who has gone off duty.

## 7.8 Read the correction in context

Here is the complete [reference coordinator](../code/chapter-07/completed/Escalation.java). Look for the two places where the recording instant matters and the place where it would be misleading.

```java
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** One tenant, one hold episode, sequential events and a dedicated test inbox. */
public final class Escalation {
    public enum Status { EMPTY, PENDING, DELIVERED, REVIEW, SUPPRESSED }
    public record View(boolean open, int requests, Status status, List<String> arrivals) {}

    private final Instant opened;
    private final Roster roster;
    private final Inbox inbox;
    private Instant last;
    private Instant recordedAt;
    private Instant resolvedAt;
    private int requests;
    private Status status = Status.EMPTY;

    public Escalation(Instant opened, Roster roster, Inbox inbox) {
        this.opened = opened;
        this.last = opened;
        this.roster = roster;
        this.inbox = inbox;
    }

    private void advance(Instant at) {
        if (at.isBefore(last)) throw new IllegalArgumentException("Events out of order");
        last = at;
    }

    public void poll(Instant at) {
        advance(at);
        var decision = HoldPolicy.evaluate(opened, at, Optional.ofNullable(resolvedAt),
                recordedAt != null);
        if (decision.action() == HoldPolicy.Action.REQUEST) {
            recordedAt = at;
            requests++;
            status = Status.PENDING;
        }
    }

    public void resolve(Instant at) {
        advance(at);
        if (resolvedAt == null) resolvedAt = at;
        if (status == Status.PENDING) status = Status.SUPPRESSED;
    }

    public void attempt(Instant at) {
        advance(at);
        if (status != Status.PENDING) return;
        var matches = roster.matches(at);
        if (matches.size() != 1) {
            status = Status.REVIEW;
            return;
        }
        inbox.deliver(matches.getFirst());
        status = Status.DELIVERED;
    }

    public View inspect() {
        return new View(resolvedAt == null, requests, status, inbox.arrivals());
    }
}
```

### Preserving a fact without giving it the wrong job

The poll remembers when the request was recorded. On a later poll, the presence of that timestamp tells HoldPolicy that a first request already exists. The value remains available to the coordinator even though the current test view exposes only the count.

At delivery, we have a different question. Which roster rows cover this attempt? The method uses its own argument, `at`. Naming the two instants separately makes the one-line correction easier to inspect.

There is room to make the example stronger. Suppose someone changed the recorded timestamp on every poll but kept the count at one. Our view would still show one request. A requirement to preserve the exact original commit time would need that timestamp in the observations. The implementation currently preserves it, but the supplied acceptance table cannot detect every future violation of that fact.

### What the simple state machine buys us

Only PENDING authorizes a first automatic attempt. A delivery, a review disposition or a suppression takes the request out of that state.

S16 tests a common mistake. Meera receives the message while she is still on duty. A second attempt runs after six. Ravi is now the correct lead for a *new* first attempt. He is not entitled to a duplicate of an already completed delivery merely because another worker invoked the method.

If North later requires reminders or automatic handover of unacknowledged work, introduce those as explicit operations. A reminder may have its own due time and recipient rule. Reusing the first-delivery method without an identity for the new obligation makes a legitimate reminder indistinguishable from an accidental duplicate.

### Where the model makes life easy

The method calls the inbox and then records DELIVERED. Our inbox is an in-memory list. There is no network failure, and no other thread can interrupt this scripted history with another operation on the same object.

In a service, a process can stop after the endpoint accepts the message and before the local update commits. Ten seconds later another worker might see PENDING and send again. Moving the state update before the external call creates a different failure window. A crash can leave the request marked delivered even though nothing reached the endpoint.

When a reviewer asks whether the system guarantees one arrival, identify the boundary of the claim. The lab demonstrates one arrival under sequential calls and synchronous test delivery. A live integration needs a defined operation identity, a recovery procedure for ambiguous outcomes and evidence from the destination. The last section of this chapter develops those scenarios.

## 7.9 How much coverage does a scenario suite buy?

Run the generated schedules against both variants.

```powershell
.\scripts\orderings.ps1 -Variant starter
$LASTEXITCODE
.\scripts\orderings.ps1 -Variant completed
$LASTEXITCODE
```

The starter fails 762 of 2,178 schedules. The reference implementation passes all 2,178. The [ordering runner](../code/chapter-07/tests/OrderingChecks.java) makes three deliberate choices.

1. Poll once at every whole second from −5 through 5.
2. For each poll, attempt delivery at every whole second from that poll through 65.
3. Repeat the exercise for NORMAL, GAP and OVERLAP.

A poll at −5 has 71 possible attempt times. A poll at 5 has 61. Across the eleven poll positions there are 726 pairs, and the three rosters bring the count to 2,178.

### Explain the failures without reading the program

For the NORMAL roster, only requests recorded before zero and sent at or after zero expose this defect. Five possible negative recording times combine with 66 possible send times, giving 330 failures.

For GAP, those same five early polls choose Meera even when the request should go to review or to Ravi. That contributes 330 failures. The six polls from zero through 5 fall in the gap. An attempt from 60 through 65 should reach Ravi, while the starter still sees the gap. That contributes another 36.

For OVERLAP, every poll in the chosen range sees two leads. All eleven recording times therefore fail when the first attempt occurs from 60 through 65, contributing 66 failures.

| Roster | Histories exposing the wrong lookup time | Failures |
| :--- | :--- | :--- |
| NORMAL | Early poll followed by a send at or after handover | 330 |
| GAP | Early poll across handover, or poll during the gap followed by a send after it | 366 |
| OVERLAP | Poll during overlap followed by a send once only Ravi remains | 66 |
| Total | All three fixtures | 762 |

This calculation is worth doing once. It gives the team an independent reason to believe the observed failure count. If the runner reported 761 failures, you would have a specific reason to inspect its boundaries.

It would be a mistake to conclude that North misroutes roughly 35 percent of its real alerts. The generator deliberately concentrates events around handover and gives the three rosters equal representation. We have no evidence about how frequently such schedules occur in a warehouse. A test distribution is a choice made by the test author.

### What the generated suite misses

Every generated case has one eligible poll and one attempt. No generated case closes the hold, repeats an attempt or introduces a delivery failure. A program that sends a duplicate whenever called twice could pass every generated schedule.

This is where the small set of named examples earns its place. S07 and S16 each include a second attempt. S12 adds closure between attempts. A reader can inspect the differences without working through thousands of timestamps.

### Ask each example to catch a plausible fault

Run the mutation exercise.

```powershell
.\scripts\mutations.ps1
```

The script changes temporary copies of the reference coordinator one at a time. It checks the failure IDs against the expected set. The original Java files remain untouched.

| Deliberate defect | Scenarios that detected it |
| :--- | :--- |
| Select the lead at recording time. | S04, S05, S07, S08, S14, S15 |
| Use the first match when several shifts overlap. | S09 |
| Allow another send after successful delivery. | S07, S12, S16 |
| Leave the request pending when the hold closes. | S10, S13 |

Look at S09 again. Earlier it passed under the wrong-time defect because the two relevant instants happened to fall inside the overlap. It is now the only named example that catches the first-match shortcut.

A test that seems redundant for one implementation fault may be the only witness for another. Before removing it, ask which plausible wrong behavior becomes harder to detect.

## 7.10 Design acceptance criteria for an absence

A developer asks how long the team must watch Meera's inbox before it can declare that she received no copy.

Inside our lab, the answer is straightforward. Every delivery appends to a list before the call returns. There are no background workers. We inspect the full list after the final operation. For S05, the only acceptable list is one entry for Ravi.

Outside the lab, a broker might route the message through a delayed retry, a fallback channel or a dead-letter queue. An empty inbox at 18:00:04 tells you very little about what may appear at 18:05.

### Define the observation window and the evidence of completion

A credible negative assertion names four things.

| Element | Question for North |
| :--- | :--- |
| Identity | Which tenant, hold episode and logical escalation are we following? |
| Surface | Which inboxes, channels, queues and retry paths could carry a copy? |
| Window | Which event starts observation, and which condition ends it? |
| Completeness | How will we know the observation mechanism was functioning for that period? |

Consider a controlled integration test with two instrumented endpoints. Arrange a unique test escalation. Verify that each endpoint can receive an independent control message. Begin capturing before the request is recorded. Run the handover case. Follow the escalation until the test transport reports all scheduled work for that identity has reached its agreed terminal state. Inspect both endpoint histories and the pending retry records.

If the test environment has no dependable way to establish that all relevant work finished, use a bounded claim. For example, report that no additional arrival was observed during the agreed window. State which paths the test could see. Keep later retries outside the claim.

A timeout in the test harness should not count as a successful negative result. If observation stops because a collector failed, report incomplete evidence.

### A notification can be correct and still leave the work unattended

Meera receives an escalation at 17:59:59 and walks out at 18:00. The test confirms that Ravi did not receive a duplicate. North's first-delivery rule has been satisfied.

Who now owns the parcel?

The answer depends on whether Meera acknowledged the work and whether the incoming lead accepted responsibility. The message went to the right person at the selected instant. The business outcome can still fail.

A separate handover criterion might read as follows.

> At shift transfer, every unresolved escalation without an acknowledged owner shall appear on the incoming lead's outstanding-work list or in a visible exception queue. The transfer record shall identify which outcome occurred.

This is a proposed requirement for discussion. It introduces terms the routing model does not contain, including acknowledged owner, outstanding-work list and transfer record. We would need examples for an acknowledgement arriving during transfer, a missing incoming lead and a transfer interrupted after one system records it.

That is progress. We have identified the next decision without quietly changing the meaning of a completed delivery.

## 7.11 Plan the tests that cross real boundaries

The in-memory lab gives us fast evidence about the agreed rule. A deployment review needs additional observations. Repeating the same Java examples against a larger machine will not produce them.

Start with a failure schedule. Identify the point at which an actor can be paused, the competing event to introduce, and the observation that would settle the outcome.

### Experiment 1 · A roster is corrected while a request waits

At 17:59:58, a request is recorded. At 18:00:01, the roster service publishes a correction. Another lead, Asha, is covering Ravi's shift. The first delivery attempt occurs at 18:00:03.

Our current fixture has only one roster snapshot. It cannot distinguish a fresh read from a cached answer. The team must decide which published roster revision is authoritative and how much delay in propagating changes it can tolerate.

A useful acceptance record includes the version read by the sender, the time covered by that version, the identity on the resulting message and the observed endpoint. If the policy requires the newest applicable revision, demonstrate what happens when that revision cannot be obtained. A successful response from an old cache is precisely the case to challenge.

### Experiment 2 · The endpoint accepts a message and loses the reply

Pause the test endpoint immediately after it records the arrival. Drop the acknowledgement. Restart the sender and let recovery proceed.

The sender may know very little. A transport timeout is consistent with both successful acceptance and a failed attempt. Chapter 4 taught us this lesson at the printer. Here the cost of guessing is a duplicate or missing escalation.

Require a stable logical escalation identity across attempts. Inspect the destination's record for that identity, the sender's recovery state and any subsequent deliveries. If the destination cannot reconcile or deduplicate, the team must decide how ambiguity is handled before it promises a single external effect.

There is a further timing question. Suppose the first attempt targeted Meera just before six and the retry occurs after six. Should an ambiguous retry pick Ravi? A blind second lookup could contact two different people about a single escalation. The policy for a first attempt cannot answer the retry question by itself.

### Experiment 3 · Closure competes with an in-flight send

S13 closes first. S14 sends first. Both assume the send takes effect as one step. Real dispatch can have several stages.

1. A worker reads the pending request.
2. The worker selects a lead.
3. The transport accepts a command.
4. The endpoint records an arrival.
5. The application records the result.

Pause after step 2 and commit closure. Then repeat after step 3. Ask which events the application can still prevent. A rule that forbids all arrivals after closure may be impossible to enforce once an external transport owns the message.

A more defensible contract may prohibit authorizing a new send after closure commits and require a delivered message to show current case status when opened. That proposal changes the promise. It requires a business decision and a corresponding user experience. A reviewer must not silently substitute it for a stronger accepted obligation.

### Experiment 4 · The exception queue is healthy but unstaffed

Create a gap and let a request enter REVIEW. Confirm that the exception appears in the operational queue under the correct site and tenant. Leave it unresolved through handover. Inspect the incoming lead's view and the escalation path if nobody accepts ownership.

A database row marked REVIEW is weak evidence that a person can find the case. If the dashboard defaults to the previous shift or filters out unassigned records, the system can retain the request indefinitely while everyone believes the queue is empty.

For each of these four experiments, preserve the original requirement, the chosen ordering, the test identities and the observation that supports the decision. A screen recording of a successful happy path cannot replace a deliberately interrupted exercise.

## 7.12 Make the review reusable

The [scenario design worksheet](../code/chapter-07/specifications/scenario-template.md) is short enough to use during a design review. Fill it out for one disputed outcome before trying to describe the entire service.

A completed first row for S05 might look like this.

| Field | Review entry |
| :--- | :--- |
| Decision | ROUTE-01 A2, first recipient selection |
| Disputed alternative | Freeze the lead at request recording. |
| Distinguishing history | Record at −2 and send at +3 on the normal roster. |
| Required observation | Exactly one arrival for Ravi, one original request, hold open. |
| Forbidden effect | Any arrival for Meera or duplicate for Ravi |
| Comparison | S06 moves recording to +1 while keeping the attempt fixed. |
| Remaining gap | A roster update in flight and an ambiguous transport outcome |

### What to ask Claude Code after the solution passes

Use the following prompt in Plan mode.

> Review specifications/ROUTE-01.md, specifications/scenarios.md, tests/ScenarioChecks.java and tests/OrderingChecks.java. Identify one criterion that is supported by the named examples but outside the generated schedules. Find one final-state assertion that cannot prove an intermediate event. Propose the smallest new observation needed to close that gap. Distinguish a new fixture from a change to the production contract. Do not edit the files.

A useful answer might point out that a request count of one does not prove the same request retained its original timestamp. Another might identify the inability to see the roster revision used. Ask which extra field or observer would settle the question before accepting a proposal to generate more rows.

### A customization and an extension worth considering

For a framework's scenario template, add a field asking for the strongest plausible alternative implementation. Follow it with a second field asking for the example that would reject that alternative.

For an automated extension, consider a check that compares scenario IDs before and after a change and reports which criteria lost their last linked example. The output could direct a reviewer to S09 when an overlap example disappears.

A validator can count links. It cannot infer that “take the first match” is a risky policy for North. The mutation exercise gives the reviewer concrete evidence of what S09 protects.

Before adopting any of these fields across an organization, try them on another feature. For order cancellation, the alternative implementation might remove every pending instruction. The distinguishing observation is the purchase receipt from Chapter 3. The same two questions work even though there is no shift roster.

## 7.13 Exercises and review notes

### Exercise 1 · Reproduce the complaint with fewer events

A colleague submits a scenario containing five polls, a shift change, three retries and a final closure. It delivers to Meera incorrectly. What is the shortest useful history in this lab?

**Review note.** On the NORMAL roster, one eligible poll before zero and one send at or after zero are enough. S04 tests equality. S05 tests a send strictly after handover. Keep the longer history only if it establishes another obligation, such as preserving the recipient through a retry.

### Exercise 2 · Reverse the roster order

Reverse the order of the two shift records in a disposable copy of the roster fixture. Which expected outcomes should change?

**Review note.** None under ROUTE-01. Unique matches still identify the same lead. Multiple matches still require review. An implementation that chooses the first matching row can change its recipient when the rows are reversed. Compare both fixtures against S09.

### Exercise 3 · Design a negative control for the observer

Replace the test inbox with a collection that silently removes duplicates. Which experiment becomes less trustworthy?

**Review note.** A second delivery to the same person could disappear from the evidence. The component check that deliberately inserts Meera twice should fail before the scenario tests run. This is a useful check of the test instrument itself. A set might still show a wrong second recipient, which is why checking only one duplicate pattern can mislead reviewers.

### Exercise 4 · Change the decision owner’s preference

Operations now wants to assign responsibility at recording time. Is the original starter correct under the new proposal?

**Review note.** The starter consults the roster with the recording instant when SEND runs. With a fixed roster this can look equivalent to freezing the recipient at recording. With a retrospective roster correction, the two behaviors diverge. Decide whether the contract preserves the actual recipient selected at recording, the roster revision then in force or a later interpretation of the earlier instant. The current model cannot distinguish those alternatives.

### Exercise 5 · Investigate a review that never closes

A request enters REVIEW during a gap. The roster is repaired and another SEND does nothing. A developer reports a defect. How should the reviewer respond?

**Review note.** S15 explicitly requires the request to remain in review on a repeated automatic attempt. The system is following the teaching decision. Investigate whether the human recovery workflow exists and is staffed. If operations now wants automatic recovery, define its authority, timing and duplicate-prevention rules before changing A3.

### Exercise 6 · Write a scenario that the current language cannot express

Two warehouses each have an order numbered 407. A manager claims the acceptance suite proves that their alerts cannot be mixed. What is missing?

**Review note.** Each row creates a single isolated episode. Introduce two tenants, overlapping order numbers, distinct authorized rosters and a shared delivery mechanism. Identify both logical escalations at the endpoints. Include a negative assertion about cross-tenant arrivals and a control demonstrating that each endpoint can receive its own message. The existing event notation needs an identity dimension before it can describe this experiment.

## 7.14 A final review at the packing desk

Return to the two sentences you wrote at the beginning. Can a reviewer tell which roster instant governs the decision? Can the test fail if Meera gets a copy as well as Ravi? Can you explain what happens when the roster has no answer?

For the ordinary handover, North can now use the following criterion.

> For a pending first escalation on an open hold, select the unique duty lead whose shift covers the first delivery attempt. In the synchronous acceptance model, record exactly one arrival for that lead, preserve the original request and leave the hold open.

The adjacent criteria handle ambiguity, closure and repetition. The field experiments address the claims the model cannot establish.

When Meera phoned from the car park, she supplied the observation that all four operational records had omitted. She named the person who received the message. A single extra column on a test result would have made the same discrepancy visible before the shift began.

That is a useful question to take into the next acceptance review. **Which fact would a person on the receiving end notice immediately that our tests never inspect?**

Chapter 8 will follow that question into interface contracts. We will examine what the sender and receiver must agree on when a response disappears, a retry crosses a shift boundary and both sides have a reasonable but incomplete account of the same event.

[← Chapter 6](chapter-06.md) · [Contents](contents.md) · [Chapter 8 →](chapter-08.md)
