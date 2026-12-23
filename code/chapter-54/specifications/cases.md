| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | shape/pass mapping/pass replay/pass | REVIEW | Complete |
| C02 | shape/pass mapping/pass | ERROR | Replay missing |
| C03 | shape/fail replay/pass mapping/pass | BLOCK | Validation failure |
| C04 | shape/pass shape/pass | ERROR | Duplicate |
| C05 | mapping/pass replay/pass shape/skip | ERROR | Skipped |
| C06 | shape/fail | ERROR | Failure and missing data |
| C07 | shape/pass mapping/pass other/pass | ERROR | Undeclared check |
| C08 | replay/pass mapping/fail shape/pass | BLOCK | Wrong witness |
