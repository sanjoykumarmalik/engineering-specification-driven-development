# Reconstructing a contested transfer

Build an account of the decision from observations with distinct meanings. A recorded request, an authorization decision, an attempted effect and an authoritative receipt answer four different questions. Keep correlation identifiers stable while giving attempts their own identities. Preserve original observations when later evidence corrects the interpretation.

## C01 · The desk creates transfer operation o17 for E41

Capture the actor reference, episode generation, requested action and correlation ID. Avoid copying free-form support notes into the audit event.

## C02 · The authority refuses the request before dispatch

Record the decision reason in the restricted channel and verify that no downstream write was attempted.

## C03 · The policy service permits the current operation

Save the evaluated policy revision and relevant scope. An allowance explains why dispatch was permissible but says nothing about its outcome.

## C04 · A worker sends attempt a1 using operation o17

Keep attempt identity separate from operation identity so a retry can be recognized without erasing the first attempt.

## C05 · The ledger confirms the transfer at ownership revision 23

Match the operation and episode before accepting the receipt. A successful response for another revision cannot answer this dispute.

## C06 · The client connection closes before the reply arrives

Preserve uncertainty explicitly. A timed-out caller cannot infer whether the server committed before the connection disappeared.

## C07 · A later ledger query finds o17 at revision 23

Append the reconciled result with its source. Keeping the earlier timeout explains what the supervisor actually saw.

## C08 · Operations compares the ledger with the desk display

Distinguish the successful ownership transition from a delayed projection. Assign a separate repair if the visible owner still lags.

