| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | pm/1 architect/1 | OK | Both targets |
| C02 | pm/1 architect/1 dev/1 | CHECK dev | Overbroad match |
| C03 | pm/1 | CHECK architect | Missing target |
| C04 | pm/0 architect/0 | CHECK architect,pm | Neither receives rule |
| C05 | pm/1 architect/2 | CHECK architect | Duplicate fact |
| C06 | dev/0 pm/1 architect/1 | OK | Control unaffected |
| C07 | dev/1 pm/0 architect/1 | CHECK dev,pm | Two faults |
| C08 | pm/1 architect/1 po/1 qa/1 | CHECK po,qa | Two unintended targets |
