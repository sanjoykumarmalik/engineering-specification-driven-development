| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | E41/Meera/Ravi/pending | Meera still owns E41. Ravi has not accepted. | Explicit responsibility |
| C02 | E41/Ravi/Meera/pending | Ravi still owns E41. Meera has not accepted. | Reversed actors |
| C03 | E41/Ravi/Ravi/accepted | HIDDEN | Transfer completed |
| C04 | E41/Meera/Ravi/withdrawn | HIDDEN | Offer withdrawn |
| C05 | E42/Meera/Anika/pending | Meera still owns E42. Anika has not accepted. | Different case |
| C06 | E43/Anika/Ravi/pending | Anika still owns E43. Ravi has not accepted. | Another owner |
| C07 | E44/Maya/Meera/pending | Maya still owns E44. Meera has not accepted. | Same initial |
| C08 | E45/Ravi/Anika/withdrawn | HIDDEN | No stale message |
