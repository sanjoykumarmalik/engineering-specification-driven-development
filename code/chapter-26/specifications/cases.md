| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | withdraw/M/4 | WITHDRAWN M/-/5 | Owner can withdraw |
| C02 | withdraw/R/4 | DENIED M/R/4 | Target cannot withdraw |
| C03 | accept/R/4 | ACCEPTED R/-/5 | Target accepts |
| C04 | withdraw/M/4 accept/R/4 | WITHDRAWN,STALE M/-/5 | Withdrawal first |
| C05 | accept/R/4 withdraw/M/4 | ACCEPTED,STALE R/-/5 | Acceptance first |
| C06 | withdraw/A/4 accept/R/4 | DENIED,ACCEPTED R/-/5 | Anika preserves the offer |
| C07 | withdraw/M/3 | STALE M/R/4 | Old view |
| C08 | withdraw/M/4 withdraw/M/5 | WITHDRAWN,DENIED M/-/5 | No offer remains |
