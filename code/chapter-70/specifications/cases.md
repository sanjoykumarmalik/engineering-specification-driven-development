| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | baseline | GREEN | The unmodified program passes the approved timing examples |
| C02 | baseline alter | MUTATED | The experiment changes the threshold comparison in one isolated copy |
| C03 | baseline alter invalid | EXCLUDED | The modified program cannot compile |
| C04 | baseline alter detected | KILLED | A passing control test reports the wrong outcome on the altered reader |
| C05 | baseline alter undetected | SURVIVED | Every existing case still passes after the threshold change |
| C06 | baseline alter undetected equivalent | EXCLUDED | The team proves no permitted input can distinguish a separate mutant |
| C07 | baseline alter undetected distinct | GAP | An eligible pending offer at exactly 300 seconds separates the versions |
| C08 | baseline alter undetected distinct retest | KILLED | The new equality case passes on the control and fails on the mutant |
| C09 | alter | INVALID | No alter transition from PLAN |
| C10 | baseline alter undetected distinct undetected | INVALID | No undetected transition from GAP |
