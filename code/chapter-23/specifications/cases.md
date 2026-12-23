| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A/A/A | COVERED | One acknowledged assignment |
| C02 | A,B/A,B/A | UNASSIGNED | Visibility alone |
| C03 | A,B/A/A | MISSING | Missing second episode |
| C04 | A/A,C/A | EXPOSURE | One extra episode |
| C05 | A,B/A,C/A | EXPOSURE | Equal counts hide two errors |
| C06 | -/-/- | NO_WORK | No eligible work |
| C07 | -/A/- | EXPOSURE | Unexpected entry |
| C08 | B,A/A,B/B,A | COVERED | Ordering independent |
