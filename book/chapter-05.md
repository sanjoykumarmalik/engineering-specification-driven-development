# Chapter 5 · Specification Lifecycle and Requirements Traceability

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part I · Foundations of Specification-Driven Development

[← Chapter 4](chapter-04.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-05/README.md) · [Chapter 6 →](chapter-06.md)

## 5.1 The smallest change on the release calendar

On Friday afternoon, North's release manager receives a request to replace the label printer in lane 2. The maintenance slot is already booked. The warehouse has a spare roll of labels. The new printer accepts the same job format as the old one.

The change request has a single line under *Application impact*.

> None. Both devices return OK.

The integration engineer is about to agree when a colleague asks for the two event logs. She places them side by side.

| Time after submission | Lane 1, existing device | Lane 2, proposed replacement |
| :--- | :--- | :--- |
| 20 milliseconds | Job received | Job received |
| 40 milliseconds | — | OK |
| 2 seconds | Label printed | Label printed |
| 2.1 seconds | OK | COMPLETE |

These are invented device profiles and timings for our case study. The difference is easier to see on a busy day. Imagine that the new printer runs out of paper immediately after sending OK. What happens at the dispatch desk?

In Chapter 4, the software required confirmation for the current label before authorizing release. The Java class that enforces that rule has passed every one of its 132 transition checks. Nobody has edited it. The customer promise remains exactly as the warehouse supervisor left it.

Yet the proposed replacement can make the application believe a label exists while the printer is waiting for paper.

This is the kind of problem a team needs traceability to solve. The most useful thing we can do with a requirement on Friday afternoon is follow it to the assumption that just changed.

By the end of this chapter, you will be able to take a change request in either direction. Starting with a business promise, you will find the components and checks that support it. Starting with a failed check, you will recover the decision it protects. You will also decide which evidence can still support a release, which evidence needs to be renewed and when a previous specification can safely be retired.

## 5.2 What exactly changed?

The team brings three statements to the review.

1. Dispatch may release a parcel only after confirmation for the current label, subject to the other controls in Chapter 4.
2. When the printer reports OK for the expected job, the adapter may report print completion.
3. The release gate accepts a matching print confirmation while the current job is claimed or uncertain.

Which statement would you edit?

The first expresses an operating rule. The third is a decision in our state model. The second quietly assumes that the word *printer* refers to one particular device contract.

Add the missing qualification and the problem becomes much smaller.

| Profile | OK means | COMPLETE means | Which signal may become PRINT_OK? |
| :--- | :--- | :--- | :--- |
| Legacy | The device reports completion. | Undefined for this profile. | OK |
| Replacement | The device has accepted the job. | The device reports completion. | COMPLETE |

The adapter translates an external observation into an event the rest of the application understands. It is easy to overlook the responsibility that comes with that translation. Once the adapter emits `PRINT_OK`, the gate has no way to reconstruct what the printer actually said. It must trust the adapter.

Suppose we changed the gate to wait for a second notification on every job. Lane 2 might start behaving as intended. Lane 1 would wait forever for a notification its printer never sends. A fix applied at the wrong boundary would turn one risky lane into a warehouse-wide outage.

### A change can invalidate an assumption without changing a requirement

A requirement may survive for years. The facts that permit a team to claim compliance with it can have much shorter lives.

Consider a test report that says, “An OK for job J81 caused the gate to record PRINTED.” For the legacy device, that describes expected behavior. For the replacement, the same observation describes a defect. The missing piece of information is the profile under which the test ran.

When you review an old result, try completing this sentence.

> We observed this behavior on this build, under these conditions, and we relied on these facts when interpreting the result.

The last clause matters. If the report tells you the build number but omits the assumption about OK, you may be able to reproduce the observation without understanding why anyone accepted it.

## 5.3 Give a specification a life after approval

The first release of a feature tends to receive the most attention. People can still remember why the edge cases matter. The person who wrote the code is available to explain it. A warehouse supervisor can point to the exact parcel that prompted the change.

Six months later, a different team receives a maintenance request. What should it be able to recover without tracking down the original authors?

Start with a **baseline**. For our purposes, a baseline identifies the agreed revisions of the rules, examples and relevant assumptions for a particular scope. It gives the next reviewer a reliable answer to “What are we changing from?”

North's starting point includes the Chapter 4 label rules, the transition table, and a legacy interpretation of the printer protocol. The earlier decision model was verified in memory. Chapter 4 left the live warehouse experiments open. We must carry that limitation forward. Time passing between chapters does not turn a proposed field test into a completed one.

### Follow one change through its decisions

| Stage | Decision to record | What CR-23 produces |
| :--- | :--- | :--- |
| Capture | What prompted the change? | Replace one device in lane 2 while retaining lane 1. |
| Investigate | Which existing assumptions might fail? | OK can arrive before physical printing. |
| Propose | What should the revised agreement say? | Select the confirmation signal by trusted device profile. |
| Review | Who accepts the meaning and the risk? | Integration owns the translation. Warehouse Systems owns physical verification. |
| Baseline | Which revision should engineering implement? | PRN-05 revision 1.1 for the two-profile exercise. |
| Verify | What does the candidate actually do? | Run both profiles through the unchanged release gate. |
| Authorize | Where may this build be used? | Model accepted. Live lane change pending field evidence. |
| Operate | Which observations would reopen the decision? | Unexpected event order, profile mismatch or an obsolete label accepted at an exit. |
| Retire | What still depends on the old interpretation? | Existing lane, queued jobs, delayed messages and rollback configuration. |

These are decisions a team has to make. They need not become nine meetings or nine files. In a small project, a change proposal, a reviewed diff and a well-kept verification record may be enough.

![A change to one device triggers a revised mapping, model checks and a separate field evidence review before scoped approval and retirement.](images/chapter-05/lifecycle.png)

*Figure 5.1 · Follow the decision back to the assumption when a check fails. Keep the cutover on hold when evidence is missing.* [Mermaid source](images/chapter-05/lifecycle.mmd)

### Keep three kinds of status separate

Imagine a project dashboard that gives PRN-05 a green tick and the word *Approved*. Which of the following would a maintenance engineer be entitled to do?

- Start implementing the revised mapping.
- Merge the candidate after the agreed code checks.
- Connect the new printer to live dispatch.

The word *Approved* cannot answer that question. North records three judgments separately.

| Judgment | Current position in this case | Authority |
| :--- | :--- | :--- |
| Is the behavior agreed? | Yes, for the two illustrative profiles. | Owner of the interface contract |
| Has the supplied implementation demonstrated the behavior? | Yes, for the examples in the Java model. | Engineering reviewer |
| Is live operation authorized? | Pending. The warehouse evidence is incomplete. | Release manager with operational sign-off |

This small separation is especially useful when an AI coding assistant prepares a pull request. It can summarize a passing test run. That summary provides no authority to approve a lane change.

## 5.4 Build a trace you can follow in both directions

A useful trace is a relationship you can explain in a sentence. “T02 verifies P2” is a start. “T02 sends the early OK from the replacement and checks that dispatch remains blocked” is more useful when someone wants to delete the test.

Here are the main records for our example.

| Identifier | Meaning | Where to inspect it |
| :--- | :--- | :--- |
| CR-23 | The request to replace the printer in lane 2 | [Change and scope](../code/chapter-05/specifications/PRN-05.md) |
| LBL-04 G5 | Release requires confirmation for the current label. | [Parent specification](../code/chapter-04/specifications/LBL-04.md) |
| PRN-05 P2 | The replacement's OK acknowledges intake only. | [Profile decisions](../code/chapter-05/specifications/PRN-05.md) |
| PrinterAdapter | Translates external signals into gate events. | [Reference implementation](../code/chapter-05/completed/PrinterAdapter.java) |
| T02 | Tries to release revision 8 after intake alone. | [Executable checks](../code/chapter-05/tests/TraceChecks.java) |
| E3 | Attempts to resume an old job and use an obsolete label at each exit. | [Evidence register](../code/chapter-05/specifications/evidence.md) |

Rule identifiers are local to their specification. A bare P2 in a small chapter folder is easy to understand. In a multi-repository system, record the owning specification and its revision as well. `PRN-05@1.1/P2` tells a future reviewer which words to read. A link to the latest P2 may lead to a different decision after another migration.

### Forward trace · From promise to observation

Start with G5. The gate needs confirmation for the current label. On the replacement profile, P2 excludes intake and P3 identifies completion. T02 tests the exclusion. T03 tests that actual completion enables the expected transition.

Why insist on both? An adapter that discards every signal will pass the early-release check. The warehouse will also stop shipping. T03 detects that overcorrection.

![Selected paths connect G5 to profile rules, adapter checks and a separate physical evidence obligation.](images/chapter-05/trace.png)

*Figure 5.2 · Selected traces for G5. Passing the adapter checks leaves the physical experiment open.* [Mermaid source](images/chapter-05/trace.mmd)

### Backward trace · From a failing check to the decision

Suppose a developer sees this diagnostic.

```text
FAIL T02 P2 REPLACEMENT expected NONE CLAIMED 8 REJECTED, saw ACCEPTED PRINTED 8 ACCEPTED
```

Read the last word first. The model allowed release. Now work backwards. Immediately before the release attempt, the gate already believed revision 8 had printed. Which event made it believe that? The replacement's OK. Which decision forbids interpreting that event as completion? P2. Why does P2 exist? G5 protects dispatch from acting without the necessary confirmation.

This is enough information to direct the first investigation to the adapter. There is no reason yet to change the transition table or weaken the release check.

### Follow an indirect dependency

A firmware update to the replacement might change how it identifies a job after a restart. The words OK and COMPLETE might remain unchanged. A search for those words would miss the most important question. Does J81 still identify the same physical work after the restart?

If job numbers can be reused between device sessions, the adapter's assumption about identity must be revisited. P4's job-and-revision check may need a device-session binding. A delayed completion from yesterday could otherwise match a newly assigned number. The existing fixture has one job and one session. It cannot expose that mistake.

Traceability helps you locate the people and examples that rely on an assumption. It cannot discover every dependency the team failed to record. Ask what changed in the environment as well as what changed in the repository.

## 5.5 Version the decision people made

A common editing habit is to take the old sentence, replace OK with COMPLETE and commit the result. The diff is short. The problem becomes apparent when lane 1 calls support.

North needs both interpretations during the transition. The following is a compact way to explain the revision.

| Contract | Scope | Decision |
| :--- | :--- | :--- |
| PRN-05 revision 1.0 | Legacy lane | A matching OK supplies print confirmation. |
| PRN-05 revision 1.1, P1 | Legacy profile during coexistence | Preserve the legacy interpretation. |
| PRN-05 revision 1.1, P2 and P3 | Replacement profile | Treat OK as intake. Require a matching COMPLETE for confirmation. |

Revision 1.0 is the historical assumption described in the teaching case. The repository supplies the worked 1.1 contract. The numbers identify revisions in this example. They carry no promise that a particular numbering convention can decide compatibility for us.

### Give stable identifiers a clear meaning

If an editor corrects a spelling mistake in P2, keeping its identifier is usually helpful. If the company reverses the rule and allows an intake acknowledgement to authorize release, an old test for P2 cannot silently count as evidence for the reversal.

Record the earlier wording, the successor decision, its effective scope and the person who accepted the change. Where a single rule splits into two, preserve a link from the old rule to both successors. Record an explicit disposition for the old tests. Some become regression checks for a supported profile. Some need replacement. Others become historical evidence that explains an earlier deployment.

A specification at a Git commit tells you what was recorded there. A release record tells you which commit, build and configuration actually applied to lane 2 on a particular morning. A branch name is a poor substitute for that release record because its target can move.

### Separate introduction from retirement

The date the replacement becomes available, the date lane 2 starts using it and the date the legacy adapter can be removed may be weeks apart.

Imagine a delayed legacy notice arriving ten minutes after cutover. Looking up the lane's *current* printer profile would select the replacement interpretation. That can discard a valid completion or grant the wrong meaning to an event. Bind the work to the originating device profile when the job is created. Carry that association through processing and recovery.

The Java lab supplies an already selected profile to an adapter instance. Provisioning and durable routing are assumptions. In a production review, ask to see where those assumptions are enforced.

## 5.6 Conduct an impact review before opening the editor

The release manager wants a short answer to a reasonable question. “If the application change is only one comparison, why do we need the warehouse team?”

Bring this table to the meeting.

| Dependency | What changed or stayed stable | Disposition | Reason |
| :--- | :--- | :--- | :--- |
| G5 release rule | The customer promise is unchanged. | Retain | A valid current confirmation remains necessary. |
| Gate implementation | The same phase transitions apply. | Retain and rerun | Check the shared component against its baseline. |
| Adapter mapping | OK has different meanings. | Revise and test | Prevent early release and preserve legitimate completion. |
| Profile selection | Two protocols now coexist. | Add an integration check | Confirm lane assignment and delayed message routing. |
| Existing device evidence | Its scope is the original equipment and settings. | Review applicability | A lane 1 result cannot establish lane 2 behavior. |
| E3 physical experiment | Printer and queue assumptions may have changed. | Repeat on the candidate | Establish actual behavior at the device and exits. |
| Fallback procedure | Both profiles may have in-flight jobs. | Rehearse | Restore service without reinterpreting outstanding work. |

The decision to rerun a test and the decision to rewrite a rule are independent. You can keep G5 unchanged and still require fresh evidence. Equally, if a documentation edit clarifies an existing phrase without changing its meaning, a reviewer may decide that previous observations remain applicable. Record why.

### What would make yesterday's evidence insufficient?

Suppose yesterday's test used the correct printer model but different firmware. A blanket answer in either direction is unhelpful. Find the behavior the test depended on. Did the update change job persistence, device acknowledgement, queue recovery, routing or the event schema? Can the team demonstrate the answer?

If the answer is unknown, leave the relevant claim open. If the firmware affects only the display language and there is adequate evidence that the relevant path is unchanged, a reviewer may accept the prior result for that particular claim. Either decision needs a reason and a scope.

An old observation remains an accurate account of what happened then. Its suitability for today's decision is the part that may expire.

## 5.7 Lab · A trace matrix that can object

Allow 45 to 60 minutes. Open `code/chapter-05` in VS Code on Windows 11. Use PowerShell and JDK 21. The chapter includes a byte-for-byte copy of the Chapter 4 reference gate so that this lab runs independently.

You will use three files in the [specifications folder](../code/chapter-05/specifications/PRN-05.md). PRN-05 records the decisions. The [trace table](../code/chapter-05/specifications/trace.md) associates the decisions with executable checks. The [evidence register](../code/chapter-05/specifications/evidence.md) records what those checks can support.

### Step 1 · Ask Claude Code to review scope

In Plan mode, give Claude Code the following task before it sees the implementation.

> Read specifications/PRN-05.md, specifications/trace.md and specifications/evidence.md. Follow LBL-04 G5 to the replacement checks. Explain what a printer with no paper might report. Identify one check that prevents premature release and one that protects against rejecting all valid work. List any field claims that remain unresolved. Do not edit files or run commands.

An adequate answer identifies T02 and T03, recognizes that OK can precede printing, and leaves E3 unresolved. If the assistant declares that dispatch is safe because all ten checks have identifiers, ask what physical observation it has actually seen.

### Step 2 · Read the trace table as a reviewer

Here is the complete table consumed by the runner.

| Rule | Device | Component | Check | Owner |
| :--- | :--- | :--- | :--- | :--- |
| P1 | LEGACY | PrinterAdapter | T01 | Integration |
| P2 | REPLACEMENT | PrinterAdapter | T02 | Integration |
| P3 | REPLACEMENT | PrinterAdapter | T03 | Integration |
| P4 | REPLACEMENT | PrinterAdapter | T04 | Integration |
| P4 | REPLACEMENT | PrinterAdapter | T05 | Integration |
| P5 | REPLACEMENT | LabelGate | T06 | Warehouse |
| P6 | REPLACEMENT | LabelGate | T07 | Warehouse |
| P7 | REPLACEMENT | PrinterAdapter | T08 | Integration |
| P3 | REPLACEMENT | PrinterAdapter | T09 | Integration |
| P1 | LEGACY | PrinterAdapter | T10 | Integration |

The Component column names the main decision point being examined. Every check also uses the adapter and the gate. T06 and T07 put particular pressure on the gate because the incoming completion is plausible for the original job while the current order has moved on.

The runner validates the table against the registered Java cases before executing any of them. It checks the header, nonempty owner field, unique check IDs, rule, device profile, primary component and presence of every registered check. A missing T02 cannot quietly turn a ten-check run into a successful nine-check run.

There is a cost. Some metadata appears twice. That duplication is intentional in this exercise. It gives us two independently editable places where a mistaken association can be detected. If a generator produced both sides from the same erroneous source, agreement between them would be much weaker evidence.

### Step 3 · Reproduce the compatibility failure

```powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
```

Confirm that the two version commands report 21. The [starter run](../code/chapter-05/expected-output/starter.txt) produces five failures and exit code 1. Each expected or observed group has four fields.

| Position | Meaning | Example |
| :--- | :--- | :--- |
| 1 | Reply to the forwarded completion, or NONE if the adapter forwarded nothing | NONE |
| 2 | Phase immediately before the release attempt | CLAIMED |
| 3 | Label revision at the same moment | 8 |
| 4 | Reply to a release request for revision 8 | REJECTED |

The final release request changes the gate when it succeeds. The runner deliberately takes the snapshot first. Otherwise a final state of RELEASED would conceal which phase made the release possible.

Group the five failures before opening the Java source.

| Checks | What went wrong | First question |
| :--- | :--- | :--- |
| T02 | Intake alone enabled release. | Which replacement signal was treated as completion? |
| T03 and T09 | Valid completion went unrecognized, including after timeout. | Did the adapter recognize COMPLETE? |
| T06 and T07 | Dispatch stayed blocked, but the gate never saw the late report. | Where was the observation discarded? |

T06 and T07 are worth a pause. A team that checks only whether dispatch was blocked might call them successes. The contract also requires a matching late report to reach the gate, where the current authority can reject it. `NONE` and `REJECTED` distinguish those paths. A production integration would additionally need to demonstrate that the report reached the review record. Our Java model has no audit store.

### Step 4 · Correct the translation

Copy the starter once. If you already have a working copy, preserve it.

```powershell
Copy-Item -Path .\starter -Destination .\work -Recurse
```

Use an editing mode in Claude Code that lets you inspect the diff.

> Modify only work/PrinterAdapter.java. Preserve the legacy profile, job identity checks, revision checks and public method signatures. Apply PRN-05 P2 and P3 to the replacement branch. Explain each of the five failures using the same change. Do not modify the gate, trace table, test runner or expected output.

By hand, find the replacement branch and change its confirmation signal from `Signal.OK` to `Signal.COMPLETE`.

```powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
```

Both runs should end with the following lines.

```text
Checks = 10, failures = 0
E3 field evidence = PENDING
```

The second line is a fixed reminder in the runner. It does not query a warehouse or calculate approval. The executable checks return zero because the model agrees with its contract. A deployment process would need a separate control for the outstanding field obligations.

### Step 5 · Try the tempting compatibility patch

A developer suggests accepting both OK and COMPLETE on the replacement. The reasoning sounds friendly to older integrations. In your working copy, add `|| notice.signal() == Signal.OK` to the replacement condition, just before its semicolon.

Run the working variant again. Nine checks pass. T02 fails. The application would allow the release even in our empty-paper thought experiment.

Restore the single comparison and rerun. T02 is now a particularly valuable regression check. It catches a realistic change someone might propose with good intentions during a future migration.

### Step 6 · Damage a trace without changing the code

Make a disposable copy of the trace table.

```powershell
Copy-Item .\specifications\trace.md .\trial.md
```

In VS Code, remove only the T02 row from the trial. Keep the original table intact. Run the following command from the chapter directory.

```powershell
.\scripts\verify.ps1 -Variant completed -Trace .\trial.md
$LASTEXITCODE
```

You should see `TRACE ERROR Missing checks [T02]` and exit code 2. The program stops before it runs the behavioral checks. A broken association and a disagreement about application behavior now have different diagnostics.

Run the automated experiments for the remaining cases.

```powershell
.\scripts\experiments.ps1
```

The script creates temporary variants, checks the expected exit codes and cleans up afterwards. Error messages from deliberately invalid tables are expected.

| Experiment | Expected exit | What the result tells us |
| :--- | :--- | :--- |
| Original table | 0 | All registered checks run and pass. |
| Missing T02 | 2 | The omission is visible. |
| Duplicate ID | 2 | One check cannot be counted twice. |
| Wrong rule | 2 | The table conflicts with registered rule metadata. |
| Wrong device profile | 2 | The scope has changed without an aligned check. |
| Unknown check | 2 | The reference cannot be resolved. |
| Empty owner | 2 | An explicitly required field is absent. |
| Invented owner | 0 | A nonempty string satisfies this reader. |

The eighth result is the one to discuss with your team. The script replaces Warehouse with Unassigned. It passes. We have verified the presence of text. We have no evidence that the named group exists, accepts responsibility or will answer a call at midnight.

That gap is small enough to explain in a sentence and important enough to shape a framework extension. We will use it in Section 5.11.

## 5.8 Read the code from the evidence backwards

Here is the complete [reference adapter](../code/chapter-05/completed/PrinterAdapter.java). Find the exact line that could explain a failure in both T02 and T03. Then find the part of the constructor that makes the two-profile design possible.

```java
import java.util.Optional;

public final class PrinterAdapter {
    public enum Device { LEGACY, REPLACEMENT }
    public enum Signal { OK, COMPLETE, OFFLINE }
    public record Notice(String job, int revision, Signal signal) {}

    private final Device device;
    private final String job;
    private final int revision;

    public PrinterAdapter(Device device, String job, int revision) {
        this.device = java.util.Objects.requireNonNull(device);
        this.job = java.util.Objects.requireNonNull(job);
        this.revision = revision;
    }

    // The surrounding integration has authenticated and decoded the notice.
    // An empty result means the gate receives no print confirmation.
    public Optional<LabelGate.Reply> receive(Notice notice, LabelGate gate) {
        if (!job.equals(notice.job()) || notice.revision() != revision) {
            return Optional.empty();
        }
        boolean finished = switch (device) {
            case LEGACY -> notice.signal() == Signal.OK;
            case REPLACEMENT -> notice.signal() == Signal.COMPLETE;
        };
        if (!finished) return Optional.empty();
        return Optional.of(gate.apply(LabelGate.Event.PRINT_OK, revision));
    }
}
```

The adapter first checks whether the notice belongs to its job and label revision. It then uses the bound device profile to interpret the signal. Only a recognized completion is forwarded to the gate.

The order of those decisions gives reviewers a way to localize a failure. If a notice for another job reaches the gate, inspect the identity test. If the expected job produces the wrong event, inspect the profile and translation. If a legitimate late event lifts a hold, follow the call into the gate.

### Why the same revision appears in two checks

In T07, the adapter still represents job J81 for revision 8. The gate has already advanced to revision 9. A completion for J81 can be authentic and correctly associated with the old job.

The adapter answers, “Does this message belong to the work I know about?” The gate answers, “Does this work still have authority over the parcel?”

These are independent questions. A programmer who removes the second revision check because “the adapter already checked it” can reintroduce a stale-event defect. T07 preserves the reason the second check exists.

### Read what the test actually observes

Open [TraceChecks.java](../code/chapter-05/tests/TraceChecks.java) and follow `observe`. Each case creates a fresh gate and claims revision 8. The setup can then report a timeout, request a correction or complete a verified retirement. Only after those steps does the adapter receive a notice.

The expected outcome is supplied separately in the test registration. The runner compares the reply, prior state, revision and release result. It does not read the English prose of PRN-05. If someone reverses the wording of P2 while leaving the trace identifiers and code unchanged, every check can still pass.

This is a useful difference from Chapter 3. There, editing an expected outcome in the Markdown table directly changed the test. Here, the table manages the association between a rule and a Java example. It cannot decide whether the example is a faithful interpretation of the prose.

When a reviewer asks whether your specifications are executable, show which fields actually influence execution. That answer is more informative than the file extension.

## 5.9 Audit the gaps in a fully linked document

PRN-05 lists seven rules. All seven have at least one trace row. All ten registered examples pass on the completed solution. What fraction of the relevant behavior have we covered?

Start with P4. It requires both the job and the label revision to match. T04 supplies the wrong job with the right revision. T05 supplies the right job with the wrong revision. Both exercise the replacement profile.

Would an edit that accidentally skipped identity checks for the legacy profile be caught?

The legacy examples use the expected job and revision. Neither presents a mismatched identity. The current code shares the guard across profiles, which is encouraging. A future refactoring could move the guard inside one branch. The trace table would still be complete by its own rules.

An honest statement about coverage includes a denominator and a boundary.

| Question | Answer for this chapter |
| :--- | :--- |
| How many listed profile rules have an associated example? | Seven of seven. |
| How many registered checks appear exactly once in the validated table? | Ten of ten. |
| How many profiles have a wrong-job example? | One of two. |
| How many profiles have a direct OFFLINE example? | One of two. |
| How many physical exits have verified observations in the supplied evidence? | None. The live exit inventory is also unknown. |

The first two counts measure relationships. The next two measure selected behavior. The last asks for field observations. Combining them into one percentage would hide the very distinction the release manager needs.

### Three useful ways to look for gaps

**Remove an assumption.** Imagine that an event can arrive from another device session. Which test would object? If the answer is none, add a scenario or record the excluded assumption explicitly.

**Reverse the result.** Make the tempting change from Step 5 and see whether T02 fails. This demonstrates that the test can detect a real violation of P2.

**Start with the physical outcome.** Stand at the scanner and ask what prevents an old label from passing after a printer replacement. Follow the route back through scanner configuration, the release decision, the current revision and retirement evidence. A trace that stops at the Java adapter has stopped too early for this question.

## 5.10 Write a release decision another person can defend

It is Friday again. The integration engineer sends the passing report. The maintenance team asks whether it can connect the new device.

Here is a short decision record the release manager could use in our case study.

> **CR-23 · Lane 2 printer replacement**
>
> Engineering accepts the supplied adapter behavior for the simulated profiles in PRN-05 revision 1.1. The candidate preserves the legacy OK interpretation and requires COMPLETE on the replacement. T01 through T10 passed against the Chapter 4 gate.
>
> Live cutover remains on hold. Warehouse Systems must demonstrate the disposition of delayed work and the rejection of obsolete labels at every exit under the candidate configuration. The release manager will review that record together with the remaining LBL-04 obligations before authorizing a lane change.
>
> Keep the legacy route available for its existing jobs. Do not reinterpret delayed messages using the new lane configuration.

Notice what the note allows. The engineer can retain the reviewed implementation. The warehouse can prepare a controlled equipment trial. Nobody can infer permission to expose live parcels to the new route.

The [evidence register](../code/chapter-05/specifications/evidence.md) records the boundary of the supplied material. Its links point to sample output and the Chapter 4 checks. The register is a teaching snapshot. A production record also needs an immutable candidate identifier, equipment inventory, execution time, underlying observations, reviewer and decision history.

### Give E3 an observation plan

The Chapter 4 experiment asked the team to delay an old job and challenge the controls at the exits. A reviewer should be able to tell the difference between a blocked label and a scanner that never participated.

For each exit, capture the following facts.

| Evidence item | Question it settles |
| :--- | :--- |
| Exit identifier and scanner configuration | Did we exercise the intended route? |
| Controlled parcel and old and current label revisions | Did we challenge the right authority? |
| Recorded retirement and delayed job disposition | Could old work resume after retirement? |
| Scan attempt and observed decision | Did the device actually reject the old revision? |
| Positive control using a valid test label | Was the route capable of processing a valid request? |
| Physical handoff observation | Did the operator follow the displayed decision? |
| Tester, time and candidate build | Can the result be tied to the release under review? |

Use controlled test parcels and an isolated handoff procedure. Verify both refusal and normal operation. A scanner that refuses everything can appear excellent if a test plan contains only obsolete labels.

If two of six exits provide no observation, record four tested exits and two unresolved ones. If one of the silent exits was physically closed during the pilot, document who closed it, how closure was verified and what must happen before reopening. An exclusion is a decision that needs evidence too.

### Decide what would reopen approval

Suppose North eventually authorizes the replacement for lane 2. Three weeks later, the queue service changes its retry behavior during a network outage. The printer firmware and adapter build remain the same.

Find the earlier claim about stale work. It relied on the old queue being unable to resume a retired job. The new retry behavior may change that fact. Reopen the relevant evidence and repeat the delayed-job experiment. Preserve the earlier decision as a record of the conditions under which it was made.

This is one reason to record invalidation triggers while the engineers who understand the test are still in the room. They can usually tell you in a minute which future change would worry them. Six months later, a replacement engineer might have to spend a day finding out.

## 5.11 Turn a project habit into a framework capability

After two or three reviews like CR-23, a pattern becomes visible. Teams regularly record what they changed. They are less consistent about recording which earlier observation the change displaces.

Start with a small customization. Add these questions to the change proposal used for integrations.

1. Which existing interpretation could become false even if the message shape stays the same?
2. Which old and new behaviors have to coexist?
3. Which evidence must be repeated on the candidate configuration?
4. What must remain available for work already in flight?

The [change and evidence review template](../code/chapter-05/specifications/review-template.md) turns those questions into an artifact a team can reuse. Try it first on an actual change with an owner. A field that never changes a decision deserves scrutiny.

### When a template is no longer enough

The trace reader in the lab illustrates a capability we could later attach to a framework. A review workflow could invoke a validator when a change touches a specification, example registry or device profile. The validator could reject broken references, flag a removed example and list which rules need review.

Think back to the invented owner in the eighth experiment. A second version of the validator could resolve the owner against an approved team directory. That would establish that the team exists. It would still leave a different question unanswered. Has that team accepted responsibility for this particular release?

| Control | Evidence it supplies | Remaining question |
| :--- | :--- | :--- |
| Required owner field | The row contains text. | Does the team exist? |
| Directory lookup | The team reference resolves. | Does the team own this obligation? |
| Recorded review | An authorized reviewer accepted a specific scope. | Has that scope changed since review? |
| Recheck after material changes | Approval is evaluated against the current scope. | Were all material dependencies identified? |

This progression gives us a design principle for the framework chapters ahead. Define the claim a control is allowed to make. Record what it cannot establish. Give unresolved questions to a person or system able to answer them.

### A review prompt that makes the assistant show its work

Use this prompt in Claude Code after completing the lab.

> Read the profile contract, trace table, Java checks and evidence register. For each rule, identify the input that could disprove it and the observation used to decide the result. Separate missing links from weak examples. Identify a rule with narrower device coverage than its wording suggests. Draft a review note that distinguishes verified model behavior from pending field work. Cite file names and check IDs. Do not modify files or invent test results.

A useful response should point to P4 or P7 and the limited device coverage. Check each cited ID yourself. An assistant can summarize relationships quickly, but it can also repeat the same assumption found in all four files.

## 5.12 Retire a specification without erasing its history

Several months later, imagine that North removes its last legacy printer. The team proposes deleting the legacy branch, T01, T10 and the associated rows in one pull request.

Before agreeing, ask which of these dates has actually arrived.

| Milestone | What it permits |
| :--- | :--- |
| Last new legacy job submitted | Stop routing new work to the legacy device. |
| Last legacy job reconciled | Close outstanding device obligations if delayed delivery and duplicates are accounted for. |
| Last supported recovery path migrated | Remove the legacy dependency from active rollback procedures. |
| Retirement approved | Remove active legacy handling within the approved scope and retain the historical record. |

An old message can outlive the equipment that created it. A disaster recovery image can contain yesterday's adapter. A support case may still require an explanation of why OK was considered sufficient at the time.

For the retirement review, preserve the final supported revision, the affected deployment population, the evidence that in-flight work was reconciled and the decision about late messages. Record the successor behavior for unsupported notices. If the team removes T01 and T10 from the active suite, keep their last applicable revision accessible with the corresponding release record.

Then update the validator deliberately. Today, deleting only the T01 row causes a trace error because the check remains registered. Removing both the row and the registered check could produce a passing run. A review of the change against the previous baseline is what reveals the lost obligation.

That is the difference between checking the consistency of a snapshot and reviewing the history of a decision. A snapshot can be perfectly consistent after somebody deletes the evidence you most needed to see.

## 5.13 Exercises and review notes

### Exercise 1 · Close the legacy identity gap

Add a legacy-profile example for an OK belonging to J82 while the adapter expects J81. Predict all four output fields. Which files should change?

**Review note.** The expected observation is `NONE CLAIMED 8 REJECTED`. Register a new check under P4 and add its trace row. Update the rule's verification references and evidence scope. A passing check for a wrong job still leaves the wrong-revision legacy case open. The optional [worked extension](../code/chapter-05/scripts/extend.ps1) demonstrates the change to the executable pair in a temporary directory.

### Exercise 2 · An operator proposes a shortcut

A maintenance engineer wants to select the profile from a field named deviceType inside the incoming event. What assumption is being introduced?

**Review note.** The sender would influence the interpretation of its own signal. Establish the originating device and job binding from trusted integration context. Include a conflicting profile claim in an integration test. The lab receives an already bound profile, so it cannot verify provisioning.

### Exercise 3 · An old report reappears

A colleague finds a passing E3 report for the same printer model at another warehouse. Can it close North's field obligation?

**Review note.** The report may inform a test plan or support a narrowly shared component claim. Compare firmware, queue behavior, scanner versions, exit inventory, routing and local procedures. A test performed elsewhere cannot demonstrate what happened at North's exits.

### Exercise 4 · A green pull request deletes a check

A developer removes T02 from both the registry and the trace. The remaining checks pass. What additional control would make this change visible?

**Review note.** Compare baseline and candidate check IDs. For each removed ID, request a disposition linked to a revised rule, replacement check or approved retirement. Require a reviewer to inspect whether a replacement still exercises early OK. An unchanged number of tests is insufficient if a different test was added.

### Exercise 5 · A message arrives after cutover

A legacy OK for an old job arrives after lane 2 switches to the replacement profile. The address has since changed. Should the adapter interpret the event as completion?

**Review note.** Interpret the notice in the context of its originating legacy job if that binding can still be established. Then check current authority separately. A valid completion for a retired revision must not release the parcel. If the binding cannot be established, route the notice for investigation without granting physical authority.

## 5.14 Part I retrospective · Follow one parcel

We began with a customer who wanted to cancel an order. Five chapters later, the customer is still entitled to a simple answer. The work that supports that answer has become easier to inspect.

| Chapter | The question that changed the design | Artifact worth keeping |
| :--- | :--- | :--- |
| 1 | What happens once packing has begun? | A distinguishing eligibility example |
| 2 | What work survived a rejected cancellation? | A check of the complete pending list |
| 3 | What if the customer acts from an old screen? | Executable histories with intermediate observations |
| 4 | What if a printer produced a label but lost its reply? | A transition model and an operational evidence plan |
| 5 | What if the replacement says the same word and means something different? | A versioned trace from the promise to the evidence |

For a final exercise, choose a feature in your own application. Ask a colleague who did not write it to follow one important behavior backwards from a failing check to the decision owner. Then ask the colleague to follow the decision forwards to the evidence used for the current release.

Watch where they have to stop and ask someone who was there. That is a good place to improve the specification.

Back at North, the maintenance ticket still says that both devices return OK. The release manager leaves that sentence in place and adds a question beneath it.

> What had the printer actually finished when it said OK?

That question closes Part I. Part II turns to specification engineering and design. Chapter 6 will examine how to write requirements whose terms, boundaries and observable outcomes remain clear when a different team takes over.

[← Chapter 4](chapter-04.md) · [Contents](contents.md) · [Chapter 6 →](chapter-06.md)
