| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | reserve | RESERVED | The requirement R17 needs its first work item |
| C02 | reserve create | LINKED | The tracker returns item 318 and version v1 |
| C03 | reserve uncertain | LOOKUP | Creation times out before the tracker returns an ID |
| C04 | reserve uncertain found | LINKED | The tracker confirms one matching item |
| C05 | reserve create assign | LINKED | The team changes the delivery assignee |
| C06 | reserve create concurrent | CONFLICT | A local wording change races with a remote edit to the same field |
| C07 | reserve create concurrent resolve | LINKED | The owner approves a merged sentence and the remote version still matches |
| C08 | reserve create duplicate | DETACHED | A coordinator closes item 318 as a duplicate of 411 |
| C09 | assign | INVALID | No assign transition from UNBOUND |
| C10 | reserve create duplicate uncertain | INVALID | No uncertain transition from DETACHED |
