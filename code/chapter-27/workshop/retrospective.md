# North exception desk · Retrospective for the teaching model

## Decision

Accept the sequential specification for review. Leave production rollout open. The evidence covers a single active case with trusted identities.

| Observation | Source | Follow-up | Owner | Close when |
| :--- | :--- | :--- | :--- | :--- |
| Another actor could take the offer. | [HAND-3 C03 and C08](../../chapter-25/expected-output/starter.txt) | Keep rejection followed by successful acceptance. | Test lead | [Corrected history](../../chapter-25/expected-output/completed.txt) passes on the candidate. |
| Target and owner need different authority. | [HAND-4 C01 and C02](../../chapter-26/specifications/cases.md) | Test both winners against shared storage. | Persistence owner | Two clients leave one transition and one durable decision. |
| A repeated mistake can survive a long review. | Both stories | Add a question about the losing actor to the PRD. | PM | The next facilitated review contains a worked rejection. |

Counterevidence to seek includes a retry after an ambiguous commit and a disabled employee whose offer remains pending. No pilot acceptance has been recorded.
