# HOLD-06 · First escalation of a warehouse address hold

Revision 1.0 · Teaching baseline for North · Owner is the warehouse duty lead. Parent is [LBL-04](../../chapter-04/specifications/LBL-04.md).

## Purpose

An overdue open hold must reach the duty lead without granting permission to dispatch. This decision covers one hold episode. A later reopening has a new identity and start time.

## Vocabulary

| Term | Meaning | Exclusion |
| :--- | :--- | :--- |
| Opened | Authoritative commit instant for entering HELD | Worker start, assignment or first poll |
| Observed | Evaluation instant of a coherent committed snapshot | Browser clock or local display time |
| Resolved | Optional committed close instant visible in this snapshot | Draft resolution |
| Recorded | A durable first-escalation request exists for this episode | Proof of delivery or acknowledgement |
| Due | Opened plus 600 elapsed seconds | Ten rounded minute labels |

Inputs are non-null, and the due instant must fit the supported time range. Comparisons preserve input precision. A missing resolution is represented by an empty optional. Recorded is a fact supplied by storage. Treat an existing record as authoritative even if it appears early. Investigate clock or data anomalies independently.

## Ordered decision rules

| Priority | Rule | Condition | Result | Examples |
| :--- | :--- | :--- | :--- | :--- |
| 1 | R1 | Observation precedes opening, or resolution falls outside the inclusive interval from opening to observation | Reject the snapshot as INVALID | H13–H15 |
| 2 | R2 | Resolution is present | CLOSED | H05, H06, H09, H10, H16 |
| 3 | R3 | Open with a recorded first request | RECORDED | H07 |
| 4 | R4 | Open, unrecorded and observed strictly before due | WAIT | H01, H02, H11 |
| 5 | R5 | Open, unrecorded and observed at or beyond due | REQUEST | H03, H04, H08, H12 |

Return the due instant with every valid result. INVALID means the Java method rejects the input with IllegalArgumentException. No outcome changes the label gate, releases a parcel, writes a request or contacts a person.

## Operational obligations outside the pure policy

| ID | Required behavior | Evidence to obtain |
| :--- | :--- | :--- |
| O1 | Preserve the original opening through handover, reassignment and restart. | Compare episode ID, opening and due time across a recovery exercise. |
| O2 | At commit, recheck that the same episode is open and enforce at most one first request per tenant and episode. | Race two workers and a resolution against shared storage. Inspect records and outgoing work. |
| O3 | Route to the applicable duty lead and track delivery separately. Never treat a stored request as proof of receipt. | Correlate routing, transport results and human acknowledgement where required. |
| O4 | Retain the history of overdue holds even if resolved before a delayed evaluation. | Reconstruct eligibility and actual request times from an ordered history. |

The escalation threshold is fixed for this case. Scheduler lag, delivery targets, routing on missing assignments and repeated notifications require separate operating decisions before release. The [executable examples](examples.md) cover the snapshot decision only.
