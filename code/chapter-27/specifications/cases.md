| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A A/1/pass | REVIEW | Evidence present |
| C02 | A,B A/1/pass | OPEN B | Missing story |
| C03 | A,B B/1/fail A/2/fail | OPEN A,B | Report both |
| C04 | A A/2/fail A/1/pass | OPEN A | Late green result |
| C05 | A A/2/pass A/1/fail | REVIEW | Late red result |
| C06 | A A/1/fail A/2/pass | REVIEW | Current repair |
| C07 | A A/1/pass A/1/pass | REVIEW | Duplicate result |
| C08 | A,B X/1/pass | OPEN A,B | Unrelated evidence |
