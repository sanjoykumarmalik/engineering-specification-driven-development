# Updating a review projection from repository events

Separate delivery identity from resource order. A stable delivery identifier can recognize a replay. Ordering needs a sequence guaranteed by the source for this resource, or a fresh authoritative read. North's teaching feed supplies a contiguous per-resource sequence. Many real providers do not. Never invent a sequence by sorting arrival times.

## C01 · The system obtains a complete snapshot at sequence 10

Save the projection and its checkpoint together. Begin consuming only after the initial state has a known relationship to incoming events.

## C02 · Delivery d10 arrives again with the identical body

Compare the stored identity and content before acknowledging a repeat. A no-op must leave the projection and effect count unchanged.

## C03 · The next contiguous event names the same resource

Advance the checkpoint and projection atomically. A later notification should be queued from a recoverable record of that commit.

## C04 · An earlier update arrives after a newer revision

Keep the higher authoritative checkpoint. Record the obsolete observation without replacing the current review state.

## C05 · The feed jumps from revision 11 to revision 14

Withhold the incomplete projection from decisions that require current data. Request a covering snapshot or missing range.

## C06 · The first repair snapshot is older than the observed gap

Require a repair that covers the outstanding high-water mark. Keep track of additional messages received during repair.

## C07 · An authoritative snapshot covers the outstanding revisions

Install the new checkpoint conditionally and reconcile buffered events beyond it. A snapshot arriving late must never overwrite a newer repair.

## C08 · The same delivery identifier appears with different content

Preserve both observations for investigation. Treat the identity conflict separately from ordinary duplicate delivery.

