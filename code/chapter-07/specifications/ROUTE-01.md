# ROUTE-01 · First escalation across a shift change

Revision 1.0 · Teaching decision for North Warehouse Operations · Applies to one open address-hold episode at one site

## Decision record

[Chapter 6](../../../book/chapter-06.md) left the recipient decision open. For this exercise the duty lead selects the person rostered at the first delivery attempt. This lets a lead who has taken over act on delayed work. An earlier delivery does not move to another inbox automatically. Unacknowledged work at handover needs a separate transfer process.

## Scope and assumptions

The episode opens 605 seconds before 18:00 UTC on 15 April 2030 and is due five seconds before 18:00. Offsets are signed whole seconds relative to 18:00. Events are committed in written order, including equal offsets. Inputs are authorized, the roster is a fixed snapshot for one warehouse, and the in-memory endpoint always accepts a delivery synchronously. No physical dispatch action exists in this model.

| Rule | Acceptance criterion | Witnesses |
| :--- | :--- | :--- |
| A1 | POLL applies HOLD-06 and records one logical first request when due and open. Repeated polls preserve it. | S01, S02, S07, S11 |
| A2 | At SEND for a pending request, use the attempt instant. A shift includes its start and excludes its end. With one match, append exactly one arrival to that lead's inbox. | S03–S06 |
| A3 | With zero or multiple matching shift rows, retain one request in REVIEW and deliver nothing. Further SEND events cannot resolve REVIEW. | S08, S09, S15 |
| A4 | CLOSE before delivery suppresses a pending request and preserves the historical count. Closing before recording leaves the request absent. | S10, S11, S13 |
| A5 | A delivered request retains its recipient and count after closure, polling or another SEND. | S07, S12, S14, S16 |
| A6 | SEND without a pending request does nothing. Recording or delivering an escalation never resolves the hold. | S01, S03, S07, S11 |

The [executable table](scenarios.md) checks the final snapshot of each history. REVIEW and SUPPRESSED are terminal routing dispositions for automatic attempts in this model. Closing an episode already in REVIEW preserves its historical review disposition. The review workflow and acknowledgement are outside scope.

## Roster fixtures

| Name | Meera | Ravi |
| :--- | :--- | :--- |
| NORMAL | [−3600, 0) | [0, 3600) |
| GAP | [−3600, 0) | [60, 3600) |
| OVERLAP | [−3600, 60) | [−60, 3600) |

## Integration work still open

| Owner | Experiment | Required observation |
| :--- | :--- | :--- |
| Order engineering | Race two monitors, restart after recording and replay. | At most one durable first request for this tenant and episode, with no lost obligation. |
| Warehouse Operations | Publish a roster revision during handover. | A recorded roster version and decision instant explain the actual recipient. |
| Messaging | Lose an acknowledgement after delivery. | Correlated endpoint evidence and a defined reconciliation outcome before retry. |
| Duty lead | Leave one review unresolved through shift transfer. | Visible ownership, escalation and acceptance by the incoming lead. |
| Quality engineering | Close while a send is in flight. | An explicitly agreed ordering boundary and observed behavior on both sides. |

These obligations require decisions or systems beyond the exercise. The model supplies no release authorization.
