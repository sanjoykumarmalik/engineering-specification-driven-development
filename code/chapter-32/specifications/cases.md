| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | AC1/C01/C02 | MAPPED | Pair |
| C02 | AC1/C01/- | GAP AC1 | Missing negative |
| C03 | AC1/-/C02 | GAP AC1 | Missing positive |
| C04 | AC1/-/- | GAP AC1 | No evidence |
| C05 | AC1/C01/C01 | REUSED AC1 | Same witness twice |
| C06 | AC1/C01/C02 AC1/C03/C04 | DUPLICATE AC1 | One clause repeated |
| C07 | AC1/C01/C02 AC2/C03/C04 | MAPPED | Two mappings |
| C08 | AC1/C01 | FORMAT | Malformed row |
