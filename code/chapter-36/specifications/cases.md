| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | pending/0/299 | WAIT | Before threshold |
| C02 | pending/0/300 | DUE | Exact threshold |
| C03 | pending/0/301 | DUE | After threshold |
| C04 | pending/400/700 | DUE | Shifted origin |
| C05 | withdrawn/1/302 | CLOSED | Withdrawn before decision |
| C06 | accepted/10/310 | CLOSED | Acceptance at threshold |
| C07 | pending/5/4 | CLOCK | Invalid timestamp |
| C08 | accepted/5/4 | CLOCK | Clock check comes first |
