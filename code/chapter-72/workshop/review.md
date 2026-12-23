# Recovery of a reminder after an uncertain write

Distinguish the logical intention from every attempt to deliver it. The business wants at most one visible reminder for a site, episode and offer generation within the agreed policy. A local flag cannot settle a remote effect after a lost response. Recovery depends on what the destination can establish about the original operation.

## C01 · The service records the intent for one eligible offer generation

Commit the stable business key and required work durably. A restart must discover the same intention without inventing another identity.

## C02 · A worker claims the persisted intention for a bounded interval

Use an atomic ownership check and guard against stale workers. Expiring a lease alone cannot revoke an in-flight request.

## C03 · The worker calls the destination with the stable operation key

Record the attempt before handing off control. Reusing a key requires the same logical payload and destination.

## C04 · The destination confirms one accepted reminder

Persist a matching receipt before declaring completion. A separate test must establish whether acceptance means visible delivery.

## C05 · The connection fails after the receiver may have committed

On recovery consult authoritative evidence instead of inferring a failure from the missing reply. Keep the original key.

## C06 · The destination reports the original operation as accepted

Attach the recovered receipt without dispatching another message. Reconcile the original attempt and the lookup separately.

## C07 · The lookup service cannot establish what happened

Bound automatic recovery and assign the case to an operator. Uncertainty is a legitimate outcome that needs an owner.

## C08 · The receiver guarantees safe replay for the still-valid key and payload

Check the operation remains appropriate for the offer and within the deduplication window. Schedule a bounded retry with the same identity.

