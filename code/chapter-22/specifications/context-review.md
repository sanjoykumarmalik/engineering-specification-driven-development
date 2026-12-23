# Repository context review · North exception desk

| Observation | Evidence | Classification |
| :--- | :--- | :--- |
| Ambiguous routing retains work. | [ROUTE-01 A3](../../chapter-07/specifications/ROUTE-01.md) | Accepted teaching decision |
| The queue is scoped to the assigned site. | [C02 and C06](cases.md) | New acceptance requirement |
| The initial reader omits a required site check. | [Candidate filter](../starter/ReviewQueue.java) | Defect to reproduce |
| Authenticated callers are restricted to their assigned site. | No authentication service in this lab | External assumption |
| A case always reaches a staffed queue. | No evidence | Open operational question |

## Proposed repository guidance

Use JDK 21. Preserve the approved scenario table and original starter. For this exercise edit only work/ReviewQueue.java. Validate with scripts/verify.ps1 selecting work. Keep review entries scoped to the trusted site and retain unresolved obligations. Do not infer caller authorization from a site string supplied by a client.

## Handoff

Ask the service owner to identify the actual tenant boundary and the source of the site assignment before integrating. The projection uses one tenant and two sites in memory. Test two tenants with the same local case identifier before any production claim.
