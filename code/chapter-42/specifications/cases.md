| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | ok/json/APPROVED/0 | NO_FINDING | Clean narrow review |
| C02 | ok/json/REVISE/2 | TRIAGE | Two observations |
| C03 | ok/json/APPROVED/1 | INCONSISTENT | Contradictory evidence |
| C04 | ok/json/REVISE/0 | INCONSISTENT | Nothing actionable |
| C05 | timeout/json/APPROVED/0 | UNAVAILABLE | Incomplete execution |
| C06 | error/bad/none/0 | UNAVAILABLE | Process result first |
| C07 | ok/bad/APPROVED/0 | MALFORMED | Decoder rejected output |
| C08 | ok/json/MAYBE/0 | UNKNOWN | Unsupported verdict |
