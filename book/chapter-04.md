# Chapter 4 · Anatomy of a Production-Grade Specification

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part I · Foundations of Specification-Driven Development

[← Chapter 3](chapter-03.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-04/README.md) · [Chapter 5 →](chapter-05.md)

## 4.1 The second label

A warehouse supervisor walks into the morning review carrying two adhesive labels. Both belong to North order 407. One bears the customer's old address. The other bears her new one.

She puts them on the table, face down.

“Which one can my team use?”

The application engineer offers to pull up the latest order. The supervisor has already done that. She turns over the labels. The new one is still on its backing sheet. The old one has been peeled off a box.

“Now tell me how many more of these are out there.”

In Chapter 3 we allowed a customer to change the destination while the order was still placed. Our example had an important qualification. Nobody had claimed the label request. Under that condition, replacing the request was enough.

The supervisor has just handed us evidence that the qualification matters.

Imagine that the printer received a job, printed the label and lost its connection before returning a response. The worker waited five seconds, recorded a timeout and put the job back in the queue. A customer then changed the address. The order service saw an unclaimed job and replaced it. Every component could produce a plausible log explaining what it did.

The warehouse still has two labels.

Here is the question we'll use to examine a production specification throughout this chapter.

**What would have to be true before someone could safely act on the answer our software gives them?**

We'll develop a specification for the label correction, execute its state transitions and identify what remains to be established at the packing bench. By the end, you should be able to review a proposed change for missing assumptions, distinguish a business decision from a technical acknowledgement, and write acceptance criteria for a failure that crosses organizational boundaries.

## 4.2 Start with the promise someone will rely on

The first draft of the requirement looks familiar.

> Customers can update their delivery address until packing begins. The system must handle printer failures gracefully.

Read the second sentence from three seats in the room.

The customer service representative wants to know whether she can tell the caller that the parcel will go to the new address. The engineer wants to know whether to retry the print command. The warehouse supervisor needs to know whether the parcel may leave the building.

“Gracefully” answers none of those questions. The team replaces it with a promise that the supervisor can challenge.

> Once North confirms an address correction, a label for the previous destination must no longer authorize dispatch. When staff cannot establish whether an earlier label is still usable, keep the parcel on hold and tell the customer that the correction is under review.

There is a cost hidden in that second sentence. A parcel on hold can miss a collection. North's Order Operations lead accepts that trade-off for the proposed pilot. If the parcel contains something time-sensitive, the decision may need a different owner and an expedited intervention process.

A production-grade specification makes the cost of its preferred failure behavior visible. Otherwise the engineer who selects a retry policy may end up deciding which promise the company breaks.

### A quick review technique

Take a sentence containing *successful*, *complete*, *valid* or *available*. Ask who can act on it and what they can now do that they could not do a moment earlier.

For order 407, “print successful” could mean the worker accepted the job, the device reported completion, a label appeared on the tray, or a worker attached the correct label to the intended parcel. Those observations have different consequences.

| Observation | What it establishes in this case | What remains unknown |
| :--- | :--- | :--- |
| A worker claimed revision 8 | One worker obtained permission to attempt the job. | Whether the printer received it |
| A timeout expired | The worker did not receive the expected response in time. | Whether paper left the printer |
| A matching print confirmation arrived | The configured confirmation condition was met for that job. | Whether the right parcel carries the label |
| An exit scan matched current authority | The scanned label was eligible at that decision point. | Whether a different exit can bypass the check |

The final row is the one that usually changes the meeting. A team can spend an hour on the printer API before discovering that the night shift uses a side entrance with a handwritten manifest.

## 4.3 The anatomy of the agreement

Open the [worked specification for LBL-04](../code/chapter-04/specifications/LBL-04.md). It is deliberately shorter than this chapter. Someone on a shift should be able to find the decision without rereading the discussion that led to it.

The companion [specification template](../code/chapter-04/specifications/specification-template.md) is designed for reuse. Start with whichever question is hardest to answer. For this change, start at the exit scanner.

| Element | Question a reviewer should ask | Evidence in the label case |
| :--- | :--- | :--- |
| Identity and status | Which decision are we reviewing, and how far has it been approved? | LBL-04 revision 1.0 is accepted for the teaching model. Field evidence remains open. |
| Outcome | What promise can the customer rely on? | An accepted change withdraws the old destination's authority. |
| Scope | Which facts must hold before the rule applies? | One parcel, one correction, two validated destinations and an authorized caller |
| Vocabulary | Which observations establish each state? | A claim, timeout, print confirmation, hold and release have separate meanings. |
| Authority | Who may make an irreversible decision? | A warehouse supervisor verifies retirement. Dispatch enforces release. |
| Behavior | What is allowed, required or forbidden for each event? | A transition table covers legal changes and rejected attempts. |
| Failure and recovery | What if an acknowledgement disappears? | Keep uncertainty visible and reconcile before repeating physical work. |
| Operating expectations | How long can a case wait, and who intervenes? | Timed review, escalation and handover rules |
| Verification | What observation would disprove the promise? | A stale label passes an exit scan after the correction. |
| Release and reversal | What survives a rollback? | Existing holds and old-label restrictions stay in force. |

A typo in a help message rarely warrants ten sections. A change that can send a parcel to the wrong house deserves careful treatment of the facts that matter. A useful editing test is to remove a paragraph and ask which decision has become harder to make. If the answer is “none,” the paragraph may belong in background material.

### Separate the lifetime of the rule from the lifetime of the design

North's rule about superseded labels should survive a change of printer vendor. The timeout value, callback format and mechanism for cancelling a queued job may all change during that migration.

Keep the business obligation stable and give the technical evidence a revision of its own. For example, the statement “the worker can establish that a print job can no longer run” should point to a tested procedure for the installed device and queue software. A vendor migration reopens that evidence even if the wording of the customer promise stays the same.

## 4.4 Find the first moment control can be lost

We need to know when replacing a queued request stops being safe.

One engineer suggests using the moment the label is printed. That sounds natural. It also requires a fact the application may never receive. A second engineer proposes the moment the job leaves the queue. That is closer, but a worker might copy the job before acknowledging it.

North chooses an explicit **claim**. A worker must obtain authority for the current revision before sending the job to the printer. An address correction and a claim must compete for the same authoritative record.

Consider both outcomes while the original destination is B.

| First committed decision | What the competing operation must observe | Customer consequence |
| :--- | :--- | :--- |
| The address correction installs C. | A worker presenting the old revision cannot claim B. | North can confirm the correction within the model's assumptions. |
| A worker claims B. | The correction discovers that B may already be outside the queue. | North records a review request and blocks release. |

The second outcome is conservative. The worker might still be waiting for a connection and may never have sent anything. The cost is a review that sometimes proves unnecessary. The benefit is that a missing response cannot silently become permission to issue another label.

### Which version are we talking about?

We keep the numbers 8 and 9 to make the example easy to follow. They now identify **label revisions**. Revision 8 identifies destination B. Revision 9 identifies destination C. The order version from Chapter 3 remains a separate concept.

| Identifier | What it distinguishes | Why it matters |
| :--- | :--- | :--- |
| Tenant and order key | North's order 407 from another retailer's order 407 | Selects the authorized resource |
| Order version | Different business snapshots of the order | Detects an edit based on old order details |
| Label revision | The destination authority printed on a particular label | Lets a scanner reject a superseded label |
| Print job ID | The device work associated with the revision | Helps match late reports to the correct job |
| Operation ID | A retry of the same request from a new request | Lets a caller recover a lost response |
| Storage concurrency token | Two writes against the same stored state | Prevents one update from silently overwriting another |

Why can't the label revision also serve as the storage concurrency token? Walk from `CLAIMED` to `HELD`. Both states still refer to revision 8. A writer checking only the revision could read `CLAIMED`, miss the intervening hold and overwrite it with `PRINTED`.

A production write must also protect the state it relied on. That could mean a conditional update against an expected phase and a separate row version, or a transaction that serializes access. The specification asks for the observable result in both orderings. The design must explain how the chosen storage system provides it.

## 4.5 Write the rules for the awkward middle

The queue worker sends the print request. Five seconds pass. No acknowledgement arrives.

Ask two people to tell you what happened. One says the printer was offline. The other says the printer was online, printed the job and lost the reply. At this point both accounts fit the evidence.

![The worker times out after the printer produces a label. A later correction places the job on hold and a delayed acknowledgement cannot authorize release.](images/chapter-04/timeout.png)

*Figure 4.1 · The reader can see that paper left the printer. The worker cannot.* [Mermaid source](images/chapter-04/timeout.mmd)

A state called `FAILED` would tempt a future maintainer to retry the job. North records `UNCERTAIN`. This is a statement about what the system knows. It leaves room for a later observation to settle the question.

### Two conditions that deserve different names

**Uncertain** means we lack dependable evidence of the print outcome. If a matching confirmation arrives while the destination is unchanged and no hold exists, the job may advance to `PRINTED`.

**Held** means a correction conflicts with possible work for the old destination. Even a perfectly authentic print confirmation cannot settle that conflict. It tells us a label for B may exist while the customer wants C. A supervisor now needs to resolve it.

This distinction changes how we treat exactly the same incoming event.

| History before the confirmation | Result of PRINT_OK for revision 8 | Reason |
| :--- | :--- | :--- |
| Claim, timeout | Move to PRINTED. | The report supplies missing evidence for the current destination. |
| Claim, timeout, correction | Remain HELD. | The report cannot resolve the conflicting destination. |
| Claim, correction, verified retirement | Remain QUEUED at revision 9. | The report belongs to superseded work. |

A rejected transition may still carry useful information. Preserve a late report for the reviewer even when it has no authority to change the label state. If a report contradicts earlier retirement evidence, investigate it as an operational incident. The teaching model only decides whether the event can change state.

### A map for the meeting, a table for the implementation

![An edit before claim installs C. An edit after claim, timeout or print confirmation requires verified retirement of B.](images/chapter-04/paths.png)

*Figure 4.2 · The revision 8 paths. Edit denotes the correction from B to C. Rejected events are omitted.* [Mermaid source](images/chapter-04/paths.mmd)

The drawing makes the point of disagreement easy to spot. A table answers the questions people ask afterwards. What about a second claim? What about a timeout after a print confirmation? Can the supervisor retire a job that nobody placed on hold?

Here is the full [executable transition table](../code/chapter-04/specifications/transitions.md).

| Revision | Phase | CLAIM | TIMEOUT | PRINT_OK | CORRECT | RETIRE | RELEASE |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 8 | QUEUED | CLAIMED | - | - | 9/QUEUED | - | - |
| 8 | CLAIMED | - | UNCERTAIN | PRINTED | HELD | - | - |
| 8 | UNCERTAIN | - | - | PRINTED | HELD | - | - |
| 8 | PRINTED | - | - | - | HELD | - | RELEASED |
| 8 | HELD | - | - | - | - | 9/QUEUED | - |
| 8 | RELEASED | - | - | - | - | - | - |
| 9 | QUEUED | CLAIMED | - | - | - | - | - |
| 9 | CLAIMED | - | UNCERTAIN | PRINTED | - | - | - |
| 9 | UNCERTAIN | - | - | PRINTED | - | - | - |
| 9 | PRINTED | - | - | - | - | - | RELEASED |
| 9 | RELEASED | - | - | - | - | - | - |

Read across a row for an event carrying the current revision. A phase name keeps that revision. `9/QUEUED` installs C. A dash rejects the event and leaves the state untouched. An event carrying a different revision is always rejected. Entering `HELD` returns `REVIEW`. Other legal transitions return `ACCEPTED` for the event just processed.

The table has eleven rows because this exercise permits a single correction from B to C. No further change is allowed at revision 9, so revision 9 cannot enter a correction hold. Real warehouses may hold a parcel for many other reasons. Do not infer that a parcel with a corrected address is exempt from those controls.

### Specify how waiting ends

There is a serious limitation in the table. A job can stay uncertain forever if the confirmation never arrives and nobody requests a correction. The matrix can pass every check while that parcel sits on a shelf for a week.

This is the difference between a **safety property** and a **liveness concern**. Preventing release under uncertainty protects against a bad outcome. Making sure somebody eventually resolves the uncertainty addresses progress.

North adds a timed review to the pilot. A worker can investigate a missing confirmation and supply verified evidence if it exists. If no evidence exists and the job truly failed, the model offers no automatic retry or administrative reset. The parcel remains blocked. A separate recovery procedure for that case must be agreed and exercised before unattended operation. Giving the state a name is only the beginning of that work.

## 4.6 Design the handoff to a person

It is 5:55 p.m. The warehouse duty lead is five minutes from handing over. A new review appears.

> Order 407. Address conflict. Approve?

What would a careful supervisor do with that?

She needs to know which job might still print, where the parcel was last scanned, which destination is currently authoritative, what the customer requested, and what an approval would permit. She also needs a way to leave the case unresolved without losing ownership.

A useful review record for our fictional order would look like this.

| Field | Example value |
| :--- | :--- |
| Case | North 407, correction request CR-92 |
| Current authority | B, label revision 8, release blocked |
| Proposed destination | Validated destination C, awaiting decision |
| Last observations | Worker claimed job J-81. Confirmation timed out. A late device report arrived. |
| Physical evidence required | Account for printed copies and establish that J-81 cannot resume. |
| Decision available | Retire revision 8 and authorize a new job for C once evidence is verified. |
| If evidence is missing | Keep the hold. Assign the incoming lead and record transfer of responsibility. |
| Customer communication | Correction under review. Updated delivery destination has not been confirmed. |

In a real interface, the reviewer would follow access-controlled references to the necessary details. Routine logs do not need the customer's full street address.

### What RETIRE means

`RETIRE` is shorthand for a verified decision. It does not mean “delete the old row.” Someone with the right authority has established that the job cannot resume, accounted for any physical copies, and recorded the evidence against the correct order and revision. Until those conditions hold, the application must refuse the action.

The Java model starts after that verification. It deliberately has no method that decides whether a supervisor's evidence is credible. The adapter presenting the event to the model carries that obligation. A test that directly calls `RETIRE` can establish the state transition. It cannot establish that an unauthorized person would be turned away.

One more practical question belongs on the review form. Can the customer still change the proposed address while the case is open? North excludes that operation from this pilot. Otherwise an incoming lead could approve C using evidence collected for a proposal that has since changed to D. A future design allowing that edit would need to bind the decision to the proposal version as well.

## 4.7 Lab · Make the missing acknowledgement visible

Allow about 45 minutes. Open `code/chapter-04` in VS Code. Use PowerShell and JDK 21. The project is self-contained. You can follow the Claude Code review prompts or conduct the inspection manually.

The lab has two kinds of checks. A scenario tells a story across several operations. A matrix check isolates one decision from a known starting point. Keep both results visible during the exercise.

### Step 1 · Predict the defect before looking at Java

In Claude Code, select Plan mode and give it this reading task.

> Read specifications/LBL-04.md and specifications/transitions.md only. Describe two physical outcomes consistent with a worker timeout. For each, explain what could go wrong if another worker claims the same job. Compare the effect of PRINT_OK in UNCERTAIN and HELD. List the assumptions Java cannot verify. Do not edit files.

A good review identifies both a missing print and a lost response after printing. If the assistant recommends retrying after a longer delay, ask which new observation becomes available merely because more time has passed.

### Step 2 · Reproduce the starter failure

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
.\scripts\matrix.ps1 -Variant starter
$LASTEXITCODE
```

The [scenario run](../code/chapter-04/expected-output/starter.txt) reports four failures. L03, L04, L07 and L11 all stop at the same event. The first failing line reads as follows.

```text
FAIL L03 at TIMEOUT expected ACCEPTED 8 UNCERTAIN B, saw ACCEPTED 8 QUEUED B
```

The revision is correct. The destination is correct. The reply says the timeout report was accepted. Only the phase is wrong. Compare the CLAIM column for those two phases. Moving to `QUEUED` quietly grants a second worker permission to attempt another print.

The [matrix run](../code/chapter-04/expected-output/matrix-starter.txt) reports 26 failures. Before concluding that 26 rules are broken, read the first word on each diagnostic.

| Diagnostic | Count | Meaning |
| :--- | :--- | :--- |
| FAIL | 2 | The timeout transition itself is wrong at revisions 8 and 9. |
| SETUP | 24 | The runner cannot reach UNCERTAIN to test six events at two supplied revisions for each of the two starting revisions. |

The runner reaches a state by applying ordinary events. It has no privileged setter that can put an impossible state into the object. That choice makes setup failures informative. Fix the earliest broken transition before investigating downstream cases.

### Step 3 · Repair a working copy

Run the copy command once in a fresh lab folder. If you already have a working copy, keep it.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Ask Claude Code for a narrowly scoped change in an editing mode that lets you review the diff.

> Edit only work/LabelGate.java. Correct the timeout transition using the accepted matrix. Preserve the existing public methods, revision guards and synchronization. Explain the difference between accepting a timeout report and confirming a print. Leave both runners, the table and the other variants untouched.

When editing by hand, find the `TIMEOUT` branch. A timeout for a claimed job should lead to `UNCERTAIN`. All other starting phases reject that event. The change requires one phase name.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\matrix.ps1 -Variant work
$LASTEXITCODE
```

The corrected copy should report thirteen passing scenarios and 132 passing matrix checks. Each script should return zero. Run the same commands with `-Variant completed` to compare against the reference solution.

### Step 4 · Understand the number 132

Eleven reachable revision-and-phase pairs each have six incoming event types. The runner tries each event with the current revision and again with the immediately preceding revision. That gives 11 × 6 × 2 = 132 checks.

Take the `8/HELD` row. The runner creates a fresh object, claims revision 8 and asks for a correction. It verifies that this preparation actually produced the hold. Then it presents one event and compares both the reply and the resulting snapshot. The next check starts afresh.

This covers every cell in the agreed table and one stale counterpart per cell. It does not enumerate arbitrary input integers, future revisions, every possible sequence or every thread schedule. The six columns also say nothing about who is allowed to call the method.

### Step 5 · Introduce a fault the happy path will miss

In your working copy, find the condition for `PRINT_OK`. Temporarily allow `Phase.HELD` alongside `Phase.CLAIMED` and `Phase.UNCERTAIN`. Leave the table alone.

Predict which row will object. Run both scripts for `work`. L04 should fail. The matrix should report exactly one failed check, `8/HELD PRINT_OK@8`. The faulty implementation has turned a late acknowledgement into authority to lift a hold. Once the phase becomes `PRINTED`, a release can succeed.

Restore the condition and run both scripts again. This experiment is a useful review habit. When someone says a critical rule is covered, introduce the smallest plausible violation of the rule and watch which check detects it.

## 4.8 Read the implementation against the promise

Here is the complete [reference model](../code/chapter-04/completed/LabelGate.java). Read the two branches that can install revision 9 before looking at the rest of the method. What evidence does each branch rely on?

```java
import java.util.Objects;

/** One authorized correction from B to C. Model ends at label release. */
public final class LabelGate {
    public enum Phase { QUEUED, CLAIMED, UNCERTAIN, PRINTED, HELD, RELEASED }
    public enum Event { CLAIM, TIMEOUT, PRINT_OK, CORRECT, RETIRE, RELEASE }
    public enum Reply { ACCEPTED, REVIEW, REJECTED }

    public record Snapshot(int revision, Phase phase) {
        public String destination() { return revision == 8 ? "B" : "C"; }
    }

    private Snapshot state = new Snapshot(8, Phase.QUEUED);

    public synchronized Snapshot inspect() {
        return state;
    }

    // The caller has already validated tenant, order, role and evidence.
    public synchronized Reply apply(Event event, int revision) {
        Objects.requireNonNull(event);
        if (revision != state.revision()) return Reply.REJECTED;
        Phase current = state.phase();
        Phase next = switch (event) {
            case CLAIM -> current == Phase.QUEUED ? Phase.CLAIMED : null;
            case TIMEOUT -> current == Phase.CLAIMED ? Phase.UNCERTAIN : null;
            case PRINT_OK -> current == Phase.CLAIMED || current == Phase.UNCERTAIN
                    ? Phase.PRINTED : null;
            case RELEASE -> current == Phase.PRINTED ? Phase.RELEASED : null;
            case CORRECT -> {
                if (revision != 8) yield null;
                yield switch (current) {
                    case QUEUED -> Phase.QUEUED;
                    case CLAIMED, UNCERTAIN, PRINTED -> Phase.HELD;
                    case HELD, RELEASED -> null;
                };
            }
            case RETIRE -> current == Phase.HELD ? Phase.QUEUED : null;
        };
        if (next == null) return Reply.REJECTED;

        boolean replace = event == Event.RETIRE
                || (event == Event.CORRECT && current == Phase.QUEUED);
        state = new Snapshot(replace ? 9 : revision, next);
        return next == Phase.HELD ? Reply.REVIEW : Reply.ACCEPTED;
    }
}
```

An immediate correction relies on the job still being queued. A deferred correction relies on verified retirement while held. Both produce the same result for the customer. The evidence that permits each result is different.

The code represents a rejected transition with a local `null` value and converts it to an explicit reply before returning. A rejection makes no assignment to the snapshot. An accepted event publishes one new immutable snapshot. The two synchronized methods protect one instance inside this Java process.

Notice what the object has no way to remember. There is no stored operation ID, case owner, printer identity or evidence attachment. C is the only possible proposal, so the model can infer it from the hold. A production service handling arbitrary destinations must store the exact proposed change and its version.

### What the competing tasks establish

The [scenario runner](../code/chapter-04/tests/GateChecks.java) ends with L13. It submits a claim and an edit to two executor threads against a fresh gate, repeating the exercise 100 times. Each trial permits two outcomes.

| Claim reply | Edit reply | Final snapshot |
| :--- | :--- | :--- |
| ACCEPTED | REVIEW | Revision 8, HELD |
| REJECTED | ACCEPTED | Revision 9, QUEUED |

The test makes no claim about which thread will arrive first. One scheduler may choose the same ordering in all hundred trials. L01 and L02 also exercise the two orders explicitly. The evidence concerns callers sharing a Java object. Two application instances with separate objects would have separate locks.

The [matrix runner](../code/chapter-04/tests/MatrixChecks.java) supplies a different kind of evidence. It reads the permitted destinations from Markdown and prepares its starting states through the public methods. The implementation never reads the table. This separation allows a reviewer to challenge a rule and see where the running program disagrees.

One limitation remains worth recording. The runner and implementation share the same snapshot type. If the mapping from revision to address were wrong, comparing two snapshots containing only phase and revision could miss the error. The scenario runner checks the destination string explicitly. Neither runner can inspect the destination actually printed on paper.

## 4.9 Specify what happens after a successful commit

Suppose the correction succeeds, revision 9 is installed and the application crashes before the customer receives a response. The browser resubmits the original request carrying revision 8.

The model rejects that input. It has no memory of the operation that installed revision 9. If we translate that rejection directly into “Your change failed,” we have misled the customer.

Two distinct questions have become entangled.

1. What happened to the operation the customer already submitted?
2. Would a new operation against revision 8 be permitted now?

The first requires a record of the previous decision. The second requires current state. A production contract must say how clients distinguish the two.

For the pilot, North binds an operation ID to an authorized tenant, order and request content. A repeated request with the same identity and content retrieves its recorded outcome. Reusing the identity for different content is rejected. A client must still be authorized to read the result. A replay of a successful claim must never be interpreted as permission to print a second time.

Consider the customer who initially received `REVIEW` and returns after a supervisor has resolved the hold. The original request really did enter review. The order may now be corrected. A useful response presents both facts.

| Question | Answer for CR-92 |
| :--- | :--- |
| What happened when I submitted it? | The request entered warehouse review. |
| What is its current status? | The review was resolved and destination C is current. |
| Is further action required? | No further address confirmation is needed. |

Record the decision together with the state change, the review assignment when required, and any pending outgoing work. Then exercise the failure window between commit and response. Crash the service there, restart it and present the same operation. Inspect the number of review cases and physical commands as well as the response.

Before release the team must also agree how long those records are available, how late a client may retry and what happens after expiry. Those figures depend on North's actual client and recovery behavior. They remain open in this teaching case. An expired record cannot safely be treated as proof that the original operation never happened.

## 4.10 Give each operating requirement a clock and an owner

“Alert on long-running requests” sounds reasonable until the first incident. When does the clock start? Does a restart reset it? If a case is transferred to the night shift, does it get ten more minutes?

North proposes two clocks for a staffed pilot. The values below are illustrative choices for this case study.

| Clock | Starts when | Action when due | Owner |
| :--- | :--- | :--- | :--- |
| Unresolved print | The claim commits | At two minutes, open an investigation if the outcome is still unresolved. | Print operations |
| Address hold | The hold commits | At ten minutes, alert the shift lead if the case remains open. | Warehouse duty lead |

Neither clock resets on restart, a duplicate report or reassignment. A hold that is also missing print evidence can require both teams. Use the job and case references to link their work. Neither deadline grants permission to release the parcel.

A test can advance a controlled clock to just before the deadline and then to the deadline. Verify who receives the alert. Advance again to check whether the escalation process creates duplicate cases. Restart the monitoring component with an overdue case and verify that the case is still found.

### The denominator can hide the very failure you care about

Suppose the review dashboard reports that 100 percent of cases resolved this morning were handled within ten minutes. There could still be twelve unresolved cases from yesterday. The report excluded them by construction.

For an illustrative ten-minute review measure at noon, select all holds created during the chosen reporting window whose ten-minute deadline has passed by noon. Count those resolved by their own deadlines. Include still-open cases in the denominator. If 20 holds were due, 18 closed on time, one closed late and one remains open, the result is 18 divided by 20, or 90 percent. If none were due, report “no eligible cases.”

Pair that measure with the oldest open hold across all reporting windows. A lead looking for the parcel most in need of intervention should not have to reconstruct it from a percentage.

### Record enough to reconstruct the decision

For a disputed release, a reviewer needs to connect the tenant-scoped order reference, job, revision, operation ID, actor, event, prior phase, resulting phase, timestamps and evidence reference. The reviewer also needs to know which version of the rule authorized the transition.

A missing scanner feed deserves its own signal. A chart showing zero unauthorized releases is comforting only if the exits are reporting. Compare expected reporting devices with the devices that actually supplied observations during the interval. Treat an unexplained gap as missing evidence.

## 4.11 Review the release from the loading bay backwards

Before the pilot, ask a warehouse colleague to walk you through every route a parcel can take out of the building. Include the manual process used during an outage. For each path, identify where the current label is checked, who can override a decision and what record remains afterwards.

A service can reject an obsolete revision perfectly while a disconnected handheld scanner continues accepting yesterday's list. North therefore requires a disconnected exit to block dispatch for the pilot. That choice has a staffing and throughput cost. The warehouse lead needs to accept it before the trial begins.

The [worked specification](../code/chapter-04/specifications/LBL-04.md) identifies six release experiments. Three are particularly useful in a design review.

### Experiment E1 · Race an edit against release

Start with revision 8 printed. Give two independent service instances the same starting snapshot. Pause both after their reads. Allow the edit to commit first and resume release. The parcel must remain held. Reverse the ordering. The successful release must close this edit path.

Inspect the stored decision and the actual release authorization. A coherent final database row is insufficient if a losing writer already sent permission to a scanner.

### Experiment E3 · Bring back the old label

Arrange for a test print command to be delayed. Exercise the approved retirement procedure and attempt to resume the old work. Check that the retired job cannot run. Separately, present a controlled test copy of the obsolete label at every exit. Every exit must refuse it. A stale print that succeeds after retirement invalidates the retirement procedure, even if the scanner subsequently catches the label.

### Experiment E6 · Roll back with a case still open

Place a parcel on hold, disable new edits and switch to the proposed fallback version. Can that version recognize the hold? Does it consult the current label authority? Can the incoming duty lead find the case?

If the old version treats an unfamiliar phase as ordinary queued work, deploying it would reopen the original defect. A safer recovery may require disabling the new entry point while retaining the newer enforcement component. Record that dependency in the release plan before an incident forces the decision.

### What we can sign off today

| Evidence | Present in the companion project? |
| :--- | :--- |
| Decisions for all eleven modeled starting states | Yes, in the executable matrix |
| Selected multi-step histories and competing calls inside one process | Yes, in the scenario suite |
| Persistence, operation replay and two-instance concurrency | No. These require the selected service and storage design. |
| Supervisor authority, device behavior and exit enforcement | No. These require the actual workflow and equipment. |
| Timed escalation, handover and safe rollback | No. These require operational exercises. |

The first two rows support acceptance of the decision model. The remaining rows belong on a release review with owners and evidence. A well-written specification makes that distinction obvious to someone who joins the project six months later.

## 4.12 Turn one review question into a reusable framework customization

Look back over the past three chapters. In Chapter 2 the hidden consequence was a refund request. In Chapter 3 it was an obsolete label instruction. In this chapter it is a physical label that may already exist.

Try adding one question to a change proposal template.

> What work can continue outside our control after this request times out, and what evidence makes it safe to act again?

For changes that touch external systems, ask the author to supply a concrete answer.

| External action | Ambiguous observation | Evidence required before acting again | Owner if evidence is missing |
| :--- | :--- | :--- | :--- |
| Print label B | Device reply timed out. | Establish the job's disposition and account for physical copies before authorizing replacement. | Warehouse duty lead |

The [reusable template](../code/chapter-04/specifications/specification-template.md) expands the question into a review structure. Applying it to a framework's proposal workflow would be a customization. Adding a check that flags missing recovery examples would extend the workflow. A checker can locate an empty field. It cannot establish that a physical copy has been recovered.

A useful pilot for the template is to apply it to a second domain. Ask a payments engineer what may have happened when a refund request timed out. The evidence will look different. The question should still make sense.

## 4.13 Exercises and review notes

### Exercise 1 · A future revision arrives early

A device submits `PRINT_OK` for revision 9 while revision 8 is claimed. The matrix checks the current and preceding revision. Does it exercise this exact input?

**Review note.** No. The implementation rejects any unequal revision, including a future one. Add a scenario that claims 8, submits confirmation for 9 and checks that 8 remains claimed. This example would catch a change from an equality requirement to a rule that rejects only smaller numbers.

### Exercise 2 · A supervisor approves from an old screen

Two supervisors open the same case. The first retires B. The second then submits the same retirement using a different operation ID. What should the second supervisor see?

**Review note.** The second attempt cannot install another revision. The model rejects retirement against the obsolete revision. The application should show the current resolution to an authorized reviewer, including the earlier decision reference. Distinguish that new attempt from a retry of the first supervisor's operation.

### Exercise 3 · A timeout after the correction

The worker claims B, a correction places B on hold, and only then does the worker report a timeout. Which state should win?

**Review note.** The hold survives. The timeout can enrich the investigation record but must not replace the hold with uncertainty. Otherwise a later print confirmation could advance the job to PRINTED and bypass the review.

### Exercise 4 · A shift with no scanner reports

The release dashboard records no stale-label acceptances. Two of the six exits stopped reporting at noon. What can the duty lead conclude?

**Review note.** Only the reporting exits have supplied evidence for the interval. Check whether the two silent exits actually blocked dispatch. Reconcile physical movements against independent handoff records. Leave the operational claim open until the gap is explained.

## 4.14 Back to the supervisor's question

The supervisor turns the labels face up again. Which one can her team use?

A current order record tells us the intended destination. A matching revision identifies the label eligible for consideration. The claim history, retirement evidence and release decision tell us whether the team has authority to let the parcel go. If those facts disagree, the duty lead has a case to resolve and the parcel stays put.

The second label changed the specification because it made one assumption impossible to ignore. Our software can replace a pending instruction in a single operation. It takes an operating procedure to recover a piece of paper.

Chapter 5, *Specification Lifecycle and Requirements Traceability*, follows this agreement through a printer replacement. The customer promise stays the same. The evidence behind it may expire.

[← Chapter 3](chapter-03.md) · [Contents](contents.md) · [Chapter 5 →](chapter-05.md)
