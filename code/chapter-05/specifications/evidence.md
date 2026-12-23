# CR-23 · Evidence register

Teaching snapshot for the supplied solution. This register is curated separately from the executable trace. It records no live device observations.

| Claim | Scope | Evidence reference | Disposition | Reopen when |
| :--- | :--- | :--- | :--- | :--- |
| P1 | Legacy simulation, PRN-05 1.1 | [T01 and T10](../expected-output/completed.txt) | Model pass | Profile binding or legacy mapping changes |
| P2–P4 | Replacement simulation, PRN-05 1.1 | [T02–T05 and T09](../expected-output/completed.txt) | Model pass | Signal semantics, identity or timeout path changes |
| P5–P7 | Replacement simulation, PRN-05 1.1 | [T06–T08](../expected-output/completed.txt) | Model pass | Gate, adapter or routing changes |
| G2–G5 | Shared state model | [Chapter 4 matrix](../../chapter-04/expected-output/matrix-completed.txt) | Supporting model evidence only | Transition rules or implementation change |
| E3 | Candidate printer, firmware, queue and all dispatch routes | No field run supplied | Pending, blocks approval | Repeat after relevant equipment, policy or routing changes |

## Candidate review

Decision requested by Warehouse Systems for lane 2. Keep live cutover on hold. The release manager must review all [LBL-04 experiments](../../chapter-04/specifications/LBL-04.md) against the actual build. E3 is singled out because the device changed. E1, E2, E4, E5 and E6 have no field sign-off here either.

To close E3, inventory every exit and record the deployed build, profile, queue settings, firmware and scanner revisions. Delay the old job, exercise retirement, attempt stale resumption, and scan an obsolete test label at each exit. Require no resumed print and no stale release. Keep raw observations, tester, observation time, independent review and a link to the decision. Missing observations leave the claim open.
