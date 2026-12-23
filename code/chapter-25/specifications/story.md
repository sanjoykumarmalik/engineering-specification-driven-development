# HAND-3 · Accept responsibility for an offered review case

Epic: North exception desk. Parent decisions are [REQ-3 and INV-2](../../chapter-23/specifications/product-requirements.md). The [claim decision](../../chapter-24/specifications/architecture.md) supplies the starting owner.

## Value and boundary

The incoming duty lead can accept an outstanding offer while the outgoing lead retains responsibility until that acceptance. Work only on the sequential model in work/Handover.java. The caller identity, site, target validity and active case are verified preconditions. Do not implement an external notification or change the held tests.

| ID | Acceptance clause | Witness |
| :--- | :--- | :--- |
| AC1 | When the current owner offers at the current revision without a pending offer, the model shall record the target and retain the owner. | C01 |
| AC2 | When the named target accepts at the current revision, the model shall transfer ownership and clear the offer. | C02 |
| AC3 | If another actor attempts acceptance at the current revision, the model shall deny the attempt without mutation. | C03, C08 |
| AC4 | If the revision differs, the model shall report STALE before applying actor rules. | C04, C09 |
| AC5 | While an offer is pending, the model shall reject a second offer without replacing the target. | C07 |

Each successful state change increments the revision once. C05, C06 and C10 check related boundaries. Implement the actor check, run the complete case table and show the diff. Preserve a counterexample involving an intervening unauthorized attempt. No live release follows from this result.
