| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | p1/p1/b2/b2/b2/sam/lee/pass | READY | Current evidence |
| C02 | p2/p1/b2/b2/b2/sam/lee/pass | REPLAN | Plan changed |
| C03 | p1/p1/b2/b1/b2/sam/lee/pass | RETEST | Old test result |
| C04 | p1/p1/b2/b2/b1/sam/lee/pass | REVIEW | Old review |
| C05 | p1/p1/b2/b2/missing/sam/lee/pass | REVIEW | Absent review |
| C06 | p1/p1/b2/b2/b2/sam/sam/pass | SEPARATE | Same responsible principal |
| C07 | p1/p1/b2/b2/b2/sam/lee/fail | BLOCK | Failed decision |
| C08 | p1/p1/b2/b1/b1/sam/lee/pass | RETEST | First unresolved prerequisite |
