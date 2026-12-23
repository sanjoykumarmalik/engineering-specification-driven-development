# North exception desk · Product requirements for a staffed pilot

Revision 0.3 · Product review sample · Decision owner is North Warehouse Operations

## Problem and users

Ravi can receive the normal shift alerts while an unresolved roster conflict remains invisible. The duty lead needs a view of all unresolved routing exceptions for the assigned site. A supervisor must be able to accept responsibility and later transfer it without losing the current owner.

## Outcomes

Measure the proportion of eligible review episodes visible at the authorized desk and the proportion with accepted responsibility. Start from independent episode history. Report missed episodes, unexpected visibility and age of the oldest unassigned case separately. A window with no eligible cases supplies no success rate. Production targets and staffing commitments remain undecided.

| ID | Required decision | Falsifying example |
| :--- | :--- | :--- |
| REQ-1 | Display each eligible review episode for the authorized site. | Two cases eligible, one displayed. |
| REQ-2 | Keep a case unassigned until the selected lead explicitly accepts. | A displayed case counts as owned. |
| REQ-3 | Preserve the current owner during an outstanding transfer. | An offer immediately removes the outgoing owner. |
| INV-1 | Never display a different site's case. | One missing and one foreign case keep total count unchanged. |
| INV-2 | Only the named recipient can accept an active offer. | Another colleague accepts a forwarded link. |

## Journey

The lead opens the queue, identifies a case, claims it and sees a stable ownership record. At handover the lead offers the case to a named colleague. An outstanding offer remains visible to both authorized parties. Acceptance changes the owner. A stale view prompts a refresh without changing the assignment.

## Boundaries

The teaching pilot covers the decision logic for visibility, claim and transfer. No live identity, transport, persistence, roster repair, automatic reassignment or physical release is authorized. For a real pilot decide what happens to unattended offers, lost acknowledgements and users who leave employment. Gate rollout on evidence for authorization, race handling, audit and rollback.
