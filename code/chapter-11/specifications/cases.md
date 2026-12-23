| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | R1=deny | {R1=deny} | One rule |
| C02 | R2=review R1=allow | {R1=allow, R2=review} | Canonical key ordering |
| C03 | R1=deny R1=allow | DUPLICATE | Do not hide conflict |
| C04 | R1=deny R1=deny | DUPLICATE | Identity collision even with agreement |
| C05 | R0=allow | SYNTAX | No zero identifier |
| C06 | R7=maybe | VALUE | Unrecognized decision |
| C07 | R1=allow R3= | VALUE | No partial result |
| C08 | R4=deny=review | SYNTAX | Single assignment required |
