# PRN-05 · Confirmation mapping for North 407

Revision 1.1 · Proposed pilot contract · Model accepted for the exercise · Field approval pending

Change CR-23 replaces the print device in lane 2. The fictional legacy profile remains in lane 1. The parent [LBL-04](../../chapter-04/specifications/LBL-04.md) rules G2–G5 remain applicable. The physical experiment E3 must be repeated under the candidate configuration. No result here closes it.

## Contract

One trusted adapter instance represents a single authenticated device profile, order and expected job J81 at label revision 8. The integration must verify the source, tenant, parcel and session before invoking this model. The profile comes from trusted provisioning. Both profiles and their signals are illustrative.

| Rule | Decision | Parent | Verification |
| :--- | :--- | :--- | :--- |
| P1 | Legacy OK confirms completion. COMPLETE has no meaning on this profile. | G2, G5 | T01, T10 |
| P2 | Replacement OK acknowledges intake only. Keep the current claim. | G5 | T02 |
| P3 | Replacement COMPLETE for a matching job reports completion, including after a timeout. | G2, G5 | T03, T09 |
| P4 | Both job and label revision must match the adapter binding. | G5 | T04, T05 on replacement |
| P5 | Route valid late completion to the gate. A held job stays held. | G3 | T06 |
| P6 | A historical adapter may report a matching retired job. The gate rejects its old revision. | G4, G5 | T07 |
| P7 | OFFLINE supplies no completion evidence. Timeout handling belongs to the worker. | G2 | T08 on replacement |

For every example inspect the result of forwarding the notice, the gate snapshot before release and the result of requesting release for revision 8. NONE means no event was forwarded. REJECTED means the gate received the event and refused it. Audit capture is an integration obligation beyond this model.

## Lifecycle

Revision 1.0 described legacy OK for lane 1. Preserve that scope during coexistence. Revision 1.1 adds a profile-specific mapping without changing the gate. Retiring 1.0 requires a record of drained jobs, outstanding holds, delayed notices, fallback dependencies and a named cutover decision. Do not infer retirement from deployment of 1.1.
