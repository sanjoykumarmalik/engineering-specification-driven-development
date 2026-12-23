| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | R1/A/B R2/C/D | MATCH | Reviewed mapping |
| C02 | R1/B/A R2/C/D | WRONG R1 | Polarity reversed |
| C03 | R1/A/B | INCOMPLETE | Missing second clause |
| C04 | R1/A/B R1/A/B | DUPLICATE | Repeated ID |
| C05 | R2/C/D R1/A/B | MATCH | Order independent |
| C06 | R1/A/X R2/C/D | WRONG R1 | Unknown witness |
| C07 | R1/A/B R2/A/B | WRONG R2 | Wrong pair |
| C08 | R3/A/B | INVALID | Unsupported requirement |
