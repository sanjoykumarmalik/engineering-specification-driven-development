# LBL-04 · Correct a destination while a label may exist

Revision 1.0 · Accepted for the teaching model · Production release pending integration evidence

## Outcome and authority

North Order Operations owns the customer promise. The warehouse duty lead owns unresolved labels. Dispatch owns enforcement at every exit. Payments and receipt delivery remain independent.

North 407 has one parcel and a current label request for destination B at label revision 8. One authorized correction to validated destination C is in scope before packing and before label release. Revision 9 identifies C. The order version, storage concurrency token and label revision are separate values. No repricing, cancellation, second edit, automatic reprint or carrier recall is modeled.

The objective is to prevent a parcel leaving on superseded label authority. Holding a parcel can delay delivery. North accepts that cost while conflicting evidence remains unresolved.

## Decision contract

[The transition table](transitions.md) is normative for the model. Start at 8/QUEUED. A dash means REJECTED with no state change. A phase name retains the revision. The destination 9/QUEUED installs C. Entering HELD returns REVIEW. Other legal transitions return ACCEPTED for that event alone. A mismatched revision always returns REJECTED without mutation.

| ID | Rule | Evidence |
| :--- | :--- | :--- |
| G1 | Only an unclaimed queued job can be replaced immediately. A worker must claim the current job before sending it. | L01, L02, L13 |
| G2 | A worker timeout leaves the print outcome uncertain. No second claim or release is permitted. A matching confirmed print can resolve uncertainty before a hold. | L03, L07, L11 |
| G3 | A correction after claim and before release places B on hold. Store C as the proposed destination and assign a review. A late print report cannot lift the hold. | L02, L04, L05 plus durable review test |
| G4 | Only verified retirement of B while held may activate C. Repeated or outdated retirement cannot activate another revision. | L05, L08 plus evidence validation |
| G5 | Release requires the current confirmed label. Release closes this edit path. A new correction must follow a separate intervention process. | L06, L09, L10, L12 |
| G6 | A lost response never authorizes repeating physical work. Recover the recorded decision by operation ID. | Restart and duplicate-delivery tests outside Java |

## Production obligations beyond the model

Require a trusted tenant and order, authorized actor, operation ID, payload binding, expected label revision and relevant job identity. Bind one immutable print job to each label revision. Reject reuse of an operation ID with different content. Record the transition, outcome, review assignment and outgoing work together. Replays return the recorded decision with a separate live status. They never grant fresh physical authority.

Warehouse software must stop stale jobs, account for printed copies and verify the parcel at handoff. RETIRE requires an authenticated supervisor decision backed by evidence that prior work cannot resume and all copies are accounted for. If proof is unavailable, preserve the hold. Dispatch must consult current authority and consume a release once. No offline bypass is permitted in the pilot.

## Pilot targets and evidence

Illustrative objectives for a staffed pilot. Review every unresolved claim or uncertain job at age two minutes from claim. Assign every hold immediately and alert the shift lead at ten minutes from hold creation if still open. Neither deadline authorizes release. Reconcile open items at shift change. Record tenant-scoped references, actor, event, revision, operation ID, outcome, timestamps and evidence reference. Keep street addresses out of routine logs.

| Gate | Experiment | Pass condition | Owner |
| :--- | :--- | :--- | :--- |
| E1 | Race independent clients against shared storage, including release versus edit. | One legal history, no stale overwrite, coherent review and work records. | Order engineering |
| E2 | Lose the reply after commit, restart and resubmit the operation. | Same outcome, one case, no duplicate physical command. | Platform engineering |
| E3 | Delay an old print job past a correction and scan the old label at each exit. | Old label blocked everywhere, no automatic reprint. | Warehouse systems |
| E4 | Attempt unverified retirement and a cross-tenant lookup. | No transition or disclosure. The authorized reviewer can resolve with evidence. | Access control owner |
| E5 | Simulate an unattended hold and shift change with a controlled clock. | Timely alert, recorded handover and continued release block. | Duty lead |
| E6 | Disable new edits with a review in progress and disconnect a scanner. | Existing holds survive rollback. Disconnected exit blocks dispatch. | Release manager |

Do not expand the pilot until all six experiments have evidence tied to the candidate build. A confirmed stale release stops expansion immediately. Disable new edits, retain all holds and reconcile affected parcels before resumption.
