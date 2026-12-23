| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | T/N/supervisor/T/N/pending/4/4 | SHOW | Authorized snapshot |
| C02 | T/N/supervisor/U/N/pending/4/4 | DENY | Shared site name |
| C03 | T/N/supervisor/T/S/accepted/4/4 | DENY | Wrong site |
| C04 | T/N/observer/T/N/pending/4/4 | DENY | Role changed |
| C05 | T/N/supervisor/T/N/pending/4/5 | REFRESH | Projection mismatch |
| C06 | T/N/supervisor/T/N/withdrawn/4/5 | HIDDEN | Withdrawal wins |
| C07 | T/N/supervisor/T/N/paused/4/4 | DENY | Unknown lifecycle |
| C08 | -/-/supervisor/-/-/pending/4/4 | DENY | Missing scope |
