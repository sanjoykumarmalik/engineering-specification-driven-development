# A controlled evidence lookup and a separately authorized publication

Design a tool around a task a reviewer can recognize. A read accepts a project, candidate and approved case ID. A publishing operation prepares a bounded summary and requires independent authorization for the exact destination and content. An MCP integration can expose these capabilities to an assistant. The server and underlying services still own enforcement.

## C01 · The request contains an unsupported field or unknown case

Validate the complete request against a closed contract. Reject arbitrary paths, destination overrides and unbounded queries.

## C02 · The service authorizes a request for b12 and C06

Resolve project membership on the server. Return the minimum structured observation with the subject and fixture revision.

## C03 · The assistant drafts a short desk summary for the review thread

Stage the actual content and destination. A read permission cannot authorize publication to another system.

## C04 · A new destination or amended summary appears after preparation

Invalidate the staged decision. Ask for a separate review of the changed object rather than transferring authority silently.

## C05 · An eligible person confirms the exact staged summary

Issue a bounded decision tied to actor, operation, target and expiry. Keep the authority outside the model's editable context.

## C06 · The authorization window closes before execution

Recheck the decision when the worker is ready to act. Waiting in a queue must not extend permission.

## C07 · The service consumes the authorization for one logical publication

Use a stable operation identity and a protected claim. Coordinate recovery with the destination's duplicate handling.

## C08 · The destination returns a matching publication reference

Verify the destination and recorded content identity. Return a receipt that allows the reviewer to locate the result.

