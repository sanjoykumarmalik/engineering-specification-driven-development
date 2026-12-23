| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | -/- | default: | Empty contribution |
| C02 | auto/base full/team | full:base,team | Retain earlier fact |
| C03 | full/- oneshot/- | oneshot: | Personal scalar wins |
| C04 | -/a -/a | default:a,a | Append retains duplicates |
| C05 | auto/a -/b -/c | auto:a,b,c | Facts independent of scalar |
| C06 | auto/- -/team full/- | full:team | Omission preserves fact |
| C07 | auto/base -/- | auto:base | Absent override |
| C08 | auto/a full/b oneshot/c | oneshot:a,b,c | Three contributions |
