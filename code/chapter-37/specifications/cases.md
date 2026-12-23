| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A/1/x/- B/1/y/- | OK | Disjoint |
| C02 | A/1/x/- B/1/x/- | COLLISION x | Shared file |
| C03 | A/1/x/- B/2/x/A | OK | Later writer |
| C04 | A/1/x/- B/1/y/A | DEPENDENCY B | Same wave dependency |
| C05 | B/2/y/A A/1/x/- | OK | Declaration order independent |
| C06 | A/1/x/Z | DEPENDENCY A | Unknown prerequisite |
| C07 | A/1/x/A | DEPENDENCY A | Self reference |
| C08 | A/2/x/- B/1/y/A | DEPENDENCY B | Backwards dependency |
