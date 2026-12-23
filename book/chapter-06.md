# Chapter 6 · Writing Precise, Verifiable Requirements

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part II · Specification Engineering and Design

[← Chapter 5](chapter-05.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-06/README.md) · [Chapter 7 →](chapter-07.md)

## 6.1 The ten-minute promise

At 5:59 p.m., a warehouse supervisor has one parcel left on her desk. It belongs to North order 407. The customer wants a different delivery address. An old label may already be on the packing floor. Nine minutes ago, the warehouse put the parcel on hold.

The incoming supervisor arrives a little early. The two of them look at the screen together.

“Will it come up on my list at six?”

“I think so. That's when the ten minutes are up.”

At six, the parcel does appear on the incoming supervisor's list. No alert sounds. The outgoing supervisor stays a few minutes to help. At 6:01, a notification arrives on her phone as she walks through the gate.

By the following morning, three people have raised three different questions.

- Why did the alert come a minute late?
- Why did it go to the person who had just left?
- Why did the dashboard count the escalation as on time?

The ticket that implemented the feature reads as follows.

> Alert the responsible supervisor when an address hold has been open for ten minutes.

Point to the words that settle any of those questions.

In Part I, we learned to follow a decision from a business request through its examples, implementation and release evidence. In Part II, we turn to the craft of writing the decision itself. We begin with a sentence that sounds clear when everyone who wrote it is still in the room.

The ten-minute threshold comes from the staffed pilot in Chapter 4. The incident, times and people in this chapter are illustrative. We will use them to separate three kinds of work that often arrive in the same ticket. Someone must decide when a hold becomes due, someone must record and route the escalation, and someone must establish what the duty lead actually received.

By the end of the chapter, you will be able to turn an ambiguous sentence into a small set of reviewable requirements, use pairs of examples to settle disputed meanings, and demonstrate precisely which claims a passing test supports. You'll also learn to recognize a point where the right engineering response is to leave a question open.

## 6.2 Try the two-reader test

Give the ticket to two engineers separately. Ask each to predict the first action the system should take if it evaluates the hold at precisely 18:00:00. The hold was committed at 17:50:00 and remains open. No escalation has yet been recorded.

One engineer says the case is due. The other says the system should wait until the elapsed time exceeds ten minutes. Both can point to familiar phrases from conversations with the warehouse.

| Reader | Working interpretation | Exactly 18:00:00 | 18:00:00.001 |
| :--- | :--- | :--- | :--- |
| Meera | Act once ten minutes have elapsed. | Request | Request |
| Ravi | Act after the hold has exceeded ten minutes. | Wait | Request |

Run their two implementations at 18:00:01 and both pass. Run them at 17:59:59 and both pass. A suite with a thousand randomly selected times might never distinguish the two.

Now imagine a monitor that evaluates on the minute, every minute. At 18:00:00, Ravi's version waits. Its next chance is 18:01:00. A difference that looks smaller than a millisecond in a test has become a full minute at the warehouse.

This is one plausible explanation for the opening incident. We would need the actual scheduler and event records before calling it the cause.

### Ask for a prediction before asking for an opinion

If you ask a team whether ten minutes includes the boundary, the discussion can become a debate about English. Try a more concrete question.

> The monitor runs at six and again at one minute past six. The parcel is still on hold. On which run should the supervisor's escalation first be requested?

North's duty lead chooses the six o'clock run. We can now record an inclusive threshold. The example remains useful even if the team later replaces the periodic monitor with scheduled messages.

The two-reader test is simple enough to use in an ordinary review.

1. Give both readers the same starting facts. Avoid telling them which implementation you favor.
2. Ask each person to write the observable outcome independently.
3. Compare the outcomes. If they differ, identify the smallest fact that would settle the disagreement.
4. Ask the decision owner to choose, record the reason and retain the losing interpretation as a test candidate.

If both readers agree, ask what assumption they supplied without being told. Shared experience can conceal a gap just as easily as disagreement can expose one.

## 6.3 Take the sentence apart

Put the ticket back on the screen. Read it one phrase at a time. The following table is the result of a short review with Order Operations, the warehouse team and the engineer who maintains the monitor.

| Phrase | Plausible readings | Observation that would separate them |
| :--- | :--- | :--- |
| Alert | Record a request, obtain transport acceptance, deliver a message or get a human acknowledgement | The request commits while the duty phone is offline. |
| Responsible supervisor | Person who opened the hold, current assignee or duty lead at the time of escalation | The shift changes while the hold is open. |
| An address hold | One order, one parcel or one uninterrupted period on hold | An order is resolved and later placed on hold again. |
| Has been open | Time since the user clicked, the store committed, or the monitor first observed the hold | The monitor is unavailable for part of the interval. |
| Ten minutes | Elapsed duration, ten calendar-minute changes or ten polling cycles | The hold starts half a second into a minute. |
| When | Exactly once at the threshold, at the first evaluation at or after it, or repeatedly while overdue | The monitor misses the scheduled evaluation and restarts later. |

Each row is a small design meeting waiting to happen. We can make progress without holding all six meetings at once. We need to know which choices belong to the component we are about to implement and which need a separate owner.

### A useful sentence pattern

When a requirement is hard to evaluate, write a first draft using this pattern.

> When a named event occurs, the responsible component shall evaluate a specified resource under stated conditions and produce an observable result. Identify the evidence that would establish the result and any effects that must remain forbidden.

The pattern is a drafting aid. A table may express the final rule more clearly. The purpose is to expose missing decisions while the cost of changing them is low.

For the hold evaluator, the first revision reads as follows.

> When the monitor evaluates an open hold episode with no recorded first escalation, the evaluator shall return REQUEST if the observation instant is at or beyond the opening instant plus 600 elapsed seconds. Before that instant it shall return WAIT.

This reads more precisely, but try the sentence on a resolved hold. It says nothing. What if a request already exists? What if the resolution is dated tomorrow? The next step is to define the rest of the input space.

### Write the prohibition beside the obligation

The sentence also leaves room for a dangerous shortcut. A developer might implement REQUEST by sending a message from inside the evaluator. The next call could send another one.

Add a boundary to the contract.

> Evaluation shall leave the hold, the label release gate and the request log unchanged. It shall perform no notification delivery.

A component can now call the evaluator during a preview, a retry or an investigation without contacting a supervisor. If we want to test that prohibition, we can inspect the method's dependencies and observe the surrounding service during repeated evaluations. A correct return value by itself cannot establish that nothing else happened.

## 6.4 Give the nouns a lifetime

The new term *hold episode* deserves an example. Suppose order 407 follows this history on Tuesday.

| Time | Event | Episode |
| :--- | :--- | :--- |
| 17:50 | Address conflict opens a hold. | E41 |
| 17:57 | The incoming supervisor takes ownership. | E41 |
| 18:00 | The first escalation request is recorded. | E41 |
| 18:04 | The warehouse accounts for the old label and resolves the conflict. | E41 ends |
| 18:20 | A separate address issue places the same order on hold again. | E42 |
| 18:30 | The second episode is still open. | E42 becomes due |

If the application stores a single flag called `alertSent` against the order, the flag may suppress the escalation for E42. Resetting it on every assignment creates the opposite problem. E41 can produce multiple alerts as people change shifts.

A hold episode is one uninterrupted period during which the relevant hold is in force. A handover changes responsibility. It does not open a new episode. A genuine resolution followed by a new hold does.

For North's pilot, the durable identity of the first escalation includes the tenant, hold episode and escalation kind. If episode IDs are unique only within an order, include the order key as well. The business identity must match the scope in which the identifiers are actually unique.

### The noun test

For each noun that appears in a rule, ask four questions.

- What event creates it?
- What can change while it remains the same thing?
- What event ends it?
- Can another instance exist for the same parent?

Apply these questions to an order, a print job and a hold episode. The answers differ. A single order can survive several label revisions and more than one hold. A label job can be retired while the order remains active. An alert for a particular episode may be recorded while the parcel stays on hold.

An object diagram can help a team discuss those relationships. For a time-sensitive decision, a short event history often gives the reviewer more to challenge. A supervisor can point to the 17:57 handover and say, “That should never give us another ten minutes.”

### Turn vague fields into claims that can be observed

| Vague field | More precise fact | Evidence to inspect |
| :--- | :--- | :--- |
| Open | The episode has no committed resolution visible in this snapshot. | Episode history at the observation point |
| Alerted | A first-escalation request was recorded for this episode. | Durable request identity and commit time |
| Delivered | The agreed delivery endpoint supplied a matching delivery observation. | Correlated delivery record |
| Acknowledged | An authorized duty lead explicitly acknowledged this escalation. | Actor, episode and acknowledgement instant |
| Late | A named event exceeded its agreed deadline. | Start, endpoint and the applicable timing rule |

A field name like `alerted` is particularly troublesome because different teams can use it honestly to mean different things. A developer may mean “the queue accepted my message.” A supervisor may mean “I heard my phone.” Both are describing real events. The requirement must say which event counts for each promise.

## 6.5 Separate the clocks before selecting a target

The team reconstructs a possible timeline for the hold. All times in this example use the same time basis. The numbers illustrate distinct measurements.

![The hold starts at 17:50. The deadline passes at 18:00. Recording, delivery and acknowledgement occur at three later times.](images/chapter-06/clocks.png)

*Figure 6.1 · One escalation produces several defensible timestamps. Each answers a different question.* [Mermaid source](images/chapter-06/clocks.mmd)

| Observation | Time | Elapsed since the deadline |
| :--- | :--- | :--- |
| Hold committed | 17:50:00 | Ten minutes before |
| First escalation became due | 18:00:00 | Zero |
| Monitor observed the open hold | 18:00:12 | 12 seconds |
| First request committed | 18:00:13 | 13 seconds |
| Message delivered | 18:00:21 | 21 seconds |
| Duty lead acknowledged | 18:02:00 | 120 seconds |

Suppose a dashboard reports eight seconds of latency. The transport team calculated the interval from 18:00:13 to 18:00:21 correctly. The warehouse waited 21 seconds after the deadline for delivery. The difference is the 13 seconds that elapsed before the transport had anything to deliver.

Now suppose the product manager says, “Can we guarantee it within ten minutes?” That question needs an endpoint and a starting point. If the business forbids sending an escalation before ten minutes have elapsed, a promise to deliver it by that same instant leaves no time for the intervening work.

The team must decide whether it wants a warning before the deadline, a request when the deadline arrives, or a delivery target measured from the deadline. These choices lead to different products. A nine-minute reminder, for instance, may be valuable even if most cases are resolved in the final minute. It also increases the number of interruptions.

### Write the mathematics only where it resolves a dispute

Let `opened` be the authoritative opening instant and `observed` the evaluation instant. North chooses the following relationship.

```text
due = opened + 600 elapsed seconds
```

For an open episode with no prior request, the time condition is `observed >= due`. The comparison includes equality. This is the entire timing calculation for the lab.

A hold opened at 17:50:00.500 becomes due at 18:00:00.500. At 18:00:00.499 it is still one millisecond early. Truncating the deadline to whole seconds would allow an early request. Rounding the display for a human reader is a separate presentation decision.

North uses elapsed duration for this rule. A requirement such as “by the start of the next staffed shift” would require a roster, a local calendar and a policy for exceptions. Adding a fixed duration would answer a different question.

### Select a clock the system can actually defend

The lab supplies explicit Java `Instant` values. Each run receives the same instants and produces the same result. No example waits ten real minutes.

A deployed service needs an answer to a harder question. Who supplied those values? If the opening time comes from a database and the observation time comes from a worker whose clock is slow, the worker may believe a newly opened hold lies in the future.

For this exercise, an observation before opening is invalid. A real service needs an operating response to that result. The service might reread the record and obtain the time from a common authority. Persistent inconsistencies need investigation. Quietly setting a negative age to zero can hide a clock problem and repeatedly postpone escalation.

Preserve the precision that the business rule requires across storage, transport and comparison. A Java policy can distinguish instants a nanosecond apart. If the database stores only whole seconds, the application cannot recover discarded fractions by requesting a more precise clock later.

### Keep the unresolved promises visible

The pilot specifies a ten-minute eligibility threshold. It has yet to approve a maximum delay for a monitor run, a delivery target or an acknowledgement target. A developer may propose values for those measures during capacity planning. Only an agreed decision can turn them into acceptance criteria.

This is a useful place to stop a coding assistant from completing the specification on the team's behalf. Ask it to list unresolved decisions separately. An invented 30-second delivery target can travel through a design, a test suite and a dashboard before anyone remembers to ask who chose it.

## 6.6 Turn prose into a decision table

The evaluator receives four facts from one coherent snapshot.

| Input | Meaning |
| :--- | :--- |
| `opened` | The instant this hold episode began. |
| `observed` | The instant at which the snapshot is being evaluated. |
| `resolved` | A committed resolution instant visible in the snapshot, if one exists. |
| `recorded` | Whether the durable first-escalation request already exists for this episode. |

The [worked requirement](../code/chapter-06/specifications/HOLD-06.md) defines the inputs and operating boundaries. Here is its decision procedure. Read the conditions from top to bottom and use the first matching row.

| Rule | Condition | Outcome | Why it comes here |
| :--- | :--- | :--- | :--- |
| R1 | Observation precedes opening, or resolution falls outside the inclusive interval between them. | INVALID | A contradictory snapshot cannot support an ordinary decision. |
| R2 | A resolution is present. | CLOSED | A resolved case needs no fresh escalation. |
| R3 | A first request is already recorded. | RECORDED | A second evaluation should preserve the earlier request. |
| R4 | Observation is strictly before the deadline. | WAIT | The open case has time remaining. |
| R5 | All earlier conditions are false. | REQUEST | The open case is due and has no recorded first request. |

Every valid outcome also carries the due instant. This makes the deadline available to the caller and lets a test distinguish an accurate decision from a lucky one made with the wrong deadline.

![Time consistency takes priority. Resolution and an existing request are checked before the inclusive time boundary.](images/chapter-06/policy.png)

*Figure 6.2 · A reader can follow any valid snapshot to one outcome. Invalid chronology has its own path.* [Mermaid source](images/chapter-06/policy.mmd)

### Why precedence belongs in the specification

At 18:14 the monitor reads a hold that was escalated at 18:00 and resolved at 18:03. Both `recorded` and `resolved` are present. Which result should the caller receive?

North chooses CLOSED because the caller is building a current work list. A historical report still needs the recorded escalation. The evaluator does not delete it. An alternative interface could return several independent flags, but this one returns a single recommended disposition.

Now imagine a record that says the hold was resolved at 18:03 while the observation instant is 18:00. Checking only whether a resolution exists would put an inconsistent record into CLOSED. R1 takes priority so that the inconsistency becomes observable.

One edge case often prompts a useful discussion. What if the evaluator sees a request before its due instant? The current interface carries a Boolean, not a request timestamp. North chooses RECORDED for an otherwise valid open snapshot with an existing request. Creating another request would compound the problem. An audit must investigate whether the earlier request was premature. The policy cannot reconstruct its timing from the Boolean.

### Test for gaps and overlaps

First remove invalid snapshots. For the remaining inputs, a resolution is either present or absent. If absent, an earlier request is either recorded or unrecorded. For the unrecorded cases, the observation is either strictly earlier than the deadline or at least as late.

These partitions account for the inputs within the stated domain. They say nothing about missing tenant identity, unauthorized actors or unrepresentable dates. The surrounding application must establish those preconditions. In this lab, the opening instant must be within a range that permits adding 600 seconds.

The written rows overlap if read in isolation. A resolved hold can also be overdue. The explicit first-match convention settles the overlap. If a future team converts the table into independent rules that all fire, it must preserve that convention or rewrite the conditions to be mutually exclusive.

## 6.7 Resolve the hardest case at six o'clock

Two records have the same displayed timestamp.

| Event | Displayed time |
| :--- | :--- |
| A supervisor resolves the hold. | 18:00:00 |
| The monitor evaluates the hold. | 18:00:00 |

A reviewer says, “Resolution wins ties.” That sounds helpful. Now ask whether the monitor could see the resolution when it read the record.

If the resolution is visible, R2 returns CLOSED. If the resolution has yet to commit, the evaluator sees an open hold. At the deadline it returns REQUEST. The same display value accompanies two valid histories.

The application therefore needs a rule for the **commit** of the escalation request. North chooses to recheck the same episode's current state when recording the first request. The check and the write must participate in one concurrency decision. A separate read followed by an unconditional write leaves a gap in which resolution can win.

| Ordered history | Evaluator may have returned | Required stored result |
| :--- | :--- | :--- |
| Resolution commits before the first request can be recorded. | REQUEST from an earlier snapshot | No new request for the closed episode |
| First request commits while the episode is open, then resolution commits. | REQUEST | Preserve the historical request and the later resolution. |
| Two monitors evaluate before either writes. | REQUEST twice | At most one durable first request for the episode |

The lab implements the evaluator. A transaction-level test must establish the last column. A Java conditional cannot decide the order of two independent commits to a shared database.

There is a further question after the second history. Should a queued notification still be delivered if the case closes before the transport picks it up? Some warehouses would suppress it. Others would deliver an informational message explaining that the issue was resolved. We leave that choice open. It affects communication and audit obligations, and it needs its own examples.

## 6.8 Lab · Make a one-character disagreement expensive enough to notice

Allow about 45 minutes. Open `code/chapter-06` in VS Code. Use PowerShell and JDK 21. The Java runner reads the same [Markdown examples](../code/chapter-06/specifications/examples.md) a reviewer can inspect. The separate boundary runner generates observations near three deadlines.

### Step 1 · Predict the result without opening Java

Use Claude Code in Plan mode with the following task.

> Read specifications/HOLD-06.md and specifications/examples.md. Compare H02, H03 and H04. Tell me which example would distinguish a strict greater-than comparison from an inclusive one. Explain H05 without assuming that equal display times establish commit order. Identify one fact needed to prove a supervisor saw an alert. Do not edit files or run commands.

The answer should name H03. H05 includes a resolution in the supplied snapshot. A delivery observation or explicit acknowledgement belongs to another part of the system. If a response claims that REQUEST means somebody has seen the alert, ask it to identify the field containing that evidence.

### Step 2 · Read the approved examples

The runner anchors the following times to 15 April 2030 in UTC. The date is an arbitrary test fixture. A dash under Resolved means that no committed resolution is visible. For INVALID rows a dash under Due means there is no ordinary decision.

| ID | Opened | Observed | Resolved | Recorded | Due | Action |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| H01 | 17:50:00 | 17:50:00 | - | no | 18:00:00 | WAIT |
| H02 | 17:50:00 | 17:59:59.999 | - | no | 18:00:00 | WAIT |
| H03 | 17:50:00 | 18:00:00 | - | no | 18:00:00 | REQUEST |
| H04 | 17:50:00 | 18:00:00.001 | - | no | 18:00:00 | REQUEST |
| H05 | 17:50:00 | 18:00:00 | 18:00:00 | no | 18:00:00 | CLOSED |
| H06 | 17:50:00 | 18:00:00 | 17:59:59.999 | no | 18:00:00 | CLOSED |
| H07 | 17:50:00 | 18:00:01 | - | yes | 18:00:00 | RECORDED |
| H08 | 17:50:00 | 18:14:00 | - | no | 18:00:00 | REQUEST |
| H09 | 17:50:00 | 18:14:00 | 18:03:00 | no | 18:00:00 | CLOSED |
| H10 | 17:50:00 | 18:14:00 | 18:03:00 | yes | 18:00:00 | CLOSED |
| H11 | 17:50:00.500 | 18:00:00.499 | - | no | 18:00:00.500 | WAIT |
| H12 | 17:50:00.500 | 18:00:00.500 | - | no | 18:00:00.500 | REQUEST |
| H13 | 17:50:00 | 17:49:59 | - | no | - | INVALID |
| H14 | 17:50:00 | 17:59:00 | 17:49:59 | no | - | INVALID |
| H15 | 17:50:00 | 18:00:00 | 18:00:01 | no | - | INVALID |
| H16 | 17:50:00 | 17:50:00 | 17:50:00 | no | 18:00:00 | CLOSED |

H08 and H09 deserve a moment before you start the program. Both are observed fourteen minutes after opening. The first is still open. The second was resolved at 18:03. The right action now differs even though both cases were open when their deadlines passed.

### Step 3 · Reproduce the fault

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
.\scripts\boundaries.ps1 -Variant starter
$LASTEXITCODE
```

Confirm that both version commands report 21. Expect the scenario and boundary scripts to return exit code 1 on the starter. Compare your results with the [example output](../code/chapter-06/expected-output/verify-starter.txt) and [boundary output](../code/chapter-06/expected-output/boundaries-starter.txt).

H03 and H12 fail. These rows have different opening instants but the same relationship between observation and due time. The starter computes both deadlines correctly. It waits when it should request escalation.

The generated suite also fails at exactly three instants. One occurs at six o'clock, one crosses midnight and one crosses into a new year. In all three cases the observation equals the deadline.

### Step 4 · Work out what the generator actually checks

The [boundary runner](../code/chapter-06/tests/BoundaryChecks.java) uses three distinct starting instants. For each one, it examines every offset from minus 100 to plus 100 nanoseconds relative to the target. Including zero gives 201 offsets.

At each offset it evaluates four combinations. The episode can be open or resolved at the observation instant. The prior request flag can be true or false. Three starts multiplied by 201 offsets and four combinations give 2,412 checks.

The generator computes the expected action from the sign of the chosen offset and the two flags. Production code compares absolute instants. Using two expressions for the same decision helps reveal boundary errors. Both still depend on the agreed 600-second interval, so retain the business-readable examples with independently specified deadlines.

These are 2,412 small variations on one policy. The number says little about the number of business decisions covered. H09, for instance, says something important about a monitor returning after an outage that thousands of nanosecond variations do not express.

### Step 5 · Correct one comparison

Create a working copy once. Skip this command if you already have edits in `work`.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Ask Claude Code to propose a small edit in a mode that lets you review changes.

> Edit only work/HoldPolicy.java. Fix the deadline comparison identified by H03 and H12. Preserve the deadline calculation, input validation, decision precedence and method signature. Leave the examples, runners, scripts and reference solution unchanged. Show why the revised comparison treats equality correctly.

For a manual repair, inspect the WAIT branch. The starter asks whether the observation is *not after* the deadline. That includes equality. The requirement permits WAIT only if the observation is strictly before the deadline.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\boundaries.ps1 -Variant work
$LASTEXITCODE
```

The working copy should now produce sixteen passing examples and 2,412 passing boundary checks. Both exit codes should be zero. Compare against the supplied solution separately.

```powershell
.\scripts\verify.ps1 -Variant completed
.\scripts\boundaries.ps1 -Variant completed
```

### Step 6 · Find out which examples protect which decisions

Run the mutation exercise.

```powershell
.\scripts\mutations.ps1
```

The script creates temporary copies of the completed policy. Each copy introduces a single deliberate change. The script compiles each version, runs the Markdown examples and checks which IDs failed. Your working file stays untouched.

| Deliberate change | Expected failing examples | Why they notice |
| :--- | :--- | :--- |
| Wait through the exact deadline. | H03, H12 | Both observe equality on an open, unrecorded hold. |
| Truncate the deadline to whole seconds. | H11, H12 | The required deadline retains half a second. |
| Ignore an existing first request. | H07 | An overdue open case would request another escalation. |
| Let a prior request take precedence over closure. | H10 | The episode is closed and has a recorded request. |

H12 is particularly useful. Under the truncation fault, the action is still REQUEST. The deadline is wrong. If we had compared only the action, the suite would have missed half the evidence in those fractional-second examples.

### Step 7 · Extend the agreement without changing Java

Make a disposable copy of the examples and open it in VS Code.

```powershell
Copy-Item .\specifications\examples.md .\trial.md
```

Append only the following data row beneath the existing rows. Keep the original header. Save the file in UTF-8 without a byte order mark.

| ID | Opened | Observed | Resolved | Recorded | Due | Action |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| H17 | 17:50:00 | 17:59:59 | - | yes | 18:00:00 | RECORDED |

```powershell
.\scripts\verify.ps1 -Variant work -Examples .\trial.md
$LASTEXITCODE
```

The seventeenth row should pass. It captures the early-record anomaly from Section 6.6. The policy honors the existing record. The next question belongs to an investigator with access to the actual request time.

Try changing only H17's expected action to WAIT. You have expressed a different precedence rule. The runner should now report a disagreement on H17. Restore RECORDED. If the team actually wants a different outcome, take the example to the owner before editing the implementation.

## 6.9 Read the implementation against the decisions

Here is the complete [reference implementation](../code/chapter-06/completed/HoldPolicy.java). Before reading down the method, find the evidence that would let you rerun yesterday's decision tomorrow.

```java
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** Evaluate one authoritative snapshot. No clock reads, writes or notifications. */
public final class HoldPolicy {
    private HoldPolicy() {}
    public enum Action { WAIT, REQUEST, RECORDED, CLOSED }
    public record Decision(Instant due, Action action) {}

    public static Decision evaluate(Instant opened, Instant observed,
                                    Optional<Instant> resolved, boolean recorded) {
        Objects.requireNonNull(opened);
        Objects.requireNonNull(observed);
        Objects.requireNonNull(resolved);
        if (observed.isBefore(opened)) {
            throw new IllegalArgumentException("Observation precedes opening");
        }
        if (resolved.isPresent()) {
            Instant end = resolved.get();
            if (end.isBefore(opened) || end.isAfter(observed)) {
                throw new IllegalArgumentException("Resolution outside snapshot");
            }
        }

        Instant due = opened.plus(Duration.ofMinutes(10));
        if (resolved.isPresent()) return new Decision(due, Action.CLOSED);
        if (recorded) return new Decision(due, Action.RECORDED);
        if (observed.isBefore(due)) return new Decision(due, Action.WAIT);
        return new Decision(due, Action.REQUEST);
    }
}
```

### The caller supplies the observation instant

There is no call to the system clock. To reconstruct an earlier decision, supply the earlier observation instant and the facts that were visible at that instant, along with the applicable policy revision.

The second part is easy to forget. A support engineer might retrieve today's resolved record and pass yesterday's observation time to the evaluator. If the resolution happened later, the input violates the snapshot contract. That is precisely what H15 catches.

A Boolean can be more dangerous. If a request was recorded at 18:04 and the engineer recreates the 18:00 decision with today's `recorded = true`, the evaluator has no way to spot the error. It was never given the request time. A reliable replay needs the original input snapshot or enough ordered history to reconstruct it.

### Validation has a specific job

The method rejects an observation before opening. It rejects a resolution before opening or after observation. It permits the hold to open and close at the same instant. That last case may be unusual, but H16 records the team's decision about it.

The [example runner](../code/chapter-06/tests/ExampleChecks.java) parses the table before invoking the policy for each row. A malformed timestamp fails during parsing. An input such as H14 parses correctly but fails the chronology rule inside the policy. The runner maps the policy's `IllegalArgumentException` to the expected INVALID result.

The distinction matters in a real workflow. A malformed file may be a publishing problem. A coherent file containing impossible time order may reveal a genuine problem with how an application assembled the snapshot. Sending both incidents to the same queue under “bad input” can slow down diagnosis.

### The last line is a decision

The final return statement has no explicit comparison. It relies on the earlier branches excluding a resolved episode, an existing request and an observation before the deadline.

Read it aloud using the facts known at that point.

> We have a valid, open hold episode. No first request has been recorded. The observation is at or beyond the due instant. Request the first escalation.

This style is helpful while each earlier branch removes a clear category. If a later requirement introduces repeated reminders, holiday exceptions, several escalation levels and an on-call roster, a longer sequence of early returns may become hard to review. Consider separating the decisions before adding more branches. A first escalation, a reminder and a reassignment have different identities and effects.

## 6.10 A correct evaluator can still leave a warehouse waiting

At 18:14, the monitor restarts. H08 and H09 appear on the screen. The first hold remains open. The second was resolved at 18:03 without a recorded request.

A developer runs the evaluator and gets REQUEST for H08 and CLOSED for H09. The duty lead agrees with both actions. She also asks for an incident record about H09.

Why investigate a case that no longer needs attention?

The answer lies in the question the evaluator was asked. It determines what to do **now**. The duty lead is asking whether the warehouse fulfilled its obligation **then**.

| Question | H08 | H09 |
| :--- | :--- | :--- |
| Was the episode open at the ten-minute threshold? | Yes | Yes |
| Is it open at 18:14? | Yes | No |
| Should a first request be attempted now? | Yes | No |
| Was a first request recorded by 18:14? | No | No |
| Does the history deserve investigation? | Yes | Yes |

The examples assume continuous episodes and authoritative records. An order-level summary containing only its most recent hold would be insufficient to reconstruct either history.

### Write a companion audit requirement

A reviewer might propose the following separate requirement.

> For each episode that remained open through its deadline, the audit process shall report the deadline, the first recorded escalation time if present, the resolution time if present and the evidence used to establish their order. Include episodes that have since closed.

That is enough to prevent the audit from querying only the current work list. It still leaves an important policy choice. What if a hold closes two seconds after the deadline, before the first scheduled poll? North may choose to report that interval as an observed gap even if the service operated within an agreed processing allowance. Without an agreed allowance, we can report the facts and leave the compliance judgment open.

Try a slightly larger example. Twelve episodes opened during the review window. Two closed before their thresholds. Of the ten eligible episodes, eight have recorded first requests, one remains open without a request and one closed late without a request.

An audit that starts from the request log will find eight successes and no missing records. An audit that starts from the eligible episodes finds eight recorded requests out of ten. Neither count establishes timely delivery. For that, the team needs delivery observations and a delivery target.

The choice of starting population is part of the requirement. A dashboard can tell a reassuring story simply by beginning with the records that happened to exist.

### Give the integration team a failure schedule

One of the most useful handoffs from a specification author to an integration engineer is a set of deliberately ordered events. The following four schedules complement the pure policy.

| Experiment | Controlled sequence | Evidence required |
| :--- | :--- | :--- |
| Competing monitors | Pause two workers after both obtain REQUEST. Let both try to record it. | One durable first request for the episode and no duplicate outgoing instruction |
| Resolution wins | Pause the worker after evaluation. Commit resolution, then resume the worker. | No fresh first request for the resolved episode |
| Reply lost | Commit the request, interrupt the reply and repeat the operation. | The original request is recoverable and the retry creates no additional first request. |
| Restart and handover | Transfer the assignment at minute seven and restart at minute nine. | The episode identity and deadline survive. The routing decision follows the agreed roster rule. |

Where possible, use an explicit pause point in the integration harness. A test that sleeps for a few milliseconds and hopes the other worker wins can pass many times without exercising the intended history.

These are acceptance designs for future integration work. The lab has no database, scheduler, roster or transport. A passing run cannot supply the observations in the final column.

## 6.11 Return to the handover

We can now give the two supervisors a better answer to the first question. If the hold was committed at 17:50:00 and remains open and unrecorded, the evaluator must request escalation when observed at 18:00:00. The opening timestamp survives the shift change.

The second question is harder. Who should receive it?

Assume the outgoing lead is responsible until 18:00. The incoming lead takes over at 18:00. The first request is committed at 18:00:13. The transport attempts delivery at 18:00:21. In this history, the owner at the deadline, at the request and at delivery may all be the incoming lead. We cannot tell which rule the software uses from that single result.

Move the facts just enough to separate the alternatives.

| Event | Time |
| :--- | :--- |
| Escalation becomes due. | 17:59:55 |
| First request commits. | 17:59:58 |
| Shift changes. | 18:00:00 |
| First delivery attempt begins. | 18:00:03 |

An implementation that freezes the recipient at request time chooses the outgoing lead. A service that resolves the roster at delivery chooses the incoming lead. Both can be implemented correctly against different specifications.

Now move the request commit to 18:00:01. The duty lead at the deadline and the duty lead at commit are different people. We need this second example to distinguish a deadline-based policy from a commit-based policy.

Ask the warehouse to choose using both histories. Also ask who owns an escalation delivered at 17:59:58 but still unacknowledged at the shift change. Routing a message and transferring an outstanding obligation are separate decisions.

### Record the choice the team has yet to make

For this chapter, the correct disposition of the recipient rule is **open**. The evaluator does not receive an assignee or a roster. It would be misleading to claim that it fixes the message sent to the outgoing supervisor.

A practical open-question entry contains enough detail to prevent accidental closure.

| Field | Example |
| :--- | :--- |
| Decision ID | ROUTE-01 |
| Owner | North Warehouse Operations |
| Disputed fact | Which roster instant determines the first recipient? |
| Alternatives | Deadline, request commit or delivery attempt |
| Evidence for the meeting | The two shift-change histories above |
| Blocked decision | Approval of live recipient selection and handover behavior |
| Work that can continue | Verification of the first-escalation eligibility policy |

This is a useful discipline when working with AI coding agents. If the task contains a gap, an assistant may choose the nearest available field. A field called `createdBy` looks like a reasonable recipient until the first shift change. Recording the unresolved decision gives the reviewer grounds to reject that assumption without blocking unrelated engineering work.

## 6.12 Make requirement review a repeatable engineering practice

The [review worksheet](../code/chapter-06/specifications/requirement-review.md) contains three small sections. The first exposes competing interpretations. The second records the selected behavior. The third identifies evidence and unresolved obligations.

For a change like HOLD-06, complete one row of each section before asking an agent to draft an implementation plan.

| Review question | Answer for the first escalation |
| :--- | :--- |
| Which two implementations might competent engineers produce? | One waits through the deadline. The other requests at equality. |
| Which example separates them? | H03, supported by the fractional start in H12 |
| Who selected the outcome? | The warehouse duty lead in the pilot |
| Where is the behavior enforced? | The WAIT comparison in HoldPolicy |
| What evidence would catch a reversal? | The strict-boundary mutation fails H03 and H12. |
| What claim remains outside the evidence? | Whether a real supervisor received the alert on time |

That last row protects against an easy mistake in project reporting. If a change request contains three promises and the team implements one, the handover should name the promise that has been demonstrated.

### A prompt for reviewing a specification before coding

Open the chapter directory in Claude Code. Use Plan mode for this review.

> Read specifications/HOLD-06.md as if you were taking ownership of the service next month. Identify every time-dependent phrase and name its start event, endpoint, comparison, owner and evidence. Give two histories that produce different routing outcomes while leaving the evaluator result unchanged. Mark decisions as agreed, assumed or open. Cite the relevant rule IDs. Do not fill in missing timing targets.

Then ask a second question.

> Compare the rules against specifications/examples.md and tests/BoundaryChecks.java. Identify a realistic implementation error the approved examples would miss. Explain which additional observation would expose it. Separate missing input facts from missing examples. Leave the files unchanged.

A thoughtful answer might distinguish the missing timestamp behind `recorded` from the missing example of an early record. H17 adds the example. It cannot supply the timestamp. Expanding the examples and expanding the model are different investments.

### What to customize in an SDD framework

Suppose address holds, payment retries and inventory reservations all use time-based rules. A framework template could ask for the start event, deadline convention, clock authority, pause and reset behavior, and a concrete equality example.

A later extension could validate that every declared threshold has linked examples immediately before, at and after the boundary. The validator would need to understand the precision the specification supports. A one-nanosecond example adds no practical information to a system whose interface accepts whole minutes.

Before adding another mandatory field, try the proposed check on a different feature. Consider a reservation that expires at noon. At precisely noon, can the purchaser still check out? A reminder threshold might include equality while a purchase window excludes it. The reusable part is the question. Each feature needs its own answer.

## 6.13 Exercises and review notes

### Exercise 1 · The case that lasts zero seconds

A reviewer wants to reject H16 because no real investigation can finish in zero seconds. How would you decide whether to change the rule?

**Review note.** Establish the precision of the stored observations and the operating sequence. Two commits can share a displayed or stored timestamp even if they are ordered. Determine whether a hold can be opened and immediately withdrawn. If order matters, identify the evidence that establishes it. An intuition about how long work normally takes is a weak reason to reject a well-ordered record.

### Exercise 2 · The 600-second timer

A developer schedules a timer for 600 seconds each time the monitor starts and reports that the requirement has been implemented. Construct a counterexample.

**Review note.** Open a hold at 17:50 and restart the monitor at 17:59. A newly started 600-second timer will run at 18:09. The agreed due instant remains 18:00. Add a recovery experiment that reads the original commit instant and calculates the time remaining.

### Exercise 3 · The misleading percentage

Of 100 eligible holds, 96 have a recorded request. Of those, 90 have a delivery observation. A dashboard reports 93.75 percent delivery. What does the number mean?

**Review note.** Ninety divided by 96 gives 93.75 percent of recorded requests with observed delivery. Ninety divided by 100 gives 90 percent of eligible holds with observed delivery, assuming one first request per episode. Neither number establishes that any particular delivery target was met. Investigate the four missing requests separately from the six missing delivery observations.

### Exercise 4 · The midnight shift

A hold opens at 23:55:00.500 UTC on the last day of the year. Someone proposes comparing only the hour and minute fields. Which evidence would you bring to the review?

**Review note.** The deadline is 00:05:00.500 UTC on the first day of the next year. An observation at 00:05:00.499 is early. A time-of-day comparison discards both the date and the fraction. The generator includes a midnight case and a year-end case. Add this combined history to a separate test if the implementation converts instants into calendar fields.

### Exercise 5 · An alert that keeps returning

Two workers both see the same open episode with no recorded request. Both correctly return REQUEST. A colleague proposes changing the Java policy to remember the last order number it processed. What goes wrong?

**Review note.** Workers do not share process memory, and a restart loses the value. An order can also have several hold episodes. Define the durable identity of a first escalation and coordinate recording against the current episode. Keep delivery retries distinct from creating another logical first request.

### Exercise 6 · A requirement you can take to the next meeting

Rewrite “Notify the right person promptly” for the handover example. Identify which parts require a stakeholder decision.

**Review note.** One candidate for review is “At the first delivery attempt, the routing service shall select the duty lead whose roster interval contains the attempt instant. If no interval matches, it shall create an unresolved routing case and preserve the hold.” The team still needs to decide how to treat overlapping intervals, what counts as delivery, who handles the routing case, how quickly to act and what happens to unacknowledged work. This proposed wording does not establish North's policy.

## 6.14 Back at six o'clock

On the next review call, the outgoing supervisor asks her question again.

“Will it come up on my list at six?”

The engineer can now answer without hiding behind a test count.

> At six the hold becomes due. We verified that the evaluator requests escalation at that instant if the hold is still open and no request has been recorded. We still need the roster decision to say whose list it appears on, and a delivery observation to tell you when it arrived.

That answer is longer than “yes.” It also tells the team exactly what to work on next.

The practical test of a precise requirement is whether another team can predict the outcome of an awkward case, identify the observation that would prove them wrong and recognize which decisions still belong to someone else.

Chapter 7 will take the next step. We will use the shift handover to design scenarios and acceptance criteria that span more than one component, including a case where each component passes its own tests while a supervisor still misses the alert.

[← Chapter 5](chapter-05.md) · [Contents](contents.md) · [Chapter 7 →](chapter-07.md)
