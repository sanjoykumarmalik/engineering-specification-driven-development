| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A A/1 | COVERED | One owner |
| C02 | A,B A/1 | MISSING B | Forgotten requirement |
| C03 | A A/1 A/2 | CONFLICT A | Two primary phases |
| C04 | A A/1 A/1 | COVERED | Identical repeat |
| C05 | A X/1 | UNPLANNED X | Scope creep |
| C06 | A,B B/1 A/1 | COVERED | Shared phase |
| C07 | B,A | MISSING A,B | No assignment |
| C08 | A,B A/1 B/2 A/3 | CONFLICT A | Late change |
